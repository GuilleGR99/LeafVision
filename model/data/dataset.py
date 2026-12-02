
from __future__ import annotations

import csv
import random
from pathlib import Path

import torch
from PIL import Image, ImageOps
from torch.utils.data import DataLoader, Dataset
from torchvision import transforms


IMAGE_SIZE = 224
BATCH_SIZE = 16
NUM_WORKERS = 0

# ImageNet normalization used by the pretrained MobileNetV3 weights.
IMAGENET_MEAN = (0.485, 0.456, 0.406)
IMAGENET_STD = (0.229, 0.224, 0.225)


class PlantLeafDataset(Dataset):
    """Dataset for loading plant leaf images from a CSV split."""

    def __init__(
        self,
        csv_path: Path,
        data_dir: Path,
        class_to_idx: dict[str, int],
        transform=None,
    ) -> None:
        self.csv_path = Path(csv_path)
        self.data_dir = Path(data_dir)
        self.class_to_idx = class_to_idx
        self.transform = transform

        if not self.csv_path.is_file():
            raise FileNotFoundError(
                f"Split CSV not found: {self.csv_path}"
            )

        self.samples = self._load_samples()

    def _load_samples(self) -> list[dict]:
        samples = []

        with self.csv_path.open(
            "r",
            encoding="utf-8",
            newline="",
        ) as file:
            reader = csv.DictReader(file)

            required_columns = {"path", "class", "sha256"}

            if not reader.fieldnames or not required_columns.issubset(
                reader.fieldnames
            ):
                raise ValueError(
                    f"Invalid CSV format: {self.csv_path}"
                )

            for row in reader:
                class_name = row["class"]

                if class_name not in self.class_to_idx:
                    raise ValueError(
                        f"Unknown class '{class_name}' in {self.csv_path}"
                    )

                image_path = (self.data_dir / row["path"]).resolve()

                # Prevent paths from escaping the dataset directory.
                if not image_path.is_relative_to(self.data_dir.resolve()):
                    raise ValueError(
                        f"Image path escapes dataset directory: {row['path']}"
                    )

                if not image_path.is_file():
                    raise FileNotFoundError(
                        f"Image not found: {image_path}"
                    )

                samples.append({
                    "path": image_path,
                    "label": self.class_to_idx[class_name],
                })

        if not samples:
            raise ValueError(f"Empty dataset: {self.csv_path}")

        return samples

    def __len__(self) -> int:
        return len(self.samples)

    def __getitem__(self, index: int) -> tuple[torch.Tensor, int]:
        sample = self.samples[index]

        with Image.open(sample["path"]) as image:
            image = ImageOps.exif_transpose(image)
            image = image.convert("RGB")

            if self.transform is not None:
                image = self.transform(image)

        return image, sample["label"]


def get_train_transform() -> transforms.Compose:
    """Transformations applied exclusively to training images."""
    return transforms.Compose([
        transforms.Resize((IMAGE_SIZE, IMAGE_SIZE)),
        transforms.RandomHorizontalFlip(p=0.5),
        transforms.RandomVerticalFlip(p=0.5),
        transforms.RandomRotation(degrees=15),
        transforms.ColorJitter(
            brightness=0.15,
            contrast=0.15,
            saturation=0.10,
            hue=0.02,
        ),
        transforms.ToTensor(),
        transforms.Normalize(IMAGENET_MEAN, IMAGENET_STD),
    ])


def get_eval_transform() -> transforms.Compose:
    """Deterministic transformations for validation and test."""
    return transforms.Compose([
        transforms.Resize((IMAGE_SIZE, IMAGE_SIZE)),
        transforms.ToTensor(),
        transforms.Normalize(IMAGENET_MEAN, IMAGENET_STD),
    ])


def load_class_mapping(train_csv: Path) -> dict[str, int]:
    """Build a deterministic class-to-index mapping from train.csv."""
    with Path(train_csv).open(
        "r",
        encoding="utf-8",
        newline="",
    ) as file:
        reader = csv.DictReader(file)
        classes = sorted({row["class"] for row in reader})

    if not classes:
        raise ValueError("No classes found in training CSV.")

    return {
        class_name: index
        for index, class_name in enumerate(classes)
    }


