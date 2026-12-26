#!/usr/bin/env python3
"""The single entry of the Food Industrial tools: design documents -> data tables, textures, models, reports; films.

  python tools/fi.py all                      export, art and models: every step that needs nothing from outside the
                                              repository (the world models also need a Minecraft 1.21.1 client jar,
                                              found in the Gradle cache or given with --jar)
  python tools/fi.py check                    runs `all` on a temporary copy and lists every file it would change;
                                              exit 1 on any change or failed step
  python tools/fi.py <group>                  the group's default steps, in order (groups: export, art, models, reports;
                                              trailer has none)
  python tools/fi.py <group> <step> [args]    one step; args go to the step
  python tools/fi.py list                     every step: what it reads and writes, whether `all` runs it

Each step runs in its own Python process. What each step reads and writes, and when to run it: tools/README.md.
"""
import filecmp
import os
import pathlib
import shutil
import subprocess
import sys
import tempfile

HERE = pathlib.Path(__file__).resolve().parent
ROOT = HERE.parent
FI = pathlib.Path(__file__).resolve()


class Step:
    def __init__(self, group, name, modules, args=(), default=True, note=''):
        self.group = group
        self.name = name
        self.modules = [modules] if isinstance(modules, str) else list(modules)
        self.args = list(args)
        self.default = default
        self.note = note


