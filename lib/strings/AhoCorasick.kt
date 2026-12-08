/**
 * Name: Aho-Corasick
 * Category: Strings
 * Tags: aho corasick, multiple pattern matching, trie automaton, dictionary matching, failure links
 * Complexity: O(Σ|p| · σ) build, O(|text|) scan (+ number of matches if enumerated)
 * Description: Builds a full goto automaton over lowercase letters (configurable). `countMatches(text)` returns, for
 * each pattern, how many times it occurs in text (via suffix-link tree accumulation, O(|text| + states)).
 * `go[state * sigma + c]` and `link` are exposed for DP over the automaton ("count strings avoiding patterns").
 * Usage:
 *   val ac = AhoCorasick(patterns.map { it.toCharArray() })
 *   val cnt = ac.countMatches(text.toCharArray())     // IntArray per pattern
 *   ac.go; ac.link; ac.terminal (pattern ids ending exactly at a state); ac.out (any pattern ends here or via links)
 */
class AhoCorasick(patterns: List<CharArray>, val sigma: Int = 26, val base: Char = 'a') {
    private val cap = patterns.sumOf { it.size } + 1
    val go = IntArray(cap * sigma) { -1 }
    val link = IntArray(cap)
    val out = BooleanArray(cap)
    val patNode = IntArray(patterns.size)
    var size = 1
        private set
    val bfsOrder: IntArray
    init {
        for ((pi, p) in patterns.withIndex()) {
            var v = 0
            for (ch in p) {
                val c = ch - base
                if (go[v * sigma + c] == -1) go[v * sigma + c] = size++
                v = go[v * sigma + c]
            }
            out[v] = true; patNode[pi] = v
        }
        val q = IntArray(size); var h = 0; var t = 0
        link[0] = 0
        for (c in 0 until sigma) {
            val u = go[c]
            if (u == -1) go[c] = 0 else { link[u] = 0; q[t++] = u }
        }
        while (h < t) {
            val v = q[h++]
            out[v] = out[v] || out[link[v]]
            for (c in 0 until sigma) {
                val u = go[v * sigma + c]
                if (u == -1) go[v * sigma + c] = go[link[v] * sigma + c]
                else { link[u] = go[link[v] * sigma + c]; q[t++] = u }
            }
        }
        bfsOrder = q.copyOf(t)
    }
    fun step(state: Int, ch: Char): Int = go[state * sigma + (ch - base)]
    fun countMatches(text: CharArray): IntArray {
        val hit = IntArray(size)
        var v = 0
        for (ch in text) { v = go[v * sigma + (ch - base)]; hit[v]++ }
        for (i in bfsOrder.size - 1 downTo 0) { val u = bfsOrder[i]; hit[link[u]] += hit[u] }
        return IntArray(patNode.size) { hit[patNode[it]] }
    }
}
