// =============================================================================
//  EDIT ME: random test generator (+ optional custom checker) for ./scripts/stress.sh
//  Keep tests SMALL (n <= 8 or so): the brute must be fast, and small failing cases are easy to debug.
// =============================================================================
object Gen {
    fun gen(r: java.util.Random): String = buildString {
        fun rint(lo: Int, hi: Int) = lo + r.nextInt(hi - lo + 1)     // uniform in [lo, hi]
        val t = rint(1, 3)
        appendLine(t)
        repeat(t) {
            val n = rint(1, 8)
            appendLine(n)
            appendLine(List(n) { rint(-10, 10) }.joinToString(" "))
        }
    }

    /**
     * Return true if the solution output is acceptable. Default: identical whitespace-separated tokens.
     * Override for problems with multiple valid answers (e.g. re-parse `input` and verify `sol` directly),
     * or for floating point answers (compare with an epsilon).
     */
    fun check(input: String, sol: String, brute: String): Boolean = tokens(sol) == tokens(brute)

    fun tokens(s: String): List<String> = s.split(' ', '\n', '\r', '\t').filter { it.isNotEmpty() }
}
