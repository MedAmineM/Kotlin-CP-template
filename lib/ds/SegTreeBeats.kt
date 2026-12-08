/**
 * Name: Segment Tree Beats (chmin / chmax / add, sum / min / max)
 * Category: Data Structures
 * Tags: segment tree beats, ji driver, chmin, chmax, range add, range sum, amortized
 * Complexity: O(log² n) amortized per operation (O(log n) without range add)
 * Description: Supports a[i] = min(a[i], x), a[i] = max(a[i], x), a[i] += x on [l, r),
 * and range sum / min / max queries. Keeps max, second max, count of max (and same for min) per node.
 * Usage:
 *   val st = SegTreeBeats(longArrayOf(...))
 *   st.chmin(l, r, x); st.chmax(l, r, x); st.add(l, r, x); st.sum(l, r); st.min(l, r); st.max(l, r)
 */
class SegTreeBeats(a: LongArray) {
    val n = a.size
    private val NEG = Long.MIN_VALUE / 4
    private val POS = Long.MAX_VALUE / 4
    private val sz = 4 * maxOf(n, 1)
    private val mx1 = LongArray(sz); private val mx2 = LongArray(sz); private val mxc = IntArray(sz)
    private val mn1 = LongArray(sz); private val mn2 = LongArray(sz); private val mnc = IntArray(sz)
    private val sm = LongArray(sz); private val lz = LongArray(sz); private val len = IntArray(sz)
    init { if (n > 0) build(1, 0, n, a) }
    private fun build(k: Int, l: Int, r: Int, a: LongArray) {
        len[k] = r - l
        if (r - l == 1) {
            mx1[k] = a[l]; mn1[k] = a[l]; mx2[k] = NEG; mn2[k] = POS; mxc[k] = 1; mnc[k] = 1; sm[k] = a[l]
            return
        }
        val m = (l + r) ushr 1
        build(2 * k, l, m, a); build(2 * k + 1, m, r, a); pull(k)
    }
    private fun pull(k: Int) {
        val a = 2 * k; val b = 2 * k + 1
        sm[k] = sm[a] + sm[b]
        if (mx1[a] > mx1[b]) { mx1[k] = mx1[a]; mxc[k] = mxc[a]; mx2[k] = maxOf(mx2[a], mx1[b]) }
        else if (mx1[a] < mx1[b]) { mx1[k] = mx1[b]; mxc[k] = mxc[b]; mx2[k] = maxOf(mx1[a], mx2[b]) }
        else { mx1[k] = mx1[a]; mxc[k] = mxc[a] + mxc[b]; mx2[k] = maxOf(mx2[a], mx2[b]) }
        if (mn1[a] < mn1[b]) { mn1[k] = mn1[a]; mnc[k] = mnc[a]; mn2[k] = minOf(mn2[a], mn1[b]) }
        else if (mn1[a] > mn1[b]) { mn1[k] = mn1[b]; mnc[k] = mnc[b]; mn2[k] = minOf(mn1[a], mn2[b]) }
        else { mn1[k] = mn1[a]; mnc[k] = mnc[a] + mnc[b]; mn2[k] = minOf(mn2[a], mn2[b]) }
    }
    // node's max decreases to x (mx2 < x < mx1)
    private fun putMax(k: Int, x: Long) {
        sm[k] += (x - mx1[k]) * mxc[k]
        if (mx1[k] == mn1[k]) { mx1[k] = x; mn1[k] = x }
        else if (mx1[k] == mn2[k]) { mx1[k] = x; mn2[k] = x }
        else mx1[k] = x
    }
    // node's min increases to x (mn1 < x < mn2)
    private fun putMin(k: Int, x: Long) {
        sm[k] += (x - mn1[k]) * mnc[k]
        if (mx1[k] == mn1[k]) { mx1[k] = x; mn1[k] = x }
        else if (mx2[k] == mn1[k]) { mn1[k] = x; mx2[k] = x }
        else mn1[k] = x
    }
    private fun putAdd(k: Int, x: Long) {
        mx1[k] += x; if (mx2[k] != NEG) mx2[k] += x
        mn1[k] += x; if (mn2[k] != POS) mn2[k] += x
        sm[k] += x * len[k]; lz[k] += x
    }
    private fun push(k: Int) {
        val a = 2 * k; val b = 2 * k + 1
        if (lz[k] != 0L) { putAdd(a, lz[k]); putAdd(b, lz[k]); lz[k] = 0 }
        if (mx1[a] > mx1[k]) putMax(a, mx1[k])
        if (mx1[b] > mx1[k]) putMax(b, mx1[k])
        if (mn1[a] < mn1[k]) putMin(a, mn1[k])
        if (mn1[b] < mn1[k]) putMin(b, mn1[k])
    }
    private fun chminRec(k: Int, l: Int, r: Int, ql: Int, qr: Int, x: Long) {
        if (qr <= l || r <= ql || mx1[k] <= x) return
        if (ql <= l && r <= qr && mx2[k] < x) { putMax(k, x); return }
        push(k); val m = (l + r) ushr 1
        chminRec(2 * k, l, m, ql, qr, x); chminRec(2 * k + 1, m, r, ql, qr, x); pull(k)
    }
    private fun chmaxRec(k: Int, l: Int, r: Int, ql: Int, qr: Int, x: Long) {
        if (qr <= l || r <= ql || mn1[k] >= x) return
        if (ql <= l && r <= qr && mn2[k] > x) { putMin(k, x); return }
        push(k); val m = (l + r) ushr 1
        chmaxRec(2 * k, l, m, ql, qr, x); chmaxRec(2 * k + 1, m, r, ql, qr, x); pull(k)
    }
    private fun addRec(k: Int, l: Int, r: Int, ql: Int, qr: Int, x: Long) {
        if (qr <= l || r <= ql) return
        if (ql <= l && r <= qr) { putAdd(k, x); return }
        push(k); val m = (l + r) ushr 1
        addRec(2 * k, l, m, ql, qr, x); addRec(2 * k + 1, m, r, ql, qr, x); pull(k)
    }
    private fun qry(k: Int, l: Int, r: Int, ql: Int, qr: Int, t: Int): Long {
        if (qr <= l || r <= ql) return when (t) { 0 -> 0L; 1 -> Long.MAX_VALUE; else -> Long.MIN_VALUE }
        if (ql <= l && r <= qr) return when (t) { 0 -> sm[k]; 1 -> mn1[k]; else -> mx1[k] }
        push(k); val m = (l + r) ushr 1
        val a = qry(2 * k, l, m, ql, qr, t); val b = qry(2 * k + 1, m, r, ql, qr, t)
        return when (t) { 0 -> a + b; 1 -> minOf(a, b); else -> maxOf(a, b) }
    }
    fun chmin(l: Int, r: Int, x: Long) { if (l < r) chminRec(1, 0, n, l, r, x) }
    fun chmax(l: Int, r: Int, x: Long) { if (l < r) chmaxRec(1, 0, n, l, r, x) }
    fun add(l: Int, r: Int, x: Long) { if (l < r) addRec(1, 0, n, l, r, x) }
    fun sum(l: Int, r: Int): Long = if (l >= r) 0L else qry(1, 0, n, l, r, 0)
    fun min(l: Int, r: Int): Long = if (l >= r) Long.MAX_VALUE else qry(1, 0, n, l, r, 1)
    fun max(l: Int, r: Int): Long = if (l >= r) Long.MIN_VALUE else qry(1, 0, n, l, r, 2)
}
