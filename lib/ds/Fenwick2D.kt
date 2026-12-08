/**
 * Name: Fenwick Tree 2D
 * Category: Data Structures
 * Tags: bit, 2d, rectangle sum, matrix
 * Complexity: O(log n · log m) per operation, O(n·m) memory
 * Description: Point add, rectangle sum on an n×m grid. Rectangles are half-open: rows [r1, r2), cols [c1, c2).
 * For sparse/large coordinates use offline compression or a wavelet matrix instead.
 * Usage:
 *   val f = Fenwick2D(n, m); f.add(i, j, v); f.sum(r1, c1, r2, c2)
 */
class Fenwick2D(val n: Int, val m: Int) {
    private val t = LongArray((n + 1) * (m + 1))
    fun add(i: Int, j: Int, v: Long) {
        var x = i + 1
        while (x <= n) { var y = j + 1; while (y <= m) { t[x * (m + 1) + y] += v; y += y and -y }; x += x and -x }
    }
    /** sum over rows [0, r), cols [0, c) */
    fun sum(r: Int, c: Int): Long {
        var s = 0L; var x = r
        while (x > 0) { var y = c; while (y > 0) { s += t[x * (m + 1) + y]; y -= y and -y }; x -= x and -x }
        return s
    }
    fun sum(r1: Int, c1: Int, r2: Int, c2: Int): Long = sum(r2, c2) - sum(r1, c2) - sum(r2, c1) + sum(r1, c1)
}
