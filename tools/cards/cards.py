"""The page's cards: each one is an inventory. Zyme does something in front of its slots, the title is written where an
item writes its own, and the big slot on the right has the game as it was filmed with the mod.

    python cards.py <folder of the takes> <folder for the cards> [names...]

Everything but the title and what was filmed is on one grid, nine screen pixels to one of the game's textures: the panel,
the slots, the items, the hotbar and Zyme. The textures and the letters are read from the game's jar.
"""
import io
import json
import math
import pathlib
import sys
import zipfile

from PIL import Image, ImageChops, ImageDraw

import zyme

ROOT = pathlib.Path(__file__).resolve().parents[2]
JAR = zipfile.ZipFile(pathlib.Path.home() / ".gradle/caches/fabric-loom/26.2/minecraft-client.jar")
DOT, W, H = 9, 160, 39
FLOOR = 36
PANE = (97, 3, 60, 33)
CROSS = 4
TIME = 90

# The owner's own inventory, as the mod paints it: his violet frame and the game's slots; and the box an item's name is written in.
FACE, LIGHT, DARK, EDGE, WELL = 0x8746C4, 0xA257E6, 0x4B2278, 0x05030A, 0x8B8B8B
SLOT_DARK, SLOT_LIGHT = 0x373737, 0xFFFFFF
TOOLTIP, RIM_TOP, RIM_FOOT = 0x100010, 0x7A3DF0, 0x3B1690
GLASS = 0x8B8B8B


def rgb(value, alpha=255):
    return (value >> 16 & 255, value >> 8 & 255, value & 255, alpha)


_CACHE = {}


def texture(path):
    if path not in _CACHE:
        with JAR.open("assets/minecraft/textures/" + path + ".png") as file:
            _CACHE[path] = Image.open(io.BytesIO(file.read())).convert("RGBA")
    return _CACHE[path].copy()


def item(name):
    picture = texture("item/" + name)
    return picture.crop((0, 0, 16, 16))


def cube(top, side, front=None, size=16):
    """A block as an item: its three faces, the way the inventory shows it, drawn at {size} dots and never stretched."""
    top, left, right = (texture("block/" + name).crop((0, 0, 16, 16)) for name in (top, side, front or side))
    out = Image.new("RGBA", (size, size))
    pixels = out.load()
    half, lid, tall = size / 2, size / 4, size * 9 / 16
    for y in range(size):
        for x in range(size):
            # The lid is a diamond twice as wide as it is high; the sides hang from its two lower edges.
            across, down = (x + 0.5 - half) / size, y / (size / 2)
            a, b = across + down, down - across
            if 0 <= a < 1 and 0 <= b < 1:
                pixels[x, y] = top.getpixel((int(a * 16), int(b * 16)))
                continue
            far = x if x < half else size - 1 - x
            rise = (y - (lid + 0.5 + far * 0.5)) / tall
            if 0 <= rise < 1:
                face, light, along = (left, 0.8, x / half) if x < half else (right, 0.6, (x - half) / half)
                c = face.getpixel((min(15, int(along * 16)), min(15, int(rise * 16))))
                pixels[x, y] = tuple(int(v * light) for v in c[:3]) + (c[3],)
    return out


def endermite(step):
    """The bug itself, seen from its side and running to the right: the four pieces of the game's own model, each one up when the next is down."""
    skin = texture("entity/endermite/endermite")
    pieces = ((0, 18, 2, 1, 1), (2, 14, 3, 1, 1), (4, 5, 4, 5, 0), (14, 0, 3, 2, 1))
    out = Image.new("RGBA", (22, 12))
    for order, (at, v, high, deep, lift) in enumerate(pieces):
        body = dimmed(skin.crop((0, v + deep, deep, v + deep + high)).resize((deep * 2, high * 2), Image.Resampling.NEAREST), 1.75 if order % 2 else 1.4)
        y = 11 - high * 2 - (1 if (order + step) % 2 else 0)
        for dx, dy in ((0, 1), (2, 1), (1, 0), (1, 2)):
            out.alpha_composite(tinted(body, 0x140820), (at + dx, y - 1 + dy))
        out.alpha_composite(body, (at + 1, y))
        if order == 3:
            out.putpixel((at + 3, y + 2), rgb(0xF7D6FF))
            out.putpixel((at + 4, y + 2), rgb(0xD070FF))
    return out


def tinted(picture, color, alpha=1.0):
    """A picture as a shadow of light: one colour, its own shape."""
    shape = picture.getchannel("A").point(lambda v: int(v * alpha))
    out = Image.new("RGBA", picture.size, rgb(color, 0))
    out.putalpha(shape)
    return out


def dimmed(picture, light):
    r, g, b, a = picture.split()
    return Image.merge("RGBA", (*(band.point(lambda v: min(255, int(v * light))) for band in (r, g, b)), a))


# The game's own letters. --------------------------------------------------------------------------

ASCII = texture("font/ascii")


