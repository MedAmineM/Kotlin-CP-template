/**
 * Name: Points & Vectors (Long and Double)
 * Category: Geometry
 * Tags: point, vector, cross product, dot product, orientation, ccw, angle sort, polar sort
 * Complexity: O(1) per op; angle sort O(n log n)
 * Description: `Pt` = exact integer point (use whenever coordinates are integers — no epsilon headaches),
 * `PtD` = floating point. `cross(a, b, c)` > 0 iff a -> b -> c turns left (counter-clockwise).
 * `Pt.angleCmp` sorts vectors by polar angle in [0, 2π) exactly (half-plane split + cross product).
 * Usage:
 *   val a = Pt(1, 2); val b = Pt(3, 4)
 *   a + b; a - b; a * 3; a cross b; a dot b; a.norm2(); Pt.cross(o, a, b); Pt.orient(o, a, b)
 *   pts.sortWith(Pt.angleCmp)
 *   val d = PtD(1.0, 2.0); d.len(); d.rot(theta); d.unit()
 */
data class Pt(val x: Long, val y: Long) : Comparable<Pt> {
    operator fun plus(o: Pt) = Pt(x + o.x, y + o.y)
    operator fun minus(o: Pt) = Pt(x - o.x, y - o.y)
    operator fun times(k: Long) = Pt(x * k, y * k)
    operator fun unaryMinus() = Pt(-x, -y)
    infix fun cross(o: Pt): Long = x * o.y - y * o.x
    infix fun dot(o: Pt): Long = x * o.x + y * o.y
    fun norm2(): Long = x * x + y * y
    fun len(): Double = Math.hypot(x.toDouble(), y.toDouble())
    fun perp() = Pt(-y, x)
    /** upper half-plane (angle in [0, π)) */
    fun half(): Int = if (y > 0 || (y == 0L && x > 0)) 0 else 1
    override fun compareTo(other: Pt): Int = if (x != other.x) x.compareTo(other.x) else y.compareTo(other.y)
    companion object {
        fun cross(o: Pt, a: Pt, b: Pt): Long = (a.x - o.x) * (b.y - o.y) - (a.y - o.y) * (b.x - o.x)
        /** 1 = counter-clockwise, -1 = clockwise, 0 = collinear */
        fun orient(o: Pt, a: Pt, b: Pt): Int = java.lang.Long.signum(cross(o, a, b))
        val angleCmp = Comparator<Pt> { a, b -> if (a.half() != b.half()) a.half() - b.half() else -java.lang.Long.signum(a cross b) }
    }
}

data class PtD(val x: Double, val y: Double) {
    operator fun plus(o: PtD) = PtD(x + o.x, y + o.y)
    operator fun minus(o: PtD) = PtD(x - o.x, y - o.y)
    operator fun times(k: Double) = PtD(x * k, y * k)
    operator fun div(k: Double) = PtD(x / k, y / k)
    infix fun cross(o: PtD): Double = x * o.y - y * o.x
    infix fun dot(o: PtD): Double = x * o.x + y * o.y
    fun len(): Double = Math.hypot(x, y)
    fun unit(): PtD = this / len()
    fun perp() = PtD(-y, x)
    fun rot(a: Double) = PtD(x * Math.cos(a) - y * Math.sin(a), x * Math.sin(a) + y * Math.cos(a))
    fun angle(): Double = Math.atan2(y, x)
    companion object {
        const val EPS = 1e-9
        fun cross(o: PtD, a: PtD, b: PtD): Double = (a - o) cross (b - o)
        /** intersection of lines (p, p + d1) and (q, q + d2); null if parallel */
        fun lineIntersection(p: PtD, d1: PtD, q: PtD, d2: PtD): PtD? {
            val c = d1 cross d2
            if (Math.abs(c) < EPS) return null
            return p + d1 * ((q - p) cross d2 / c)
        }
        /** distance from point p to segment [a, b] */
        fun distToSegment(p: PtD, a: PtD, b: PtD): Double {
            val ab = b - a; val l2 = ab dot ab
            if (l2 < EPS * EPS) return (p - a).len()
            val t = maxOf(0.0, minOf(1.0, ((p - a) dot ab) / l2))
            return (p - (a + ab * t)).len()
        }
    }
}
