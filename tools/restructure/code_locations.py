#!/usr/bin/env python3
"""The "代码位置" row of the implementation plans' headers, in the package names after the restructure.

The plans' bodies keep the names of their time; their headers say where the code is now. This script rewrote
the header row of docs/implementations/I*.md with tools/restructure/renames.tsv once (P7, 2026-12-02) and checks
that every name in the headers exists.

    python tools/restructure/code_locations.py            list the header rows that would change
    python tools/restructure/code_locations.py --apply    rewrite them; a rewritten row ends with the TAG below and is
                                                          left alone afterwards (some names, such as platform.recipe,
                                                          are old and new names at once, so a second pass would move
                                                          them again)
    python tools/restructure/code_locations.py --check    list names in the headers that name no package, class or
                                                          path of the repository; exit code 1 if there is one

Rules for a name in backticks:
- a class, package or path of renames.tsv becomes its new name(s); a package that went to several places becomes
  all of them, except a data or client subpackage of a module that is listed too (it is part of that module);
- a planned package that was never created becomes the place its code went to (renames.tsv "planned");
- a top-level package (platform, api) and a name with a placeholder (<模组>) stay; ".*" keeps its wildcard;
- names that repeat an earlier one in the same row are dropped (their notes are joined), and so is the note
  "（新包）" or "（新）" after a rewritten name.
Only the Python 3 standard library; runs from any folder.
"""
import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
TABLE = os.path.join(ROOT, 'tools', 'restructure', 'renames.tsv')
PLANS = os.path.join(ROOT, 'docs', 'implementations')
JAVA = [os.path.join(ROOT, 'src', d, 'java', 'com', 'tonywww', 'foodindustrial') for d in ('main', 'test', 'create05')]
ROW = re.compile(r'^\| 代码位置 \| (.*) \|$')
# Ends every row this script rewrote; such a row is in the new names already and is not rewritten again.
TAG = '；2026-12-02 重做后的包名'
TOKEN = re.compile(r'`([^`]+)`')


def read_table():
    table = {}
    with open(TABLE, encoding='utf-8') as f:
        for line in f:
            if line.startswith('#') or not line.strip():
                continue
            kind, old, new, _ = line.rstrip('\n').split('\t')
            table[(kind, old)] = [] if new == '-' else new.split()
    return table


def is_path(name):
    return '/' in name


def java_exists(name):
    """A package (folder) or class (file) of the mod's Java sources, name relative to com.tonywww.foodindustrial."""
    rel = name.replace('.', os.sep)
    return any(os.path.isdir(os.path.join(root, rel)) or os.path.isfile(os.path.join(root, rel) + '.java') for root in JAVA)


def path_moves(table):
    """Two maps from the file rows: an old folder -> the folders that hold its files now (at any depth), and an old
    folder -> the folders its own files went to."""
    tree, direct = {}, {}
    for (kind, old), new in table.items():
        if kind != 'path' or not new or not old.startswith('tools/'):
            continue
        old_dir, new_dir = os.path.dirname(old), os.path.dirname(new[0])
        direct.setdefault(old_dir, set()).add(new_dir)
        while old_dir.startswith('tools/'):
            tree.setdefault(old_dir, set()).add(new_dir)
            old_dir = os.path.dirname(old_dir)
    return {old: collapse(news) for old, news in tree.items()}, {old: sorted(news) for old, news in direct.items()}


def collapse(paths):
    """Paths without the ones inside another listed path, sorted."""
    return sorted(p for p in paths if not any(p != q and p.startswith(q + '/') for q in paths))


def drop_parts(names):
    """Java names without the parts of a module that is listed too: its client subpackage when the module itself is
    listed, its data subpackage (data generation) when the module or another of its packages is."""
    kept = []
    for name in names:
        parent, _, last = name.rpartition('.')
        if last == 'client' and parent in names:
            continue
        if last == 'data' and any(other != name and (other == parent or other.startswith(parent + '.')) for other in names):
            continue
        kept.append(name)
    return kept


