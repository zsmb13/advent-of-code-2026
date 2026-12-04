fun main() {
// 7:06 start
// 7:13 part 1 done
// 7:14 part 2 done

    fun compatible(chunked: List<String>): Boolean {
        val known = chunked[0].toCharArray()

        chunked.forEach { chunk ->
            chunk.forEachIndexed { index, ch ->
                if (ch == '?') {
                    // All good
                } else if (known[index] == ch) {
                    // All good
                } else if (known[index] == '?') {
                    known[index] = ch
                    // All good
                } else {
                    return false
                }
            }
        }

        return true
    }

    fun instructionsFor(barcode: String): Int {
        for (i in 1..barcode.length) {
            if (compatible(barcode.chunked(i))) {
                return i
            }
        }
        error("this should never happen")
    }

    fun part1(input: List<String>): Int {
        return input.sumOf { instructionsFor(it) }
    }

    fun part2(input: List<String>): Int {
        return part1(listOf(input.joinToString(separator = "")))
    }

    val input = readInput("Day04")
    part1(input).println()
    part2(input).println()
}

