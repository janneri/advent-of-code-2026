import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import util.intersectRange
import util.mergeRange
import util.sizeAsLong

class UtilsTest {
    @Test
    fun mergeRangeMergesOverlappingAndAdjacentRangesButKeepsGaps() {
        val ranges = listOf(5L..6L, 1L..2L, 9L..10L, 3L..4L)

        assertEquals(listOf(1L..6L, 9L..10L), ranges.mergeRange())
    }

    @Test
    fun mergeRangeIgnoresEmptyRangesAndHandlesLongMaxValue() {
        val ranges = listOf(
            Long.MAX_VALUE..Long.MAX_VALUE,
            1L..0L,
            (Long.MAX_VALUE - 1)..Long.MAX_VALUE,
        )

        assertEquals(listOf((Long.MAX_VALUE - 1)..Long.MAX_VALUE), ranges.mergeRange())
    }

    @Test
    fun intersectRangeReturnsEmptyForEmptyOrDisjointRanges() {
        assertTrue((1L..0L).intersectRange(0L..5L).isEmpty())
        assertTrue((1L..2L).intersectRange(3L..4L).isEmpty())
    }

    @Test
    fun sizeAsLongCountsInclusiveAndEmptyRanges() {
        assertEquals(0L, (1L..0L).sizeAsLong())
        assertEquals(4_000_000_001L, (-2_000_000_000L..2_000_000_000L).sizeAsLong())
    }
}
