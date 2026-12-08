/**
 * Name: XOR Basis (linear basis over GF(2))
 * Category: Math
 * Tags: xor basis, linear basis, gaussian elimination gf2, maximum xor subset, kth xor
 * Complexity: O(B) insert / query, B = number of bits (63)
 * Description: Maintains a basis of the span of inserted non-negative Longs under XOR.
 * `max(x)` = max of x XOR (any subset), `contains(x)` = representable, `kth(k)` = k-th smallest representable value
 * (0-indexed, 0 is the 0-th), `count()` = number of distinct representable values.
 * Usage:
 *   val xb = XorBasis(); xb.insert(x)
 *   xb.max(); xb.contains(x); xb.kth(k); xb.size
 */
class XorBasis(val bits: Int = 63) {
    val b = LongArray(bits)
    var size = 0
        private set
    fun insert(x0: Long): Boolean {
        var x = x0
        for (i in bits - 1 downTo 0) {
            if ((x shr i) and 1L == 0L) continue
            if (b[i] == 0L) { b[i] = x; size++; return true }
            x = x xor b[i]
        }
        return false
    }
    fun contains(x0: Long): Boolean {
        var x = x0
        for (i in bits - 1 downTo 0) if ((x shr i) and 1L == 1L) { if (b[i] == 0L) return false; x = x xor b[i] }
        return true
    }
    fun max(x0: Long = 0L): Long { var x = x0; for (i in bits - 1 downTo 0) if ((x xor b[i]) > x) x = x xor b[i]; return x }
    fun count(): Long = 1L shl size
    /** k-th smallest value in the span (0-indexed), -1 if k >= count() */
    fun kth(k: Long): Long {
        if (size < 63 && k >= count()) return -1
        // reduce basis: each pivot bit appears only in its own vector
        val r = b.copyOf()
        for (i in bits - 1 downTo 0) if (r[i] != 0L) for (j in i - 1 downTo 0) if (r[j] != 0L && (r[i] shr j) and 1L == 1L) r[i] = r[i] xor r[j]
        var res = 0L; var bit = 0
        for (i in 0 until bits) if (r[i] != 0L) { if ((k shr bit) and 1L == 1L) res = res xor r[i]; bit++ }
        return res
    }
    fun merge(o: XorBasis) { for (x in o.b) if (x != 0L) insert(x) }
}
