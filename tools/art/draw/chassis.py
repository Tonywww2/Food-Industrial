"""Unified post-workshop machine chassis borders & enriched industrial materials (CONVENTIONS.md §11).

Shared across all 28 post-workshop machines (T2 Mechanical 9, T2 Food-Line 9, T3 Chemical 7, T4 Biotech 3):
- One unified 1px chassis border grammar: continuous satin perimeter trim with gentle upper-left lighting bias
  (+0.30 / -0.30, eliminating 3D cube-corner zipper seams), grounded outer corners, 1px inner chamfer/recess
  transition, and 4 integrated corner micro-pins at (1,1), (14,1), (1,14), (14,14).
- Enriched 9-level hue-shifted material ramps for T2 brushed stainless steel, T3 forged chemical slate-steel,
  T3 kiln-fired beveled refractory bricks, and T3 gleaming rolled copper busbars.
"""
import numpy as np

from .crafts import ring_round
from .pixels import IRON_DARK, WHITE, Grain, Layer, Ramp

# --------------------------------------------------------------------------------------------------------------------
# Hue-Shifted 9-Level Material Ramps
# --------------------------------------------------------------------------------------------------------------------
STEEL_BRUSH = Ramp(
    '#7c848c', '#9199a1', '#a5adb5', '#b6bdc4', '#c6ccd2', '#d1d6db', '#dce0e4', '#e6e9ec', '#f1f3f5', flat=0.0
)
STEEL_CHILL = Ramp(
    '#74838f', '#8998a4', '#9eacb7', '#b0bdc7', '#c0ccd5', '#cbd6de', '#d6e0e7', '#e2eaf0', '#eef4f8', flat=0.0
)
SLATE_FORGED = Ramp(
    '#29343c', '#35424b', '#41505a', '#4d5e69', '#596b77', '#657885', '#728694', '#8195a3', '#93a7b5', flat=0.0
)
BRICK_REFR = Ramp(
    '#7c6340', '#92764f', '#a68960', '#b89b70', '#c7ab7f', '#d3b88b', '#dec498', '#e8d0a6', '#f2ddb6', flat=0.0
)
COPPER_SHINY = Ramp(
    '#6c3320', '#803e28', '#944a31', '#a8573b', '#bc6647', '#cd7655', '#dc8765', '#ea9c7a', '#f5b695', flat=0.0
)
BRASS_RICH = Ramp(
    '#5e4a22', '#78612e', '#92783a', '#ab8f48', '#c0a154', '#d0b263', '#dfc375', '#ecd489', '#f7e5a4', flat=0.0
)

# Unified 1px Chassis Border Trim Ramps (harmonized to each tier's body material)
T2_TRIM = Ramp('#818990', '#9199a0', '#a0a8af', '#adb4bb', '#b8bfc5', '#c2c8ce', '#ccd1d6', '#d6dbe0', '#e2e6ea', flat=0.0)
T2_FROST = Ramp('#778793', '#8798a4', '#97a7b3', '#a5b5c0', '#b2c0cb', '#bdcad4', '#c8d4dd', '#d4dfe6', '#e1ebf0', flat=0.0)
T3_TRIM = Ramp('#485560', '#54626d', '#606f7a', '#6c7b86', '#788792', '#84939e', '#909fa9', '#9eacb6', '#aebbc3', flat=0.0)
T4_TRIM = Ramp('#a8b2b8', '#b5bfc5', '#c2cbd0', '#ccd5da', '#d6dde1', '#dfe5e8', '#e7ecee', '#eff3f5', '#f7fafb', flat=0.0)


# --------------------------------------------------------------------------------------------------------------------
# Unified 1px Border Helpers
# --------------------------------------------------------------------------------------------------------------------

def apply_unified_border(L, trim_ramp, inner_style='chamfer'):
    """Apply the unified 1px machined chassis border, inner transition ring, and 4 integrated corner pins."""
    if inner_style == 'chamfer':
        L.add(1, 1, 15, 2, 0.40)
        L.add(1, 2, 2, 15, 0.40)
        L.add(2, 14, 15, 15, -0.25)
        L.add(14, 2, 15, 14, -0.25)
    elif inner_style == 'recess':
        L.add(1, 1, 15, 2, -0.45)
        L.add(1, 2, 2, 15, -0.45)
        L.add(2, 14, 15, 15, 0.25)
        L.add(14, 2, 15, 14, 0.25)
    protect_outer_rim(L, trim_ramp)


