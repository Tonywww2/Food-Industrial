#!/usr/bin/env python3
"""P1 package move of Food Industrial, driven by tools/restructure/moves.tsv.

    python tools/restructure/move.py --check  [--repo PATH]     dry run: preconditions, comparison with the manifest
    python tools/restructure/move.py --apply  [--accept-differences] [--repo PATH]
                                                                 move the files and rewrite the references
    python tools/restructure/move.py --verify [--repo PATH]     check the tree after --apply against the manifest
    python tools/restructure/move.py --write-manifest [--repo PATH]
                                                                 (cloud only) write tools/restructure/manifest.tsv

The manifest lists, for every file under the Java source roots and every other file the move changes, its
SHA-256 (CRLF taken as LF) before the move and its new path and SHA-256 after the move, as the move computes on
a temporary copy. --check compares a work tree with the "before" side, --verify with the "after" side, so a
checkout on another machine can prove it holds the same files as the cloud before and after the move.

Exit codes: 0 everything matches; 3 only files that differ from the cloud (for --verify: only the differences
--apply --accept-differences recorded); 4 the move cannot run, or its result is wrong; 2 bad arguments.

Standard library only; runs on Windows and Linux. The edits are limited to: moving files (git mv inside a
git work tree), the package line, fully qualified names of moved classes or packages anywhere in the text
(imports, static imports, code, comments, strings, Stonecutter-commented code), imports that a split package
makes necessary, imports that became same-package, and renaming moves.tsv to moves-applied.tsv (which stops
ArchitectureCheck from translating names). Line endings, encoding and everything else stay as they are. The
same input gives the same bytes; once the table is renamed, the move counts as applied.
"""
from __future__ import annotations

import argparse
import hashlib
import os
import re
import shutil
import subprocess
import sys
import tempfile
from dataclasses import dataclass, field

BASE = "com.tonywww.foodindustrial"
ROOTS = ("src/main/java", "src/test/java", "src/create05/java")
# Source sets a file of each root can see (main code cannot see tests or the Create 0.5.1 bridge).
VISIBLE = {
    "src/main/java": ("src/main/java",),
    "src/test/java": ("src/main/java", "src/test/java"),
    "src/create05/java": ("src/main/java", "src/create05/java"),
}
# Repository-relative paths use forward slashes everywhere; fs() turns them into OS paths.
TABLE = "tools/restructure/moves.tsv"
APPLIED_TABLE = "tools/restructure/moves-applied.tsv"
MANIFEST = "tools/restructure/manifest.tsv"
# What --apply --accept-differences records for --verify; kept in the git directory, outside the work tree.
RECORD = "foodindustrial-p1-differences.tsv"
# Non-Java files outside src that may name a class or package: build scripts and properties.
EXTRA_FILES = ("build.gradle.kts", "build-neoforge.gradle.kts", "settings.gradle.kts",
               "stonecutter.gradle.kts", "gradle.properties")
SKIP_EXT = {".png", ".jpg", ".jpeg", ".gif", ".ogg", ".wav", ".nbt", ".jar", ".zip", ".bbmodel", ".psd", ".ico"}

EXIT_OK = 0
EXIT_DIFFERENT = 3
EXIT_BLOCKED = 4

# The preparation commit ("Widen ten static methods that the P1 package move takes across packages"): static
# methods that become calls across packages after the move, so they must be public before it. Each entry is a
# file (relative to PREP_DIR), the method as declared, and how many declarations it has (one per loader branch).
PREP_DIR = "src/main/java/com/tonywww/foodindustrial/"
PREP = (
    ("content/FoodTiers.java", "workbench(String id, List<List<String>> needs, String makes)", 1),
    ("content/SlotFit.java", "bootstrap()", 1),
    ("platform/PlatformAttributes.java", "bind(IEventBus modBus)", 1),
    ("platform/PlatformKinetics.java", "bind(IEventBus modBus)", 1),
    ("platform/PlatformLoot.java", "onLoad(LootTableLoadEvent event)", 1),
    ("platform/PlatformPlayerData.java", "bind()", 2),
    ("platform/PlatformPlayerEvents.java", "bind()", 1),
    ("platform/PlatformTrades.java", "onTrades(VillagerTradesEvent event)", 2),
    ("platform/PlatformWorldgen.java", "bind()", 1),
    ("recipe/RecipeGen.java", "bootstrap()", 1),
)

# Simple names that java.lang offers to every file; a project class of one of these names arriving in a
# package would shadow it there.
JAVA_LANG = set("""Appendable AutoCloseable Boolean Byte CharSequence Character Class ClassLoader ClassValue
Cloneable Comparable Deprecated Double Enum Error Exception Float FunctionalInterface IllegalArgumentException
IllegalStateException Integer Iterable Long Math Module ModuleLayer Number Object Override Package Process
ProcessBuilder ProcessHandle Readable Record Runnable Runtime RuntimeException SafeVarargs Short StackWalker
StrictMath String StringBuffer StringBuilder SuppressWarnings System Thread ThreadGroup ThreadLocal Throwable
Void""".split())

IDENT = r"[A-Za-z_$][A-Za-z0-9_$]*"
FQN_DOT = re.compile(r"\bcom\.tonywww\.foodindustrial((?:\." + IDENT + r")*)")
FQN_SLASH = re.compile(r"\bcom/tonywww/foodindustrial((?:/" + IDENT + r")*)")
PACKAGE_LINE = re.compile(r"^(\s*package\s+)([\w.]+)(\s*;)")
IMPORT_LINE = re.compile(r"^import\s+([\w.]+)\s*;\s*$")
DOC_REF = re.compile(r"(?:\{@link(?:plain)?|@see|@throws|@exception)\s+(" + IDENT + r")")
DECL_KEYWORDS = {"class", "interface", "enum", "record"}


class MoveError(Exception):
    pass


# ── lexing ────────────────────────────────────────────────────────────────

@dataclass
class Tok:
    kind: str   # "id" identifier or keyword, "p" punctuation, "lit" literal
    text: str
    pos: int


@dataclass
class Lexed:
    tokens: list
    comments: list = field(default_factory=list)   # (start, end) of real comments (not Stonecutter code)


def lex(text: str) -> Lexed:
    """Code tokens of a Java file. Code commented out by Stonecutter (a block comment closed by
    ``*///?`` or followed by ``/*?``) is lexed as code, since it is code on another node."""
    out = Lexed([])
    _lex(text, 0, len(text), out, nested=False)
    return out


