/**
 * Name: Suffix Automaton
 * Category: Strings
 * Tags: suffix automaton, sam, distinct substrings, occurrences, longest common substring, endpos
 * Complexity: O(n · σ) build with array transitions (σ = alphabet size), ≤ 2n states
 * Description: Lowercase letters by default (`sigma`, `base` configurable). After building:
 * `distinctSubstrings()`, `occurrences()` (endpos sizes per state, via counting sort on len),
 * `contains(t)`, `countOccurrences(t)`, `lcs(t)` = longest common substring with t.
 * Usage:
 *   val sam = SuffixAutomaton(s.toCharArray())
 *   sam.distinctSubstrings(); sam.countOccurrences("ab".toCharArray()); sam.lcs(t)
 */
class SuffixAutomaton(s: CharArray, val sigma: Int = 26, val base: Char = 'a') {
    private val cap = 2 * s.size + 2
    val next = IntArray(cap * sigma) { -1 }
    val link = IntArray(cap) { -1 }
    val len = IntArray(cap)
    val isClone = BooleanArray(cap)
    var size = 1
        private set
    var last = 0
        private set
    init { for (ch in s) extend(ch - base) }
    private fun extend(c: Int) {
        val cur = size++
        len[cur] = len[last] + 1
        var p = last
        while (p != -1 && next[p * sigma + c] == -1) { next[p * sigma + c] = cur; p = link[p] }
        if (p == -1) link[cur] = 0
        else {
            val q = next[p * sigma + c]
            if (len[p] + 1 == len[q]) link[cur] = q
            else {
                val cl = size++
                len[cl] = len[p] + 1; isClone[cl] = true
                System.arraycopy(next, q * sigma, next, cl * sigma, sigma)
                link[cl] = link[q]
                while (p != -1 && next[p * sigma + c] == q) { next[p * sigma + c] = cl; p = link[p] }
                link[q] = cl; link[cur] = cl
            }
        }
        last = cur
    }
    fun distinctSubstrings(): Long { var r = 0L; for (v in 1 until size) r += len[v] - len[link[v]]; return r }
    /** states sorted by len ascending (topological order of suffix links reversed) */
    fun orderByLen(): IntArray {
        val mx = len.maxOrNull() ?: 0
        val cnt = IntArray(mx + 2)
        for (v in 0 until size) cnt[len[v]]++
        for (i in 1..mx) cnt[i] += cnt[i - 1]
        val ord = IntArray(size)
        for (v in size - 1 downTo 0) ord[--cnt[len[v]]] = v
        return ord
    }
    private val occ: IntArray by lazy {
        val o = IntArray(size)
        for (v in 1 until size) if (!isClone[v]) o[v] = 1
        val ord = orderByLen()
        for (i in size - 1 downTo 1) { val v = ord[i]; o[link[v]] += o[v] }
        o
    }
    /** endpos size of every state */
    fun occurrences(): IntArray = occ
    private fun walk(t: CharArray): Int {
        var v = 0
        for (ch in t) { v = next[v * sigma + (ch - base)]; if (v == -1) return -1 }
        return v
    }
    fun contains(t: CharArray) = walk(t) != -1
    fun countOccurrences(t: CharArray): Int { if (t.isEmpty()) return len[last] + 1; val v = walk(t); return if (v == -1) 0 else occ[v] }
    /** longest common substring of s and t: (length, end position in t exclusive) */
    fun lcs(t: CharArray): Pair<Int, Int> {
        var v = 0; var l = 0; var best = 0; var bestEnd = 0
        for (i in t.indices) {
            val c = t[i] - base
            while (v != 0 && next[v * sigma + c] == -1) { v = link[v]; l = len[v] }
            if (next[v * sigma + c] != -1) { v = next[v * sigma + c]; l++ }
            if (l > best) { best = l; bestEnd = i + 1 }
        }
        return best to bestEnd
    }
}
