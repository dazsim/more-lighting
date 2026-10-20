#!/usr/bin/env python3
# draws the light textures, run from repo root
import os, random
from PIL import Image

OUT = "common/src/main/resources/assets/morelighting/textures/block"
ITEMS = "common/src/main/resources/assets/morelighting/textures/item"

def hexc(s):
    return tuple(int(s[i:i + 2], 16) for i in (0, 2, 4)) + (255,)

def img():
    return Image.new("RGBA", (16, 16))

def speckle(seed, pal, weights):
    rng = random.Random(seed)
    im = img()
    px = im.load()
    for x in range(16):
        for y in range(16):
            r = rng.random()
            acc = 0
            for c, w in zip(pal, weights):
                acc += w
                if r < acc:
                    px[x, y] = hexc(c)
                    break
    return im

def fitting():
    # off white powder coated metal
    return speckle("fitting", ["e4e2dc", "dad8d1", "ecebe6", "cfccc4"], [0.62, 0.2, 0.12, 0.06])

def diffuser(lit):
    # frosted glass, warm and bright in the middle when lit
    im = img()
    px = im.load()
    rng = random.Random("diffuser" + str(lit))
    for x in range(16):
        for y in range(16):
            d = max(abs(x - 7.5), abs(y - 7.5)) / 7.5
            if lit:
                base = (255, int(250 - 14 * d), int(226 - 40 * d))
            else:
                base = (int(214 - 10 * d), int(211 - 10 * d), int(203 - 10 * d))
            n = rng.choice([0, 0, 0, -4, 3])
            px[x, y] = tuple(max(0, min(255, v + n)) for v in base) + (255,)
    return im

