fun main() {

    fun part1(input: List<String>): Int {
        val width = input[0].length
        val height = input.size

        var squares = 0
        for (i in 0..<height) {
            for (j in 0..<width) {
                if (input[i][j] == '#') {
                    for (size in 1..<minOf(width - j, height - i)) {
                        if (input[i + size][j] == '#' && input[i][j + size] == '#' && input[i + size][j + size] == '#') {
                            squares++
                        }
                    }
                }
            }
        }
        return squares
    }

    fun part2(input: List<String>): Int {
        val width = input[0].length
        val height = input.size

        fun isTree(y: Int, x: Int): Boolean {
            return y in 0..<height && x in 0..<width && input[y][x] == '#'
        }

        var squares = 0
        for (i in 0..<height) {
            for (j in 0..<width) {
                if (input[i][j] == '#') {
                    for (dy in 0..height) {
                        for (dx in 0..width) {
                            if (dy == 0 || dx == 0) continue

                            if (isTree(i + dy, j + dx) &&
                                isTree(i + dx, j - dy) &&
                                isTree(i + dy + dx, j + dx - dy)
                            ) {
                                squares++
                            }
                        }
                    }
                }
            }
        }
        return squares + part1(input)
    }

    check(
        part1(
            """
            .....
            .....
            .##..
            .##..
            .....
        """.trimIndent().lines()
        ) == 1
    )

    check(
        part1(
            """
            #...#..
            .......
            ..#...#
            .......
            #...#..
            .......
            ..#...#
        """.trimIndent().lines()
        ) == 2
    )

    check(
        part1(
            """
            #.#.#
            .....
            #.#.#
            .....
            #.#.#
        """.trimIndent().lines()
        ) == 5
    )

    check(
        part1(
            """
            #####
            #####
            #####
            #####
            #####
        """.trimIndent().lines()
        ) == 30
    )


    check(
        part2(
            """
            .#...
            ....#
            .....
            #....
            ...#.
        """.trimIndent().lines()
        ) == 1
    )
    check(
        part2(
            """
            ....#..
            .......
            #......
            .......
            ......#
            .......
            ..#....
        """.trimIndent().lines()
        ) == 1
    )
    check(
        part2(
            """
            ..#....
            ....#..
            .#....#
            ...#...
            #....#.
            ..#....
            ....#..
        """.trimIndent().lines()
        ) == 6
    )
    check(
        part2(
            """
            #.###
            .##.#
            ##.##
            .#.#.
            .##.#
        """.trimIndent().lines()
        ) == 5
    )
    check(
        part2(
            """
            #######
            #######
            #######
            #######
            #######
            #######
            #######
        """.trimIndent().lines()
        ) == 196
    )

    val input = readInput("Day03")
    part1(input).println()
    part2(input).println()
}
