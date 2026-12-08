"""Draws the Yogi Akshar icon: a white Devanagari "ka" on teal with a small sun dot.

Needs Pillow and a Devanagari font (Nirmala UI on Windows).
"""
import os
from PIL import Image, ImageDraw, ImageFont

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, "app", "src", "main", "res")
BG = (46, 196, 182, 255)
FG = (255, 255, 255, 255)
GOLD = (255, 210, 63, 255)
FONTS = [r"C:\Windows\Fonts\Nirmala.ttc", "/usr/share/fonts/truetype/noto/NotoSansDevanagari-Bold.ttf"]
LETTER = "\u0915"


def font(px):
    for f in FONTS:
        if os.path.exists(f):
            for index in (1, 0):  # index 1 is the bold face in Nirmala.ttc
                try:
                    return ImageFont.truetype(f, px, index=index)
                except Exception:
                    pass
    raise SystemExit("no Devanagari font found")


def glyph(size, scale=1.0):
    """Transparent square with the letter in the middle."""
    big = size * 4
    im = Image.new("RGBA", (big, big), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    f = font(int(big * 0.78 * scale))
    box = d.textbbox((0, 0), LETTER, font=f)
    w, h = box[2] - box[0], box[3] - box[1]
    d.text(((big - w) / 2 - box[0], (big - h) / 2 - box[1]), LETTER, font=f, fill=FG)
    r = big * 0.055 * scale
    cx, cy = big / 2 + big * 0.30 * scale, big / 2 + big * 0.27 * scale
    d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=GOLD)
    return im.resize((size, size), Image.LANCZOS)


def legacy(size, round_):
    big = size * 4
    im = Image.new("RGBA", (big, big), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    if round_:
        d.ellipse([0, 0, big - 1, big - 1], fill=BG)
    else:
        d.rounded_rectangle([0, 0, big - 1, big - 1], radius=big // 5, fill=BG)
    im = im.resize((size, size), Image.LANCZOS)
    im.alpha_composite(glyph(size, 0.9))
    return im


def save(im, *parts):
    path = os.path.join(RES, *parts)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    im.save(path, optimize=True)


# adaptive foreground: 108dp at xxxhdpi = 432px, artwork inside the middle 66dp
save(glyph(432, 0.55), "drawable-xxxhdpi", "ic_launcher_fg.png")
for name, px in (("mdpi", 48), ("hdpi", 72), ("xhdpi", 96), ("xxhdpi", 144), ("xxxhdpi", 192)):
    save(legacy(px, False), "mipmap-" + name, "ic_launcher.png")
    save(legacy(px, True), "mipmap-" + name, "ic_launcher_round.png")
legacy(512, False).save(os.path.join(HERE, "icon_preview.png"))
print("icons written")
