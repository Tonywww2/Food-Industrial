"""Shared 9-level hue-shifted pixel-art palette and drawing helpers for Food Industrial item textures & templates.

Aligned with the approved machine palettes in tools/art/draw/pixels.py (CONVENTIONS.md §11) and the approved
item reference aesthetic (Approved Textures v3, 16x Minecraft grid, upper-left light, hue-shifted outlines, binary
alpha for all items and opaque fluids; alpha 200/255 for gas fluids).
"""
from PIL import Image


def rgb(hex_str):
    h = hex_str.lstrip('#')
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16))


class Ramp:
    """9-level hue-shifted color ramp: index 0 (deep tinted outline) .. 4 (base) .. 8 (specular highlight)."""

    def __init__(self, *hex_colors):
        cs = [rgb(c) for c in hex_colors]
        if len(cs) == 9:
            self.shades = tuple(cs)
        elif len(cs) == 5:
            out = []
            for i in range(9):
                if i % 2 == 0:
                    out.append(cs[i // 2])
                else:
                    a, b = cs[i // 2], cs[i // 2 + 1]
                    out.append(tuple((x + y) // 2 for x, y in zip(a, b)))
            self.shades = tuple(out)
        else:
            raise ValueError(f'Ramp requires 5 or 9 colors, got {len(cs)}')

    def __getitem__(self, idx):
        return self.shades[max(0, min(8, idx))]


# ---- Approved 9-level hue-shifted material ramps (matching draw/pixels.py & Approved Textures v3) ----
RAMPS = {
    # Industrial metals & tech (aligned with draw/pixels.py)
    'iron':       Ramp('#1d1e23', '#2e3037', '#43464f', '#5b5f69', '#757983', '#9499a2', '#b6bbc3', '#d7dbe0', '#f4f6f8'),
    'dark_iron':  Ramp('#141518', '#1f2126', '#2d3036', '#3e4249', '#52565e', '#696e76', '#838890', '#a4a9b0', '#ccd0d6'),
    'steel':      Ramp('#3b424a', '#535c66', '#6e7985', '#8b96a2', '#aab4bf', '#c5cdd6', '#dce2e8', '#edf1f4', '#ffffff'),
    'slate':      Ramp('#1d252c', '#29343e', '#364451', '#455666', '#56697a', '#6c8192', '#879cac', '#a9bcc9', '#d2e0e8'),
    'brass':      Ramp('#4a2f0b', '#6b4713', '#8f631d', '#b07e28', '#cb9734', '#dfaf48', '#eec664', '#f8dc8c', '#fff2c2'),
    'copper':     Ramp('#451c12', '#642b1c', '#843c27', '#a24e34', '#be6243', '#d47958', '#e59472', '#f3b394', '#fcd8c4'),
    'lead':       Ramp('#242730', '#363b47', '#4a5060', '#60687a', '#788094', '#929aad', '#adb5c6', '#c9d0de', '#e6eaf2'),
    'graphite':   Ramp('#111216', '#1b1d23', '#272a32', '#363a44', '#484d58', '#5e6470', '#79808c', '#9aa0ab', '#c4c9d2'),
    'white':      Ramp('#5d6870', '#7c878f', '#9da7ae', '#bcc4c9', '#d4dade', '#e5eaec', '#f0f3f5', '#f8fafa', '#ffffff'),
    'glass':      Ramp('#324d5c', '#4a6e80', '#6590a4', '#84b0c4', '#a5cddc', '#c3e2ed', '#dcf0f7', '#eef8fc', '#ffffff'),
    'green_glass':Ramp('#143522', '#1f5032', '#2c6e44', '#3c8c58', '#52aa6e', '#72c488', '#99daa8', '#c4eccb', '#ebfaed'),
    'cyan':       Ramp('#0f3842', '#175a68', '#207d8e', '#2ea2b4', '#44c4d4', '#6adce8', '#9aeef6', '#caf8fc', '#efffff'),
    # Wood, paper, cloth
    'wood':       Ramp('#3b2410', '#503217', '#664320', '#7a522a', '#8e6235', '#a37444', '#b88a58', '#cda372', '#e4c298'),
    'oak':        Ramp('#432e16', '#5e4221', '#7a582e', '#946e3c', '#ae854c', '#c49b60', '#d6b27a', '#e6ca9a', '#f5e2c0'),
    'bamboo':     Ramp('#484018', '#685e24', '#8a7e32', '#aa9c44', '#c4b658', '#d8cc74', '#e8de94', '#f4edb8', '#fcf8dc'),
    'paper':      Ramp('#5a4e3e', '#7c6e58', '#9d8e74', '#bcae92', '#d4c8ae', '#e5dcc6', '#f0ead8', '#f8f4e8', '#fffdf6'),
    'kraft':      Ramp('#4a3016', '#694522', '#885c30', '#a67440', '#bf8c54', '#d4a46e', '#e4bc8c', '#f0d3ae', '#fae8cf'),
    'cloth':      Ramp('#4f473a', '#6e6452', '#8e826c', '#ada088', '#c8bca4', '#dcd3be', '#eae4d4', '#f4f0e5', '#fcfaf4'),
    # Rich organics & food hues (hue-shifted like Approved Textures v3)
    'red':        Ramp('#4a0e12', '#70161c', '#982026', '#bc2c2c', '#d83e34', '#ea5b48', '#f67d64', '#fba68c', '#fdd4c4'),
    'crimson':    Ramp('#3e0b18', '#601224', '#861b34', '#a82644', '#c83656', '#de5472', '#ee7892', '#f8a4b6', '#fcd4de'),
    'orange':     Ramp('#5a2008', '#80320e', '#a84814', '#cc621a', '#e87e22', '#f69c34', '#feba52', '#fed480', '#ffecba'),
    'yellow':     Ramp('#643c08', '#8a560e', '#b07416', '#d2941e', '#ecb42a', '#f8cc40', '#fde064', '#fef096', '#fff9cc'),
    'lime':       Ramp('#244412', '#38641a', '#4e8624', '#68a630', '#84c23e', '#a2d854', '#c0ea74', '#dcf69e', '#f0fccb'),
    'green':      Ramp('#123218', '#1d4c24', '#2a6830', '#3a843c', '#4ea04a', '#6ab85e', '#8cd078', '#b4e49e', '#dcf5cc'),
    'olive':      Ramp('#2b3612', '#42521c', '#5a6e28', '#748a34', '#8ea444', '#a8bc5a', '#c2d278', '#dae69e', '#eff5c8'),
    'teal':       Ramp('#0e2f2d', '#184946', '#246662', '#32847e', '#46a29a', '#64beb4', '#8ad6cc', '#b8eae2', '#e2f8f4'),
    'blue':       Ramp('#14224a', '#1e3570', '#2a4c98', '#3866bc', '#4c84dc', '#6aa2ee', '#90bff8', '#badafc', '#e2f1ff'),
    'ice':        Ramp('#2e4c78', '#446ea2', '#5e92c8', '#7cb4e4', '#9ed0f4', '#bfe2fa', '#daf0fd', '#eef8ff', '#ffffff'),
    'purple':     Ramp('#2c1248', '#441e6e', '#602c96', '#7c3ebc', '#9856dc', '#b474ee', '#cc98f8', '#e2c0fc', '#f4e4ff'),
    'pink':       Ramp('#561830', '#7e2648', '#a63862', '#c8507c', '#e26e98', '#f090b2', '#f8b2ca', '#fcd2e0', '#feecf2'),
    'brown':      Ramp('#32190c', '#4a2614', '#64351d', '#7e4628', '#985a36', '#b07248', '#c68d60', '#dab086', '#eed4b4'),
    'choco':      Ramp('#241008', '#36190d', '#4a2414', '#60321d', '#764228', '#8e5638', '#a86e4c', '#c28c68', '#dcb292'),
    'flesh':      Ramp('#6c3834', '#904e48', '#b26860', '#cc847a', '#e0a096', '#eeb9ae', '#f6cfc6', '#fbe4de', '#fff5f2'),
    'meat':       Ramp('#4c1414', '#722020', '#983030', '#ba4440', '#d45c54', '#e6786e', '#f29a8e', '#f9beb4', '#fde0da'),
    'gold_grain': Ramp('#5c3e12', '#7e561c', '#a07228', '#be8e36', '#d6aa48', '#e6c262', '#f2d882', '#f9eaac', '#fdf6d8'),
    'cream':      Ramp('#6c5e44', '#8c7c5c', '#ac9b76', '#c8b892', '#ded1ae', '#ece2c6', '#f4edda', '#faf6ea', '#fffdf7'),
    'terracotta': Ramp('#4a2216', '#683222', '#864430', '#a25840', '#bc6e52', '#d28668', '#e4a084', '#f1beaa', '#fadcd0'),
}

# Item tinting uses level 6 as its base. Fixed layers and fluids bypass this ramp.
# Level '1' (28) yields ~38% brightness -> rich crisp tinted outline even for very pale materials (salt/flour/milk)
# Level '6' (166) yields exact 100% base color; '9' (246) yields crisp specular highlight.
GRAY_LEVELS = {
    '1': 28,
    '2': 58,
    '3': 88,
    '4': 118,
    '5': 144,
    '6': 166,
    '7': 192,
    '8': 218,
    '9': 246,
}


def make_palette(spec):
    """Builds a char -> (r, g, b) dict from {char: ('ramp_name', level)} or {char: '#rrggbb'}."""
    out = {}
    for ch, val in spec.items():
        if isinstance(val, tuple) and len(val) == 2 and isinstance(val[0], str):
            out[ch] = RAMPS[val[0]][val[1]]
        elif isinstance(val, tuple) and len(val) == 3:
            out[ch] = val
        elif isinstance(val, str):
            out[ch] = rgb(val)
        else:
            raise ValueError(f'Invalid palette entry {ch!r}: {val!r}')
    return out


# The rubber door's wood and iron, shared by the block faces (art/draw/doors.py) and the item icon (item_art.py)
# so the two match: the rubber trapdoor's colours on nine light levels (2026-12-15).
RUBBER_WOOD = ('#5d5748', '#8d866a', '#c3ba8f', '#dcd3a6', '#efe9bc', '#f4efc3', '#f8f3cc', '#fbf7d8', '#fffbe6')
DOOR_IRON = ('#1f1c17', '#2e2a24', '#3d3830', '#4c463c', '#5b5448', '#6c6556', '#7e7766', '#918a78', '#a7a08d')

# Silver, cool and slightly blue, shared by the silver ore's specks (art/draw/ores.py) and the raw silver and silver
# ingot icons (item_art.py) so they match (2026-12-16).
SILVER = ('#2b2f3a', '#434957', '#5f6676', '#7d8594', '#9ba3b0', '#b9c0cb', '#d3d8e0', '#e8ebf0', '#ffffff')

# The metal ores of 2026-12-17 (content.world.OreMetal), one nine-level ramp each, shared like silver's by the ore's specks,
# the raw metal and the ingot; the aluminium ore and raw aluminium use the bauxite ramp, its ingot the aluminium one. The
# hues are told apart at a glance (docs/texture-requirements.md lists them).
METAL_RAMPS = {
    'silver':     SILVER,
    'nickel':     ('#2f2d22', '#4a4736', '#69654c', '#878266', '#a5a083', '#c0bb9e', '#d6d2b8', '#e9e6d2', '#fbfaee'),
    'cobalt':     ('#0c1638', '#16265c', '#223a85', '#3152ab', '#456dc9', '#6489de', '#88a8ec', '#b3c9f6', '#e3ecff'),
    'tin':        ('#3a3935', '#5a5853', '#7a7872', '#999791', '#b5b3ad', '#cbc9c3', '#dddbd6', '#ecebe7', '#fafaf7'),
    'bauxite':    ('#4a2418', '#6b3726', '#8c4d37', '#a8664a', '#c07f60', '#d29a7b', '#e0b498', '#ecceb7', '#f8e7d8'),
    'aluminum':   ('#5a6066', '#7b8288', '#9ba1a7', '#b8bdc2', '#d0d4d8', '#e0e3e6', '#eceef0', '#f5f6f7', '#ffffff'),
    'zinc':       ('#1f2b2f', '#324348', '#475d63', '#5e777d', '#779197', '#93abb0', '#b0c5c9', '#cfdfe1', '#eef8f9'),
    'vanadium':   ('#28222f', '#3d3448', '#544863', '#6c5e7e', '#857798', '#9f92b1', '#b9aec8', '#d4cbde', '#f0ebf5'),
    'rhodium':    ('#4a5563', '#6c7889', '#8f9cad', '#b0bccb', '#cdd7e3', '#e1e8f0', '#eef3f8', '#f8fbfe', '#ffffff'),
    'molybdenum': ('#121820', '#1d2733', '#2a3848', '#3a4b5e', '#4c6075', '#62788e', '#7c92a7', '#9fb2c4', '#cbd8e4'),
    'bismuth':    ('#2e2229', '#47343f', '#634957', '#7f5f70', '#9a7889', '#b394a2', '#c9b0bc', '#dfcdd5', '#f6ecf0'),
    'platinum':   ('#4a3e2c', '#6e5f45', '#93825f', '#b4a47c', '#cfc19a', '#e2d7b6', '#efe8cf', '#f8f3e5', '#fffdf6'),
    'tungsten':   ('#141414', '#1f1f1f', '#2c2c2c', '#3b3b3a', '#4b4b49', '#5e5e5b', '#75746f', '#94928c', '#bdbab3'),
    # palladium (2026-12-17 evening): silvery white, but duller and darker than platinum and rhodium, so it is the
    # dark cool grey of the three noble metals
    'palladium':  ('#2a2e31', '#3c4145', '#50565b', '#666d72', '#7d858a', '#959da2', '#adb4b9', '#c4cace', '#dbe0e3'),
}
# Which ramp each metal's ore specks, raw metal and ingot use (aluminium: bauxite for the ore and the raw metal).
METALS = {metal: (('bauxite', 'bauxite', 'aluminum') if metal == 'aluminum' else (metal, metal, metal))
          for metal in METAL_RAMPS if metal != 'bauxite'}
# Oil shale, dark layered rock, and coke, a dark grey porous lump (2026-12-17).
OIL_SHALE = ('#1a1815', '#221f1b', '#2a2621', '#322d27', '#3b352e', '#453e35', '#50483e', '#5d5449', '#6c6256')
COKE = ('#0f0f10', '#19191b', '#252528', '#333337', '#424247', '#535359', '#67676e', '#808088', '#a5a5ad')

# Standalone inventory items use higher contrast at 16 px. Keep the fixed layers
# of tinted templates on RAMPS so a change to an icon cannot recolour every jar.
ITEM_RAMPS = {
    # Neutral iron, blue-black cast parts, warm fittings and high-chroma inlays.
    'iron':        Ramp('#252527', '#343435', '#515153', '#656566', '#79797b', '#a2a2a4', '#c4c4c6', '#dfdfdf', '#ffffff'),
    'steel':       Ramp('#353434', '#535354', '#717073', '#959597', '#acaeb0', '#c7c9cc', '#e2e3e5', '#f0f1f2', '#ffffff'),
    'silver':      Ramp(*SILVER),
    **{name: Ramp(*ramp) for name, ramp in METAL_RAMPS.items() if name != 'silver'},
    'coke':        Ramp(*COKE),
    'slate':       Ramp('#181d22', '#252c30', '#333d42', '#485256', '#626e73', '#859195', '#9fabad', '#cad2d3', '#eff5f5'),
    'brass':       Ramp('#69300b', '#874009', '#ab6110', '#d58b12', '#e9ad18', '#f7ce39', '#ffe458', '#fff8a1', '#fffff1'),
    'copper':      Ramp('#572617', '#763622', '#94432a', '#b95632', '#dc6c42', '#f48962', '#fca080', '#ffc2ae', '#ffe4c9'),
    'lead':        Ramp('#22263a', '#34394c', '#484d63', '#60637a', '#787e93', '#999eb1', '#b0b7ca', '#d7dbe6', '#eef1f9'),
    'graphite':    Ramp('#0e0d12', '#1a191d', '#27262e', '#36343e', '#474754', '#595e6d', '#757d91', '#9da4b6', '#d1d6df'),
    'glass':       Ramp('#3a5986', '#5584b4', '#6b97c4', '#87aed3', '#a1c3e6', '#bdd5f0', '#d4e7f8', '#e7f3ff', '#fbffff'),
    'green_glass': Ramp('#0d321e', '#12482e', '#14633d', '#208851', '#32a266', '#54c98b', '#89e0a8', '#bbf2cb', '#edfff0'),
    'cyan':        Ramp('#104844', '#115f58', '#107e7b', '#159b97', '#20c2b5', '#37e2d0', '#67f7df', '#b2fff1', '#f2fffa'),
    # Gold-brown wood, pale paper and warm cloth.
    'wood':        Ramp('#322111', '#4c3315', '#66491e', '#815d29', '#977038', '#b58a49', '#d0a761', '#e6c689', '#fbe8b8'),
    'oak':         Ramp('#3b2813', '#56401e', '#745629', '#92703a', '#ac874d', '#c7a365', '#e2bf7f', '#f2d59c', '#fff1cc'),
    'paper':       Ramp('#4b4743', '#726d65', '#9a958a', '#b5b2a9', '#d4d2c9', '#e3e3dc', '#f0f0e9', '#fcfbf0', '#fffffc'),
    'kraft':       Ramp('#472913', '#68401c', '#8b571f', '#a86c2b', '#c08943', '#dca75a', '#edc17a', '#f8d99d', '#fff0c5'),
    'cloth':       Ramp('#514034', '#72614f', '#958069', '#b09d82', '#ccbb9c', '#e0d4b4', '#efe7d0', '#fbf5e6', '#fffdf2'),
    'red_paper':   Ramp('#681425', '#8c1d2d', '#a92732', '#c73437', '#df4140', '#f6584d', '#ff7965', '#ffa388', '#ffd9ad'),
    # Fruit, blossoms, leaves and grain. Keep the highlights warm and the red shadows cool.
    'red':         Ramp('#50090f', '#780e17', '#a7101e', '#d61626', '#f52232', '#ff4047', '#ff6468', '#ff9a9e', '#ffd1c4'),
    'crimson':     Ramp('#430d19', '#640e20', '#890d29', '#aa1c38', '#c93247', '#e74862', '#f47386', '#ffa6ad', '#ffcec9'),
    'orange':      Ramp('#652209', '#8a3401', '#b44500', '#d76504', '#f8860b', '#ffa232', '#ffb95c', '#ffd484', '#fff0b9'),
    'yellow':      Ramp('#753704', '#995008', '#be7412', '#dc9716', '#f0bb26', '#fbd747', '#ffeb69', '#fff593', '#fffeda'),
    'lime':        Ramp('#243d0e', '#385512', '#486e1b', '#518d1c', '#68ac27', '#7dce30', '#9de643', '#bff26a', '#e4ffad'),
    'green':       Ramp('#0d3515', '#15491c', '#166124', '#207c2b', '#339b36', '#50bb41', '#7ad959', '#a4ef7c', '#dbffb3'),
    'olive':       Ramp('#303813', '#464f16', '#59681c', '#708426', '#859e32', '#a1b73e', '#bccf56', '#d9e986', '#eff6b3'),
    'teal':        Ramp('#0d342f', '#114e45', '#12695b', '#188475', '#2aa58d', '#4ac1a4', '#78ddbe', '#a2ecd5', '#e0fff0'),
    'blue':        Ramp('#081a49', '#0c286e', '#143f92', '#2154b1', '#376cdc', '#5689f1', '#78a4fa', '#a4c6ff', '#e2eeff'),
    'ice':         Ramp('#233e75', '#3d68a6', '#598cc9', '#73afe4', '#96d2f9', '#b2e3ff', '#d4f4ff', '#edffff', '#ffffff'),
    'purple':      Ramp('#37194d', '#4e2c78', '#673f9c', '#8053c4', '#9b68df', '#b78bf5', '#d39dff', '#f1bef1', '#ffe8d0'),
    'pink':        Ramp('#5c1131', '#862144', '#b12f59', '#d44973', '#ec638d', '#f68ba8', '#ffaabe', '#ffccd6', '#fff0ef'),
    'brown':       Ramp('#2e1a0e', '#472714', '#66381c', '#844e27', '#a56836', '#c0884f', '#d6a66e', '#ebc391', '#f9ddb4'),
    'choco':       Ramp('#24120b', '#391c10', '#4a271a', '#603522', '#794329', '#985b33', '#b57b4f', '#d19d74', '#eabe96'),
    'gold_grain':  Ramp('#514322', '#6e5623', '#8c6c2d', '#a88436', '#c7a04b', '#deb65c', '#f1ce78', '#f9e39b', '#fff3bc'),
    'cream':       Ramp('#544934', '#736449', '#938159', '#b4a273', '#d7c58c', '#ead8a6', '#f5e8bf', '#fbf3d6', '#fffdf0'),
    # Skin, fat and meat.
    'flesh':       Ramp('#6a362e', '#905345', '#b4725e', '#cd8b75', '#e7a990', '#f4bfab', '#ffd3c4', '#ffe7d9', '#fff4e9'),
    'meat':        Ramp('#551216', '#7d2223', '#a73536', '#d84a4b', '#f46565', '#ff8082', '#ffa0a3', '#ffc4bc', '#ffe2d3'),
    # Separate food pigments from the copper, gold and gem colours in machinery.
    'russet':      Ramp('#431f13', '#642d18', '#81351a', '#a44922', '#c56b37', '#dc8c50', '#efab69', '#f8c798', '#ffdfae'),
    'berry':       Ramp('#2f103f', '#401956', '#5d277c', '#7d38a1', '#9b52c2', '#b472da', '#d18def', '#f3b6fc', '#ffe3fc'),
    'shell':       Ramp('#601c1c', '#8c3524', '#ae492a', '#d45232', '#ed7046', '#fc9866', '#ffb188', '#ffccad', '#ffead1'),
    'duck_meat':   Ramp('#571416', '#771e18', '#9a2d26', '#c43b30', '#e05445', '#f67a68', '#ff9784', '#ffb4a1', '#ffdfce'),
    'eggshell':    Ramp('#234744', '#39675e', '#558d81', '#6cad9d', '#8bc9b5', '#a9e1ce', '#c1f0dc', '#ddf8e9', '#f1fff9'),
    # The rubber door, as its block.
    'rubber_wood': Ramp(*RUBBER_WOOD),
    'door_iron':   Ramp(*DOOR_IRON),
}


def item_palette(*materials):
    """One nine-step ramp per material, from deep shadow to highlight."""
    groups = ('012345678', 'abcdefghi', 'ABCDEFGHI', 'jklmnopqr', 'JKLMNOPQR')
    if len(materials) > len(groups):
        raise ValueError('Too many material ramps for an item')
    ramps = [ITEM_RAMPS[name] if name in ITEM_RAMPS else RAMPS[name] for name in materials]
    return {symbol: ramp[level]
            for ramp, symbols in zip(ramps, groups)
            for level, symbol in enumerate(symbols)}


def parse_rows(grid_text, name='sprite'):
    rows = [line.strip() for line in grid_text.strip().splitlines() if line.strip()]
    if len(rows) != 16:
        raise ValueError(f'{name}: expected 16 rows, got {len(rows)}')
    for i, row in enumerate(rows):
        if len(row) != 16:
            raise ValueError(f'{name}: row {i} has {len(row)} chars: {row!r}')
    return rows


def render_rgba(grid_text, palette, name='sprite'):
    """Renders a 16x16 character grid into an RGBA Image with binary alpha (0 or 255)."""
    rows = parse_rows(grid_text, name)
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch == '.':
                continue
            if ch not in palette:
                raise ValueError(f'{name}: unknown char {ch!r} at ({x}, {y})')
            img.putpixel((x, y), palette[ch] + (255,))
    return img


def render_template(grid_text, fixed_palette, name='template'):
    """Splits a 16x16 template grid into (LA tinted layer, RGBA fixed layer or None).
    Digits '1'-'9' go to tinted layer; keys in fixed_palette go to fixed layer; '.' is transparent.
    """
    rows = parse_rows(grid_text, name)
    tinted = Image.new('LA', (16, 16), (0, 0))
    fixed = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    has_fixed = False
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch == '.':
                continue
            if ch in GRAY_LEVELS:
                tinted.putpixel((x, y), (GRAY_LEVELS[ch], 255))
            elif ch in fixed_palette:
                fixed.putpixel((x, y), fixed_palette[ch] + (255,))
                has_fixed = True
            else:
                raise ValueError(f'{name}: unknown template char {ch!r} at ({x}, {y})')
    return tinted, (fixed if has_fixed else None)


def tint_ramp(hex_color):
    """Creates a hue-balanced 9-level Ramp from an arbitrary hex color (for dynamic flavorings, etc.)."""
    r, g, b = rgb(hex_color)
    shades = []
    # 0..3 darken with gentle cool shift; 4 base; 5..8 lighten with gentle warm shift
    factors = (0.30, 0.45, 0.62, 0.80, 1.0, 1.15, 1.32, 1.52, 1.72)
    for idx, f in enumerate(factors):
        if f <= 1.0:
            # subtle shadow coolness
            sr = round(r * f * (0.96 if idx <= 1 else 1.0))
            sg = round(g * f * (0.98 if idx <= 1 else 1.0))
            sb = round(min(255, b * f * (1.06 if idx <= 1 else 1.02)))
        else:
            t = f - 1.0
            # subtle warm highlight shift
            sr = round(r + (255 - r) * min(1.0, t * 1.05))
            sg = round(g + (255 - g) * min(1.0, t * 1.00))
            sb = round(b + (255 - b) * min(1.0, t * 0.90))
        shades.append(f'#{max(0, min(255, sr)):02x}{max(0, min(255, sg)):02x}{max(0, min(255, sb)):02x}')
    return Ramp(*shades)
