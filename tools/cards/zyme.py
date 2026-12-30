"""Zyme in pixels, as the mod draws her (ui/ZMascot.java, ui/MascotSkin.java), with poses of her own for the page's cards.

figure(...) answers a small RGBA picture, one pixel to each of hers, and where in it her feet stand (the middle of
them, the row under them). Nothing is turned or scaled: a pose is drawn, never a picture bent.
"""
import math
import pathlib
import re

from PIL import Image

ROOT = pathlib.Path(__file__).resolve().parents[2]
SKIN = (ROOT / "inventory/src/client/java/dev/zymekoh/kohsinventorytweaks/ui/MascotSkin.java").read_text(encoding="utf-8")


def _part(name):
    body = re.search(r"int\[\] %s = \{(.*?)\};" % name, SKIN, re.S).group(1)
    return [int(value, 16) for value in re.findall(r"0x([0-9A-F]{8})", body)]


HEAD, HOOD, BODY, ARM, LEG = (_part(name) for name in ("HEAD", "HOOD", "BODY", "ARM", "LEG"))
PURPLE, NAVY, PINK, BRIM = HOOD[2], HOOD[18], HOOD[9], HOOD[33]
FACE, CHEEK = HEAD[43], HEAD[51]
TAIL, TAIL_TIP = 0xFF583478, 0xFFE5E5E5
CATCHLIGHT, EYE_TOP, EYE_MID, EYE_SHINE = 0xFFFFF8FF, 0xFF2A1450, 0xFF6A35C2, 0xFFC4A2FF
LOVE_TOP, LOVE_MID, LOVE_SHINE = 0xFF8E2463, 0xFFE0559E, 0xFFFFB8DD
ARC, LID, BLUSH, BLUSH_SOFT = 0xFFD9C2FF, 0xFF8C5BE0, 0xFFF28CC8, 0xFF9C5683
MOUTH, MOUTH_OPEN, TONGUE = 0xFF6E2240, 0xFFD2506E, 0xFFFF8FB0
OUTLINE = 0xFF1A0E28
TAIL_PATH = ((7, 14), (8, 15), (9, 15), (10, 14), (10, 13), (11, 12), (11, 11), (11, 10), (10, 9))
BODY_ROWS, ARM_ROWS = (2, 3, 4, 6, 9), (0, 3, 6, 9)
W, H, OX, OY = 34, 32, 12, 9
FLOOR = OY + 15

"""An arm: pixels from the shoulder to the paw, for the right one (x outwards from her side, y down from the shoulder)."""
ARMS = {
    "down": ((0, 0), (0, 1), (0, 2), (0, 3)),
    "up": ((1, -1), (1, -2), (2, -3), (2, -4)),
    "wave": ((1, -1), (2, -1), (3, -2), (4, -3)),
    "out": ((1, 0), (2, 0), (3, 0), (4, 0)),
    "reach": ((1, 0), (2, -1), (3, -1), (4, -2)),
    "throw": ((1, -1), (2, -2), (2, -3), (1, -4)),
    "ear": ((1, -1), (2, -2), (2, -3), (1, -4)),
    "hold": ((0, 1), (-1, 1), (-2, 0)),
    "push": ((1, 1), (2, 1), (3, 1), (4, 1)),
    "none": (),
}


def _rgba(argb):
    return (argb >> 16 & 255, argb >> 8 & 255, argb & 255, argb >> 24 & 255)


