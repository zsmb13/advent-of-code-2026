fun main() {

    fun part1(input: List<String>): Int {
        val waypoints = "roygbv"
        var i = 0
        var steps = 0

        val instructions = input[0]
        instructions.forEach { target ->
            do {
                i = (i + 1) % waypoints.length
                steps++
            } while (waypoints[i] != target)
        }

        return steps
    }

    fun part2(input: List<String>): Int {
        val counts = input[0].groupingBy { it }.eachCount()
        val instructions = "r".repeat(counts.getOrDefault('r', 0)) +
                "v".repeat(counts.getOrDefault('v', 0)) +
                "b".repeat(counts.getOrDefault('b', 0)) +
                "g".repeat(counts.getOrDefault('g', 0)) +
                "y".repeat(counts.getOrDefault('y', 0)) +
                "o".repeat(counts.getOrDefault('o', 0))

        return part1(listOf(instructions))
    }

    check(part1(listOf("roygbv")) == 11)
    check(part1(listOf("vbgyor")) == 30)
    check(part1(listOf("vvvvvv")) == 35)

    check(part2(listOf("rybryb")) == 32)
    check(part2(listOf("vrvbvg")) == 33)
    check(part2(listOf("groovyyoyo")) == 55)
    check(part2(listOf("roygbvroygbvroygbv")) == 103)


    val input = readInput("Day02")
    part1(input).println()
    part2(input).println()
}
