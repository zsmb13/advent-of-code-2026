fun main() {
    fun part1(input: List<String>): Int {
        return input.map { it.toInt() }
            .groupingBy { it }
            .eachCount()
            .toList()
            .sortedByDescending { (_, count) -> count }
            .take(3)
            .let { (x, y, z) ->
                x.first * y.first * z.first
            }
    }

    fun part2(input: List<String>): Int {
        return input.map { it.toInt() }
            .groupingBy { it }
            .eachCount()
            .toList()
            .sortedBy { (_, count) -> count }
            .take(3)
            .let { (x, y, z) ->
                x.first * y.first * z.first
            }
    }

    // Or read a large test input from the `src/Day01_test.txt` file:
    val testInput = readInput("Day01_test")

    val res1 = part1(testInput)
    println(res1)
    check(res1 == 186276)

    val res2 = part2(testInput)
    println(res2)
    check(res2 == 193050)

    // Read the input from the `src/Day01.txt` file.
    val input = readInput("Day01")
    part1(input).println()
    part2(input).println()
}
