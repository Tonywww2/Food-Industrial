"""Tileable multiblock walls and the service blocks that replace them.

Keep wall faces quieter than the controllers. Ports must be recognisable from
any direction without depending on colour alone.
"""
from .foundry import Tile, plate, hatch, IRON, TIN, SLATE, GOLD, BLUE, TEAL, HEAT, COPPER, OAK, ENAMEL
from .cast_workshop import bricks, planks
from .cast_industry import refractory


def port(mat, glyph):
    t = plate()
    t.circle(8,8,7,IRON,1)
    t.circle(8,8,6,mat,4)
    t.circle(8,8,5,IRON,2)
    t.circle(8,8,4,IRON,1)
    t.fill(6,2,10,3,mat,6)
    t.fill(6,13,10,14,mat,3)
    t.stamp(5,5,glyph,{'x':(mat,5),'s':(mat,3),'h':(mat,7),'w':(mat,8)})
    return t


def casing(material, trim):
    t = plate(material, 2, 5 if material==ENAMEL else 4)
    t.edge(2, 2, 14, 14, material, 3, 5 if material!=ENAMEL else 7)
    for y in (3,12):
        t.fill(6,y,10,y+1,trim,4)
        t.dot(6,y,trim,5)
    return t


def copper_coil():
    t = plate()
    for y in (2,6,10):
        t.fill(1,y,15,y+4,COPPER,2)
        t.fill(1,y,15,y+1,COPPER,6)
        t.fill(1,y+1,15,y+2,COPPER,4)
        t.fill(2,y,6,y+1,GOLD,6)
        t.fill(1,y+3,15,y+4,IRON,1)
    for x in (2,12):
        t.fill(x,1,x+2,15,IRON,3)
        t.pin(x, 3)
        t.pin(x,11)
    return t


def end_cap(material):
    t = plate()
    hatch(t,IRON,material,7,False)
    t.circle(8,8,4,IRON,1)
    t.circle(8,8,3,material,3)
    t.circle(8,8,2,IRON,0)
    return t


def liner():
    t = plate(SLATE)
    refractory(t)
    return t


def drying_wall():
    t = bricks(1)
    t.fill(0,0,16,1,IRON,4)
    t.fill(0,1,16,2,IRON,2)
    return t


def timber():
    t = Tile()
    planks(t, 5, True)
    t.edge(0,0,16,16,OAK,6,2)
    for x in (1,14):
        t.pin(x, 1)
        t.pin(x, 13)
    return t


def grille():
    t = plate()
    t.slats(2,3,14,5)
    for x in (3,12):
        t.fill(x,2,x+1,14,TIN,3)
    t.fill(6,1,10,2,TEAL,5)
    return t


def tubes():
    t = Tile(IRON, 1)
    for x in range(0, 16, 4):
        t.fill(x,0,x+1,16,TIN,4)
        t.fill(x+1,0,x+2,16,TIN,5)
        t.fill(x+2,0,x+3,16,TIN,3)
    for y in (2,12):
        t.fill(0,y,16,y+2,COPPER,3)
        t.fill(0,y,16,y+1,COPPER,5)
    return t


FACES = {
    'item_port': lambda: port(GOLD, ['..hh..','.hwwxh','hhxxxs','hxssxs','shssxs','..ss..']),
    'fluid_port': lambda: port(BLUE, ['..h...','..hx..','.hwxx.','hwhxxs','hxxxxs','.ssss.']),
    'energy_port': lambda: port(HEAT, ['...wh.','..wh..','.whxxs','.sxxs.','..hs..','.xs...']),
    'air_intake': grille,
    'condenser_side': copper_coil,
    'condenser_top': lambda: end_cap(COPPER),
    'furnace_tube_side': tubes,
    'furnace_tube_top': lambda: end_cap(TIN),
    'kiln_brick': lambda: bricks(2, True),
    'koji_room_wall': timber,
    'drying_room_wall': drying_wall,
    'refractory_bricks': liner,
    'tower_wall': lambda: casing(IRON, TEAL),
    'kiln_shell': lambda: casing(IRON, COPPER),
    'food_machine_casing': lambda: casing(IRON, TIN),
    'chemical_tower_wall': lambda: casing(SLATE, COPPER),
    'sterile_vessel_wall': lambda: casing(ENAMEL, TEAL),
}
