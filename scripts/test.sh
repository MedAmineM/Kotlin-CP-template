#!/usr/bin/env bash
# Compiles every library snippet together with the brute-force tests and runs them.
# Compiling everything in ONE unit also proves the snippets never clash when pasted into the same file.
#   ./scripts/test.sh            # all tests
#   ./scripts/test.sh Seg        # only test groups whose name contains "Seg"
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p build
echo "compiling lib + tests..."
kotlinc $(find lib test -name '*.kt' | sort) -include-runtime -d build/tests.jar 2>&1 | grep -v '^warning:' || true
echo "compiling template + every snippet together (paste-compatibility check)..."
kotlinc template/Main.kt $(find lib -name '*.kt' | sort) -d build/paste-check.jar 2>&1 | grep -v '^warning:' || true
[ -f build/paste-check.jar ] || { echo "template + lib failed to compile together"; exit 1; }
java -Xss512m -cp build/tests.jar RunnerKt "$@"
