// Shared helpers for the brute-force test-suite.
object T {
    var rnd = java.util.Random(System.getenv("TEST_SEED")?.toLongOrNull() ?: 20261208L)
    var checks = 0L
    inline fun check(cond: Boolean, msg: () -> String) { checks++; if (!cond) throw AssertionError(msg()) }
    fun eq(got: Any?, exp: Any?, msg: String = "") = check(got == exp) { "$msg: expected <$exp> got <$got>" }
    fun eqL(got: LongArray, exp: LongArray, msg: String = "") = check(got.contentEquals(exp)) { "$msg: expected ${exp.contentToString()} got ${got.contentToString()}" }
    fun eqI(got: IntArray, exp: IntArray, msg: String = "") = check(got.contentEquals(exp)) { "$msg: expected ${exp.contentToString()} got ${got.contentToString()}" }
    /** uniform in [lo, hi] */
    fun ri(lo: Int, hi: Int): Int = lo + rnd.nextInt(hi - lo + 1)
    fun rl(lo: Long, hi: Long): Long = lo + Math.floorMod(rnd.nextLong(), hi - lo + 1)
    fun rarr(n: Int, lo: Long, hi: Long) = LongArray(n) { rl(lo, hi) }
    fun rstr(n: Int, sigma: Int) = CharArray(n) { 'a' + rnd.nextInt(sigma) }
    fun randomTree(n: Int): Pair<IntArray, IntArray> {
        val perm = IntArray(n) { it }.also { a -> for (i in n - 1 downTo 1) { val j = rnd.nextInt(i + 1); val t = a[i]; a[i] = a[j]; a[j] = t } }
        val us = IntArray(maxOf(0, n - 1)); val vs = IntArray(maxOf(0, n - 1))
        for (i in 1 until n) { us[i - 1] = perm[rnd.nextInt(i)]; vs[i - 1] = perm[i] }
        return us to vs
    }
    fun randomGraph(n: Int, m: Int, loops: Boolean = false): Pair<IntArray, IntArray> {
        val us = IntArray(m); val vs = IntArray(m)
        for (i in 0 until m) { var a: Int; var b: Int; do { a = rnd.nextInt(n); b = rnd.nextInt(n) } while (!loops && a == b && n > 1); us[i] = a; vs[i] = b }
        return us to vs
    }
    fun gcd(a: Long, b: Long): Long = if (b == 0L) Math.abs(a) else gcd(b, a % b)
    fun pw(b0: Long, e0: Long, m: Long): Long { var r = 1L % m; var b = Math.floorMod(b0, m); var e = e0; while (e > 0) { if (e and 1L == 1L) r = r * b % m; b = b * b % m; e = e shr 1 }; return r }
    /** naive connectivity labels for undirected graph with edge mask */
    fun components(n: Int, us: IntArray, vs: IntArray, edgeOk: (Int) -> Boolean = { true }, vertexOk: (Int) -> Boolean = { true }): IntArray {
        val lab = IntArray(n) { -1 }; var c = 0
        for (s in 0 until n) {
            if (lab[s] != -1 || !vertexOk(s)) continue
            val st = ArrayDeque<Int>(); st.add(s); lab[s] = c
            while (st.isNotEmpty()) {
                val u = st.removeLast()
                for (e in us.indices) if (edgeOk(e)) {
                    val a = us[e]; val b = vs[e]
                    val v = if (a == u) b else if (b == u) a else -1
                    if (v >= 0 && lab[v] == -1 && vertexOk(v)) { lab[v] = c; st.add(v) }
                }
            }
            c++
        }
        return lab
    }
    fun samePartition(a: IntArray, b: IntArray): Boolean {
        if (a.size != b.size) return false
        val m1 = HashMap<Int, Int>(); val m2 = HashMap<Int, Int>()
        for (i in a.indices) {
            if (m1.getOrPut(a[i]) { b[i] } != b[i]) return false
            if (m2.getOrPut(b[i]) { a[i] } != a[i]) return false
        }
        return true
    }
}
