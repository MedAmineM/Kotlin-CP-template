#!/usr/bin/env bash
# In-process stress test of a template-based solution against stress/Brute.kt on inputs from stress/Gen.kt.
#   ./scripts/stress.sh Main.kt [iterations=10000] [seed=random] [timeoutMs=2000]
#   BRUTE=path/Brute.kt GEN=path/Gen.kt ./scripts/stress.sh Main.kt      # use other brute / generator files
set -euo pipefail
cd "$(dirname "$0")/.."
SOL="${1:?usage: stress.sh Main.kt [iterations] [seed] [timeoutMs]}"
shift
BRUTE="${BRUTE:-stress/Brute.kt}"
GEN="${GEN:-stress/Gen.kt}"
mkdir -p build
echo "compiling $SOL + $BRUTE + $GEN ..."
kotlinc "$SOL" "$BRUTE" "$GEN" stress/Stress.kt -include-runtime -d build/stress.jar 2>&1 | grep -v '^warning:' || true
java -Xss512m -cp build/stress.jar Stress "$@"
