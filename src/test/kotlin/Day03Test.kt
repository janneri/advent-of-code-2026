import util.readInput
import util.readInputText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Day03Test {
    @Test
    fun part1_test() {
        val result = Day03(readInput("Day03_test")).part1()
        assertEquals(5, result)
    }

    @Test
    fun part1_real() {
        val result = Day03(readInput("Day03")).part1()
        assertEquals(325, result)
    }
    
    @Test
    fun part2_test() {
        val result = Day03(readInput("Day03_test")).part2()
        assertEquals(6, result)
    }

    @Test
    fun part2_rotated_square() {
        val result = Day03(
            listOf(
                ".#...",
                "....#",
                ".....",
                "#....",
                "...#."
            )
        ).part2()
        assertEquals(1, result)
    }

    @Test
    fun part2_real() {
        val result = Day03(readInput("Day03")).part2()
        assertEquals(1252, result)
    }
}