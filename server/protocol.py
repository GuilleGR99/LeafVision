"""TCP framing and message serialization for LeafVision.

Messages use a 4-byte unsigned big-endian length followed by the payload.
"""

from __future__ import annotations

import json
import socket
import struct

HEADER_SIZE = 4
MAX_IMAGE_SIZE = 10 * 1024 * 1024  # 10 MiB


class ProtocolError(Exception):
    """Base class for malformed or incomplete protocol messages."""


class InvalidMessageError(ProtocolError):
    """The message has an invalid length or framing."""


class ImageTooLargeError(ProtocolError):
    """The announced image size exceeds the configured limit."""


class ConnectionClosedError(ProtocolError):
    """The peer closed the connection before the message was complete."""


def receive_exact(sock: socket.socket, size: int) -> bytes:
    """Read exactly *size* bytes or raise if the peer disconnects."""
    if size < 0:
        raise InvalidMessageError("A message size cannot be negative.")

    chunks = bytearray()
    while len(chunks) < size:
        chunk = sock.recv(size - len(chunks))
        if not chunk:
            raise ConnectionClosedError("Connection closed during message reception.")
        chunks.extend(chunk)

    return bytes(chunks)


def receive_image(sock: socket.socket) -> bytes:
    """Receive one length-prefixed image payload."""
    header = receive_exact(sock, HEADER_SIZE)
    (image_size,) = struct.unpack("!I", header)

    if image_size == 0:
        raise InvalidMessageError("The image payload is empty.")
    if image_size > MAX_IMAGE_SIZE:
        raise ImageTooLargeError(
            f"Image size ({image_size} bytes) exceeds {MAX_IMAGE_SIZE} bytes."
        )

    return receive_exact(sock, image_size)


def send_message(sock: socket.socket, payload: bytes) -> None:
    """Send a payload preceded by its 4-byte length."""
    if len(payload) > 0xFFFFFFFF:
        raise ValueError("Payload is too large for the protocol header.")

    sock.sendall(struct.pack("!I", len(payload)))
    sock.sendall(payload)


def send_json(sock: socket.socket, data: dict) -> None:
    """Serialize *data* as UTF-8 JSON and send it as a framed message."""
    payload = json.dumps(
        data,
        ensure_ascii=False,
        separators=(",", ":"),
    ).encode("utf-8")
    send_message(sock, payload)
