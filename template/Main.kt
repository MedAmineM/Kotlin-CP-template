// =============================================================================
//  Kotlin CP template  —  https://github.com/MedAmineM/kotlin-cp-template
//  Paste library snippets from lib/ at the bottom (they are all namespaced and
//  can coexist with each other and with this file).
// =============================================================================
@file:Suppress("NOTHING_TO_INLINE", "unused", "UNUSED_PARAMETER", "NAME_SHADOWING", "UNUSED_VARIABLE")

import java.io.*
import java.util.*
import kotlin.math.*

const val MOD = 998_244_353L
// const val MOD = 1_000_000_007L
const val INF = 0x3f3f3f3f                // ~1.06e9, INF + INF fits in Int
const val LINF = 0x3f3f3f3f3f3f3f3fL      // ~4.6e18, LINF + LINF overflows! use LINF/2 if adding

fun solve() {
    val n = int()
    val a = ints(n)

    out.println(a.sum())
}

// Called once per process. Multi-test by default; for single test use: solve()
fun run() {
    repeat(int()) { solve() }
}

// =============================================================================
//  Entry point: runs on a thread with a 512 MB stack (deep recursion is safe)
//  and re-throws any exception so the judge reports RE, not WA.
// =============================================================================
fun main() {
    var err: Throwable? = null
    val th = Thread(null, {
        try { run() } catch (e: Throwable) { err = e } finally { out.flush() }
    }, "solve", 1L shl 29)
    th.start(); th.join()
    err?.let { throw it }
}

// ----------------------------------------------------------------------------- input
var inp = FastReader(System.`in`)
var out = FastWriter(System.out)

inline fun int(): Int = inp.int()
inline fun long(): Long = inp.long()
inline fun double(): Double = inp.double()
inline fun str(): String = inp.token()
inline fun chars(): CharArray = inp.chars()
inline fun line(): String = inp.line()
fun ints(n: Int): IntArray = IntArray(n) { inp.int() }
fun longs(n: Int): LongArray = LongArray(n) { inp.long() }
fun ints1(n: Int): IntArray = IntArray(n) { inp.int() - 1 }        // 1-indexed input -> 0-indexed
fun doubles(n: Int): DoubleArray = DoubleArray(n) { inp.double() }
fun grid(n: Int): Array<CharArray> = Array(n) { inp.chars() }

/** Reads m edges "u v" (1-indexed) into 0-indexed arrays. */
fun edges(m: Int): Pair<IntArray, IntArray> {
    val us = IntArray(m); val vs = IntArray(m)
    for (i in 0 until m) { us[i] = int() - 1; vs[i] = int() - 1 }
    return us to vs
}

/** Reads a tree given as n-1 edges and returns (us, vs). */
fun treeEdges(n: Int) = edges(n - 1)

// ----------------------------------------------------------------------------- output
fun yn(b: Boolean) { out.println(if (b) "YES" else "NO") }
fun IntArray.print(sep: Char = ' ') { for (i in indices) { if (i > 0) out.print(sep); out.print(this[i]) }; out.println() }
fun LongArray.print(sep: Char = ' ') { for (i in indices) { if (i > 0) out.print(sep); out.print(this[i]) }; out.println() }
fun Iterable<*>.print(sep: Char = ' ') { var f = true; for (x in this) { if (!f) out.print(sep); f = false; out.print(x.toString()) }; out.println() }
/** Locale-safe fixed-point formatting (a French/Moroccan locale would print a comma!). */
fun fmt(x: Double, digits: Int = 10): String = String.format(Locale.US, "%.${digits}f", x)

// ----------------------------------------------------------------------------- debug
// Run locally with env LOCAL=1 to see dbg() output on stderr. Silent on the judge.
val LOCAL = System.getenv("LOCAL") != null
fun dbg(vararg xs: Any?) { if (LOCAL) System.err.println(xs.joinToString(" ") { show(it) }) }
fun show(x: Any?): String = when (x) {
    is IntArray -> x.contentToString(); is LongArray -> x.contentToString()
    is BooleanArray -> x.contentToString(); is CharArray -> String(x)
    is DoubleArray -> x.contentToString(); is Array<*> -> x.joinToString(", ", "[", "]") { show(it) }
    is Iterable<*> -> x.joinToString(", ", "[", "]") { show(it) }
    else -> x.toString()
}

