"""The announcement's card for Discord: Herzium comes red hot out of the blast furnace and Zyme, on an anvil, drives it with her mace
into KoHs Inventory Tweaks. They all stand on the hotbar, which is what Herzium is about: the mace is in her paw on the very frame
its slot is chosen, and with Herzium in, the slot runs.

    python discord.py gif out.gif         the whole loop; its first picture (what is seen with animations off) is Herzium going in
    python discord.py show 0 14 29        some pictures side by side, into the scratch file named by SHEET

One grid, six screen pixels to one of the game's textures; only the title has a dot of its own. The two icons are the mods' own,
Herzium's brought to 32 dots. Discord takes files of up to 10 MB.
"""
import math
import multiprocessing
import os
import pathlib
import sys

import numpy as np
from PIL import Image

import cards as C
import zyme

ROOT = C.ROOT
W, H, DOT = 200, 126, 6
FLOOR = 102                     # the top of the hotbar, where everything stands
ICON = (126, 38)                # KoHs Inventory Tweaks, 64 by 64
PANEL = (10, 13, 51, 49)        # the inventory inside its icon: Herzium goes in under it
ANVIL = 68
PLATE_Y = FLOOR - 16 - 32
BAR = 9                         # where the hotbar starts
MACE_SLOT = 2
N, MS = 100, 70
POSTER = 17

# When things happen.
OUT, LANDS, TAKES, BLOW1, UP, BLOW2, LEAPS, BLOW3, CHEERS = 1, 3, 9, 15, 19, 31, 40, 45, 58
HOT, FLAME, VIOLET = np.array((1.35, 0.72, 0.30), np.float32), np.array((1.0, 0.55, 0.22), np.float32), np.array((0.62, 0.30, 1.15), np.float32)


def rgb(value):
    return np.array((value >> 16 & 255, value >> 8 & 255, value & 255), np.float32) / 255


def array(picture):
    return np.asarray(picture.convert("RGBA"), np.float32) / 255


def block(name, frame=0):
    return array(C.texture("block/" + name).crop((0, 16 * frame, 16, 16 * frame + 16)))


class Picture:
    """The scene as light falls on it: colours, what shines by itself, and the lamps."""

    def __init__(self):
        self.c = np.zeros((H, W, 3), np.float32)
        self.own = np.zeros((H, W, 1), np.float32)
        self.light = np.zeros((H, W, 3), np.float32)

    @staticmethod
    def span(x, y, w, h):
        x0, y0, x1, y1 = max(0, x), max(0, y), min(W, x + w), min(H, y + h)
        return None if x0 >= x1 or y0 >= y1 else ((slice(y0, y1), slice(x0, x1)), (slice(y0 - y, y1 - y), slice(x0 - x, x1 - x)))

    def paint(self, picture, x, y, own=0.0, gain=1.0, alpha=1.0):
        if isinstance(picture, Image.Image):
            picture = array(picture)
        s = self.span(int(round(x)), int(round(y)), picture.shape[1], picture.shape[0])
        if s is None:
            return
        a = picture[s[1]][..., 3:] * alpha
        self.c[s[0]] = self.c[s[0]] * (1 - a) + picture[s[1]][..., :3] * gain * a
        self.own[s[0]] = self.own[s[0]] * (1 - a) + own * a

    def dot(self, x, y, color, alpha=1.0):
        x, y = int(round(x)), int(round(y))
        if 0 <= x < W and 0 <= y < H:
            self.c[y, x] = self.c[y, x] * (1 - alpha) + np.asarray(color, np.float32) * alpha
            self.own[y, x] = 1

    def row(self, x0, x1, y, color, alpha=1.0):
        for x in range(int(round(x0)), int(round(x1))):
            self.dot(x, y, color, alpha)

    def lamp(self, x, y, reach, color, strength):
        """Light in steps, as pixels have it."""
        ys, xs = np.mgrid[0:H, 0:W].astype(np.float32)
        near = np.clip(1 - np.hypot(xs - x, (ys - y) * 1.15) / reach, 0, 1)
        self.light += (np.floor(near * near * 7 + 0.5) / 7)[..., None] * color * strength

    def develop(self, dark):
        self.c = np.clip(self.c * np.maximum(np.array(dark, np.float32) + self.light, self.own), 0, 1)
        self.own[:] = 1
        self.light[:] = 0


