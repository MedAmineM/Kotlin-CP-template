/**
 * Name: FFT (complex, doubles)
 * Category: Math
 * Tags: fft, convolution, polynomial multiplication, big integer multiplication, string matching with wildcards
 * Complexity: O(n log n)
 * Description: Exact integer convolution via floating FFT while results stay below ~1e15 (rounding is safe up to
 * roughly |result| · log n < 2^52). For modular products use NTT (NTT.convolutionAnyMod for 1e9+7).
 * Roots are computed directly with cos/sin per index for precision.
 * Usage:
 *   val c = FFT.multiply(a, b)          // LongArray, exact
 *   val d = FFT.multiplyDouble(x, y)    // DoubleArray
 */
object FFT {
    fun fft(re: DoubleArray, im: DoubleArray, invert: Boolean) {
        val n = re.size
        var j = 0
        for (i in 1 until n) {
            var bit = n shr 1
            while (j and bit != 0) { j = j xor bit; bit = bit shr 1 }
            j = j xor bit
            if (i < j) { var t = re[i]; re[i] = re[j]; re[j] = t; t = im[i]; im[i] = im[j]; im[j] = t }
        }
        val cr = DoubleArray(maxOf(1, n / 2)); val ci = DoubleArray(maxOf(1, n / 2))
        val sgn = if (invert) -1.0 else 1.0
        for (i in 0 until n / 2) { val ang = 2 * Math.PI * i / n; cr[i] = Math.cos(ang); ci[i] = sgn * Math.sin(ang) }
        var len = 2
        while (len <= n) {
            val half = len shr 1; val step = n / len
            var i = 0
            while (i < n) {
                var k = 0
                for (q in i until i + half) {
                    val wr = cr[k]; val wi = ci[k]
                    val xr = re[q + half] * wr - im[q + half] * wi
                    val xi = re[q + half] * wi + im[q + half] * wr
                    re[q + half] = re[q] - xr; im[q + half] = im[q] - xi
                    re[q] += xr; im[q] += xi
                    k += step
                }
                i += len
            }
            len = len shl 1
        }
        if (invert) for (i in 0 until n) { re[i] = re[i] / n; im[i] = im[i] / n }
    }
    fun multiplyDouble(a: DoubleArray, b: DoubleArray): DoubleArray {
        if (a.isEmpty() || b.isEmpty()) return DoubleArray(0)
        val rs = a.size + b.size - 1
        var n = 1
        while (n < rs) n = n shl 1
        // pack a into real part and b into imaginary part: one forward FFT instead of two
        val re = DoubleArray(n); val im = DoubleArray(n)
        for (i in a.indices) re[i] = a[i]
        for (i in b.indices) im[i] = b[i]
        fft(re, im, false)
        // (a*b) = (z^2 - conj(z(-x))^2) / 4i  ->  compute P[i] = z[i]^2 - conj(z[n-i])^2, result = P / (4i)
        val pr = DoubleArray(n); val pi = DoubleArray(n)
        for (i in 0 until n) {
            val jj = (n - i) and (n - 1)
            val ar = re[i]; val ai = im[i]; val br = re[jj]; val bi = -im[jj]
            val z2r = ar * ar - ai * ai; val z2i = 2 * ar * ai
            val c2r = br * br - bi * bi; val c2i = 2 * br * bi
            val dr = z2r - c2r; val di = z2i - c2i
            pr[i] = di / 4; pi[i] = -dr / 4          // divide by 4i
        }
        fft(pr, pi, true)
        return pr.copyOf(rs)
    }
    fun multiply(a: LongArray, b: LongArray): LongArray {
        val r = multiplyDouble(DoubleArray(a.size) { a[it].toDouble() }, DoubleArray(b.size) { b[it].toDouble() })
        return LongArray(r.size) { Math.round(r[it]) }
    }
}
