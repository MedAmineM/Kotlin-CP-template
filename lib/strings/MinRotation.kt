/**
 * Name: Lyndon Factorization + Minimal Rotation
 * Category: Strings
 * Tags: lyndon, duval, minimal rotation, minimum cyclic shift, booth, necklace
 * Complexity: O(n)
 * Description: `duval(s)` returns the start indices of the Lyndon factorization s = w1 w2 ... wk (w1 >= w2 >= ...).
 * `minRotation(s)` returns the start index of the lexicographically smallest rotation (smallest index on ties).
 * Usage:
 *   val st = MinRotation.minRotation(s.toCharArray())   // rotation = s.substring(st) + s.substring(0, st)
 */
object MinRotation {
    fun duval(s: CharArray): IntArray {
        val n = s.size; val res = ArrayList<Int>(); var i = 0
        while (i < n) {
            var j = i + 1; var k = i
            while (j < n && s[k] <= s[j]) { if (s[k] < s[j]) k = i else k++; j++ }
            while (i <= k) { res.add(i); i += j - k }
        }
        return res.toIntArray()
    }
    fun minRotation(s: CharArray): Int {
        val n = s.size
        if (n == 0) return 0
        var i = 0; var j = 1; var k = 0
        while (i < n && j < n && k < n) {
            val a = s[(i + k) % n]; val b = s[(j + k) % n]
            if (a == b) { k++; continue }
            if (a > b) i += k + 1 else j += k + 1
            if (i == j) j++
            k = 0
        }
        return minOf(i, j)
    }
}
