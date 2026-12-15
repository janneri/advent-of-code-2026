import util.readInput
import util.Point
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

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
    fun findsOrthogonallyConnectedUndecidedClusters() {
        val day = Day09(listOf("..##..", "..##..", "FFFFFF"))
        val expected = setOf(
            setOf(Point(0, 0), Point(1, 0), Point(0, 1), Point(1, 1)),
            setOf(Point(4, 0), Point(5, 0), Point(4, 1), Point(5, 1))
        )

        val clusters = day.findUndecidedClusters()
        val actual = clusters.map { it.toSet() }.toSet()

        assertEquals(expected, actual)
        assertEquals(clusters.flatten().size, clusters.flatten().toSet().size)
    }

    @Test
    fun keepsShapesThatCanCompleteTheCluster() {
        val day = Day09(listOf("F.7", "|#|", "L-J"))
        val cluster = listOf(Point(1, 0))

        assertEquals(
            mapOf(Point(1, 0) to setOf('-')),
            day.shapesThatWork(cluster, totalTraceCount = 8)
        )
    }

    @Test
    fun findsClosedLoopLengthFromPartialShapeMap() {
        val loop = mapOf(
            Point(0, 0) to 'F', Point(1, 0) to '-', Point(2, 0) to '7',
            Point(0, 1) to '|',                         Point(2, 1) to '|',
            Point(0, 2) to 'L', Point(1, 2) to '-', Point(2, 2) to 'J'
        )
        val day = Day09(emptyList())

        assertEquals(8, day.closedLoopLength(loop, Point(0, 0)))
        val loopWithOtherTrace = loop + (Point(4, 4) to '|')
        assertEquals(8, day.closedLoopLength(loopWithOtherTrace, Point(0, 0)))
        assertNull(day.closedLoopLength(loop - Point(2, 0), Point(0, 0)))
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