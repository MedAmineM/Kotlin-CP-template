/**
 * Name: Palindromic Tree (Eertree)
 * Category: Strings
 * Tags: eertree, palindromic tree, distinct palindromes, palindrome occurrences, palindromic suffix
 * Complexity: O(n · σ) memory with array transitions, O(n) amortized build
 * Description: Node 0 = root of length -1, node 1 = empty string (length 0); nodes ≥ 2 are the distinct palindromic
 * substrings. `cnt[v]` after `computeCounts()` = occurrences of palindrome v. `sufAt[i]` = node of the longest
 * palindromic suffix of s[0..i].
 * Usage:
 *   val et = Eertree(s.toCharArray()); et.distinct(); et.computeCounts(); et.len[v]; et.cnt[v]
 */
class Eertree(val s: CharArray, val sigma: Int = 26, val base: Char = 'a') {
    private val cap = s.size + 2
    val next = IntArray(cap * sigma)        // 0 = no edge (node 0 is never a child)
    val link = IntArray(cap)
    val len = IntArray(cap)
    val cnt = LongArray(cap)
    val sufAt = IntArray(s.size)
    var size = 2
        private set
    init {
        len[0] = -1; link[0] = 0; len[1] = 0; link[1] = 0
        var last = 1
        for (i in s.indices) {
            val c = s[i] - base
            var p = last
            while (true) { val l = len[p]; if (i - 1 - l >= 0 && s[i - 1 - l] == s[i]) break; p = link[p] }
            if (next[p * sigma + c] != 0) { last = next[p * sigma + c] }
            else {
                val v = size++
                len[v] = len[p] + 2
                if (len[v] == 1) link[v] = 1
                else {
                    var q = link[p]
                    while (true) { val l = len[q]; if (i - 1 - l >= 0 && s[i - 1 - l] == s[i]) break; q = link[q] }
                    link[v] = next[q * sigma + c]
                }
                next[p * sigma + c] = v
                last = v
            }
            cnt[last]++
            sufAt[i] = last
        }
    }
    fun distinct(): Int = size - 2
    private var counted = false
    /** propagates end-counts along suffix links so cnt[v] = number of occurrences of palindrome v */
    fun computeCounts() {
        if (counted) return
        counted = true
        for (v in size - 1 downTo 2) cnt[link[v]] += cnt[v]   // children are created after their links
    }
}
