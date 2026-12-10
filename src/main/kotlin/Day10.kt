import util.Grid
import util.Direction
import util.Point
import util.parseSections
import java.util.PriorityQueue

// See puzzle in https://adventofcode.com/2026/day/10

class Day10(input: String) {
    private val inputSections = parseSections(input)
    private val grids = inputSections.map { Grid.of(it) }

    private fun solveRegion(grid: Grid<Char>): ULong {
        val robots = grid.coords().filter { grid[it] == '@' }
        val shelters = grid.coords().filter { grid[it] == 'S' }
        val crystals = grid.coords().filter { grid[it] == '#' }.toSet()

        // Compute the shortest path from each robot to each shelter
        val paths = buildMap {
            robots.forEach { robot ->
                shelters.forEach { shelter ->
                    grid.findPath(robot, shelter, crystals)?.let { path ->
                        put(robot to shelter, path)
                    }
                }
            }
        }

        // Use a recursive function to find the minimum total distance
        fun findMinDistance(remainingRobots: List<Int>, remainingShelters: List<Int>, currentDistance: ULong): ULong {
            if (remainingRobots.isEmpty()) return currentDistance

            var minDistance = ULong.MAX_VALUE
            for (i in remainingRobots.indices) {
                for (j in remainingShelters.indices) {
                    val path = paths[robots[remainingRobots[i]] to shelters[remainingShelters[j]]]
                    if (path == null) continue // No path exists
                    val newDistance = currentDistance + path.size.toULong() - 1u
                    val newRemainingRobots = remainingRobots.toMutableList().apply { removeAt(i) }
                    val newRemainingShelters = remainingShelters.toMutableList().apply { removeAt(j) }
                    minDistance = minOf(minDistance, findMinDistance(newRemainingRobots, newRemainingShelters, newDistance))
                }
            }
            return minDistance
        }

        return findMinDistance(robots.indices.toList(), shelters.indices.toList(), 0u)
    }

    fun part1(): ULong = grids.map { solveRegion(it) }.reduce { a, b -> a * b }
    
    private fun solveBroadcastRegion(grid: Grid<Char>): Int {
        val robots = grid.coords().filter { grid[it] == '@' }
        val shelters = grid.coords().filter { grid[it] == 'S' }
            .map { it.y * grid.width + it.x }
            .sorted()

        val nextPosition = Array(grid.width * grid.height) { position ->
            val point = Point(position % grid.width, position / grid.width)
            IntArray(Direction.entries.size) { directionIndex ->
                val neighbor = point.move(Direction.entries[directionIndex])
                if (grid[neighbor] != null && grid[neighbor] != '#') {
                    neighbor.y * grid.width + neighbor.x
                } else {
                    position
                }
            }
        }

        data class State(val positions: List<Int>)

        val start = State(robots.map { it.y * grid.width + it.x }.sorted())
        val goal = State(shelters)
        val distanceToShelter = IntArray(grid.width * grid.height) { Int.MAX_VALUE }
        val shelterQueue = ArrayDeque<Int>()
        shelters.forEach {
            distanceToShelter[it] = 0
            shelterQueue.addLast(it)
        }
        while (shelterQueue.isNotEmpty()) {
            val position = shelterQueue.removeFirst()
            for (direction in Direction.entries.indices) {
                val neighbor = nextPosition[position][direction]
                if (neighbor != position && distanceToShelter[neighbor] == Int.MAX_VALUE) {
                    distanceToShelter[neighbor] = distanceToShelter[position] + 1
                    shelterQueue.addLast(neighbor)
                }
            }
        }

        fun heuristic(state: State): Int {
            var total = 0
            var farthest = 0
            for (position in state.positions) {
                val distance = distanceToShelter[position]
                if (distance == Int.MAX_VALUE) return Int.MAX_VALUE
                total += distance
                farthest = maxOf(farthest, distance)
            }
            return maxOf(farthest, (total + robots.size - 1) / robots.size)
        }

        data class SearchNode(val state: State, val steps: Int, val estimate: Int)
        val queue = PriorityQueue(compareBy<SearchNode> { it.estimate }.thenBy { it.steps })
        val bestDistance = hashMapOf(start to 0)
        queue.add(SearchNode(start, 0, heuristic(start)))

        while (queue.isNotEmpty()) {
            val (state, steps) = queue.remove()
            if (bestDistance[state] != steps) continue
            if (state == goal) return steps

            val positions = state.positions
            for (direction in Direction.entries.indices) {
                val nextPositions = positions.map { nextPosition[it][direction] }.sorted()
                if (nextPositions.indices.any { it > 0 && nextPositions[it] == nextPositions[it - 1] }) continue

                val next = State(nextPositions)
                val nextSteps = steps + 1
                if (nextSteps < (bestDistance[next] ?: Int.MAX_VALUE)) {
                    bestDistance[next] = nextSteps
                    queue.add(SearchNode(next, nextSteps, nextSteps + heuristic(next)))
                }
            }
        }

        error("No broadcast instruction sequence places every robot in a separate shelter")
    }

    fun part2(): Int {
        // A* searches canonical joint positions; the heuristic lower-bounds remaining moves
        // by each robot's distance to its nearest shelter, so the first goal is optimal.
        return grids.map { solveBroadcastRegion(it) }.reduce { a, b -> a * b }
    }
}