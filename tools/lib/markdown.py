"""Markdown tables of the design documents."""


def cells(line):
    """The cells of one table row, stripped: '| a | b |' -> ['a', 'b']."""
    return [c.strip() for c in line.strip().strip('|').split('|')]


def tables(path, header_prefix, marker='ID'):
    """Yields (header, rows) for every table whose header starts with header_prefix and has a marker column."""
    lines = path.read_text(encoding='utf-8').split('\n')
    i = 0
    while i < len(lines):
        if lines[i].startswith(header_prefix) and any(marker in c for c in cells(lines[i])):
            header = cells(lines[i])
            rows = []
            i += 2
            while i < len(lines) and lines[i].startswith('|'):
                rows.append(dict(zip(header, cells(lines[i]))))
                i += 1
            yield header, rows
        i += 1
