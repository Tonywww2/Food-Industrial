#!/usr/bin/env python3
"""Draw the cast-steel machine screens (machines/04). Rebuild existing PNGs with --force.

  textures/gui/window.png         256 x 256 window frame, cut into four corners by the screen
  textures/gui/panel_<colour>.png 256 x 256 side panel frames (blue info, green upgrades,
                                  orange input/output, red redstone)
  textures/gui/elements.png       slots, tank and energy frames, arrow, flame, lock, icons, buttons
  textures/gui/switches.png       native toolbar, port, scope and culture plate controls
  textures/gui/mode/<id>.png      12 x 12 process icons shared by machines with the same mode
  textures/gui/flavor/<id>.png    12 x 12 flavour selectors, including automatic selection
  textures/gui/immersive_panel.png  64 x 64 pieces of the panels of the immersive display (I37)

The element coordinates are mirrored in gui/client/Widgets.java, those of the panel texture in
machine/display/client/ImmersiveDisplay.java. The icons of the device wrench and the redprint are drawn
by tools/art/item_art.py since 2026-11-18.

Requires Pillow. Run: python tools/fi.py art gui [--force]
"""
import sys

from PIL import Image, ImageDraw

from art.draw.cast_steel import CASING, INSTRUMENT
from art.gui import mode_icons
from lib import assets, paths

ROOT = paths.ROOT
TEXTURES = paths.TEXTURES
FORCE = '--force' in sys.argv

# Shared material targets for machine casings (docs/machines/04-gui.md).
BLACK = CASING[0]
WHITE = '#ffffff'
STEEL = CASING[4]
SHADE = CASING[2]
RIM = CASING[7]
DEEP = '#22232c'
RECESS = CASING[1]
AMBER = INSTRUMENT[4]
LIGHT = INSTRUMENT[7]
SYMBOL = '#e1ddc9'
SLOT_DARK = '#191c27'
SLOT_FILL = CASING[6]
CLEAR = (0, 0, 0, 0)


def save(image, relative):
    assets.save_missing(image, TEXTURES / relative, FORCE)


def bevel(draw, x, y, w, h, fill, top, bottom):
    draw.rectangle((x, y, x + w - 1, y + h - 1), fill)
    draw.line((x, y + h - 1, x, y, x + w - 1, y), top)
    draw.line((x + 1, y + h - 1, x + w - 1, y + h - 1, x + w - 1, y + 1), bottom)


def rivet(draw, x, y):
    draw.rectangle((x + 1, y, x + 2, y + 3), DEEP)
    draw.rectangle((x, y + 1, x + 3, y + 2), DEEP)
    draw.line((x + 1, y, x + 2, y), RIM)
    draw.point((x, y + 1), RIM)
    draw.point((x + 1, y + 1), STEEL)
    draw.point((x + 2, y + 2), STEEL)


def frame(accent=None):
    image = Image.new('RGBA', (256, 256), CLEAR)
    draw = ImageDraw.Draw(image)
    for i, color in enumerate((BLACK, DEEP, STEEL)):
        draw.polygon([(i, 4), (4, i), (251, i), (255 - i, 4), (255 - i, 251),
                      (251, 255 - i), (4, 255 - i), (i, 251)], color)
    draw.line((1, 251, 1, 4, 4, 1, 251, 1), RIM)
    bevel(draw, 2, 2, 252, 252, SHADE if accent else STEEL, RIM, SHADE)
    if accent:
        # The header is above the 22 px content boundary even on a collapsed tab.
        draw.rectangle((3, 3, 252, 18), '#272933')
        draw.line((3, 19, 252, 19), accent)
        return image
    # The window is always 176 wide. The rightmost four pixels come from the far edge.
    # 18 px header. One clear pixel below the toolbar before the first zone.
    draw.rectangle((3, 3, 252, 16), '#34343e')
    draw.line((3, 17, 252, 17), BLACK)
    draw.rectangle((11, 6, 12, 13), AMBER)
    for x in (4, 168):
        rivet(draw, x, 8)
    # The inventory drawer is anchored to the bottom of both window heights.
    y = 256 - 98
    draw.line((3, y, 252, y), BLACK)
    bevel(draw, 3, y + 1, 250, 12, STEEL, '#696772', BLACK)
    for x in range(139, 168, 5):
        bevel(draw, x, y + 4, 3, 6, DEEP, BLACK, '#66666c')
    draw.rectangle((5, y + 13, 170, y + 91), DEEP)
    draw.rectangle((6, y + 69, 169, y + 70), SHADE)
    for x in (7, 154):
        draw.line((x, y + 69, x + 14, y + 69), AMBER)
    for x in (5, 167):
        rivet(draw, x, y + 91)
    draw.line((72, y + 92, 103, y + 92), BLACK)
    draw.line((74, y + 93, 101, y + 93), '#676772')
    return image


