/**
 * Name: Hungarian Algorithm (assignment problem)
 * Category: Graphs
 * Tags: hungarian, assignment, min cost perfect matching, weighted bipartite matching, kuhn munkres
 * Complexity: O(n² m)
 * Description: Cost matrix a (n rows, m columns, n <= m). Assigns each row a distinct column minimising total cost.
 * Returns (cost, assignment) with assignment[row] = column. For maximisation negate the costs.
 * Usage:
 *   val (cost, asg) = Hungarian.solve(a)    // a: Array<LongArray>
 */
object Hungarian {
    fun solve(a: Array<LongArray>): Pair<Long, IntArray> {
        val n = a.size
        if (n == 0) return 0L to IntArray(0)
        val m = a[0].size
        val INF = Long.MAX_VALUE / 4
        val u = LongArray(n + 1); val v = LongArray(m + 1)
        val p = IntArray(m + 1); val way = IntArray(m + 1)
        val minv = LongArray(m + 1); val used = BooleanArray(m + 1)
        for (i in 1..n) {
            p[0] = i; var j0 = 0
            java.util.Arrays.fill(minv, INF); java.util.Arrays.fill(used, false)
            do {
                used[j0] = true
                val i0 = p[j0]; var delta = INF; var j1 = 0
                for (j in 1..m) if (!used[j]) {
                    val cur = a[i0 - 1][j - 1] - u[i0] - v[j]
                    if (cur < minv[j]) { minv[j] = cur; way[j] = j0 }
                    if (minv[j] < delta) { delta = minv[j]; j1 = j }
                }
                for (j in 0..m) if (used[j]) { u[p[j]] += delta; v[j] -= delta } else minv[j] -= delta
                j0 = j1
            } while (p[j0] != 0)
            do { val j1 = way[j0]; p[j0] = p[j1]; j0 = j1 } while (j0 != 0)
        }
        val asg = IntArray(n)
        var cost = 0L
        for (j in 1..m) if (p[j] != 0) { asg[p[j] - 1] = j - 1; cost += a[p[j] - 1][j - 1] }
        return cost to asg
    }
}
