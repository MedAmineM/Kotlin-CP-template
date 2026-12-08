/**
 * Name: Segment Intersection
 * Category: Geometry
 * Tags: segment intersection, line intersection, collinear, orientation test
 * Requires: Pt, PtD
 * Complexity: O(1)
 * Description: `intersects(a, b, c, d)`: do closed segments [a, b] and [c, d] share a point (exact, integers).
 * `intersection(...)`: one intersection point as PtD (null if none; for overlapping collinear segments returns
 * an endpoint of the overlap).
 * Usage:
 *   Segments.intersects(a, b, c, d); Segments.intersection(a, b, c, d)
 */
object Segments {
    private fun onSeg(a: Pt, b: Pt, p: Pt) =
        minOf(a.x, b.x) <= p.x && p.x <= maxOf(a.x, b.x) && minOf(a.y, b.y) <= p.y && p.y <= maxOf(a.y, b.y)
    fun intersects(a: Pt, b: Pt, c: Pt, d: Pt): Boolean {
        val d1 = Pt.orient(a, b, c); val d2 = Pt.orient(a, b, d)
        val d3 = Pt.orient(c, d, a); val d4 = Pt.orient(c, d, b)
        if (d1 * d2 < 0 && d3 * d4 < 0) return true
        if (d1 == 0 && onSeg(a, b, c)) return true
        if (d2 == 0 && onSeg(a, b, d)) return true
        if (d3 == 0 && onSeg(c, d, a)) return true
        if (d4 == 0 && onSeg(c, d, b)) return true
        return false
    }
    fun intersection(a: Pt, b: Pt, c: Pt, d: Pt): PtD? {
        if (!intersects(a, b, c, d)) return null
        val den = (b - a) cross (d - c)
        if (den == 0L) {   // collinear overlap: return an endpoint lying on the other segment
            for (p in listOf(a, b)) if (onSeg(c, d, p)) return PtD(p.x.toDouble(), p.y.toDouble())
            for (p in listOf(c, d)) if (onSeg(a, b, p)) return PtD(p.x.toDouble(), p.y.toDouble())
            return null
        }
        val t = ((c - a) cross (d - c)).toDouble() / den
        return PtD(a.x + t * (b.x - a.x), a.y + t * (b.y - a.y))
    }
}
