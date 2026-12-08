#!/usr/bin/env bash
# Black-box stress test: any languages, any programs. Each command is run through the shell.
#   ./scripts/stress-bb.sh "<gen command, gets the seed as last arg>" "<solution command>" "<brute command>" [iterations]
# Example:
#   ./scripts/stress-bb.sh "python3 gen.py" "java -jar build/main.jar" "./brute" 500
# Slower than scripts/stress.sh (one process per run) but works for C++/Python brutes or non-template code.
set -uo pipefail
GEN="$1"; SOL="$2"; BRUTE="$3"; N="${4:-300}"
mkdir -p build
for ((i = 1; i <= N; i++)); do
    eval "$GEN $i" > build/in.txt || { echo "generator failed on seed $i"; exit 1; }
    eval "$SOL" < build/in.txt > build/out_sol.txt 2> build/err_sol.txt || { echo "solution crashed on seed $i"; cat build/in.txt; cat build/err_sol.txt; exit 1; }
    eval "$BRUTE" < build/in.txt > build/out_brute.txt || { echo "brute crashed on seed $i"; exit 1; }
    if ! diff -wq build/out_sol.txt build/out_brute.txt > /dev/null; then
        echo "WRONG ANSWER on seed $i"; echo "--- input ---"; cat build/in.txt
        echo "--- solution ---"; cat build/out_sol.txt; echo "--- brute ---"; cat build/out_brute.txt
        exit 1
    fi
    (( i % 50 == 0 )) && echo "  $i ok"
done
echo "OK: $N tests passed"