def _lex(text: str, i: int, end: int, out: Lexed, nested: bool) -> None:
    toks = out.tokens
    while i < end:
        c = text[i]
        if c in " \t\r\n\f":
            i += 1
            continue
        two = text[i:i + 2]
        if two == "//":
            j = text.find("\n", i, end)
            j = end if j < 0 else j
            out.comments.append((i, j))
            i = j
            continue
        if nested and two == "/^":
            # Stonecutter escapes comments inside commented code as /^* … ^/
            j = text.find("^/", i + 2, end)
            j = end if j < 0 else j + 2
            out.comments.append((i, j))
            i = j
            continue
        if two == "/*":
            j = text.find("*/", i + 2, end)
            if j < 0:
                out.comments.append((i, end))
                return
            after = text[j + 2:j + 5]
            inner = text[i + 2:i + 3]
            if inner not in ("*", "?") and after in ("//?", "/*?"):
                _lex(text, i + 2, j, out, nested=True)
            else:
                out.comments.append((i, j + 2))
            i = j + 2
            continue
        if text.startswith('"""', i):
            j = i + 3
            while j < end:
                if text[j] == "\\":
                    j += 2
                    continue
                if text.startswith('"""', j):
                    j += 3
                    break
                j += 1
            toks.append(Tok("lit", '""', i))
            i = j
            continue
        if c == '"' or c == "'":
            j = i + 1
            while j < end and text[j] != c and text[j] != "\n":
                j += 2 if text[j] == "\\" else 1
            toks.append(Tok("lit", c + c, i))
            i = j + 1
            continue
        if c.isalpha() or c in "_$":
            j = i + 1
            while j < end and (text[j].isalnum() or text[j] in "_$"):
                j += 1
            toks.append(Tok("id", text[i:j], i))
            i = j
            continue
        if c.isdigit():
            j = i + 1
            while j < end and (text[j].isalnum() or text[j] in "._"):
                j += 1
            toks.append(Tok("lit", text[i:j], i))
            i = j
            continue
        toks.append(Tok("p", c, i))
        i += 1


def header_end(tokens: list) -> int:
    """Offset where the package and import statements end (first token of anything else)."""
    i = 0
    n = len(tokens)
    while i < n:
        t = tokens[i]
        if t.kind == "id" and t.text in ("package", "import"):
            while i < n and tokens[i].text != ";":
                i += 1
            i += 1
            continue
        if t.text == ";":
            i += 1
            continue
        return t.pos
    return 10 ** 12


def body_info(tokens: list, hdr: int):
    """Top-level type names, every declared type name, and the unqualified identifiers used in code."""
    top, declared, used = [], set(), set()
    depth = 0
    prev = None
    for k, t in enumerate(tokens):
        if t.pos < hdr:
            continue
        if t.text == "{":
            depth += 1
        elif t.text == "}":
            depth -= 1
        elif t.kind == "id":
            if t.text in DECL_KEYWORDS and (prev is None or prev.text != ".") and k + 1 < len(tokens) \
                    and tokens[k + 1].kind == "id":
                name = tokens[k + 1].text
                declared.add(name)
                if depth == 0:
                    top.append(name)
            elif prev is None or prev.text != ".":
                used.add(t.text)
        prev = t
    return top, declared, used


# ── the table ─────────────────────────────────────────────────────────────

@dataclass
class Rules:
    packages: dict   # old relative package -> new relative package
    classes: dict    # old relative "pkg.Class" -> new relative package
    order: list      # (line, kind, old, new) for messages


def rel_to_abs(rel: str) -> str:
    return BASE + ("." + rel if rel else "")


def load_rules(path: str) -> Rules:
    name = os.path.basename(path)
    with open(path, encoding="utf-8-sig") as f:
        lines = f.read().split("\n")
    rules = Rules({}, {}, [])
    for no, raw in enumerate(lines, 1):
        line = raw.rstrip("\r")
        if not line.strip() or line.lstrip().startswith("#"):
            continue
        cols = line.split("\t")
        if len(cols) != 2 or not cols[0].strip() or not cols[1].strip():
            raise MoveError(f"{name} 第 {no} 行：应为 Tab 分隔的两列：{line!r}")
        old, new = cols[0].strip(), cols[1].strip()
        for part in (old, new):
            if not re.fullmatch(IDENT + r"(\." + IDENT + r")*", part):
                raise MoveError(f"{name} 第 {no} 行：不是点分隔的名字：{part!r}")
        old_last, new_last = old.rsplit(".", 1)[-1], new.rsplit(".", 1)[-1]
        is_class = old_last[0].isupper()
        if is_class:
            if old_last != new_last:
                raise MoveError(f"{name} 第 {no} 行：P1 不改类名：{old} -> {new}")
            if old in rules.classes:
                raise MoveError(f"{name} 第 {no} 行：{old} 出现了两次")
            rules.classes[old] = new.rsplit(".", 1)[0] if "." in new else ""
            rules.order.append((no, "class", old, new))
        else:
            if new_last[0].isupper():
                raise MoveError(f"{name} 第 {no} 行：包 {old} 对应到了类名 {new}")
            if old in rules.packages:
                raise MoveError(f"{name} 第 {no} 行：{old} 出现了两次")
            rules.packages[old] = new
            rules.order.append((no, "package", old, new))
    return rules


# ── the source tree ───────────────────────────────────────────────────────

@dataclass
class JFile:
    root: str        # one of ROOTS
    rel: str         # repo-relative path with forward slashes
    pkg: str         # relative package ("" = BASE)
    stem: str        # file name without .java
    text: str = ""
    bom: bool = False
    nl: str = "\n"
    lexed: Lexed = None
    types: list = field(default_factory=list)   # top-level type names
    new_pkg: str = ""


def read_text(path: str):
    with open(path, "rb") as f:
        data = f.read()
    bom = data.startswith(b"\xef\xbb\xbf")
    text = data[3:].decode("utf-8") if bom else data.decode("utf-8")
    nl = "\r\n" if "\r\n" in text else "\n"
    return text, bom, nl


def write_text(path: str, text: str, bom: bool) -> None:
    data = text.encode("utf-8")
    if bom:
        data = b"\xef\xbb\xbf" + data
    with open(path, "wb") as f:
        f.write(data)


def scan(repo: str) -> list:
    files = []
    base_dir = BASE.replace(".", "/")
    for root in ROOTS:
        top = os.path.join(repo, *root.split("/"), *base_dir.split("/"))
        if not os.path.isdir(top):
            continue
        for dirpath, dirnames, filenames in os.walk(top):
            dirnames.sort()
            for name in sorted(filenames):
                if not name.endswith(".java"):
                    continue
                full = os.path.join(dirpath, name)
                relpkg = os.path.relpath(dirpath, top).replace(os.sep, "/")
                pkg = "" if relpkg == "." else relpkg.replace("/", ".")
                rel = os.path.relpath(full, repo).replace(os.sep, "/")
                jf = JFile(root, rel, pkg, name[:-5])
                try:
                    jf.text, jf.bom, jf.nl = read_text(full)
                except UnicodeDecodeError:
                    raise MoveError(f"{rel} 不是 UTF-8 编码") from None
                jf.lexed = lex(jf.text)
                hdr = header_end(jf.lexed.tokens)
                top_types, _, _ = body_info(jf.lexed.tokens, hdr)
                if name == "package-info.java":
                    top_types = []
                elif jf.stem not in top_types:
                    top_types = [jf.stem] + top_types
                jf.types = top_types
                files.append(jf)
    files.sort(key=lambda f: f.rel)
    return files


def path_for(root: str, pkg: str, stem: str) -> str:
    parts = BASE.split(".") + (pkg.split(".") if pkg else [])
    return "/".join([root] + parts + [stem + ".java"])


# ── the plan ──────────────────────────────────────────────────────────────

@dataclass
class Plan:
    files: list
    moves: list            # (JFile, new_rel)
    old_class_pkg: dict    # relative class fqn (pkg.Type) -> old pkg
    new_class_pkg: dict    # relative class fqn (old) -> new pkg
    old_packages: set
    package_map: dict      # old pkg -> new pkg for packages every class of which moves the same way
    split_packages: dict   # old pkg -> package-rule target for packages that split
    by_pkg_root: dict      # (root, old pkg) -> [JFile]
    warnings: list = field(default_factory=list)
    problems: list = field(default_factory=list)   # reasons the move cannot run


