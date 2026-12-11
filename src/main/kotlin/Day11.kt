import util.intersectRange
import util.mergeRange
import util.sizeAsLong

class Day11(inputLines: List<String>) {
    private val instructions = inputLines.map { Instruction.parse(it) }

    data class Instruction(val op: Char, val arg: Long, val conditionOp: Char?, val conditionArg: Long?) {
        companion object {
            fun parse(line: String): Instruction {
                val parts = line.split(" ")
                val op = parts[3][0]
                val arg = if (op == '-') parts[2].toLong() else parts[4].toLong()
                val conditionOp = if (parts.size > 5) parts[7][0] else null
                val conditionArg = if (parts.size > 5) parts[8].toLong() else null
                return Instruction(op, arg, conditionOp, conditionArg)
            }
        }
        fun shouldExecute(acc: Long): Boolean {
            if (conditionOp == null || conditionArg == null) return true
            return when (conditionOp) {
                '<' -> acc < conditionArg
                '>' -> acc > conditionArg
                else -> false
            }
        }
        fun execute(acc: Long): Long {
            if (!shouldExecute(acc)) return acc
            return when (op) {
                '+' -> acc + arg
                '-' -> arg - acc
                else -> acc
            }
        }

        fun reverseExecute(output: LongRange): List<LongRange> {
            // Shift it by arg in the opposite direction of the operation
            val inverse = when (op) {
                '+' -> (output.first - arg)..(output.last - arg)
                '-' -> (arg - output.last)..(arg - output.first)
                else -> output
            }

            if (conditionOp == null || conditionArg == null) return listOf(inverse)

            val activeRange: LongRange?
            val inactiveRange: LongRange
            if (conditionOp == '<') {
                // if acc < c, the active inputs are <= c - 1; skipped inputs are >= c
                activeRange = Long.MIN_VALUE..<conditionArg
                inactiveRange = conditionArg..Long.MAX_VALUE
            } else {
                // if acc > c, active inputs are >= c + 1; skipped inputs are <= c
                activeRange = (conditionArg + 1)..Long.MAX_VALUE
                inactiveRange = Long.MIN_VALUE..conditionArg
            }

            // Possible values if not executed due to condition not met:
            val skipped = output.intersectRange(inactiveRange)
            // Possible values if executed:
            val executed = activeRange.let { inverse.intersectRange(it) }

            return listOfNotNull(skipped.takeUnless { it.isEmpty() }, executed.takeUnless { it.isEmpty() })
        }
    }

    fun part1(): Long =  instructions.fold(2026L) { acc, instruction ->
        instruction.execute(acc)
    }

    fun part2(): Long {
        var candidateRanges = listOf(2026L..2026L)
        for (instruction in instructions.asReversed()) {
            candidateRanges = candidateRanges.flatMap { instruction.reverseExecute(it) }.mergeRange()
        }
        return candidateRanges.sumOf { it.sizeAsLong() }
    }
}