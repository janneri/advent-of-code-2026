import util.Grid
import util.Direction
import util.Point
import util.parseSections
import java.util.PriorityQueue

// See puzzle in https://adventofcode.com/2026/day/10

class Day10(input: String) {
    private val inputSections = parseSections(input)
    private val grids = inputSections.map { Grid.of(it) }

    private fun findPath(
        grid: Grid<Char>,
        start: Point,
        shelters: Set<Point>,
        walls: Set<Point>
    ): Map<Point, Int> {
        val distances = mutableMapOf(start to 0)
        val queue = ArrayDeque<Point>().apply { addLast(start) }
        val shelterDistances = mutableMapOf<Point, Int>()

        while (queue.isNotEmpty() && shelterDistances.size < shelters.size) {
            val position = queue.removeFirst()
            val distance = distances.getValue(position)
            if (position in shelters) shelterDistances[position] = distance

            for (direction in Direction.entries) {
                val neighbor = position.move(direction)
                if (neighbor in grid && neighbor !in walls && neighbor !in distances) {
                    distances[neighbor] = distance + 1
                    queue.addLast(neighbor)
                }
            }
        }

        return shelterDistances
    }

    private fun solveRegion(grid: Grid<Char>): ULong {
        val robots = grid.coords().filter { grid[it] == '@' }
        val shelters = grid.coords().filter { grid[it] == 'S' }
        val shelterSet = shelters.toSet()
        val crystals = grid.coords().filter { grid[it] == '#' }.toSet()

        val distances = robots.associateWith { robot ->
            findPath(grid, robot, shelterSet, crystals)
        }

        // Memo key: the robots still to assign and the shelters still available.
        data class AssignmentState(val remainingRobots: List<Point>, val availableShelters: List<Point>)

        val memo = mutableMapOf<AssignmentState, ULong>()
        fun minimumRemainingDistance(remainingRobots: List<Point>, availableShelters: List<Point>): ULong {
            if (remainingRobots.isEmpty()) return 0u // all robots in shelter

            val state = AssignmentState(remainingRobots, availableShelters)
            memo[state]?.let { return it }

            var minimumDistance = ULong.MAX_VALUE
            val robot = remainingRobots.first()
            for (shelter in availableShelters) {
                val distance = distances.getValue(robot)[shelter]
                    ?: continue // unreachable shelter for this robot

                val remainingDistance = minimumRemainingDistance(
                    remainingRobots.drop(1),
                    availableShelters - shelter
                )
                if (remainingDistance == ULong.MAX_VALUE) continue

                minimumDistance = minOf(minimumDistance, distance.toULong() + remainingDistance)
            }

            memo[state] = minimumDistance
            return minimumDistance
        }

        return minimumRemainingDistance(robots, shelters)
    }

    fun part1(): ULong = grids.map { solveRegion(it) }.reduce { a, b -> a * b }
    
    private fun solveBroadcastRegion(grid: Grid<Char>): Int {
        val robots = grid.coords().filter { grid[it] == '@' }.sorted()
        val shelters = grid.coords().filter { grid[it] == 'S' }.sorted()

        // Sorted positions give interchangeable robots a single canonical state.
        data class State(val robotPositions: List<Point>)

        val start = State(robots)
        val goal = State(shelters)

        // Find distance to the nearest shelter from each cell
        val distanceToShelter = mutableMapOf<Point, Int>()
        val shelterQueue = ArrayDeque<Point>()
        shelters.forEach {
            distanceToShelter[it] = 0
            shelterQueue.addLast(it)
        }
        while (shelterQueue.isNotEmpty()) {
            val position = shelterQueue.removeFirst()
            for (direction in Direction.entries) {
                val neighbor = position.move(direction)
                if (neighbor in grid && grid[neighbor] != '#' && neighbor !in distanceToShelter) {
                    distanceToShelter[neighbor] = distanceToShelter.getValue(position) + 1
                    shelterQueue.addLast(neighbor)
                }
            }
        }

        // Each instruction moves a robot by at most one tile, so the farthest robot's
        // distance to a shelter is a lower bound on the remaining instructions.
        fun heuristic(state: State): Int {
            var farthest = 0
            for (position in state.robotPositions) {
                val distance = distanceToShelter[position] ?: return Int.MAX_VALUE
                farthest = maxOf(farthest, distance)
            }
            return farthest
        }

        data class SearchNode(val state: State, val steps: Int, val estimate: Int)
        // A* orders states by steps taken plus the heuristic; retain only the cheapest revisit.
        val queue = PriorityQueue(compareBy<SearchNode> { it.estimate }.thenBy { it.steps })
        val bestDistance = hashMapOf(start to 0)
        queue.add(SearchNode(start, 0, heuristic(start)))

        while (queue.isNotEmpty()) {
            val (state, steps) = queue.remove()
            if (bestDistance[state] != steps) continue
            if (state == goal) return steps

            val positions = state.robotPositions
            for (direction in Direction.entries) {
                // Broadcast the same direction to every robot; blocked robots stay in place.
                val nextPositions = positions.map { position ->
                    val neighbor = position.move(direction)
                    if (neighbor in grid && grid[neighbor] != '#') neighbor else position
                }.sorted()
                // Collided robots can never separate again, so this state cannot reach the goal.
                if (nextPositions.indices.any { it > 0 && nextPositions[it] == nextPositions[it - 1] }) continue

                val next = State(nextPositions)
                val nextSteps = steps + 1
                if (nextSteps < (bestDistance[next] ?: Int.MAX_VALUE)) {
                    bestDistance[next] = nextSteps
                    queue.add(SearchNode(next, nextSteps, nextSteps + heuristic(next)))
                }
            }
        }
        error("No solution")
    }

    fun part2(): Int {
        // Regions are independent, so multiply their minimum instruction counts.
        return grids.map { solveBroadcastRegion(it) }.reduce { a, b -> a * b }
    }
}