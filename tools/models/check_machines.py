"""Check the installed Java models, editable Blockbench projects and their source faces."""
import base64
import io
import itertools
import json
from pathlib import Path

import numpy as np
from PIL import Image

from . import machines, shape
from art.draw import machine_faces
from lib import paths

HERE = Path(__file__).resolve().parent
FACES = shape.FACES


def read_json(path):
    return json.loads(path.read_text(encoding='utf8'))


def check_assembly(mid, elements):
    """Validate the design boxes before any needle rotations in their own depth layer."""
    links = {e['name']: set() for e in elements}
    for a, b in itertools.combinations(elements, 2):
        bounds = zip(a['from'], b['from'], a['to'], b['to'])
        overlap = [min(r, s) - max(x, y) for x, y, r, s in bounds]
        x, y = a['name'], b['name']
        assert min(overlap) <= 0, (mid, x, y)
        # A stepped 1px handwheel rim touches along an edge. Other joints need a face.
        rim = x.startswith('wheel_rim') and y.startswith('wheel_rim')
        if min(overlap) == 0 and overlap.count(0) <= (2 if rim else 1):
            links[x].add(y)
            links[y].add(x)
    queue = [elements[0]['name']]
    attached = set()
    while queue:
        part = queue.pop()
        if part not in attached:
            attached.add(part)
            queue.extend(links[part] - attached)
    assert attached == links.keys(), (mid, 'detached parts', links.keys() - attached)


def check_indicator(mid, elements, faces):
    """Project the front onto the 16px grid. A running signal must survive the fittings."""
    changed = np.any(faces['front']().a != faces['front_active']().a, axis=2)
    visible = np.zeros_like(changed)
    for elem in sorted(elements, key=lambda e: -e['from'][2]):
        face = elem['faces'].get('north')
        if not face:
            continue
        x, y, r, b = map(int, shape.auto_uv('north', elem['from'], elem['to']))
        if face['texture'] == 'front':
            u, v, s, t = map(int, face['uv'])
            visible[y:b, x:r] = changed[v:t, u:s]
        else:
            visible[y:b, x:r] = False
    assert visible.any(), (mid, 'hidden active indicator')


def check(mid):
    b = machines.build(mid)
    spec = read_json(HERE / 'specs' / (mid + '.json'))
    project = read_json(HERE / 'bbmodel' / (mid + '.bbmodel'))
    installed = read_json(machines.BLOCK.parents[1] / 'models' / 'block' / (mid + '_shape.json'))
    assert spec['elements'] == b.elements, f'{mid}: stale shape specification'
    assert project['meta']['model_format'] == 'java_block' and not project['meta']['box_uv'], mid
    assert project['resolution'] == {'width': 16, 'height': 16}, mid
    assert len(project['elements']) == len(installed['elements']) == len(b.elements), mid
    assert project['outliner'] == [e['uuid'] for e in project['elements']], mid
    assert len(set(project['outliner'])) == len(b.elements), mid
    assert len({item['name'] for item in b.elements}) == len(b.elements), mid
    textures = [t['name'].removesuffix('.png') for t in project['textures']]
    assert set(textures) == b.uses == set(spec['textures']), mid
    for tex, key in zip(project['textures'], textures):
        data = base64.b64decode(tex['source'].split(',', 1)[1], validate=True)
        original = machines.BLOCK / f'{mid}_{key}.png'
        assert paths.ROOT / spec['textures'][key] == original, mid
        with Image.open(io.BytesIO(data)) as img, Image.open(original) as src:
            assert src.size == img.size and src.convert('RGBA').tobytes() == img.convert('RGBA').tobytes(), original
            if key == 'parts':
                assert img.size == (32, 32) and b.atlas.img.tobytes() == img.convert('RGBA').tobytes(), mid
    check_assembly(mid, b.elements)
    check_indicator(mid, b.elements, machine_faces.DRAWN[mid])
    for src, bb, model in zip(b.elements, project['elements'], installed['elements']):
        label = mid + ' / ' + src['name']
        for field in ('name', 'from', 'to'):
            assert src[field] == bb[field] == model[field], label
        assert all(-16 <= v <= 32 and v == int(v) for v in src['from'] + src['to']), label
        assert all(u > l for l, u in zip(src['from'], src['to'])), label
        assert bb.get('rotation', [0, 0, 0]) == src.get('rotation', [0, 0, 0]), label
        if 'rotation' in src:
            rot = model['rotation']
            assert rot['angle'] == src['rotation']['xyz'.index(rot['axis'])], label
            assert rot['origin'] == bb['origin'] == src['origin'], label
        assert src['faces'] and set(src['faces']) == set(model['faces']), label
        assert {f for f in FACES if bb['faces'][f].get('texture') is not None} == set(src['faces']), label
        for face, paint in src['faces'].items():
            bf, mf = bb['faces'][face], model['faces'][face]
            assert textures[bf['texture']] == paint['texture'] == mf['texture'][1:], label
            assert paint['uv'] == bf['uv'] == mf['uv'], label
            assert all(0 <= n <= 16 for n in paint['uv']), label
            scale = 2 if paint['texture'] == 'parts' else 1
            u, v, r, d = [n*scale for n in paint['uv']]
            assert (abs(r-u), abs(d-v)) == machines.face_size(face, src['from'], src['to']), label
            if scale == 2:
                assert (b.atlas.img[int(v):int(d), int(u):int(r), 3] == 255).all(), label
            if 'cullface' in mf:
                axis, sign = machines.NORMALS[face]
                assert mf['cullface'] == face and 'rotation' not in model, label
                assert (src['from'][axis] == 0 if sign < 0 else src['to'][axis] == 16), label
                assert all(0 <= src['from'][i] < src['to'][i] <= 16 for i in range(3) if i != axis), label
    return len(b.elements)


