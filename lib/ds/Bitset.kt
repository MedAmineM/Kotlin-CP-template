/**
 * Name: Bitset with shifts
 * Category: Data Structures
 * Tags: bitset, knapsack, subset sum, shift, word parallelism, /64
 * Complexity: O(n / 64) per bulk operation
 * Description: Fixed-size bitset backed by a LongArray. Unlike java.util.BitSet it has shifts, so the classic
 * subset-sum / knapsack trick works: `dp.orShl(w)` means dp |= dp << w. Bits beyond n are always kept 0.
 * Usage:
 *   val dp = Bitset(S + 1); dp.set(0)
 *   for (w in ws) dp.orShl(w)
 *   dp[S]; dp.count(); dp.nextSetBit(i)
 */
class Bitset(val n: Int) {
    val w = LongArray((n + 63) ushr 6)
    operator fun get(i: Int): Boolean = (w[i ushr 6] ushr (i and 63)) and 1L == 1L
    fun set(i: Int) { w[i ushr 6] = w[i ushr 6] or (1L shl (i and 63)) }
    fun clear(i: Int) { w[i ushr 6] = w[i ushr 6] and (1L shl (i and 63)).inv() }
    operator fun set(i: Int, b: Boolean) { if (b) set(i) else clear(i) }
    fun flip(i: Int) { w[i ushr 6] = w[i ushr 6] xor (1L shl (i and 63)) }
    private fun trim() { val r = n and 63; if (r != 0 && w.isNotEmpty()) w[w.size - 1] = w[w.size - 1] and ((1L shl r) - 1) }
    fun count(): Int { var c = 0; for (x in w) c += java.lang.Long.bitCount(x); return c }
    fun or(o: Bitset) { for (i in w.indices) w[i] = w[i] or o.w[i] }
    fun and(o: Bitset) { for (i in w.indices) w[i] = w[i] and o.w[i] }
    fun xor(o: Bitset) { for (i in w.indices) w[i] = w[i] xor o.w[i] }
    fun copy(): Bitset { val b = Bitset(n); System.arraycopy(w, 0, b.w, 0, w.size); return b }
    /** this |= this << s */
    fun orShl(s: Int) {
        if (s <= 0) { if (s < 0) orShr(-s); return }
        val ws = s ushr 6; val bs = s and 63
        for (i in w.size - 1 downTo ws) {
            var x = w[i - ws] shl bs
            if (bs != 0 && i - ws - 1 >= 0) x = x or (w[i - ws - 1] ushr (64 - bs))
            w[i] = w[i] or x
        }
        trim()
    }
    /** this |= this >> s */
    fun orShr(s: Int) {
        if (s <= 0) { if (s < 0) orShl(-s); return }
        val ws = s ushr 6; val bs = s and 63
        for (i in 0 until w.size - ws) {
            var x = w[i + ws] ushr bs
            if (bs != 0 && i + ws + 1 < w.size) x = x or (w[i + ws + 1] shl (64 - bs))
            w[i] = w[i] or x
        }
    }
    /** new bitset equal to this << s (bits shifted past n are dropped) */
    fun shl(s: Int): Bitset {
        val b = Bitset(n); val ws = s ushr 6; val bs = s and 63
        for (i in w.size - 1 downTo ws) {
            var x = w[i - ws] shl bs
            if (bs != 0 && i - ws - 1 >= 0) x = x or (w[i - ws - 1] ushr (64 - bs))
            b.w[i] = x
        }
        b.trim(); return b
    }
    fun shr(s: Int): Bitset {
        val b = Bitset(n); val ws = s ushr 6; val bs = s and 63
        for (i in 0 until w.size - ws) {
            var x = w[i + ws] ushr bs
            if (bs != 0 && i + ws + 1 < w.size) x = x or (w[i + ws + 1] shl (64 - bs))
            b.w[i] = x
        }
        return b
    }
    /** first set bit >= i, or -1 */
    fun nextSetBit(i: Int): Int {
        if (i >= n) return -1
        var wi = i ushr 6
        var x = w[wi] and (-1L shl (i and 63))
        while (true) {
            if (x != 0L) return (wi shl 6) + java.lang.Long.numberOfTrailingZeros(x)
            if (++wi == w.size) return -1
            x = w[wi]
        }
    }
}
