// =============================================================================
//  Kotlin CP template — INTERACTIVE problems
//  Same reader as Main.kt, but output goes through println + flush on every query.
// =============================================================================
@file:Suppress("NOTHING_TO_INLINE", "unused")

import java.io.*
import java.util.*
import kotlin.math.*

fun solve() {
    val n = int()
    // binary search example: find hidden x in [1, n]
    var lo = 1; var hi = n
    while (lo < hi) {
        val mid = (lo + hi) / 2
        if (ask(mid) == "<") hi = mid else lo = mid + 1
    }
    answer(lo)
}

/** Prints "? args", flushes, and returns the judge's reply token. Exits on "-1" (judge says WA). */
fun ask(vararg args: Any): String {
    val sb = StringBuilder("?")
    for (a in args) sb.append(' ').append(a)
    println(sb); System.out.flush()
    val r = str()
    if (r == "-1") { System.out.flush(); kotlin.system.exitProcess(0) }
    return r
}
fun askInt(vararg args: Any): Int = ask(*args).toInt()
fun answer(vararg args: Any) {
    val sb = StringBuilder("!")
    for (a in args) sb.append(' ').append(a)
    println(sb); System.out.flush()
}

fun main() {
    repeat(int()) { solve() }
}

// The reader is safe for interactive use: stream.read() returns as soon as some bytes are available.
var inp = FastReader(System.`in`)
inline fun int(): Int = inp.int()
inline fun long(): Long = inp.long()
inline fun str(): String = inp.token()
fun ints(n: Int): IntArray = IntArray(n) { inp.int() }

class FastReader(private val stream: InputStream) {
    private val buf = ByteArray(1 shl 16)
    private var len = 0
    private var ptr = 0
    private fun read(): Int {
        if (ptr == len) { len = stream.read(buf, 0, buf.size); ptr = 0; if (len <= 0) { len = 0; return -1 } }
        return buf[ptr++].toInt() and 0xff
    }
    private fun skip(): Int { var c = read(); while (c in 0..32) c = read(); return c }
    fun int(): Int = long().toInt()
    fun long(): Long {
        var c = skip(); var neg = false
        if (c == '-'.code) { neg = true; c = read() }
        var r = 0L
        while (c >= '0'.code && c <= '9'.code) { r = r * 10 + (c - '0'.code); c = read() }
        return if (neg) -r else r
    }
    fun token(): String { val sb = StringBuilder(); var c = skip(); while (c > 32) { sb.append(c.toChar()); c = read() }; return sb.toString() }
}
