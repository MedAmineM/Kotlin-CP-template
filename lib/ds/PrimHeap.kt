/**
 * Name: Primitive Binary Heap (Long key, Int value)
 * Category: Data Structures
 * Tags: priority queue, heap, dijkstra, no boxing, min heap
 * Complexity: O(log n) push / pop, O(1) peek
 * Description: Min-heap of (key: Long, value: Int) pairs in parallel primitive arrays. java.util.PriorityQueue
 * boxes every element and allocates a Pair/array per push; this does not. For a max-heap push -key.
 * Usage:
 *   val pq = PrimHeap()
 *   pq.push(dist, node)
 *   while (pq.isNotEmpty()) { val d = pq.topKey(); val u = pq.topVal(); pq.pop(); ... }
 */
class PrimHeap(cap0: Int = 16) {
    private var k = LongArray(maxOf(cap0, 1))
    private var v = IntArray(maxOf(cap0, 1))
    var size = 0
        private set
    fun isEmpty() = size == 0
    fun isNotEmpty() = size > 0
    fun topKey(): Long = k[0]
    fun topVal(): Int = v[0]
    fun clear() { size = 0 }
    fun push(key: Long, value: Int) {
        if (size == k.size) { k = k.copyOf(size * 2); v = v.copyOf(size * 2) }
        var i = size++
        while (i > 0) {
            val p = (i - 1) shr 1
            if (k[p] <= key) break
            k[i] = k[p]; v[i] = v[p]; i = p
        }
        k[i] = key; v[i] = value
    }
    fun pop() {
        size--
        if (size == 0) return
        val key = k[size]; val value = v[size]
        var i = 0
        while (true) {
            var c = 2 * i + 1
            if (c >= size) break
            if (c + 1 < size && k[c + 1] < k[c]) c++
            if (k[c] >= key) break
            k[i] = k[c]; v[i] = v[c]; i = c
        }
        k[i] = key; v[i] = value
    }
}
