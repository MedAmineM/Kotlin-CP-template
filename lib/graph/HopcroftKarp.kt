/**
 * Name: Hopcroft-Karp Bipartite Matching
 * Category: Graphs
 * Tags: bipartite matching, maximum matching, hopcroft karp, konig, vertex cover, independent set
 * Complexity: O(E sqrt V)
 * Description: Left vertices 0..nl-1, right vertices 0..nr-1. After `maxMatching()`, `matchL[u]` / `matchR[v]`
 * hold partners (-1 = free). `minVertexCover()` gives a Kőnig cover (size = matching); its complement is a
 * maximum independent set.
 * Usage:
 *   val hk = HopcroftKarp(nl, nr)
 *   hk.addEdge(u, v)
 *   val k = hk.maxMatching(); hk.matchL[u]
 *   val (coverL, coverR) = hk.minVertexCover()
 */
class HopcroftKarp(val nl: Int, val nr: Int) {
    private var eu = IntArray(16); private var ev = IntArray(16); private var m = 0
    val matchL = IntArray(nl) { -1 }
    val matchR = IntArray(nr) { -1 }
    private lateinit var start: IntArray
    private lateinit var adj: IntArray
    private val dist = IntArray(nl)
    private val it = IntArray(nl)
    fun addEdge(u: Int, v: Int) {
        if (m == eu.size) { eu = eu.copyOf(m * 2); ev = ev.copyOf(m * 2) }
        eu[m] = u; ev[m] = v; m++
    }
    private fun build() {
        start = IntArray(nl + 1); adj = IntArray(m)
        for (i in 0 until m) start[eu[i] + 1]++
        for (i in 0 until nl) start[i + 1] += start[i]
        val p = start.copyOf(nl)
        for (i in 0 until m) adj[p[eu[i]]++] = ev[i]
    }
    private fun bfs(): Boolean {
        val q = IntArray(nl); var h = 0; var t = 0; var found = false
        for (u in 0 until nl) { if (matchL[u] == -1) { dist[u] = 0; q[t++] = u } else dist[u] = -1 }
        while (h < t) {
            val u = q[h++]
            for (k in start[u] until start[u + 1]) {
                val w = matchR[adj[k]]
                if (w == -1) found = true
                else if (dist[w] == -1) { dist[w] = dist[u] + 1; q[t++] = w }
            }
        }
        return found
    }
    private fun dfs(u: Int): Boolean {
        while (it[u] < start[u + 1]) {
            val v = adj[it[u]++]
            val w = matchR[v]
            if (w == -1 || (dist[w] == dist[u] + 1 && dfs(w))) { matchL[u] = v; matchR[v] = u; return true }
        }
        dist[u] = -1
        return false
    }
    fun maxMatching(): Int {
        build()
        var res = 0
        for (u in 0 until nl) if (matchL[u] != -1) res++
        while (bfs()) {
            for (u in 0 until nl) it[u] = start[u]
            for (u in 0 until nl) if (matchL[u] == -1 && dfs(u)) res++
        }
        return res
    }
    /** Call after maxMatching. Returns (left in cover, right in cover). */
    fun minVertexCover(): Pair<BooleanArray, BooleanArray> {
        val visL = BooleanArray(nl); val visR = BooleanArray(nr)
        val q = IntArray(nl); var h = 0; var t = 0
        for (u in 0 until nl) if (matchL[u] == -1) { visL[u] = true; q[t++] = u }
        while (h < t) {
            val u = q[h++]
            for (k in start[u] until start[u + 1]) {
                val v = adj[k]
                if (!visR[v] && matchL[u] != v) {
                    visR[v] = true
                    val w = matchR[v]
                    if (w != -1 && !visL[w]) { visL[w] = true; q[t++] = w }
                }
            }
        }
        return BooleanArray(nl) { !visL[it] } to visR
    }
}