def slot(draw, x, y, fill, corner=None):
    bevel(draw, x, y, 18, 18, fill, SLOT_DARK, '#99969a')
    draw.line((x + 1, y + 16, x + 1, y + 1, x + 16, y + 1), '#444550')
    draw.point((x + 17, y), SHADE)
    draw.point((x, y + 17), SHADE)
    if corner:
        draw.line((x + 1, y + 3, x + 1, y + 1, x + 4, y + 1), corner)
        draw.line((x + 13, y + 16, x + 16, y + 16, x + 16, y + 14), corner)


def inset(draw, x, y, w, h):
    bevel(draw, x, y, w, h, RECESS, SLOT_DARK, '#99969a')
    draw.line((x + 1, y + 1, x + 1, y + h - 2), '#414652')


def arrow(draw, x, y, lit):
    """Both states use the same mask, so the advancing edge stays crisp."""
    for i in range(24):
        if i in (5, 11):
            continue
        height = 3 if i < 13 else 8 - round((i - 13) * 0.8)
        a, b = y + 8 - height, y + 8 + height
        draw.line((x + i, a, x + i, b), BLACK if lit else '#686975')
        if height:
            draw.line((x + i, a + 1, x + i, b - 1), AMBER if lit else '#53545f')
            draw.point((x + i, a + 1), LIGHT if lit else '#80808c')


def instruments(draw):
    # 12 x 64 strips are clipped from the bottom. Ribs mark five pixels each.
    for x, colors in ((50, ('#a02622', '#ff9361', '#dd4831')), (64, ('#944925', '#ffcc78', '#d68b3f'))):
        edge, light, fill = colors
        draw.rectangle((x, 32, x + 11, 95), edge)
        draw.rectangle((x + 1, 32, x + 8, 95), fill)
        draw.rectangle((x + 1, 32, x + 2, 95), light)
        for y in range(91, 31, -5):
            draw.line((x, y, x + 11, y), RECESS)
    for x, rows in ((80, ('...##.', '..##..', '.##...', '#####.', '..##..', '.##...', '.#....')),
                    (88, ('.####.', '#....#', '#.##.#', '#..###', '.##...', '..#...', '..###.'))):
        for j, row in enumerate(rows):
            for i, mark in enumerate(row):
                if mark == '#':
                    draw.point((x + i, 32 + j), LIGHT)
    for i in range(18):
        for j in range(5):
            draw.point((80 + i, 42 + j), AMBER if (i + j) % 6 < 3 else SHADE)
    # Port controller pictogram and its two feed pipes.
    for x, y, w in ((104, 54, 17), (133, 39, 16)):
        bevel(draw, x, y, w, 4, SHADE, RIM, DEEP)
        bevel(draw, x + (3 if x == 104 else 9), y - 2, 3, 8, STEEL, RIM, BLACK)
    draw.rounded_rectangle((120, 32, 133, 63), 3, SHADE, BLACK)
    draw.rectangle((123, 34, 124, 61), RIM)
    draw.rectangle((129, 34, 130, 61), DEEP)
    for y in (36, 43, 50, 57):
        bevel(draw, 119, y, 16, 3, AMBER, LIGHT, INSTRUMENT[2])
    for x in (121, 130):
        draw.rectangle((x, 64, x + 2, 65), DEEP)