def make_plan(repo: str, rules: Rules, files: list) -> Plan:
    old_class_pkg, new_class_pkg = {}, {}
    by_pkg_root = {}
    moves = []
    problems = []
    for jf in files:
        key = (jf.pkg + "." + jf.stem) if jf.pkg else jf.stem
        if key in rules.classes:
            jf.new_pkg = rules.classes[key]
        elif jf.pkg in rules.packages:
            jf.new_pkg = rules.packages[jf.pkg]
        else:
            jf.new_pkg = jf.pkg
        by_pkg_root.setdefault((jf.root, jf.pkg), []).append(jf)
        for t in jf.types:
            fq = (jf.pkg + "." + t) if jf.pkg else t
            if fq in old_class_pkg:
                problems.append(f"类型 {fq} 声明了两次（{jf.rel}）")
                continue
            old_class_pkg[fq] = jf.pkg
            new_class_pkg[fq] = jf.new_pkg
        if jf.new_pkg != jf.pkg:
            moves.append((jf, path_for(jf.root, jf.new_pkg, jf.stem)))
    plan = Plan(files, moves, old_class_pkg, new_class_pkg, {f.pkg for f in files}, {}, {}, by_pkg_root)
    plan.problems = problems

    targets = {}
    existing = {f.rel for f in files}
    for jf, new_rel in moves:
        if new_rel in targets:
            problems.append(f"两个文件都要移到 {new_rel}：{targets[new_rel]} 和 {jf.rel}")
        elif new_rel in existing:
            problems.append(f"{jf.rel} 会覆盖已有的 {new_rel}")
        targets[new_rel] = jf.rel
    # Windows and macOS file systems ignore case: two final paths that differ only in case would collide.
    final = {}
    for jf in files:
        final.setdefault(path_for(jf.root, jf.new_pkg, jf.stem).lower(), []).append(jf.rel)
    for rels in final.values():
        if len(rels) > 1:
            problems.append("搬家后这些文件的路径只差大小写，Windows 上会冲突：" + "、".join(sorted(rels)))
    for pkg in sorted(plan.old_packages):
        news = {f.new_pkg for f in files if f.pkg == pkg}
        if len(news) == 1:
            plan.package_map[pkg] = news.pop()
        elif pkg in rules.packages:
            plan.split_packages[pkg] = rules.packages[pkg]
    return plan


def check_rules_match(rules: Rules, plan: Plan) -> list:
    problems = []
    classes = set(plan.old_class_pkg)
    for no, kind, old, new in rules.order:
        if kind == "class":
            if old not in classes:
                problems.append(f"对照表第 {no} 行：类规则 {old} 没有匹配到任何类")
            elif not any(f.pkg + "." + f.stem == old for f in plan.files):
                problems.append(f"对照表第 {no} 行：{old} 不是独占一个文件的顶层类")
        else:
            if not any(f.pkg == old and f.new_pkg == new for f in plan.files):
                problems.append(f"对照表第 {no} 行：包规则 {old} 没有移动任何类")
    new_pkgs = set(rules.packages.values()) | set(rules.classes.values())
    for old in sorted(rules.packages):
        if old in new_pkgs:
            problems.append(f"包 {old} 在对照表里既是来源又是目标")
    return problems


# ── rewriting ─────────────────────────────────────────────────────────────

def resolve_chain(segs: list, plan: Plan, warn_at: str):
    """New segments for a reference com.tonywww.foodindustrial.<segs>, or None when unchanged."""
    for k in range(len(segs), 0, -1):
        name = ".".join(segs[:k])
        if name in plan.old_class_pkg:
            old_pkg = plan.old_class_pkg[name]
            new_pkg = plan.new_class_pkg[name]
            if old_pkg == new_pkg:
                return None
            n_old = len(old_pkg.split(".")) if old_pkg else 0
            return (new_pkg.split(".") if new_pkg else []) + segs[n_old:]
    for k in range(len(segs), 0, -1):
        name = ".".join(segs[:k])
        if name in plan.package_map:
            new = plan.package_map[name]
            return None if new == name else new.split(".") + segs[k:]
        if name in plan.split_packages:
            plan.warnings.append(f"{warn_at}: reference to split package {BASE}.{name} mapped to its package rule "
                                 f"target {BASE}.{plan.split_packages[name]}")
            return plan.split_packages[name].split(".") + segs[k:]
    return None


def rewrite_fqns(text: str, plan: Plan, where: str) -> str:
    def dot(m):
        segs = [s for s in m.group(1).split(".") if s]
        new = resolve_chain(segs, plan, where)
        return m.group(0) if new is None else ".".join([BASE] + new)

    def slash(m):
        segs = [s for s in m.group(1).split("/") if s]
        new = resolve_chain(segs, plan, where)
        return m.group(0) if new is None else "/".join(BASE.split(".") + new)

    if "tonywww" not in text:
        return text
    return FQN_SLASH.sub(slash, FQN_DOT.sub(dot, text))


def stonecutter_depths(lines: list) -> list:
    """For each line, whether it lies inside a Stonecutter conditional block."""
    marker = re.compile(r"(//\?(.*)$|/\*\?(.*?)\*/)")
    depth = 0
    inside = []
    for line in lines:
        inside.append(depth > 0)
        for m in marker.finditer(line.rstrip("\r")):
            body = (m.group(2) if m.group(2) is not None else m.group(3) or "").strip()
            if body.startswith("}"):
                depth -= 1
            if body.endswith("{"):
                depth += 1
        if depth > 0 and not inside[-1]:
            inside[-1] = True
    return inside


def split_import(name: str, classes_pkg: dict):
    """(package, class fqn) of an imported top-level class name (relative), or None."""
    segs = name.split(".")
    for k in range(len(segs), 0, -1):
        fq = ".".join(segs[:k])
        if fq in classes_pkg:
            return classes_pkg[fq], fq
    return None


def rel_name(abs_name: str):
    if abs_name == BASE:
        return ""
    if abs_name.startswith(BASE + "."):
        return abs_name[len(BASE) + 1:]
    return None


@dataclass
class Result:
    new_text: str
    added: list
    dropped: list


