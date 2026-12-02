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
        println(distanceMap)
        var curPos = 'r'
        return input.fold(0) { total, c ->
            val distance = distanceMap.getValue(curPos to c)
            //println("Moving from $curPos to $c, distance = $distance, total = ${total + distance}")
            curPos = c
            total + distance
        }
    }
    
    fun part2(): Int {
        val remaining = input.groupingBy { it }.eachCount().toMutableMap()
        var current = 'r'
        var total = 0

        while (remaining.isNotEmpty()) {
            val next = remaining.keys.maxBy { distanceMap.getValue(current to it) }
            total += distanceMap.getValue(current to next)

            val count = remaining.getValue(next)
            if (count == 1) {
                remaining.remove(next)
            } else {
                remaining[next] = count - 1
            }
            current = next
        }

        return total
    }
}