# In order: a group's default steps run in this order; later groups read what earlier ones write.
STEPS = [
    # export: design documents -> data tables (src/main/resources-tools/foodindustrial/*.json)
    Step('export', 'foods', 'export.foods', note='docs/additives/12 + export/inputs/forms.json -> foods.json'),
    Step('export', 'materials', 'export.materials',
         note='docs/additives/08, 09, 10 + export/inputs/intermediates.json -> materials.json, purity_categories.json, '
              'tag_imports.json'),
    Step('export', 'flavors', 'export.flavors', note='docs/additives/18, 19 + plan checklists -> flavors.json'),
    Step('export', 'flavor-notes', 'export.flavor_notes', note='docs/foods/12 -> flavor_notes.json'),
    Step('export', 'additive-functions', 'export.additive_functions', note='docs/additives/02 -> additive_functions.json'),
    Step('export', 'tag-names', 'export.tag_names', note='docs/tag-names.md -> tag_names.json'),
    Step('export', 'world-sources', 'export.world_sources', ['--markdown'],
         note='docs/additives/08 -> world_sources.json, docs/implementations/lists/I44-generation-list.md'),
    Step('export', 'nutrition', 'export.food_nutrition',
         note='export/nutrition/batch*.json, sources.json -> food_nutrition.json, build/reports/foodindustrial/'
              'food_nutrition.md; exit 1 on errors'),
    Step('export', 'nutrition-sources', 'export.nutrition.fetch_sources', default=False,
         note='network: composition tables -> export/nutrition/sources.json (cache build/cache/nutrition)'),
    Step('export', 'mod-nutrition', 'export.nutrition.micronutrients.micronutrients', default=False,
         note='needs the FDC files cached by nutrition-sources: vitamin A, calcium, iron, zinc -> export/nutrition/mods/*.json'),
    # art: textures
    Step('art', 'placeholders', ['art.placeholders.machines', 'art.placeholders.manual', 'art.placeholders.logistics'],
         note='machine, T0 and logistics placeholder textures, only where missing (--force overwrites the final art)'),
    Step('art', 'templates', 'art.draw_templates', ['--force'], note='-> art/templates (item templates, badge, fluid strips)'),
    Step('art', 'items', 'art.generate',
         note='materials.json, foods.json + templates -> item and fluid textures; keeps hand-drawn ones (--force '
              'overwrites them; --report out.html writes a review page)'),
    Step('art', 'item-art', 'art.item_art', note='71 pixel-art items'),
    Step('art', 'food-tool-art', 'art.food_tool_art', note='34 molds, line modules, containers'),
    Step('art', 'flavoring-art', 'art.flavoring_art', note='33 flavourings'),
    Step('art', 'ingredient-art', 'art.ingredient_art', note='49 raw ingredients (I44, I55)'),
    Step('art', 'plants', 'art.plants.run', note='plant blocks, all growth stages and tree surfaces '
         '(--batch 1 2, --check, --out <directory>, --gallery <file.html>)'),
    Step('art', 'metabolism', 'art.metabolism_icons', note='textures/gui/metabolism'),
    Step('art', 'machine-faces', 'art.draw.run',
         note='scripted block faces in textures/block: machines, multiblock parts, tanks, the rubber door, the metal ores and oil shale '
              '(--sheet out.png)'),
    Step('art', 'gui', ['art.gui.gui_textures', 'art.gui.recipe_textures'],
         note='placeholder GUI textures, only where missing (--force redraws)'),
    Step('art', 'figures', 'art.gui.texture_figures', note='GUI atlases -> docs/texture-requirements/*.png'),
    Step('art', 'audit', 'art.audit', note='sizes and alpha of the item textures and templates; exit 1 on errors'),
    Step('art', 'reference', ['art.reference.run', 'art.ingredient_art'], default=False,
         note='--pack <unpacked Food_Industrial_Approved_Textures-v3>: textures sampled from the reference pack, '
              'then ingredient-art again (it redraws 30 of them)'),
    # models: block states and models, shapes, Blockbench
    Step('models', 'world', 'models.world_assets',
         note='I07 world blocks: block states, models, placeholder textures where missing; --jar <Minecraft 1.21.1 '
              'client jar> (default: the Gradle cache)'),
    Step('models', 'sources', 'models.source_assets', note='world_sources.json -> I44 plant block states, models, textures where missing'),
    Step('models', 'entities', 'models.entities', note='animal textures (textures/entity) and models/specs/entity'),
    Step('models', 'parts', 'models.machines', note='<id>_parts.png of the machine shapes'),
    Step('models', 'preview', 'models.preview', default=False, note='<out.png> <id>...: previews of machine shapes'),
    Step('models', 'blockbench', 'models.blockbench', default=False, note='<id> [--keep]: build/models/<id>.mjs for Blockbench'),
    Step('models', 'combine', 'models.combine', default=False,
         note='<id>... [--synced | --files]: one Blockbench script for several shapes; --files writes models/specs'),
    Step('models', 'install', 'models.install', default=False,
         note='<export folder> <id>...: Blockbench export -> models/block/<id>_shape.json, models/bbmodel'),
    Step('models', 'check-machines', 'models.check_machines', default=False,
         note='check machine geometry, UV density, embedded textures and Java models'),
    # reports: after the data run (gradlew :<node>:runData)
    Step('reports', 'purity-stages', 'reports.purity_stages', note='[node]: appends the documents\' stages to the purity report'),
    Step('reports', 'no-source', 'reports.no_source',
         note='[node]: build/reports/foodindustrial/no_source.md (information only: a non-empty list does not fail)'),
    # trailer: films and screenshots from a scripted instance of the game (Windows, tools/trailer/README.md)
    Step('trailer', 'setup', 'trailer.powershell', ['setup'], default=False,
         note='[-Jar <mod jar>]: makes the recording instance in Prism, or puts the newest build into it (network)'),
    Step('trailer', 'build', 'trailer.powershell', ['build'], default=False, note='compiles the driver mod and installs it'),
    Step('trailer', 'run', 'trailer.powershell', ['run'], default=False, note='<script.txt> [seconds]: runs a script in the instance'),
    Step('trailer', 'stop', 'trailer.powershell', ['stop'], default=False, note='ends the game of the instance'),
    Step('trailer', 'check', 'trailer.check', default=False, note='<film.mp4> [frames per bar]: cuts, sudden changes, standing pictures'),
    Step('trailer', 'srg', 'trailer.srg', default=False, note='<class> [member]... or <SRG name>...: names the driver is written in'),
]
GROUPS = ['export', 'art', 'models', 'reports', 'trailer']
ALL_GROUPS = ['export', 'art', 'models']
INFO_ONLY = {('reports', 'no-source')}


def minecraft_jar():
    """The Minecraft 1.21.1 client jar ModDevGradle keeps in the Gradle cache, or None."""
    home = pathlib.Path(os.environ.get('GRADLE_USER_HOME') or pathlib.Path.home() / '.gradle')
    jar = home / 'caches' / 'neoformruntime' / 'artifacts' / 'minecraft_1.21.1_client.jar'
    return jar if jar.is_file() else None


def run_module(module, args):
    """Runs one module as __main__ in a new Python process (tools/ on its path, no bytecode written)."""
    env = dict(os.environ, PYTHONDONTWRITEBYTECODE='1')
    return subprocess.run([sys.executable, str(FI), '--module', module, *args], env=env).returncode


