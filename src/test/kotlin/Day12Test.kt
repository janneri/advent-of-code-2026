import util.readInput
import util.readInputText
import util.Grid
import util.Point
import util.PointL
import util.drawGrid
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
    fun virtual_grid_calculates_tiles_on_demand() {
        val rooms = Day12(readInputText("Day12_test")).rooms
        val grid = Day12.VirtualGrid(rooms, 'T', 1)

        assertEquals(125L, grid.width)
        assertEquals(125L, grid.height)
        assertEquals('#', grid[PointL(0, 0)])
        assertEquals('.', grid[PointL(0, 2)])
        assertEquals('#', grid.neighbor(PointL(0, 0), util.Direction.RIGHT))
        assertEquals(null, grid[PointL(125, 0)])
    }

    @Test
    fun visualizes_small_recursive_deployment() {
        val rooms = listOf(
            Day12.Room('A', Grid.of(listOf("AB", "BA")), Grid.of(listOf("#.", ".#"))),
            Day12.Room('B', Grid.of(listOf("BA", "AB")), Grid.of(listOf("..", "##")))
        )
        val grid = Day12.VirtualGrid(rooms, 'A', 1)
        val coordinates = (0 until grid.height.toInt()).flatMap { y ->
            (0 until grid.width.toInt()).map { x -> Point(x, y) }
        }.toSet()
        val rendered = (0 until grid.height.toInt()).map { y ->
            (0 until grid.width.toInt()).joinToString("") { x ->
                grid[PointL(x.toLong(), y.toLong())].toString()
            }
        }

        drawGrid(coordinates) { point ->
            grid[PointL(point.x.toLong(), point.y.toLong())]!!
        }

        assertEquals(
            listOf(
                "#.....#.",
                ".#####.#",
                "..#.#...",
                "##.#.###",
                "..#.#...",
                "##.#.###",
                "#.....#.",
                ".#####.#"
            ),
            rendered
        )
    }

    @Test
    fun part1_test() {
        val result = Day12(readInputText("Day12_test")).part1()
        assertEquals(19472200, result)
    }

    @Test
    fun part1_real() {
        val result = Day12(readInputText("Day12")).part1()
        assertEquals(19472200, result)
    }
    
    @Test
    fun part2_test() {
        val result = Day12(readInputText("Day12_test")).part2()
        assertEquals(2, result)
    }

    @Test
    fun part2_real() {
        val result = Day12(readInputText("Day12")).part2()
        assertEquals(2, result)
    }
}