def rewrite_java(jf: JFile, plan: Plan) -> Result:
    text = jf.text
    lines = text.split("\n")
    lex_ = jf.lexed
    hdr = header_end(lex_.tokens)
    hdr_line = text.count("\n", 0, hdr) if hdr < len(text) else len(lines)
    inside = stonecutter_depths(lines)
    new_classes_pkg = {}  # new relative fqn -> new pkg
    for fq, old_pkg in plan.old_class_pkg.items():
        new_pkg = plan.new_class_pkg[fq]
        n_old = len(old_pkg.split(".")) if old_pkg else 0
        simple = ".".join(fq.split(".")[n_old:])
        new_classes_pkg[(new_pkg + "." + simple) if new_pkg else simple] = new_pkg

    out = []
    dropped = []
    imported_simple = set()
    anchors = []  # (index in out, imported name) of plain top-level imports
    package_done = False
    for idx, line in enumerate(lines):
        if not package_done and idx < hdr_line + 1:
            m = PACKAGE_LINE.match(line)
            if m and line.lstrip().startswith("package"):
                package_done = True
                if jf.new_pkg != jf.pkg:
                    line = m.group(1) + rel_to_abs(jf.new_pkg) + m.group(3) + line[m.end():]
                out.append(line)
                continue
        new_line = rewrite_fqns(line, plan, f"{jf.rel}:{idx + 1}")
        if idx < hdr_line:
            m = IMPORT_LINE.match(new_line.rstrip("\r"))
            if m and not inside[idx]:
                name = m.group(1)
                old_m = IMPORT_LINE.match(line.rstrip("\r"))
                new_rel, old_rel = rel_name(name), rel_name(old_m.group(1))
                if new_rel is not None and old_rel is not None and new_line != line:
                    after = split_import(new_rel, new_classes_pkg)
                    before = split_import(old_rel, plan.old_class_pkg)
                    if after and before and after[0] == jf.new_pkg and before[0] != jf.pkg \
                            and after[1].count(".") == (jf.new_pkg.count(".") + 1 if jf.new_pkg else 0):
                        dropped.append(name)
                        continue
                imported_simple.add(name.rsplit(".", 1)[-1])
                anchors.append((len(out), name))
            elif m or (idx < hdr_line and re.match(r"^\s*(/\*)?import\s", new_line)):
                im = re.search(r"import\s+(?:static\s+)?([\w.]+)\s*;", new_line)
                if im and "static" not in new_line.split(im.group(1))[0]:
                    imported_simple.add(im.group(1).rsplit(".", 1)[-1])
        out.append(new_line)

    # Imports that the split makes necessary.
    _, declared, used = body_info(lex_.tokens, hdr)
    doc_used = set()
    for start, end in lex_.comments:
        if start >= hdr:
            doc_used.update(DOC_REF.findall(text[start:end]))
    own = set(jf.types)
    needed = []
    for root in VISIBLE[jf.root]:
        for other in plan.by_pkg_root.get((root, jf.pkg), []):
            if other is jf:
                continue
            for t in other.types:
                fq = (other.pkg + "." + t) if other.pkg else t
                new_pkg = plan.new_class_pkg[fq]
                if new_pkg == jf.new_pkg or t in own or t in declared or t in imported_simple:
                    continue
                if t in used or t in doc_used:
                    needed.append(rel_to_abs((new_pkg + "." + t) if new_pkg else t))
    # Classes arriving in the file's new package that would shadow a java.lang name it uses.
    arriving = {fq.rsplit(".", 1)[-1] for fq, p in plan.new_class_pkg.items()
                if p == jf.new_pkg and plan.old_class_pkg[fq] != jf.pkg}
    for name in sorted(arriving & JAVA_LANG & used):
        if name not in imported_simple and name not in declared:
            raise MoveError(f"{jf.rel}: class {name} arriving in {jf.new_pkg} would shadow java.lang.{name}")
    added = []
    nl_cr = "\r" if jf.nl == "\r\n" else ""
    existing = {name for _, name in anchors}
    for name in sorted(set(needed) - existing):
        # Stable place: among the project-side imports (everything but java.* / javax.*), before the first
        # one that sorts after it, else after the last of them; without such imports, in a group of its own
        # before the java imports, or after the package line when the file has no top-level imports.
        line = f"import {name};" + nl_cr
        group = [(i, n) for i, n in anchors if not n.startswith(("java.", "javax."))]
        if group:
            pos = next((i for i, n in group if n > name), group[-1][0] + 1)
            insert = [line]
            at = pos
        elif anchors:
            pos = anchors[0][0]
            insert = [line, nl_cr]
            at = pos
        else:
            pos = next((i for i, l in enumerate(out) if PACKAGE_LINE.match(l)), -1) + 1
            insert = [nl_cr, line]
            at = pos + 1
        out[pos:pos] = insert
        anchors = sorted([(i + len(insert) if i >= pos else i, n) for i, n in anchors] + [(at, name)])
        added.append(name)
    return Result("\n".join(out), added, dropped)


def text_files(repo: str) -> list:
    """Non-Java files under src and the build scripts that may name classes or packages."""
    found = []
    src = os.path.join(repo, "src")
    java_roots = {os.path.normpath(os.path.join(repo, r)) for r in ROOTS}
    for dirpath, dirnames, filenames in os.walk(src):
        dirnames.sort()
        if os.path.normpath(dirpath) in java_roots:
            dirnames[:] = []
            continue
        for name in sorted(filenames):
            if os.path.splitext(name)[1].lower() in SKIP_EXT:
                continue
            found.append(os.path.relpath(os.path.join(dirpath, name), repo).replace(os.sep, "/"))
    for name in EXTRA_FILES:
        if os.path.isfile(os.path.join(repo, name)):
            found.append(name)
    vers = os.path.join(repo, "versions")
    if os.path.isdir(vers):
        for node in sorted(os.listdir(vers)):
            for name in ("gradle.properties", "build.gradle.kts"):
                p = os.path.join(vers, node, name)
                if os.path.isfile(p):
                    found.append(f"versions/{node}/{name}")
    return found


def compute(repo: str, rules: Rules):
    files = scan(repo)
    plan = make_plan(repo, rules, files)
    changes = {}   # old rel -> (new rel, new text, bom, added, dropped)
    for jf in files:
        res = rewrite_java(jf, plan)
        new_rel = path_for(jf.root, jf.new_pkg, jf.stem)
        if new_rel != jf.rel or res.new_text != jf.text:
            changes[jf.rel] = (new_rel, res.new_text, jf.bom, res.added, res.dropped)
    for rel in text_files(repo):
        try:
            text, bom, _ = read_text(os.path.join(repo, rel))
        except (UnicodeDecodeError, OSError):
            continue
        new = rewrite_fqns(text, plan, rel)
        if new != text:
            changes[rel] = (rel, new, bom, [], [])
    return plan, changes


# ── files and hashes ──────────────────────────────────────────────────────

def fs(repo: str, rel: str) -> str:
    return os.path.join(repo, *rel.split("/"))


def norm_hash(data: bytes) -> str:
    """SHA-256 of a file's bytes with CRLF taken as LF, so a CRLF checkout hashes like an LF one."""
    return hashlib.sha256(data.replace(b"\r\n", b"\n")).hexdigest()


def file_hash(repo: str, rel: str):
    path = fs(repo, rel)
    if not os.path.isfile(path):
        return None
    with open(path, "rb") as f:
        return norm_hash(f.read())


def in_java_roots(rel: str) -> bool:
    return any(rel.startswith(root + "/") for root in ROOTS)


def java_root_files(repo: str) -> list:
    """Every file under the Java source roots, whatever its extension."""
    found = []
    for root in ROOTS:
        top = fs(repo, root)
        for dirpath, dirnames, filenames in os.walk(top):
            dirnames.sort()
            for name in sorted(filenames):
                found.append(os.path.relpath(os.path.join(dirpath, name), repo).replace(os.sep, "/"))
    return sorted(found)


# ── git ───────────────────────────────────────────────────────────────────

def git(repo: str, *args: str, check: bool = True) -> subprocess.CompletedProcess:
    return subprocess.run(["git", "-C", repo, *args], capture_output=True, check=check)


def in_git(repo: str) -> bool:
    try:
        r = git(repo, "rev-parse", "--is-inside-work-tree", "--show-prefix", check=False)
    except FileNotFoundError:
        return False
    out = r.stdout.decode("utf-8", "surrogateescape").split("\n")
    # Only the root of a work tree (empty prefix); a folder inside some other work tree does not count.
    return r.returncode == 0 and len(out) >= 2 and out[0].strip() == "true" and out[1].strip() == ""


