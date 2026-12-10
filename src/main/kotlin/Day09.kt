import util.Direction
import util.Direction.*
import util.drawGrid
import util.Grid
import util.Point


class Day09(inputLines: List<String>) {
    private val board = ConnectionGrid(inputLines)

    private val microsecondsPerTrace = mapOf(
        '|' to 2,
        '-' to 3,
        'F' to 5,
        '7' to 7,
        'L' to 11,
        'J' to 13
    )

    fun part1(): Long {
        board.resolve()
        return printTime(board.resolvedTraces())
    }

    fun part2(): Long =
        printTime(board.solveSingleLoop().asSequence())

    private fun printTime(traces: Sequence<Pair<Point, Char>>): Long =
        traces.sumOf { (coord, shape) ->
            val basePrintTime = microsecondsPerTrace[shape] ?: return@sumOf 0L
            basePrintTime * (1L + coord.y + 1000L * coord.x)
        }

    class ConnectionGrid(inputLines: List<String>) {
        enum class ConnectionState { UNKNOWN, ACTIVE, INACTIVE }

        private data class PathEnd(val cell: Point, val length: Int)

        private val grid = Grid.of(inputLines)
        private val candidateDirs = mapOf(
            '|' to setOf(UP, DOWN),
            '-' to setOf(LEFT, RIGHT),
            'F' to setOf(DOWN, RIGHT),
            '7' to setOf(DOWN, LEFT),
            'L' to setOf(UP, RIGHT),
            'J' to setOf(UP, LEFT)
        )

        fun solveSingleLoop(): List<Pair<Point, Char>> {
            val traceCount = grid.coords().count { grid[it] != '#' }
            resolveToFixpoint(traceCount)

            val traces = resolvedTraces().toList()
            check(traces.size == traceCount) {
                "Could only resolve ${traces.size} of $traceCount traces"
            }
            check(traces.isNotEmpty() && loopLength(traces.toMap(), traces.first().first) == traceCount) {
                "Resolved traces do not form one loop"
            }
            return traces
        }

        // Edges at the board edge or beside an obstruction are impossible.
        private val states: MutableMap<Point, MutableMap<Direction, ConnectionState>> =
            grid.coords().filter { grid[it] != '#' }.associateWith { coord ->
                Direction.entries.associateWith { dir ->
                    val neighbor = grid.neighbor(coord, dir)
                    if (neighbor == null || neighbor == '#') {
                        ConnectionState.INACTIVE
                    } else {
                        ConnectionState.UNKNOWN
                    }
                }.toMutableMap()
            }.toMutableMap()

        fun resolve() {
            resolveToFixpoint()
        }

        private fun resolveToFixpoint(traceCount: Int? = null) {
            var pass = 0
            var changed: Boolean
            do {
                changed = tryResolveEachCell()
                if (traceCount != null && rejectShortLoops(traceCount)) changed = true
                if (changed) {
                    pass++
                    println("After resolution pass $pass:")
                    printConnectionGrid()
                }
            } while (changed)
        }

        fun resolvedTraces(): Sequence<Pair<Point, Char>> =
            grid.coords().asSequence().mapNotNull { coord ->
                shapeAt(coord)?.let { coord to it }
            }

        private fun stateOf(coord: Point, direction: Direction): ConnectionState =
            states[coord]?.get(direction) ?: ConnectionState.INACTIVE

        // Keeps the neighbor's mirrored connection in sync.
        private fun setState(coord: Point, direction: Direction, state: ConnectionState): Boolean {
            if (stateOf(coord, direction) == state) return false
            states[coord]?.put(direction, state)
            states[coord.move(direction)]?.put(direction.turnOpposite(), state)
            return true
        }

        private fun directionsWithState(coord: Point, state: ConnectionState): List<Direction> =
            Direction.entries.filter { stateOf(coord, it) == state }

        private fun printConnectionGrid() {
            drawGrid(grid.coords()) { coord ->
                shapeAt(coord) ?: grid[coord] ?: error("Missing grid cell at $coord")
            }
        }

