class Day01(inputLines: List<String>) {
    val values = inputLines.map { it.toLong() }

    fun part1(): Long = productOfThree(compareByDescending { it.value })

    fun part2(): Long = productOfThree(compareBy { it.value })

    private fun productOfThree(comparator: Comparator<Map.Entry<Long, Int>>): Long =
        values
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedWith(comparator)
            .take(3)
            .map { it.key }
            .reduce { product, value -> product * value }
}