def dirty_paths(repo: str) -> set:
    """Paths with uncommitted changes (staged, unstaged or untracked) where the move or the manifest looks."""
    r = git(repo, "status", "--porcelain=v1", "-z", "--untracked-files=all", "--", "src", "tools/restructure",
            "versions/*/gradle.properties", "versions/*/build.gradle.kts", *EXTRA_FILES)
    paths = set()
    entries = r.stdout.decode("utf-8", "surrogateescape").split("\0")
    i = 0
    while i < len(entries):
        e = entries[i]
        if len(e) > 3:
            paths.add(e[3:])
            if e[0] in "RC":
                i += 1
                if i < len(entries):
                    paths.add(entries[i])
        i += 1
    return paths


def record_path(repo: str, use_git: bool) -> str:
    if use_git:
        r = git(repo, "rev-parse", "--git-path", RECORD, check=False)
        if r.returncode == 0 and r.stdout.strip():
            return os.path.normpath(os.path.join(repo, r.stdout.decode("utf-8", "surrogateescape").strip()))
    return fs(repo, "." + RECORD)


def table_state(repo: str) -> str:
    """'pending' while tools/restructure/moves.tsv exists, 'applied' once --apply renamed it."""
    pending = os.path.isfile(fs(repo, TABLE))
    applied = os.path.isfile(fs(repo, APPLIED_TABLE))
    if pending and applied:
        raise MoveError(f"{TABLE} 与 {APPLIED_TABLE} 同时存在，无法判断是否已经搬过家")
    if pending:
        return "pending"
    if applied:
        return "applied"
    raise MoveError(f"找不到对照表 {TABLE}")


def applied_state(repo: str, rules: Rules) -> str:
    """'none', 'all' or 'partial': how much of the table is already applied on disk. A rule is applied when
    nothing it moves is left at the old place and its target exists."""
    def java_names(pkg: str) -> list:
        names = []
        for root in ROOTS:
            d = os.path.join(repo, *root.split("/"), *BASE.split("."), *(pkg.split(".") if pkg else []))
            if os.path.isdir(d):
                names += [n[:-5] for n in os.listdir(d) if n.endswith(".java")]
        return names

    done = pending = 0
    for no, kind, old, new in rules.order:
        if kind == "class":
            old_pkg, name = old.rsplit(".", 1) if "." in old else ("", old)
            new_pkg = new.rsplit(".", 1)[0] if "." in new else ""
            left = name in java_names(old_pkg)
            there = name in java_names(new_pkg)
        else:
            left = any((old + "." + n) not in rules.classes for n in java_names(old))
            there = bool(java_names(new))
        if not left and there:
            done += 1
        else:
            pending += 1
    if pending == 0:
        return "all"
    return "none" if done == 0 else "partial"


# ── the manifest ──────────────────────────────────────────────────────────

MANIFEST_HEADER = """\
# P1 搬家清单：云端用 python3 tools/restructure/move.py --write-manifest 生成，不要手改。
# 每个文件两行，Tab 分隔：before <SHA-256> <搬家前的路径>，下一行 after <SHA-256> <搬家后的路径>。
# SHA-256 按文件内容计算，先把 CRLF 换成 LF，所以与换行符无关。
# --check 用 before 行核对你的工作区，--verify 用 after 行核对搬家的结果。table 是生成时 moves.tsv 的 SHA-256。
"""


@dataclass
class Manifest:
    table: str     # hash of the moves.tsv the manifest was made from
    pairs: list    # (before path, before hash, after path, after hash), sorted by before path
    digest: str    # hash of the manifest file itself


def manifest_text(table: str, pairs: list) -> str:
    out = [MANIFEST_HEADER, f"table\t{table}\n", f"files\t{len(pairs)}\n"]
    for before, before_hash, after, after_hash in pairs:
        out.append(f"before\t{before_hash}\t{before}\n")
        out.append(f"after\t{after_hash}\t{after}\n")
    return "".join(out)


def load_manifest(repo: str):
    path = fs(repo, MANIFEST)
    if not os.path.isfile(path):
        return None
    with open(path, "rb") as f:
        data = f.read()
    table, count, pairs, pending = None, None, [], None
    hex64 = re.compile(r"[0-9a-f]{64}")
    for no, raw in enumerate(data.decode("utf-8-sig").split("\n"), 1):
        line = raw.rstrip("\r")
        if not line or line.startswith("#"):
            continue
        cols = line.split("\t")
        bad = MoveError(f"{MANIFEST} 第 {no} 行格式不对：{line[:80]!r}")
        if cols[0] == "table" and len(cols) == 2 and hex64.fullmatch(cols[1]):
            table = cols[1]
        elif cols[0] == "files" and len(cols) == 2 and cols[1].isdigit():
            count = int(cols[1])
        elif cols[0] == "before" and len(cols) == 3 and hex64.fullmatch(cols[1]) and pending is None:
            pending = (cols[2], cols[1])
        elif cols[0] == "after" and len(cols) == 3 and hex64.fullmatch(cols[1]) and pending is not None:
            pairs.append((pending[0], pending[1], cols[2], cols[1]))
            pending = None
        else:
            raise bad
    if table is None or count is None or pending is not None or count != len(pairs):
        raise MoveError(f"{MANIFEST} 不完整（缺 table 行、files 行，或文件数不符）")
    return Manifest(table, pairs, norm_hash(data))


# ── the preparation commit ────────────────────────────────────────────────

def prep_pattern(signature: str):
    """A declaration 'static void <signature>' with any spacing, optionally after a modifier and inside a
    Stonecutter comment ('/*static void ...'). Group 'mod' is the access modifier, if any."""
    tokens = re.findall(r"\w+|[^\w\s]", signature)
    sig = ""
    for k, tok in enumerate(tokens):
        if k:
            sig += r"[ \t]+" if tok[0].isalnum() and tokens[k - 1][-1].isalnum() else r"[ \t]*"
        sig += re.escape(tok)
    return re.compile(r"^[ \t]*(?:/\*)?[ \t]*(?:(?P<mod>public|protected|private)[ \t]+)?static[ \t]+void[ \t]+"
                      + sig, re.M)


def prep_problems(repo: str) -> list:
    """(file, method, what is wrong) for every method of PREP that is not yet public in this tree."""
    problems = []
    for rel, signature, count in PREP:
        path = PREP_DIR + rel
        full = fs(repo, path)
        if not os.path.isfile(full):
            problems.append((path, signature, "文件不存在"))
            continue
        with open(full, "rb") as f:
            text = f.read().decode("utf-8", "replace")
        mods = [m.group("mod") for m in prep_pattern(signature).finditer(text)]
        public = mods.count("public")
        if public < len(mods):
            problems.append((path, signature, "还不是 public"))
        elif public != count:
            problems.append((path, signature, f"应有 {count} 处 public 声明，找到 {public} 处"))
    return problems


# ── analysis of a tree before the move ────────────────────────────────────

LABEL = {"differ": "内容不同", "missing": "本机缺少", "local": "仅在本机", "extra": "清单之外"}


