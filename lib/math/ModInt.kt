/**
 * Name: ModInt (value class)
 * Category: Math
 * Tags: modint, modular arithmetic, mod, operator overloading, inline class
 * Complexity: O(1) per op, O(log e) pow / inv
 * Description: Zero-overhead modular integer: a `@JvmInline value class` compiles to a plain Int in locals and
 * fields, so `a * b + c` reads like math with no allocation. Edit `M` (must be < 2^30 and prime for `inv`).
 * Note: Array<ModInt> / List<ModInt> ARE boxed — for big tables keep an IntArray of `.v` and wrap on use.
 * Usage:
 *   val a = ModInt.of(x); val b = 5.mi
 *   val c = a * b + ModInt.ONE; c.pow(10); c.inv(); a / b; c.v
 */
@JvmInline
value class ModInt(val v: Int) {
    companion object {
        const val M = 998_244_353
        // const val M = 1_000_000_007
        fun of(x: Long): ModInt = ModInt(Math.floorMod(x, M.toLong()).toInt())
        fun of(x: Int): ModInt = ModInt(Math.floorMod(x, M))
        val ZERO = ModInt(0)
        val ONE = ModInt(1)
    }
    operator fun plus(o: ModInt): ModInt { val s = v + o.v; return ModInt(if (s >= M) s - M else s) }
    operator fun minus(o: ModInt): ModInt { val s = v - o.v; return ModInt(if (s < 0) s + M else s) }
    operator fun times(o: ModInt): ModInt = ModInt((v.toLong() * o.v % M).toInt())
    operator fun div(o: ModInt): ModInt = this * o.inv()
    operator fun unaryMinus(): ModInt = ModInt(if (v == 0) 0 else M - v)
    operator fun plus(o: Int): ModInt = this + of(o)
    operator fun minus(o: Int): ModInt = this - of(o)
    operator fun times(o: Int): ModInt = this * of(o)
    fun pow(e0: Long): ModInt {
        var r = 1L; var b = v.toLong(); var e = e0
        if (e < 0) return inv().pow(-e)
        while (e > 0) { if (e and 1L == 1L) r = r * b % M; b = b * b % M; e = e shr 1 }
        return ModInt(r.toInt())
    }
    fun inv(): ModInt = pow(M - 2L)
    override fun toString(): String = v.toString()
}
val Int.mi: ModInt get() = ModInt.of(this)
val Long.mi: ModInt get() = ModInt.of(this)
