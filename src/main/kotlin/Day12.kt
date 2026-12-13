import util.*
import java.util.PriorityQueue

class Day12(input: String) {
    val roomInputs = parseSectionsToText(input, "\n\n\n")
    val rooms = roomInputs.map { Room.parse(parseSections(it)) }
    private val roomsById = rooms.associateBy { it.id }

    data class Room(val id: Char, val recursiveGrid: Grid<Char>, val grid: Grid<Char>) {
        private fun centerPort(grid: Grid<*>, direction: Direction): Point = when (direction) {
            Direction.UP -> Point(grid.width / 2, 0)
            Direction.RIGHT -> Point(grid.lastX(), grid.height / 2)
            Direction.DOWN -> Point(grid.width / 2, grid.lastY())
            Direction.LEFT -> Point(0, grid.height / 2)
        }

        // Mundane grids use physical doors; recursive grids use center-side ports for route queries.
        val mundaneDoors = Direction.entries.associateWith { centerPort(grid, it) }
        val recursivePorts = Direction.entries.associateWith { centerPort(recursiveGrid, it) }

        val floors = grid.findCoords('.').toSet()

        val distMap: Map<Pair<Direction, Direction>, Int> = buildMap {
            mundaneDoors.forEach { (startDirection, start) ->
                val distances = mutableMapOf(start to 0)
                val queue = ArrayDeque<Point>().apply { addLast(start) }

                while (queue.isNotEmpty()) {
                    val current = queue.removeFirst()
                    val nextDistance = distances.getValue(current) + 1
                    current.neighbors()
                        .filter { it in floors && it !in distances }
                        .forEach { neighbor ->
                            distances[neighbor] = nextDistance
                            queue.addLast(neighbor)
                        }
                }

                mundaneDoors.forEach { (destinationDirection, destination) ->
                        distances[destination]?.let { distance ->
                            put(startDirection to destinationDirection, distance)
                        }
                }
            }
        }

        companion object {
            fun parse(input: List<List<String>>): Room {
                val id = input[0][0][6]
                val recursiveGrid = Grid.of(input[1])
                val grid = Grid.of(input[2])
                return Room(id, recursiveGrid, grid)
            }
        }
    }

    data class RouteKey(
        val depth: Int,
        val roomId: Char,
        val entry: Direction,
        val exit: Direction
    )

    private data class SearchState(val point: Point, val going: Direction)
    private data class SearchNode(val state: SearchState, val cost: Long)

    private val routeMemo = mutableMapOf<RouteKey, Long?>()

    fun recursiveDist(routeKey: RouteKey): Long? {
        if (routeMemo.containsKey(routeKey)) return routeMemo[routeKey]

        val room = roomsById.getValue(routeKey.roomId)
        if (routeKey.depth == 0) { // At depth zero, this room is deployed in mundane mode.
            val distance = room.distMap[routeKey.entry to routeKey.exit]?.toLong()
            routeMemo[routeKey] = distance
            return distance
        }

        val recursiveGrid = room.recursiveGrid
        val start = room.recursivePorts.getValue(routeKey.entry) // Start at the center port on the entry side.
        val end = room.recursivePorts.getValue(routeKey.exit) // Reach the center port on the exit side.
        val startState = SearchState(start, routeKey.entry.turnOpposite())
        val distances = mutableMapOf(startState to 0L) // Best known cost to each point-and-arrival-direction state.
        val queue = PriorityQueue<SearchNode>(compareBy { it.cost }).apply {
            add(SearchNode(startState, 0L))
        }
        var best: Long? = null

        while (queue.isNotEmpty()) {
            val (state, currentCost) = queue.remove()

            val childId = recursiveGrid[state.point]!! // The child room occupying the current recursive-grid tile.
            val childEntry = state.going.turnOpposite() // The side of that child through which we entered.

            if (state.point == end) {
                // Ask the child for entry-to-exit cost.
                recursiveDist(
                    RouteKey(routeKey.depth - 1, childId, childEntry, routeKey.exit)
                )?.let { exitCost -> // Only form a complete route if the child has a connecting path.
                    val candidate = currentCost + exitCost
                    best = minOf(best ?: Long.MAX_VALUE, candidate) // Keep the cheapest completed route.
                }
            }

            for (direction in Direction.entries) { // Consider moving to each adjacent child-room tile.
                if (direction == childEntry) continue // Do not turn straight back through the doorway we entered.

                val nextPoint = state.point.move(direction) // Candidate neighboring tile in the recursive grid.
                if (nextPoint !in recursiveGrid) continue

                // First cross the current child from its entry to this exit side; then step into the neighbor.
                val childCost = recursiveDist(
                    RouteKey(routeKey.depth - 1, childId, childEntry, direction)
                ) ?: continue // Ignore this move if that child has no route between these sides.
                val nextCost = currentCost + childCost + 1 // Add child traversal cost and one step between room doors.
                val nextState = SearchState(nextPoint, direction)

                if (nextCost >= (distances[nextState] ?: Long.MAX_VALUE)) continue // Keep only improvements.
                distances[nextState] = nextCost // Record the improved cost for this point and arrival direction.
                queue.add(SearchNode(nextState, nextCost))
            }
        }

        routeMemo[routeKey] = best
        return best
    }

    fun part1(): Long = recursiveDist(RouteKey(9, 'T', Direction.LEFT, Direction.RIGHT))!!

}