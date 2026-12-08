/**
 * Name: Lazy Segment Tree (generic)
 * Category: Data Structures
 * Tags: lazy propagation, segment tree, range update, range query, acl, max right, min left
 * Complexity: O(log n) per operation (boxed generics: ~3-5x slower than a specialised tree)
 * Description: Port of AtCoder's lazy_segtree. S = node value monoid (op, e); F = lazy maps
 * with mapping(f, x) = f(x), composition(f, g) = f ∘ g (g applied first), id = identity map.
 * Ranges are half-open [l, r). For hot loops with Long data prefer SegAddMinSum or write a specialised tree.
 * Usage:
 *   // range affine (x -> b*x + c) + range sum, with S = LongArray(sum, len), F = LongArray(b, c)
 *   val st = LazySegTree<LongArray, LongArray>(n,
 *       op = { x, y -> longArrayOf((x[0] + y[0]) % M, x[1] + y[1]) }, e = longArrayOf(0, 0),
 *       mapping = { f, x -> longArrayOf((f[0] * x[0] + f[1] * x[1]) % M, x[1]) },
 *       composition = { f, g -> longArrayOf(f[0] * g[0] % M, (f[0] * g[1] + f[1]) % M) },
 *       id = longArrayOf(1, 0), init = { longArrayOf(a[it], 1) })
 *   st.apply(l, r, f); st.prod(l, r); st[i] = x; st.maxRight(l) { pred }
 */
@Suppress("UNCHECKED_CAST")
class LazySegTree<S, F>(
    val n: Int,
    val op: (S, S) -> S, val e: S,
    val mapping: (F, S) -> S, val composition: (F, F) -> F, val id: F,
    init: (Int) -> S = { e },
) {
    private var log = 0
    private val size: Int
    private val d: Array<Any?>
    private val lz: Array<Any?>
    init {
        var s = 1
        while (s < n) { s = s shl 1; log++ }
        size = s
        d = arrayOfNulls(2 * s); lz = arrayOfNulls(s)
        for (i in 0 until 2 * s) d[i] = e
        for (i in 0 until s) lz[i] = id
        for (i in 0 until n) d[s + i] = init(i)
        for (i in s - 1 downTo 1) update(i)
    }
    private fun update(k: Int) { d[k] = op(d[2 * k] as S, d[2 * k + 1] as S) }
    private fun allApply(k: Int, f: F) {
        d[k] = mapping(f, d[k] as S)
        if (k < size) lz[k] = composition(f, lz[k] as F)
    }
    private fun push(k: Int) {
        allApply(2 * k, lz[k] as F); allApply(2 * k + 1, lz[k] as F); lz[k] = id
    }
    operator fun set(p0: Int, x: S) {
        val p = p0 + size
        for (i in log downTo 1) push(p shr i)
        d[p] = x
        for (i in 1..log) update(p shr i)
    }
    operator fun get(p0: Int): S {
        val p = p0 + size
        for (i in log downTo 1) push(p shr i)
        return d[p] as S
    }
    fun prod(l0: Int, r0: Int): S {
        if (l0 == r0) return e
        var l = l0 + size; var r = r0 + size
        for (i in log downTo 1) {
            if (((l shr i) shl i) != l) push(l shr i)
            if (((r shr i) shl i) != r) push((r - 1) shr i)
        }
        var sml = e; var smr = e
        while (l < r) {
            if (l and 1 == 1) sml = op(sml, d[l++] as S)
            if (r and 1 == 1) smr = op(d[--r] as S, smr)
            l = l shr 1; r = r shr 1
        }
        return op(sml, smr)
    }
    fun all(): S = d[1] as S
    fun apply(p0: Int, f: F) {
        val p = p0 + size
        for (i in log downTo 1) push(p shr i)
        d[p] = mapping(f, d[p] as S)
        for (i in 1..log) update(p shr i)
    }
    fun apply(l0: Int, r0: Int, f: F) {
        if (l0 == r0) return
        var l = l0 + size; var r = r0 + size
        for (i in log downTo 1) {
            if (((l shr i) shl i) != l) push(l shr i)
            if (((r shr i) shl i) != r) push((r - 1) shr i)
        }
        val l2 = l; val r2 = r
        while (l < r) {
            if (l and 1 == 1) allApply(l++, f)
            if (r and 1 == 1) allApply(--r, f)
            l = l shr 1; r = r shr 1
        }
        l = l2; r = r2
        for (i in 1..log) {
            if (((l shr i) shl i) != l) update(l shr i)
            if (((r shr i) shl i) != r) update((r - 1) shr i)
        }
    }
    fun maxRight(l0: Int, g: (S) -> Boolean): Int {
        if (l0 == n) return n
        var l = l0 + size
        for (i in log downTo 1) push(l shr i)
        var sm = e
        do {
            while (l % 2 == 0) l = l shr 1
            if (!g(op(sm, d[l] as S))) {
                while (l < size) {
                    push(l); l = 2 * l
                    if (g(op(sm, d[l] as S))) { sm = op(sm, d[l] as S); l++ }
                }
                return l - size
            }
            sm = op(sm, d[l] as S); l++
        } while ((l and -l) != l)
        return n
    }
    fun minLeft(r0: Int, g: (S) -> Boolean): Int {
        if (r0 == 0) return 0
        var r = r0 + size
        for (i in log downTo 1) push((r - 1) shr i)
        var sm = e
        do {
            r--
            while (r > 1 && r % 2 == 1) r = r shr 1
            if (!g(op(d[r] as S, sm))) {
                while (r < size) {
                    push(r); r = 2 * r + 1
                    if (g(op(d[r] as S, sm))) { sm = op(d[r] as S, sm); r-- }
                }
                return r + 1 - size
            }
            sm = op(d[r] as S, sm)
        } while ((r and -r) != r)
        return 0
    }
}
