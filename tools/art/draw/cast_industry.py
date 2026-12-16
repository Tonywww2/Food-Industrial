"""Mechanical and clean-room machines. Recesses are registered to the model masks."""
from . import steelworks, labworks
from .foundry import (Tile, plate, pipe, hatch, furnace, IRON, TIN, SLATE, ENAMEL, FROST, COPPER, GOLD,
                      TEAL, BLUE, VIOLET, LEAF, HEAT, CLAY, OAK)

# Finish, accent, maintenance side, top cover. Keep the lid of a stackable unit flush.
STYLES = {
    'crusher':                  (IRON, GOLD,   'drive',   'inlet'),
    'solid_liquid_separator':   (IRON, TEAL,   'fins',    'centrifuge'),
    'stirred_reactor':          (IRON, GOLD,   'vessel',  'motor'),
    'evaporating_crystallizer': (IRON, TEAL,   'vessel',  'evaporator'),
    'dryer':                    (IRON, GOLD,   'cabinet', 'fins'),
    'extraction_tank':          (IRON, GOLD,   'vessel',  'coupler'),
    'absorption_tower':         (IRON, TEAL,   'service', 'grate'),
    'rotary_kiln':              (IRON, COPPER, 'drum',    'fins'),
    'mixer':                    (IRON, TEAL,   'drive',   'vessel'),
    'distillation_column':      (SLATE, GOLD,  'column',  'twin'),
    'high_pressure_reactor':    (SLATE, COPPER,'flange',  'pressure'),
    'electrolyzer':             (SLATE, COPPER,'bus',     'poles'),
    'adsorption_column':        (SLATE, TEAL,  'column',  'vessel'),
    'electric_arc_furnace':     (SLATE, BLUE,  'brick',   'poles'),
    'gas_phase_reactor':        (SLATE, GOLD,  'brick',   'vessel'),
    'spray_dryer':              (SLATE, TEAL,  'column',  'jet'),
    'sterile_fermenter':        (ENAMEL, TEAL, 'sterile', 'clean'),
    'culture_bench':            (ENAMEL, TEAL, 'bench',   'grate'),
    'membrane_separator':       (ENAMEL, BLUE, 'sealed',  'clean'),
    'forming_line':             (IRON, GOLD,   'rollers', 'tracks'),
    'homogenizing_sterilizer':  (IRON, GOLD,   'vessel',  'fins'),
    'baking_line':              (IRON, COPPER, 'vents',   'tracks'),
    'cooker_fryer':             (IRON, GOLD,   'canister','fins'),
    'aging_cellar':             (IRON, LEAF,   'service', 'clean'),
    'cutting_station':          (IRON, GOLD,   'drive',   'fins'),
    'confectionery_line':       (IRON, COPPER, 'bands',   'basin'),
    'freezing_unit':            (SLATE, FROST, 'frost',   'centrifuge'),
    'filling_retort_line':      (IRON, TEAL,   'rollers', 'tracks'),
}


def panel(mid, face):
    metal = STYLES[mid][0]
    t = plate(metal, list(STYLES).index(mid)+len(face), 6 if metal == ENAMEL else 4)
    if metal == ENAMEL:
        # The steel frame is the shadow under the enamel shell.
        t.edge(0, 0, 16, 16, ENAMEL, 5, 2)
        t.edge(1, 1, 15, 15, ENAMEL, 7, 4)
        for x in (1, 14):
            for y in (1, 14):
                t.dot(x, y, ENAMEL, 4)
    elif metal == SLATE and face == 'front':
        t.edge(2, 2, 14, 14, SLATE, 2, 6)
        if mid in ('electric_arc_furnace', 'gas_phase_reactor'):
            t.fill(3, 3, 13, 13, IRON, 3)
    return t


