/**
 * Name: Rollback DSU
 * Category: Data Structures
 * Tags: union find, undo, offline dynamic connectivity, divide and conquer
 * Complexity: O(log n) per find/union, O(1) per undone union
 * Description: Union by size without path compression so unions can be undone.
 * `time()` returns a checkpoint; `rollback(t)` undoes every successful union made after it.
 * Classic use: offline dynamic connectivity (segment tree over time), DSU on bipartiteness with parity.
 * Usage:
 *   val d = RollbackDSU(n)
 *   val t = d.time(); d.union(a, b); ...; d.rollback(t)
 */
class RollbackDSU(n: Int) {
    val p = IntArray(n) { -1 }
    var comps = n
    private val stY = IntArray(maxOf(n, 1))
    private val stOld = IntArray(maxOf(n, 1))
    private var top = 0
    fun find(x: Int): Int { var r = x; while (p[r] >= 0) r = p[r]; return r }
    fun union(a: Int, b: Int): Boolean {
        var x = find(a); var y = find(b)
        if (x == y) return false
        if (p[x] > p[y]) { val t = x; x = y; y = t }
        stY[top] = y; stOld[top] = p[y]; top++
        p[x] += p[y]; p[y] = x; comps--
        return true
    }
    fun same(a: Int, b: Int) = find(a) == find(b)
    fun size(x: Int) = -p[find(x)]
    fun time() = top
    fun rollback(t: Int) {
        while (top > t) {
            top--
            val y = stY[top]; val x = p[y]
            p[y] = stOld[top]; p[x] -= stOld[top]; comps++
        }
    }
}