def rename(name, table, folders):
    """New names for a name in a header, or None when it stays."""
    tree, direct = folders
    if is_path(name):
        slash = name.rstrip('/')
        trailing = '/' if name.endswith('/') else ''
        if ('path', slash) in table:
            return table[('path', slash)] or None
        if not slash.startswith('tools/'):  # a Java package written with slashes
            dotted = rename(slash.replace('/', '.'), table, folders)
            return None if dotted is None else [n.replace('.', '/') for n in dotted]
        if slash in tree:
            return [f + trailing for f in tree[slash]]
        folder, file = os.path.split(slash)
        if len(direct.get(folder, ())) == 1:  # a file the table does not list, such as <模组 ID>.json
            return [direct[folder][0] + '/' + file]
        return None
    if '<' in name:
        return None
    wildcard = name.endswith('.*')
    base = name[:-2] if wildcard else name
    if '.' not in base and java_exists(base):
        return None
    for kind in ('class', 'package', 'planned'):
        if (kind, base) in table:
            new = table[(kind, base)]
            if not new:
                return None
            new = drop_parts(new)
            return [n + '.*' for n in new] if wildcard else new
    return None


def split_items(cell):
    """The row's items, split at 、 outside brackets."""
    items, depth, start = [], 0, 0
    for i, ch in enumerate(cell):
        if ch in '（(':
            depth += 1
        elif ch in '）)':
            depth -= 1
        elif ch == '、' and depth == 0:
            items.append(cell[start:i])
            start = i + 1
    items.append(cell[start:])
    return items


def rewrite(cell, table, folders):
    def replace(match):
        new = rename(match.group(1), table, folders)
        if new is None:
            return match.group(0)
        return '\0' + '、'.join('`%s`' % n for n in new)

    text = TOKEN.sub(replace, cell)
    text = re.sub('\0(`[^`]*`(?:、`[^`]*`)*)（新包?）', r'\1', text).replace('\0', '')
    items = []
    for item in split_items(text):
        one = re.fullmatch(r'`([^`]+)`(?:（(.*)）)?', item)
        earlier = next((i for i, prev in enumerate(items) if one and re.fullmatch(r'`%s`(?:（.*）)?' % re.escape(one.group(1)), prev)), None)
        if earlier is None:
            if not (one and not one.group(2) and any('`%s`' % one.group(1) in prev for prev in items)):
                items.append(item)
        elif one.group(2):  # the same name again with a note: one item with both notes
            note = re.fullmatch(r'`[^`]+`(?:（(.*)）)?', items[earlier]).group(1)
            items[earlier] = '`%s`（%s）' % (one.group(1), note + '；' + one.group(2) if note else one.group(2))
    return '、'.join(items)


def plans():
    for name in sorted(os.listdir(PLANS)):
        if re.match(r'I\d', name) and name.endswith('.md'):
            yield os.path.join(PLANS, name)


def missing(cell, table):
    """Names in a header row that name no package, class or path of the repository."""
    result = []
    for name in TOKEN.findall(cell):
        if '<' in name or re.fullmatch(r'[\w-]+\.json', name) or name.startswith('data/'):
            continue  # a placeholder, or data files named in the plan's own record
        if table.get(('planned', name)) == []:
            continue  # a package of a plan not done yet
        if is_path(name) and name.startswith('tools/'):
            if not os.path.exists(os.path.join(ROOT, name)):
                result.append(name)
        elif not java_exists(name.removesuffix('.*').replace('/', '.')):
            result.append(name)
    return result


def main():
    mode = sys.argv[1] if len(sys.argv) > 1 else ''
    if mode not in ('', '--apply', '--check'):
        print(__doc__)
        return 2
    table = read_table()
    folders = path_moves(table)
    problems = 0
    for path in plans():
        with open(path, encoding='utf-8', newline='') as f:
            text = f.read()
        lines = text.split('\n')
        for i, line in enumerate(lines):
            match = ROW.match(line.rstrip('\r'))
            if not match:
                continue
            cell = match.group(1)
            name = os.path.basename(path)
            if mode == '--check':
                for bad in missing(cell, table):
                    print('%s: %s' % (name, bad))
                    problems += 1
                continue
            if cell.endswith(TAG):
                continue
            new = rewrite(cell, table, folders)
            if new != cell:
                new += TAG
                print('%s\n  - %s\n  + %s' % (name, cell, new))
                lines[i] = line.replace(cell, new, 1)
        if mode == '--apply' and '\n'.join(lines) != text:
            with open(path, 'w', encoding='utf-8', newline='') as f:
                f.write('\n'.join(lines))
    if mode == '--check':
        print('%d name(s) not found' % problems if problems else 'every name in the headers exists')
    return 1 if problems else 0


if __name__ == '__main__':
    sys.exit(main())