def check_tank(model_path):
    """A view through any pane needs the two rear post faces and both inside caps."""
    model = read_json(model_path)
    assert model['textures']['inner'] == 'foodindustrial:block/metal_tank_inner', model_path
    inside = {face: [] for face in FACES}
    panes = []
    for part in model['elements']:
        low, high = part['from'], part['to']
        for face, paint in part['faces'].items():
            axis, sign = machines.NORMALS[face]
            plane = low[axis] if sign < 0 else high[axis]
            if plane == (0 if sign < 0 else 16):
                continue
            assert 'cullface' not in paint, (model_path, face)
            uv = paint.get('uv', shape.auto_uv(face, low, high))
            if paint['texture'] == '#inner':
                assert plane == (14 if sign < 0 else 2), (model_path, face)
                inside[face].append(uv)
            else:
                assert paint['texture'] == '#side' and uv == [2, 2, 14, 14], (model_path, face)
                assert plane == (1 if sign < 0 else 15), (model_path, face)
                panes.append(face)
    sides = {'north', 'south', 'east', 'west'}
    assert sorted(panes) == sorted(sides), model_path
    for face, rects in inside.items():
        expected = [[0, 2, 2, 14], [14, 2, 16, 14]] if face in sides else [[0, 0, 16, 16]]
        assert sorted(rects) == expected, (model_path, face, rects)


def main():
    assert set(machines.SHAPES_BUILD) == set(machine_faces.DRAWN)
    painters = machine_faces.files()
    for name, paint in painters.items():
        tile = paint().render()
        with Image.open(machines.BLOCK / name) as img:
            assert img.size == (16, 16) and img.convert('RGBA').tobytes() == tile.a.tobytes(), name
            alpha = tile.a[:, :, 3]
            if name == 'metal_tank_side.png':
                assert ((alpha == 0) | (alpha == 255)).all(), name
                assert (alpha[:2] == 255).all() and (alpha[-2:] == 255).all(), name
                assert (alpha[:, :2] == 255).all() and (alpha[:, -2:] == 255).all(), name
                assert (alpha[2:14, 2:14] == 0).sum() >= 128, name
            elif name.startswith('rubber_door_'):  # cut-out window panes
                assert ((alpha == 0) | (alpha == 255)).all(), name
            else:
                assert (alpha == 255).all(), name
    total = 0
    for mid in machine_faces.DRAWN:
        total += check(mid)
    nodes = sorted((paths.ROOT / 'versions').glob('*/gradle.properties'))
    for node in nodes:
        check_tank(node.parent / 'src/generated/resources/assets/foodindustrial/models/block/metal_tank.json')
    print(f'{len(machine_faces.DRAWN)} machines, {total} elements, {len(painters)} faces, '
          f'{len(nodes)} metal tank models verified')


if __name__ == '__main__':
    main()
