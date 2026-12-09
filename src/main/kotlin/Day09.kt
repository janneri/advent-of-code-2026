import Day09.ConnectionState.ACTIVE
import Day09.ConnectionState.INACTIVE
import util.Direction
import util.Direction.*
import util.drawGrid
import util.Grid
import util.Point


class Day09(inputLines: List<String>) {
    private val grid = Grid.of(inputLines)
    private val connections = ConnectionGrid(grid)

    enum class ConnectionState { UNKNOWN, ACTIVE, INACTIVE }

    class ConnectionGrid(private val grid: Grid<Char>) {
        // Initialize to Unknown and Inactive:
        private val states: MutableMap<Point, MutableMap<Direction, ConnectionState>> =
            grid.coords().filter { grid[it] != '#' }.associateWith { coord ->
                Direction.entries.associateWith { dir ->
                    val neighbor = grid.neighbor(coord, dir)
                    if (neighbor == null || neighbor == '#') INACTIVE else ConnectionState.UNKNOWN
                }.toMutableMap()
            }.toMutableMap()

        fun stateOf(coord: Point, direction: Direction): ConnectionState =
            states[coord]?.get(direction) ?: INACTIVE

        // Returns true if the state actually changed. Keeps the neighbor's mirrored
        // connection (the opposite direction) in sync, since a connection is shared by both cells.
        fun setState(coord: Point, direction: Direction, state: ConnectionState): Boolean {
            if (stateOf(coord, direction) == state) return false
            states[coord]?.put(direction, state)
            states[coord.move(direction)]?.put(direction.turnOpposite(), state)
            return true
        }

        fun directionsWithState(coord: Point, state: ConnectionState): List<Direction> =
            Direction.entries.filter { stateOf(coord, it) == state }
    }

    private val microsecondsPerTrace: Map<Char, Int> = mapOf(
        '|' to 2,
        '-' to 3,
        'F' to 5,
        '7' to 7,
        'L' to 11,
        'J' to 13
    )

    private val candidateDirs = mapOf(
        '|' to setOf(UP, DOWN),
        '-' to setOf(LEFT, RIGHT),
        'F' to setOf(DOWN, RIGHT),
        '7' to setOf(DOWN, LEFT),
        'L' to setOf(UP, RIGHT),
        'J' to setOf(UP, LEFT)
    )

    fun part1(): Long {
        var pass = 0
        var changed: Boolean
        do {
            changed = tryResolveEachCell()
            if (changed) {
                pass++
                println("After resolution pass $pass:")
                printConnectionGrid()
            }
        } while (changed)
        return grid.coords().sumOf { coord ->
            val shape = shapeAt(coord) ?: return@sumOf 0L
            val basePrintTime = microsecondsPerTrace[shape] ?: return@sumOf 0L
            val positionFactor = 1L + coord.y + 1000L * coord.x
            basePrintTime * positionFactor
        }
    }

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

        val activeDirs = connections.directionsWithState(coord, ACTIVE).toSet()
        return shapeFor(activeDirs).takeIf { it != '?' }
    }

    private fun tryResolveEachCell(): Boolean {
        var changed = false
        grid.coords()
            .filter { grid[it] != '#' }
            .forEach { coord ->
                val cell = grid[coord]
                val dirs = candidateDirs[cell]
                if (dirs != null) {
                    // A known trace shape: its connections are fixed by its symbol.
                    val activeDirs = dirs
                    val inactiveDirs = Direction.entries - activeDirs
                    activeDirs.forEach { if (connections.setState(coord, it, ACTIVE)) changed = true }
                    inactiveDirs.forEach { if (connections.setState(coord, it, INACTIVE)) changed = true }
                } else {
                    // A damaged trace ('.'): deduce its shape from what's already known.
                    val activeDirs = connections.directionsWithState(coord, ACTIVE)
                    val inactiveDirs = connections.directionsWithState(coord, INACTIVE)
                    val undecidedDirs = Direction.entries - activeDirs.toSet() - inactiveDirs.toSet()
                    if (activeDirs.size == 2 && undecidedDirs.isNotEmpty()) {
                        // This cell is resolved; the remaining directions are forced-inactive.
                        undecidedDirs.forEach { if (connections.setState(coord, it, INACTIVE)) changed = true }
                    } else if (inactiveDirs.size == 2 && undecidedDirs.isNotEmpty()) {
                        // The remaining (possibly "unknown") directions must both be active.
                        undecidedDirs.forEach { if (connections.setState(coord, it, ACTIVE)) changed = true }
                    }
                }
            }
        return changed
    }

    fun part2(): Int {
        return 0
    }
}