import util.Grid
import util.Direction
import util.Point
import util.parseSections
import util.parseSectionsToText

// See puzzle in https://adventofcode.com/2026/day/12

class Day12(input: String) {
    val roomInputs = parseSectionsToText(input, "\n\n\n")
    val rooms = roomInputs.map { Room.parse(parseSections(it)) }

    data class Room(val id: Char, val recursiveGrid: Grid<Char>, val grid: Grid<Char>) {
        companion object {
            fun parse(input: List<List<String>>): Room {
                val id = input[0][0][6]
                val recursiveGrid = Grid.of(input[1])
                val grid = Grid.of(input[2])
                return Room(id, recursiveGrid, grid)
            }
        }
    }

    class VirtualGrid(rooms: List<Room>, rootRoomId: Char, private val recursiveExpansions: Int) {
        data class Position(val x: Long, val y: Long) {
            fun move(direction: Direction) =
                Position(x + direction.dx, y + direction.dy)
        }

        private val roomsById = rooms.associateBy { it.id }
        private val rootRoom = roomsById.getValue(rootRoomId)
        private val recursiveGrid = rootRoom.recursiveGrid
        private val baseWidth = recursiveGrid.width.toLong()
        private val baseHeight = recursiveGrid.height.toLong()

        val width = expandedDimension(recursiveGrid.width, recursiveExpansions + 2)
        val height = expandedDimension(recursiveGrid.height, recursiveExpansions + 2)

        operator fun get(position: Position): Char? {
            if (position !in this) return null
            return getTile(rootRoom, recursiveExpansions, position.x, position.y)
        }

        operator fun contains(position: Position): Boolean =
            position.x in 0..<width && position.y >= 0 && position.y < height

        fun neighbor(position: Position, direction: Direction): Char? =
            get(position.move(direction))

        private fun getTile(room: Room, expansionsRemaining: Int, x: Long, y: Long): Char {
            if (expansionsRemaining == 0) {
                val roomId = room.recursiveGrid[
                    Point((x / baseWidth).toInt(), (y / baseHeight).toInt())
                ]!!
                val deployedRoom = roomsById.getValue(roomId)
                return deployedRoom.grid[
                    Point((x % baseWidth).toInt(), (y % baseHeight).toInt())
                ]!!
            }

            val childWidth = expandedDimension(recursiveGrid.width, expansionsRemaining + 1)
            val childHeight = expandedDimension(recursiveGrid.height, expansionsRemaining + 1)
            val roomId = room.recursiveGrid[
                Point((x / childWidth).toInt(), (y / childHeight).toInt())
            ]!!
            val childRoom = roomsById.getValue(roomId)
            return getTile(childRoom, expansionsRemaining - 1, x % childWidth, y % childHeight)
        }

        private fun expandedDimension(base: Int, levels: Int): Long =
            (0 until levels).fold(1L) { size, _ -> size * base }
    }

    /*
    Start with a recursive deployment of room T, perform a total of eight recursive expansions,
    and then deploy every room on your resulting map in mundane mode.

    Then, what is the fewest steps required to get from any empty space in the leftmost column to any empty space in the rightmost column?
     */

    /*
    So, in this example, you would start with this map:

92tt9
2929t
TTt2T
ttt29
99t9t
After a single recursive expansion, you would have this much larger map:

9222992299t9tt9t9tt992229
ttt9t222t29t2tt9t2ttttt9t
t2ttt222t2t9t9tt9t9tt2ttt
t9t299t222tt22ttt22tt9t29
9tt9t292299tt299tt299tt9t
92299922299229992229t9tt9
222t2ttt9t222t2ttt9t9t2tt
222t2t2ttt222t2t2tttt9t9t
9t222t9t299t222t9t29tt22t
292299tt9t292299tt9t9tt29
92tt992tt9t9tt99229992tt9
2929t2929t9t2tt222t22929t
TTt2TTTt2Tt9t9t222t2TTt2T
ttt29ttt29tt22t9t222ttt29
99t9t99t9t9tt292922999t9t
t9tt9t9tt9t9tt99229992229
9t2tt9t2tt9t2tt222t2ttt9t
t9t9tt9t9tt9t9t222t2t2ttt
tt22ttt22ttt22t9t222t9t29
9tt299tt299tt29292299tt9t
9222992229t9tt992229t9tt9
ttt9tttt9t9t2ttttt9t9t2tt
t2tttt2tttt9t9tt2tttt9t9t
t9t29t9t29tt22tt9t29tt22t
9tt9t9tt9t9tt299tt9t9tt29

To get the final map, after all recursive expansions have been performed, you will still need to perform the final step of deploying all rooms shown in your map in mundane mode. In the above example, performing a single recursive expansion leaves you with a 25x25 map; deploying all of those rooms in mundane mode would then leave you with a 125x125 map!
     */

    fun part1(): Int {
        val grid = VirtualGrid(rooms, 'T', 8)

        roomInputs.forEach { room -> println(room) }
        return 0
    }
    
    fun part2(): Int {
        return 0
    }
}