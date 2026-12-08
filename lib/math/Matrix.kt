/**
 * Name: Matrix (mod) with fast exponentiation
 * Category: Math
 * Tags: matrix, matrix exponentiation, linear recurrence, fibonacci, path counting, binary exponentiation
 * Complexity: O(n³) multiply, O(n³ log k) power
 * Description: Dense matrix mod `mod` (< 2^31). Inner loop is i-k-j ordered with delayed reduction for cache speed.
 * Usage:
 *   val t = Matrix(2, 2, MOD); t[0, 0] = 1; t[0, 1] = 1; t[1, 0] = 1
 *   val fib = t.pow(n)[0, 1]
 *   val v = t.apply(longArrayOf(1, 0))      // matrix-vector product
 */
class Matrix(val n: Int, val m: Int, val mod: Long) {
    val a = Array(n) { LongArray(m) }
    operator fun get(i: Int, j: Int) = a[i][j]
    operator fun set(i: Int, j: Int, v: Long) { a[i][j] = Math.floorMod(v, mod) }
    operator fun times(o: Matrix): Matrix {
        val r = Matrix(n, o.m, mod)
        val lim = Long.MAX_VALUE - (mod - 1) * (mod - 1)
        for (i in 0 until n) {
            val ri = r.a[i]; val ai = a[i]
            for (k in 0 until m) {
                val x = ai[k]; if (x == 0L) continue
                val bk = o.a[k]
                for (j in 0 until o.m) { var s = ri[j] + x * bk[j]; if (s >= lim) s %= mod; ri[j] = s }
            }
            for (j in 0 until o.m) ri[j] %= mod
        }
        return r
    }
    fun pow(e0: Long): Matrix {
        var r = identity(n, mod); var b = this; var e = e0
        while (e > 0) { if (e and 1L == 1L) r = r * b; b = b * b; e = e shr 1 }
        return r
    }
    fun apply(v: LongArray): LongArray = LongArray(n) { i -> var s = 0L; for (j in 0 until m) s = (s + a[i][j] * v[j]) % mod; s }
    companion object {
        fun identity(n: Int, mod: Long): Matrix { val r = Matrix(n, n, mod); for (i in 0 until n) r.a[i][i] = 1 % mod; return r }
    }
}
