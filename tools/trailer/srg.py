#!/usr/bin/env python3
"""The production (SRG) names of Minecraft 1.20.1, which the driver's sources are written in.

Run: python tools/fi.py trailer srg Minecraft getWindow player     what these members of a class are called
     python tools/fi.py trailer srg Minecraft                      all members of the class
     python tools/fi.py trailer srg m_91268_ f_91074_              what is behind these names
Reads the mappings Loom keeps in the Gradle cache; they are there once the 1.20.1-forge node has been built.
"""
import os
import pathlib
import re
import sys


def mappings():
    home = pathlib.Path(os.environ.get('GRADLE_USER_HOME') or pathlib.Path.home() / '.gradle')
    files = sorted((home / 'caches' / 'fabric-loom' / '1.20.1').glob('*/mappings-srg.tiny'), key=lambda path: path.stat().st_mtime)
    if not files:
        sys.exit('no mappings in the Gradle cache: gradlew :1.20.1-forge:build')
    return files[-1]


def members():
    """(class, 'm' or 'f', name, SRG name, descriptor) of every method and field."""
    with open(mappings(), encoding='utf-8') as lines:
        names = next(lines).rstrip('\n').split('\t')[3:]
        named, srg = names.index('named'), names.index('srg')
        owner = ''
        for line in lines:
            cells = line.rstrip('\n').split('\t')
            if cells[0] == 'c':
                owner = cells[1 + named]
            elif cells[0] == '' and cells[1] in ('m', 'f') and len(cells) > 3 + max(named, srg):
                yield owner, cells[1], cells[3 + named], cells[3 + srg], cells[2]


def main(args):
    if not args:
        print(__doc__.strip())
        return 2
    if all(re.fullmatch(r'[mf]_\d+_', arg) for arg in args):
        found = [row for row in members() if row[3] in args]
    else:
        owner, wanted = args[0].replace('.', '/'), args[1:]
        found = [row for row in members() if (row[0] == owner or row[0].endswith('/' + owner)) and (not wanted or row[2] in wanted)]
    for owner, kind, name, srg, descriptor in sorted(set(found)):
        print(f'{owner.rsplit("/", 1)[-1]}.{name}  {srg}  {descriptor}')
    return 0 if found else 1


if __name__ == '__main__':
    sys.exit(main(sys.argv[1:]))
