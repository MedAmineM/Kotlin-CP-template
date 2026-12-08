/**
 * Name: Suffix Array + LCP (Kasai) + LCP queries
 * Category: Strings
 * Tags: suffix array, lcp array, kasai, distinct substrings, string sorting, lcp of suffixes
 * Complexity: O(n log n) build (prefix doubling with radix sort), O(n) LCP, O(1) lcp(i, j) after O(n log n)
 * Description: `sa` = suffixes in sorted order, `rank[i]` = position of suffix i in sa,
 * `lcp[k]` = LCP of suffixes sa[k] and sa[k+1] (size n-1). `lcpOf(i, j)` = LCP of suffixes i and j (sparse table).
 * Distinct substrings = n(n+1)/2 - Σ lcp. Works on CharArray or IntArray (any values).
 * Usage:
 *   val sa = SuffixArray(s.toCharArray()); sa.sa; sa.rank; sa.lcp; sa.lcpOf(i, j); sa.distinctSubstrings()
 */
class SuffixArray(s: IntArray) {
    constructor(s: CharArray) : this(IntArray(s.size) { s[it].code })
    val n = s.size
    val sa = IntArray(n)
    val rank = IntArray(n)
    val lcp = IntArray(maxOf(0, n - 1))
    init {
        if (n > 0) {
            val sorted = s.copyOf(); sorted.sort()
            var u = 0
            for (i in 0 until n) if (i == 0 || sorted[i] != sorted[i - 1]) sorted[u++] = sorted[i]
            val c = IntArray(n) { java.util.Arrays.binarySearch(sorted, 0, u, s[it]) }
            var classes = u
            val cnt = IntArray(n + 1)
            for (x in c) cnt[x + 1]++
            for (i in 1..n) cnt[i] += cnt[i - 1]
            for (i in 0 until n) sa[cnt[c[i]]++] = i
            val tmp = IntArray(n); val cn = IntArray(n)
            var k = 1
            while (classes < n && k < n) {
                // order by second key: suffixes with no second half first, then by previous order
                var p = 0
                for (i in n - k until n) tmp[p++] = i
                for (j in 0 until n) if (sa[j] >= k) tmp[p++] = sa[j] - k
                // stable counting sort by first key
                java.util.Arrays.fill(cnt, 0)
                for (i in 0 until n) cnt[c[i] + 1]++
                for (i in 1..n) cnt[i] += cnt[i - 1]
                for (x in tmp) sa[cnt[c[x]]++] = x
                cn[sa[0]] = 0; classes = 1
                for (i in 1 until n) {
                    val a = sa[i]; val b = sa[i - 1]
                    val a2 = if (a + k < n) c[a + k] else -1
                    val b2 = if (b + k < n) c[b + k] else -1
                    if (c[a] != c[b] || a2 != b2) classes++
                    cn[a] = classes - 1
                }
                System.arraycopy(cn, 0, c, 0, n)
                k = k shl 1
            }
            for (i in 0 until n) rank[sa[i]] = i
            var h = 0
            for (i in 0 until n) {
                if (rank[i] == n - 1) { h = 0; continue }
                val j = sa[rank[i] + 1]
                while (i + h < n && j + h < n && s[i + h] == s[j + h]) h++
                lcp[rank[i]] = h
                if (h > 0) h--
            }
        }
    }
    private val sp: Array<IntArray> by lazy {
        val m = lcp.size
        var lg = 1
        while ((1 shl lg) <= m) lg++
        val t = Array(lg) { IntArray(0) }
        t[0] = lcp.copyOf()
        for (j in 1 until lg) { val p = t[j - 1]; val h = 1 shl (j - 1); t[j] = IntArray(maxOf(0, m - (1 shl j) + 1)) { minOf(p[it], p[it + h]) } }
        t
    }
    /** LCP of suffixes starting at i and j */
    fun lcpOf(i: Int, j: Int): Int {
        if (i == j) return n - i
        var a = rank[i]; var b = rank[j]
        if (a > b) { val t = a; a = b; b = t }
        val k = 31 - Integer.numberOfLeadingZeros(b - a)
        return minOf(sp[k][a], sp[k][b - (1 shl k)])
    }
    fun distinctSubstrings(): Long { var r = n.toLong() * (n + 1) / 2; for (x in lcp) r -= x; return r }
}