def shade():
    # pale linen with a loose weave, tinted by dye in game
    im = img()
    px = im.load()
    rng = random.Random("shade")
    for x in range(16):
        for y in range(16):
            v = 236
            if y % 2 == 0 and (x + y // 2) % 4 == 0:
                v -= 10
            if x % 3 == 0 and rng.random() < 0.35:
                v -= 7
            v += rng.choice([0, 0, -3, 2])
            px[x, y] = (v, v - 3, v - 12, 255)
    for x in range(16):
        px[x, 0] = (214, 210, 198, 255)
        px[x, 15] = (214, 210, 198, 255)
    return im

def cord():
    im = img()
    px = im.load()
    for x in range(16):
        for y in range(16):
            px[x, y] = hexc("4a4642" if (x + y) % 4 == 0 else "2e2b28" if (x + y) % 4 != 2 else "3a3633")
    return im

def bulb_item():
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = im.load()
    GLASS, GLASS_LIT, GLASS_DARK, GLASS_EDGE = hexc("fff2bf"), hexc("ffffff"), hexc("e8cf7c"), hexc("9a8146")
    FIL = hexc("f39c1f")
    METAL, METAL_DARK, METAL_EDGE, TIP = hexc("c4c4c4"), hexc("8c8c8c"), hexc("3f3f3f"), hexc("2b2b2b")
    cx, cy, r = 7.5, 5.5, 5.0
    for x in range(16):
        for y in range(11):
            d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
            if d <= r - 0.6:
                px[x, y] = GLASS_DARK if (x - cx) + (y - cy) > 3.2 else GLASS
            elif d <= r + 0.4:
                px[x, y] = GLASS_EDGE
    # neck down to the cap
    for y in (10, 11):
        for x in range(5, 11):
            px[x, y] = GLASS_EDGE if x in (5, 10) else GLASS_DARK
    # highlight top left
    for a, b in [(4, 3), (4, 4), (5, 2), (6, 2), (4, 5)]:
        px[a, b] = GLASS_LIT
    # filament
    for a, b in [(6, 7), (6, 6), (7, 5), (8, 5), (9, 6), (9, 7)]:
        px[a, b] = FIL
    for y in (8, 9):
        px[6, y] = hexc("b8954a")
        px[9, y] = hexc("b8954a")
    # screw cap
    for y in range(12, 15):
        for x in range(5, 11):
            edge = x in (5, 10)
            px[x, y] = METAL_EDGE if edge else (METAL if y % 2 == 0 else METAL_DARK)
    for x in range(6, 10):
        px[x, 15] = TIP
    px[5, 15] = (0, 0, 0, 0)
    px[10, 15] = (0, 0, 0, 0)
    return im

def screwdriver():
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = im.load()
    OUTLINE = hexc("2b1d14")
    RED, RED_LIT, RED_DARK = hexc("b8322a"), hexc("e0574a"), hexc("7a1d17")
    METAL, METAL_LIT, METAL_DARK = hexc("a8a8a8"), hexc("e6e6e6"), hexc("5a5a5a")
    # handle, a fat diagonal from the bottom left
    for i in range(2, 8):
        x, y = i, 15 - i
        for dx, dy, c in [(0, 0, RED), (-1, 0, RED_LIT), (0, 1, RED_DARK), (1, 1, RED_DARK), (-1, -1, RED_LIT)]:
            px[x + dx, y + dy] = c
    for i in range(2, 8):
        x, y = i, 15 - i
        for dx, dy in [(-2, 0), (-2, -1), (-1, -2), (0, 2), (1, 2), (2, 1), (2, 2)]:
            a, b = x + dx, y + dy
            if 0 <= a < 16 and 0 <= b < 16 and px[a, b][3] == 0:
                px[a, b] = OUTLINE
    for a, b in [(1, 15), (0, 14), (1, 14), (0, 13)]:
        px[a, b] = OUTLINE
    px[1, 13] = RED_DARK
    px[2, 14] = RED_DARK
    # ferrule and shaft
    for i in range(8, 14):
        x, y = i, 15 - i
        px[x, y] = METAL if i < 13 else METAL_DARK
        px[x - 1, y] = METAL_LIT if i < 13 else METAL
        for a, b in [(x - 1, y - 1), (x + 1, y), (x, y + 1)]:
            if 0 <= a < 16 and 0 <= b < 16 and px[a, b][3] == 0:
                px[a, b] = OUTLINE
    px[8, 7] = METAL_DARK
    px[9, 7] = METAL_DARK
    px[14, 1] = OUTLINE
    return im

def floor_top():
    # iron frame round the panel, lit from the top left like vanilla, small bolt in each corner
    im = speckle("floor_top", ["b2b2b2", "aaaaaa", "b9b9b9", "a2a2a2"], [0.55, 0.25, 0.12, 0.08])
    px = im.load()
    for i in range(16):
        px[i, 0] = hexc("d2d2d2")
        px[0, i] = hexc("d2d2d2")
        px[i, 15] = hexc("6e6e6e")
        px[15, i] = hexc("6e6e6e")
    px[0, 15] = hexc("9a9a9a")
    px[15, 0] = hexc("9a9a9a")
    for x, y in [(1, 1), (14, 1), (1, 14), (14, 14)]:
        px[x, y] = hexc("5c5c5c")
    for x in range(2, 14):
        for y in range(2, 14):
            px[x, y] = hexc("4a4a4a")
    return im

def floor_side():
    # frame lip on top, then a darker steel plate down to the floor
    im = speckle("floor_side", ["8f8f8f", "989898", "868686", "9e9e9e"], [0.5, 0.25, 0.15, 0.1])
    px = im.load()
    for x in range(16):
        px[x, 0] = hexc("d2d2d2")
        px[x, 1] = hexc("adadad")
        px[x, 2] = hexc("6a6a6a")
        px[x, 15] = hexc("5e5e5e")
    for y in range(3, 15):
        px[0, y] = hexc("a4a4a4")
        px[15, y] = hexc("6e6e6e")
    for x in (3, 12):
        px[x, 8] = hexc("5c5c5c")
        px[x, 7] = hexc("b0b0b0")
    return im

def floor_bottom():
    return speckle("floor_bottom", ["828282", "8a8a8a", "7a7a7a", "929292"], [0.5, 0.25, 0.15, 0.1])

def floor_glow(lit):
    # frosted panel, near white so dye tints it cleanly, shadowed under the top and left lip
    im = img()
    px = im.load()
    rng = random.Random("floor_glow" + str(lit))
    for x in range(16):
        for y in range(16):
            d = max(abs(x - 7.5), abs(y - 7.5)) / 5.5
            if lit:
                base = (254 - 6 * d, 252 - 7 * d, 244 - 9 * d)
            else:
                base = (184 - 8 * d, 183 - 8 * d, 178 - 8 * d)
            k = 1.0
            inside = 2 <= x <= 13 and 2 <= y <= 13
            if inside and (x == 2 or y == 2):
                k = 0.84 if lit else 0.8
            elif inside and (x == 13 or y == 13):
                k = 0.93
            n = rng.choice([0, 0, -7, -4, -3, 3, 4])
            px[x, y] = tuple(max(0, min(255, int(v * k) + n)) for v in base) + (255,)
    return im

def main():
    os.makedirs(OUT, exist_ok=True)
    fitting().save(f"{OUT}/fitting.png")
    diffuser(True).save(f"{OUT}/diffuser_on.png")
    diffuser(False).save(f"{OUT}/diffuser_off.png")
    shade().save(f"{OUT}/shade.png")
    cord().save(f"{OUT}/cord.png")
    floor_top().save(f"{OUT}/floor_light_top.png")
    floor_side().save(f"{OUT}/floor_light_side.png")
    floor_bottom().save(f"{OUT}/floor_light_bottom.png")
    floor_glow(True).save(f"{OUT}/floor_light_glow_on.png")
    floor_glow(False).save(f"{OUT}/floor_light_glow_off.png")
    os.makedirs(ITEMS, exist_ok=True)
    bulb_item().save(f"{ITEMS}/bulb.png")
    # identical to the More Storage one, only used when that mod is missing
    screwdriver().save(f"{ITEMS}/screwdriver.png")

main()
