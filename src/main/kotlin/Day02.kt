class Day02(val input: String) {
    private val pattern = "roygbv"
    private val distanceMap = buildMap {
        pattern.forEachIndexed { fromIndex, from ->
            (1..pattern.length).forEach { distance ->
                val toIndex = (fromIndex + distance) % pattern.length
                put(from to pattern[toIndex], distance)
            }
        }
    }
    
    fun part1(): Int {
        var curPos = 'r'
        return input.fold(0) { total, c ->
            val distance = distanceMap.getValue(curPos to c)
            curPos = c
            total + distance
        }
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