        private fun shapeFor(activeDirs: Set<Direction>): Char =
            candidateDirs.entries.firstOrNull { it.value == activeDirs }?.key ?: '?'

        private fun shapeAt(coord: Point): Char? {
            val cell = grid[coord] ?: error("Missing grid cell at $coord")
            if (cell == '#') return null
            if (cell != '.') return cell

            val activeDirs = directionsWithState(coord, ConnectionState.ACTIVE).toSet()
            return shapeFor(activeDirs).takeIf { it != '?' }
        }

        private fun loopLength(shapes: Map<Point, Char>, start: Point): Int {
            var cell = start
            var incoming: Direction? = null
            var length = 0

            while (true) {
                val directions = candidateDirs[shapes[cell]] ?: return 0
                val backDirection = incoming?.turnOpposite()
                if (backDirection != null && backDirection !in directions) return 0
                val outgoing = if (backDirection == null) {
                    directions.first()
                } else {
                    directions.first { it != backDirection }
                }
                val next = cell.move(outgoing)
                length++
                if (next == start) return length
                if (next !in shapes || length >= shapes.size) return 0
                cell = next
                incoming = outgoing
            }
        }

        // If closing a forced path would leave other traces out of the loop, that edge is impossible.
        private fun rejectShortLoops(traceCount: Int): Boolean {
            var changed = false
            for (start in grid.findCoords('.')) {
                val active = directionsWithState(start, ConnectionState.ACTIVE)
                val unknown = directionsWithState(start, ConnectionState.UNKNOWN)
                if (active.size != 1 || active.size + unknown.size <= 2) continue

                val end = traceEnd(start, active.single()) ?: continue
                val closingDirection = Direction.entries.firstOrNull {
                    end.cell.move(it) == start
                } ?: continue
                if (end.length >= traceCount ||
                    stateOf(end.cell, closingDirection) != ConnectionState.UNKNOWN
                ) {
                    continue
                }
                if (setState(end.cell, closingDirection, ConnectionState.INACTIVE)) changed = true
            }
            return changed
        }

        // Follow active edges through resolved cells until the path reaches another damaged tile.
        private fun traceEnd(start: Point, firstDirection: Direction): PathEnd? {
            var cell = start
            var direction = firstDirection
            var length = 1
            val seen = mutableSetOf(start)

            while (true) {
                val next = cell.move(direction)
                if (grid[next] == null || grid[next] == '#' || !seen.add(next)) return null
                length++

                val active = directionsWithState(next, ConnectionState.ACTIVE)
                val backDirection = direction.turnOpposite()
                if (backDirection !in active) return null
                if (active.size == 1) {
                    return if (grid[next] == '.') PathEnd(next, length) else null
                }
                if (active.size != 2) return null

                direction = active.single { it != backDirection }
                cell = next
            }
        }

        private fun tryResolveEachCell(): Boolean {
            var changed = false
            grid.coords().filter { grid[it] != '#' }.forEach { coord ->
                val dirs = candidateDirs[grid[coord]]
                if (dirs != null) {
                    if (applyState(coord, dirs, ConnectionState.ACTIVE)) changed = true
                    if (applyState(coord, Direction.entries - dirs, ConnectionState.INACTIVE)) changed = true
                } else {
                    val active = directionsWithState(coord, ConnectionState.ACTIVE)
                    val inactive = directionsWithState(coord, ConnectionState.INACTIVE)
                    val undecided = Direction.entries - active.toSet() - inactive.toSet()
                    // Two active edges, or two inactive edges, force the remaining directions.
                    val forcedState = when {
                        active.size == 2 -> ConnectionState.INACTIVE
                        inactive.size == 2 -> ConnectionState.ACTIVE
                        else -> null
                    }
                    if (forcedState != null && applyState(coord, undecided, forcedState)) changed = true
                }
            }
            return changed
        }

        private fun applyState(
            coord: Point,
            directions: Iterable<Direction>,
            state: ConnectionState
        ): Boolean = directions.fold(false) { changed, direction ->
            setState(coord, direction, state) || changed
        }
    }
}