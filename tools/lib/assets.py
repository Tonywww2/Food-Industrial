"""Asset files written by several steps: block states and models of the world blocks, placeholder textures."""
import json

from lib import paths, png


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + '\n', encoding='utf-8')


def blockstate(name, variants):
    write_json(paths.ASSETS / 'blockstates' / f'{name}.json', {'variants': variants})


def model(name, parent, textures, render_type=None):
    data = {'parent': parent, 'textures': textures}
    if render_type:
        data['render_type'] = render_type
    write_json(paths.ASSETS / 'models' / 'block' / f'{name}.json', data)


def item_model(name, parent=None, layer0=None):
    data = {'parent': parent} if parent else {'parent': 'minecraft:item/generated', 'textures': {'layer0': layer0}}
    write_json(paths.ASSETS / 'models' / 'item' / f'{name}.json', data)


def save_missing(image, path, force, report=True):
    """A placeholder texture: written only when the file is missing, or with --force (then unless its pixels are the
    same); report prints the path."""
    if path.exists() and not force:
        return
    path.parent.mkdir(parents=True, exist_ok=True)
    png.save(image, path)
    if report:
        print('wrote', path.relative_to(paths.ROOT))