def protect_outer_rim(L, trim_ramp, keep_pins=True):
    """Preserve the continuous 1px outer trim and 4 corner pins after interior features are drawn."""
    L.set(0, 0, 16, 1, ramp=trim_ramp, level=0.30)
    L.set(0, 1, 1, 16, ramp=trim_ramp, level=0.30)
    L.set(1, 15, 16, 16, ramp=trim_ramp, level=-0.30)
    L.set(15, 1, 16, 15, ramp=trim_ramp, level=-0.30)
    L.px(0, 0, ramp=trim_ramp, level=-0.15)
    L.px(15, 0, ramp=trim_ramp, level=-0.45)
    L.px(0, 15, ramp=trim_ramp, level=-0.45)
    L.px(15, 15, ramp=trim_ramp, level=-0.70)
    if keep_pins:
        L.px(1, 1, ramp=trim_ramp, level=-0.45)
        L.px(14, 1, ramp=trim_ramp, level=-0.60)
        L.px(1, 14, ramp=trim_ramp, level=-0.60)
        L.px(14, 14, ramp=trim_ramp, level=-0.75)


def soft_frame(L, mask, ramp=T2_TRIM, level=-0.50):
    """Harmonized 1px opening bezel that steps smoothly into dark chambers without harsh zebra-striping."""
    ring_round(L, mask, ramp, level)


def micro_rivet(L, x, y, ramp=T2_TRIM, lv=-0.55):
    """Subtle single-pixel recessed fastener dimple."""
    L.px(x, y, ramp=ramp, level=lv)


# --------------------------------------------------------------------------------------------------------------------
# Textured Industrial Surface Generators
# --------------------------------------------------------------------------------------------------------------------

def brushed_steel_field(L, seed, sheen_strength=1.0, orientation='horizontal'):
    """Anisotropic brushed stainless steel: UL->BR diagonal luster, specular sheen band, and silky brushed grain."""
    yy, xx = np.mgrid[0:16, 0:16].astype(float)
    diag = (15.0 - (xx + yy) * 0.5) / 15.0
    L.lv += (diag * 1.05 - 0.50) * sheen_strength
    s = xx + yy
    band1 = np.exp(-((s - 10.5) / 2.6) ** 2) * 0.55
    band2 = np.exp(-((s - 20.5) / 2.0) ** 2) * 0.25
    L.lv += (band1 + band2) * sheen_strength

    g = Grain(seed)
    if orientation == 'horizontal':
        for row in range(2, 14):
            r_shift = (-0.18, 0.0, 0.16, -0.10)[g.next(4)]
            L.add(2, row, 14, row + 1, r_shift)
        for i in range(5):
            y = 2 + (i * 2 + g.next(2)) % 12
            x0 = 2 + g.next(5)
            ln = 4 + g.next(6)
            x1 = min(14, x0 + ln)
            L.add(x0, y, x1, y + 1, 0.36 if i % 2 == 0 else -0.26)
    else:
        for col in range(2, 14):
            c_shift = (-0.16, 0.0, 0.16, -0.10)[g.next(4)]
            L.add(col, 2, col + 1, 14, c_shift)
        for i in range(5):
            x = 2 + (i * 2 + g.next(2)) % 12
            y0 = 2 + g.next(5)
            ln = 4 + g.next(6)
            y1 = min(14, y0 + ln)
            L.add(x, y0, x + 1, y1, 0.36 if i % 2 == 0 else -0.26)


def inset_panel_relief(L, x0, y0, x1, y1, depth=-0.65, lip=0.45, bolts=False, bolt_ramp=None):
    """Subtle stamped/recessed industrial inspection panel for otherwise plain side/top/back faces."""
    L.add(x0, y0, x1, y0 + 1, depth)
    L.add(x0, y0 + 1, x0 + 1, y1, depth)
    L.add(x0 + 1, y1 - 1, x1, y1, lip)
    L.add(x1 - 1, y0 + 1, x1, y1 - 1, lip)
    L.add(x0 + 1, y0 + 1, x1 - 1, y1 - 1, -0.15)
    if bolts:
        br = bolt_ramp
        for bx, by in ((x0 + 1, y0 + 1), (x1 - 2, y0 + 1), (x0 + 1, y1 - 2), (x1 - 2, y1 - 2)):
            if br is not None:
                L.px(bx, by, ramp=br, level=-0.80)
            else:
                L.px(bx, by, add=-0.75)


def forged_slate_field(L, seed, sheen_strength=1.0):
    """Heavy rolled chemical slate-steel luster: diagonal metallic sheen + rolled plate micro-grain."""
    yy, xx = np.mgrid[0:16, 0:16].astype(float)
    diag = (15.0 - (xx + yy) * 0.5) / 15.0
    L.lv += (diag * 1.25 - 0.58) * sheen_strength
    s = xx + yy
    L.lv += (np.exp(-((s - 9.5) / 2.5) ** 2) * 0.65 + np.exp(-((s - 20.5) / 2.2) ** 2) * 0.30) * sheen_strength
    g = Grain(seed)
    for row in range(2, 14):
        L.add(2, row, 14, row + 1, (-0.18, 0.0, 0.18, -0.10)[g.next(4)])
    for i in range(5):
        y = 2 + (i * 2 + g.next(2)) % 12
        x0 = 2 + g.next(5)
        x1 = min(14, x0 + 4 + g.next(5))
        L.add(x0, y, x1, y + 1, 0.38 if i % 2 == 0 else -0.28)


