// See puzzle in https://adventofcode.com/2026/day/8

class Day08(inputLines: List<String>) {
    private val seed = inputLines[0].substringAfter(": ")
    private val passwordStart = inputLines[1].substringAfter(": ").toLong()
    private val passwordLength = inputLines[2].substringAfter(": ").toInt()

    fun part1(): String = solve(passwordStart - 1)
    fun part2(): String = solve(passwordStart + 100_000_000_000_000 - 1)

    private fun solve(passwordStartIndex: Long): String {
        val passwordEndIndexExclusive = passwordStartIndex + passwordLength

        return buildString(passwordLength) {
            for (index in passwordStartIndex until passwordEndIndexExclusive) {
                append(characterAt(index))
            }
        }
    }

    private fun characterAt(index: Long): Char {
        var currentIndex = index
        while (currentIndex >= seed.length) {
            val step = stepContaining(currentIndex)
            val appendedBlockStart = lengthAfterStep(step - 1)
            currentIndex = 2 * step - 2 - (currentIndex - appendedBlockStart)
        }
        return seed[currentIndex.toInt()]
    }

    private fun stepContaining(index: Long): Long {
        var low = 1L
        var high = 1L
        while (lengthAfterStep(high) <= index) {
            high *= 2
        }

        while (low < high) {
            val middle = low + (high - low) / 2
            if (lengthAfterStep(middle) > index) {
                high = middle
            } else {
                low = middle + 1
            }
        }
        return low
    }

    private fun lengthAfterStep(step: Long): Long =
        seed.length.toLong() + step * (step + 1) / 2
}