def figure(eyes="open", ears="up", mouth=0, blush=False, left="down", right="down", tail=0, tail_up=True, step=0, bob=0, turn=0,
           legs="stand", mirror=False, soot=0.0, glasses=False):
    """eyes: open wide half closed happy love squeeze dizzy; ears: up perk down; mouth: 0 none, 1 small, 2 open; tail: how far
    its end leans; step: -1 or 1 lifts a foot; turn: the head a pixel to a side; legs: stand hang sit ride; soot: 0 to 1."""
    canvas = {}

    def put(x, y, color):
        if color >> 24 and 0 <= x < W and 0 <= y < H:
            canvas[x, y] = color

    low = {"sit": 2, "ride": 3}.get(legs, 0)
    top = OY + 8 + bob + low
    path = TAIL_PATH if tail_up else TAIL_PATH[:-2]
    for index, (x, y) in enumerate(path):
        put(OX + x + (tail if index >= 4 else 0), OY - 3 + y + bob + low, TAIL_TIP if index >= len(path) - 2 else TAIL)
    if legs in ("stand", "hang"):
        for j in range(3):
            for foot, lifted in ((1, step > 0), (4, step < 0)):
                hang = 1 if legs == "hang" else 0
                side = (-hang if foot == 1 else hang)
                for row in range(2):
                    put(OX + foot + j + side, FLOOR - 2 + row - lifted, LEG[(9 + row) * 4 + j])
    for i, row in enumerate(BODY_ROWS):
        for x in range(1, 7):
            put(OX + x, top + i, BODY[row * 8 + x])
    if legs == "sit":
        # Seated: her feet stretched out in front of her, soles seen.
        for j in range(3):
            for foot in (0, 5):
                put(OX + foot + j, FLOOR - 2, LEG[9 * 4 + j])
                put(OX + foot + j, FLOOR - 1, 0xFFE6D3E4 if j == 1 else LEG[10 * 4 + j])
    elif legs == "ride":
        for j in range(2):
            put(OX + j, FLOOR - 2 + j, LEG[9 * 4])
            put(OX + 7 - j, FLOOR - 2 + j, LEG[9 * 4])
    behind = [side for side in (("left", left), ("right", right)) if side[1] in ("down", "out", "push", "none") or isinstance(side[1], str) and side[1] == "hold"]

    def arm(which, pose):
        points = ARMS[pose] if isinstance(pose, str) else pose
        for index, (dx, dy) in enumerate(points):
            shade = ARM[ARM_ROWS[index % 3] * 3 + 1]
            if index == len(points) - 1:
                shade = 0xFFFDFDFD
            put(OX + 7 + dx if which == "right" else OX - dx, top + dy, shade)

    for which, pose in behind:
        if pose != "hold":
            arm(which, pose)
    _head(put, eyes, ears, mouth, blush, OX + turn, OY + bob + low, glasses)
    for which, pose in (("left", left), ("right", right)):
        if (which, pose) not in behind or pose == "hold":
            arm(which, pose)
    if soot > 0:
        for (x, y), color in list(canvas.items()):
            if (x * 7 + y * 13) % 5 / 5.0 < 0.55 + soot * 0.5:
                r, g, b, _ = _rgba(color)
                k = 1 - 0.72 * soot
                canvas[x, y] = 0xFF000000 | int(r * k) << 16 | int(g * k) << 8 | int(b * k)
        # The whites of her eyes stay.
    image = Image.new("RGBA", (W, H))
    pixels = image.load()
    for (x, y), color in canvas.items():
        pixels[x, y] = _rgba(color)
    for y in range(H):
        for x in range(W):
            if (x, y) not in canvas and any((x + dx, y + dy) in canvas for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                pixels[x, y] = _rgba(OUTLINE)
    if mirror:
        image = image.transpose(Image.Transpose.FLIP_LEFT_RIGHT)
        return image, (W - (OX + 4), FLOOR)
    return image, (OX + 4, FLOOR)


def _head(put, eyes, ears, mouth, blush, hx, hy, glasses):
    for side in range(2):
        column, outward = (1, -1) if side == 0 else (6, 1)
        x, base = hx + column, hy - 1
        if ears == "down":
            for dx, dy, color in ((-outward, 0, PURPLE), (0, 0, PINK), (outward, 0, PURPLE), (2 * outward, 1, PURPLE)):
                put(x + dx, base + dy, color)
        else:
            for dx, color in ((-1, PURPLE), (0, PINK), (1, PURPLE)):
                put(x + dx, base, color)
            put(x, base - 1, PURPLE)
            if ears == "perk":
                put(x, base - 2, PURPLE)
                put(x, base - 1, PINK)
    face = [HOOD[i] if HOOD[i] else HEAD[i] for i in range(64)]
    face[9] = face[14] = NAVY
    face[43] = face[44] = CHEEK
    for side in range(2):
        column = 1 if side == 0 else 5

        def eye(*six):
            for index, color in enumerate(six):
                face[(4 + index // 2) * 8 + column + index % 2] = color

        if eyes in ("open", "wide", "love"):
            love = eyes == "love"
            up, mid = (LOVE_TOP, LOVE_MID) if love else (EYE_TOP, EYE_MID)
            eye(CATCHLIGHT, up, CATCHLIGHT if eyes == "wide" else up, mid, mid, LOVE_SHINE if love else EYE_SHINE)
        elif eyes == "half":
            eye(BRIM, BRIM, EYE_TOP, EYE_TOP, EYE_MID, EYE_SHINE)
        elif eyes == "closed":
            eye(BRIM, BRIM, FACE, FACE, LID, LID)
        elif eyes == "happy":
            eye(BRIM, BRIM, CHEEK, CHEEK, CHEEK, CHEEK)
            peak = column if side == 0 else column + 1
            face[32 + peak] = face[40 + peak - 1] = face[40 + peak + 1] = ARC
        elif eyes == "squeeze":
            eye(BRIM, BRIM, CHEEK, CHEEK, CHEEK, CHEEK)
            outer, inner = (column, column + 1) if side == 0 else (column + 1, column)
            face[32 + outer] = face[40 + inner] = face[48 + outer] = LID
        elif eyes == "dizzy":
            eye(EYE_TOP, EYE_TOP, EYE_SHINE, EYE_TOP, EYE_MID, EYE_SHINE)
    face[57] = face[62] = BLUSH if blush else BLUSH_SOFT
    if mouth:
        face[59] = face[60] = MOUTH_OPEN if mouth == 2 else MOUTH
    for y in range(8):
        for x in range(8):
            put(hx + x, hy + y, face[y * 8 + x])
    if glasses:
        gold = 0xFFE8C468
        for column in (0, 4):
            for dx in range(4):
                put(hx + column + dx, hy + 3, gold)
                put(hx + column + dx, hy + 7, gold)
            for dy in range(4, 7):
                put(hx + column, hy + dy, gold)
        for dy in range(4, 7):
            put(hx + 7, hy + dy, gold)


ASLEEP = (
    "..p.p.....p.p.................",
    "..pip.....pip.................",
    ".ppppppppppppp....pppppp......",
    ".phhnnnnnnnhhp..pppppppppp....",
    ".pnnnnnnnnnnnpppppppppppppp...",
    ".pnnnnnnnnnnnppppppppppppppp..",
    ".pnfffffffffnpppppppppppppqq..",
    ".nffcfcffcfcfnpppppppppppqqqt.",
    ".nfffcffffcffnpppppppppqqqqtt.",
    ".nfbbffmffbbfnqqqqqqqqqqqqttw.",
    "..wwwwfffwwwwqqqqqqqqqqqtttww.",
    "..wsww...wwswwwwqqqqqtttttww..")


def asleep(breath=0, tail=0):
    """Curled up on something warm: her chin on her paws, her back rising with her breath, her tail round her."""
    paint = {"p": 0xFF6B3F91, "q": 0xFF54306F, "i": PINK, "h": 0xFF472665, "n": NAVY, "f": 0xFF5E4C50, "c": ARC, "b": BLUSH, "m": 0xFF8A3A55,
             "w": 0xFFF8F4FA, "s": 0xFFD8C8DC, "t": 0xFF43265C}
    canvas = {}
    for y, line in enumerate(ASLEEP):
        for x, mark in enumerate(line):
            if mark != ".":
                # Her back is what rises; the rest stays where it lies.
                rise = breath if x > 14 and y < 8 else 0
                canvas[x + 1 + (tail if x > 26 and y > 7 else 0), y + 6 - rise] = paint[mark]
                if rise and y == 7:
                    canvas[x + 1, y + 6] = paint[mark]
    image = Image.new("RGBA", (34, 20))
    pixels = image.load()
    for (x, y), color in canvas.items():
        pixels[x, y] = _rgba(color)
    for y in range(20):
        for x in range(34):
            if (x, y) not in canvas and any((x + dx, y + dy) in canvas for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                pixels[x, y] = _rgba(OUTLINE)
    return image, (16, 18)


if __name__ == "__main__":
    poses = [dict(), dict(eyes="happy", ears="perk", mouth=1, blush=True, left="up", right="up"), dict(eyes="wide", ears="perk", right="throw"),
             dict(eyes="squeeze", ears="down", mouth=2, left="ear", right="ear"), dict(legs="sit", eyes="half", left="hold", right="hold"),
             dict(legs="hang", left="up", right="up", eyes="wide", mouth=2), dict(step=1, eyes="open", ears="down", tail=-1), dict(legs="ride", eyes="happy", blush=True, right="wave"),
             dict(eyes="love", ears="perk", blush=True, mouth=1, left="hold", right="hold"), dict(soot=1.0, eyes="wide", ears="down"), dict(glasses=True, legs="sit"),
             dict(right="reach", eyes="open"), dict(eyes="dizzy", ears="down", mouth=2)]
    sheet = Image.new("RGB", (7 * W * 6, 2 * H * 6), (38, 28, 50))
    for index, pose in enumerate(poses):
        picture, _ = figure(**pose)
        big = picture.resize((W * 6, H * 6), Image.Resampling.NEAREST)
        sheet.paste(big, (index % 7 * W * 6, index // 7 * H * 6), big)
    picture, _ = asleep()
    big = picture.resize((180, 144), Image.Resampling.NEAREST)
    sheet.paste(big, (6 * W * 6, H * 6 + 20), big)
    sheet.save("zyme_poses.png")
    print(sheet.size)
