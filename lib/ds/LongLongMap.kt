/**
 * Name: Primitive Hash Map (Long -> Long)
 * Category: Data Structures
 * Tags: hashmap, unordered map, anti-hash, splitmix64, open addressing, no boxing, counting
 * Complexity: O(1) expected per operation
 * Description: Open-addressing (linear probing) map with randomized splitmix64 hashing — immune to anti-hash
 * tests and ~3-10x faster than HashMap<Long, Long> because nothing is boxed. Supports removal (backward shift).
 * Iterate with `forEach { k, v -> }` (inline). Use it for Int keys too (just pass Int; it widens).
 * Usage:
 *   val m = LongLongMap()
 *   m[k] = v; m[k]; m.get(k, default); m.add(k, 1); k in m; m.remove(k); m.size; m.forEach { k, v -> }
 */
class LongLongMap(expected: Int = 16) {
    var keys: LongArray; var vals: LongArray; var used: BooleanArray
    private var mask: Int
    var size = 0
        private set
    private val seed = System.nanoTime() xor 0x9E3779B97F4A7C15uL.toLong()
    init {
        var c = 4
        while (c < expected * 2) c = c shl 1
        keys = LongArray(c); vals = LongArray(c); used = BooleanArray(c); mask = c - 1
    }
    private fun h(k: Long): Int {
        var z = k + seed
        z = (z xor (z ushr 30)) * -0x40a7b892e31b1a47L
        z = (z xor (z ushr 27)) * -0x6b2fb644ecceee15L
        return (z xor (z ushr 31)).toInt() and mask
    }
    private fun find(k: Long): Int { var i = h(k); while (used[i] && keys[i] != k) i = (i + 1) and mask; return i }
    private fun rehash() {
        val ok = keys; val ov = vals; val ou = used
        val c = ok.size * 2
        keys = LongArray(c); vals = LongArray(c); used = BooleanArray(c); mask = c - 1; size = 0
        for (i in ok.indices) if (ou[i]) set(ok[i], ov[i])
    }
    operator fun set(k: Long, v: Long) {
        val i = find(k)
        if (!used[i]) {
            used[i] = true; keys[i] = k; size++
            vals[i] = v
            if (size * 2 > keys.size) rehash()
        } else vals[i] = v
    }
    operator fun get(k: Long): Long = get(k, 0L)
    fun get(k: Long, def: Long): Long { val i = find(k); return if (used[i]) vals[i] else def }
    operator fun contains(k: Long): Boolean = used[find(k)]
    /** m[k] += d (missing key counts as 0); returns the new value */
    fun add(k: Long, d: Long): Long {
        val i = find(k)
        if (used[i]) { vals[i] += d; return vals[i] }
        set(k, d); return d
    }
    fun remove(k: Long): Boolean {
        var i = find(k)
        if (!used[i]) return false
        used[i] = false; size--
        var j = (i + 1) and mask
        while (used[j]) {   // backward-shift deletion
            val hj = h(keys[j])
            // move j to i if hj is cyclically outside (i, j]
            val shouldMove = if (i <= j) (hj <= i || hj > j) else (hj <= i && hj > j)
            if (shouldMove) {
                keys[i] = keys[j]; vals[i] = vals[j]; used[i] = true; used[j] = false; i = j
            }
            j = (j + 1) and mask
        }
        return true
    }
    fun clear() { java.util.Arrays.fill(used, false); size = 0 }
    inline fun forEach(f: (Long, Long) -> Unit) { for (i in keys.indices) if (used[i]) f(keys[i], vals[i]) }
}
