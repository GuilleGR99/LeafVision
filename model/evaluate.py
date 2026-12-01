
from __future__ import annotations

import argparse
import csv
import json
from pathlib import Path

import matplotlib.pyplot as plt
import numpy as np
import torch
import torch.nn as nn
from sklearn.metrics import (
    accuracy_score,
    classification_report,
    confusion_matrix,
    f1_score,
    precision_score,
    recall_score,
)
from torchvision.models import mobilenet_v3_small

from data.dataset import build_dataloaders


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(
        description="Evaluate a trained plant classification model."
    )

    parser.add_argument(
        "--data-dir",
        type=Path,
        required=True,
        help="Root directory containing the plant image classes.",
    )
    parser.add_argument(
        "--splits-dir",
        type=Path,
        default=Path("model/splits"),
    )
    parser.add_argument(
        "--model-path",
        type=Path,
        default=Path("model/artifacts/best_model.pth"),
    )
    parser.add_argument(
        "--output-dir",
        type=Path,
        default=Path("model/evaluation"),
    )
    parser.add_argument(
        "--batch-size",
        type=int,
        default=16,
    )
    parser.add_argument(
        "--num-workers",
        type=int,
        default=0,
    )
    parser.add_argument(
        "--num-threads",
        type=int,
        default=4,
    )

    return parser.parse_args()


def load_model(
    checkpoint_path: Path,
    device: torch.device,
    class_to_idx: dict[str, int],
) -> nn.Module:
    if not checkpoint_path.is_file():
        raise FileNotFoundError(
            f"Model checkpoint not found: {checkpoint_path}"
        )

    checkpoint = torch.load(
        checkpoint_path,
        map_location=device,
    )

    if checkpoint.get("architecture") != "mobilenet_v3_small":
        raise ValueError(
            f"Unsupported architecture: {checkpoint.get('architecture')}"
        )

    checkpoint_mapping = checkpoint["class_to_idx"]

    if checkpoint_mapping != class_to_idx:
        raise ValueError(
            "Class mapping mismatch between checkpoint and dataset."
        )

    model = mobilenet_v3_small(weights=None)

    in_features = model.classifier[-1].in_features

    model.classifier[-1] = nn.Linear(
        in_features,
        len(class_to_idx),
    )

    model.load_state_dict(checkpoint["model_state_dict"])
    model = model.to(device)
    model.eval()

    return model


@torch.inference_mode()
def predict(
    model: nn.Module,
    loader: torch.utils.data.DataLoader,
    device: torch.device,
) -> tuple[list[int], list[int], list[float]]:
    predictions = []
    targets = []
    confidences = []

    for images, labels in loader:
        images = images.to(device)

        outputs = model(images)
        probabilities = torch.softmax(outputs, dim=1)

        batch_confidences, batch_predictions = probabilities.max(dim=1)

        predictions.extend(batch_predictions.cpu().tolist())
        targets.extend(labels.tolist())
        confidences.extend(batch_confidences.cpu().tolist())

    return predictions, targets, confidences


def save_classification_report(
    targets: list[int],
    predictions: list[int],
    class_names: list[str],
    output_path: Path,
) -> dict:
    report = classification_report(
        targets,
        predictions,
        labels=list(range(len(class_names))),
        target_names=class_names,
        output_dict=True,
        zero_division=0,
    )

    with output_path.open(
        "w",
        encoding="utf-8",
        newline="",
    ) as file:
        writer = csv.DictWriter(
            file,
            fieldnames=[
                "class",
                "precision",
                "recall",
                "f1-score",
                "support",
            ],
        )
        writer.writeheader()

        for class_name in class_names:
            metrics = report[class_name]

            writer.writerow({
                "class": class_name,
                "precision": metrics["precision"],
                "recall": metrics["recall"],
                "f1-score": metrics["f1-score"],
                "support": metrics["support"],
            })

    return report


def save_confusion_matrix(
    matrix: np.ndarray,
    class_names: list[str],
    output_dir: Path,
) -> None:
    csv_path = output_dir / "confusion_matrix.csv"

    with csv_path.open(
        "w",
        encoding="utf-8",
        newline="",
    ) as file:
        writer = csv.writer(file)
        writer.writerow(["actual/predicted", *class_names])

        for class_name, row in zip(class_names, matrix):
            writer.writerow([class_name, *row.tolist()])

    fig, ax = plt.subplots(figsize=(22, 20))

    image = ax.imshow(
        matrix,
        interpolation="nearest",
        cmap="Blues",
    )

    ax.set_title("Plant Species - Confusion Matrix")
    fig.colorbar(image, ax=ax, fraction=0.046, pad=0.04)

    positions = np.arange(len(class_names))

    ax.set(
        xticks=positions,
        yticks=positions,
        xticklabels=class_names,
        yticklabels=class_names,
        xlabel="Predicted class",
        ylabel="Actual class",
    )

    plt.setp(
        ax.get_xticklabels(),
        rotation=90,
        ha="center",
        fontsize=6,
    )
    plt.setp(
        ax.get_yticklabels(),
        fontsize=6,
    )

    fig.tight_layout()
    fig.savefig(
        output_dir / "confusion_matrix.png",
        dpi=200,
        bbox_inches="tight",
    )
    plt.close(fig)


