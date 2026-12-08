// Runs every brute-force test. Build & run with:  ./scripts/test.sh
val TESTS: List<Pair<String, () -> Unit>> = listOf(
    "DSU" to DSTests::dsu, "RollbackDSU" to DSTests::rollbackDsu, "Fenwick" to DSTests::fenwick,
    "FenwickRange" to DSTests::fenwickRange, "Fenwick2D" to DSTests::fenwick2D, "SegTree" to DSTests::segTree,
    "LazySegTree" to DSTests::lazySegTree, "LazySegTreeL" to DSTests::lazySegTreeL,"SegAddMinSum" to DSTests::segAddMinSum, "SegTreeBeats" to DSTests::beats,
    "SparseTable" to DSTests::sparseTable, "PersistentSegTree" to DSTests::persistent, "ImplicitTreap" to DSTests::implicitTreap,
    "OrderedSet" to DSTests::orderedSet, "LiChao" to DSTests::liChao, "Mo" to DSTests::mo, "LongLongMap" to DSTests::longLongMap,
    "PrimHeap" to DSTests::primHeap, "Bitset" to DSTests::bitset, "WaveletMatrix" to DSTests::wavelet, "LinkCutTree" to DSTests::linkCut,

    "Dijkstra" to GraphTests::dijkstra, "BellmanFord" to GraphTests::bellmanFord, "SCC" to GraphTests::scc,
    "TwoSat" to GraphTests::twoSat, "Bridges/BCC" to GraphTests::bridges, "LCA" to GraphTests::lca, "HLD" to GraphTests::hld,
    "CentroidDecomposition" to GraphTests::centroid, "Dinic" to GraphTests::dinic, "Hungarian+MCMF" to GraphTests::hungarianAndMcmf,
    "MCMF vs Dinic" to GraphTests::mcmfVsDinic, "HopcroftKarp" to GraphTests::hopcroftKarp, "GeneralMatching" to GraphTests::generalMatching,
    "EulerPath" to GraphTests::euler, "TopoSort" to GraphTests::topo, "VirtualTree" to GraphTests::virtualTree,

    "ModInt" to MathTests::modInt, "Combinatorics" to MathTests::comb, "NTT" to MathTests::ntt, "FFT" to MathTests::fft,
    "Poly" to MathTests::poly, "Factorization" to MathTests::factor, "Sieve" to MathTests::sieve, "NumberTheory" to MathTests::numberTheory,
    "Matrix" to MathTests::matrix, "Gauss" to MathTests::gauss, "XorBasis" to MathTests::xorBasis, "BerlekampMassey" to MathTests::berlekampMassey,
    "Lagrange" to MathTests::lagrange, "FWHT" to MathTests::fwht,

    "KMP+Z" to StringTests::kmpZ, "Manacher" to StringTests::manacher, "StringHash" to StringTests::hashing,
    "SuffixArray" to StringTests::suffixArray, "SuffixAutomaton" to StringTests::suffixAutomaton, "AhoCorasick" to StringTests::ahoCorasick,
    "Eertree" to StringTests::eertree, "BinaryTrie" to StringTests::binaryTrie, "MinRotation" to StringTests::minRotation,

    "ConvexHull" to GeoTests::hull, "Polygon" to GeoTests::polygon, "Segments" to GeoTests::segments,
    "ClosestPair" to GeoTests::closestPair, "MinEnclosingCircle" to GeoTests::mec,

    "IntList" to MiscTests::lists, "Compress" to MiscTests::compress, "LIS" to MiscTests::lis,
    "SlidingWindow" to MiscTests::sliding, "DPOpt" to MiscTests::dpOpt,
)

fun main(args: Array<String>) {
    val filter = args.firstOrNull()
    var failed = 0
    val th = Thread(null, {
        for ((name, f) in TESTS) {
            if (filter != null && !name.contains(filter, ignoreCase = true)) continue
            val t0 = System.nanoTime()
            try {
                f()
                println("  ok   %-22s %6d ms".format(name, (System.nanoTime() - t0) / 1_000_000))
            } catch (e: Throwable) {
                failed++
                println("  FAIL %-22s %s".format(name, e.toString().take(400)))
                e.stackTrace.take(6).forEach { println("         at $it") }
            }
        }
    }, "tests", 1L shl 28)
    th.start(); th.join()
    println(if (failed == 0) "ALL ${TESTS.size} TEST GROUPS PASSED (${T.checks} checks)" else "$failed TEST GROUP(S) FAILED")
    if (failed > 0) kotlin.system.exitProcess(1)
}
