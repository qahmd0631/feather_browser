#!/usr/bin/env python3
"""Generate AGEN Browser launcher and in-app logo assets from one source image."""

from argparse import ArgumentParser
from pathlib import Path

from PIL import Image, ImageDraw, ImageOps


ROOT = Path(__file__).resolve().parents[1]
RES = ROOT / "app" / "src" / "main" / "res"
DEFAULT_SOURCE = RES / "drawable-nodpi" / "agen_brand_logo.webp"

MIPMAP_SIZES = {
    "mipmap-mdpi": 48,
    "mipmap-hdpi": 72,
    "mipmap-xhdpi": 96,
    "mipmap-xxhdpi": 144,
    "mipmap-xxxhdpi": 192,
}


def fit_with_margin(image: Image.Image, size: int, margin_ratio: float) -> Image.Image:
    content_size = round(size * (1 - margin_ratio * 2))
    fitted = ImageOps.contain(image.convert("RGB"), (content_size, content_size), Image.Resampling.LANCZOS)
    canvas = Image.new("RGB", (size, size), (0, 0, 0))
    offset = ((size - fitted.width) // 2, (size - fitted.height) // 2)
    canvas.paste(fitted, offset)
    return canvas


def round_icon(image: Image.Image, size: int) -> Image.Image:
    icon = fit_with_margin(image, size, 0.04).convert("RGBA")
    mask = Image.new("L", (size, size), 0)
    ImageDraw.Draw(mask).ellipse((0, 0, size - 1, size - 1), fill=255)
    icon.putalpha(mask)
    return icon


def adaptive_foreground(image: Image.Image) -> Image.Image:
    canvas = Image.new("RGBA", (432, 432), (0, 0, 0, 0))
    logo = ImageOps.contain(image.convert("RGBA"), (264, 264), Image.Resampling.LANCZOS)
    canvas.alpha_composite(logo, ((432 - logo.width) // 2, (432 - logo.height) // 2))
    return canvas


def save_webp(image: Image.Image, path: Path) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    image.save(path, "WEBP", lossless=True, method=6)


def main() -> None:
    parser = ArgumentParser()
    parser.add_argument("source", nargs="?", type=Path, default=DEFAULT_SOURCE)
    args = parser.parse_args()

    source_path = args.source.resolve()
    if not source_path.is_file():
        parser.error(f"Source image not found: {source_path}")

    with Image.open(source_path) as source:
        source.load()
        for directory, size in MIPMAP_SIZES.items():
            save_webp(fit_with_margin(source, size, 0.04), RES / directory / "ic_launcher.webp")
            save_webp(round_icon(source, size), RES / directory / "ic_launcher_round.webp")

        save_webp(adaptive_foreground(source), RES / "drawable" / "ic_launcher_foreground.webp")

        app_logo = ImageOps.contain(source.convert("RGBA"), (512, 512), Image.Resampling.LANCZOS)
        save_webp(app_logo, DEFAULT_SOURCE)


if __name__ == "__main__":
    main()
