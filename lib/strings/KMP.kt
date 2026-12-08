/**
 * Name: KMP / Prefix Function
 * Category: Strings
 * Tags: kmp, prefix function, failure function, pattern matching, period, border
 * Complexity: O(n + m)
 * Description: `prefix(s)[i]` = length of the longest proper border of s[0..i]. `find(text, pat)` returns all start
 * indices of pat in text. Smallest period of s = n - pi[n-1] (a full period iff it divides n).
 * Works on CharArray or IntArray (e.g. arrays of numbers).
 * Usage:
 *   val pi = KMP.prefix(s.toCharArray()); KMP.find(text, pat)
 */
object KMP {
    fun prefix(s: CharArray): IntArray {
        val n = s.size; val pi = IntArray(n)
        for (i in 1 until n) {
            var j = pi[i - 1]
            while (j > 0 && s[i] != s[j]) j = pi[j - 1]
            if (s[i] == s[j]) j++
            pi[i] = j
        }
        return pi
    }
    fun prefix(s: IntArray): IntArray {
        val n = s.size; val pi = IntArray(n)
        for (i in 1 until n) {
            var j = pi[i - 1]
            while (j > 0 && s[i] != s[j]) j = pi[j - 1]
            if (s[i] == s[j]) j++
            pi[i] = j
        }
        return pi
    }
    fun find(text: CharArray, pat: CharArray): IntArray {
        if (pat.isEmpty()) return IntArray(text.size + 1) { it }
        val pi = prefix(pat); val res = IntArray(text.size); var c = 0; var j = 0
        for (i in text.indices) {
            while (j > 0 && text[i] != pat[j]) j = pi[j - 1]
            if (text[i] == pat[j]) j++
            if (j == pat.size) { res[c++] = i - j + 1; j = pi[j - 1] }
        }
        return res.copyOf(c)
    }
    /** automaton[state][ch] for alphabet 'a'..'a'+sigma-1, states 0..n (n = full match) */
    fun automaton(pat: CharArray, sigma: Int = 26, base: Char = 'a'): Array<IntArray> {
        val n = pat.size; val pi = prefix(pat)
        val aut = Array(n + 1) { IntArray(sigma) }
        for (i in 0..n) for (c in 0 until sigma) {
            aut[i][c] = if (i < n && pat[i] - base == c) i + 1 else if (i == 0) 0 else aut[pi[i - 1]][c]
        }
        return aut
    }
}
