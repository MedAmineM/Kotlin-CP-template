/**
 * Name: General Graph Matching (Edmonds' Blossom)
 * Category: Graphs
 * Tags: blossom, edmonds, maximum matching, general graph, non-bipartite
 * Complexity: O(V³)
 * Description: Maximum cardinality matching in an arbitrary undirected graph. `match[v]` = partner or -1.
 * Usage:
 *   val gm = GeneralMatching(n)
 *   gm.addEdge(u, v)
 *   val size = gm.solve(); gm.match[v]
 */
class GeneralMatching(val n: Int) {
    private val g = Array(n) { IntArray(4) }
    private val deg = IntArray(n)
    val match = IntArray(n) { -1 }
    private val p = IntArray(n); private val base = IntArray(n)
    private val used = BooleanArray(n); private val blossom = BooleanArray(n); private val lcaMark = BooleanArray(n)
    private val q = IntArray(n)
    fun addEdge(u: Int, v: Int) {
        if (u == v) return
        if (deg[u] == g[u].size) g[u] = g[u].copyOf(deg[u] * 2)
        g[u][deg[u]++] = v
        if (deg[v] == g[v].size) g[v] = g[v].copyOf(deg[v] * 2)
        g[v][deg[v]++] = u
    }
    private fun lca(a0: Int, b0: Int): Int {
        java.util.Arrays.fill(lcaMark, false)
        var a = a0
        while (true) { a = base[a]; lcaMark[a] = true; if (match[a] == -1) break; a = p[match[a]] }
        var b = b0
        while (true) { b = base[b]; if (lcaMark[b]) return b; b = p[match[b]] }
    }
    private fun markPath(v0: Int, b: Int, child0: Int) {
        var v = v0; var child = child0
        while (base[v] != b) {
            blossom[base[v]] = true; blossom[base[match[v]]] = true
            p[v] = child; child = match[v]; v = p[match[v]]
        }
    }
    private fun findPath(root: Int): Int {
        java.util.Arrays.fill(used, false); java.util.Arrays.fill(p, -1)
        for (i in 0 until n) base[i] = i
        used[root] = true
        var qh = 0; var qt = 0
        q[qt++] = root
        while (qh < qt) {
            val v = q[qh++]
            for (i in 0 until deg[v]) {
                var to = g[v][i]
                if (base[v] == base[to] || match[v] == to) continue
                if (to == root || (match[to] != -1 && p[match[to]] != -1)) {
                    val cb = lca(v, to)
                    java.util.Arrays.fill(blossom, false)
                    markPath(v, cb, to); markPath(to, cb, v)
                    for (j in 0 until n) if (blossom[base[j]]) {
                        base[j] = cb
                        if (!used[j]) { used[j] = true; q[qt++] = j }
                    }
                } else if (p[to] == -1) {
                    p[to] = v
                    if (match[to] == -1) return to
                    to = match[to]; used[to] = true; q[qt++] = to
                }
            }
        }
        return -1
    }
    fun solve(): Int {
        // greedy initial matching speeds things up
        for (v in 0 until n) if (match[v] == -1) for (i in 0 until deg[v]) { val u = g[v][i]; if (match[u] == -1) { match[u] = v; match[v] = u; break } }
        for (r in 0 until n) {
            if (match[r] != -1) continue
            var v = findPath(r)
            while (v != -1) { val pv = p[v]; val ppv = match[pv]; match[v] = pv; match[pv] = v; v = ppv }
        }
        var c = 0
        for (v in 0 until n) if (match[v] != -1) c++
        return c / 2
    }
}
