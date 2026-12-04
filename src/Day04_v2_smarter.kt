import kotlin.time.measureTime

fun main() {
    fun instructionsFor(barcode: String): Int {
        lengths@ for (length in 1..barcode.length) {
            for (offset in 0..<length) {
                var char = '?'
                for (i in offset until barcode.length step length) {
                    when {
                        /* We can ignore this */
                        barcode[i] == '?' -> {}
                        /* Matches current plan */
                        barcode[i] == char -> {}
                        /* We need to set this char */
                        char == '?' -> {  char = barcode[i] }
                        /* We have a clash, doesn't work */
                        else -> { continue@lengths }
                    }
                }
            }
            return length
        }

        error("This should never happen")
    }

    fun part1(input: List<String>): Int = input.sumOf { instructionsFor(it) }

    fun part2(input: List<String>): Int = part1(listOf(input.joinToString(separator = "")))

    val input = readInput("Day04")

    measureTime {
        val p1 = part1(input)
        check(p1 == 7971)
        println(p1)
    }.let(::println)

    measureTime {
        val p2 = part2(input)
        check(p2 == 1655)
        println(p2)
    }.let(::println)
}