# The pieces. ---------------------------------------------------------------------------------------

def plate():
    """Herzium's icon at 32 dots: its violet in five steps and its letter in white, every dot one thing or the other."""
    big = Image.open(ROOT / "version/herzium/icon.png").convert("RGBA")
    a = np.asarray(big, np.float32) / 255
    n = a.shape[0] // 32
    cells = a.reshape(32, n, 32, n, 4)
    white = (cells[..., :3].min(axis=-1) > 0.75).mean(axis=(1, 3))
    out = np.zeros((32, 32, 4), np.float32)
    steps = [rgb(v) for v in (0x7D12F2, 0x6E0BE6, 0x5F07D2, 0x4F05BC, 0x4104A2)]
    for y in range(32):
        for x in range(32):
            far = max(0, 5.5 - min(x, 31 - x)) ** 2 + max(0, 5.5 - min(y, 31 - y)) ** 2
            if far > 5.6 ** 2:
                continue
            out[y, x] = (*steps[min(4, y * 5 // 32)], 1)
            if white[y, x] > 0.5:
                out[y, x, :3] = rgb(0xFFFFFF)
    # The four panes of its little window do not survive at this size: they are put dot by dot, leaning as the letter does.
    for y in range(13, 20):
        lean = (19 - y) // 3
        for x in range(20 + lean, 25 + lean):
            if x < 26:
                out[y, x, :3] = rgb(0xFFFFFF)
    for y, x in ((15, 22), (15, 24), (17, 21), (17, 23)):
        out[y, x, :3] = steps[2]
    edge = [(y, x) for y in range(32) for x in range(32) if out[y, x, 3] and any(
        not (0 <= y + dy < 32 and 0 <= x + dx < 32 and out[y + dy, x + dx, 3]) for dy, dx in ((0, 1), (1, 0), (0, -1), (-1, 0)))]
    for y, x in edge:
        out[y, x, :3] = rgb(0xB06BFF if y < 16 else 0x2A0370)
    return out


def anvil():
    """The game's anvil from its long side, each part of its model with the piece of the texture it has there."""
    skin = C.texture("block/anvil")
    out = Image.new("RGBA", (16, 16))
    for (u0, v0, u1, v1), x, y in (((0, 2, 4, 14), 2, 12), ((4, 3, 5, 13), 3, 11), ((5, 4, 10, 12), 4, 6), ((10, 0, 16, 16), 0, 0)):
        out.paste(skin.crop((u0, v0, u1, v1)).transpose(Image.Transpose.ROTATE_270), (x, y))
    a = array(out)
    a[..., :3] = np.clip(a[..., :3] * np.array((1.65, 1.6, 1.85), np.float32), 0, 1)
    a[0, :, :3] = np.clip(a[0, :, :3] * 1.45, 0, 1)
    return a


def turned(picture, way):
    """The mace, by quarter turns only: where its head points."""
    return {"ur": picture, "ul": picture.transpose(Image.Transpose.FLIP_LEFT_RIGHT), "dr": picture.transpose(Image.Transpose.ROTATE_270),
            "dl": picture.transpose(Image.Transpose.ROTATE_270).transpose(Image.Transpose.FLIP_LEFT_RIGHT)}[way]


def wall():
    """The smithy's wall, far and dull: courses of deepslate, a pillar at each side of the icon's place."""
    out = np.ones((H, W, 3), np.float32)
    plain, cracked = block("deepslate_bricks")[..., :3], block("cracked_deepslate_bricks")[..., :3]
    for by in range(H // 16 + 1):
        for bx in range(W // 16 + 1):
            piece = cracked if (bx * 7 + by * 5) % 9 == 0 else plain
            y, x = by * 16 - 10, bx * 16 - 4
            s = Picture.span(x, y, 16, 16)
            if s:
                out[s[0]] = piece[s[1]]
    grey = out.mean(axis=2, keepdims=True)
    out = np.clip((grey * np.array((0.95, 0.80, 1.22), np.float32)) * 0.95, 0, 1)
    out[FLOOR:] = rgb(0x0B0612)
    return out


def chain(p, x, top, bottom):
    """The game's iron chain, hanging down to {bottom}."""
    links = np.concatenate([array(C.texture("block/iron_chain").crop((0, 0, 3, 16)))] * 4)
    p.paint(links[64 - (bottom - top):], x, top, 0.45, 1.3)


def lantern(p, x, y, t):
    """The game's lantern on its chain, and the light it gives."""
    skin = C.texture("block/lantern")
    at = 16 * (t // 4 % 3)
    p.paint(skin.crop((1, at, 5, at + 2)), x + 1, y - 2, 1.0)
    p.paint(skin.crop((0, at + 2, 6, at + 9)), x, y, 1.0)
    p.lamp(x + 3, y + 5, 78, FLAME, 0.62 + 0.05 * (t // 4 % 3))


class Scene:
    def __init__(self):
        self.wall, self.plate, self.anvil = wall(), plate(), anvil()
        self.icon = array(Image.open(ROOT / "inventory/src/main/resources/assets/kohs_inventory_tweaks/icon.png").convert("RGBA").resize((64, 64), Image.Resampling.NEAREST))
        self.mace = C.item("mace")
        self.bar, self.chosen = array(C.texture("gui/sprites/hud/hotbar")), C.texture("gui/sprites/hud/hotbar_selection")
        self.bar[..., :3] = self.bar[..., :3].mean(axis=-1, keepdims=True) * np.array((0.96, 0.90, 1.12), np.float32)
        self.items = [C.item(n) for n in ("netherite_sword", "netherite_axe", "mace", "golden_apple", "ender_pearl", "totem_of_undying", "wind_charge", "water_bucket", "experience_bottle")]
        self.furnace = [block("blast_furnace_front_on", k) for k in range(2)]
        self.title = C.box(("Herzium is now part of", "KoHs Inventory Tweaks"), 6, colors=(0xE2A6FF, 0xFFFFFF))
        self.cells = self.find_cells()

    def find_cells(self):
        """The slots of the icon: three rows of colour and, under them, the four of its hotbar, empty."""
        columns, rows = [13 + 7 * k for k in range(5)], [18 + 7 * k for k in range(3)]
        return [[(x, y) for x in columns] for y in rows], [(13 + 7 * k, 40) for k in range(4)]

    # Where everything is at a moment. ------------------------------------------------------------------

    def depth(self, t):
        """How far in Herzium is; None while it is not touching."""
        return None if t < BLOW1 + 1 else 13 if t < BLOW2 else 20 if t == BLOW2 else 26 if t < BLOW3 else 35 if t == BLOW3 else 44

    def slot(self, t):
        if t < TAKES:
            return 5
        if t < CHEERS - 6:
            return MACE_SLOT
        return (t - CHEERS + 6) % 9 if (t - CHEERS + 6) < 36 else MACE_SLOT

    def shaken(self, t):
        for blow, force in ((LANDS, 1), (BLOW1 + 1, 2), (BLOW2, 2), (BLOW3, 3)):
            if 0 <= t - blow < 4:
                return (force, -force, 1, -1)[t - blow] if force > 1 else (1, -1, 0, 0)[t - blow]
        return 0

    def her(self, t):
        """Her place, her pose and where the mace points: (x, y, pose, mace, paw)."""
        if t < LANDS:
            return 50, FLOOR, dict(eyes="open", ears="perk", left="down", right="down", tail=t % 2), None
        if t < LANDS + 3:
            return 48, FLOOR - (5, 7, 3)[t - LANDS], dict(eyes="wide", ears="down", mouth=2, left="up", right="up", tail=-1), None
        if t < TAKES:
            return 48, FLOOR, dict(eyes="wide", ears="perk", left="down", right="reach", tail=1 if t % 4 < 2 else 0), None
        if t < TAKES + 2:
            return 48, FLOOR, dict(eyes="happy", ears="perk", mouth=1, left="down", right="up", tail=1), "ur"
        if t < BLOW1 - 1:
            return 46, FLOOR, dict(eyes="squeeze", ears="down", left="out", right="up", bob=1, tail=-1), "ul"
        if t < BLOW1 + 2:
            k = t - BLOW1 + 1
            return 49 + k, FLOOR - (4, 7, 3)[k], dict(eyes="squeeze", ears="down", mouth=2, left="out", right="throw" if k == 0 else "reach", tail=-1), "ul" if k == 0 else "ur"
        if t < UP:
            return 51, FLOOR, dict(eyes="wide", ears="perk", left="down", right="reach", tail=1), "ur"
        if t < UP + 5:
            k = (t - UP) / 4
            return 51 + 28 * k, FLOOR - 16 * k - 17 * math.sin(k * math.pi), dict(eyes="open", ears="down", left="out", right="up", step=1 if t % 2 else -1, tail=-1), "ur"
        if t < BLOW2 - 1:
            return 79, FLOOR - 16, dict(eyes="squeeze" if t > UP + 7 else "open", ears="down" if t > UP + 7 else "perk", left="out", right="up", bob=1 if t > UP + 7 else 0, tail=(t // 2) % 2), "ul"
        if t < BLOW2 + 3:
            k = t - BLOW2 + 1
            return 82 + min(k, 2) * 2, FLOOR - 16 - (3 if k == 0 else 0), dict(eyes="squeeze", ears="down", mouth=2, left="out", right="throw" if k == 0 else "reach", step=1, tail=-1), "ul" if k == 0 else "ur"
        if t < LEAPS:
            k = t - BLOW2 - 3
            return 81, FLOOR - 16, dict(eyes="open" if k < 3 else "squeeze", ears="perk" if k < 3 else "down", left="down" if k < 3 else "out", right="up", bob=0 if k < 3 else 1, tail=k % 2), "ur" if k < 3 else "ul"
        if t < BLOW3:
            k = (t - LEAPS + 1) / (BLOW3 - LEAPS)
            return 81 + 20 * k, FLOOR - 16 - 24 * math.sin(k * 2.25), dict(eyes="wide" if k < 0.8 else "squeeze", ears="down", mouth=2, left="out", right="throw", tail=-1), "ul"
        if t < BLOW3 + 3:
            return 104, FLOOR - 14 + (t - BLOW3) * 3, dict(eyes="squeeze", ears="down", mouth=2, left="out", right="out", tail=1), "dr"
        if t < BLOW3 + 6:
            return 102, FLOOR, dict(eyes="wide", ears="down", left="down", right="push", bob=1, tail=0), "dr"
        if t < CHEERS:
            k = (t - BLOW3 - 6) / (CHEERS - BLOW3 - 7)
            return 102 - 26 * k, FLOOR - 16 * k - 15 * math.sin(k * math.pi), dict(eyes="happy", ears="down", mouth=1, left="up", right="up", tail=-1), "ur"
        beat = (t - CHEERS) % 10
        jump = (0, 4, 6, 4, 0)[beat] if beat < 5 else 0
        return 76, FLOOR - 16 - jump, dict(eyes="happy", ears="down" if jump > 3 else "perk", mouth=2 if beat < 5 else 1, blush=True, left="up" if beat < 5 else "wave" if beat % 2 else "up", right="up",
                                           tail=1 if beat % 4 < 2 else 0), "ur"

    # Drawing. ---------------------------------------------------------------------------------------------

    def cat(self, p, x, y, pose, mace):
        pose = dict(pose)
        pose["left"], pose["right"] = pose.get("right", "down"), pose.get("left", "down")
        picture, (fx, fy) = zyme.figure(mirror=True, **pose)
        a = np.asarray(picture).copy()
        x0, y0 = int(round(x)) - fx, int(round(y)) - fy
        # Her outline is dark: on the dark wall it takes a little violet, or she would be cut out of it.
        for j, i in zip(*np.nonzero((a[..., :3] == (26, 14, 40)).all(axis=-1) & (a[..., 3] > 0))):
            yy, xx = j + y0, i + x0
            if 0 <= yy < H and 0 <= xx < W and p.c[yy, xx].max() < 0.3:
                a[j, i, :3] = (112, 74, 176)
        if mace:
            arm = zyme.ARMS[pose["left"]] if isinstance(pose["left"], str) else pose["left"]
            dx, dy = arm[-1]
            low = {"sit": 2, "ride": 3}.get(pose.get("legs"), 0)
            # The paw in the picture: mirrored, so her left arm is the one on the right.
            px, py = x0 + zyme.W - 1 - (zyme.OX - dx), y0 + zyme.OY + 8 + pose.get("bob", 0) + low + dy
            at = {"ur": (-2, -13), "ul": (-13, -13), "dr": (-2, -2), "dl": (-13, -2)}[mace]
            p.paint(turned(self.mace, mace), px + at[0], py + at[1], 1.0, 1.15)
        p.paint(Image.fromarray(a), x0, y0, 1.0)

    def herzium(self, p, x, heat, tail=0):
        """The plate, from red hot to its own violet, and the light it leaves behind when it flies."""
        a = self.plate.copy()
        if heat > 0:
            hot = np.stack([np.clip(0.75 + a[..., :3].max(axis=-1) * 0.4, 0, 1), np.clip(0.28 + a[..., 1] * 0.6 + a[..., :3].min(axis=-1) * 0.2, 0, 1), np.clip(0.06 + a[..., 1] * 0.55, 0, 1)], axis=-1)
            part = math.floor(heat * 5 + 0.5) / 5
            a[..., :3] = a[..., :3] * (1 - part) + hot * part
        for line, (dy, length) in enumerate(((8, 0.8), (11, 1.0), (14, 0.7), (17, 0.95), (20, 0.85), (23, 0.6))):
            if tail:
                p.row(x - tail * length, x + 6, PLATE_Y + dy, rgb(0xFFFFFF if line % 2 else 0xC89BFF) if heat < 0.4 else rgb(0xFFE2A0 if line % 2 else 0xFF9A3C))
        p.paint(a, x, PLATE_Y, 1.0)

    def sparks(self, p, x, y, age, seed, count, force=1.0, way=-1):
        """What metal throws when it is hit: it flies back, falls, and dies from white to red."""
        rng = np.random.default_rng(seed)
        for k in range(count):
            angle, speed, life = rng.uniform(-1.25, 1.05), rng.uniform(1.8, 6.2) * force, rng.integers(5, 12)
            if age > life:
                continue
            for back in (0, 0.45):
                a = max(0.0, age - back)
                px, py = x + way * math.cos(angle) * speed * a * (1 - a * 0.03), y + math.sin(angle) * speed * a + 0.34 * a * a
                if py < FLOOR + 1:
                    part = age / life
                    p.dot(px, py, rgb(0xFFF6D0 if part < 0.3 else 0xFFC44A if part < 0.55 else 0xFF7A22 if part < 0.8 else 0xA83014), 1.0 if back == 0 else 0.6)

    def frame(self, t):
        p = Picture()
        shake = self.shaken(t)
        p.c[:] = np.roll(self.wall, shake, axis=1)
        burning = 1.0 if OUT <= t < LANDS + 2 else 0.72 + 0.04 * (t // 5 * 5 % 3 - 1)
        for by in range(2):
            for bx in range(2):
                p.paint(self.furnace[(t // 5 + bx + by) % 2], 10 + bx * 16, FLOOR - 32 + by * 16, 0.85, 1.0)
        p.lamp(26, FLOOR - 14, 96, FLAME, 1.05 * burning)
        chain(p, 21, 0, 20)
        lantern(p, 20, 22, t)
        inside = t >= BLOW3
        warm = max(0.0, 1 - (t - LANDS) / 16) if t >= LANDS else 0.0
        if LANDS <= t:
            p.lamp(ANVIL + 8 if t <= BLOW1 else ICON[0], PLATE_Y + 16, 34, HOT, 0.6 * warm)
        for blow, force, x in ((BLOW1, 0.8, ANVIL - 6), (BLOW1 + 1, 1.0, ICON[0]), (BLOW2, 1.25, 106), (BLOW3, 1.6, 120)):
            if 0 <= t - blow < 5:
                p.lamp(x, PLATE_Y + 18, 84 * force, HOT, (1.5, 1.0, 0.6, 0.3, 0.15)[t - blow] * force)
        if inside:
            p.lamp(ICON[0] + 30, ICON[1] + 40, 92, VIOLET, 0.55 + min(1, (t - BLOW3) / 8) * 0.55)
        else:
            p.lamp(ICON[0] + 30, ICON[1] + 34, 60, VIOLET, 0.45)
        p.paint(self.anvil, ANVIL + (shake if t in (LANDS, LANDS + 1) else 0), FLOOR - 16, 0.55)
        p.develop((0.42, 0.37, 0.52))

        # KoHs Inventory Tweaks: its frame, Herzium going in under its inventory, and its inventory over it.
        ix, iy = ICON[0] + shake, ICON[1] - ((2, 4, 5, 4, 2)[t - BLOW3 - 3] if 0 <= t - BLOW3 - 3 < 5 else 0)
        icon = self.icon.copy()
        self.light_up(icon, t)
        for x in (10, 51):
            chain(p, ix + x, 0, iy + 1)
        p.paint(icon, ix, iy, 1.0)
        depth = self.depth(t)
        if depth is not None:
            if depth < 44:
                heat = max(0.0, 0.75 - (t - (BLOW1 if t < BLOW2 else BLOW2)) / 9)
                self.herzium(p, ICON[0] + shake + depth - 32, heat * 0.55, tail={BLOW1 + 1: 34, BLOW1 + 2: 26, BLOW1 + 3: 14, BLOW2: 14, BLOW2 + 1: 8, BLOW3: 16}.get(t, 0))
            x0, y0, x1, y1 = PANEL
            top = icon.copy()
            keep = np.zeros((64, 64), bool)
            keep[y0:y1, x0:x1] = True
            keep[30:, 34:] = True
            top[~keep] = 0
            p.paint(top, ix, iy, 1.0)
        if inside:
            self.speed(p, t, ix, iy)

        # Herzium on its way: out of the furnace, onto the anvil, off it.
        if OUT <= t < LANDS:
            self.herzium(p, (20, 44)[t - OUT], 1.0, tail=(10, 34)[t - OUT])
        elif LANDS <= t < BLOW1:
            self.herzium(p, ANVIL + 8 - 16 + (shake if t < LANDS + 3 else 0), max(0.0, 1 - (t - LANDS) / 9))
        elif t == BLOW1:
            self.herzium(p, ANVIL + 8 - 16 + 12, 0.3, tail=22)

        x, y, pose, mace = self.her(t)
        self.cat(p, x, y, pose, mace)

        for blow, bx, by, count, force in ((LANDS, ANVIL + 8, FLOOR - 17, 16, 0.6), (BLOW1, ANVIL - 6, PLATE_Y + 20, 18, 0.8), (BLOW1 + 1, ICON[0] + 10, PLATE_Y - 1, 18, 0.9), (BLOW1 + 1, ICON[0] + 10, PLATE_Y + 33, 14, 0.9),
                                         (BLOW2, 105, PLATE_Y + 19, 46, 1.1), (BLOW2, ICON[0] + 10, PLATE_Y - 1, 12, 0.8), (BLOW3, 119, PLATE_Y + 17, 70, 1.35)):
            if 0 <= t - blow < 12:
                self.sparks(p, bx, by, t - blow, blow * 100 + by, count, force)
        for blow, bx, by in ((BLOW1, ANVIL - 8, PLATE_Y + 18), (BLOW2, 106, PLATE_Y + 18), (BLOW3, 118, PLATE_Y + 16)):
            if 0 <= t - blow < 3:
                star = array(C.tinted(C.texture("particle/flash"), 0xFFF2C8)) if t == blow else None
                if star is not None:
                    p.paint(star, bx - 16, by - 16, 1.0, 1.0, 0.9)
                for k in range(5):
                    angle = k * 1.257 + blow
                    p.paint(C.texture("particle/critical_hit"), bx - 4 + math.cos(angle) * (6 + (t - blow) * 6), by - 4 + math.sin(angle) * (6 + (t - blow) * 6), 1.0)
        for start, places in ((LANDS, ((58, 96), (86, 96))), (BLOW3 + 5, ((122, 95), (140, 97), (160, 97), (178, 95)))):
            if 0 <= t - start < 8:
                for sx, sy in places:
                    p.paint(C.texture("particle/generic_%d" % (7 - (t - start))), sx - 4, sy - 2 - (t - start) // 3, 1.0, 0.8)
        # The hotbar they stand on.
        p.paint(self.bar, BAR, FLOOR, 1.0)
        chosen, since = self.slot(t), t - CHEERS + 6
        for k, one in enumerate(self.items):
            lift = 0
            if 0 <= since < 36:
                lift = (3, 2, 1)[(since - k) % 9] if (since - k) % 9 < 3 and since >= k else 0
            elif k == chosen and t == TAKES:
                lift = 3
            p.paint(one, BAR + 3 + k * 20, FLOOR + 3 - lift, 1.0)
        if 0 <= since < 36:
            for back in (2, 1):
                if since - back >= 0:
                    p.paint(self.chosen, BAR - 1 + (chosen - back) % 9 * 20, FLOOR - 1, 1.0, 1.0, 0.22 * (3 - back))
        p.paint(self.chosen, BAR - 1 + chosen * 20, FLOOR - 1, 1.0)
        big = Image.fromarray((np.clip(p.c, 0, 1) * 255 + 0.5).astype(np.uint8)).resize((W * DOT, H * DOT), Image.Resampling.NEAREST)
        big.paste(self.title, ((W * DOT - self.title.width) // 2, 4 * DOT), self.title)
        return big

    def light_up(self, icon, t):
        """Its slots answer each blow, and with Herzium in, the empty hotbar under them is lit from end to end."""
        rows, bar = self.cells
        for blow in (BLOW1 + 1, BLOW2, BLOW3, BLOW3 + 6, CHEERS, CHEERS + 10, CHEERS + 20, CHEERS + 30):
            wave = t - blow
            if 0 <= wave < 8:
                for column in range(5):
                    if wave - column in (0, 1):
                        for row in rows:
                            x, y = row[column]
                            icon[y:y + 6, x:x + 6, :3] = np.clip(icon[y:y + 6, x:x + 6, :3] * 1.25 + (0.30 if wave == column else 0.12), 0, 1)
        lit = t - BLOW3 - 3
        for k, (x, y) in enumerate(bar):
            if lit >= k:
                fresh = lit - k < 2
                run = (t - CHEERS) % 8 == k and t >= CHEERS
                cell = icon[y:y + 5, x:x + 6]
                near = np.ones(cell.shape[:2], bool)
                if k == 3:
                    near = cell[..., :3].max(axis=-1) < 0.62     # the pointer is over this one: only the slot is lit
                face = np.zeros_like(cell)
                face[..., 3] = 1
                face[..., :3] = rgb(0xFFFFFF) if fresh else rgb(0x8A2BFF)
                if not fresh:
                    face[0, :, :3] = face[:, 0, :3] = rgb(0xD9B0FF)
                    face[-1, :, :3] = rgb(0x4B0AA8)
                    if run:
                        face[1:-1, 1:-1, :3] = rgb(0xFFFFFF)
                cell[near] = face[near]

    def speed(self, p, t, ix, iy):
        """Herzium's own lines, now behind the other one's back."""
        since = t - BLOW3 - 3
        if since < 0:
            return
        for k, (dy, length) in enumerate(((20, 9), (25, 14), (30, 8), (35, 15), (40, 11), (45, 7))):
            reach = length + (3 if (t + k * 2) % 4 < 2 else 0) + max(0, 44 - since * 8)
            start = ix - 2 - (k * 5 + t * 3) % 3
            p.row(start - reach, start, iy + dy, rgb(0xFFFFFF if k % 2 else 0xC08BFF))


# The file. ----------------------------------------------------------------------------------------------

def palette(pictures, colours=255):
    """One palette for the whole loop, the rare colours given their place."""
    from collections import Counter
    seen = Counter()
    for q in pictures:
        a = np.asarray(q)[DOT // 2::DOT, DOT // 2::DOT].reshape(-1, 3) >> 2
        k = (a[:, 0].astype(np.int32) << 12) | (a[:, 1].astype(np.int32) << 6) | a[:, 2]
        for v, c in zip(*np.unique(k, return_counts=True)):
            seen[int(v)] += int(c)
    keys = np.array(list(seen))
    col = np.stack([(keys >> 12) & 63, (keys >> 6) & 63, keys & 63], 1).astype(np.float32) * 4 + 2
    weight = np.array([seen[k] for k in keys], np.float32) ** 0.5
    rng = np.random.default_rng(3)
    mid = col[rng.choice(len(col), 1, p=weight / weight.sum())]
    far = ((col - mid[0]) ** 2).sum(1)
    for _ in range(colours - 1):
        q = far * weight
        mid = np.vstack([mid, col[rng.choice(len(col), p=q / q.sum())]])
        far = np.minimum(far, ((col - mid[-1]) ** 2).sum(1))
    for _ in range(12):
        near = ((col[:, None] - mid[None]) ** 2).sum(2).argmin(1)
        for i in range(colours):
            m = near == i
            if m.any():
                mid[i] = (col[m] * weight[m, None]).sum(0) / weight[m].sum()
    return np.clip(mid + 0.5, 0, 255).astype(np.uint8)


def tuned(a, pal, rounds=3):
    """The loop's palette moved to where this picture's colours are."""
    k = a >> 2
    key = (k[:, 0].astype(np.int32) << 12) | (k[:, 1].astype(np.int32) << 6) | k[:, 2]
    keys, n = np.unique(key, return_counts=True)
    col = np.stack([(keys >> 12) & 63, (keys >> 6) & 63, keys & 63], 1).astype(np.float32) * 4 + 2
    weight, mid = n.astype(np.float32) ** 0.5, pal.astype(np.float32).copy()
    for step in range(rounds + 1):
        d = ((col[:, None] - mid[None]) ** 2).sum(2)
        near = d.argmin(1)
        if step == rounds:
            break
        used = np.zeros(len(mid), bool)
        for i in np.unique(near):
            m = near == i
            mid[i] = (col[m] * weight[m, None]).sum(0) / weight[m].sum()
            used[i] = True
        idle = np.nonzero(~used)[0]
        worst = np.argsort(-(d.min(1) * weight))[:len(idle)]
        mid[idle[:len(worst)]] = col[worst]
    order = np.argsort(keys)
    return np.clip(mid + 0.5, 0, 255).astype(np.uint8), near[order][np.searchsorted(keys[order], key)].astype(np.uint8)


def save_gif(pictures, path, pal):
    frames, last = [], None
    for q in pictures:
        a = np.asarray(q)
        new = np.ones(a.shape[:2], bool) if last is None else (a != last).any(2)
        out = np.full(a.shape[:2], 255, np.uint8)
        mine, near = tuned(a[new], pal)
        out[new] = near
        last = a
        one = Image.fromarray(out, "P")
        one.putpalette([int(v) for c in mine for v in c] + [0] * (768 - 3 * len(mine)))
        frames.append(one)
    frames[0].save(path, save_all=True, append_images=frames[1:], duration=MS, loop=0, disposal=1, transparency=255, optimize=False)


SCENE = None


def one(t):
    global SCENE
    if SCENE is None:
        SCENE = Scene()
    return SCENE.frame(t)


if __name__ == "__main__":
    what, rest = sys.argv[1], sys.argv[2:]
    if what == "gif":
        with multiprocessing.Pool(3) as pool:
            pictures = pool.map(one, [(POSTER + i) % N for i in range(N)], chunksize=9)
        save_gif(pictures, rest[0], palette(pictures))
        print("%s: %d pictures, %.2f MB" % (rest[0], len(pictures), os.path.getsize(rest[0]) / 1e6))
    else:
        half = [one(int(t)).resize((W * DOT // 2, H * DOT // 2), Image.Resampling.LANCZOS) for t in rest]
        sheet = Image.new("RGB", (W * DOT, (H * DOT // 2 + 4) * ((len(half) + 1) // 2)))
        for i, q in enumerate(half):
            sheet.paste(q, (i % 2 * W * DOT // 2, i // 2 * (H * DOT // 2 + 4)))
        sheet.save(os.environ.get("SHEET", "sheet.png"))
