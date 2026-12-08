/**
 * Name: DP Optimizations (Divide & Conquer, Knuth)
 * Category: Misc
 * Tags: divide and conquer optimization, knuth optimization, monotone opt, quadrangle inequality, partition dp
 * Complexity: D&C: O(n log n) evaluations per layer; Knuth: O(n²)
 * Description: `DnC.layer(n, f)` computes res[i] = min_{0 <= k <= i} f(k, i) assuming opt(i) is non-decreasing in i.
 * f usually reads the previous layer, e.g. f(k, i) = prev[k] + cost(k + 1, i) (use Long.MAX_VALUE / 4 for invalid).
 * `Knuth.solve(n, w)`: dp[l][r] = min_{l<k<r} dp[l][k] + dp[k][r] + w(l, r) over boundaries 0..n, dp[i][i+1] = 0
 * (merge stones / optimal BST style), valid when w satisfies the quadrangle inequality.
 * Cost lambdas are `fun interface`s with primitive signatures (no boxing).
 * Usage:
 *   var dp = LongArray(n) { cost(0, it) }
 *   repeat(groups - 1) { val p = dp; dp = DnC.layer(n) { k, i -> if (k == 0) INF else p[k - 1] + cost(k, i) } }
 *   Knuth.solve(n) { l, r -> pre[r] - pre[l] }
 */
object DnC {
    fun interface F { fun f(k: Int, i: Int): Long }
    fun layer(n: Int, f: F): LongArray {
        val res = LongArray(n)
        fun rec(lo: Int, hi: Int, ol: Int, oh: Int) {    // recursion depth is O(log n)
            if (lo > hi) return
            val mid = (lo + hi) ushr 1
            var best = Long.MAX_VALUE; var bk = ol
            for (k in ol..minOf(mid, oh)) { val v = f.f(k, mid); if (v < best) { best = v; bk = k } }
            res[mid] = best
            rec(lo, mid - 1, ol, bk); rec(mid + 1, hi, bk, oh)
        }
        rec(0, n - 1, 0, n - 1)
        return res
    }
}

object Knuth {
    fun interface W { fun w(l: Int, r: Int): Long }
    /** boundaries 0..n; returns dp[0][n] */
    fun solve(n: Int, w: W): Long {
        val dp = Array(n + 1) { LongArray(n + 1) }
        val opt = Array(n + 1) { IntArray(n + 1) }
        for (i in 0 until n) opt[i][i + 1] = i + 1
        for (len in 2..n) for (l in 0..n - len) {
            val r = l + len
            var best = Long.MAX_VALUE; var bk = l + 1
            val wl = w.w(l, r)
            for (k in maxOf(l + 1, opt[l][r - 1])..minOf(r - 1, opt[l + 1][r])) {
                val v = dp[l][k] + dp[k][r] + wl
                if (v < best) { best = v; bk = k }
            }
            dp[l][r] = best; opt[l][r] = bk
        }
        return dp[0][n]
    }
}
