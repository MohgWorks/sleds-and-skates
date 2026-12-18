"""Draws the Sleds & Skates textures. Needs the vanilla client textures unpacked (VANILLA_TEXTURES,
default /tmp/vanilla/x/assets/minecraft/textures/) because sled colors come from each wood's planks.
Usage: python3 tools/make_textures.py <common/src/main/resources>"""
import math
import os
import sys

from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from px import VT, sprite  # noqa: E402
from sk_items import WOODS, skate, sled, wood_ramp, STEEL  # noqa: E402

NS = 'sledsandskates'


def save(im, root, path):
    full = os.path.join(root, f'assets/{NS}/textures', path)
    os.makedirs(os.path.dirname(full), exist_ok=True)
    im.save(full)


def planks(wood):
    name = 'bamboo_planks' if wood == 'bamboo' else f'{wood}_planks'
    return Image.open(VT + f'block/{name}.png').convert('RGBA')


def tile(dst, src, box, shade=1.0):
    x0, y0, x1, y1 = box
    for y in range(y0, y1):
        for x in range(x0, x1):
            r, g, b, a = src.getpixel((x % 16, y % 16))
            dst.putpixel((x, y), (int(r * shade), int(g * shade), int(b * shade), 255))


def steel(dst, box):
    x0, y0, x1, y1 = box
    ramp = [STEEL['k'], STEEL['s'], STEEL['t'], STEEL['u']]
    for y in range(y0, y1):
        for x in range(x0, x1):
            dst.putpixel((x, y), ramp[1 + (x + y) % 3 if (x + y) % 5 else 1])


def box_uv(u, v, w, h, d):
    """Bounding rect of a CubeListBuilder box's UV layout."""
    return (u, v, u + 2 * (d + w), v + d + h)


def sled_entity(wood, chest):
    im = Image.new('RGBA', (128, 128 if chest else 32), (0, 0, 0, 0))
    p = planks(wood)
    deck = box_uv(0, 0, 24, 2, 12)
    tile(im, p, deck)
    # Darker plank edges on the deck sides.
    tile(im, p, (deck[0], 12, deck[2], 14), 0.7)
    tile(im, p, box_uv(72, 0, 1, 2, 12), 0.8)
    for side in range(2):
        steel(im, box_uv(0, 16 + side * 3, 26, 1, 1))
        steel(im, (56, 16 + side * 7, 64, 16 + side * 7 + 7))
        tile(im, p, box_uv(66, 16 + side * 4, 1, 2, 1), 0.6)
    if chest:
        src_wood = wood if os.path.exists(VT + f'entity/chest_boat/{wood}.png') else 'oak'
        boat = Image.open(VT + f'entity/chest_boat/{src_wood}.png').convert('RGBA')
        region = boat.crop((0, 59, 48, 96))
        im.paste(region, (0, 59))
    return im


def broom():
    pal = {'k': (58, 38, 22, 255), 's': (112, 76, 42, 255), 'S': (150, 104, 60, 255),
           'y': (214, 182, 92, 255), 'Y': (240, 214, 124, 255), 'o': (160, 128, 56, 255), 'r': (176, 52, 44, 255)}
    rows = [
        "..............ks",
        ".............ksS",
        "............ksS.",
        "...........ksS..",
        "..........ksS...",
        ".........ksS....",
        "........ksS.....",
        ".......ksS......",
        "......ksS.......",
        ".....rrS........",
        "...oyrrr........",
        "..oyYyrr........",
        ".oyYyYyo........",
        "oyYyYyo.........",
        "oyYyYo..........",
        ".ooo............",
    ]
    return sprite(rows, pal)


RINGS = [  # (outer radius in 16ths of a block, color)
    (24, (44, 92, 178)),
    (18, (236, 240, 246)),
    (12, (196, 46, 42)),
    (6, (236, 240, 246)),
    (2, (196, 46, 42)),
]


def house(size):
    """Target rings: blue 12 ft, white 8 ft, red 4 ft, white button, red pin (scaled to 3 blocks)."""
    im = Image.new('RGBA', (size, size), (0, 0, 0, 0))
    scale = size / 48
    c = size / 2
    for y in range(size):
        for x in range(size):
            r = math.hypot(x + 0.5 - c, y + 0.5 - c) / scale
            for outer, color in reversed(RINGS):
                if r <= outer:
                    shade = 0.92 if (x * 7 + y * 3) % 11 == 0 else 1.0
                    im.putpixel((x, y), tuple(int(v * shade) for v in color) + (255,))
                    break
    return im


def handle():
    """Grayscale handle, tinted with the stone's dye color in game."""
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            v = 230 if y < 2 else (200 if (x + y) % 4 else 180)
            im.putpixel((x, y), (v, v, v, 255))
    return im


def blade():
    im = Image.new('RGBA', (32, 16), (0, 0, 0, 0))
    steel(im, (0, 0, 20, 10))
    steel(im, (0, 12, 12, 14))
    return im


def main(root):
    design = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'art')
    save(Image.open(os.path.join(design, 'ice_skates_equipment.png')), root, 'entity/equipment/humanoid/ice_skates.png')
    save(skate(), root, 'item/ice_skates.png')
    for wood in WOODS:
        ramp = wood_ramp(wood)
        save(sled(ramp), root, f'item/{wood}_sled.png')
        save(sled(ramp, chest=True), root, f'item/{wood}_chest_sled.png')
        save(sled_entity(wood, False), root, f'entity/sled/{wood}.png')
        save(sled_entity(wood, True), root, f'entity/chest_sled/{wood}.png')
    save(blade(), root, 'entity/skate_blade.png')
    save(broom(), root, 'item/broom.png')
    save(handle(), root, 'block/curling_stone_handle.png')
    save(house(48), root, 'block/curling_house.png')
    save(house(16), root, 'item/curling_house.png')


if __name__ == '__main__':
    main(sys.argv[1])
