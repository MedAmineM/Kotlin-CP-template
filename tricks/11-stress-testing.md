---
title: Stress testing workflow
tags: stress test, brute force, generator, checker, wrong answer, debugging, random tests
---
When a solution gets WA and you can't see why, compare it against a brute force on thousands of tiny random tests.
The repo ships an **in-process** stress tester: your solution and the brute run inside one JVM, so there is no
~0.3 s process start-up per test (≈20 000 tests in a few seconds).

1. Write the solution in `Main.kt` as usual (the template's `run()` reads the whole input).
2. Write the brute in `stress/Brute.kt` → `object Brute { fun run() { ... } }`. It shares the template's `int()`,
   `ints(n)`, `out.println`, so you usually copy the input parsing and replace the clever part with loops.
3. Edit the generator in `stress/Gen.kt` (keep n ≤ 8: small cases are readable). Override `check` if several
   answers are valid or the output is floating point.
4. Run it:

```bash
./scripts/stress.sh Main.kt                 # 10 000 tests, random seed
./scripts/stress.sh Main.kt 50000 1234 500  # iterations, seed, per-test timeout (ms)
```

On the first mismatch it prints the input and both outputs and saves the input to `build/fail.txt`. Crashes
(exceptions) and infinite loops (timeout) are reported the same way.

**Black-box mode** (any language, e.g. a C++ brute or a Python generator):

```bash
./scripts/stress-bb.sh "python3 gen.py" "java -jar build/Main.jar" "./brute" 500
```

**Library self-test:** `./scripts/test.sh` checks every snippet in `lib/` against brute force (≈3.4 million
assertions) and compiles all snippets + the template as one file to prove they can be pasted together.
