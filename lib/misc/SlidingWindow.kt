/**
 * Name: Sliding Window Min / Max (monotone deque)
 * Category: Misc
 * Tags: sliding window, monotonic queue, deque, window minimum, window maximum
 * Complexity: O(n)
 * Description: `min(a, k)[i]` = min of a[i until i + k] for i in 0..n-k (same for max). Uses an IntArray as deque.
 * Also `MinQueue`: a queue with O(1) amortized push / pop / min (two-stack trick), for two-pointer problems.
 * Usage:
 *   SlidingWindow.min(a, k); SlidingWindow.max(a, k)
 *   val q = SlidingWindow.MinQueue(n); q.push(x); q.pop(); q.min()
 */
object SlidingWindow {
    fun min(a: LongArray, k: Int): LongArray = run(a, k, true)
    fun max(a: LongArray, k: Int): LongArray = run(a, k, false)
    private fun run(a: LongArray, k: Int, isMin: Boolean): LongArray {
        val n = a.size
        if (k > n || k <= 0) return LongArray(0)
        val dq = IntArray(n); var h = 0; var t = 0
        val res = LongArray(n - k + 1)
        for (i in 0 until n) {
            while (t > h && (if (isMin) a[dq[t - 1]] >= a[i] else a[dq[t - 1]] <= a[i])) t--
            dq[t++] = i
            if (dq[h] <= i - k) h++
            if (i >= k - 1) res[i - k + 1] = a[dq[h]]
        }
        return res
    }
    class MinQueue(cap: Int) {
        private val inV = LongArray(cap); private val inM = LongArray(cap); private var ni = 0
        private val outV = LongArray(cap); private val outM = LongArray(cap); private var no = 0
        val size get() = ni + no
        fun push(x: Long) { inV[ni] = x; inM[ni] = if (ni == 0) x else minOf(x, inM[ni - 1]); ni++ }
        fun pop(): Long {
            if (no == 0) while (ni > 0) { val x = inV[--ni]; outV[no] = x; outM[no] = if (no == 0) x else minOf(x, outM[no - 1]); no++ }
            return outV[--no]
        }
        fun min(): Long = when { ni == 0 -> outM[no - 1]; no == 0 -> inM[ni - 1]; else -> minOf(inM[ni - 1], outM[no - 1]) }
    }
}
