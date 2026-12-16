"""One-pixel joinery on the working faces. Boxes use north-face UV coordinates;
depth is measured outwards from the cabinet (negative values fit inside a recess).
All surfaces are painted at their actual size in the machine's own parts atlas.
"""
from art.draw import part_faces as pf
from art.draw.foundry import IRON, TIN, GOLD, TEAL, OAK, COPPER, ENAMEL, FROST, CLAY


def fit(b, part):
    def finish(mat):
        return part(pf.boards) if mat is OAK else part(pf.metal, ramp=mat)

    def bar(name, x, y, w, h, mat, near=0, depth=1):
        b.add(name, (16-x-w, 16-y-h, -near-depth), (16-x, 16-y, -near), {'*': finish(mat)})

    def roof(name, x, z, w, d, mat, low, high):
        b.add(name, (x, low, z), (x+w, high, z+d), {'*': finish(mat)})

    def rail(name, x, y, length, mat, near=0):
        for end in (0, length-1):
            bar(name+'_lug_'+str(end), x+end, y, 1, 1, IRON, near)
        bar(name, x, y, length, 1, mat, near+1)

    def grip(name, x, y, height, mat):
        for end in (0, height-1):
            bar(name+'_lug_'+str(end), x, y+end, 1, 1, IRON)
        bar(name, x, y, 1, height, mat, 1)

    mid = b.mid
    if mid == 'stone_mill':
        bar('flour_chute_left', 4, 13, 1, 2, OAK, 0, 2)
        bar('flour_chute_right', 9, 13, 1, 2, OAK, 0, 2)
        bar('runner_band', 2, 6, 12, 1, IRON)
        bar('runner_pin', 6, 5, 2, 1, GOLD)
    elif mid == 'screw_press':
        bar('bearing', 6, 3, 4, 1, GOLD, -2, 2)
        for x in (3, 12):
            bar('runner_'+str(x), x, 4, 1, 7, TIN, -2)
    elif mid == 'boiling_stove':
        rail('towel_rail', 4, 3, 8, GOLD)
        bar('ash_grille', 4, 14, 8, 1, IRON, -1)
        bar('pot_hook', 3, 2, 1, 3, IRON)
    elif mid == 'steeping_vat':
        bar('tap_lever', 7, 7, 2, 1, IRON, 1)
    elif mid == 'fermentation_vat':
        bar('stopper', 6, 1, 4, 1, OAK)
        grip('clay_handle_left', 2, 5, 5, CLAY)
        grip('clay_handle_right', 13, 5, 5, CLAY)
    elif mid == 'koji_room':
        bar('lintel', 3, 1, 10, 1, OAK)
        for i in (4, 10):
            bar('hinge_'+str(i), 4, i, 2, 1, IRON)
    elif mid == 'earth_kiln':
        roof('damper', 6, 6, 4, 1, IRON, 14, 16)
        for x in (5, 8, 10):
            bar('firebar_'+str(x), x, 10, 1, 2, IRON, -2)
        bar('grate', 3, 12, 10, 1, IRON)
    elif mid == 'pot_still':
        bar('hatch_dog', 7, 7, 2, 2, GOLD, 1)
    elif mid == 'crystallizing_tank':
        for i,(x,z,h) in enumerate(((4,4,2), (6,5,3), (9,8,2), (10,9,3), (4,10,1))):
            roof('crystal_'+str(i), x, z, 2, 2 if i!=2 else 1, FROST, 12, 12+h)
        rail('drawer', 3, 9, 4, IRON)
    elif mid == 'drying_room':
        bar('shelf', 2, 7, 12, 1, OAK, 0, 2)
        for x in (3, 12):
            bar('shelf_end_'+str(x), x, 8, 1, 1, IRON)
    elif mid == 'seawater_pump':
        bar('sight_cap', 10, 4, 4, 1, TIN)
        bar('sight_sill', 10, 11, 4, 1, TIN)
    elif mid == 'noodle_press':
        bar('guide_roll', 3, 5, 10, 1, TIN, -2, 2)
        bar('flour_lip', 3, 11, 10, 1, OAK, 0, 2)
    elif mid == 'mixing_churn':
        bar('inspection_plug', 7, 7, 2, 2, GOLD)
        roof('paddle_bearing', 7, 7, 2, 2, TIN, 13, 14)
        roof('paddle_shoe', 6, 7, 1, 2, GOLD, 15, 16)
        roof('opposite_shoe', 9, 7, 1, 2, GOLD, 15, 16)
    elif mid == 'brick_oven':
        bar('hearth', 2, 13, 12, 1, TIN, 0, 2)
        bar('baking_stone', 4, 11, 8, 1, CLAY, -4, 3)
        bar('lintel', 4, 4, 8, 1, IRON)
    elif mid == 'meat_grinder':
        bar('tray', 3, 12, 8, 1, TIN, 0, 3)
        bar('retaining_nut', 6, 7, 1, 1, GOLD, 1)
        roof('auger', 3, 7, 10, 2, TIN, 10, 12)
    elif mid == 'candy_table':
        bar('copper_pan', 4, 4, 8, 1, COPPER)
        rail('pan_handle', 5, 2, 6, GOLD)
        bar('ash_bin', 4, 13, 8, 1, IRON, -2, 2)
    elif mid == 'ice_salt_freezer':
        for x in (4, 11):
            roof('liner_'+str(x), x, 6, 1, 4, TIN, 12, 15)
        for z in (5, 10):
            roof('rim_'+str(z), 5, z, 6, 1, TIN, 12, 15)
        rail('ice_pickup', 5, 8, 6, TIN)
    elif mid == 'filling_sealer':
        for x in (4,11):
            bar('guide_'+str(x), x, 3, 1, 10, TIN, -4)
        bar('bottle_neck', 7, 7, 2, 2, TEAL, -4, 2)
        bar('bottle_body', 6, 9, 4, 4, TEAL, -4, 3)
    elif mid == 'crusher':
        bar('jaw_beam', 2, 2, 12, 1, TIN, -4, 3)
        for x in (4, 7, 10):
            bar('upper_jaw_'+str(x), x, 3, 2, 2, TIN, -4, 2)
    elif mid == 'solid_liquid_separator':
        for x in (2, 12):
            bar('retainer_'+str(x), x, 3, 1, 7, TIN, -1, 2)
        bar('drain', 4, 11, 4, 2, TIN)
        bar('drain_valve', 5, 11, 2, 1, GOLD, 1)
    elif mid == 'stirred_reactor':
        roof('drive', 5, 5, 6, 6, IRON, 14, 15)
        for z in (5, 7, 9):
            roof('fin_'+str(z), 5, z, 6, 1, TIN, 15, 16)
        bar('bearing', 6, 3, 4, 1, TIN)
        bar('shaft', 7, 4, 2, 5, TIN, -2)
        bar('paddle', 5, 9, 6, 1, TIN, -2)
        bar('blade_left', 5, 8, 1, 1, TIN, -2)
        bar('blade_right', 10, 10, 1, 1, TIN, -2)
    elif mid == 'evaporating_crystallizer':
        bar('sight_cap', 5, 2, 6, 1, TIN)
        bar('collector', 5, 13, 6, 1, TIN)
        bar('valve', 7, 13, 2, 1, GOLD, 1)
    elif mid == 'dryer':
        bar('grip', 13, 6, 1, 4, GOLD, 1)
        bar('weatherstrip', 3, 2, 10, 1, TIN)
    elif mid == 'extraction_tank':
        bar('sight_cap', 4, 2, 8, 1, TIN)
        bar('valve_seat', 6, 11, 4, 2, IRON)
        bar('drain', 7, 12, 2, 2, TIN, 1)
        bar('valve_lever', 6, 11, 4, 1, GOLD, 1)
    elif mid == 'absorption_tower':
        bar('visor', 2, 2, 12, 1, TIN, 0, 2)
        for x in (4, 8):
            bar('selector_'+str(x), x, 10, 2, 1, GOLD, -1, 2)
        bar('pressure_line', 13, 4, 1, 9, TEAL)
    elif mid == 'rotary_kiln':
        for x in (3, 11):
            bar('dog_'+str(x), x, 6, 1, 3, COPPER, 1)
        bar('catch', 6, 3, 3, 1, TIN, 1)
    elif mid == 'mixer':
        roof('shaft', 7, 7, 2, 2, TIN, 14, 16)
        roof('paddle_left', 5, 7, 2, 2, COPPER, 14, 15)
        roof('paddle_right', 9, 7, 2, 2, COPPER, 14, 15)
        bar('head', 6, 2, 4, 2, TIN)
        bar('spindle', 7, 4, 2, 4, TIN, -1)
        bar('paddle', 5, 8, 6, 1, TIN, -1)
    elif mid == 'distillation_column':
        bar('head', 3, 2, 10, 1, TIN)
        bar('reboiler', 3, 12, 10, 1, COPPER)
    elif mid == 'high_pressure_reactor':
        for x in (2, 13):
            bar('flange_'+str(x), x, 4, 1, 6, IRON)
            for y in (4, 9):
                bar('bolt_'+str(x)+'_'+str(y), x, y, 1, 1, TIN, 1)
    elif mid == 'electrolyzer':
        for x in (4,11):
            roof('electrode_'+str(x), x, 7, 1, 1, TIN, 14, 16)
        bar('busbar', 3, 3, 10, 1, COPPER)
        bar('insulator', 7, 3, 2, 1, TIN, 1)
    elif mid == 'adsorption_column':
        for x in (4, 10):
            bar('screen_'+str(x), x, 2, 1, 11, TIN, -1)
        for y in (2,12):
            bar('manifold_'+str(y), 4, y, 7, 1, IRON)
    elif mid == 'electric_arc_furnace':
        for x,z in ((6,5),(9,9)):
            roof('feed_'+str(x), x, z, 2, 2, TIN, 14, 15)
        for y in (2, 13):
            bar('door_rail_'+str(y), 4, y, 8, 1, TIN)
        bar('latch', 12, 6, 1, 4, COPPER)
    elif mid == 'gas_phase_reactor':
        bar('port_top', 3, 3, 6, 1, TIN)
        bar('port_base', 3, 10, 6, 1, TIN)
    elif mid == 'spray_dryer':
        for x in (4,10):
            bar('funnel_'+str(x), x, 7, 2, 3, TIN)
        bar('throat', 5, 10, 6, 1, TIN, 0, 2)
        bar('powder_nozzle', 7, 11, 2, 2, GOLD, 0, 2)
    elif mid == 'sterile_fermenter':
        for y in (2,10):
            bar('sight_'+str(y), 8, y, 5, 1, ENAMEL)
        bar('sampling_port', 9, 12, 3, 1, TEAL, 0, 2)
        bar('sampling_tip', 10, 13, 1, 1, TIN, 1)
    elif mid == 'culture_bench':
        bar('hood', 2, 3, 12, 1, ENAMEL, 0, 2)
        bar('sash', 2, 13, 12, 1, TIN, -1, 2)
        rail('lift', 5, 13, 6, TEAL, 1)
    elif mid == 'membrane_separator':
        bar('input', 1, 4, 1, 8, ENAMEL)
        bar('output', 9, 4, 1, 8, ENAMEL)
    elif mid == 'forming_line':
        bar('conveyor', 3, 10, 10, 1, TIN, -3, 5)
        for x in (2,13):
            bar('edge_'+str(x), x, 9, 1, 2, TIN, 0, 2)
    elif mid == 'homogenizing_sterilizer':
        bar('thermometer_sill', 4, 13, 8, 1, TIN)
    elif mid == 'baking_line':
        for y in (6,11):
            bar('baking_deck_'+str(y), 3, y, 10, 1, TIN, -1, 2)
        rail('insulated_pull', 5, 13, 6, COPPER)
    elif mid == 'cooker_fryer':
        bar('bezel', 2, 9, 8, 1, TIN)
        bar('selector', 12, 10, 2, 1, GOLD, 1)
        for x in (7,9):
            bar('toggle_'+str(x), x, 11, 1, 2, TIN)
    elif mid == 'aging_cellar':
        bar('kickplate', 3, 13, 10, 1, TIN)
        bar('door_lock', 9, 11, 3, 1, GOLD)
        bar('hinge_pin', 1, 5, 1, 6, TIN)
    elif mid == 'cutting_station':
        bar('guide', 3, 7, 10, 1, TIN)
        bar('discharge', 4, 13, 7, 1, TIN, -3, 5)
        for x in (3,11):
            bar('side_'+str(x), x, 12, 1, 2, TIN, 0, 2)
    elif mid == 'confectionery_line':
        bar('dispenser', 3, 3, 6, 1, TIN, -3, 3)
        for x in (4,7):
            bar('tip_'+str(x), x, 4, 1, 2, COPPER, -2, 2)
        bar('mould', 2, 12, 8, 1, TIN, 0, 2)
    elif mid == 'freezing_unit':
        for x in (2,12):
            bar('coil_'+str(x), x, 3, 2, 9, TEAL, -1)
        for y in (3,6,9):
            bar('fin_'+str(y), 4, y, 8, 1, FROST, -1, 2)
    elif mid == 'filling_retort_line':
        bar('belt', 2, 13, 12, 1, TIN, -2, 3)
        bar('neck', 4, 11, 2, 1, TEAL, -2, 2)
        bar('jar', 3, 12, 4, 1, TEAL, -2, 2)
    else:
        raise KeyError(mid)
