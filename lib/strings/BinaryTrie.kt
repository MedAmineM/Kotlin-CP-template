/**
 * Name: Binary Trie (XOR queries)
 * Category: Strings
 * Tags: binary trie, xor trie, maximum xor pair, minimum xor, kth xor, multiset of integers
 * Complexity: O(B) per operation, B = bits (default 30)
 * Description: Multiset of non-negative integers < 2^B with insert / remove, max/min of (x XOR element),
 * and count of elements y with (x XOR y) < k. Nodes are array-backed and grow automatically.
 * Usage:
 *   val t = BinaryTrie(30); t.insert(x); t.remove(x)
 *   t.maxXor(x); t.minXor(x); t.countXorLess(x, k); t.size
 */
class BinaryTrie(val bits: Int = 30, cap0: Int = 1 shl 16) {
    private var ch = IntArray(2 * cap0)
    private var cnt = IntArray(cap0)
    private var nodes = 1
    val size get() = cnt[0]
    private fun newNode(): Int {
        if (nodes == cnt.size) { cnt = cnt.copyOf(nodes * 2); ch = ch.copyOf(nodes * 4) }
        return nodes++
    }
    fun insert(x: Long, times: Int = 1) {
        var v = 0; cnt[0] += times
        for (b in bits - 1 downTo 0) {
            val d = ((x shr b) and 1L).toInt()
            if (ch[2 * v + d] == 0) { val u = newNode(); ch[2 * v + d] = u }
            v = ch[2 * v + d]; cnt[v] += times
        }
    }
    /** removes one copy; returns false if x is absent */
    fun remove(x: Long): Boolean {
        var v = 0
        for (b in bits - 1 downTo 0) { v = ch[2 * v + ((x shr b) and 1L).toInt()]; if (v == 0 || cnt[v] == 0) return false }
        v = 0; cnt[0]--
        for (b in bits - 1 downTo 0) { v = ch[2 * v + ((x shr b) and 1L).toInt()]; cnt[v]-- }
        return true
    }
    private fun has(v: Int, d: Int) = ch[2 * v + d] != 0 && cnt[ch[2 * v + d]] > 0
    /** max over y in set of x xor y (set must be non-empty) */
    fun maxXor(x: Long): Long {
        var v = 0; var r = 0L
        for (b in bits - 1 downTo 0) {
            val d = ((x shr b) and 1L).toInt()
            if (has(v, d xor 1)) { r = r or (1L shl b); v = ch[2 * v + (d xor 1)] } else v = ch[2 * v + d]
        }
        return r
    }
    fun minXor(x: Long): Long {
        var v = 0; var r = 0L
        for (b in bits - 1 downTo 0) {
            val d = ((x shr b) and 1L).toInt()
            if (has(v, d)) v = ch[2 * v + d] else { r = r or (1L shl b); v = ch[2 * v + (d xor 1)] }
        }
        return r
    }
    /** number of y in set with (x xor y) < k */
    fun countXorLess(x: Long, k: Long): Int {
        if (k <= 0) return 0
        if (k >= (1L shl bits)) return size
        var v = 0; var r = 0
        for (b in bits - 1 downTo 0) {
            val d = ((x shr b) and 1L).toInt(); val kb = ((k shr b) and 1L).toInt()
            if (kb == 1) { if (ch[2 * v + d] != 0) r += cnt[ch[2 * v + d]]; v = ch[2 * v + (d xor 1)] }
            else v = ch[2 * v + d]
            if (v == 0) return r
        }
        return r
    }
}
