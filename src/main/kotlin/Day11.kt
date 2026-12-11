class Day11(inputLines: List<String>) {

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
        fun reverseExecute(acc: Long): Set<Long> {
            val previousIfExecuted = when (op) {
                '+' -> acc - arg // acc = prev + arg → prev = acc - arg
                '-' -> arg - acc // acc = arg - prev → prev = arg - acc
                else -> acc
            }
            if (conditionOp == null) return setOf(previousIfExecuted)

            return buildSet {
                if (!shouldExecute(acc)) add(acc)
                if (shouldExecute(previousIfExecuted)) add(previousIfExecuted)
            }
        }
    }

    private val instructions = inputLines.map { Instruction.parse(it) }

    private fun executeInstructions(start: Long) = instructions.fold(start) { acc, instruction ->
        instruction.execute(acc)
    }

    fun part1(): Long = executeInstructions(2026L)

    fun part2(): Int {
        // Instruction index,value -> result
        val results = mutableSetOf<Long>()
        val visited = mutableSetOf<Pair<Int, Long>>()
        val queue = ArrayDeque(listOf(instructions.lastIndex to 2026L))
        while (queue.isNotEmpty()) {
            val (index, value) = queue.removeFirst()
            if (index < 0) {
                results.add(value)
                continue
            }

            if ((index to value) in visited) continue
            visited.add(index to value)

            val instruction = instructions[index]
            val prevValues = instruction.reverseExecute(value)
            queue.addAll(prevValues.map { index - 1 to it })
        }

        return results.size
    }
}