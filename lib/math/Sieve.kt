/**
 * Name: Linear Sieve (spf, primes, phi, mobius)
 * Category: Math
 * Tags: sieve, eratosthenes, linear sieve, smallest prime factor, totient, mobius, factorize
 * Complexity: O(n) build, O(log x) factorize
 * Description: Smallest prime factor table + list of primes up to n. Euler's phi and Möbius mu tables are built only
 * if requested (each costs 4n bytes). `factor(x)` returns prime factors of x <= n with multiplicity, ascending.
 * Usage:
 *   val sv = Sieve(10_000_000)                    // ~40 MB for spf at 1e7
 *   sv.primes; sv.isPrime(x); sv.factor(x); sv.spf[x]
 *   val sv2 = Sieve(n, withPhi = true, withMu = true); sv2.phi[x]; sv2.mu[x]
 */
class Sieve(val n: Int, withPhi: Boolean = false, withMu: Boolean = false) {
    val spf = IntArray(n + 1)
    val primes: IntArray
    val phi = IntArray(if (withPhi) n + 1 else 0)
    val mu = IntArray(if (withMu) n + 1 else 0)
    init {
        val ps = IntArray(maxOf(16, (n / (Math.log(maxOf(n, 3).toDouble()) - 1.2)).toInt() + 16))
        var pc = 0
        if (withPhi && n >= 1) phi[1] = 1
        if (withMu && n >= 1) mu[1] = 1
        for (i in 2..n) {
            if (spf[i] == 0) {
                spf[i] = i; ps[pc++] = i
                if (withPhi) phi[i] = i - 1
                if (withMu) mu[i] = -1
            }
            var j = 0
            while (j < pc) {
                val p = ps[j]
                if (p > spf[i] || i.toLong() * p > n) break
                val ip = i * p
                spf[ip] = p
                if (p == spf[i]) {
                    if (withPhi) phi[ip] = phi[i] * p
                    if (withMu) mu[ip] = 0
                } else {
                    if (withPhi) phi[ip] = phi[i] * (p - 1)
                    if (withMu) mu[ip] = -mu[i]
                }
                j++
            }
        }
        primes = ps.copyOf(pc)
    }
    fun isPrime(x: Int) = x >= 2 && spf[x] == x
    fun factor(x0: Int): IntArray {
        var x = x0; var c = 0; val tmp = IntArray(32)
        while (x > 1) { tmp[c++] = spf[x]; x /= spf[x] }
        return tmp.copyOf(c)
    }
    /** distinct prime factors */
    fun distinct(x0: Int): IntArray {
        var x = x0; var c = 0; val tmp = IntArray(10)
        while (x > 1) { val p = spf[x]; tmp[c++] = p; while (x % p == 0) x /= p }
        return tmp.copyOf(c)
    }
}