def bricks_inside_rich(seed):
    """Kiln-fired refractory fireclay masonry with individual brick micro-bevels, warm tone variance, and crisp mortar."""
    def paint(L):
        g = Grain(seed)
        h, w = 4, 8
        L.set(0, 0, 16, 16, ramp=BRICK_REFR, level=-1.35)
        for row in range(4):
            y0 = row * h
            offset = (row % 2) * 4
            for col in range(-1, 3):
                bx0 = col * w + offset
                bx1 = bx0 + w - 1
                x0, x1 = max(0, bx0), min(16, bx1)
                if x0 >= x1:
                    continue
                base_lv = (-0.45, -0.15, 0.05, 0.25, 0.50)[g.next(5)]
                L.set(x0, y0, x1, y0 + 3, ramp=BRICK_REFR, level=base_lv)
                L.add(x0, y0, x1, y0 + 1, 0.45)
                L.add(x0, y0 + 2, x1, y0 + 3, -0.40)
                if bx0 >= 0:
                    L.add(bx0, y0, bx0 + 1, y0 + 3, 0.30)
                if bx1 - 1 < 16:
                    L.add(bx1 - 1, y0, bx1, y0 + 3, -0.35)
                if x1 - x0 >= 3:
                    fx = x0 + 1 + g.next(max(1, x1 - x0 - 2))
                    L.px(fx, y0 + 1, add=-0.45 if g.next(2) else 0.40)
                    if x1 - x0 >= 5:
                        fx2 = x0 + 1 + g.next(max(1, x1 - x0 - 2))
                        L.px(fx2, y0 + 1 + g.next(2), add=-0.35)
            for x in range(16):
                L.px(x, y0 + 3, ramp=BRICK_REFR, level=-1.50 if g.next(3) else -1.15)
        yy, xx = np.mgrid[0:16, 0:16].astype(float)
        L.lv += (15.0 - (xx + yy) * 0.5) / 15.0 * 0.40 - 0.20
    return paint


# --------------------------------------------------------------------------------------------------------------------
# Unified Tier Panels & Recessed Chamber Interiors
# --------------------------------------------------------------------------------------------------------------------

def t2_plate(seed, vseams=(), hseams=(), trim=T2_TRIM, body=STEEL_BRUSH, seam_rivets=False,
             panel=False, orient='horizontal'):
    """Unified T2 brushed stainless steel plate (extraction_tank + all 17 steelworks machines)."""
    L = Layer(body, 0.0)
    brushed_steel_field(L, seed, sheen_strength=1.0, orientation=orient)
    if panel:
        inset_panel_relief(L, 3, 3, 13, 13, depth=-0.65, lip=0.45, bolts=False)
    for x in vseams:
        L.add(x, 2, x + 1, 14, -1.05)
        L.add(x + 1, 2, x + 2, 14, 0.60)
        if seam_rivets:
            for y in (4, 11):
                micro_rivet(L, x - 1, y, trim, -0.60)
    for y in hseams:
        L.add(2, y, 14, y + 1, -1.05)
        L.add(2, y + 1, 14, y + 2, 0.60)
        if seam_rivets:
            for x in (4, 11):
                micro_rivet(L, x, y - 1, trim, -0.60)
    apply_unified_border(L, trim, 'chamfer')
    return L


def t3_plate(seed, inside=None, panel=False, hseams=(), vseams=()):
    """Unified T3 forged chemical slate-steel (or kiln refractory bricks) inside the 1px gunmetal rim."""
    L = Layer(SLATE_FORGED, 0.0)
    if inside:
        inside(L)
    else:
        forged_slate_field(L, seed, sheen_strength=1.0)
        if panel:
            inset_panel_relief(L, 3, 3, 13, 13, depth=-0.80, lip=0.55, bolts=True, bolt_ramp=SLATE_FORGED)
            L.add(4, 4, 9, 5, 0.35)
            L.add(4, 5, 7, 6, 0.25)
        for x in vseams:
            L.add(x, 2, x + 1, 14, -1.05)
            L.add(x + 1, 2, x + 2, 14, 0.60)
        for y in hseams:
            L.add(2, y, 14, y + 1, -1.05)
            L.add(2, y + 1, 14, y + 2, 0.60)
    apply_unified_border(L, T3_TRIM, 'recess')
    return L


def t4_plate():
    """Unified T4 cleanroom white enamel panel (culture_bench, sterile_fermenter, membrane_separator)."""
    L = Layer(WHITE, 0.0)
    L.vgrad(0, 0, 16, 16, 0.25, -0.20)
    apply_unified_border(L, T4_TRIM, 'chamfer')
    return L


def dark_inner_rich():
    L = Layer(IRON_DARK, -1.0)
    L.vgrad(0, 0, 16, 16, -0.75, 0.45)
    L.add(0, 0, 16, 2, -0.45)
    return L


def slate_inner_rich():
    L = Layer(SLATE_FORGED, -1.1)
    L.vgrad(0, 0, 16, 16, -0.60, 0.40)
    return L
