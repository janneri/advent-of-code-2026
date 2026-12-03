class Day02(val input: String) {
    private val colors = "roygbv"
    private val distanceMap = buildMap {
        colors.forEachIndexed { fromIdx, from ->
            (1..colors.length).forEach { dist ->
                val toIndex = (fromIdx + dist) % colors.length
                put(from to colors[toIndex], dist)
            }
        }
    }

    fun part1(): Int =
        ("r$input").zipWithNext().sumOf { (from, to) ->
            distanceMap.getValue(from to to)
        }
    
    fun part2(): Int {
        val remaining = input.toMutableList()
        var current = 'r'
        var total = 0

        while (remaining.isNotEmpty()) {
            val next = remaining.maxBy { distanceMap.getValue(current to it) }
            total += distanceMap.getValue(current to next)
            remaining.remove(next)
            current = next
        }

        return total
    }
}