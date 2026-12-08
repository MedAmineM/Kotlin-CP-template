/**
 * Name: Coordinate Compression
 * Category: Misc
 * Tags: coordinate compression, discretization, rank, unique, sort unique
 * Complexity: O(n log n) build, O(log n) per lookup
 * Description: Sorted distinct values `vs`; `id(x)` = index of x in vs (x must be present), `lower(x)` = number of
 * distinct values < x. Shuffles before sorting (anti-quicksort).
 * Usage:
 *   val cp = Compress(longArray)   // or Compress(intArray)
 *   val c = IntArray(n) { cp.id(a[it]) }; cp.size; cp.vs[c]
 */
class Compress(values: LongArray) {
    constructor(values: IntArray) : this(LongArray(values.size) { values[it].toLong() })
    val vs: LongArray
    init {
        val t = values.copyOf(); t.shuffle(); t.sort()
        var u = 0
        for (i in t.indices) if (i == 0 || t[i] != t[i - 1]) t[u++] = t[i]
        vs = t.copyOf(u)
    }
    val size get() = vs.size
    fun id(x: Long): Int = java.util.Arrays.binarySearch(vs, x)
    fun id(x: Int): Int = id(x.toLong())
    /** number of distinct values < x */
    fun lower(x: Long): Int { var l = 0; var r = vs.size; while (l < r) { val m = (l + r) ushr 1; if (vs[m] < x) l = m + 1 else r = m }; return l }
    operator fun get(i: Int) = vs[i]
}