FLAME = [
    '......#.......',
    '......##......',
    '..#...##......',
    '..#..###...#..',
    '.##..####..#..',
    '.##.#####.##..',
    '.##########...',
    '.###########..',
    '############..',
    '#############.',
    '#############.',
    '.###########..',
    '..#########...',
    '...#######....',
]


def flame(draw, x, y, color):
    """14 x 14 flame."""
    for dy, row in enumerate(FLAME):
        for dx, c in enumerate(row):
            if c == '#':
                draw.point((x + dx, y + dy), fill=color)


def lock(draw, x, y):
    """7 x 9 padlock."""
    gold = (240, 200, 60, 255)
    dark = (120, 90, 20, 255)
    draw.rectangle([x + 1, y, x + 5, y + 4], outline=dark)
    draw.rectangle([x, y + 4, x + 6, y + 8], fill=gold, outline=dark)
    draw.point((x + 3, y + 6), fill=dark)


def gas(draw, x, y):
    """8 x 8 cloud for gas tanks."""
    white = (235, 240, 245, 255)
    edge = (110, 120, 130, 255)
    draw.ellipse([x, y + 2, x + 4, y + 6], fill=white, outline=edge)
    draw.ellipse([x + 3, y, x + 7, y + 6], fill=white, outline=edge)
    draw.rectangle([x + 2, y + 4, x + 5, y + 6], fill=white)
    draw.line([x + 1, y + 7, x + 6, y + 7], fill=edge)


def vent_icons(draw, x, y):
    """8 x 8 venting switch icons: off, overflow, all."""
    bevel(draw, x, y + 2, 8, 4, DEEP, BLACK, RIM)
    bevel(draw, x, y + 1, 4, 6, SLOT_FILL, '#b2aeb0', BLACK)
    for i, color in enumerate([(235, 235, 240, 255), (255, 120, 90, 255)]):
        ox = x + 8 * (i + 1)
        draw.ellipse([ox, y + 3, ox + 4, y + 7], fill=color)
        draw.ellipse([ox + 3, y + 2, ox + 7, y + 7], fill=color)
        draw.line([ox + 3, y, ox + 3, y + 2], fill=color)
        if i == 1:
            draw.line([ox + 1, y, ox + 1, y + 2], fill=color)
            draw.line([ox + 5, y, ox + 5, y + 1], fill=color)


def icon(draw, index, row, painter):
    painter(draw, index * 16, row)


def icon_info(draw, x, y):
    draw.ellipse((x + 1, y + 1, x + 14, y + 14), '#467cc3', '#173960')
    draw.rectangle((x + 7, y + 3, x + 8, y + 4), WHITE)
    draw.rectangle((x + 7, y + 6, x + 8, y + 12), WHITE)
    draw.line((x + 6, y + 12, x + 9, y + 12), WHITE)


def icon_upgrades(draw, x, y):
    draw.polygon([(x + 1, y + 8), (x + 7, y + 2), (x + 8, y + 2), (x + 14, y + 8),
                  (x + 11, y + 8), (x + 11, y + 14), (x + 4, y + 14), (x + 4, y + 8)], '#4dae59', '#1c472f')
    draw.line((x + 3, y + 7, x + 7, y + 3, x + 8, y + 3), '#bbef91')
    draw.line((x + 5, y + 8, x + 5, y + 13), '#9dde82')


def icon_structure(draw, x, y):
    stone = (150, 150, 155, 255)
    for bx, by in [(1, 8), (8, 8), (4, 1)]:
        draw.rectangle([x + bx, y + by, x + bx + 6, y + by + 6], fill=stone, outline=SLOT_DARK)


def icon_mode(draw, x, y):
    metal = (170, 170, 180, 255)
    draw.ellipse([x + 2, y + 2, x + 13, y + 13], fill=metal, outline=SLOT_DARK)
    for px, py in [(7, 0), (7, 13), (0, 7), (13, 7)]:
        draw.rectangle([x + px, y + py, x + px + 1, y + py + 2 if py in (0, 13) else y + py + 1], fill=metal)
    draw.ellipse([x + 5, y + 5, x + 10, y + 10], fill=SLOT_DARK)


