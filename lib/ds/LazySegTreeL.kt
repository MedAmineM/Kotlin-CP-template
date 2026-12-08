/**
 * Name: Lazy Segment Tree — fast generic over Long
 * Category: Data Structures
 * Tags: lazy propagation, segment tree, range update, range query, no boxing, affine, range xor, packed lazy
 * Complexity: O(log n) per operation, iterative, primitive arrays (~5x faster than the boxed LazySegTree)
 * Description: ACL-style lazy segment tree where node values S and lazy tags F are both Long, and every callback is
 * a `fun interface` with a primitive signature (no boxing). `mapping(f, s, len)` also receives the number of
 * elements under the node, which covers sum-type nodes. Need two numbers in a tag? Pack them into one Long
 * (e.g. affine b·x + c with b, c < 2^31 as (b shl 32) or c) — see usage.
 * Usage:
 *   // range add, range sum
 *   val st = LazySegTreeL(a, e = 0L, id = 0L,
 *       op = { x, y -> x + y }, mapping = { f, s, len -> s + f * len }, composition = { f, g -> f + g })
 *   // range affine (x -> b*x + c mod M), range sum: tag = (b shl 32) or c
 *   val af = LazySegTreeL(a, 0L, 1L shl 32, { x, y -> (x + y) % M },
 *       { f, s, len -> ((f ushr 32) * s + (f and 0xffffffffL) * len) % M },
 *       { f, g -> val b = (f ushr 32) * (g ushr 32) % M; val c = ((f ushr 32) * (g and 0xffffffffL) + (f and 0xffffffffL)) % M; (b shl 32) or c })
 *   st.apply(l, r, f); st.prod(l, r); st[i] = x; st[i]; st.all()
 */
class LazySegTreeL(a: LongArray, val e: Long, val id: Long, val op: Op, val mapping: Mapping, val composition: Comp) {
    fun interface Op { fun apply(a: Long, b: Long): Long }
    fun interface Mapping { fun apply(f: Long, s: Long, len: Int): Long }
    fun interface Comp { fun apply(f: Long, g: Long): Long }       // f ∘ g (g applied first)
    constructor(n: Int, e: Long, id: Long, op: Op, mapping: Mapping, composition: Comp) : this(LongArray(n) { e }, e, id, op, mapping, composition)
    val n = a.size
    private val log: Int
    private val size: Int
    private val d: LongArray; private val lz: LongArray; private val len: IntArray
    init {
        var s = 1; var lg = 0
        while (s < n) { s = s shl 1; lg++ }
        size = s; log = lg
        d = LongArray(2 * s) { e }; lz = LongArray(s) { id }; len = IntArray(2 * s)
        for (i in 0 until n) { d[s + i] = a[i]; len[s + i] = 1 }
        for (k in s - 1 downTo 1) { len[k] = len[2 * k] + len[2 * k + 1]; d[k] = op.apply(d[2 * k], d[2 * k + 1]) }
    }
    private fun pull(k: Int) { d[k] = op.apply(d[2 * k], d[2 * k + 1]) }
    private fun allApply(k: Int, f: Long) {
        if (len[k] == 0) return
        d[k] = mapping.apply(f, d[k], len[k])
        if (k < size) lz[k] = composition.apply(f, lz[k])
    }
    private fun push(k: Int) { if (lz[k] != id) { allApply(2 * k, lz[k]); allApply(2 * k + 1, lz[k]); lz[k] = id } }
    private fun pushBounds(l: Int, r: Int) {
        for (i in log downTo 1) {
            if (((l shr i) shl i) != l) push(l shr i)
            if (((r shr i) shl i) != r) push((r - 1) shr i)
        }
    }
    operator fun set(p: Int, x: Long) {
        val k = p + size
        for (i in log downTo 1) push(k shr i)
        d[k] = x
        for (i in 1..log) pull(k shr i)
    }
    operator fun get(p: Int): Long {
        val k = p + size
        for (i in log downTo 1) push(k shr i)
        return d[k]
    }
    fun prod(l0: Int, r0: Int): Long {
        if (l0 >= r0) return e
        var a = l0 + size; var b = r0 + size
        pushBounds(a, b)
        var sml = e; var smr = e
        while (a < b) {
            if (a and 1 == 1) sml = op.apply(sml, d[a++])
            if (b and 1 == 1) smr = op.apply(d[--b], smr)
            a = a shr 1; b = b shr 1
        }
        return op.apply(sml, smr)
    }
    fun all(): Long = d[1]
    fun apply(l0: Int, r0: Int, f: Long) {
        if (l0 >= r0) return
        val l = l0 + size; val r = r0 + size
        pushBounds(l, r)
        var a = l; var b = r
        while (a < b) {
            if (a and 1 == 1) allApply(a++, f)
            if (b and 1 == 1) allApply(--b, f)
            a = a shr 1; b = b shr 1
        }
        for (i in 1..log) {
            if (((l shr i) shl i) != l) pull(l shr i)
            if (((r shr i) shl i) != r) pull((r - 1) shr i)
        }
    }
}