def refractory(t):
    for y in range(2, 14):
        for x in range(2, 14):
            t.dot(x,y,CLAY,2 if (x+3*(y//3))%6==1 or y%3==1 else 5+(y%3==2)+(x%5==1))


def service_panel(t, metal):
    t.edge(2, 2, 14, 14, metal, 2, 5)
    t.fill(3, 3, 13, 13, metal, 4)
    t.fill(3, 3, 13, 4, metal, 5)
    t.fill(3, 4, 4, 10, metal, 5)
    t.fill(12, 4, 13, 13, metal, 3)


def side(mid, face):
    t = panel(mid, face)
    metal, accent, style, _ = STYLES[mid]
    if style == 'brick':
        # Only the heat shield is firebrick. Keep the upright rails dark.
        t.fill(2, 3, 14, 13, IRON, 2)
        for j in range(3):
            y = 4 + 3*j
            t.fill(3, y, 13, y+2, CLAY, 3)
            t.fill(3, y, 13, y+1, CLAY, 4)
            x = 6 if j % 2 else 10
            t.fill(x, y, x+1, y+2, CLAY, 2)
    elif style in ('bus', 'flange', 'column'):
        service_panel(t, SLATE)
        if style=='bus':
            for y in (5, 10):
                t.fill(1, y, 15, y+2, IRON, 2)
                t.fill(1, y, 15, y+1, COPPER, 4)
        elif style=='flange':
            t.fill(1, 7, 15, 10, IRON, 2)
            t.fill(1, 7, 15, 8, TIN, 4)
            for x in (3, 12):
                t.dot(x, 8, TIN, 5)
        else:
            t.slats(5, 8, 11, 2, SLATE)
    elif metal == ENAMEL:
        t.edge(3, 3, 13, 13, ENAMEL, 4, 7)
        if style=='bench' and face=='flank':
            t.window(3, 5, 13, 12, True)
            for x, c in ((4, LEAF), (9, VIOLET)):
                t.fill(x, 9, x+3, 10, c, 6)
                t.fill(x-1, 10, x+4, 11, ENAMEL, 6)
        elif style=='sterile' and face!='back':
            x = 6 if face=='flank' else 7
            t.window(x, 3, x+3, 12, True)
            t.fill(x+1, 7, x+3, 11, TEAL, 5)
        else:
            for y in (8, 10):
                t.fill(5, y, 11, y+1, ENAMEL, 3)
                t.fill(5, y+1, 11, y+2, ENAMEL, 7)
    elif style in ('drive', 'rollers'):
        if style=='drive':
            hatch(t, metal, TIN, 6, False)
            t.circle(8, 8, 2, accent, 4)
            t.fill(7, 7, 9, 9, IRON, 2)
            for x, y in ((4, 4),(10, 10),(4, 10),(10, 4)):
                t.fill(x, y, x+2, y+2, TIN, 3)
            if mid=='cutting_station':
                t.stripes(5, 12, 2)
        else:
            t.fill(4, 2, 12, 14, IRON, 2)
            for j in (5, 11):
                t.circle(8, j, 3, TIN, 3)
                t.circle(8, j, 2, accent, 4)
                t.fill(7, j-1, 9, j+1, IRON, 2)
                t.dot(7, j-1, TIN, 6)
    elif face == 'back' or style == 'service':
        t.edge(3, 3, 13, 13, IRON, 2, 6)
        t.slats(5, 5, 11, 2)
        t.fill(5, 10, 10, 11, accent, 5)
        if mid=='dryer':
            t.slats(3, 10, 13, 3)
    elif style in ('fins','vents','frost','cabinet'):
        t.edge(2, 2, 14, 14, IRON, 2, 6)
        if style=='cabinet':
            t.window(5, 3, 11, 8, False, GOLD)
            t.slats(3, 10, 13, 3)
        elif style=='fins':
            t.slats(4, 4, 12, 5)
            t.fill(4, 2, 8, 3, accent, 5)
        else:
            t.slats(4, 5, 12, 4)
            t.fill(4, 3, 10, 4, accent, 5)
            if style=='frost':
                for x in range(3,13):
                    t.fill(x, 2, x+1, 4+(x*7)%3, FROST, 5+(x%2))
    elif style == 'vessel':
        service_panel(t, IRON)
        if mid=='stirred_reactor':
            t.fill(3, 9, 13, 10, IRON, 2)
            t.fill(3, 10, 13, 11, IRON, 5)
        else:
            t.slats(5, 9, 11, 2)
    elif style == 'drum':
        for y in (3, 11):
            t.fill(1, y, 15, y+2, TIN, 3)
            t.fill(1, y, 15, y+1, IRON, 2)
    elif style == 'canister':
        pipe(t, 3, 2, 14, accent)
        t.slats(8, 4, 13, 4)
    elif style == 'bands':
        for y in (3, 10):
            t.fill(1, y, 15, y+3, IRON, 1)
            t.fill(1, y, 15, y+1, TIN, 4)
            t.fill(2, y+1, 14, y+2, accent, 3)
            for x in (3, 12):
                t.pin(x, y, TIN)
        t.fill(6, 6, 10, 10, metal, 3)
        t.fill(7, 6, 9, 10, TIN, 3)
    else:
        raise KeyError(style)
    return t


def top(mid):
    t = panel(mid, 'top')
    metal, accent, _, style = STYLES[mid]
    holes = (steelworks.OPENINGS.get(mid) or labworks.OPENINGS.get(mid) or {}).get('top', [])
    if style == 'coupler':
        t.edge(3, 3, 13, 13, IRON, 5, 2)
        t.circle(8, 8, 4, IRON, 2)
        t.circle(8, 8, 3, TIN, 3)
        t.circle(8, 8, 2, IRON, 1)
        t.fill(7, 5, 9, 6, TIN, 5)
    elif style == 'centrifuge':
        hatch(t, metal, accent, 7)
    elif style == 'pressure':
        hatch(t, SLATE, TIN, 6, False)
        for x, y in ((3, 3), (3, 11), (11, 3), (11, 11)):
            t.fill(x, y, x+2, y+2, IRON, 3)
            t.dot(x, y, TIN, 5)
    elif style == 'clean' and metal != ENAMEL:
        hatch(t, metal, TIN, 7)
    elif style == 'clean':
        t.edge(3, 3, 13, 13, ENAMEL, 4, 7)
        if mid=='sterile_fermenter':
            t.circle(8, 8, 4, ENAMEL, 3)
            t.circle(8, 8, 3, ENAMEL, 5)
            t.fill(6, 7, 10, 9, ENAMEL, 3)
            t.fill(6, 7, 10, 8, ENAMEL, 7)
        else:
            for x in (6, 9):
                t.fill(x, 5, x+1, 11, ENAMEL, 3)
                t.fill(x+1, 5, x+2, 11, ENAMEL, 7)
    elif style == 'twin':
        for x in (5, 11):
            t.circle(x, 8, 3, IRON, 1)
            t.circle(x, 8, 2, SLATE, 5)
            t.fill(x-1, 7, x+1, 9, IRON, 2)
        for y in (3,12):
            t.fill(3, y, 13, y+1, TIN, 4)
    elif style in ('fins','grate','inlet'):
        if style=='grate' and metal != ENAMEL:
            t.edge(2, 3, 14, 13, IRON, 2, 6)
            t.slats(4, 4, 12, 4, SLATE)
        elif style=='grate':
            t.edge(2, 3, 14, 13, ENAMEL, 4, 7)
            t.slats(4, 4, 12, 4, ENAMEL)
        elif style=='inlet':
            t.edge(2, 5, 14, 10, TIN, 1, 5)
            t.stripes(5, 3, 2)
            t.stripes(5, 10, 2)
        else:
            for mask,*_ in holes:
                ys,xs=mask.nonzero()
                t.slats(int(xs.min()),int(ys.min()),int(xs.max()+1),1)
            if mid=='rotary_kiln':
                for x in (3,12):
                    t.fill(x,3,x+1,13,COPPER,4)
    elif style == 'motor':
        t.edge(3, 3, 13, 13, TIN, 3, 5)
        t.fill(4, 4, 12, 12, IRON, 1)
    elif style == 'evaporator':
        t.circle(8, 8, 6, IRON, 2)
        t.circle(8, 8, 5, TIN, 3)
        t.fill(6, 3, 10, 4, TIN, 5)
        t.circle(8, 8, 4, TEAL, 2)
        t.fill(6, 6, 10, 9, TEAL, 3)
        t.fill(6, 6, 8, 7, TEAL, 4)
    elif style == 'vessel':
        radius = {'adsorption_column':4, 'mixer':5, 'gas_phase_reactor':5}.get(mid, 6)
        t.circle(8, 8, radius+1, IRON, 1)
        lip = accent if mid=='mixer' else SLATE
        t.circle(8, 8, radius, lip, 5)
        t.fill(6,8-radius,10,9-radius,lip,7 if mid=='mixer' else 6)
        t.circle(8, 8, radius-1, IRON, 1)
        if mid=='mixer':
            t.circle(8, 8, radius-2, TEAL, 3)
            t.fill(6, 8, 9, 9, TEAL, 4)
    elif style=='poles':
        for mask,*_ in holes:
            y,x=mask.nonzero()
            t.edge(x.min()-1, y.min()-1, x.max()+2, y.max()+2, TIN, 4, 2)
        for z in (3,12):
            t.fill(3, z, 13, z+1, TIN, 3)
    elif style=='tracks':
        for x in (3,11):
            t.fill(x,1,x+2,15,IRON,2)
            t.fill(x,2,x+1,14,TIN,4)
        if mid=='forming_line':
            for y in (5,9):
                t.fill(5,y,11,y+3,IRON,1)
                t.fill(5,y,11,y+1,TIN,6)
                t.fill(5,y+1,11,y+2,TIN,3)
        elif mid=='filling_retort_line':
            for y in (5,11):
                t.circle(8,y,3,IRON,1)
                t.circle(8,y,2,TEAL,4)
                t.fill(7,y-1,9,y+1,IRON,2)
        else:
            t.slats(6,5,10,3)
        if mid!='filling_retort_line':
            t.fill(6,3,10,4,accent,5)
    elif style=='basin':
        t.edge(2, 2, 14, 14, TIN, 3, 5)
        t.fill(3, 3, 13, 13, CLAY, 1)
        t.circle(8, 8, 4, CLAY, 2)
        t.fill(5, 5, 8, 6, CLAY, 4)
    elif style=='jet':
        t.edge(4, 4, 12, 11, SLATE, 5, 2)
        t.fill(6,5,10,9,TIN,3)
    else:
        raise KeyError(style)
    if style in ('inlet','jet','poles','fins'):
        for mask,*_ in holes:
            t.mask(mask, IRON.at(-2))
    return t


def screen(t, x, y, w, h, lit, mat=TEAL):
    t.window(x, y, x+w, y+h, lit, mat)
    for i in range(1,w-1):
        high = (2*i+i//3)%(h-2)
        t.dot(x+i, y+h-2-high, mat, 7 if lit else 3)
    t.fill(x+1, y+h-1, x+w-1, y+h, mat, 5 if lit else 2)


def vessel_front(t, mid, lit):
    """A steel fascia framing one working feature. The glass carries the active state."""
    t.edge(2, 2, 14, 14, IRON, 2, 6)
    t.fill(3, 3, 13, 13, TIN, 3)
    if mid=='extraction_tank':
        # The phase boundary is the indicator. Keep both liquids visible at rest.
        t.window(5, 3, 11, 10, lit, GOLD)
        t.fill(5, 4, 11, 10, COPPER, 3 if lit else 1)
        t.fill(5, 7, 11, 9, GOLD, 5 if lit else 3)
        t.fill(5, 9, 11, 10, GOLD, 3 if lit else 2)
        t.fill(5, 6, 11, 7, GOLD, 7 if lit else 4)
        t.dot(6, 4, GOLD, 7 if lit else 5)
        t.dot(5, 5, GOLD, 5 if lit else 3)
        for y in (4, 6, 8):
            t.dot(10, y, IRON, 2)
        t.fill(5, 11, 11, 14, IRON, 2)
    elif mid=='stirred_reactor':
        t.window(4, 4, 12, 12, lit, TEAL)
        t.fill(4, 8, 12, 12, GOLD, 4 if lit else 2)
        t.fill(4, 8, 12, 9, GOLD, 6 if lit else 3)
        t.fill(4, 11, 12, 12, COPPER, 3 if lit else 1)
    elif mid=='evaporating_crystallizer':
        t.window(6, 3, 10, 13, lit, TEAL)
        t.fill(6, 6, 10, 7, TEAL, 6 if lit else 4)
        t.fill(6, 7, 10, 12, TEAL, 4 if lit else 2)
        t.stamp(6, 8, ['..o.', '....', '.h.x', 'x.xx', 'xxhx'],
                {'x': (FROST, 6 if lit else 4), 'h': (FROST, 8 if lit else 6),
                 'o': (TEAL, 7 if lit else 4)})
    elif mid=='homogenizing_sterilizer':
        t.fill(4, 10, 12, 14, IRON, 1)
        t.fill(5, 11, 11, 13, COPPER, 3 if lit else 1)
        t.fill(5, 11, 10 if lit else 7, 12, GOLD, 6 if lit else 3)
        t.dot(5, 11, GOLD, 8 if lit else 5)
    else:
        raise KeyError(mid)
    return t


def front(mid, lit):
    t = panel(mid, 'front')
    _, accent, style, _ = STYLES[mid]
    glow = 7 if lit else 3
    if style == 'vessel':
        return vessel_front(t, mid, lit)
    if mid=='crusher':
        t.fill(2, 2, 14, 12, IRON, 0)
        for x in range(3, 13, 2):
            t.fill(x, 4, x+1, 10, HEAT if lit else TIN, 4 if lit else 1)
        t.stripes(2, 12, 3)
        t.light(12,13,lit, GOLD, 2)
    elif mid=='solid_liquid_separator':
        t.window(2,3,13,10,lit)
        t.fill(3, 6, 12, 9, GOLD, 5 if lit else 2)
        for x in (4,7,10):
            t.fill(x, 5, x+1, 8, TEAL, glow)
        t.light(10,12,lit)
    elif mid=='sterile_fermenter':
        t.window(9, 2, 12, 11, lit)
        t.fill(9, 6, 12, 10, TEAL, 5 if lit else 3)
        t.fill(9, 6, 12, 7, TEAL, glow)
        t.dot(10, 8, TEAL, 7 if lit else 5)
        t.window(3, 4, 7, 9, lit, TEAL)
        for x in range(3, 7):
            t.fill(x, 6+(x%2), x+1, 8, TEAL, glow)
    elif mid in ('dryer','aging_cellar'):
        t.edge(2,2,14,14,IRON,1,6)
        t.fill(3,3,13,13,TIN,3)
        if mid=='dryer':
            t.window(5,5,10,9,lit,GOLD)
            t.fill(5,8,10,9,HEAT,glow)
            t.light(6,11,lit,GOLD)
        else:
            t.window(4,5,9,11,lit,LEAF)
            for y in (7,9):
                t.fill(4, y, 9, y+1, OAK, 4)
            t.light(5,3,lit,LEAF)
    elif mid=='absorption_tower':
        screen(t,3,3,10,6,lit)
        t.fill(3,10,13,12,IRON,1)
        for x in range(4,12,2):
            t.dot(x,10,TEAL if x<9 else GOLD,glow)
    elif mid in ('rotary_kiln','electric_arc_furnace','gas_phase_reactor'):
        mask = (steelworks.OPENINGS.get(mid) or labworks.OPENINGS[mid])['front'][0][0]
        furnace(t,mask,lit,BLUE if mid=='electric_arc_furnace' else HEAT)
        if mid=='electric_arc_furnace' and lit:
            for y,x in enumerate((7,8,8,7,6,7,8,7),4):
                t.fill(x,y,x+2,y+1,BLUE,8)
        if mid=='rotary_kiln':
            t.stripes(5,13,2)
        elif mid=='gas_phase_reactor':
            t.fill(3, 11, 9, 12, CLAY, 4)
    elif mid=='mixer':
        t.window(3,3,13,13,lit)
        t.fill(3, 9, 13, 12, COPPER, 5 if lit else 3)
        t.fill(5, 8, 9, 9, GOLD, glow)
        for x, y in ((6,6),(11,7),(9,5)):
            t.dot(x,y,GOLD,glow)
    elif mid=='distillation_column':
        t.window(4, 4, 12, 8, lit)
        for i, h in enumerate((1, 2, 2, 3)):
            t.fill(4+2*i, 8-h, 5+2*i, 8, TEAL, glow)
        t.fill(4, 9, 8, 11, IRON, 1)
        t.fill(4, 9, 8, 10, GOLD, glow)
    elif mid=='high_pressure_reactor':
        t.light(6, 12, lit, GOLD, 4)
    elif mid=='electrolyzer':
        for x in (3, 10):
            t.window(x, 5, x+3, 12, lit)
            t.fill(x, 8, x+3, 11, TEAL, 5 if lit else 3)
            t.dot(x+1, 9, TEAL, glow)
        t.fill(7, 5, 9, 12, SLATE, 3)
    elif mid=='adsorption_column':
        t.window(3,2,13,13,lit,SLATE)
        for y in range(4,12):
            for x in range(4,12):
                t.dot(x,y,IRON,1+((x//2+y//2)%2))
        for y in (4,7,10):
            t.dot(7,y,TEAL,glow)
            t.dot(8,y+1,TEAL,glow)
    elif mid=='spray_dryer':
        screen(t,4,2,8,4,lit)
        for n in range(3):
            t.fill(5+n, 7+n, 11-n, 13, TIN, 3-n)
        t.fill(7,11,9,13, GOLD,glow)
    elif mid=='culture_bench':
        t.window(3,5,13,13,lit)
        # Backlight the specimen so the microscope still reads at inventory size.
        t.fill(4,6,13,12,TEAL,6 if lit else 4)
        t.fill(4,6,8,8,TEAL,7 if lit else 5)
        t.dot(4,8,TEAL,8 if lit else 6)
        t.stamp(4,5,['..xx....','...xx...','....xxx.','...xx.ox','..o...xx','.xxxx.xx','....xxx.','..xxxxxx'],
                {'x':(IRON,1),'o':(GOLD,8 if lit else 5)})
        t.fill(3,2,13,3,TEAL,glow)
    elif mid=='membrane_separator':
        t.fill(2, 4, 9, 12, SLATE, 2)
        t.fill(11, 11, 14, 13, ENAMEL, 2)
        t.fill(11, 11, 14, 12, TEAL, glow)
    elif mid in ('forming_line','confectionery_line','filling_retort_line'):
        mask = steelworks.OPENINGS[mid]['front'][0][0]
        t.mask(mask, IRON.at(-1.5))
        if mid=='forming_line':
            t.stripes(3,12,2)
            t.light(11,13,lit,GOLD,2)
        elif mid=='confectionery_line':
            t.light(11,10,lit,COPPER,2)
            t.fill(3, 11, 9, 12, COPPER, 3 if lit else 2)
        else:
            t.fill(2,11,14,12,TEAL,glow)
    elif mid=='baking_line':
        for y in (2,8):
            t.window(3,y,13,y+4,lit,HEAT)
            t.fill(4,y+2,12,y+3,HEAT,glow)
            for x in (5,9):
                t.fill(x,y+1,x+2,y+2, GOLD if lit else CLAY,6 if lit else 2)
    elif mid=='cooker_fryer':
        screen(t,2,2,8,7,lit,GOLD)
        t.window(11,2,14,8,lit)
        t.fill(12,5,14,8,TEAL,glow)
        t.light(3,12,lit,GOLD)
    elif mid=='cutting_station':
        t.fill(3,2,14,7,IRON,1)
        for x in (5,7,9,11):
            t.fill(x,2,x+1,7,TIN,5)
        t.fill(4,9,11,14,IRON,1)
        t.light(12,10,lit,GOLD,2)
    elif mid=='freezing_unit':
        t.window(2,2,14,13,lit,BLUE)
        for y in (4,7,10):
            t.fill(3,y,13,y+1,FROST,glow)
            for x in (4,8,11):
                t.dot(x,y+1,FROST,5 if lit else 3)
    else:
        raise KeyError(mid)
    return t


def industrial(mid, face, lit):
    if face=='front':
        return front(mid,lit)
    if face=='top':
        return top(mid)
    if face in ('side','flank','back'):
        return side(mid,face)
    assert face in ('inner','collar')
    mat = SLATE if STYLES[mid][0]==ENAMEL else IRON
    t = Tile(mat, 3 if face=='collar' else 2)
    for i in (1,4,11,14):
        t.fill(i,0,i+1,16,mat,4 if i==4 or i==14 else 1)
    t.edge(0,0,16,16,mat,1,4)
    return t
