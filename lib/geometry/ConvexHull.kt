/**
 * Name: Convex Hull (monotone chain) + diameter
 * Category: Geometry
 * Tags: convex hull, andrew monotone chain, rotating calipers, diameter, farthest pair
 * Requires: Pt
 * Complexity: O(n log n) hull, O(h) diameter
 * Description: Returns hull vertices in counter-clockwise order starting from the lowest-leftmost point, without
 * collinear points (or with them if `keepCollinear`). Degenerate inputs: 1 point -> [p], all collinear -> 2 endpoints.
 * `diameter2(hull)` = squared distance of the farthest pair (rotating calipers).
 * Usage:
 *   val h = ConvexHull.hull(points)            // List<Pt>
 *   ConvexHull.diameter2(h)
 */
object ConvexHull {
    fun hull(pts0: List<Pt>, keepCollinear: Boolean = false): List<Pt> {
        val pts = pts0.distinct().sorted()
        if (pts.size <= 2) return pts
        val n = pts.size
        val h = arrayOfNulls<Pt>(2 * n); var k = 0
        fun bad(c: Long) = if (keepCollinear) c < 0 else c <= 0
        for (p in pts) { while (k >= 2 && bad(Pt.cross(h[k - 2]!!, h[k - 1]!!, p))) k--; h[k++] = p }
        val lower = k + 1
        for (i in n - 2 downTo 0) { val p = pts[i]; while (k >= lower && bad(Pt.cross(h[k - 2]!!, h[k - 1]!!, p))) k--; h[k++] = p }
        val res = ArrayList<Pt>(k - 1)
        for (i in 0 until k - 1) res.add(h[i]!!)
        if (keepCollinear && res.size == 2 * n - 2) {
            // all points collinear: chain went out and back; keep one direction
            return pts
        }
        return res
    }
    fun diameter2(h: List<Pt>): Long {
        val n = h.size
        if (n == 1) return 0
        if (n == 2) return (h[0] - h[1]).norm2()
        var best = 0L; var j = 1
        for (i in 0 until n) {
            val ni = (i + 1) % n
            while (true) {
                val nj = (j + 1) % n
                if (((h[ni] - h[i]) cross (h[nj] - h[j])) > 0) j = nj else break
            }
            best = maxOf(best, (h[i] - h[j]).norm2(), (h[ni] - h[j]).norm2())
        }
        return best
    }
}
