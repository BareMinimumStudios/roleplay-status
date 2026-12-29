"""Draw the project's pixel emblem, typeset banner, and screenshot comparison."""
import argparse
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parents[1]
BRAND = ROOT / "docs" / "branding"
MEDIA = ROOT / "docs" / "media"
CHARCOAL = "#1A1A1A"
IVORY = "#F2F2F2"



INK = "#000000"
WHITE = "#FFFFFF"


def emblem():
    image = Image.new("RGB", (32, 32), INK)
    draw = ImageDraw.Draw(image)
    draw.rounded_rectangle((3, 4, 28, 23), radius=4, fill=WHITE)
    draw.polygon([(7, 22), (7, 28), (14, 22)], fill=WHITE)
    draw.polygon([(8, 14), (10, 12), (14, 16), (21, 9),
                  (23, 11), (14, 20)], fill=INK)
    return image


def svg_for(image):
    lines = ['<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 32 32" shape-rendering="crispEdges">']
    for y in range(32):
        start = 0
        while start < 32:
            color = image.getpixel((start, y))
            end = start + 1
            while end < 32 and image.getpixel((end, y)) == color:
                end += 1
            hex_color = "#{:02x}{:02x}{:02x}".format(*color)
            lines.append(f'  <rect x="{start}" y="{y}" width="{end-start}" height="1" fill="{hex_color}"/>')
            start = end
    return "\n".join(lines + ["</svg>", ""])


GLYPHS = {
    "modrinth": (124, 198, 443, 357, 349, 85, 443, 198, 124),
    "curseforge": (511, 255, 126, 60, 56, 124, 206, 391, 0),
    "guide": (0, 495, 313, 273, 273, 273, 471, 56, 0),
    "source": (0, 8, 76, 146, 273, 146, 100, 32, 0),
    "community": (0, 511, 257, 341, 257, 495, 112, 96, 0),
}


def buttons(bold):
    for key, width in zip(GLYPHS, (126, 145, 97, 108, 144), strict=True):
        image = Image.new("RGB", (width, 30), INK)
        draw = ImageDraw.Draw(image)
        draw.rectangle((0, 0, 29, 29), fill=WHITE)
        for y, row in enumerate(GLYPHS[key]):
            for x in range(9):
                if row & (256 >> x):
                    draw.rectangle((6 + x*2, 6 + y*2, 7 + x*2, 7 + y*2), fill=INK)
        draw.text(((width + 30)//2, 15), key.upper(), font=bold(12), fill=WHITE, anchor="mm")
        image.save(BRAND / f"{key}.webp", lossless=True, method=6)


def banner(mark, bold):
    image = Image.new("RGB", (1800, 480), INK)
    draw = ImageDraw.Draw(image)
    font = bold(148)
    title = "Roleplay Status"
    left, top, right, bottom = draw.textbbox((0, 0), title, font=font)
    start = (image.width - (right - left) - 288) // 2
    image.paste(mark.resize((256, 256), Image.Resampling.NEAREST), (start, 120))
    draw.text((start + 288 - left, 240 - (top + bottom)//2), title, font=font, fill=WHITE)
    return image


def comparison(regular, bold):
    rows = [
        ("Standard indicators", "Colorblind mode off · status labels off", "tab-standard-original.webp"),
        ("Out of Character", "Colorblind mode + labels · outline square", "tab-colorblind-ooc-original.webp"),
        ("Open to RP", "Colorblind mode + labels · plus shape", "tab-colorblind-open-rp-original.webp"),
    ]
    captures = [Image.open(MEDIA / filename).convert("RGB") for _, _, filename in rows]
    width = max(capture.width for capture in captures) + 84
    height = 115 + sum(capture.height + 108 for capture in captures)
    image = Image.new("RGB", (width, height), CHARCOAL)
    draw = ImageDraw.Draw(image)
    draw.text((28, 23), "Tab indicators", font=bold(36), fill=IVORY)
    draw.text((30, 73), "Minecraft screenshots", font=regular(20), fill=IVORY)
    top = 111
    for (title, subtitle, _), capture in zip(rows, captures):
        bottom = top + capture.height + 90
        draw.rounded_rectangle((18, top, width - 18, bottom), radius=8, fill="#242424")
        draw.text((40, top + 9), title, font=bold(25), fill=IVORY)
        draw.text((40, top + 42), subtitle, font=regular(19), fill="#CCCCCC")
        image.paste(capture, ((width - capture.width) // 2, top + 70))
        top = bottom + 18
    return image


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--font-dir", type=Path, default=Path("C:/Windows/Fonts"))
    args = parser.parse_args()
    def regular(size):
        return ImageFont.truetype(str(args.font_dir / "segoeui.ttf"), size)
    def bold(size):
        return ImageFont.truetype(str(args.font_dir / "segoeuib.ttf"), size)
    mark = emblem()
    (BRAND / "roleplay-status.svg").write_text(svg_for(mark), encoding="utf-8")
    mark.resize((512, 512), Image.Resampling.NEAREST).save(BRAND / "roleplay-status.webp", lossless=True, method=6, exact=True)
    mark.resize((128, 128), Image.Resampling.NEAREST).save(
        ROOT / "src/main/resources/assets/roleplay_status/icon.png", optimize=True
    )

    buttons(bold)
    banner(mark, bold).save(BRAND / "roleplay-status-banner.webp", lossless=True, method=6, exact=True)
    comparison(regular, bold).save(MEDIA / "tab-accessibility-comparison.webp", lossless=True, method=6, exact=True)


if __name__ == "__main__":
    main()
