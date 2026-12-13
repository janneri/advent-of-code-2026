import util.Direction.*
import util.Point
import util.readInputText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Day12Test {
    @Test
    fun parses_rooms() {
        val rooms = Day12(readInputText("Day12_test")).rooms

        assertEquals(listOf('T', 't', '9', '2'), rooms.map { it.id })
        assertEquals(5, rooms.first().recursiveGrid.width)
        assertEquals(5, rooms.first().recursiveGrid.height)
        assertEquals('9', rooms.first().recursiveGrid[Point(0, 0)])
        assertEquals('#', rooms.first().grid[Point(0, 0)])

        val realRooms = Day12(readInputText("Day12")).rooms
        assertEquals(36, realRooms.size)
        assertTrue(realRooms.all {
            it.recursiveGrid.width == 19 && it.recursiveGrid.height == 19 &&
                it.grid.width == 19 && it.grid.height == 19
        })
    }

    @Test
    fun room_distance_map_connects_all_reachable_doors() {
        val room = Day12(readInputText("Day12_test")).rooms.first()

        assertEquals(16, room.distMap.size)
        assertEquals(0, room.distMap[UP to UP])
        assertEquals(4, room.distMap[UP to RIGHT])
        assertEquals(6, room.distMap[UP to DOWN])
        assertEquals(8, room.distMap[UP to LEFT])
        assertEquals(4, room.distMap[RIGHT to DOWN])
        assertEquals(6, room.distMap[RIGHT to LEFT])
        assertEquals(4, room.distMap[DOWN to LEFT])
        assertEquals(room.distMap[UP to RIGHT], room.distMap[RIGHT to UP])
    }

    @Test
    fun recursive_distance_has_expected_shallow_costs() {
        val day = Day12(readInputText("Day12_test"))
        val leftToRight = { depth: Int ->
            day.recursiveDist(
                Day12.RouteKey(depth, 'T', LEFT, RIGHT)
            )
        }

        assertEquals(40L, leftToRight(1))
        assertEquals(222L, leftToRight(2))
    }

    @Test
    fun part1_test() {
        val result = Day12(readInputText("Day12_test")).part1()
        assertEquals(19472200L, result)
    }

    @Test
    fun part1_real() {
        val result = Day12(readInputText("Day12")).part1()
        assertEquals(908566144349336L, result)
    }
    
}