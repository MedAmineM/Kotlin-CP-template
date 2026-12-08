/**
 * Name: Longest Increasing Subsequence
 * Category: Misc
 * Tags: lis, longest increasing subsequence, patience sorting, non-decreasing
 * Complexity: O(n log n)
 * Description: Returns indices of one longest strictly increasing subsequence (or non-decreasing if `strict = false`).
 * Usage:
 *   val idx = LIS.find(a); idx.size   // a: LongArray
 */
object LIS {
    fun find(a: LongArray, strict: Boolean = true): IntArray {
        val n = a.size
        val tailVal = LongArray(n); val tailIdx = IntArray(n); val prev = IntArray(n)
        var len = 0
        for (i in 0 until n) {
            var lo = 0; var hi = len
            while (lo < hi) {
                val m = (lo + hi) ushr 1
                if (if (strict) tailVal[m] < a[i] else tailVal[m] <= a[i]) lo = m + 1 else hi = m
            }
            tailVal[lo] = a[i]; tailIdx[lo] = i
            prev[i] = if (lo > 0) tailIdx[lo - 1] else -1
            if (lo == len) len++
        }
        val res = IntArray(len)
        var cur = if (len > 0) tailIdx[len - 1] else -1
        for (k in len - 1 downTo 0) { res[k] = cur; cur = prev[cur] }
        return res
    }
    fun find(a: IntArray, strict: Boolean = true) = find(LongArray(a.size) { a[it].toLong() }, strict)
}
