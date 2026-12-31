"""Writes the NeoForge game tests' structure templates: "room", an empty 7 x 5 x 7 space, so a test
that needs a few blocks (a perch and a bird flying to it) keeps everything inside its own bounds,
which the framework keeps loaded and ticking; and "empty", one block, for a test that builds
nothing. The files are plain NBT (gzip), written here without a library.

    py tools/make-test-room.py
"""
import gzip
import struct
from pathlib import Path

OUT = Path(__file__).resolve().parent.parent / "neoforge/src/gametest/resources/data/little_birds_gametest/structure"
TEMPLATES = {"room": (7, 5, 7), "empty": (1, 1, 1)}
DATA_VERSION = 3955  # Minecraft 1.21.1


def tag_name(name):
	raw = name.encode()
	return struct.pack(">H", len(raw)) + raw


def tag_int(name, value):
	return b"\x03" + tag_name(name) + struct.pack(">i", value)


def tag_string(name, value):
	raw = value.encode()
	return b"\x08" + tag_name(name) + struct.pack(">H", len(raw)) + raw


def tag_list(name, kind, payloads):
	return b"\x09" + tag_name(name) + bytes([kind]) + struct.pack(">i", len(payloads)) + b"".join(payloads)


def compound_payload(*tags):
	return b"".join(tags) + b"\x00"


def ints(values):
	return [struct.pack(">i", v) for v in values]


OUT.mkdir(parents=True, exist_ok=True)
for name, size in TEMPLATES.items():
	root = (
		b"\x0a" + tag_name("")
		+ tag_list("size", 3, ints(size))
		+ tag_list("entities", 10, [])
		+ tag_list("blocks", 10, [compound_payload(tag_list("pos", 3, ints((0, 0, 0))), tag_int("state", 0))])
		+ tag_list("palette", 10, [compound_payload(tag_string("id", "minecraft:air"))])
		+ tag_int("DataVersion", DATA_VERSION)
		+ b"\x00"
	)
	with gzip.open(OUT / (name + ".nbt"), "wb") as f:
		f.write(root)
	print("wrote", OUT / (name + ".nbt"))
