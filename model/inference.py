
from __future__ import annotations

import json
from pathlib import Path

import torch
import torch.nn as nn
from PIL import Image, ImageOps, UnidentifiedImageError
from torchvision import transforms
from torchvision.models import mobilenet_v3_small


PROJECT_ROOT = Path(__file__).resolve().parents[1]
DEFAULT_MODEL_PATH = PROJECT_ROOT / "model" / "artifacts" / "best_model.pth"
DEFAULT_CLASSES_PATH = PROJECT_ROOT / "model" / "artifacts" / "classes.json"

IMAGE_SIZE = 224
IMAGENET_MEAN = (0.485, 0.456, 0.406)
IMAGENET_STD = (0.229, 0.224, 0.225)


class PlantClassifier:
    """Load and run a trained plant leaf classifier."""

    def __init__(
        self,
        model_path: Path = DEFAULT_MODEL_PATH,
        classes_path: Path = DEFAULT_CLASSES_PATH,
        device: str = "cpu",
    ) -> None:
        self.model_path = Path(model_path).expanduser().resolve()
        self.classes_path = Path(classes_path).expanduser().resolve()
        self.device = torch.device(device)

        self.class_to_idx = self._load_classes()
        self.idx_to_class = {
            index: name
            for name, index in self.class_to_idx.items()
        }

        self.transform = transforms.Compose([
            transforms.Resize((IMAGE_SIZE, IMAGE_SIZE)),
            transforms.ToTensor(),
            transforms.Normalize(IMAGENET_MEAN, IMAGENET_STD),
        ])

        self.model = self._load_model()

    def _load_classes(self) -> dict[str, int]:
        if not self.classes_path.is_file():
            raise FileNotFoundError(
                f"Class mapping not found: {self.classes_path}"
            )

        with self.classes_path.open(encoding="utf-8") as file:
            class_to_idx = json.load(file)

        if not isinstance(class_to_idx, dict) or not class_to_idx:
            raise ValueError("Invalid class mapping.")

        if (
            any(not isinstance(name, str) for name in class_to_idx)
            or any(type(index) is not int for index in class_to_idx.values())
        ):
            raise ValueError("Invalid class mapping format.")

        indices = sorted(class_to_idx.values())

        if indices != list(range(len(indices))):
            raise ValueError("Class indices must be contiguous from zero.")

        return class_to_idx

    def _load_model(self) -> nn.Module:
        if not self.model_path.is_file():
            raise FileNotFoundError(
                f"Model checkpoint not found: {self.model_path}"
            )

        checkpoint = torch.load(
            self.model_path,
            map_location=self.device,
            weights_only=True,
        )

        if checkpoint.get("architecture") != "mobilenet_v3_small":
            raise ValueError("Unsupported model architecture.")

        if checkpoint.get("class_to_idx") != self.class_to_idx:
            raise ValueError(
                "Class mapping mismatch between checkpoint and classes.json."
            )

        num_classes = len(self.class_to_idx)

        if checkpoint.get("num_classes") != num_classes:
            raise ValueError("Checkpoint class count mismatch.")

        model = mobilenet_v3_small(weights=None)

        in_features = model.classifier[-1].in_features
        model.classifier[-1] = nn.Linear(in_features, num_classes)

        model.load_state_dict(checkpoint["model_state_dict"])
        model = model.to(self.device)
        model.eval()

        return model

    def _preprocess(self, image_path: Path) -> torch.Tensor:
        try:
            with Image.open(image_path) as image:
                image = ImageOps.exif_transpose(image)
                image = image.convert("RGB")
                tensor = self.transform(image)

        except (UnidentifiedImageError, OSError) as error:
            raise ValueError(
                f"Unable to read image: {image_path}"
            ) from error

        return tensor.unsqueeze(0).to(self.device)

    @torch.inference_mode()
    def predict(
        self,
        image_path: str | Path,
        top_k: int = 1,
        confidence_threshold: float | None = None,
    ) -> dict:
        image_path = Path(image_path).expanduser().resolve()

        if not image_path.is_file():
            raise FileNotFoundError(
                f"Image not found: {image_path}"
            )

        if not 1 <= top_k <= len(self.class_to_idx):
            raise ValueError("Invalid top_k value.")

        if confidence_threshold is not None:
            if not 0.0 <= confidence_threshold <= 1.0:
                raise ValueError(
                    "Confidence threshold must be between 0 and 1."
                )

        image_tensor = self._preprocess(image_path)

        logits = self.model(image_tensor)
        probabilities = torch.softmax(logits, dim=1)

        confidences, indices = torch.topk(
            probabilities,
            k=top_k,
            dim=1,
        )

        predictions = [
            {
                "species": self.idx_to_class[index.item()],
                "class_index": index.item(),
                "confidence": confidence.item(),
            }
            for index, confidence in zip(
                indices[0],
                confidences[0],
            )
        ]

        best_prediction = predictions[0]

        accepted = (
            confidence_threshold is None
            or best_prediction["confidence"] >= confidence_threshold
        )

        return {
            "success": True,
            "accepted": accepted,
            "species": (
                best_prediction["species"] if accepted else None
            ),
            "class_index": (
                best_prediction["class_index"] if accepted else None
            ),
            "confidence": best_prediction["confidence"],
            "predictions": predictions,
        }
