/**
 * Name: Minimum Enclosing Circle (Welzl)
 * Category: Geometry
 * Tags: minimum enclosing circle, smallest circle, welzl, randomized incremental
 * Requires: PtD
 * Complexity: O(n) expected (input is shuffled)
 * Description: Smallest circle containing all points. Returns (center, radius).
 * Usage:
 *   val (c, r) = MinEnclosingCircle.find(points)   // List<PtD>
 */
object MinEnclosingCircle {
    private fun circ2(a: PtD, b: PtD): Pair<PtD, Double> { val c = (a + b) / 2.0; return c to (a - c).len() }
    private fun circ3(a: PtD, b: PtD, c: PtD): Pair<PtD, Double> {
        val bx = b.x - a.x; val by = b.y - a.y; val cx = c.x - a.x; val cy = c.y - a.y
        val d = 2 * (bx * cy - by * cx)
        if (Math.abs(d) < 1e-12) {   // collinear: use farthest pair
            val c1 = circ2(a, b); val c2 = circ2(a, c); val c3 = circ2(b, c)
            return listOf(c1, c2, c3).maxByOrNull { it.second }!!
        }
        val ux = (cy * (bx * bx + by * by) - by * (cx * cx + cy * cy)) / d
        val uy = (bx * (cx * cx + cy * cy) - cx * (bx * bx + by * by)) / d
        val center = PtD(a.x + ux, a.y + uy)
        return center to Math.hypot(ux, uy)
    }
    fun find(pts0: List<PtD>): Pair<PtD, Double> {
        val p = pts0.shuffled(java.util.Random(System.nanoTime()))
        val eps = 1e-9
        var c = p[0]; var r = 0.0
        for (i in p.indices) {
            if ((p[i] - c).len() <= r + eps) continue
            c = p[i]; r = 0.0
            for (j in 0 until i) {
                if ((p[j] - c).len() <= r + eps) continue
                val t = circ2(p[i], p[j]); c = t.first; r = t.second
                for (k in 0 until j) {
                    if ((p[k] - c).len() <= r + eps) continue
                    val u = circ3(p[i], p[j], p[k]); c = u.first; r = u.second
                }
            }
        }
        return c to r
    }
}
