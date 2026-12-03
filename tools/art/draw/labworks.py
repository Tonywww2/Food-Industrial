"""The third and fourth tiers' machines (CONVENTIONS.md §11, layouts after the reference sheets): the distillation
column, the high-pressure reactor, the electrolyzer, the adsorption column, the electric arc furnace, the gas-phase
reactor, the spray dryer, the sterile fermenter and the membrane separator.

Chemical plant: forged rolled slate-blue pressure-vessel steel (and kiln-fired beveled refractory bricks for the two
furnaces) inside the unified 1px gunmetal-steel rim (chassis.py); biotech machines in cleanroom white enamel with
unified pearl-silver 1px trim matching culture_bench. Openings are shared with the shapes as in kilns.py.
"""
import numpy as np

from .chassis import (
    BRASS_RICH, COPPER_SHINY, SLATE_FORGED, T3_TRIM, T4_TRIM, bricks_inside_rich, forged_slate_field,
    micro_rivet, protect_outer_rim, slate_inner_rich, t3_plate, t4_plate
)
from .crafts import ring_round
from .kilns import arch, octagon, rect
from .pixels import ARC, CYAN, GLASS, GLASS_LIT, IRON_DARK, ORANGE, STEEL_DARK, Grain, Layer
from .steelworks import dark, glass, light, screen

OPENINGS = {
    'distillation_column': {},
    'high_pressure_reactor': {},
    'electrolyzer': {'top': [(rect(3, 6, 6, 9), 2), (rect(10, 6, 13, 9), 2)]},
    'adsorption_column': {'front': [(rect(3, 2, 13, 13), 1)], 'top': [(octagon(5, 5, 11, 11, 2), 3)]},
    'electric_arc_furnace': {'front': [(arch(5, 11, 3, 13, 2), 2)],
                             'top': [(rect(6, 5, 8, 7), 2), (rect(9, 9, 11, 11), 2)]},
    'gas_phase_reactor': {'front': [(octagon(3, 4, 9, 10, 2), 1)], 'top': [(octagon(4, 4, 12, 12, 2), 3)]},
    'spray_dryer': {'front': [(rect(5, 7, 11, 13), 1), (rect(6, 8, 10, 13), 2), (rect(7, 9, 9, 13), 3)],
                    'top': [(rect(7, 6, 9, 8), 3)]},
    'sterile_fermenter': {'front': [(rect(9, 2, 12, 11), 1)], 'west': [(rect(6, 3, 9, 12), 1)],
                          'east': [(rect(7, 3, 10, 12), 1)]},
    'membrane_separator': {'front': [(rect(2, 4, 9, 12), 3)]},
}


def hole(mid, face, i=0):
    return OPENINGS[mid][face][i][0]


def framed(seed, inside=None, panel=False, hseams=(), vseams=()):
    """Unified T3 forged chemical panel inside the 1px gunmetal-steel rim (delegates to chassis.t3_plate)."""
    return t3_plate(seed, inside=inside, panel=panel, hseams=hseams, vseams=vseams)


def bricks_inside(seed):
    return bricks_inside_rich(seed)


def distillation_front(lit):
    """A display of the column's readings, keys under it (the brass knob is the shape's)."""
    L = t3_plate(501)
    screen(L, 3, 2, 13, 8, lit, 502, dots=12)
    L.add(2, 9, 14, 10, -0.60)
    L.add(2, 10, 14, 11, 0.35)
    for x in (4, 6):
        L.set(x, 10, x + 1, 11, ramp=IRON_DARK, level=-1.0)
    light(L, 8, 10, CYAN, lit)
    protect_outer_rim(L, T3_TRIM)
    return L


def distillation_top():
    L = t3_plate(505, vseams=(7,))
    for y in (4, 11):
        micro_rivet(L, 5, y, SLATE_FORGED, -0.85)
        micro_rivet(L, 10, y, SLATE_FORGED, -0.85)
    protect_outer_rim(L, T3_TRIM)
    return L


