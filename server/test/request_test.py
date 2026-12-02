import json
import socket
import struct
from pathlib import Path

IMAGE_PATH = Path("./test_images/leaf.jpg")
HOST = "127.0.0.1"
PORT = 5001

def receive_exact(sock, size):
    data = bytearray()
    while len(data) < size:
        chunk = sock.recv(size - len(data))
        if not chunk:
            raise ConnectionError("Conexión cerrada antes de recibir todos los datos")
        data.extend(chunk)
    return bytes(data)

image_data = IMAGE_PATH.read_bytes()

with socket.create_connection((HOST, PORT), timeout=30) as sock:
    # Enviar longitud y contenido de la imagen
    sock.sendall(struct.pack("!I", len(image_data)))
    sock.sendall(image_data)

    # Recibir respuesta JSON
    response_length = struct.unpack("!I", receive_exact(sock, 4))[0]
    response_data = receive_exact(sock, response_length)

response = json.loads(response_data.decode("utf-8"))

print(json.dumps(response, indent=4, ensure_ascii=False))