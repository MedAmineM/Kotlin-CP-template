/**
 * Name: Closest Pair of Points
 * Category: Geometry
 * Tags: closest pair, nearest points, divide and conquer
 * Complexity: O(n log n)
 * Description: Minimum squared Euclidean distance among n >= 2 integer points (|coord| <= ~1e9 to avoid overflow).
 * Classic divide & conquer with merge-by-y. Returns longArrayOf(dist2, i, j) with original indices, i < j.
 * Usage:
 *   val (d2, i, j) = ClosestPair.find(xs, ys)
 */
object ClosestPair {
    fun find(xs: LongArray, ys: LongArray): LongArray {
        val n = xs.size
        val p = (0 until n).sortedWith(compareBy({ xs[it] }, { ys[it] })).toIntArray()
        val tmp = IntArray(n); val strip = IntArray(n)
        var best = Long.MAX_VALUE; var bi = -1; var bj = -1
        fun upd(a: Int, b: Int) {
            val dx = xs[a] - xs[b]; val dy = ys[a] - ys[b]; val d = dx * dx + dy * dy
            if (d < best) { best = d; bi = a; bj = b }
        }
        fun rec(l: Int, r: Int) {
            if (r - l <= 3) {
                for (i in l until r) for (j in i + 1 until r) upd(p[i], p[j])
                for (i in l + 1 until r) { val x = p[i]; var j = i - 1; while (j >= l && ys[p[j]] > ys[x]) { p[j + 1] = p[j]; j-- }; p[j + 1] = x }
                return
            }
            val m = (l + r) ushr 1
            val midx = xs[p[m]]
            rec(l, m); rec(m, r)
            var i = l; var j = m; var k = l
            while (i < m || j < r) { if (j >= r || (i < m && ys[p[i]] <= ys[p[j]])) tmp[k++] = p[i++] else tmp[k++] = p[j++] }
            System.arraycopy(tmp, l, p, l, r - l)
            var sc = 0
            for (t in l until r) {
                val a = p[t]; val dx = xs[a] - midx
                if (dx * dx < best) {
                    var u = sc - 1
                    while (u >= 0) { val dy = ys[a] - ys[strip[u]]; if (dy * dy >= best) break; upd(a, strip[u]); u-- }
                    strip[sc++] = a
                }
            }
        }
        rec(0, n)
        return longArrayOf(best, minOf(bi, bj).toLong(), maxOf(bi, bj).toLong())
    }
}
