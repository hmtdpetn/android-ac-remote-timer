from pathlib import Path

from PIL import Image, ImageFilter, ImageStat


ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "app/src/main/res/drawable-nodpi/smart_remote_icon_master.png"
PADDED = ROOT / "app/src/main/res/drawable-nodpi/smart_remote_icon_padded.png"
LEGACY = ROOT / "app/src/main/res/mipmap/ic_launcher.png"
CANVAS_SIZE = 1024
ARTWORK_SCALE = 0.76
FEATHER_PX = 36


def average_corner_color(image: Image.Image) -> tuple[int, int, int, int]:
    sample = 72
    boxes = (
        (0, 0, sample, sample),
        (image.width - sample, 0, image.width, sample),
        (0, image.height - sample, sample, image.height),
        (image.width - sample, image.height - sample, image.width, image.height),
    )
    pixels = Image.new("RGB", (sample * 2, sample * 2))
    for index, box in enumerate(boxes):
        corner = image.crop(box).convert("RGB")
        pixels.paste(corner, ((index % 2) * sample, (index // 2) * sample))
    mean = tuple(round(value) for value in ImageStat.Stat(pixels).mean)
    return mean + (255,)


def main() -> None:
    source = Image.open(SOURCE).convert("RGBA")
    background = average_corner_color(source)
    canvas = Image.new("RGBA", (CANVAS_SIZE, CANVAS_SIZE), background)

    artwork_size = round(CANVAS_SIZE * ARTWORK_SCALE)
    artwork = source.resize((artwork_size, artwork_size), Image.Resampling.LANCZOS)
    offset = (CANVAS_SIZE - artwork_size) // 2

    mask = Image.new("L", (artwork_size, artwork_size), 255)
    inner = Image.new("L", (artwork_size - FEATHER_PX * 2,
                             artwork_size - FEATHER_PX * 2), 255)
    mask = Image.new("L", (artwork_size, artwork_size), 0)
    mask.paste(inner, (FEATHER_PX, FEATHER_PX))
    mask = mask.filter(ImageFilter.GaussianBlur(FEATHER_PX / 2))

    canvas.paste(artwork, (offset, offset), mask)
    canvas.convert("RGB").save(PADDED, "PNG", optimize=True)
    canvas.convert("RGB").save(LEGACY, "PNG", optimize=True)
    print(f"Generated {PADDED}")
    print(f"Generated {LEGACY}")


if __name__ == "__main__":
    main()