def reactor_front(lit):
    """Two lamps on a subtle lower flange under the big gauge (the gauge is the shape's)."""
    L = t3_plate(511)
    L.add(3, 11, 13, 12, -0.65)
    L.add(3, 12, 13, 13, 0.30)
    light(L, 5, 12, CYAN, lit)
    light(L, 9, 12, CYAN, lit)
    protect_outer_rim(L, T3_TRIM)
    return L


def reactor_top():
    """A heavy brass hatch with diagonal specular luster, bolted round, a boss in the middle."""
    L = t3_plate(515)
    m = octagon(3, 3, 13, 13, 3)
    L.mask(m, ramp=BRASS_RICH, level=0.10)
    ring_round(L, octagon(4, 4, 12, 12, 3), BRASS_RICH, 0.05)
    yy, xx = np.mgrid[0:16, 0:16].astype(float)
    grad = (15.0 - (xx + yy) * 0.5) / 15.0 * 1.1 - 0.50
    L.lv[m] += grad[m]
    for x, y in ((7, 4), (11, 7), (8, 11), (4, 8), (5, 5), (10, 5), (10, 10), (5, 10)):
        L.px(x, y, ramp=BRASS_RICH, level=-1.45)
    L.set(6, 6, 10, 10, ramp=BRASS_RICH, level=-0.85)
    L.set(7, 7, 9, 9, ramp=BRASS_RICH, level=0.35)
    L.px(7, 7, ramp=BRASS_RICH, level=1.10)
    protect_outer_rim(L, T3_TRIM)
    return L


def electrolyzer_side():
    """A gleaming rolled copper busbar spanning x=1..15 inside the 1px rim, flanked by ribbed slate plates."""
    L = t3_plate(521)
    for x in (5, 10):
        L.add(x, 2, x + 1, 5, -0.55)
        L.add(x + 1, 2, x + 2, 5, 0.35)
        L.add(x, 11, x + 1, 14, -0.55)
        L.add(x + 1, 11, x + 2, 14, 0.35)
    L.set(1, 5, 15, 6, ramp=IRON_DARK, level=-1.0)
    L.set(1, 10, 15, 11, ramp=IRON_DARK, level=-1.5)
    L.set(1, 6, 15, 10, ramp=COPPER_SHINY, level=0.0)
    L.set(1, 6, 15, 7, ramp=COPPER_SHINY, level=1.0)
    L.set(1, 7, 15, 8, ramp=COPPER_SHINY, level=0.25)
    L.set(1, 8, 15, 9, ramp=COPPER_SHINY, level=-0.35)
    L.set(1, 9, 15, 10, ramp=COPPER_SHINY, level=-1.10)
    for x, d in ((3, 0.65), (4, 0.85), (5, 0.55), (10, 0.45), (11, 0.60)):
        L.add(x, 6, x + 1, 9, d)
    L.add(7, 6, 8, 10, -0.55)
    L.add(8, 6, 9, 10, 0.35)
    for x in (2, 13):
        for y in (7, 8):
            L.px(x, y, ramp=COPPER_SHINY, level=-1.65)
    protect_outer_rim(L, T3_TRIM)
    return L


def electrolyzer_top():
    """The two electrodes' ports, split down the middle."""
    L = t3_plate(525, vseams=(7,))
    for i in range(2):
        m = hole('electrolyzer', 'top', i)
        ring_round(L, m, T3_TRIM, -0.25)
        dark(L, m, -1.5)
    protect_outer_rim(L, T3_TRIM)
    return L


def adsorption_front(lit):
    """A window onto the column's bed of black carbon granules."""
    L = t3_plate(531)
    m = hole('adsorption_column', 'front')
    ring_round(L, m, T3_TRIM, 0.20)
    g = Grain(532)

    def behind(L):
        ys, xs = np.nonzero(m)
        for y, x in zip(ys, xs):
            if y >= 4 and (x + y) > 7:
                L.px(x, y, ramp=IRON_DARK, level=-2.0 if g.next(3) else -0.5)
    glass(L, m, lit, behind)
    protect_outer_rim(L, T3_TRIM)
    return L


