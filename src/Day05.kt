fun main() {

    // [*9] [0->3] [/3] [*5] [5] [oct] [1->9] [9] [bksp]
    val ops: List<(String) -> String> = [
        { it.toLong().times(9).toString() },
        { it.replace('0', '3') },
        { it.toLong().div(3).toString() },
        { it.toLong().times(5).toString() },
        { if (it == "0") "5" else it + "5" },
        { it.toLong().toString(8) },
        { it.replace('1', '9') },
        { if (it == "0") "9" else it + "9" },
        { it.dropLast(1).ifEmpty { "0" } },
    ]

    val reached = mutableSetOf("0")
    fun part1(
        current: String,
        remaining: Int,
    ) {
        reached += current
        if (remaining == 0) return

        ops.forEach { op ->
            part1(op(current), remaining - 1)
        }
    }
    part1("0", 3)
    println(reached.sumOf { it.toLong() })


    reached.clear()


    val knownChecked = mutableSetOf<String>()
    fun part2(
        current: String,
    ) {
        reached += current
        if (current in knownChecked) return

        knownChecked += current

        for (op in ops) {
            val nextValue = op(current)
            if (nextValue.length > 4) {
                continue
            }
            part2(nextValue)
        }

    }
    part2("0")
    println(reached.sumOf { it.toLong() })
}