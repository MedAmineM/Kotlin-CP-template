/**
 * Name: Z-Function
 * Category: Strings
 * Tags: z function, z algorithm, pattern matching, longest common prefix with suffix
 * Complexity: O(n)
 * Description: z[i] = length of the longest common prefix of s and its suffix starting at i. z[0] = n by convention here.
 * Matching: z of pat + '#' + text, positions with z == |pat|.
 * Usage:
 *   val z = ZFunction.z(s.toCharArray())
 */
object ZFunction {
    fun z(s: CharArray): IntArray {
        val n = s.size; val z = IntArray(n)
        if (n == 0) return z
        z[0] = n
        var l = 0; var r = 0
        for (i in 1 until n) {
            if (i < r) z[i] = minOf(r - i, z[i - l])
            while (i + z[i] < n && s[z[i]] == s[i + z[i]]) z[i]++
            if (i + z[i] > r) { l = i; r = i + z[i] }
        }
        return z
    }
    fun z(s: IntArray): IntArray {
        val n = s.size; val z = IntArray(n)
        if (n == 0) return z
        z[0] = n
        var l = 0; var r = 0
        for (i in 1 until n) {
            if (i < r) z[i] = minOf(r - i, z[i - l])
            while (i + z[i] < n && s[z[i]] == s[i + z[i]]) z[i]++
            if (i + z[i] > r) { l = i; r = i + z[i] }
        }
        return z
    }
}