def adsorption_top():
    L = t3_plate(535)
    m = hole('adsorption_column', 'top')
    ring_round(L, m, T3_TRIM, 0.30, width=2)
    yy, xx = np.mgrid[0:16, 0:16]
    collar = (L.ramp == T3_TRIM)
    L.mask(collar & ((xx + yy) < 14), add=0.45)
    L.mask(collar & ((xx + yy) > 18), add=-0.40)
    dark(L, m, -2.0)
    protect_outer_rim(L, T3_TRIM)
    return L


def arc_front(lit):
    """Kiln-fired refractory bricks inside the gunmetal-steel rim; the arched window onto the arc."""
    L = t3_plate(541, bricks_inside_rich(542))
    m = hole('electric_arc_furnace', 'front')
    ring_round(L, m, SLATE_FORGED, -0.25)
    if lit:
        L.mask(m, ramp=ARC, level=1.0)
        L.set(7, 6, 9, 11, level=2.0)
        ys, xs = np.nonzero(m)
        L.mask(m & ((np.mgrid[0:16, 0:16][1] == xs.min()) | (np.mgrid[0:16, 0:16][1] == xs.max())), add=-1.0)
    else:
        L.mask(m, ramp=IRON_DARK, level=-1.5)
    protect_outer_rim(L, T3_TRIM)
    return L


def arc_top():
    """A forged bolted slate cap over the refractory bricks with the two electrodes' ports."""
    L = t3_plate(545, bricks_inside_rich(546))
    cap = Layer(SLATE_FORGED, 0.0)
    forged_slate_field(cap, 547, sheen_strength=1.0)
    L.ramp[3:13, 4:13] = cap.ramp[3:13, 4:13]
    L.lv[3:13, 4:13] = cap.lv[3:13, 4:13]
    ring_round(L, rect(4, 3, 13, 13), SLATE_FORGED, -0.20)
    for bx, by in ((5, 4), (11, 4), (5, 11), (11, 11)):
        micro_rivet(L, bx, by, SLATE_FORGED, -0.95)
    for i in range(2):
        m = hole('electric_arc_furnace', 'top', i)
        dark(L, m, -2.0)
    protect_outer_rim(L, T3_TRIM)
    return L


def gas_front(lit):
    """Kiln-fired refractory bricks inside the gunmetal-steel rim; the round window onto the burning gas."""
    L = t3_plate(551, bricks_inside_rich(552))
    m = hole('gas_phase_reactor', 'front')
    ring_round(L, m, SLATE_FORGED, -0.25)
    if lit:
        L.mask(m, ramp=ORANGE, level=0.5)
        L.set(5, 6, 7, 8, level=2.0)
    else:
        L.mask(m, ramp=IRON_DARK, level=-1.5)
    protect_outer_rim(L, T3_TRIM)
    return L


def gas_top():
    L = t3_plate(555, bricks_inside_rich(556))
    m = hole('gas_phase_reactor', 'top')
    ring_round(L, m, SLATE_FORGED, 0.05, width=2)
    yy, xx = np.mgrid[0:16, 0:16]
    collar = (L.ramp == SLATE_FORGED)
    L.mask(collar & ((xx + yy) < 14), add=0.45)
    L.mask(collar & ((xx + yy) > 18), add=-0.40)
    dark(L, m, -2.0)
    protect_outer_rim(L, T3_TRIM)
    return L


def spray_front(lit):
    """A cyan display over the cone of the drying chamber's outlet (cut in steps)."""
    L = t3_plate(561)
    screen(L, 4, 2, 12, 6, lit, 562, dots=6)
    if lit:
        L.set(5, 3, 11, 5, ramp=CYAN, level=0.0)
        L.set(5, 3, 9, 4, level=1.0)
    for i, lv in ((0, -0.45), (1, -0.95), (2, -1.45)):
        L.mask(hole('spray_dryer', 'front', i), ramp=STEEL_DARK, level=lv)
    ring_round(L, hole('spray_dryer', 'front', 0), SLATE_FORGED, 0.0)
    protect_outer_rim(L, T3_TRIM)
    return L