def icon_highlight(draw, x, y):
    red = (230, 60, 60, 255)
    draw.rectangle([x + 2, y + 2, x + 13, y + 13], outline=red)
    draw.rectangle([x + 3, y + 3, x + 12, y + 12], outline=red)
    draw.rectangle([x + 6, y + 6, x + 9, y + 9], fill=red)


def icon_display(draw, x, y):
    """Immersive display (I37): a small panel floating over a machine block."""
    frame = (30, 44, 56, 255)
    glow = (66, 224, 240, 255)
    draw.rectangle([x + 1, y + 1, x + 14, y + 7], fill=(18, 26, 34, 255), outline=frame)
    draw.rectangle([x + 3, y + 3, x + 5, y + 5], fill=(210, 220, 228, 255))
    draw.line([x + 7, y + 4, x + 9, y + 4], fill=glow)
    draw.rectangle([x + 10, y + 3, x + 12, y + 5], fill=glow)
    draw.line([x + 7, y + 8, x + 8, y + 9], fill=glow)
    draw.rectangle([x + 4, y + 10, x + 11, y + 14], fill=(150, 150, 155, 255), outline=SLOT_DARK)


# 8 x 8 icons of the small buttons in the redstone and input/output panels (2026-11-05)

def small_ignore(draw, x, y):
    draw.ellipse([x, y, x + 7, y + 7], outline=SYMBOL)
    draw.rectangle([x + 2, y + 3, x + 5, y + 4], fill=SYMBOL)


def small_torch(draw, x, y, head):
    draw.rectangle([x + 3, y + 3, x + 4, y + 7], fill=(130, 90, 50, 255))
    draw.rectangle([x + 2, y, x + 5, y + 2], fill=head)


def small_low(draw, x, y):
    small_torch(draw, x, y, (90, 20, 20, 255))


def small_high(draw, x, y):
    small_torch(draw, x, y, (255, 40, 40, 255))
    draw.point((x, y + 1), fill=(255, 120, 120, 255))
    draw.point((x + 7, y + 1), fill=(255, 120, 120, 255))


def small_disabled(draw, x, y):
    red = (200, 30, 30, 255)
    for i in range(7):
        draw.rectangle([x + i, y + i, x + i + 1, y + i], fill=red)
        draw.rectangle([x + 6 - i, y + i, x + 7 - i, y + i], fill=red)


def small_box(draw, x, y):
    draw.rectangle([x, y + 2, x + 3, y + 5], fill=(160, 120, 70, 255), outline=(90, 60, 30, 255))


def small_drop(draw, x, y):
    water = (60, 110, 220, 255)
    draw.rectangle([x + 1, y + 1, x + 2, y + 2], fill=water)
    draw.rectangle([x, y + 3, x + 3, y + 5], fill=water)
    draw.point((x, y + 3), fill=CLEAR)
    draw.point((x + 3, y + 3), fill=CLEAR)


def small_arrow(draw, x, y, color):
    """4 pixels wide arrow pointing right."""
    draw.rectangle([x, y + 3, x + 1, y + 4], fill=color)
    draw.polygon([(x + 2, y + 1), (x + 3, y + 3), (x + 3, y + 4), (x + 2, y + 6)], fill=color)


def small_in_items(draw, x, y):
    small_arrow(draw, x, y, (63, 118, 228, 255))
    small_box(draw, x + 4, y)


def small_in_fluids(draw, x, y):
    small_arrow(draw, x, y, (63, 118, 228, 255))
    small_drop(draw, x + 4, y)


def small_out_items(draw, x, y):
    small_box(draw, x, y)
    small_arrow(draw, x + 4, y, (224, 123, 39, 255))


def small_out_fluids(draw, x, y):
    small_drop(draw, x, y)
    small_arrow(draw, x + 4, y, (224, 123, 39, 255))


