/**
 * Name: IntList / LongList (growable primitive vectors)
 * Category: Misc
 * Tags: vector, dynamic array, arraylist, no boxing, stack, adjacency list
 * Complexity: O(1) amortized add
 * Description: `ArrayList<Int>` boxes every element (16+ bytes each, cache misses, GC). These are the
 * `vector<int>` / `vector<long long>` you want. Also usable as a stack (add / pop / last).
 * Usage:
 *   val v = IntList(); v.add(3); v[0]; v[0] = 5; v.size; v.pop(); v.last(); v.toArray(); v.sort()
 *   val adj = Array(n) { IntList() }; adj[u].add(v); for (i in 0 until adj[u].size) adj[u][i]
 */
class IntList(cap: Int = 8) {
    var a = IntArray(maxOf(cap, 1))
    var size = 0
    fun add(x: Int) { if (size == a.size) a = a.copyOf(size * 2); a[size++] = x }
    operator fun get(i: Int) = a[i]
    operator fun set(i: Int, x: Int) { a[i] = x }
    fun pop(): Int = a[--size]
    fun last(): Int = a[size - 1]
    fun isEmpty() = size == 0
    fun isNotEmpty() = size > 0
    fun clear() { size = 0 }
    fun toArray(): IntArray = a.copyOf(size)
    fun sort() = java.util.Arrays.sort(a, 0, size)
    inline fun forEach(f: (Int) -> Unit) { for (i in 0 until size) f(a[i]) }
    override fun toString() = toArray().contentToString()
}

class LongList(cap: Int = 8) {
    var a = LongArray(maxOf(cap, 1))
    var size = 0
    fun add(x: Long) { if (size == a.size) a = a.copyOf(size * 2); a[size++] = x }
    operator fun get(i: Int) = a[i]
    operator fun set(i: Int, x: Long) { a[i] = x }
    fun pop(): Long = a[--size]
    fun last(): Long = a[size - 1]
    fun isEmpty() = size == 0
    fun isNotEmpty() = size > 0
    fun clear() { size = 0 }
    fun toArray(): LongArray = a.copyOf(size)
    fun sort() = java.util.Arrays.sort(a, 0, size)
    inline fun forEach(f: (Long) -> Unit) { for (i in 0 until size) f(a[i]) }
    override fun toString() = toArray().contentToString()
}
