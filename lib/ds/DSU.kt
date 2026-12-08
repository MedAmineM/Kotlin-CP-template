/**
 * Name: DSU (Union-Find)
 * Category: Data Structures
 * Tags: union find, disjoint set, components, kruskal
 * Complexity: ~O(α(n)) amortized per operation
 * Description: Path compression + union by size. `p[x] < 0` means x is a root of a set of size -p[x].
 * `union` returns false if already in the same set. `comps` tracks the number of sets.
 * Usage:
 *   val d = DSU(n)
 *   d.union(a, b); d.same(a, b); d.size(a); d.comps
 */
class DSU(n: Int) {
    val p = IntArray(n) { -1 }
    var comps = n
    fun find(x: Int): Int {
        var r = x
        while (p[r] >= 0) r = p[r]
        var c = x
        while (p[c] >= 0) { val nx = p[c]; p[c] = r; c = nx }
        return r
    }
    fun union(a: Int, b: Int): Boolean {
        var x = find(a); var y = find(b)
        if (x == y) return false
        if (p[x] > p[y]) { val t = x; x = y; y = t }
        p[x] += p[y]; p[y] = x; comps--
        return true
    }
    fun same(a: Int, b: Int) = find(a) == find(b)
    fun size(x: Int) = -p[find(x)]
}
