class Day05(input: String) {
    sealed interface Command
    data class Num(val value: Int) : Command
    data class Multiply(val value: Int) : Command
    data class Divide(val value: Int) : Command
    data class Replace(val from: Int, val to: Int) : Command
    data object Oct : Command
    data object Backspace : Command

    private fun Int.applyCommand(command: Command): Int = when (command) {
        is Num -> "$this${command.value}".toInt()
        is Multiply -> this * command.value
        is Divide -> this / command.value
        is Replace -> this.toString().replace(command.from.toString(), command.to.toString()).toInt()
        Oct -> this.toString(8).toInt()
        Backspace -> this / 10
    }

    private val commands = input.split(" ")
        .map {
            when {
                it == "[bksp]" -> Backspace
                it == "[oct]" -> Oct
                it[1] == '*' -> Multiply(it[2].digitToInt())
                it[1] == '/' -> Divide(it[2].digitToInt())
                it.contains("->") -> Replace(it[1].digitToInt(), it[4].digitToInt())
                else -> Num(it[1].digitToInt())
            }
        }

    private fun Int.applyAllCommands(): Set<Int> =
        commands.map { applyCommand(it) }.toSet()

    fun part1(): Int {
        var result = mutableSetOf(0)
        repeat(3) {
            result = result.flatMap { it.applyAllCommands() }.toMutableSet()
        }
        return result.sum()
    }

    fun part2(): Int {
        val visited = mutableSetOf(0)
        val queue = ArrayDeque<Int>().apply { add(0) }

        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            val results = current.applyAllCommands().toSet()
            results.forEach {
                if (it < 10000 && it !in visited) {
                    visited.add(it)
                    queue.add(it)
                }
            }
        }

        return visited.sum()
    }
}