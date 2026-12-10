import util.readInput
import kotlin.test.Test
import kotlin.test.assertEquals

class Day09Test {


    @Test
    fun part1_test0() {
        val result = Day09("""
            ...#..
            ......
            F...F.
            L..7..
            ......
            ...#..
        """.trimIndent().lines()).part1()
        assertEquals(290521L, result)
    }

    @Test
    fun part1_test() {
        val result = Day09("""
            F-7
            |#|
            L-J
        """.trimIndent().lines()).part1()
        assertEquals(50104L, result)
    }

    @Test
    fun part1_test2() {
        val result = Day09("""
            ..........
            .|.F..|...
            ..|....-..
            ...L.F-..J
            L...#...-.
            .....-...|
            ..7#L..|..
            |.........
            ..||..-.-.
            ..........
        """.trimIndent().lines()).part1()
        assertEquals(1853455L, result)
    }

    @Test
    fun part1_real() {
        val result = Day09(readInput("Day09")).part1()
        assertEquals(8068587192L, result)
    }
    
    @Test
    fun part2_test0() {
        val result = Day09("""
            ...#..
            ......
            F...F.
            L..7..
            ......
            ...#..
        """.trimIndent().lines()).part2()
        assertEquals(662985L, result)
    }

    @Test
    fun part2_test1() {
        val result = Day09("""
            ..........
            .|.F..|...
            ..|....-..
            ...L.F-..J
            L...#...-.
            .....-...|
            ..7#L..|..
            |.........
            ..||..-.-.
            ..........
        """.trimIndent().lines()).part2()
        assertEquals(2663193L, result)
    }

    @Test
    fun part2_real() {
        val result = Day09(readInput("Day09")).part2()
        assertEquals(8723706570L, result)
    }
}