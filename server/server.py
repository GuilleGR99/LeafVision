"""Sequential local TCP server for the LeafVision plant classifier."""

from __future__ import annotations

import argparse
import io
import logging
import socket
import tempfile
import warnings
from pathlib import Path
from typing import Any

from PIL import Image, UnidentifiedImageError

from model.inference import PlantClassifier

from .protocol import (
    ConnectionClosedError,
    ImageTooLargeError,
    InvalidMessageError,
    receive_image,
    send_json,
)

HOST = "127.0.0.1"
PORT = 5000
CONFIDENCE_THRESHOLD = 0.70
CLIENT_TIMEOUT_SECONDS = 30

LOGGER = logging.getLogger("leafvision.server")


class UnsupportedImageFormatError(Exception):
    """The uploaded image is not a supported JPEG or PNG."""


class InvalidImageError(Exception):
    """The uploaded bytes do not represent a readable image."""


def validate_image(image_bytes: bytes) -> str:
    """Validate image content and return its temporary-file suffix.

    Validation is based on the decoded image format, not the file extension
    supplied by the client (the protocol does not transmit a filename).
    """
    try:
        with warnings.catch_warnings():
            warnings.simplefilter("error", Image.DecompressionBombWarning)
            with Image.open(io.BytesIO(image_bytes)) as image:
                image_format = image.format
                if image_format not in {"JPEG", "PNG"}:
                    raise UnsupportedImageFormatError(
                        "Only JPEG and PNG images are supported."
                    )
                image.verify()
    except UnsupportedImageFormatError:
        raise
    except (
        UnidentifiedImageError,
        OSError,
        SyntaxError,
        ValueError,
        Image.DecompressionBombError,
        Image.DecompressionBombWarning,
    ) as error:
        raise InvalidImageError("The uploaded image is invalid or corrupted.") from error

    return ".jpg" if image_format == "JPEG" else ".png"


def _error_response(code: str, message: str) -> dict[str, Any]:
    return {
        "success": False,
        "error": code,
        "message": message,
    }


def process_image(image_bytes: bytes, classifier: PlantClassifier) -> dict[str, Any]:
    """Validate, temporarily persist and classify one image.

    The temporary file is removed on success and on every processing error.
    """
    suffix = validate_image(image_bytes)
    temporary_path: Path | None = None

    try:
        with tempfile.NamedTemporaryFile(
            mode="wb",
            suffix=suffix,
            prefix="leafvision_",
            delete=False,
        ) as temporary_file:
            temporary_file.write(image_bytes)
            temporary_path = Path(temporary_file.name)

        result = classifier.predict(
            temporary_path,
            confidence_threshold=CONFIDENCE_THRESHOLD,
        )

        if not result.get("success"):
            return _error_response(
                "INTERNAL_ERROR",
                "No ha sido posible procesar la imagen.",
            )

        if not result.get("accepted"):
            return _error_response(
                "LOW_CONFIDENCE",
                "No ha sido posible identificar la planta.",
            )

        # Provisional contract until species metadata is implemented:
        # class_id contains the model's class label (e.g. "Amla").
        return {
            "success": True,
            "class_id": result["species"],
            "confidence": float(result["confidence"]),
        }

    finally:
        if temporary_path is not None:
            try:
                temporary_path.unlink(missing_ok=True)
            except OSError:
                LOGGER.exception("Could not remove temporary image: %s", temporary_path)


def handle_client(
    client_socket: socket.socket,
    client_address: tuple[str, int],
    classifier: PlantClassifier,
) -> None:
    """Handle one request and send exactly one JSON response."""
    LOGGER.info("Connection from %s:%s", *client_address)
    client_socket.settimeout(CLIENT_TIMEOUT_SECONDS)

    try:
        try:
            image_bytes = receive_image(client_socket)
        except ImageTooLargeError:
            response = _error_response(
                "IMAGE_TOO_LARGE",
                "La imagen supera el tamaño máximo permitido de 10 MB.",
            )
        except InvalidMessageError:
            response = _error_response(
                "INVALID_IMAGE",
                "La solicitud contiene una imagen vacía o un mensaje no válido.",
            )
        else:
            try:
                response = process_image(image_bytes, classifier)
            except UnsupportedImageFormatError:
                response = _error_response(
                    "UNSUPPORTED_FORMAT",
                    "El formato de imagen no está admitido. Utilice JPG o PNG.",
                )
            except InvalidImageError:
                response = _error_response(
                    "INVALID_IMAGE",
                    "El archivo recibido no es una imagen válida.",
                )
            except Exception:
                LOGGER.exception("Unexpected error while processing image")
                response = _error_response(
                    "INTERNAL_ERROR",
                    "Se ha producido un error interno durante el procesamiento.",
                )

        send_json(client_socket, response)

    except (ConnectionClosedError, TimeoutError, socket.timeout) as error:
        LOGGER.warning("Incomplete request from %s:%s: %s", *client_address, error)
    except OSError:
        LOGGER.exception("Socket error while handling %s:%s", *client_address)
    finally:
        client_socket.close()
        LOGGER.info("Connection closed: %s:%s", *client_address)


def serve_forever(
    host: str = HOST,
    port: int = PORT,
    classifier: PlantClassifier | None = None,
) -> None:
    """Load the model once and serve clients sequentially until interrupted."""
    if classifier is None:
        LOGGER.info("Loading plant classification model...")
        classifier = PlantClassifier()

    with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as server_socket:
        server_socket.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
        server_socket.bind((host, port))
        server_socket.listen()

        LOGGER.info("LeafVision server listening on %s:%s", host, port)

        while True:
            try:
                client_socket, client_address = server_socket.accept()
            except InterruptedError:
                continue
            handle_client(client_socket, client_address, classifier)


def main() -> None:
    parser = argparse.ArgumentParser(description="LeafVision local TCP server")
    parser.add_argument("--host", default=HOST, help="Address to bind (default: 127.0.0.1)")
    parser.add_argument("--port", type=int, default=PORT, help="TCP port (default: 5000)")
    parser.add_argument(
        "--log-level",
        default="INFO",
        choices=("DEBUG", "INFO", "WARNING", "ERROR"),
        help="Logging verbosity",
    )
    args = parser.parse_args()

    logging.basicConfig(
        level=getattr(logging, args.log_level),
        format="%(asctime)s [%(levelname)s] %(name)s: %(message)s",
    )

    try:
        serve_forever(args.host, args.port)
    except KeyboardInterrupt:
        LOGGER.info("Shutdown requested")


if __name__ == "__main__":
    main()
