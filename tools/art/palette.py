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

# 9-level grayscale values tuned for generate.py tint() (BASE=166/255, SHADOW=0.25, LIGHT=0.6)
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