@dataclass
class Analysis:
    state: str = "pending"
    rules: Rules = None
    plan: Plan = None
    changes: dict = None   # old rel -> (new rel, new text, bom, added imports, dropped imports)
    blocked: list = field(default_factory=list)   # structural problems
    prep: list = field(default_factory=list)      # (file, method, problem)
    manifest: Manifest = None
    compared: bool = False
    same: list = field(default_factory=list)
    diffs: list = field(default_factory=list)     # (kind, before path), kind in LABEL

    def code(self) -> int:
        if self.blocked or self.prep:
            return EXIT_BLOCKED
        return EXIT_DIFFERENT if self.diffs else EXIT_OK

    def after_path(self, rel: str) -> str:
        if rel == TABLE:
            return APPLIED_TABLE
        return self.changes[rel][0] if self.changes and rel in self.changes else rel


def analyse(repo: str, use_git: bool = True, with_manifest: bool = True) -> Analysis:
    a = Analysis()
    try:
        a.state = table_state(repo)
        if a.state == "applied":
            return a
        a.rules = load_rules(fs(repo, TABLE))
    except MoveError as e:
        a.blocked.append(str(e))
        return a
    if use_git and os.path.exists(fs(repo, ".git")) and not in_git(repo):
        # Without git the files would be renamed, not moved with git mv, and nothing would be checked as
        # committed; refuse rather than produce a tree that 'git add -u' cannot commit.
        a.blocked.append("这是 git 仓库，但运行不了 git（找不到 git 命令，或 git 读不了这个仓库）")
        return a
    layout = applied_state(repo, a.rules)
    if layout != "none":
        a.blocked.append("对照表还叫 moves.tsv，但已有类在新位置（" + ("全部" if layout == "all" else "部分") +
                         "）：先用 git 恢复搬家前的工作区")
        return a
    try:
        a.plan, a.changes = compute(repo, a.rules)
    except MoveError as e:
        a.blocked.append(str(e))
    if a.plan is not None:
        a.blocked += a.plan.problems + check_rules_match(a.rules, a.plan)
    if use_git and in_git(repo):
        touched = {TABLE, APPLIED_TABLE}
        if a.changes:
            touched |= set(a.changes) | {c[0] for c in a.changes.values()}
        for p in sorted(touched & dirty_paths(repo)):
            a.blocked.append(f"有未提交的改动：{p}")
    a.prep = prep_problems(repo)
    if with_manifest:
        compare_before(repo, a)
    return a


def compare_before(repo: str, a: Analysis) -> None:
    try:
        m = load_manifest(repo)
    except MoveError as e:
        a.blocked.append(str(e))
        return
    if m is None:
        a.blocked.append(f"缺少清单 {MANIFEST}（云端用 --write-manifest 生成，随脚本一起同步过来）")
        return
    a.manifest = m
    if file_hash(repo, TABLE) != m.table:
        a.blocked.append(f"对照表 {TABLE} 与清单 {MANIFEST} 不配套（清单是用另一版对照表生成的）：两个文件都从云端同步")
        return
    before = {b: h for b, h, _a, _h in m.pairs}
    local = set(java_root_files(repo)) | {TABLE} | set(a.changes or ())
    prep_files = {p for p, _s, _w in a.prep}
    for rel in sorted(set(before) | local):
        h = file_hash(repo, rel)
        if rel in before:
            kind = "missing" if h is None else (None if h == before[rel] else "differ")
        else:
            kind = "local" if in_java_roots(rel) else "extra"
        if kind is None:
            a.same.append(rel)
        elif rel not in prep_files:
            a.diffs.append((kind, rel))
    a.compared = True


# ── output ────────────────────────────────────────────────────────────────

def hint(args: str) -> str:
    if os.name == "nt":
        return r"py tools\restructure\move.py " + args
    return "python3 tools/restructure/move.py " + args


def plan_summary(a: Analysis) -> list:
    changes, plan, rules = a.changes, a.plan, a.rules
    moved = sum(1 for o, (n, *_r) in changes.items() if n != o)
    rewritten = sum(1 for o, (n, *_r) in changes.items() if n == o)
    moved_edited = sum(1 for jf, _ in plan.moves if changes[jf.rel][1] != jf.text)
    added = sum(len(c[3]) for c in changes.values())
    dropped = sum(len(c[4]) for c in changes.values())
    by_root = {}
    for jf, _ in plan.moves:
        by_root[jf.root] = by_root.get(jf.root, 0) + 1
    roots = "，".join(f"{r} {n} 个" for r, n in sorted(by_root.items()))
    lines = [
        f"对照表：{len(rules.packages)} 条包规则，{len(rules.classes)} 条类规则",
        f"搬家：移动 {moved} 个文件（{roots}），其中 {moved_edited} 个同时改写；原地改写 {rewritten} 个；"
        f"对照表改名为 moves-applied.tsv",
        f"import：补上 {added} 条，删掉变成同包的 {dropped} 条",
    ]
    lines += ["注意：" + w for w in sorted(set(plan.warnings))]
    return lines


def print_list(items: list) -> None:
    for kind, rel in items:
        print(f"  {LABEL.get(kind, kind)}  {rel}")


def print_analysis(a: Analysis) -> None:
    if a.plan is not None and a.changes is not None and not a.plan.problems:
        for line in plan_summary(a):
            print(line)
    if a.compared:
        print(f"对照云端清单：清单 {len(a.manifest.pairs)} 个文件，其中 {len(a.same)} 个与云端相同")
        if a.diffs:
            print(f"你本机与云端不同的文件（{len(a.diffs)} 个）：")
            print_list(a.diffs)
            if any(kind == "extra" for kind, _r in a.diffs):
                print("  （清单之外：云端搬家不改这个文件，你本机的版本里却有要改写的类名）")
    if a.prep:
        print("先应用准备提交：下面的方法搬家后要跨包调用，必须先改成 public（云端的准备提交"
              "“Widen ten static methods that the P1 package move takes across packages”）：")
        for path, signature, what in a.prep:
            print(f"  {path}  {signature}：{what}")
    if a.blocked:
        print("无法搬家：")
        for line in a.blocked:
            print("  " + line)
        if any(line.startswith("有未提交的改动") for line in a.blocked):
            print("  （提交或撤销这些改动；git diff 看不出内容差别的只是换行符不同，git add 这些文件即可）")


# ── commands ──────────────────────────────────────────────────────────────

def cmd_check(repo: str) -> int:
    a = analyse(repo)
    if a.state == "applied" and not a.blocked:
        print(f"已经搬过家（{APPLIED_TABLE} 存在）。检查结果请运行：{hint('--verify')}")
        return EXIT_OK
    print_analysis(a)
    code = a.code()
    if code == EXIT_OK:
        print(f"检查通过，与云端一致。下一步：{hint('--apply')}")
    elif code == EXIT_DIFFERENT:
        print("搬家同样会改写这些文件（只改包名和类名引用，你的改动保留），但它们的结果无法与云端逐个核对。")
        print(f"只有本机与云端不同的文件：都要保留时运行 {hint('--apply --accept-differences')}；"
              "否则先从云端同步这些文件、提交，再运行 --check。")
    elif a.prep and not a.blocked:
        print("先同步并提交准备提交的文件，再运行 --check。")
    else:
        print("先处理上面的问题，再运行 --check。")
    return code


