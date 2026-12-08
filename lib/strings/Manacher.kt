/**
 * Name: Manacher (all palindromes)
 * Category: Strings
 * Tags: manacher, palindrome, longest palindromic substring, palindromic radius
 * Complexity: O(n)
 * Description: `d1[i]` = number of odd palindromes centred at i (radius, so s[i-d1+1..i+d1-1] is a palindrome).
 * `d2[i]` = number of even palindromes centred between i-1 and i. `isPal(l, r)` checks s[l..r) in O(1).
 * Usage:
 *   val m = Manacher(s.toCharArray()); m.d1; m.d2; m.isPal(l, r); m.longest()  // (start, length)
 */
class Manacher(s: CharArray) {
    val n = s.size
    val d1 = IntArray(n)
    val d2 = IntArray(n)
    init {
        var l = 0; var r = -1
        for (i in 0 until n) {
            var k = if (i > r) 1 else minOf(d1[l + r - i], r - i + 1)
            while (i - k >= 0 && i + k < n && s[i - k] == s[i + k]) k++
            d1[i] = k
            if (i + k - 1 > r) { l = i - k + 1; r = i + k - 1 }
        }
        l = 0; r = -1
        for (i in 0 until n) {
            var k = if (i > r) 0 else minOf(d2[l + r - i + 1], r - i + 1)
            while (i - k - 1 >= 0 && i + k < n && s[i - k - 1] == s[i + k]) k++
            d2[i] = k
            if (i + k - 1 > r) { l = i - k; r = i + k - 1 }
        }
    }
    /** is s[l until r] a palindrome (l < r) */
    fun isPal(l: Int, r: Int): Boolean {
        val len = r - l
        if (len <= 0) return true
        return if (len % 2 == 1) d1[(l + r) / 2] >= (len + 1) / 2 else d2[(l + r) / 2] >= len / 2
    }
    /** (start, length) of a longest palindromic substring */
    fun longest(): Pair<Int, Int> {
        var bs = 0; var bl = if (n > 0) 1 else 0
        for (i in 0 until n) {
            if (2 * d1[i] - 1 > bl) { bl = 2 * d1[i] - 1; bs = i - d1[i] + 1 }
            if (2 * d2[i] > bl) { bl = 2 * d2[i]; bs = i - d2[i] }
        }
        return bs to bl
    }
}
