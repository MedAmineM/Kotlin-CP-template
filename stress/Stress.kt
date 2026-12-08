// =============================================================================
//  In-process stress tester (no need to edit this file).
//  Runs your template-based solution (its run() function) and Brute.run() on the SAME random input thousands of
//  times inside one JVM — no process start-up per test, so ~10-100x faster than a shell loop.
//
//    ./scripts/stress.sh Main.kt                 # uses stress/Brute.kt and stress/Gen.kt
//    ./scripts/stress.sh Main.kt 50000 1234      # iterations, seed
//
//  On a mismatch / crash / timeout it prints the input and both outputs and saves the input to build/fail.txt
//  (rerun it with: java -jar ... < build/fail.txt, or paste into your IDE).
// =============================================================================
object Stress {
    private fun capture(input: String, body: () -> Unit): String {
        val bos = java.io.ByteArrayOutputStream()
        inp = FastReader(input.byteInputStream())
        out = FastWriter(bos)
        body()
        out.flush()
        return bos.toString()
    }

    private class Outcome(val output: String?, val error: Throwable?, val timedOut: Boolean)

    private fun runGuarded(input: String, timeoutMs: Long, body: () -> Unit): Outcome {
        var res: String? = null; var err: Throwable? = null
        val th = Thread(null, { try { res = capture(input, body) } catch (e: Throwable) { err = e } }, "stress", 1L shl 28)
        th.isDaemon = true
        th.start(); th.join(timeoutMs)
        return if (th.isAlive) Outcome(null, null, true) else Outcome(res, err, false)
    }

    private fun fail(kind: String, iter: Int, seed: Long, input: String, sol: String?, brute: String?): Nothing {
        val f = java.io.File("build/fail.txt"); f.parentFile?.mkdirs(); f.writeText(input)
        System.err.println("\n========== $kind on test #$iter (seed $seed) ==========")
        System.err.println("---- input ----"); System.err.print(input.let { if (it.endsWith("\n")) it else it + "\n" })
        if (sol != null) { System.err.println("---- solution ----"); System.err.print(sol.let { if (it.endsWith("\n")) it else it + "\n" }) }
        if (brute != null) { System.err.println("---- brute ----"); System.err.print(brute.let { if (it.endsWith("\n")) it else it + "\n" }) }
        System.err.println("(input saved to build/fail.txt)")
        kotlin.system.exitProcess(1)
    }

    @JvmStatic fun main(args: Array<String>) {
        val iters = args.getOrNull(0)?.toIntOrNull() ?: 10_000
        val seed0 = args.getOrNull(1)?.toLongOrNull() ?: (System.nanoTime() % 1_000_000_000L)
        val timeoutMs = args.getOrNull(2)?.toLongOrNull() ?: 2_000L
        println("stress: $iters tests, seed $seed0, timeout ${timeoutMs}ms")
        val t0 = System.nanoTime()
        for (it in 1..iters) {
            val seed = seed0 + it
            val input = Gen.gen(java.util.Random(seed))
            val a = runGuarded(input, timeoutMs) { run() }
            if (a.timedOut) fail("TIMEOUT (> ${timeoutMs}ms) in solution", it, seed, input, null, null)
            if (a.error != null) { a.error.printStackTrace(); fail("CRASH in solution: ${a.error}", it, seed, input, null, null) }
            val b = runGuarded(input, timeoutMs * 10) { Brute.run() }
            if (b.timedOut) fail("TIMEOUT in brute (make tests smaller)", it, seed, input, a.output, null)
            if (b.error != null) { b.error.printStackTrace(); fail("CRASH in brute: ${b.error}", it, seed, input, a.output, null) }
            if (!Gen.check(input, a.output!!, b.output!!)) fail("WRONG ANSWER", it, seed, input, a.output, b.output)
            if (it % 1000 == 0) println("  $it ok  (${(System.nanoTime() - t0) / 1_000_000} ms)")
        }
        println("OK: all $iters tests passed in ${(System.nanoTime() - t0) / 1_000_000} ms")
        kotlin.system.exitProcess(0)
    }
}
