/**
 * Name: Bridges, Articulation Points, Biconnected Components
 * Category: Graphs
 * Tags: bridges, cut vertex, articulation point, bcc, 2-edge-connected, block cut tree, lowlink
 * Requires: CSRGraph
 * Complexity: O(n + m), iterative (no recursion)
 * Description: Undirected graph (multi-edges OK). Fills:
 * `isBridge[e]`, `isCut[v]`, `ecc[v]` (2-edge-connected component id, bridges removed),
 * `bcc[e]` (vertex-biconnected component id of edge e; self-loops get -1), `eccCount`, `bccCount`.
 * Usage:
 *   val b = Bridges(CSRGraph(n, us, vs))
 *   b.isBridge[e]; b.isCut[v]; b.ecc[v]; b.bcc[e]
 */
class Bridges(val g: CSRGraph) {
    val isBridge = BooleanArray(g.m)
    val isCut = BooleanArray(g.n)
    val bcc = IntArray(g.m) { -1 }
    val ecc = IntArray(g.n) { -1 }
    var bccCount = 0; private set
    var eccCount = 0; private set
    init {
        val n = g.n
        val tin = IntArray(n) { -1 }; val low = IntArray(n); val pe = IntArray(n) { -1 }
        val it = IntArray(n); val st = IntArray(n); val es = IntArray(g.m + 1)
        var timer = 0; var esp = 0
        for (root in 0 until n) {
            if (tin[root] != -1) continue
            var sp = 0; var rootKids = 0
            tin[root] = timer; low[root] = timer; timer++; it[root] = g.start[root]; st[sp++] = root
            while (sp > 0) {
                val u = st[sp - 1]
                if (it[u] < g.start[u + 1]) {
                    val k = it[u]++
                    val v = g.adj[k]; val e = g.eid[k]
                    if (e == pe[u]) continue
                    if (tin[v] == -1) {
                        es[esp++] = e; pe[v] = e
                        tin[v] = timer; low[v] = timer; timer++; it[v] = g.start[v]; st[sp++] = v
                        if (u == root) rootKids++
                    } else if (tin[v] < tin[u]) {
                        es[esp++] = e
                        if (tin[v] < low[u]) low[u] = tin[v]
                    }
                } else {
                    sp--
                    if (sp > 0) {
                        val p = st[sp - 1]
                        if (low[u] < low[p]) low[p] = low[u]
                        if (low[u] > tin[p]) isBridge[pe[u]] = true
                        if (low[u] >= tin[p]) {
                            if (p != root) isCut[p] = true
                            while (true) { val e = es[--esp]; bcc[e] = bccCount; if (e == pe[u]) break }
                            bccCount++
                        }
                    }
                }
            }
            if (rootKids >= 2) isCut[root] = true
        }
        // 2-edge-connected components: flood fill without bridges
        val q = IntArray(n)
        for (s in 0 until n) {
            if (ecc[s] != -1) continue
            var h = 0; var t = 0; q[t++] = s; ecc[s] = eccCount
            while (h < t) {
                val u = q[h++]
                for (k in g.start[u] until g.start[u + 1]) {
                    val v = g.adj[k]
                    if (!isBridge[g.eid[k]] && ecc[v] == -1) { ecc[v] = eccCount; q[t++] = v }
                }
            }
            eccCount++
        }
    }
}
