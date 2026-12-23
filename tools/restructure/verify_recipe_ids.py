#!/usr/bin/env python3
"""Checks that a data change is a pure rename of recipe IDs through a mapping table (P4 of docs/restructure-plan.md).

Compares the generated trees of two git revisions (default: HEAD~1 and HEAD) node by node:

- every recipe file whose ID is in the table has moved to the new ID with identical content (same git blob);
- every other file under versions/<node>/src/generated/ is unchanged (registry-order.txt included);
- nothing else was added or removed;
- the data run's cache (resources/.cache) differs only in the process-recipes cache, whose entries, mapped through the
  table, are the old entries (same hash per file), header line aside.

Usage (repository root):  python3 tools/restructure/verify_recipe_ids.py [TABLE] [OLD_REV] [NEW_REV]
TABLE defaults to tools/restructure/recipe-ids.tsv (columns old_id, new_id, kind, nodes: the nodes whose data has the
recipe). FI_NODES=<node>,... limits the check to some nodes. Exits 1 on any difference.
"""
import csv
import os
import subprocess
import sys

NODES = os.environ.get('FI_NODES', '1.20.1-forge,1.21.1-neoforge,26.1.2-neoforge,26.4.1-neoforge').split(',')
NS = 'foodindustrial:'


def tree(rev, node):
    """path (relative to versions/<node>/src/generated/) -> blob id."""
    prefix = f'versions/{node}/src/generated/'
    out = subprocess.run(['git', 'ls-tree', '-r', '--full-tree', rev, '--', prefix], capture_output=True, text=True, check=True).stdout
    files = {}
    for line in out.splitlines():
        meta, path = line.split('\t', 1)
        files[path[len(prefix):]] = meta.split()[2]
    return files


def blob(rev, node, path):
    return subprocess.run(['git', 'show', f'{rev}:versions/{node}/src/generated/{path}'], capture_output=True, text=True,
                          check=True).stdout


def recipe_dir(files):
    return 'resources/data/foodindustrial/recipes/' if any(p.startswith('resources/data/foodindustrial/recipes/') for p in files) \
        else 'resources/data/foodindustrial/recipe/'


def main():
    table = sys.argv[1] if len(sys.argv) > 1 else 'tools/restructure/recipe-ids.tsv'
    old_rev = sys.argv[2] if len(sys.argv) > 2 else 'HEAD~1'
    new_rev = sys.argv[3] if len(sys.argv) > 3 else 'HEAD'
    rows = list(csv.DictReader(open(table, encoding='utf-8'), delimiter='\t'))
    failures = 0
    for node in NODES:
        mapping = {r['old_id'][len(NS):]: r['new_id'][len(NS):] for r in rows if node in r['nodes'].split(',')}
        old, new = tree(old_rev, node), tree(new_rev, node)
        rd = recipe_dir(old)
        expected = {}
        moved = 0
        for path, sha in old.items():
            if path.startswith('resources/.cache/'):
                continue
            if path.startswith(rd) and path.endswith('.json') and path[len(rd):-5] in mapping:
                path = rd + mapping[path[len(rd):-5]] + '.json'
                moved += 1
            expected[path] = sha
        actual = {p: s for p, s in new.items() if not p.startswith('resources/.cache/')}
        missing = sorted(set(expected) - set(actual))
        extra = sorted(set(actual) - set(expected))
        changed = sorted(p for p in set(expected) & set(actual) if expected[p] != actual[p])
        unused = len(mapping) - moved
        problems = [('missing', missing), ('unexpected', extra), ('content changed', changed)]
        if unused:
            problems.append(('table rows without an old file', [str(unused)]))
        # the data run's cache: only the process recipes' cache may change, by the same renames
        old_cache = {p: s for p, s in old.items() if p.startswith('resources/.cache/')}
        new_cache = {p: s for p, s in new.items() if p.startswith('resources/.cache/')}
        cache_changed = sorted(p for p in set(old_cache) | set(new_cache) if old_cache.get(p) != new_cache.get(p))
        for path in cache_changed:
            if path not in old_cache or path not in new_cache:
                problems.append(('cache file added or removed', [path]))
                continue
            before = blob(old_rev, node, path).splitlines()
            after = blob(new_rev, node, path).splitlines()
            if 'process recipes' not in before[0]:
                problems.append(('cache changed', [path]))
                continue
            data = 'data/foodindustrial/' + rd[len('resources/data/foodindustrial/'):]
            mapped = set()
            for line in before[1:]:
                sha, p = line.split(' ', 1)
                if p.startswith(data) and p[len(data):-5] in mapping:
                    p = data + mapping[p[len(data):-5]] + '.json'
                mapped.add((sha, p))
            after_set = {tuple(line.split(' ', 1)) for line in after[1:]}
            if mapped != after_set:
                problems.append(('process-recipes cache entries differ', [f'{len(mapped ^ after_set)} entries']))
        bad = [(what, items) for what, items in problems if items]
        status = 'PASS' if not bad else 'FAIL'
        print(f'{status}  {node}: {moved} recipe files renamed, {len(expected) - moved} other files unchanged, '
              f'{len(cache_changed)} cache file(s) changed')
        for what, items in bad:
            failures += 1
            print(f'      {what}: {len(items)}; first: {items[:5]}')
    sys.exit(1 if failures else 0)


if __name__ == '__main__':
    main()