// ----------------------------------------------------------------------------- math
fun gcd(a: Long, b: Long): Long { var x = abs(a); var y = abs(b); while (y != 0L) { val t = x % y; x = y; y = t }; return x }
fun gcd(a: Int, b: Int): Int = gcd(a.toLong(), b.toLong()).toInt()
fun lcm(a: Long, b: Long): Long = a / gcd(a, b) * b
fun powMod(b: Long, e: Long, m: Long = MOD): Long {
    var r = 1L % m; var x = ((b % m) + m) % m; var k = e
    while (k > 0) { if (k and 1L == 1L) r = r * x % m; x = x * x % m; k = k shr 1 }
    return r
}
fun invMod(a: Long, m: Long = MOD): Long = powMod(a, m - 2, m)   // m prime
inline fun Long.md(m: Long = MOD): Long = Math.floorMod(this, m)
fun floorDiv(a: Long, b: Long): Long = Math.floorDiv(a, b)
fun ceilDiv(a: Long, b: Long): Long = -Math.floorDiv(-a, b)
/** Exact floor(sqrt(x)) for 0 <= x <= Long.MAX_VALUE (Math.sqrt alone can be off by one). */
fun isqrt(x: Long): Long {
    var r = sqrt(x.toDouble()).toLong()
    while (r > 0 && r > x / r) r--
    while ((r + 1) <= x / (r + 1)) r++
    return r
}
fun Boolean.toInt() = if (this) 1 else 0
inline fun Int.bit(i: Int): Boolean = (this shr i) and 1 == 1
inline fun Long.bit(i: Int): Boolean = (this shr i) and 1L == 1L
fun pack(a: Int, b: Int): Long = (a.toLong() shl 32) or (b.toLong() and 0xffffffffL)
fun hi(p: Long): Int = (p shr 32).toInt()
fun lo(p: Long): Int = p.toInt()

// ----------------------------------------------------------------------------- arrays
/** Shuffle before sorting primitives: Arrays.sort(int[]) is a quicksort that can be hacked. */
fun IntArray.safeSort() { shuffle(); sort() }
fun LongArray.safeSort() { shuffle(); sort() }
/** First index i in [from, to) with a[i] >= x (array sorted ascending). */
fun IntArray.lowerBound(x: Int, from: Int = 0, to: Int = size): Int { var l = from; var r = to; while (l < r) { val m = (l + r) ushr 1; if (this[m] < x) l = m + 1 else r = m }; return l }
fun IntArray.upperBound(x: Int, from: Int = 0, to: Int = size): Int { var l = from; var r = to; while (l < r) { val m = (l + r) ushr 1; if (this[m] <= x) l = m + 1 else r = m }; return l }
fun LongArray.lowerBound(x: Long, from: Int = 0, to: Int = size): Int { var l = from; var r = to; while (l < r) { val m = (l + r) ushr 1; if (this[m] < x) l = m + 1 else r = m }; return l }
fun LongArray.upperBound(x: Long, from: Int = 0, to: Int = size): Int { var l = from; var r = to; while (l < r) { val m = (l + r) ushr 1; if (this[m] <= x) l = m + 1 else r = m }; return l }
fun IntArray.prefix(): LongArray { val p = LongArray(size + 1); for (i in indices) p[i + 1] = p[i] + this[i]; return p }
fun LongArray.prefix(): LongArray { val p = LongArray(size + 1); for (i in indices) p[i + 1] = p[i] + this[i]; return p }
/** Smallest x in [lo, hi) with p(x) true, assuming p is monotone false..true; returns hi if none. */
inline fun firstTrue(lo: Long, hi: Long, p: (Long) -> Boolean): Long { var l = lo; var r = hi; while (l < r) { val m = l + (r - l) / 2; if (p(m)) r = m else l = m + 1 }; return l }
inline fun firstTrue(lo: Int, hi: Int, p: (Int) -> Boolean): Int { var l = lo; var r = hi; while (l < r) { val m = l + (r - l) / 2; if (p(m)) r = m else l = m + 1 }; return l }

