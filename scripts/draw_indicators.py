"""Build the Minecraft Tab font. All sizes advance ten pixels including padding."""
import json
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/roleplay_status"


def pixel(shape, x, y, n):
    last = n - 1
    middle = n // 2
    cross = x == y or x + y == last
    return (
        True,
        x in (0, last) or y in (0, last),
        x in (middle - 1, middle) or y in (middle - 1, middle),
        y in (middle - 1, middle),
        (x in (1, 2) or y in (1, 2)) and not (x in (1, 2) and y in (1, 2)) if n == 4 else abs(2*x-last) + abs(2*y-last) <= n,
        abs(2*x-last) <= y + 1,
        x >= middle,
        x < middle,
        cross,
        x in (0, last),
        cross or y in (0, last),
        x == 0 or y == last,
    )[shape]


glyphs = [(0xe000, 6, 0), (0xe001, 6, 6)]
for base, size in [(0xe010, 6), (0xe030, 4), (0xe050, 8)]:
    glyphs.extend((base + i, size, i) for i in range(12))
image = Image.new("RGBA", (9 * len(glyphs), 8))
for index, (_, size, shape) in enumerate(glyphs):
    pad = (8 - size) // 2
    for y in range(size):
        for x in range(size):
            if pixel(shape, x, y, size):
                image.putpixel((index * 9 + 1 + pad + x, pad + y), (255, 255, 255, 255))
for size in (4, 6, 8):
    masks = {tuple(pixel(i, x, y, size) for x in range(size) for y in range(size)) for i in range(12)}
    assert len(masks) == 12
image.save(ROOT / "textures/font/indicator.png", optimize=True)
path = ROOT / "font/indicator.json"
data = json.loads(path.read_text())
bitmap, spacing = data["providers"]
bitmap["chars"] = ["".join(chr(code) for code, _, _ in glyphs)]
spacing["advances"]["\ue004"] = 2
path.write_bytes((json.dumps(data, indent=2) + "\n").encode())
