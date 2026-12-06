import util.Point
import util.readInput
import kotlin.test.Test
import kotlin.test.assertEquals

class Day06Test {
    @Test
    fun part1_test() {
        val result = Day06(readInput("Day06_test")).part1()
        assertEquals(6, result)
    }

    @Test
    fun part1_real() {
        val result = Day06(readInput("Day06")).part1()
        assertEquals(1533, result)
    }
    
    @Test
    fun part2_test() {
        val result = Day06(readInput("Day06_test")).part2(
            mapOf(
                "1" to Point(11, 20),
                "2" to Point(10, 22),
                "3" to Point(12, 20)
            ),
            "7"
        )
        assertEquals(Point(12, 22), result)
    }

    @Test
    fun part2_real() {
        val result = Day06(readInput("Day06")).part2(
            mapOf(
                "1" to Point(47, 30),
                "2" to Point(29, 59),
                "3" to Point(56, 35)
            ),
            "2026"
        )
        assertEquals(Point(44, 37), result)
    }
}