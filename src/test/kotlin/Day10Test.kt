import util.readInput
import util.readInputText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Day10Test {
    @Test
    fun part1_test() {
        val result = Day10(readInputText("Day10_test")).part1()
        assertEquals(48384u, result)
    }

    @Test
    fun part1_real() {
        val result = Day10(readInputText("Day10")).part1()
        assertEquals(32281804800u, result)
    }
    
    @Test
    fun part2_test() {
        val result = Day10(readInputText("Day10_test")).part2()
        assertEquals(21 * 16 * 34, result)
    }

    @Test
    fun part2_real() {
        val result = Day10(readInputText("Day10")).part2()
        assertEquals(689375232, result)
    }
}