def glyph(letter):
    code = ord(letter)
    size = ASCII.width // 16
    box = (code % 16 * size, code // 16 * size)
    picture = ASCII.crop((*box, box[0] + size, box[1] + size))
    wide = max((x for x in range(size) for y in range(size) if picture.getpixel((x, y))[3] > 40), default=-1) + 1
    return picture, (4 if letter == " " else wide + 1)


def written(text, color=0xFFFFFF):
    """A line in the game's font, with its shadow (a quarter of its light, as the game has it), one pixel to a dot."""
    width = sum(glyph(letter)[1] for letter in text)
    out = Image.new("RGBA", (width + 1, 10))
    for shade, (dx, dy) in ((color >> 2 & 0x3F3F3F, (1, 1)), (color, (0, 0))):
        x = 0
        for letter in text:
            picture, wide = glyph(letter)
            out.alpha_composite(tinted(picture, shade), (x + dx, dy)) if x + dx + picture.width <= out.width else out.paste(tinted(picture, shade), (x + dx, dy), picture)
            x += wide
    return out


def box(lines, dot, accent=None, colors=None):
    """The game's box for an item's name, at {dot} screen pixels to one of its own."""
    texts = [written(line, colors[index] if colors else 0xFFFFFF) for index, line in enumerate(lines)]
    width = max(text.width for text in texts) + 7
    height = 10 * len(texts) + 6
    out = Image.new("RGBA", (width + 2, height + 2))
    draw = ImageDraw.Draw(out)
    draw.rectangle((1, 0, width, height + 1), fill=rgb(TOOLTIP))
    draw.rectangle((0, 1, width + 1, height), fill=rgb(TOOLTIP))
    for y in range(1, height + 1):
        part = (y - 1) / max(1, height - 1)
        color = tuple(int(a + (b - a) * part) for a, b in zip(rgb(accent or RIM_TOP), rgb(RIM_FOOT)))
        for x in ((1, width) if y not in (1, height) else range(1, width + 1)):
            out.putpixel((x, y), color)
    for index, text in enumerate(texts):
        out.alpha_composite(text, (5 + (width - 7 - text.width) // 2, 5 + index * 10))
    return out.resize((out.width * dot, out.height * dot), Image.Resampling.NEAREST)


# A card. ---------------------------------------------------------------------------------------------

def panel(draw):
    """An inventory's panel, edge to edge."""
    right, bottom = W - 1, H - 1
    draw.rectangle((0, 0, right, bottom), fill=rgb(EDGE))
    draw.rectangle((1, 1, right - 1, bottom - 1), fill=rgb(FACE))
    draw.line((1, 1, right - 2, 1), fill=rgb(LIGHT))
    draw.line((1, 1, 1, bottom - 2), fill=rgb(LIGHT))
    draw.line((2, bottom - 1, right - 1, bottom - 1), fill=rgb(DARK))
    draw.line((right - 1, 2, right - 1, bottom - 1), fill=rgb(DARK))


def well(draw, x, y, width, height, floor=WELL):
    draw.rectangle((x, y, x + width - 1, y + height - 1), fill=rgb(SLOT_LIGHT))
    draw.rectangle((x, y, x + width - 2, y + height - 2), fill=rgb(SLOT_DARK))
    draw.rectangle((x + 1, y + 1, x + width - 2, y + height - 2), fill=rgb(floor))


class Frame:
    def __init__(self, card, index):
        self.card, self.index, self.count = card, index, card.frames
        self.t = index / card.frames
        self.image = Image.new("RGBA", (W, H))
        self.draw = ImageDraw.Draw(self.image)
        panel(self.draw)

    def slot(self, x, y, lit=False, floor=None):
        well(self.draw, x, y, 18, 18, floor if floor is not None else 0xC5C5C5 if lit else WELL)

    def slots(self, columns=5, rows=2, x=3, lit=()):
        for row in range(rows):
            for column in range(columns):
                self.slot(x + column * 18, 2 + row * 18, (column, row) in lit)

    def paste(self, picture, x, y, alpha=1.0):
        x, y = int(round(x)), int(round(y))
        if alpha < 1.0:
            picture = picture.copy()
            picture.putalpha(picture.getchannel("A").point(lambda v: int(v * alpha)))
        layer = Image.new("RGBA", (W, H))
        layer.paste(picture, (x, y))
        self.image.alpha_composite(layer)

    def item(self, name, x, y, alpha=1.0):
        self.paste(name if isinstance(name, Image.Image) else item(name), x, y, alpha)

    def dot(self, x, y, color, alpha=255):
        x, y = int(round(x)), int(round(y))
        if 0 <= x < W and 0 <= y < H:
            if alpha >= 255:
                self.image.putpixel((x, y), rgb(color))
            else:
                old = self.image.getpixel((x, y))
                new = rgb(color)
                part = alpha / 255
                self.image.putpixel((x, y), tuple(int(o * (1 - part) + n * part) for o, n in zip(old[:3], new[:3])) + (255,))

    def zyme(self, x, y=FLOOR, away=False, ghost=None, **pose):
        """{left} and {right} are the arms on that side of the picture; {away}: her tail is on the left. {ghost}: only her shape, in a colour."""
        if away:
            pose["left"], pose["right"] = pose.get("right", "down"), pose.get("left", "down")
            pose["mirror"] = True
            pose["turn"] = -pose.get("turn", 0)
            pose["step"] = -pose.get("step", 0)
        picture, (footX, footY) = zyme.figure(**pose)
        if ghost:
            picture = tinted(picture, ghost[0], ghost[1])
        self.paste(picture, round(x) - footX, round(y) - footY)

    def smoke(self, x, y, age):
        """A puff of the game's own, from new (0) to gone (7)."""
        if 0 <= age <= 7:
            self.paste(texture("particle/generic_%d" % (7 - age)), x, y)

    def chips(self, name, x, y, age, wide=24):
        """What a block throws when it is hit: small squares of its own texture that jump and fall."""
        skin = texture("block/" + name)
        for k in range(7):
            u, v = (k * 5 + 1) % 14, (k * 3 + 2) % 14
            across = (k * 7) % wide
            rise = (3 + k % 3) * age - age * age * 1.1
            self.paste(skin.crop((u, v, u + 2, v + 2)), x + across + (across - wide / 2) * age * 0.08, y - rise)

    def heart(self, x, y, color=0xF2559E):
        for row, line in enumerate((".x.x.", "xxxxx", "xxxxx", ".xxx.", "..x..")):
            for column, mark in enumerate(line):
                if mark == "x":
                    self.dot(x + column, y + row, 0xFFB8DD if (row, column) == (1, 1) else color)

    def key(self, x, y, letter, down=False, lit=False):
        """A key of the keyboard, from the game's own button."""
        button = texture("gui/sprites/widget/button_highlighted" if lit or down else "gui/sprites/widget/button")
        size = 14
        face = Image.new("RGBA", (size, size))
        for fx in (0, 1):
            for fy in (0, 1):
                part = button.crop((0 if fx == 0 else button.width - 7, 0 if fy == 0 else button.height - 7, 7 if fx == 0 else button.width, 7 if fy == 0 else button.height))
                face.paste(part, (fx * 7, fy * 7))
        self.paste(face, x, y + (1 if down else 0))
        text, wide = glyph(letter)
        for shade, d in ((0x3F3F2A if lit or down else 0x3F3F3F, 1), (0xFFFFA0 if lit or down else 0xFFFFFF, 0)):
            self.paste(tinted(text, shade), x + (size - wide + 1) // 2 + d, y + 3 + d + (1 if down else 0))

    def pointer(self, x, y):
        rows = ("x", "xx", "xox", "xoox", "xooox", "xoooox", "xoooxxx", "xoxox", "xx.xox", "x...xx")
        for row, line in enumerate(rows):
            for column, mark in enumerate(line):
                if mark != ".":
                    self.dot(x + column, y + row, 0x05030A if mark == "x" else 0xFFFFFF)


ARROW = ("x", "xx", "xox", "xoox", "xooox", "xoooox", "xooooox", "xoooooox", "xooooooox", "xoooooxxxx", "xooxoox", "xox.xoox", "xx..xoox", "x....xoox", ".....xxx")


def pointed(picture, path):
    """The system's pointer, where it was: a screenshot never has it. Film.java writes the place beside each take."""
    path = pathlib.Path(path)
    name, _, index = path.stem.rpartition("_")
    places = path.with_name(name + ".json")
    if not places.exists():
        return
    seen = json.loads(places.read_text(encoding="utf-8"))
    x, y = seen[min(int(index), len(seen) - 1)]
    if x < 0:
        return
    for row, line in enumerate(ARROW):
        for column, mark in enumerate(line):
            if mark != ".":
                box_ = (x + column * 2, y + row * 2, x + column * 2 + 1, y + row * 2 + 1)
                ImageDraw.Draw(picture).rectangle(box_, fill=(0, 0, 0) if mark == "x" else (255, 255, 255))


class Card:
    def __init__(self, name, title, act, takes, frames=26, crop=None, still=False, at=(74, None), dot=6, accent=None, drawn=None):
        self.name, self.title, self.act, self.takes, self.frames = name, title, act, takes, frames
        self.crop, self.still, self.at, self.dot, self.accent, self.drawn = crop, still, at, dot, accent, drawn
        self.board = box(title, dot, accent)

    def frame(self, index):
        frame = Frame(self, index)
        clean = frame.image.copy()
        self.act(frame)
        if self.act is not painting:
            # Whoever walks off goes behind the big slot, and nothing of them shows round its edge.
            edge = PANE[0] - 1
            frame.image.paste(clean.crop((edge, 0, W, H)), (edge, 0))
        image = frame.image.convert("RGB").resize((W * DOT, H * DOT), Image.Resampling.NEAREST)
        middle, top = self.at
        # Never under the big slot: a title is read whole.
        x = min(int(middle * DOT - self.board.width / 2), (PANE[0] - 1) * DOT - self.board.width)
        y = int(H * DOT / 2 - self.board.height / 2) if top is None else int(top * DOT)
        image.paste(self.board, (x, y + int(round(math.sin(frame.t * math.tau) * 0.0))), self.board)
        self.pane(image, index)
        return image

    def pane(self, image, index):
        """What was filmed, sunk into the panel as everything in an inventory is."""
        x, y, width, height = PANE
        draw = ImageDraw.Draw(image)
        d = DOT
        draw.rectangle((x * d, y * d, (x + width) * d - 1, (y + height) * d - 1), fill=rgb(SLOT_LIGHT)[:3])
        draw.rectangle((x * d, y * d, (x + width - 1) * d - 1, (y + height - 1) * d - 1), fill=rgb(SLOT_DARK)[:3])
        image.paste(self.shown(index), ((x + 1) * d, (y + 1) * d))

    def shown(self, index):
        if self.drawn:
            return self.drawn(index, ((PANE[2] - 2) * DOT, (PANE[3] - 2) * DOT))
        if not hasattr(self, "film"):
            width, height = (PANE[2] - 2) * DOT, (PANE[3] - 2) * DOT
            film = []
            for path in self.takes:
                picture = Image.open(path).convert("RGB")
                pointed(picture, path)
                if self.crop:
                    picture = picture.crop(self.crop)
                w, h = picture.size
                if w / h > width / height:
                    cut = int(round(h * width / height))
                    picture = picture.crop(((w - cut) // 2, 0, (w - cut) // 2 + cut, h))
                else:
                    cut = int(round(w * height / width))
                    picture = picture.crop((0, (h - cut) // 2, w, (h - cut) // 2 + cut))
                film.append(picture.resize((width, height), Image.Resampling.LANCZOS))
            if not film:
                film = [Image.new("RGB", (width, height), (24, 14, 40))]
            if self.still or len(film) < self.frames + CROSS:
                self.film = [film[i * len(film) // self.frames] for i in range(self.frames)]
            else:
                self.film = film[:self.frames]
                for i in range(CROSS):
                    self.film[i] = Image.blend(film[self.frames + i], film[i], (i + 1) / (CROSS + 1))
        return self.film[index % len(self.film)]


# What Zyme does. ---------------------------------------------------------------------------------

def pick(index, *marks):
    """The value whose moment it is: marks are (from, value)."""
    value = marks[0][1]
    for start, what in marks:
        if index >= start:
            value = what
    return value


def hop(t, high=3.0):
    return -high * abs(math.sin(t * math.pi))


def dashing(f):
    """At the speed of light: she runs across the slots, and what is in them jumps as she goes by."""
    f.slots()
    i, n = f.index, f.count
    things = ("feather", "sugar", "ender_pearl", "golden_apple", "totem_of_undying")
    x = -14 + (i / 13) * 118 if i < 13 else 200
    if i >= 15:
        x = min(22, -14 + (i - 15) * 9)
    for column, name in enumerate(things):
        since = i - ((column * 18 + 26) / 118 * 13)
        lift = hop(min(1.0, since / 5), 4) if 0 <= since < 5 else 0
        f.item(name, 4 + column * 18, 3 + (18 if column % 2 else 0) + lift)
    if i < 13:
        for back in range(1, 4):
            f.smoke(x - 6 - back * 9, FLOOR - 7 - back % 2, back * 2)
        f.zyme(x, away=True, eyes="happy", ears="down", mouth=1, left="out", right="reach", step=1 if i % 2 else -1, tail=-1)
    elif i >= 15:
        running = x < 22
        f.zyme(x, FLOOR - (0 if running or i % 4 else 1), away=True, eyes="open" if running else "happy", ears="perk", mouth=0 if running else 1, blush=not running, left="down", right="down" if running else "wave" if i % 4 < 2 else "up", step=(1 if i % 2 else -1) if running else 0, tail=i // 2 % 2)


def pressing(f):
    """The hotbar on the next frame: her paw goes down on a key and the slot is lit in the very same picture."""
    f.slots(5, 1)
    for column, name in enumerate(("feather", "golden_apple", "book", "ender_pearl", "sugar")):
        f.item(name, 4 + column * 18, 3)
    i = f.index
    order = (0, 2, 1, 2)
    each = f.count / len(order)
    turn, along = int(i / each), (i % each) / each
    down = along < 0.42
    slot = order[turn]
    bar = texture("gui/sprites/hud/hotbar")
    for part, (left, width) in ((0, (0, 61)), (61, (181, 1))):
        f.paste(bar.crop((left, 0, left + width, 22)), 31 + part, 16)
    f.paste(texture("gui/sprites/hud/hotbar_selection"), 30 + slot * 20, 15)
    for column, name in enumerate(("netherite_sword", "end_crystal", "totem_of_undying")):
        pop = -2 if column == slot and along < 0.2 else -1 if column == slot and along < 0.35 else 0
        f.item(name, 34 + column * 20, 19 + pop)
    f.key(16, 23, str(slot + 1), down=down, lit=down)
    f.zyme(10, away=True, eyes="open" if down else "happy", ears="perk", mouth=1 if not down else 0, blush=not down, left="down", right=((1, 0), (2, 1), (3, 2), (4, 3)) if down else "reach", tail=1 if turn % 2 else 0, bob=1 if down else 0)


def ordering(f):
    """The last key wins: 1, 9 and 5 go down in one breath, and the slot goes to the 5."""
    f.slots()
    i = f.index % 13
    for column, letter in enumerate("195"):
        down = column * 2 <= i - 1 < column * 2 + 3
        won = letter == "5" and 6 <= i < 12
        f.key(31 + column * 16, 21 - (2 if won and i in (6, 7) else 0), letter, down=down, lit=won)
    reach = ((1, 0), (2, 0), (3, 1), (4, 1)) if 1 <= i < 7 else "down"
    f.zyme(13 + (0 if i < 1 or i >= 8 else min(3, (i - 1) // 2)), away=True, eyes="wide" if 1 <= i < 6 else "happy" if i >= 6 else "open", ears="perk", mouth=1 if i >= 6 else 0, blush=i >= 6,
           left="down", right="up" if 7 <= i < 11 else reach, tail=1 if i % 6 < 3 else 0, bob=1 if i in (1, 3, 5) else 0)
    f.item("golden_apple", 4 + 18, 3)


SMALL = None


def window(open_, dim=1.0):
    """The player's own inventory, in small: the game's panel in the card's violet, with the figure's black window."""
    global SMALL
    if SMALL is None:
        gui = texture("gui/container/inventory").crop((0, 0, 176, 166)).convert("RGBA")
        out = Image.new("RGBA", (44, 41))
        draw = ImageDraw.Draw(out)
        draw.rectangle((0, 0, 43, 40), fill=rgb(EDGE))
        draw.rectangle((1, 1, 42, 39), fill=rgb(FACE))
        draw.line((1, 1, 41, 1), fill=rgb(LIGHT))
        draw.line((1, 1, 1, 38), fill=rgb(LIGHT))
        draw.rectangle((7, 3, 18, 18), fill=(0, 0, 0, 255))
        for row in range(4):
            draw.rectangle((3, 3 + row * 4, 5, 5 + row * 4), fill=rgb(WELL))
        for row in range(4):
            for column in range(9):
                y = 21 + row * 4 + (1 if row == 3 else 0)
                draw.rectangle((3 + column * 4 + 1, y, 5 + column * 4 + 1, y + 2), fill=rgb(WELL))
        for row in range(2):
            for column in range(2):
                draw.rectangle((24 + column * 4, 5 + row * 4, 26 + column * 4, 7 + row * 4), fill=rgb(WELL))
        draw.rectangle((36, 7, 38, 9), fill=rgb(WELL))
        SMALL = out
    width, height = max(1, int(SMALL.width * open_)), max(1, int(SMALL.height * open_))
    return SMALL.resize((width, height), Image.Resampling.NEAREST)


def opening(f):
    """Opens at once: she touches the E and the whole inventory is there in the next picture."""
    f.slots()
    i = f.index % 13
    pressed = 2 <= i < 5
    size = 0 if i < 3 else 0.86 if i == 3 else 1.0 if i < 11 else 0.5 if i == 11 else 0
    f.key(19, 23, "E", down=pressed, lit=pressed)
    if size:
        small = window(size)
        f.paste(small, 56 - small.width // 2, 19 - small.height // 2)
    f.zyme(11, away=True, eyes="wide" if 3 <= i < 5 else "happy" if 5 <= i < 11 else "open", ears="perk", mouth=1 if 3 <= i < 11 else 0, blush=5 <= i < 11, left="up" if 5 <= i < 10 else "down",
           right=((1, 0), (2, 1), (3, 2), (4, 3)) if pressed else "up" if 5 <= i < 10 else "reach" if i < 2 else "down", tail=i // 3 % 2, bob=1 if pressed else 0)


def pouncing(f):
    """The pointer lands where you aim: it comes down in the middle of a slot, every time, and she after it."""
    f.slots()
    i, n = f.index, f.count
    targets = ((2, 1), (0, 1), (3, 1), (1, 1))
    each = n / len(targets)
    turn, along = int(i / each) % 4, (i % each) / each
    (tx, _), (px, _) = targets[turn], targets[turn - 1]
    cx, before = 4 + tx * 18 + 8, 4 + px * 18 + 8
    f.item("totem_of_undying", 4 + tx * 18, 21)
    if along < 0.3:
        x = before + (cx - before) * min(1.0, along / 0.22)
        f.pointer(x - 1, 27 - 10 * math.sin(min(1.0, along / 0.22) * math.pi))
    else:
        f.pointer(cx - 1, 27)
    late = max(0.0, min(1.0, (along - 0.18) / 0.4))
    where = before + (cx - before) * late
    air = 9 * math.sin(late * math.pi)
    if 0 < late < 1:
        f.zyme(where - 6, FLOOR - air, away=tx > px, eyes="wide", ears="down", left="out", right="out", tail=-1, step=1)
    else:
        f.zyme(where - 6, FLOOR, away=True, eyes="happy" if along > 0.6 else "open", ears="perk", left="down", right="reach", blush=along > 0.6, mouth=1 if along > 0.6 else 0, tail=1 if i % 4 < 2 else 0)


COLOURS = (0x8847C6, 0xE0457B, 0x2E9BD6, 0x3FA35A, 0xD98E2B)


def painting(f):
    """Your colours: her brush goes along the slots, and the frame takes the colour behind it."""
    i, n = f.index, f.count
    each = n / len(COLOURS)
    turn, along = int(i / each), (i % each) / each
    new, old = COLOURS[turn], COLOURS[turn - 1]
    edge = 4 + along * 100
    for x in range(1, W - 1):
        color = new if x < edge else old
        for y in range(1, H - 1):
            light = 1.22 if y == 1 or x == 1 else 0.62 if y == H - 2 or x == W - 2 else 1.0
            f.dot(x, y, sum(min(255, int((color >> shift & 255) * light)) << shift for shift in (16, 8, 0)))
    f.slots()
    f.zyme(max(8, min(46, edge - 14)), away=True, eyes="open" if along < 0.7 else "happy", ears="perk", left="down", right=((1, 0), (2, -1 if i % 4 < 2 else 0), (3, -1 if i % 4 < 2 else 1), (4, -2 if i % 4 < 2 else 1)),
           tail=1 if i % 6 < 3 else 0, step=(1 if i % 2 else -1) if 8 < edge - 14 < 46 else 0, blush=along > 0.7, mouth=1 if along > 0.7 else 0)
    f.paste(item("brush"), max(8, min(46, edge - 14)) + 7, 15 + (-2 if i % 4 < 2 else 1))


def posing(f):
    """Your inventory is the menu: she is the figure in its window, and the items round her come to the hand."""
    i = f.index
    f.slots()
    names = {(0, 0): "netherite_helmet", (0, 1): "netherite_boots", (3, 1): "golden_apple", (4, 1): "end_crystal"}
    lit = (3, 1) if i % 26 < 13 else (4, 1)
    draw = f.draw
    well(draw, 21, 2, 36, 36, 0x000000)
    for (column, row), name in names.items():
        lift = -2 * abs(math.sin(i * 0.9)) if (column, row) == lit else 0
        if (column, row) == lit:
            f.slot(3 + column * 18, 2 + row * 18, True)
        f.item(name, 4 + column * 18, 3 + row * 18 + lift)
    pose = pick(i % 26, (0, dict(eyes="open", left="down", right="wave")), (3, dict(eyes="happy", left="down", right="up")), (6, dict(eyes="open", left="down", right="wave")),
                (9, dict(eyes="wide", left="out", right="out", mouth=2)), (13, dict(eyes="love", left="hold", right="hold", mouth=1)), (18, dict(eyes="squeeze", left="ear", right="ear")),
                (21, dict(eyes="happy", left="up", right="up", mouth=1)))
    f.zyme(37, FLOOR, ears="perk" if i % 8 < 5 else "up", blush=True, tail=1 if i % 6 < 3 else 0, bob=1 if i % 13 in (3, 4) else 0, **pose)


def hitting(f):
    """The first hit counts: the window is gone and her mace is already coming down."""
    f.slots()
    i = f.index % 13
    if i < 3:
        small = window((1.0, 0.7, 0.3)[i])
        f.paste(small, 50 - small.width // 2, 19 - small.height // 2)
    head = texture("entity/zombie/zombie").crop((8, 8, 16, 16)).resize((16, 16), Image.Resampling.NEAREST)
    shake = (0, 2, -2, 1, 0)[i - 5] if 5 <= i < 10 else 0
    if 5 <= i < 9:
        head = Image.blend(head, Image.new("RGBA", head.size, (255, 40, 40, 255)), 0.45)
    f.paste(head, 46 + shake, 20)
    swing = {3: 0, 4: 1, 5: 2, 6: 2, 7: 1}.get(i, 0)
    mace = item("mace").transpose(Image.Transpose.FLIP_LEFT_RIGHT) if swing == 2 else item("mace")
    if swing == 2:
        f.paste(item("mace").rotate(-90), 32, 20)
    else:
        f.paste(item("mace") if swing == 0 else item("mace").rotate(-35, resample=Image.Resampling.NEAREST), 24, 8 + swing * 3)
    f.zyme(18, away=True, eyes="squeeze" if swing == 2 else "open" if i < 3 else "happy", ears="down" if swing else "perk", mouth=2 if swing == 2 else 0, left="down", right="throw" if swing < 2 else "out", tail=1 if swing else 0,
           step=1 if swing == 2 else 0)
    if 5 <= i < 11:
        since = i - 5
        crit = texture("particle/critical_hit")
        for k in range(6):
            angle = k * 1.05 + 0.4
            f.paste(crit, 50 + math.cos(angle) * (11 + since * 2.2), min(28, 24 + math.sin(angle) * (10 + since * 1.6)), 1.0 - since / 7)


def hugging(f):
    """Works with Crystal Tweaks, who has it: the crystal goes up and down over its obsidian, and she would take it home."""
    f.slots()
    i = f.index % 13
    f.item(cube("obsidian", "obsidian"), 4 + 18, 21)
    f.paste(item("end_crystal"), 4 + 18, 5 + 2.0 * math.sin(f.t * math.tau * 2))
    near = i >= 5
    f.zyme(11 if near else 6 + i, FLOOR - (1 if near and i % 4 < 2 else 0), away=True, eyes="love" if near else "wide", ears="perk", left="reach" if near else "down", right="reach", blush=near, mouth=1 if near else 0,
           step=0 if near else 1 if i % 2 else -1, tail=1 if f.index % 6 < 3 else 0)


def arranging(f):
    """Your inventory, your rules: she pushes a whole row of slots along, not what is in them, and the one above comes down where she was."""
    turn, i = f.index // 18, f.index % 18
    kinds = ("totem_of_undying", "ender_pearl")
    along = min(1.0, max(0.0, i / 8.0))
    moved = round(18 * along * along * (3 - 2 * along))
    down = (0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 2, 8, 18, 17, 18, 18, 18)[i]
    shake = (1, -1)[i % 2] if i in (9, 10) else 0
    for column in (0, 2, 3, 4):
        f.slot(3 + column * 18, 2)
    f.slot(3, 20)
    for place in range(5):
        x = 21 + place * 18 + moved
        f.slot(x, 20, place == 0 and i < 9)
        f.item(kinds[(turn - place) % 2], x + 1, 21)
    falling = 2 + down + (1 if shake else 0)
    f.slot(21 + shake, falling)
    f.item(kinds[(turn + 1) % 2], 22 + shake, falling + 1)
    if down > 2:
        # The next one comes from behind the panel's edge, never over it.
        after = Image.new("RGBA", (18, 18))
        well(ImageDraw.Draw(after), 0, 0, 18, 18)
        after.alpha_composite(item(kinds[turn % 2]), (1, 1))
        hidden = max(0, 2 - (falling - 18))
        f.paste(after.crop((0, hidden, 18, 18)), 21, falling - 18 + hidden)
    x = 13 + moved if i < 9 else (31, 27, 20, 13)[min(3, i - 9)]
    if i < 9:
        pose = dict(eyes="open" if i == 0 else "squeeze", ears="perk" if i == 0 else "down", right="push", left="down", step=(1 if i % 2 else -1) if i else 0, tail=-1 if i else 0, turn=0)
    elif i < 13:
        pose = dict(eyes="wide", ears="perk", mouth=2, left="out", right="up", step=1 if i % 2 else -1, tail=1)
    elif i < 15:
        pose = dict(eyes="squeeze", ears="down", left="ear", right="ear", tail=-1)
    else:
        pose = dict(eyes="happy", ears="perk", mouth=1, blush=True, left="down", right="wave" if i % 2 else "up", tail=1)
    f.zyme(x, FLOOR - (2 if i == 13 else 0), away=True, **pose)
    if 13 <= i < 17:
        f.smoke(14, 31, (i - 13) * 2 + 1)
        f.smoke(38, 31, (i - 13) * 2 + 1)


def breaking(f):
    """Broken on purpose: she gives the chest everything she has, and it does not give."""
    f.slots()
    i = f.index % 8
    box_ = cube("barrel_top", "barrel_side", size=24)
    shake = (1 if i % 2 else -1) if 3 <= i < 6 else 0
    f.paste(box_, 38 + shake, 13)
    if 3 <= i < 8:
        cracks = "destroy_stage_%d" % min(9, 3 + (f.index // 8) * 2)
        f.paste(cube(cracks, cracks, size=24), 38 + shake, 13, 0.85)
    down = 3 <= i < 5
    f.paste(item("mace").rotate(-90 if down else 0), 28 if down else 22, 14 if down else 3)
    f.zyme(16, away=True, eyes="squeeze" if down else "open", ears="down" if down else "perk", mouth=2 if down else 0, left="down", right="out" if down else "throw", step=1 if down else 0, tail=1 if down else 0)
    if 3 <= i < 6:
        f.chips("barrel_side", 38, 14, i - 2)


def sleeping(f):
    """Versions: she sleeps on a shulker box, because it is warm inside."""
    f.slots()
    i, n = f.index, f.count
    wool = texture("block/purple_wool").crop((0, 0, 16, 16))
    for bx in (18, 34):
        cushion = Image.new("RGBA", (16, 13))
        cushion.paste(wool.crop((0, 0, 16, 13)), (0, 0))
        ImageDraw.Draw(cushion).line((0, 0, 15, 0), fill=rgb(0xC98BF0))
        ImageDraw.Draw(cushion).line((0, 12, 15, 12), fill=rgb(0x3A1E55))
        f.paste(cushion, bx, 24)
    picture, (footX, footY) = zyme.asleep(1 if (i * 2 // n) % 2 else 0, 1 if (i * 2 // n) % 2 else 0)
    f.paste(picture, 34 - footX, 24 - footY)
    for z in range(2):
        rise = (f.t + z * 0.5) % 1.0
        zx, zy = 46 + rise * 5 + math.sin(rise * 8) * 1.2, 11 - rise * 9
        rows = ("xxxx", "..x.", ".x..", "xxxx") if z == 0 else ("xxx", ".x.", "xxx")
        for row, line in enumerate(rows):
            for column, mark in enumerate(line):
                if mark == "x" and rise < 0.92:
                    f.dot(zx + column, zy + row + 3, 0xFFFFFF)


def chasing(f):
    """Found a bug? An endermite runs along the slots, and she runs after it."""
    f.slots()
    i, n = f.index, f.count
    x = f.t * 124 - 8
    f.paste(endermite(i // 2), x + 13, FLOOR - 11)
    f.zyme(x - 4, FLOOR - (1 if i % 4 == 1 else 0), away=True, eyes="wide", ears="down", mouth=1, left="out", right="reach" if i % 6 < 3 else "push", step=1 if i % 2 else -1, tail=-1, tail_up=i % 4 < 2)
    f.smoke(x - 15, FLOOR - 7, 2 + i % 4)


def cards(takes):
    def of(name):
        return sorted(takes.glob("F_%s_*.png" % name))

    def cuts(name, count, but=()):
        return [path for index in range(count) if index not in but for path in sorted(takes.glob("F_%s%d_*.png" % (name, index)))]

    table, stage, foot, slots = (176, 130, 796, 461), (126, 330, 846, 715), (318, 383, 1218, 864), (418, 395, 1103, 761)
    return [
        Card("rules", ("Your inventory,", "your rules"), arranging, of("rules"), frames=36, still=True, at=(74, 1.5), dot=5),
        Card("speed", ("At the speed", "of light"), dashing, of("speed"), frames=28, at=(76, 11)),
        Card("hotbar", ("Your key,", "next frame"), pressing, of("hotbar"), frames=24, crop=foot, at=(70, 1.5)),
        Card("order", ("The last", "key wins"), ordering, of("order"), frames=26, crop=stage, at=(74, 1.5)),
        Card("open", ("Opens", "at once"), opening, of("open"), frames=28, at=(82, None)),
        Card("hit", ("The first", "hit counts"), hitting, of("hit"), frames=26, at=(74, 1.5)),
        Card("pointer", ("Where you", "point"), pouncing, of("pointer"), frames=28, crop=slots, at=(74, 1.5)),
        Card("menu", ("Your inventory", "is the menu"), posing, cuts("menu", 5), frames=36, still=True, crop=table, at=(78, 1.5), dot=5),
        Card("looks", ("Your shape,", "your colours"), painting, cuts("looks", 12, (0,)), frames=33, still=True, at=(72, 1.5)),
        Card("crystals", ("Works with", "Crystal Tweaks"), hugging, of("inside"), frames=26, at=(76, None), dot=5),
        Card("tested", ("Broken on", "purpose"), breaking, of("tested"), frames=32, at=(78, 1.5)),
        Card("versions", ("Versions",), sleeping, [], frames=32, at=(74, 24), drawn=listed(takes / "F_speed_00.png")),
        Card("thanks", ("Found", "a bug?"), chasing, of("thanks"), frames=28, crop=(94, 116, 1442, 836), at=(78, 1.5)),
    ]


VERSIONS = ("1.21.11", "26.1", "26.1.1", "26.1.2", "26.2", "26.3", "26.4", "26.4.1")


def listed(ground):
    """The versions, in the box the game writes an item's name in, over the game as it is behind an open window: dark."""
    behind = {}

    def draw(index, size):
        if size not in behind:
            width, height = size
            picture = Image.open(ground).convert("RGB")
            w, h = picture.size
            cut = int(round(w * height / width))
            picture = picture.crop((0, (h - cut) // 2, w, (h - cut) // 2 + cut)).resize(size, Image.Resampling.LANCZOS)
            behind[size] = Image.blend(picture, Image.new("RGB", size, (16, 16, 16)), 0.62)
        picture = behind[size].copy()
        now = index // 4 % len(VERSIONS)
        half = len(VERSIONS) // 2
        boxes = [box(VERSIONS[start:start + half], 5, colors=[0xFFFF55 if start + i == now else 0xFFFFFF for i in range(half)]) for start in (0, half)]
        gap = (size[0] - sum(b.width for b in boxes)) // 3
        x = gap
        for one in boxes:
            picture.paste(one, (x, (size[1] - one.height) // 2), one)
            x += one.width + gap
        return picture

    return draw


def main():
    takes, out = pathlib.Path(sys.argv[1]), pathlib.Path(sys.argv[2])
    out.mkdir(parents=True, exist_ok=True)
    wanted = sys.argv[3:]
    for card in cards(takes):
        if wanted and card.name not in wanted:
            continue
        pictures = [card.frame(index) for index in range(card.frames)]
        quality = 82
        while True:
            path = out / (card.name + ".webp")
            pictures[0].save(path, save_all=True, append_images=pictures[1:], duration=TIME, loop=0, quality=quality, method=4)
            if path.stat().st_size <= 1_000_000 or quality <= 40:
                break
            quality -= 8
        print("%-10s %2d pictures  %4d KiB  quality %d" % (card.name, len(pictures), path.stat().st_size // 1024, quality), flush=True)
        strip = Image.new("RGB", (720, 176 * 6))
        for row in range(6):
            strip.paste(pictures[row * card.frames // 6].resize((720, 175), Image.Resampling.LANCZOS), (0, row * 176))
        strip.save(out / (card.name + "_tira.png"))


if __name__ == "__main__":
    main()