def get_top_confusions(
    matrix: np.ndarray,
    class_names: list[str],
    limit: int = 20,
) -> list[dict]:
    confusions = []

    for actual_idx in range(len(class_names)):
        for predicted_idx in range(len(class_names)):
            if actual_idx == predicted_idx:
                continue

            count = int(matrix[actual_idx, predicted_idx])

            if count > 0:
                confusions.append({
                    "actual": class_names[actual_idx],
                    "predicted": class_names[predicted_idx],
                    "count": count,
                })

    return sorted(
        confusions,
        key=lambda item: item["count"],
        reverse=True,
    )[:limit]


def main() -> None:
    args = parse_args()

    if args.batch_size < 1 or args.num_threads < 1:
        raise ValueError("Batch size and number of threads must be positive.")

    torch.set_num_threads(args.num_threads)

    data_dir = args.data_dir.expanduser().resolve()
    splits_dir = args.splits_dir.expanduser().resolve()
    model_path = args.model_path.expanduser().resolve()
    output_dir = args.output_dir.expanduser().resolve()

    output_dir.mkdir(parents=True, exist_ok=True)

    device = torch.device(
        "cuda" if torch.cuda.is_available() else "cpu"
    )

    print(f"Device: {device}")

    # Load all splits to recover the class mapping.
    # Only the test DataLoader will be used for evaluation.
    dataloaders, class_to_idx = build_dataloaders(
        data_dir=data_dir,
        splits_dir=splits_dir,
        batch_size=args.batch_size,
        num_workers=args.num_workers,
    )

    test_loader = dataloaders["test"]

    class_names = [
        class_name
        for class_name, index in sorted(
            class_to_idx.items(),
            key=lambda item: item[1],
        )
    ]

    print(f"Number of classes: {len(class_names)}")
    print(f"Test images: {len(test_loader.dataset)}")

    print("\nLoading checkpoint...")
    model = load_model(
        model_path,
        device,
        class_to_idx,
    )

    predictions, targets, confidences = predict(
        model,
        test_loader,
        device,
    )

    # Global metrics.
    accuracy = accuracy_score(targets, predictions)

    macro_precision = precision_score(
        targets,
        predictions,
        average="macro",
        zero_division=0,
    )

    macro_recall = recall_score(
        targets,
        predictions,
        average="macro",
        zero_division=0,
    )

    macro_f1 = f1_score(
        targets,
        predictions,
        average="macro",
        zero_division=0,
    )

    weighted_f1 = f1_score(
        targets,
        predictions,
        average="weighted",
        zero_division=0,
    )

    matrix = confusion_matrix(
        targets,
        predictions,
        labels=list(range(len(class_names))),
    )

    report = save_classification_report(
        targets,
        predictions,
        class_names,
        output_dir / "classification_report.csv",
    )

    save_confusion_matrix(
        matrix,
        class_names,
        output_dir,
    )

    top_confusions = get_top_confusions(
        matrix,
        class_names,
    )

    summary = {
        "model": str(model_path),
        "architecture": "mobilenet_v3_small",
        "checkpoint_epoch": int(
            torch.load(
                model_path,
                map_location="cpu",
            )["epoch"]
        ),
        "num_classes": len(class_names),
        "num_test_images": len(targets),
        "metrics": {
            "accuracy": accuracy,
            "macro_precision": macro_precision,
            "macro_recall": macro_recall,
            "macro_f1": macro_f1,
            "weighted_f1": weighted_f1,
            "mean_confidence": float(np.mean(confidences)),
        },
        "top_confusions": top_confusions,
    }

    summary_path = output_dir / "evaluation_summary.json"

    summary_path.write_text(
        json.dumps(
            summary,
            indent=2,
            ensure_ascii=False,
        ),
        encoding="utf-8",
    )

    print("\nEvaluation results")
    print("------------------")
    print(f"Accuracy:         {accuracy:.4f}")
    print(f"Macro precision:  {macro_precision:.4f}")
    print(f"Macro recall:     {macro_recall:.4f}")
    print(f"Macro F1:         {macro_f1:.4f}")
    print(f"Weighted F1:      {weighted_f1:.4f}")
    print(f"Mean confidence:  {np.mean(confidences):.4f}")

    print("\nMost frequent confusions:")

    for confusion in top_confusions[:10]:
        print(
            f"  {confusion['actual']} -> "
            f"{confusion['predicted']}: "
            f"{confusion['count']}"
        )

    print("\nEvaluation completed.")
    print(f"Summary: {summary_path}")
    print(f"Classification report: "
          f"{output_dir / 'classification_report.csv'}")
    print(f"Confusion matrix: "
          f"{output_dir / 'confusion_matrix.png'}")


if __name__ == "__main__":
    main()
