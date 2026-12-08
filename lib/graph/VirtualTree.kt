/**
 * Name: Virtual Tree (Auxiliary Tree)
 * Category: Graphs
 * Tags: virtual tree, auxiliary tree, compressed tree, tree dp on subsets, lca
 * Requires: CSRGraph, LCA
 * Complexity: O(k log k) per query for k key vertices
 * Description: Given key vertices, builds the minimal tree containing them and all pairwise LCAs.
 * Returns (nodes sorted by preorder, parent) where parent[i] is the INDEX in nodes of node i's virtual parent
 * (-1 for the root, which is nodes[0]). Edge length = depth difference (use lca.depth / lca.wdepth).
 * Usage:
 *   val lca = LCA(g, 0)
 *   val (nodes, par) = VirtualTree.build(lca, keys)
 *   for (i in nodes.size - 1 downTo 1) { /* dp: merge nodes[i] into nodes[par[i]] */ }
 */
object VirtualTree {
    fun build(lca: LCA, keys: IntArray): Pair<IntArray, IntArray> {
        if (keys.isEmpty()) return IntArray(0) to IntArray(0)
        val tin = lca.tin
        val pk = LongArray(keys.size) { (tin[keys[it]].toLong() shl 32) or keys[it].toLong() }
        pk.sort()
        val all = LongArray(2 * keys.size - 1); var c = 0
        for (i in pk.indices) {
            all[c++] = pk[i]
            if (i + 1 < pk.size) { val l = lca.lca(pk[i].toInt(), pk[i + 1].toInt()); all[c++] = (tin[l].toLong() shl 32) or l.toLong() }
        }
        val arr = all.copyOf(c); arr.sort()
        var u = 0
        for (i in arr.indices) if (i == 0 || arr[i] != arr[i - 1]) arr[u++] = arr[i]
        val nodes = IntArray(u) { arr[it].toInt() }
        val par = IntArray(u) { -1 }
        val st = IntArray(u); var sp = 0
        for (i in 0 until u) {
            val v = nodes[i]
            while (sp > 0 && !lca.isAnc(nodes[st[sp - 1]], v)) sp--
            if (sp > 0) par[i] = st[sp - 1]
            st[sp++] = i
        }
        return nodes to par
    }
}
