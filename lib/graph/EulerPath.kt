/**
 * Name: Euler Path / Circuit (Hierholzer)
 * Category: Graphs
 * Tags: euler tour, eulerian path, eulerian circuit, hierholzer, de bruijn
 * Requires: CSRGraph
 * Complexity: O(n + m), iterative
 * Description: Finds a path using every edge exactly once (directed or undirected, multi-edges and loops OK).
 * Returns (vertices, edges) — vertices has m+1 entries, edges[i] goes vertices[i] -> vertices[i+1] — or null
 * if no Euler path exists. Pass `start` to force the start vertex (e.g. for a circuit from a given vertex).
 * Usage:
 *   val res = EulerPath.find(CSRGraph(n, us, vs, directed = true)) ?: return println(-1)
 *   val (verts, edges) = res
 */
object EulerPath {
    fun find(g: CSRGraph, start: Int = -1): Pair<IntArray, IntArray>? {
        val n = g.n; val m = g.m
        var s = start
        if (g.directed) {
            val d = IntArray(n)
            for (i in 0 until m) { d[g.us[i]]++; d[g.vs[i]]-- }
            var plus = 0; var minus = 0
            for (v in 0 until n) {
                when {
                    d[v] == 1 -> { plus++; if (start == -1) s = v }
                    d[v] == -1 -> minus++
                    d[v] != 0 -> return null
                }
            }
            if (!((plus == 0 && minus == 0) || (plus == 1 && minus == 1))) return null
            if (plus == 1 && start != -1 && d[start] != 1) return null
        } else {
            var odd = 0
            for (v in 0 until n) if (g.deg(v) % 2 == 1) { odd++; if (start == -1 && s == -1) s = v }
            if (odd != 0 && odd != 2) return null
            if (odd == 2 && start != -1 && g.deg(start) % 2 == 0) return null
        }
        if (s == -1) { for (v in 0 until n) if (g.deg(v) > 0) { s = v; break } }
        if (s == -1) return (if (n > 0) intArrayOf(maxOf(start, 0)) else IntArray(0)) to IntArray(0)
        val usedE = BooleanArray(m); val ptr = IntArray(n) { g.start[it] }
        val stV = IntArray(m + 1); val stE = IntArray(m + 1); var sp = 0
        val resV = IntArray(m + 1); val resE = IntArray(m); var rv = 0; var re = 0
        stV[sp] = s; stE[sp] = -1; sp++
        while (sp > 0) {
            val v = stV[sp - 1]
            while (ptr[v] < g.start[v + 1] && usedE[g.eid[ptr[v]]]) ptr[v]++
            if (ptr[v] == g.start[v + 1]) {
                sp--
                resV[rv++] = v
                if (stE[sp] >= 0) resE[re++] = stE[sp]
            } else {
                val k = ptr[v]++
                usedE[g.eid[k]] = true
                stV[sp] = g.adj[k]; stE[sp] = g.eid[k]; sp++
            }
        }
        if (re != m) return null
        resV.reverse(); resE.reverse()
        return resV to resE
    }
}