def do_apply(repo: str, changes: dict, use_git: bool) -> None:
    """Moves and rewrites the files of `changes` and renames the table; the plan must have no problems."""
    # Move: one git mv per (source directory, target directory); the file names never change.
    groups = {}
    for old, (new, *_r) in sorted(changes.items()):
        if new != old:
            groups.setdefault((old.rsplit("/", 1)[0], new.rsplit("/", 1)[0]), []).append(old)
    for (src_dir, dst_dir), olds in sorted(groups.items()):
        os.makedirs(fs(repo, dst_dir), exist_ok=True)
        if use_git:
            for i in range(0, len(olds), 50):
                git(repo, "mv", "--", *olds[i:i + 50], dst_dir + "/")
        else:
            for old in olds:
                os.rename(fs(repo, old), fs(repo, dst_dir + "/" + old.rsplit("/", 1)[1]))
    for old, (new, text, bom, _a, _d) in sorted(changes.items()):
        write_text(fs(repo, new), text, bom)
    # The renamed table marks the move as applied; ArchitectureCheck stops translating names.
    if use_git:
        git(repo, "mv", "--", TABLE, APPLIED_TABLE)
    else:
        os.rename(fs(repo, TABLE), fs(repo, APPLIED_TABLE))
    # Remove the source directories (and their parents inside the roots) that the move left empty.
    roots = {os.path.normcase(os.path.normpath(fs(repo, r))) for r in ROOTS}
    for d in sorted({src for src, _dst in groups}, key=lambda s: (-s.count("/"), s)):
        path = os.path.normpath(fs(repo, d))
        while os.path.normcase(path) not in roots and len(path) > len(repo) and os.path.isdir(path) \
                and not os.listdir(path):
            os.rmdir(path)
            path = os.path.dirname(path)


def write_record(repo: str, a: Analysis, use_git: bool) -> None:
    """Records the files that differed from the cloud, with what --apply made of them, for --verify."""
    path = record_path(repo, use_git)
    if not a.diffs:
        if os.path.isfile(path):
            os.remove(path)
        return
    after_of = {b: aft for b, _h, aft, _ah in a.manifest.pairs}
    lines = ["# move.py --apply --accept-differences：搬家前与云端不同的文件；--verify 读它\n",
             f"manifest\t{a.manifest.digest}\n"]
    for kind, rel in a.diffs:
        if kind == "missing":
            lines.append(f"{kind}\t{after_of[rel]}\t-\t{rel}\n")
        else:
            after = a.after_path(rel)
            lines.append(f"{kind}\t{after}\t{file_hash(repo, after)}\t{rel}\n")
    with open(path, "w", encoding="utf-8", newline="\n") as f:
        f.writelines(lines)


def load_record(repo: str, m: Manifest) -> dict:
    """after path -> (kind, hash after --apply, before path); empty without a record for this manifest."""
    path = record_path(repo, in_git(repo))
    if not os.path.isfile(path):
        return {}
    with open(path, encoding="utf-8") as f:
        lines = [line.rstrip("\r\n") for line in f]
    if f"manifest\t{m.digest}" not in lines:
        print("注意：--apply 记下的本机差异属于另一份清单，不采用")
        return {}
    record = {}
    for line in lines:
        cols = line.split("\t")
        if len(cols) == 4 and cols[0] in LABEL:
            record[cols[1]] = (cols[0], cols[2], cols[3])
    return record


def cmd_apply(repo: str, accept: bool) -> int:
    a = analyse(repo)
    if a.state == "applied" and not a.blocked:
        print(f"已经搬过家（{APPLIED_TABLE} 存在），没有要做的。检查结果请运行：{hint('--verify')}")
        return EXIT_OK
    print_analysis(a)
    code = a.code()
    if code == EXIT_BLOCKED:
        print("没有搬家：先处理上面的问题，再运行 --check。")
        return code
    if code == EXIT_DIFFERENT and not accept:
        print(f"没有搬家：有本机与云端不同的文件。都要保留时运行 {hint('--apply --accept-differences')}")
        return code
    use_git = in_git(repo)
    try:
        do_apply(repo, a.changes, use_git)
        write_record(repo, a, use_git)
    except (subprocess.CalledProcessError, OSError) as e:
        detail = e.stderr.decode("utf-8", "replace").strip() if isinstance(e, subprocess.CalledProcessError) else str(e)
        print("搬家中途出错：" + detail)
        print("按 tools/restructure/README.md 的“撤销”回到搬家前。")
        return EXIT_BLOCKED
    if a.diffs:
        print(f"按 --accept-differences 搬了家：上面 {len(a.diffs)} 个与云端不同的文件照样处理并已记下，"
              "--verify 会把它们列为预期的差异。")
    print("已搬家" + ("（git mv）" if use_git else "（不是 git 工作区，直接改名）") + f"。下一步：{hint('--verify')}")
    return EXIT_OK


def verify_structure(repo: str) -> tuple:
    """(number of Java files, problems): package lines against folders, every reference of the mod resolves."""
    problems = []
    files = scan(repo)
    classes = set()
    packages = set()
    for jf in files:
        for t in jf.types:
            classes.add((jf.pkg + "." + t) if jf.pkg else t)
        p = jf.pkg
        while True:
            packages.add(p)
            if not p:
                break
            p = p.rsplit(".", 1)[0] if "." in p else ""
        m = None
        for line in jf.text.split("\n"):
            m = PACKAGE_LINE.match(line)
            if m:
                break
        if m is None:
            problems.append(f"{jf.rel}：没有 package 行")
        elif m.group(2) != rel_to_abs(jf.pkg):
            problems.append(f"{jf.rel}：package {m.group(2)} 与所在目录不符")

    def resolves(segs: list) -> bool:
        for k in range(len(segs), -1, -1):
            name = ".".join(segs[:k])
            if k and name in classes:
                return True
            if name in packages:
                return k == len(segs)
        return False

    def check_text(rel: str, text: str):
        for no, line in enumerate(text.split("\n"), 1):
            for m in FQN_DOT.finditer(line):
                if not resolves([s for s in m.group(1).split(".") if s]):
                    problems.append(f"{rel}:{no}：无法解析 {m.group(0)}")
            for m in FQN_SLASH.finditer(line):
                if not resolves([s for s in m.group(1).split("/") if s]):
                    problems.append(f"{rel}:{no}：无法解析 {m.group(0)}")

    for jf in files:
        check_text(jf.rel, jf.text)
    for rel in text_files(repo):
        try:
            text, _b, _n = read_text(fs(repo, rel))
        except (UnicodeDecodeError, OSError):
            continue
        check_text(rel, text)
    return len(files), problems


