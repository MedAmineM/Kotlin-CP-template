/**
 * Name: Polygon utilities
 * Category: Geometry
 * Tags: polygon area, shoelace, point in polygon, point in convex polygon, pick's theorem, lattice points
 * Requires: Pt
 * Complexity: area / pointInPolygon O(n), pointInConvex O(log n)
 * Description: `area2` = twice the signed area (positive if counter-clockwise). `pointInPolygon` returns
 * 1 inside, 0 on the boundary, -1 outside (any simple polygon). `pointInConvex` expects a CCW convex polygon
 * without collinear points (e.g. ConvexHull output). `boundaryPoints` / `interiorPoints` via Pick's theorem.
 * Usage:
 *   Polygon.area2(poly); Polygon.pointInPolygon(poly, p); Polygon.pointInConvex(hull, p)
 */
object Polygon {
    fun area2(p: List<Pt>): Long { var s = 0L; for (i in p.indices) s += p[i] cross p[(i + 1) % p.size]; return s }
    fun onSegment(a: Pt, b: Pt, p: Pt): Boolean =
        Pt.cross(a, b, p) == 0L && minOf(a.x, b.x) <= p.x && p.x <= maxOf(a.x, b.x) && minOf(a.y, b.y) <= p.y && p.y <= maxOf(a.y, b.y)
    fun pointInPolygon(poly: List<Pt>, p: Pt): Int {
        val n = poly.size; var inside = false
        for (i in 0 until n) {
            val a = poly[i]; val b = poly[(i + 1) % n]
            if (onSegment(a, b, p)) return 0
            // ray to +x: count edges crossing the horizontal line through p (half-open rule on y)
            if ((a.y > p.y) != (b.y > p.y)) {
                val c = Pt.cross(a, b, p)
                if ((c > 0) == (b.y > a.y)) inside = !inside
            }
        }
        return if (inside) 1 else -1
    }
    fun pointInConvex(poly: List<Pt>, p: Pt): Int {
        val n = poly.size
        if (n == 1) return if (poly[0] == p) 0 else -1
        if (n == 2) return if (onSegment(poly[0], poly[1], p)) 0 else -1
        val o = poly[0]
        if (Pt.cross(o, poly[1], p) < 0 || Pt.cross(o, poly[n - 1], p) > 0) return -1
        var lo = 1; var hi = n - 1
        while (hi - lo > 1) { val m = (lo + hi) / 2; if (Pt.cross(o, poly[m], p) >= 0) lo = m else hi = m }
        val c = Pt.cross(poly[lo], poly[hi], p)
        if (c < 0) return -1
        if (c == 0L) return 0
        if (lo == 1 && Pt.cross(o, poly[1], p) == 0L) return 0
        if (hi == n - 1 && Pt.cross(o, poly[n - 1], p) == 0L) return 0
        return 1
    }
    private fun gcd(a: Long, b: Long): Long = if (b == 0L) Math.abs(a) else gcd(b, a % b)
    fun boundaryPoints(p: List<Pt>): Long { var s = 0L; for (i in p.indices) { val d = p[(i + 1) % p.size] - p[i]; s += gcd(Math.abs(d.x), Math.abs(d.y)) }; return s }
    /** Pick: A = I + B/2 - 1 */
    fun interiorPoints(p: List<Pt>): Long = (Math.abs(area2(p)) - boundaryPoints(p) + 2) / 2
}
