/**
 * Name: Lazy Segment Tree — range add / assign, range sum / min / max
 * Category: Data Structures
 * Tags: lazy propagation, segment tree, range add, range assign, range min, range max, range sum, fast
 * Complexity: O(log n) per operation, iterative, primitive arrays only (no boxing, no recursion)
 * Description: The lazy segment tree you want 90% of the time, specialised for speed.
 * Supports `add(l, r, x)`, `assign(l, r, x)` and queries `sum`, `min`, `max` on [l, r).
 * Assign overrides pending adds; an add after an assign is folded into the assignment.
 * Usage:
 *   val st = SegAddMinSum(longArrayOf(...))   // or SegAddMinSum(n) for all zeros
 *   st.add(l, r, 5); st.assign(l, r, 0); st.sum(l, r); st.min(l, r); st.max(l, r); st[i]
 */
class SegAddMinSum(a: LongArray) {
    constructor(n: Int) : this(LongArray(n))
    val n = a.size
    private val log: Int
    private val size: Int
    private val sm: LongArray; private val mn: LongArray; private val mx: LongArray; private val len: IntArray
    private val ad: LongArray; private val asg: LongArray; private val hasAsg: BooleanArray
    init {
        var s = 1; var lg = 0
        while (s < n) { s = s shl 1; lg++ }
        size = s; log = lg
        sm = LongArray(2 * s); mn = LongArray(2 * s) { Long.MAX_VALUE }; mx = LongArray(2 * s) { Long.MIN_VALUE }; len = IntArray(2 * s)
        ad = LongArray(s); asg = LongArray(s); hasAsg = BooleanArray(s)
        for (i in 0 until n) { sm[s + i] = a[i]; mn[s + i] = a[i]; mx[s + i] = a[i]; len[s + i] = 1 }
        for (k in s - 1 downTo 1) { len[k] = len[2 * k] + len[2 * k + 1]; pull(k) }
    }
    private fun pull(k: Int) {
        sm[k] = sm[2 * k] + sm[2 * k + 1]
        mn[k] = minOf(mn[2 * k], mn[2 * k + 1]); mx[k] = maxOf(mx[2 * k], mx[2 * k + 1])
    }
    private fun applyAssign(k: Int, x: Long) {
        sm[k] = x * len[k]; mn[k] = x; mx[k] = x
        if (k < size) { asg[k] = x; hasAsg[k] = true; ad[k] = 0 }
    }
    private fun applyAdd(k: Int, x: Long) {
        sm[k] += x * len[k]; mn[k] += x; mx[k] += x
        if (k < size) { if (hasAsg[k]) asg[k] += x else ad[k] += x }
    }
    private fun push(k: Int) {
        if (hasAsg[k]) { applyAssign(2 * k, asg[k]); applyAssign(2 * k + 1, asg[k]); hasAsg[k] = false }
        if (ad[k] != 0L) { applyAdd(2 * k, ad[k]); applyAdd(2 * k + 1, ad[k]); ad[k] = 0 }
    }
    private fun pushBounds(l: Int, r: Int) {
        for (i in log downTo 1) {
            if (((l shr i) shl i) != l) push(l shr i)
            if (((r shr i) shl i) != r) push((r - 1) shr i)
        }
    }
    private fun update(l0: Int, r0: Int, x: Long, isAssign: Boolean) {
        if (l0 >= r0) return
        val l = l0 + size; val r = r0 + size
        pushBounds(l, r)
        var a = l; var b = r
        while (a < b) {
            if (a and 1 == 1) { if (isAssign) applyAssign(a, x) else applyAdd(a, x); a++ }
            if (b and 1 == 1) { b--; if (isAssign) applyAssign(b, x) else applyAdd(b, x) }
            a = a shr 1; b = b shr 1
        }
        for (i in 1..log) {
            if (((l shr i) shl i) != l) pull(l shr i)
            if (((r shr i) shl i) != r) pull((r - 1) shr i)
        }
    }
    fun add(l: Int, r: Int, x: Long) = update(l, r, x, false)
    fun assign(l: Int, r: Int, x: Long) = update(l, r, x, true)
    fun sum(l0: Int, r0: Int): Long {
        if (l0 >= r0) return 0
        var a = l0 + size; var b = r0 + size
        pushBounds(a, b)
        var s = 0L
        while (a < b) { if (a and 1 == 1) s += sm[a++]; if (b and 1 == 1) s += sm[--b]; a = a shr 1; b = b shr 1 }
        return s
    }
    fun min(l0: Int, r0: Int): Long {
        if (l0 >= r0) return Long.MAX_VALUE
        var a = l0 + size; var b = r0 + size
        pushBounds(a, b)
        var s = Long.MAX_VALUE
        while (a < b) { if (a and 1 == 1) s = minOf(s, mn[a++]); if (b and 1 == 1) s = minOf(s, mn[--b]); a = a shr 1; b = b shr 1 }
        return s
    }
    fun max(l0: Int, r0: Int): Long {
        if (l0 >= r0) return Long.MIN_VALUE
        var a = l0 + size; var b = r0 + size
        pushBounds(a, b)
        var s = Long.MIN_VALUE
        while (a < b) { if (a and 1 == 1) s = maxOf(s, mx[a++]); if (b and 1 == 1) s = maxOf(s, mx[--b]); a = a shr 1; b = b shr 1 }
        return s
    }
    operator fun get(i: Int): Long = sum(i, i + 1)
}
