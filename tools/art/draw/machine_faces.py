"""Machine painting entry point. Use the same aperture inventory as the model builder."""
from functools import partial

from . import cast_structures, crafts, doors, kilns, labworks, ores, steelworks, tanks
from .cast_industry import STYLES, industrial
from .cast_workshop import workshop


def faces(mid):
    paint = industrial if mid in STYLES else workshop
    names = ['front', 'front_active', 'side', 'top']
    openings = next((bank[mid] for bank in (crafts.OPENINGS, kilns.OPENINGS, labworks.OPENINGS,
                                            steelworks.OPENINGS) if mid in bank), {})
    if openings or mid in ('screw_press', 'culture_bench'):
        names.append('inner')
    if mid in ('seawater_pump', 'sterile_fermenter', 'culture_bench'):
        names.append('flank')
    if mid in ('solid_liquid_separator', 'dryer', 'sterile_fermenter'):
        names.append('back')
    for holes in openings.values():
        for _, _, *walls in holes:
            for name in walls:
                if name not in names:
                    names.append(name)
    return {name: partial(paint, mid, name.removesuffix('_active'), name=='front_active') for name in names}


IDS = (*kilns.OPENINGS, *crafts.OPENINGS, 'screw_press', 'steeping_vat', 'fermentation_vat', *STYLES)
DRAWN = {mid: faces(mid) for mid in IDS}


def files():
    """Return painters for all 16px faces (machines, multiblock parts, tanks, the rubber door, the metal ores and oil shale). The model builder
    paints the parts atlases."""
    painted = {f'{mid}_{key}.png': draw for mid, bank in DRAWN.items() for key, draw in bank.items()}
    painted.update({name + '.png': draw for name, draw in cast_structures.FACES.items()})
    painted.update({name + '.png': draw for name, draw in tanks.FACES.items()})
    painted.update({name + '.png': draw for name, draw in doors.FACES.items()})
    painted.update({name + '.png': draw for name, draw in ores.FACES.items()})
    return painted
