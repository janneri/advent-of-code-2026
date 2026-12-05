import util.readInput
import util.readInputText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Day05Test {
    @Test
    fun part1_test() {
        val result = Day05(readInputText("Day05_test")).part1()
        assertEquals(4268, result)
    }

    @Test
    fun part1_real() {
        val result = Day05(readInputText("Day05")).part1()
        assertEquals(23815, result)
    }
    
    @Test
    fun part2_test() {
        val result = Day05(readInputText("Day05_test")).part2()
        assertEquals(35332647, result)
    }

    @Test
    fun part2_real() {
        val result = Day05(readInputText("Day05")).part2()
        assertEquals(38437889, result)
    }
}