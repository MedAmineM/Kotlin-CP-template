/**
 * Name: Gaussian Elimination (mod p, doubles, determinant, inverse)
 * Category: Math
 * Tags: gauss, linear system, determinant, matrix inverse, rank, linear algebra, gauss jordan
 * Complexity: O(n² m)
 * Description: `solveMod(a, b, p)` solves A·x = b over Z_p (p prime): returns one solution (free variables = 0)
 * or null. `rankMod`, `detMod`, `inverseMod` (null if singular). `solveDouble` uses partial pivoting with eps 1e-9.
 * Inputs are not modified. For GF(2) systems use XorBasis or Bitset rows.
 * Usage:
 *   val x = Gauss.solveMod(a, b, MOD) ?: return println(-1)
 *   Gauss.detMod(a, MOD); Gauss.inverseMod(a, MOD); Gauss.solveDouble(ad, bd)
 */
object Gauss {
    private fun pw(b0: Long, e0: Long, m: Long): Long { var r = 1L; var b = b0 % m; var e = e0; while (e > 0) { if (e and 1L == 1L) r = r * b % m; b = b * b % m; e = e shr 1 }; return r }
    /** Reduces matrix in place to RREF over Z_p; returns pivot column of each pivot row. */
    private fun rref(mat: Array<LongArray>, cols: Int, p: Long): IntArray {
        val n = mat.size; val piv = IntArray(n) { -1 }
        var row = 0
        for (c in 0 until cols) {
            if (row == n) break
            var sel = -1
            for (i in row until n) if (mat[i][c] != 0L) { sel = i; break }
            if (sel == -1) continue
            val t = mat[sel]; mat[sel] = mat[row]; mat[row] = t
            val iv = pw(mat[row][c], p - 2, p)
            val r = mat[row]
            for (j in r.indices) r[j] = r[j] * iv % p
            for (i in 0 until n) if (i != row && mat[i][c] != 0L) {
                val f = mat[i][c]; val ri = mat[i]
                for (j in r.indices) ri[j] = Math.floorMod(ri[j] - f * r[j], p)
            }
            piv[row] = c; row++
        }
        return piv
    }
    fun solveMod(a: Array<LongArray>, b: LongArray, p: Long): LongArray? {
        val n = a.size; val m = if (n == 0) 0 else a[0].size
        val mat = Array(n) { i -> LongArray(m + 1) { j -> Math.floorMod(if (j < m) a[i][j] else b[i], p) } }
        val piv = rref(mat, m, p)
        for (i in 0 until n) if (piv[i] == -1 && mat[i][m] != 0L) return null
        val x = LongArray(m)
        for (i in 0 until n) if (piv[i] != -1) x[piv[i]] = mat[i][m]
        return x
    }
    fun rankMod(a: Array<LongArray>, p: Long): Int {
        if (a.isEmpty()) return 0
        val mat = Array(a.size) { i -> LongArray(a[i].size) { j -> Math.floorMod(a[i][j], p) } }
        return rref(mat, mat[0].size, p).count { it != -1 }
    }
    fun detMod(a: Array<LongArray>, p: Long): Long {
        val n = a.size
        val mat = Array(n) { i -> LongArray(n) { j -> Math.floorMod(a[i][j], p) } }
        var det = 1L
        for (c in 0 until n) {
            var sel = -1
            for (i in c until n) if (mat[i][c] != 0L) { sel = i; break }
            if (sel == -1) return 0
            if (sel != c) { val t = mat[sel]; mat[sel] = mat[c]; mat[c] = t; det = (p - det) % p }
            det = det * mat[c][c] % p
            val iv = pw(mat[c][c], p - 2, p)
            for (i in c + 1 until n) if (mat[i][c] != 0L) {
                val f = mat[i][c] * iv % p
                for (j in c until n) mat[i][j] = Math.floorMod(mat[i][j] - f * mat[c][j], p)
            }
        }
        return det
    }
    fun inverseMod(a: Array<LongArray>, p: Long): Array<LongArray>? {
        val n = a.size
        val mat = Array(n) { i -> LongArray(2 * n) { j -> if (j < n) Math.floorMod(a[i][j], p) else if (j - n == i) 1L else 0L } }
        val piv = rref(mat, n, p)
        for (i in 0 until n) if (piv[i] != i) return null
        return Array(n) { i -> mat[i].copyOfRange(n, 2 * n) }
    }
    /** null if no solution; one solution (free vars = 0) otherwise */
    fun solveDouble(a: Array<DoubleArray>, b: DoubleArray, eps: Double = 1e-9): DoubleArray? {
        val n = a.size; val m = if (n == 0) 0 else a[0].size
        val mat = Array(n) { i -> DoubleArray(m + 1) { j -> if (j < m) a[i][j] else b[i] } }
        val piv = IntArray(n) { -1 }
        var row = 0
        for (c in 0 until m) {
            if (row == n) break
            var sel = row
            for (i in row until n) if (Math.abs(mat[i][c]) > Math.abs(mat[sel][c])) sel = i
            if (Math.abs(mat[sel][c]) < eps) continue
            val t = mat[sel]; mat[sel] = mat[row]; mat[row] = t
            val r = mat[row]; val d = r[c]
            for (j in c..m) r[j] /= d
            for (i in 0 until n) if (i != row) {
                val f = mat[i][c]
                if (f != 0.0) { val ri = mat[i]; for (j in c..m) ri[j] -= f * r[j] }
            }
            piv[row] = c; row++
        }
        for (i in row until n) if (Math.abs(mat[i][m]) > eps) return null
        val x = DoubleArray(m)
        for (i in 0 until row) x[piv[i]] = mat[i][m]
        return x
    }
}
