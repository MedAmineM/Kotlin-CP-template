// =============================================================================
//  EDIT ME: obviously-correct slow solution. It shares the template's reader/writer, so use int(), long(),
//  ints(n), out.println(...) exactly as in Main.kt. Must read the WHOLE input (all test cases).
// =============================================================================
object Brute {
    fun run() {
        repeat(int()) {
            val n = int()
            val a = ints(n)
            var s = 0L
            for (x in a) s += x
            out.println(s)
        }
    }
}