def small_back(draw, x, y):
    draw.polygon([(x, y + 3), (x + 3, y), (x + 3, y + 7), (x, y + 4)], fill=WHITE)
    draw.rectangle([x + 3, y + 3, x + 7, y + 4], fill=WHITE)


def button(draw, x, y, w, h, fill, light, dark):
    draw.rectangle([x, y, x + w - 1, y + h - 1], fill=fill, outline=BLACK)
    draw.line([x + 1, y + 1, x + w - 2, y + 1], fill=light)
    draw.line([x + 1, y + 1, x + 1, y + h - 2], fill=light)
    draw.line([x + 1, y + h - 2, x + w - 2, y + h - 2], fill=dark)
    draw.line([x + w - 2, y + 1, x + w - 2, y + h - 2], fill=dark)


def elements():
    image = Image.new('RGBA', (256, 256), CLEAR)
    draw = ImageDraw.Draw(image)
    # row 0: slots (normal, catalyst, main output, upgrade), arrow, flame, lock, gas
    slot(draw, 0, 0, SLOT_FILL)
    slot(draw, 18, 0, '#755e81', '#ead2ff')
    slot(draw, 36, 0, '#917044', LIGHT)
    slot(draw, 54, 0, '#76624d', '#ffcf80')
    slot(draw, 152, 32, CASING[5])
    arrow(draw, 80, 0, False)
    arrow(draw, 104, 0, True)
    flame(draw, 128, 0, '#898893')
    flame(draw, 142, 0, AMBER)
    draw.polygon([(145, 11), (149, 5), (152, 11), (150, 13), (147, 13)], LIGHT)
    lock(draw, 160, 0)
    gas(draw, 168, 0)
    vent_icons(draw, 176, 0)
    # row 32: gauges, energy strips, power symbols, header stripes and controller.
    inset(draw, 0, 32, 18, 64)
    inset(draw, 36, 32, 14, 64)
    instruments(draw)
    for y in (32, 35, 38):
        bevel(draw, 176, y, 12, 2, SHADE, DEEP, STEEL)
    # Narrow vent switches: closed, overflow only, always open.
    draw.line((192, 34, 195, 34), RECESS)
    draw.line((192, 35, 195, 35), RIM)
    draw.line((196, 35, 199, 35), WHITE)
    draw.rectangle((197, 32, 198, 34), WHITE)
    for x in (200, 202):
        draw.line((x, 32, x, 36), '#ff895a')
        draw.line((x + 1, 32, x + 1, 36), '#893629')
    # Compact padlock and vapour glyph for 6-8 px tanks.
    draw.rectangle((209, 32, 212, 36), outline=LIGHT)
    draw.rectangle((208, 35, 213, 38), AMBER, BLACK)
    draw.point((210, 36), BLACK)
    for x in (215, 218):
        draw.line((x, 37, x, 36, x + 1, 35, x + 1, 34, x, 33, x, 32), WHITE)
    draw.line((214, 38, 219, 38), RIM)
    # row 100: panel icons
    # (columns 2 and 3 were the input/output and redstone panel icons; those tabs show items since 2026-11-05)
    for index, painter in {0: icon_info, 1: icon_upgrades, 4: icon_structure, 5: icon_mode, 6: icon_highlight,
                           7: icon_display}.items():
        icon(draw, index, 100, painter)
    # row 132: 8 x 8 icons of the small panel buttons
    for index, painter in enumerate([small_ignore, small_low, small_high, small_disabled, small_in_items,
                                     small_in_fluids, small_out_items, small_out_fluids, small_back]):
        painter(draw, index * 8, 132)
    # row 160: buttons 120 x 20 (normal, hover), row 180: selected
    button(draw, 0, 160, 120, 20, '#51515e', '#9b9aa4', '#272631')
    button(draw, 120, 160, 120, 20, '#766044', LIGHT, '#47382e')
    button(draw, 0, 180, 120, 20, '#397857', '#244331', '#89cc94')
    return image


