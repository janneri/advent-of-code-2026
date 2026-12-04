import util.readInput
import kotlin.test.Test
import kotlin.test.assertEquals

class Day04Test {
    @Test
    fun part1_test() {
        val result = Day04(readInput("Day04_test")).part1()
        assertEquals(16, result)
    }

    @Test
    fun part1_real() {
        val result = Day04(readInput("Day04")).part1()
        assertEquals(7918, result)
    }
    
    @Test
    fun part2_test() {
        val result = Day04(readInput("Day04_test2")).part2()
        assertEquals(16, result)
    }

    @Test
    fun part2_real() {
        val result = Day04(readInput("Day04")).part2()
        assertEquals(1738, result)
    }
}