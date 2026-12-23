#!/usr/bin/env bash
# Standard acceptance gate of each restructure step (docs/restructure-plan.md section 4.1) for one work tree.
#
# Usage (from any folder):
#   gate.sh TREE                    compile main, test and create05 sources; data run and `git status` of versions/;
#                                   unit tests with totals; active Stonecutter project is 1.20.1-forge
#   gate.sh TREE jars OUTDIR        build the jars and write one entry list per node to OUTDIR/<node>.txt
#                                   (non-class entries with their CRC, classes by name)
#   gate.sh compare DIR_A DIR_B     compare two such listings: non-class entries, and the number of classes
#
# One Gradle call at a time, always --offline. Logs go to a temporary folder named at the start.
# Prints one PASS/FAIL line per check and a summary; exits non-zero if any check failed.
set -uo pipefail

NODES=(1.20.1-forge 1.21.1-neoforge 26.1.2-neoforge 26.4.1-neoforge)
LOGS=$(mktemp -d "${TMPDIR:-/tmp}/fi-gate.XXXXXX")
FAILED=0
PASSED=0

pass() { echo "PASS  $*"; PASSED=$((PASSED + 1)); }
fail() { echo "FAIL  $*"; FAILED=$((FAILED + 1)); }

# gradle NAME ARGS...: one Gradle call in $TREE, output to $LOGS/NAME.log; PASS/FAIL by exit code.
gradle() {
    local name=$1; shift
    if (cd "$TREE" && ./gradlew "$@" --offline -q) > "$LOGS/$name.log" 2>&1; then
        pass "$name"
    else
        fail "$name (log: $LOGS/$name.log)"
        return 1
    fi
}

summary() {
    echo "----"
    echo "$PASSED passed, $FAILED failed (logs: $LOGS)"
    [ "$FAILED" -eq 0 ]
    exit $?
}

# The jar of a node: the one in build/libs without a classifier.
jar_of() {
    ls "$TREE/versions/$1/build/libs/"*.jar 2>/dev/null | grep -Ev -- '-(dev|sources|all)\.jar$' | head -n 1
}

# list_jar JAR: sorted entries; non-class entries as "name crc", classes as "name".
list_jar() {
    python3 -I - "$1" <<'EOF'
import sys, zipfile
with zipfile.ZipFile(sys.argv[1]) as jar:
    lines = [i.filename if i.filename.endswith(".class") else "%s %08x" % (i.filename, i.CRC)
             for i in jar.infolist() if not i.is_dir()]
print("\n".join(sorted(lines)))
EOF
}

if [ "${1:-}" = compare ]; then
    [ $# -eq 3 ] || { sed -n '2,12p' "$0"; exit 2; }
    for node in "${NODES[@]}"; do
        a="$2/$node.txt"; b="$3/$node.txt"
        if [ ! -f "$a" ] || [ ! -f "$b" ]; then fail "$node: listing missing ($a, $b)"; continue; fi
        diff <(grep -v '\.class$' "$a") <(grep -v '\.class$' "$b") > "$LOGS/$node-entries.diff"
        changed=$(grep -c '^[<>]' "$LOGS/$node-entries.diff")
        classes_a=$(grep -c '\.class$' "$a"); classes_b=$(grep -c '\.class$' "$b")
        if [ "$changed" -eq 0 ]; then pass "$node: non-class entries identical"; else
            fail "$node: $changed non-class entry lines differ ($LOGS/$node-entries.diff)"; head -n 20 "$LOGS/$node-entries.diff"; fi
        if [ "$classes_a" -eq "$classes_b" ]; then pass "$node: $classes_a class entries on both sides"; else
            fail "$node: class entries $classes_a -> $classes_b"; fi
    done
    summary
fi

[ $# -ge 1 ] && [ -f "$1/stonecutter.gradle.kts" ] || { sed -n '2,12p' "$0"; exit 2; }
TREE=$(cd "$1" && pwd)
echo "Gate for $TREE (logs: $LOGS)"

if [ "${2:-}" = jars ]; then
    [ $# -eq 3 ] || { sed -n '2,12p' "$0"; exit 2; }
    mkdir -p "$3"; out=$(cd "$3" && pwd)
    for node in "${NODES[@]}"; do
        gradle "$node assemble" ":$node:assemble" || continue
        jar=$(jar_of "$node")
        if [ -n "$jar" ] && list_jar "$jar" > "$out/$node.txt"; then
            pass "$node: $(grep -c '\.class$' "$out/$node.txt") classes, $(grep -vc '\.class$' "$out/$node.txt") other entries from $(basename "$jar") -> $out/$node.txt"
        else
            fail "$node: no jar listed"
        fi
    done
    summary
fi

# The committed sources are the 1.20.1-forge variant (CONVENTIONS.md section 1).
if grep -Eq '^stonecutter active "1\.20\.1-forge"' "$TREE/stonecutter.gradle.kts"; then
    pass "active Stonecutter project is 1.20.1-forge"
else
    fail "active Stonecutter project is not 1.20.1-forge: $(grep -E '^stonecutter active' "$TREE/stonecutter.gradle.kts")"
fi

for node in "${NODES[@]}"; do
    tasks=(":$node:compileJava" ":$node:compileTestJava")
    [ "$node" = 1.20.1-forge ] && tasks+=(":$node:compileCreate05Java")
    gradle "$node compile" "${tasks[@]}"
done

for node in "${NODES[@]}"; do
    gradle "$node runData" ":$node:runData"
done
changes=$(cd "$TREE" && git status --porcelain -- versions)
if [ -z "$changes" ]; then
    pass "data runs left versions/ unchanged (git status)"
else
    fail "data runs changed versions/ ($(echo "$changes" | wc -l) entries):"
    echo "$changes" | head -n 20 | sed 's/^/        /'
fi

for node in "${NODES[@]}"; do
    gradle "$node test" ":$node:cleanTest" ":$node:test"
    python3 -I - "$TREE/versions/$node/build/test-results/test" <<'EOF'
import glob, os, sys, xml.etree.ElementTree as ET
totals = dict(tests=0, skipped=0, failures=0, errors=0)
files = glob.glob(os.path.join(sys.argv[1], "TEST-*.xml"))
for path in files:
    suite = ET.parse(path).getroot()
    for key in totals:
        totals[key] += int(suite.get(key, 0))
print("        %d test classes: %s" % (len(files), ", ".join("%s %d" % item for item in totals.items())))
EOF
done

summary
