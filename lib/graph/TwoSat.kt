/**
 * Name: 2-SAT
 * Category: Graphs
 * Tags: 2sat, satisfiability, implication graph, boolean formula, scc
 * Requires: CSRGraph, SCC
 * Complexity: O(n + m)
 * Description: Variables 0..n-1. `either(a, va, b, vb)` adds the clause (x_a == va) OR (x_b == vb).
 * `solve()` returns an assignment or null if unsatisfiable.
 * Usage:
 *   val ts = TwoSat(n)
 *   ts.either(a, true, b, false)       // a OR NOT b
 *   ts.implies(a, true, b, true)       // a -> b
 *   ts.setValue(a, true); ts.atMostOne(intArrayOf(x, y, z))
 *   val res = ts.solve()               // BooleanArray?
 */
class TwoSat(val n: Int) {
    private var us = IntArray(16); private var vs = IntArray(16); private var m = 0
    private fun lit(x: Int, v: Boolean) = 2 * x + (if (v) 0 else 1)
    private fun edge(a: Int, b: Int) {
        if (m == us.size) { us = us.copyOf(m * 2); vs = vs.copyOf(m * 2) }
        us[m] = a; vs[m] = b; m++
    }
    fun either(a: Int, va: Boolean, b: Int, vb: Boolean) {
        val x = lit(a, va); val y = lit(b, vb)
        edge(x xor 1, y); edge(y xor 1, x)
    }
    fun implies(a: Int, va: Boolean, b: Int, vb: Boolean) = either(a, !va, b, vb)
    fun setValue(a: Int, v: Boolean) = either(a, v, a, v)
    private var total = n
    /** At most one of xs is true. Prefix-OR encoding: 3(k-1) clauses, k-1 auxiliary variables. */
    fun atMostOne(xs: IntArray) {
        if (xs.size <= 1) return
        var prev = xs[0]                      // prev <=> "one of xs[0..i-1] is true"
        for (i in 1 until xs.size) {
            val aux = total++
            implies(prev, true, aux, true)
            implies(xs[i], true, aux, true)
            implies(prev, true, xs[i], false)
            prev = aux
        }
    }
    fun solve(): BooleanArray? {
        val g = CSRGraph(2 * total, us.copyOf(m), vs.copyOf(m), directed = true)
        val scc = SCC(g)
        val res = BooleanArray(n)
        for (x in 0 until total) {
            val t = scc.comp[2 * x]; val f = scc.comp[2 * x + 1]
            if (t == f) return null
            if (x < n) res[x] = t > f
        }
        return res
    }
}