def run_step(step, args, jar=None):
    """Runs a step with its own arguments plus args; returns the exit code."""
    args = step.args + list(args)
    if (step.group, step.name) == ('models', 'world'):
        if '--jar' in args:
            i = args.index('--jar')
            jar = args[i + 1]
            del args[i:i + 2]
        jar = jar or minecraft_jar()
        if jar is None:
            print('[models world] skipped: no Minecraft 1.21.1 client jar in the Gradle cache; pass --jar <path>')
            return 0
        args = [str(jar)] + args
    if (step.group, step.name) == ('art', 'reference'):
        if '--pack' not in args:
            print('[art reference] needs --pack <unpacked Food_Industrial_Approved_Textures-v3 folder>')
            return 2
        i = args.index('--pack')
        pack = args[i + 1]
        del args[i:i + 2]
        args = [pack] + args
    for k, module in enumerate(step.modules):
        print(f'[{step.group} {step.name}] {module} {" ".join(args)}'.rstrip(), flush=True)
        # the reference step passes the pack only to the extraction, then redraws the ingredients
        code = run_module(module, args if k == 0 or step.name != 'reference' else [])
        if code and (step.group, step.name) in INFO_ONLY:
            print(f'[{step.group} {step.name}] exit {code} (information only)')
            code = 0
        if code:
            print(f'[{step.group} {step.name}] failed with exit {code}')
            return code
    return 0


def run_groups(groups, jar=None):
    for step in STEPS:
        if step.group in groups and step.default:
            code = run_step(step, [], jar)
            if code:
                return code
    return 0


# ---- check: `all` on a copy, compared with the repository

COPIED = ['tools', 'docs', 'src/main/resources', 'src/main/resources-tools']
IGNORED = shutil.ignore_patterns('__pycache__', '*.pyc')


def tree(base):
    files = set()
    for rel in COPIED:
        top = base / rel
        if top.is_dir():
            for path in top.rglob('*'):
                if path.is_file() and '__pycache__' not in path.parts:
                    files.add(path.relative_to(base).as_posix())
    return files


def check(jar=None):
    with tempfile.TemporaryDirectory(prefix='fi-check-') as tmp:
        copy = pathlib.Path(tmp)
        for rel in COPIED:
            if (ROOT / rel).is_dir():
                shutil.copytree(ROOT / rel, copy / rel, ignore=IGNORED)
        jar = jar or minecraft_jar()
        args = [str(copy / 'tools' / 'fi.py'), 'all'] + (['--jar', str(jar)] if jar else [])
        code = subprocess.run([sys.executable, *args], env=dict(os.environ, PYTHONDONTWRITEBYTECODE='1')).returncode
        before, after = tree(ROOT), tree(copy)
        changed = sorted(p for p in before & after if not filecmp.cmp(ROOT / p, copy / p, shallow=False))
        added = sorted(after - before)
        removed = sorted(before - after)
    print('---- check')
    for label, files in (('changed', changed), ('new', added), ('removed', removed)):
        for path in files[:50]:
            print(f'{label:8} {path}')
        if len(files) > 50:
            print(f'{label:8} ... {len(files) - 50} more')
    if code:
        print(f'a step failed (exit {code})')
    print(f'{len(changed)} changed, {len(added)} new, {len(removed)} removed')
    return 1 if code or changed or added or removed else 0


def listing():
    for group in GROUPS:
        print(f'{group}:')
        for step in STEPS:
            if step.group == group:
                mark = '' if step.default else '   (not in the default run)'
                print(f'  {step.name:20} {step.note}{mark}')
    print('all = export, art, models (default steps); check = all on a copy, compared with the repository')


def usage():
    print(__doc__.strip())
    return 2


def main(argv):
    if len(argv) >= 2 and argv[0] == '--module':
        # a step's own process: run the module as __main__ with the step's arguments
        import runpy
        sys.argv = [argv[1], *argv[2:]]
        sys.dont_write_bytecode = True
        runpy.run_module(argv[1], run_name='__main__', alter_sys=True)
        return 0
    if not argv or argv[0] in ('-h', '--help', 'help'):
        return usage()
    command, rest = argv[0], argv[1:]
    jar = None
    # --jar for the world models when they run as part of all, check or the models group
    if '--jar' in rest and (command in ('all', 'check') or (command == 'models' and rest[0] == '--jar')):
        i = rest.index('--jar')
        jar = rest[i + 1]
        del rest[i:i + 2]
    if command == 'list':
        listing()
        return 0
    if command == 'all':
        return run_groups(ALL_GROUPS, jar)
    if command == 'check':
        return check(jar)
    if command in GROUPS:
        if not rest:
            return run_groups([command], jar)
        name, args = rest[0], rest[1:]
        step = next((s for s in STEPS if s.group == command and s.name == name), None)
        if step is None:
            print(f'unknown step {command} {name}; python tools/fi.py list shows the steps')
            return 2
        return run_step(step, args, jar)
    return usage()


if __name__ == '__main__':
    sys.exit(main(sys.argv[1:]))
