import util.readInput
import kotlin.test.Test
import kotlin.test.assertEquals

class Day08Test {
    @Test
    fun part1_test() {
        val result = Day08(readInput("Day08_test")).part1()
        assertEquals("dceacbed", result)
    }

    @Test
    fun part1_real() {
        val result = Day08(readInput("Day08")).part1()
        assertEquals("mfbscpmknbskmfbs", result)
    }
    
    @Test
    fun part2_test() {
        val result = Day08(readInput("Day08_test")).part2()
        assertEquals("edebcaac", result)
    }

    @Test
    fun part2_real() {
        val result = Day08(readInput("Day08")).part2()
        assertEquals("kcpmmksbnkcpbfmb", result)
    }
}