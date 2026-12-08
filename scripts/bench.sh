#!/usr/bin/env bash
# Times the heavier snippets on Codeforces-sized inputs (after a JIT warm-up run).
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p build
kotlinc $(find lib -name '*.kt' | sort) test/Bench.kt -include-runtime -d build/bench.jar 2>&1 | grep -v '^warning:' || true
java -Xss512m -Xmx1g -cp build/bench.jar Bench
