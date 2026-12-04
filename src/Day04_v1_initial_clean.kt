import kotlin.time.measureTime

fun main() {
    fun validInstructionsExistFor(chunks: List<String>): Boolean {
        val instructions = CharArray(chunks[0].length) { '?' }
        chunks.forEach { chunk ->
            chunk.forEachIndexed { index, ch ->
                when {
                    /* We can ignore this */
                    ch == '?' -> {  }

                    /* Matches current plan */
                    instructions[index] == ch -> {}

                    /* We need to set this char */
                    instructions[index] == '?' -> {  instructions[index] = ch }

                    /* We have a clash, doesn't work */
                    else -> { return false }
                }
            }
        }
        return true
    }

    fun instructionCountFor(barcode: String): Int {
        for (i in 1..barcode.length) {
            if (validInstructionsExistFor(barcode.chunked(i))) return i
        }
        error("This should never happen")
    }

    fun part1(input: List<String>): Int = input.sumOf { instructionCountFor(it) }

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

