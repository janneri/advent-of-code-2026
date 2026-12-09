import util.Direction.*
import util.Grid

// See puzzle in https://adventofcode.com/2026/day/9

class Day09(inputLines: List<String>) {
    private val grid = Grid.of(inputLines)

    /*
        # is an obstruction; no traces can pass through this tile.
        . is a damaged trace. A trace clearly was supposed to be here, but you can't tell what shape it needs to be.
        | is a vertical trace. It connects to the tiles above and below it.
        - is a horizontal trace. It connects to its left and right.
        The last four types of tiles are all corner-shaped traces:
            F connects to the tile below it and the tile to the right.
            7 connects to the tile below it and the tile to the left.
            L connects to the tile above it and the tile to the right.
            J connects to the tile above it and the tile to the left.
     */

    private val microsecondsPerTrace: Map<Char, Int> = mapOf(
        '|' to 2,
        '-' to 3,
        'F' to 5,
        '7' to 7,
        'L' to 11,
        'J' to 13
    )

    private val candidateDirs = mapOf(
        '|' to listOf(UP, DOWN),
        '-' to listOf(LEFT, RIGHT),
        'F' to listOf(DOWN, RIGHT),
        '7' to listOf(DOWN, LEFT),
        'L' to listOf(UP, RIGHT),
        'J' to listOf(UP, LEFT)
    )

    fun part1(): Int {
        var changed = false
        while (changed) {
            changed = tryResolveEachCell()
        }
        return 0
    }

    /*
    •
    If a cell already has 2 forced-active directions → that fixes its shape; the other 2 directions become forced-inactive.
    If a cell already has 2 forced-inactive directions → the remaining 2 (even if "unknown") must both be active → that fixes its shape too.
    Any newly-resolved cell can trigger the same deductions in its neighbors next pass.
     */
    private fun tryResolveEachCell(): Boolean {
        grid.coords()
            .filter { grid[it] != '#' }
            .forEach { coord ->
                val cell = grid[coord]
                val dirs = candidateDirs[cell] ?: return@forEach
                val activeDirs = dirs.filter { grid.neighbor(coord, it) != '#' }
                if (activeDirs.size == 2) {
                    // This cell is resolved; the other 2 directions are forced-inactive.
                    val inactiveDirs = dirs - activeDirs
                    inactiveDirs.forEach { grid.neighbor(coord, it) } // mark as inactive
                } else if (dirs.size - activeDirs.size == 2) {
                    // The other 2 directions are forced-active.
                    val inactiveDirs = dirs - activeDirs
                    inactiveDirs.forEach { grid.neighbor(coord, it) } // mark as active
                }
            }
    }

    fun part2(): Int {
        return 0
    }
}