def validate_class_mapping(
    csv_path: Path,
    class_to_idx: dict[str, int],
) -> None:
    """Ensure a split contains the same classes as training."""
    with Path(csv_path).open(
        "r",
        encoding="utf-8",
        newline="",
    ) as file:
        reader = csv.DictReader(file)
        split_classes = {row["class"] for row in reader}

    expected_classes = set(class_to_idx)

    if split_classes != expected_classes:
        missing = expected_classes - split_classes
        unexpected = split_classes - expected_classes

        raise ValueError(
            f"Class mismatch in {csv_path}. "
            f"Missing: {sorted(missing)}. "
            f"Unexpected: {sorted(unexpected)}."
        )


def build_dataloaders(
    data_dir: Path,
    splits_dir: Path,
    batch_size: int = BATCH_SIZE,
    num_workers: int = NUM_WORKERS,
    seed: int = 42,
) -> tuple[dict[str, DataLoader], dict[str, int]]:
    """Create train, validation and test DataLoaders."""
    data_dir = Path(data_dir).expanduser().resolve()
    splits_dir = Path(splits_dir).expanduser().resolve()

    train_csv = splits_dir / "train.csv"
    validation_csv = splits_dir / "validation.csv"
    test_csv = splits_dir / "test.csv"

    class_to_idx = load_class_mapping(train_csv)

    csv_files = {
        "train": train_csv,
        "validation": validation_csv,
        "test": test_csv,
    }

    for csv_path in csv_files.values():
        validate_class_mapping(csv_path, class_to_idx)

    datasets = {
        "train": PlantLeafDataset(
            train_csv,
            data_dir,
            class_to_idx,
            get_train_transform(),
        ),
        "validation": PlantLeafDataset(
            validation_csv,
            data_dir,
            class_to_idx,
            get_eval_transform(),
        ),
        "test": PlantLeafDataset(
            test_csv,
            data_dir,
            class_to_idx,
            get_eval_transform(),
        ),
    }

    generator = torch.Generator()
    generator.manual_seed(seed)

    dataloaders = {
        "train": DataLoader(
            datasets["train"],
            batch_size=batch_size,
            shuffle=True,
            num_workers=num_workers,
            pin_memory=torch.cuda.is_available(),
            generator=generator,
            drop_last=False,
        ),
        "validation": DataLoader(
            datasets["validation"],
            batch_size=batch_size,
            shuffle=False,
            num_workers=num_workers,
            pin_memory=torch.cuda.is_available(),
            drop_last=False,
        ),
        "test": DataLoader(
            datasets["test"],
            batch_size=batch_size,
            shuffle=False,
            num_workers=num_workers,
            pin_memory=torch.cuda.is_available(),
            drop_last=False,
        ),
    }

    return dataloaders, class_to_idx


if __name__ == "__main__":
    print("Testing dataset and DataLoaders...")

    project_root = Path(__file__).resolve().parents[2]

    data_dir = Path(
        "/home/g/.cache/kagglehub/datasets/developerzulkarnain/"
        "48-plant-leaves-datasets/versions/1/"
        "Leaves of 48 Plants Dataset"
    )

    splits_dir = project_root / "model" / "splits"

    loaders, mapping = build_dataloaders(
        data_dir=data_dir,
        splits_dir=splits_dir,
    )

    print(f"\nNumber of classes: {len(mapping)}")

    for split_name, loader in loaders.items():
        images, labels = next(iter(loader))

        print(f"\n{split_name.capitalize()}:")
        print(f"  Images: {len(loader.dataset)}")
        print(f"  Batches: {len(loader)}")
        print(f"  Batch shape: {tuple(images.shape)}")
        print(f"  Labels shape: {tuple(labels.shape)}")
        print(f"  Image dtype: {images.dtype}")
        print(f"  Label dtype: {labels.dtype}")