def cmd_verify(repo: str) -> int:
    try:
        state = table_state(repo)
    except MoveError as e:
        print("错误：" + str(e))
        return EXIT_BLOCKED
    if state != "applied":
        print(f"还没有搬家（{TABLE} 还在）。先运行：{hint('--apply')}")
        return EXIT_BLOCKED
    problems = []
    rules = load_rules(fs(repo, APPLIED_TABLE))
    if applied_state(repo, rules) != "all":
        problems.append("对照表里有的类还在旧位置（没有搬完）")
    count, structure = verify_structure(repo)
    problems += structure
    if not problems:
        print(f"结构检查通过：{count} 个 Java 文件的 package 行与目录一致，{BASE} 的引用都能解析，"
              f"对照表已改名为 moves-applied.tsv")
    m = load_manifest(repo)
    same, expected, unexpected = [], [], []
    compared = False
    if m is None:
        problems.append(f"缺少清单 {MANIFEST}")
    elif file_hash(repo, APPLIED_TABLE) != m.table:
        problems.append(f"{APPLIED_TABLE} 与清单 {MANIFEST} 不配套")
    else:
        compared = True
        record = load_record(repo, m)
        after = {aft: ah for _b, _bh, aft, ah in m.pairs}
        for rel in sorted(after):
            h = file_hash(repo, rel)
            rec = record.get(rel)
            if h == after[rel]:
                same.append(rel)
            elif rec and ((rec[0] == "missing" and h is None) or (rec[0] != "missing" and h == rec[1])):
                expected.append((rec[0], rel))
            elif rec:
                unexpected.append(("changed", rel))
            else:
                unexpected.append(("missing" if h is None else "differ", rel))
        # Files outside the manifest: the ones --apply recorded, and anything else under the Java roots.
        for rel in sorted((set(java_root_files(repo)) | set(record)) - set(after)):
            h = file_hash(repo, rel)
            rec = record.get(rel)
            if rec and h == rec[1]:
                expected.append((rec[0], rel))
            elif rec:
                unexpected.append(("changed" if h else "missing", rel))
            else:
                unexpected.append(("local", rel))
    if problems:
        print("发现问题：")
        for line in problems:
            print("  " + line)
    if compared:
        moved = sum(1 for b, _bh, aft, _ah in m.pairs if b != aft)
        edited = sum(1 for _b, bh, _aft, ah in m.pairs if bh != ah)
        print(f"云端清单：{len(m.pairs)} 个文件，搬家移动其中 {moved} 个、改写 {edited} 个；"
              f"你这里 {len(same)} 个与云端的结果相同")
        if expected:
            print(f"另有 {len(expected)} 个文件与云端不同，都是搬家前你本机就与云端不同的文件"
                  "（--apply --accept-differences 时记下），属于预期：")
            print_list(expected)
        if unexpected:
            print(f"与云端演练结果不一致的文件（{len(unexpected)} 个）：")
            labels = dict(LABEL, changed="搬家后又改过", missing="缺少")
            for kind, rel in unexpected:
                print(f"  {labels[kind]}  {rel}")
    if problems or unexpected:
        print("与云端演练结果不一致：不要提交。按 tools/restructure/README.md 的“撤销”回到搬家前，把这段输出发给 Claude。")
        return EXIT_BLOCKED
    if expected:
        print("与云端演练结果一致（只差上面这些你本机原有的改动）。可以提交。")
        return EXIT_DIFFERENT
    print("与云端演练结果一致。可以提交。")
    return EXIT_OK


def cmd_write_manifest(repo: str) -> int:
    a = analyse(repo, with_manifest=False)
    if a.state == "applied" and not a.blocked:
        print("这棵树已经搬过家：清单要在搬家前的树上生成")
        return EXIT_BLOCKED
    if a.code() != EXIT_OK:
        print_analysis(a)
        print("没有写清单：先处理上面的问题")
        return EXIT_BLOCKED
    befores = sorted(set(java_root_files(repo)) | set(a.changes) | {TABLE})
    if in_git(repo):
        dirty = sorted(set(befores) & dirty_paths(repo))
        if dirty:
            print("没有写清单：这些文件有未提交的改动（清单只描述提交过的树）：")
            for rel in dirty:
                print("  " + rel)
            return EXIT_BLOCKED
    tmp = tempfile.mkdtemp(prefix="fi-p1-manifest-")
    try:
        # The "after" side: the same move, applied by do_apply to a copy of exactly these files.
        for rel in befores:
            os.makedirs(os.path.dirname(fs(tmp, rel)), exist_ok=True)
            shutil.copyfile(fs(repo, rel), fs(tmp, rel))
        b = analyse(tmp, use_git=False, with_manifest=False)
        if b.code() != EXIT_OK:
            print_analysis(b)
            raise MoveError("临时副本上的检查与工作区不同")
        if {k: v[:3] for k, v in b.changes.items()} != {k: v[:3] for k, v in a.changes.items()}:
            raise MoveError("临时副本上算出的搬家与工作区不同")
        do_apply(tmp, b.changes, use_git=False)
        if table_state(tmp) != "applied" or applied_state(tmp, load_rules(fs(tmp, APPLIED_TABLE))) != "all":
            raise MoveError("临时副本上的搬家没有完成")
        _count, structure = verify_structure(tmp)
        if structure:
            raise MoveError("临时副本上搬家后的结构检查失败：\n  " + "\n  ".join(structure))
        afters = [a.after_path(rel) for rel in befores]
        expected = sorted(rel for rel in afters if in_java_roots(rel))
        if expected != java_root_files(tmp) or len(set(afters)) != len(afters):
            raise MoveError("临时副本上搬家后的文件与预期的路径不符")
        pairs = [(rel, file_hash(repo, rel), aft, file_hash(tmp, aft)) for rel, aft in zip(befores, afters)]
    finally:
        shutil.rmtree(tmp, ignore_errors=True)
    if any(h is None for p in pairs for h in (p[1], p[3])):
        raise MoveError("清单里有文件读不到")
    text = manifest_text(file_hash(repo, TABLE), pairs)
    os.makedirs(os.path.dirname(fs(repo, MANIFEST)), exist_ok=True)
    with open(fs(repo, MANIFEST), "w", encoding="utf-8", newline="\n") as f:
        f.write(text)
    in_roots = sum(1 for p in pairs if in_java_roots(p[0]))
    moved = sum(1 for p in pairs if p[0] != p[2])
    edited = sum(1 for p in pairs if p[1] != p[3])
    print(f"已写 {MANIFEST}：{len(pairs)} 个文件（Java 源码目录 {in_roots} 个，其他 {len(pairs) - in_roots} 个，含对照表），"
          f"搬家移动 {moved} 个、改写 {edited} 个")
    return EXIT_OK


def main(argv=None) -> int:
    for stream in (sys.stdout, sys.stderr):
        try:
            stream.reconfigure(errors="replace")
        except (AttributeError, ValueError):
            pass
    ap = argparse.ArgumentParser(description=__doc__.split("\n")[0])
    mode = ap.add_mutually_exclusive_group(required=True)
    mode.add_argument("--check", action="store_true", help="dry run: preconditions, comparison with the manifest")
    mode.add_argument("--apply", action="store_true", help="move and rewrite")
    mode.add_argument("--verify", action="store_true", help="check the tree after --apply against the manifest")
    mode.add_argument("--write-manifest", action="store_true", help="(cloud) write tools/restructure/manifest.tsv")
    ap.add_argument("--accept-differences", action="store_true",
                    help="with --apply: also move when files differ from the manifest")
    ap.add_argument("--repo", default=os.path.normpath(os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..")),
                    help="repository root (default: the checkout this script is in)")
    args = ap.parse_args(argv)
    if args.accept_differences and not args.apply:
        ap.error("--accept-differences 只和 --apply 一起用")
    repo = os.path.abspath(args.repo)
    try:
        if args.check:
            return cmd_check(repo)
        if args.apply:
            return cmd_apply(repo, args.accept_differences)
        if args.verify:
            return cmd_verify(repo)
        return cmd_write_manifest(repo)
    except MoveError as e:
        print("错误：" + str(e))
        return EXIT_BLOCKED


if __name__ == "__main__":
    sys.exit(main())
