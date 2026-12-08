#!/usr/bin/env bash
# Compile a solution once and run it on input files (or stdin), printing the time per run.
#   ./scripts/run.sh Main.kt                 # reads stdin
#   ./scripts/run.sh Main.kt tests/*.in      # runs on each file; compares with .out/.ans next to it if present
# Debug output (dbg(...)) is enabled because LOCAL=1 is set.
set -uo pipefail
SRC="${1:?usage: run.sh Main.kt [inputs...]}"; shift
mkdir -p build
JAR="build/$(basename "${SRC%.kt}").jar"
if [ ! -f "$JAR" ] || [ "$SRC" -nt "$JAR" ]; then
    echo "compiling $SRC ..." >&2
    kotlinc "$SRC" -include-runtime -d "$JAR" 2>&1 | grep -v '^warning:' >&2
fi
export LOCAL=1
if [ $# -eq 0 ]; then exec java -Xss512m -jar "$JAR"; fi
for f in "$@"; do
    echo "=== $f" >&2
    start=$(date +%s%N)
    java -Xss512m -jar "$JAR" < "$f" > build/last_out.txt
    end=$(date +%s%N)
    cat build/last_out.txt
    exp="${f%.*}.out"; [ -f "$exp" ] || exp="${f%.*}.ans"
    if [ -f "$exp" ]; then
        if diff -wq build/last_out.txt "$exp" > /dev/null; then echo "  [OK]" >&2; else echo "  [DIFF] expected:" >&2; cat "$exp" >&2; fi
    fi
    echo "  ($(( (end - start) / 1000000 )) ms incl. JVM start)" >&2
done