def immersive_panel():
    """
    Texture of the panels of the immersive display (machines/04 §9.2), 64 x 64: the backing frame at 0,0
    (16 x 16, 3-pixel corners, stretched), a slot at 16,0 (18 x 18), the progress arrow empty at 0,20 and full
    at 24,20 (24 x 17), a white square at 40,0 (4 x 4), a steam puff at 48,0 (6 x 6), a bubble at 56,0 (4 x 4).
    """
    image = Image.new('RGBA', (64, 64), CLEAR)
    draw = ImageDraw.Draw(image)
    # backing: dark translucent glass, a thin steel edge, amber corner marks
    draw.rectangle([0, 0, 15, 15], fill=(27, 27, 37, 196))
    draw.rectangle([0, 0, 15, 15], outline=(141, 139, 145, 235))
    for x, y in [(0, 0), (15, 0), (0, 15), (15, 15)]:
        draw.point((x, y), fill=CLEAR)
    for x, y in [(1, 1), (14, 1), (1, 14), (14, 14)]:
        draw.point((x, y), fill=(230, 145, 73, 235))
    # slot: sunken, dark, lit from the top left
    draw.rectangle([16, 0, 33, 17], fill=(8, 12, 18, 150))
    draw.line([16, 0, 33, 0], fill=(40, 52, 64, 255))
    draw.line([16, 0, 16, 17], fill=(40, 52, 64, 255))
    draw.line([17, 17, 33, 17], fill=(120, 138, 154, 255))
    draw.line([33, 1, 33, 17], fill=(120, 138, 154, 255))
    # arrows: the outline of the window's arrow, empty and lit
    for x, colour, edge in ((0, (58, 70, 84, 230), (30, 38, 48, 255)), (24, AMBER, (83, 46, 28, 255))):
        y = 20
        draw.rectangle([x + 1, y + 6, x + 13, y + 10], fill=colour, outline=edge)
        for i in range(8):
            draw.line([x + 13 + i, y + 1 + i, x + 13 + i, y + 15 - i], fill=colour)
        for i in range(9):
            draw.point((x + 13 + i, y + i), fill=edge)
            draw.point((x + 13 + i, y + 16 - i), fill=edge)
        draw.line([x + 13, y + 1, x + 13, y + 5], fill=edge)
        draw.line([x + 13, y + 11, x + 13, y + 15], fill=edge)
        draw.line([x + 14, y + 6, x + 14, y + 10], fill=colour)
    # white, steam puff, bubble
    draw.rectangle([40, 0, 43, 3], fill=WHITE)
    for dx, dy, alpha in [(1, 0, 150), (2, 0, 190), (3, 0, 190), (4, 0, 150), (0, 1, 150), (5, 1, 150), (0, 4, 150), (5, 4, 150),
                          (1, 5, 150), (2, 5, 190), (3, 5, 190), (4, 5, 150)]:
        draw.point((48 + dx, dy), fill=(255, 255, 255, alpha))
    draw.rectangle([49, 1, 52, 4], fill=(255, 255, 255, 235))
    draw.rectangle([48, 2, 53, 3], fill=(255, 255, 255, 235))
    draw.rectangle([50, 0, 51, 5], fill=(255, 255, 255, 235))
    draw.ellipse([56, 0, 59, 3], outline=(214, 250, 255, 255))
    draw.point((57, 1), fill=(255, 255, 255, 255))
    return image


def main():
    save(frame(), 'gui/window.png')
    for name, color in {'blue': '#6eb0ef', 'green': '#80c680', 'orange': '#f3ac52', 'red': '#ec7362'}.items():
        save(frame(color), f'gui/panel_{name}.png')
    save(elements(), 'gui/elements.png')
    save(mode_icons.switches(), 'gui/switches.png')
    for folder, icons in (('mode', mode_icons.MODES), ('flavor', mode_icons.FLAVORS)):
        for name, pattern in icons.items():
            save(mode_icons.sprite(pattern), f'gui/{folder}/{name}.png')
    save(immersive_panel(), 'gui/immersive_panel.png')


if __name__ == '__main__':
    main()
