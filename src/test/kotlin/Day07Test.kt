import util.Point
import util.readInput
import util.readInputText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Day07Test {
    @Test
    fun part1_test() {
        val result = Day07(readInput("Day07_test")).part1()
        assertEquals(Point(10185, 13797), result)
    }

    @Test
    fun part1_real() {
        val result = Day07(readInput("Day07")).part1()
        assertEquals(Point(15794, 14080), result)
    }
    
    @Test
    fun part2_test() {
        val result = Day07(
            listOf(
                "A is at 10,20",
                "B is at 14,24",
                "B is between A and MJDH",
                "X is +1,+2 from MJDH",
            ),
        ).part2()
        assertEquals(Point(19, 30), result)
    }

    @Test
    fun part2_real() {
        val result = Day07(readInput("Day07")).part2()
        assertEquals(Point(11968, 14206), result)
    }
}