val DX = intArrayOf(1, 0, -1, 0, 1, 1, -1, -1)
val DY = intArrayOf(0, 1, 0, -1, 1, -1, 1, -1)

// ----------------------------------------------------------------------------- fast IO
class FastReader(private val stream: InputStream) {
    private val buf = ByteArray(1 shl 16)
    private var len = 0
    private var ptr = 0
    private fun read(): Int {
        if (ptr == len) { len = stream.read(buf, 0, buf.size); ptr = 0; if (len <= 0) { len = 0; return -1 } }
        return buf[ptr++].toInt() and 0xff
    }
    private fun skip(): Int { var c = read(); while (c in 0..32) c = read(); return c }
    fun int(): Int {
        var c = skip(); var neg = false
        if (c == '-'.code) { neg = true; c = read() }
        var r = 0
        while (c >= '0'.code && c <= '9'.code) { r = r * 10 + (c - '0'.code); c = read() }
        return if (neg) -r else r
    }
    fun long(): Long {
        var c = skip(); var neg = false
        if (c == '-'.code) { neg = true; c = read() }
        var r = 0L
        while (c >= '0'.code && c <= '9'.code) { r = r * 10 + (c - '0'.code); c = read() }
        return if (neg) -r else r
    }
    fun double(): Double = token().toDouble()
    fun token(): String { val sb = StringBuilder(); var c = skip(); while (c > 32) { sb.append(c.toChar()); c = read() }; return sb.toString() }
    fun chars(): CharArray = token().toCharArray()
    /** Rest of the current line (without '\n' / '\r'). */
    fun line(): String {
        val sb = StringBuilder(); var c = read()
        while (c != -1 && c != '\n'.code) { if (c != '\r'.code) sb.append(c.toChar()); c = read() }
        return sb.toString()
    }
}

class FastWriter(private val stream: OutputStream) {
    private val buf = ByteArray(1 shl 16)
    private var pos = 0
    private val tmp = ByteArray(20)
    private fun ensure(k: Int) { if (pos + k > buf.size) { stream.write(buf, 0, pos); pos = 0 } }
    fun print(c: Char): FastWriter { ensure(1); buf[pos++] = c.code.toByte(); return this }
    fun print(s: String): FastWriter { for (i in s.indices) print(s[i]); return this }
    fun print(s: CharArray): FastWriter { for (ch in s) print(ch); return this }
    fun print(x: Int): FastWriter = print(x.toLong())
    fun print(x: Long): FastWriter {
        if (x == Long.MIN_VALUE) return print("-9223372036854775808")
        var v = x; ensure(20)
        if (v < 0) { buf[pos++] = '-'.code.toByte(); v = -v }
        if (v == 0L) { buf[pos++] = '0'.code.toByte(); return this }
        var n = 0
        while (v > 0) { tmp[n++] = ('0'.code + (v % 10).toInt()).toByte(); v /= 10 }
        while (n > 0) buf[pos++] = tmp[--n]
        return this
    }
    fun print(x: Double): FastWriter = print(fmt(x))
    fun print(x: Boolean): FastWriter = print(x.toString())
    fun print(x: Any?): FastWriter = print(x.toString())
    fun println(): FastWriter = print('\n')
    fun println(x: Int): FastWriter = print(x).print('\n')
    fun println(x: Long): FastWriter = print(x).print('\n')
    fun println(x: Char): FastWriter = print(x).print('\n')
    fun println(x: String): FastWriter = print(x).print('\n')
    fun println(x: CharArray): FastWriter = print(x).print('\n')
    fun println(x: Double): FastWriter = print(x).print('\n')
    fun println(x: Boolean): FastWriter = print(x).print('\n')
    fun println(x: Any?): FastWriter = print(x).print('\n')
    /** Space-separated values on one line. */
    fun line(vararg xs: Any?): FastWriter { for (i in xs.indices) { if (i > 0) print(' '); print(xs[i].toString()) }; return println() }
    fun flush() { stream.write(buf, 0, pos); pos = 0; stream.flush() }
}

// ============================================================================= library