def spray_top():
    L = t3_plate(565, panel=True)
    m = hole('spray_dryer', 'top')
    ring_round(L, m, SLATE_FORGED, 0.15, width=2)
    dark(L, m, -2.0)
    protect_outer_rim(L, T3_TRIM)
    return L


def enamel(seed=0):
    """Unified T4 cleanroom white enamel plate."""
    return t4_plate()


def tube_strip(L, m, lit):
    """A glass strip with cyan readings in it, harmonized with T4 pearl-silver trim."""
    ring_round(L, m, T4_TRIM, -0.25)
    L.mask(m, ramp=GLASS_LIT if lit else GLASS, level=-0.5)
    ys, xs = np.nonzero(m)
    for y in range(ys.min() + 1, ys.max(), 2):
        L.px(xs.min() + 1, y, ramp=CYAN, level=1.0 if lit else -1.0)


def fermenter_front(lit):
    """Screen & keypad nudged 1px inward (x=2..8) so the left enamel margin and corner pins stay intact."""
    L = t4_plate()
    screen(L, 2, 2, 8, 8, lit, 572, dots=8)
    L.set(2, 8, 8, 10, ramp=T4_TRIM, level=-0.20)
    for x in (3, 5):
        L.px(x, 9, ramp=IRON_DARK, level=-1.0)
    light(L, 6, 9, CYAN, lit)
    tube_strip(L, hole('sterile_fermenter', 'front'), lit)
    protect_outer_rim(L, T4_TRIM)
    return L


def fermenter_side(flank=False):
    L = t4_plate()
    tube_strip(L, rect(6, 3, 9, 12) if flank else rect(7, 3, 10, 12), False)
    protect_outer_rim(L, T4_TRIM)
    return L


def membrane_front(lit):
    """The rack of membrane tubes (the shape's), lamps under the gauge."""
    L = t4_plate()
    m = hole('membrane_separator', 'front')
    ring_round(L, m, T4_TRIM, -0.35)
    L.mask(m, ramp=STEEL_DARK, level=-1.0)
    light(L, 11, 9, CYAN, lit)
    light(L, 11, 11, CYAN, lit, size=2)
    protect_outer_rim(L, T4_TRIM)
    return L


def slate_inner():
    return slate_inner_rich()


def both(painter):
    return {'front': lambda: painter(False), 'front_active': lambda: painter(True)}


DRAWN = {
    'distillation_column': {**both(distillation_front), 'side': lambda: t3_plate(503, panel=True), 'top': distillation_top},
    'high_pressure_reactor': {**both(reactor_front), 'side': lambda: t3_plate(513, panel=True), 'top': reactor_top},
    'electrolyzer': {'front': electrolyzer_side, 'front_active': electrolyzer_side, 'side': electrolyzer_side,
                     'top': electrolyzer_top, 'inner': slate_inner},
    'adsorption_column': {**both(adsorption_front), 'side': lambda: t3_plate(533, panel=True), 'top': adsorption_top,
                          'inner': slate_inner},
    'electric_arc_furnace': {**both(arc_front), 'side': lambda: t3_plate(543, bricks_inside_rich(544)), 'top': arc_top,
                             'inner': slate_inner},
    'gas_phase_reactor': {**both(gas_front), 'side': lambda: t3_plate(553, bricks_inside_rich(554)), 'top': gas_top,
                          'inner': slate_inner},
    'spray_dryer': {**both(spray_front), 'side': lambda: t3_plate(563, panel=True), 'top': spray_top, 'inner': slate_inner},
    'sterile_fermenter': {**both(fermenter_front), 'side': fermenter_side, 'flank': lambda: fermenter_side(True),
                          'back': t4_plate, 'top': t4_plate, 'inner': slate_inner},
    'membrane_separator': {**both(membrane_front), 'side': t4_plate, 'top': t4_plate, 'inner': slate_inner},
}
