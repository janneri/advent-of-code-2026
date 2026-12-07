# Advent of Code 2026

Solutions with Kotlin.

## Calendar of puzzles

| Puzzle | Solution | SLOC | Themes |
|--------|----------|------|--------|
| [Day 1: Dusty Shed](https://adventofcode.com/2026/day/1) | [`Day01.kt`](src/main/kotlin/Day01.kt) | 14 | Frequency counting, sorting, and product aggregation |
| [Day 2: Fulminating Farmland](https://adventofcode.com/2026/day/2) | [`Day02.kt`](src/main/kotlin/Day02.kt) | 37 | Circular waypoint distances and greedy rearrangement |
| [Day 3: Foggy Forest](https://adventofcode.com/2026/day/3) | [`Day03.kt`](src/main/kotlin/Day03.kt) | 26 | Axis-aligned and rotated square detection |
| [Day 4: Perilous Pier](https://adventofcode.com/2026/day/4) | [`Day04.kt`](src/main/kotlin/Day04.kt) | 24 | Barcode repair and periodic pattern matching |
| [Day 5: Rhythmic Factory](https://adventofcode.com/2026/day/5) | [`Day05.kt`](src/main/kotlin/Day05.kt) | 52 | Button-command simulation and bounded state-space search |
| [Day 6: Grid of Lights](https://adventofcode.com/2026/day/6) | [`Day06.kt`](src/main/kotlin/Day06.kt) | 83 | Graph-center search, BFS distances, and grid-coordinate alignment |
| [Day 7: Lava Flows](https://adventofcode.com/2026/day/7) | [`Day07.kt`](src/main/kotlin/Day07.kt) | 90 | Recursive coordinate resolution and Z3 constraint solving |

## Blog TODO

These are my notes from last year. I'll update the blog with new tips and idioms as I solve the 2026 puzzles.

### What is new in Kotlin this year?

Kotlin 2.4 adds a few features that can help with common puzzle tasks. See the [official Kotlin 2.4 release notes](https://kotlinlang.org/docs/whatsnew24.html) for the full list.

- **Sortedness checks** ([stable](https://kotlinlang.org/docs/whatsnew24.html#support-for-checking-sorted-order)): `isSorted()`, `isSortedDescending()`, and selector/comparator variants check ordering without sorting or copying the input. They stop at the first out-of-order pair.

  ```kotlin
  listOf(1, 3, 2).isSorted() // false
  ```

- **Unsigned-to-`BigInteger` conversion on the JVM** ([stable](https://kotlinlang.org/docs/whatsnew24.html#new-api-for-converting-unsigned-integers-to-biginteger-on-the-jvm)): `UInt.toBigInteger()` and `ULong.toBigInteger()` are useful when puzzle calculations exceed signed integer limits.

- **Collection literals** ([experimental](https://kotlinlang.org/docs/whatsnew24.html#support-for-collection-literals)): bracket syntax can concisely define small constants such as directions. It requires the `-Xcollection-literals` compiler option, which this project does not enable.

  ```kotlin
  val directions: List<Pair<Int, Int>> = [0 to 1, 1 to 0, 0 to -1, -1 to 0]
  ```

- **Map fallback variants** ([experimental](https://kotlinlang.org/docs/whatsnew24.html#new-map-fallback-functions-to-distinguish-null-values-and-missing-keys)): `getOrPutIfMissing()` distinguishes an absent key from a key explicitly mapped to `null`, which can help with nullable memoization caches. These APIs require `@OptIn(ExperimentalStdlibApi::class)`.

### Mod vs Rem in Kotlin

If you come from Java, Python, or C++, you might expect `%` to always yield a non-negative result. In Kotlin (like Java), `%` and `rem` return the remainder, which can be negative if the dividend is negative. The `mod` function, however, always returns a non-negative result, making it ideal for wrapping indices (such as circular buffers or dials).

| Expression         | Result | Notes                                 |
|--------------------|--------|---------------------------------------|
| `-3 % 100`         | -3     | Same as Java's `%`                    |
| `(-3).rem(100)`    | -3     | Equivalent to `%`                     |
| `(-3).mod(100)`    | 97     | Always non-negative, wraps correctly  |

For example, in `2025 Day 1` , the puzzle involved a dial `0..99` that could be turned left or right and wraps around zero. Using `%` could lead to negative positions, which are invalid for the dial. Using `mod` ensures the position wraps correctly within `0..99`.

```kotlin
fun turnDial(start: Int, steps: Int): Int = (start + steps).mod(100)

turnDial(5, 10)  // Returns 15
turnDial(5, -10) // Returns 95
```

Day 2 uses the same wrapping idea for its circular waypoint pattern, `roygbv`. For each starting waypoint, it checks distances from 1 through 6 and wraps the resulting index with `% pattern.length`. For example, `b` is at index 4, so moving 6 steps gives `(4 + 6) % 6 == 4`, which lands back on `b`. Starting at `v` (index 5), moving 5 steps gives `(5 + 5) % 6 == 4`, reaching `b`.

```kotlin
val pattern = "roygbv"
val fromIndex = 4 // b
val distance = 6
val toIndex = (fromIndex + distance) % pattern.length // 4, the index of b
```

In Day 2, the value before `%` is always non-negative, so `%` wraps the index as intended. The distinction between `%` and `mod` matters when the value can be negative, as in `2025 Day 1`'s dial example.

### The runningFold

Kotlin's `runningFold` function is similar to `scan` in languages like Python or Scala: it returns a list of all intermediate accumulation values, not just the final result. This is useful for simulating state changes over time.

For example, simulating a dial's position after each move:

```kotlin
val moves = listOf(10, -10, 20)
fun turnDial(start: Int, steps: Int): Int = (start + steps).mod(100)
val dialPositions = 
    moves.runningFold(5) { position, move -> turnDial(position, move) }

println(dialPositions) // Output: [5, 15, 5, 25]
```

Here, `runningFold` starts at `5` and applies each move, collecting all intermediate positions.

### generateSequence and filterTo

In Day 4, `generateSequence` can be used to express iterative state changes without explicit loops. This is more idiomatic in Kotlin and avoids manual `while(true)` constructs. `filterTo` is used to collect results into a mutable collection, and `takeIf` returns the collection if it's not empty (or `null` to stop the sequence).

Original approach:
```kotlin
fun part2(): Int {
    val removed = mutableSetOf<Point>()
    while (true) {
        val newRemoved = grid.findCoords('@')
            .filter { it !in removed }
            .filter { c ->
                c.neighborsIncludingDiagonal()
                    .count { it in grid && grid[it] == '@' && it !in removed } < 4
            }
            .toSet()

        if (newRemoved.isEmpty()) break
        removed.addAll(newRemoved)
    }
    return removed.size
}
```

Refactored with `generateSequence`:
```kotlin
fun part2(): Int {
    val removed = mutableSetOf<Point>()
    generateSequence {
        grid.findCoords('@')
            .filter { it !in removed }
            .filterTo(mutableListOf()) { c ->
                c.neighborsIncludingDiagonal()
                    .filter { it in grid }
                    .count { grid[it] == '@' && it !in removed } < 4
            }
            .takeIf { it.isNotEmpty() }
    }.forEach { removed.addAll(it) }
    return removed.size
}
```

- `generateSequence` repeatedly computes the next set of items to remove, stopping when the list is empty.
- `filterTo` collects results into a mutable list.
- `takeIf` returns `null` to stop the sequence when there are no more items.

### buildList

For merging a list of ranges (as in Day 5), Kotlin's `buildList` provides a clear, idiomatic way to construct lists. Compared to `fold`, `buildList` makes the intent of list-building explicit and avoids manual list management.

```kotlin
buildList {
    ranges.forEach { range ->
        val last = lastOrNull()
        when {
            last == null -> add(range)
            range.overLaps(last) -> {
                removeLast()
                add(last.mergeRange(range))
            }
            else -> add(range)
        }
    }
}
```

Why use `buildList` instead of `fold`? While `fold` is a general-purpose accumulator, `buildList` is designed for constructing lists, making the code's intent clearer and more idiomatic in Kotlin.

### Using mapNotNull and getOrNull for safe access

The standard function for mapping and filtering out nulls is `mapNotNull` (not `mapOrNull`). `getOrNull` safely accesses a list or string by index, returning `null` if out of bounds (instead of throwing an exception). This is especially useful for ragged input (lines of different lengths).

Example from Day 6, parsing columns of digits from input lines:

```kotlin
val inputLines = """
    123 1
     45 12
      6 98
    """.trimIndent().lines()

val maxWidth = inputLines.maxOf { it.length }

// Collect digits column-wise. Empty column is represented as an empty list.
val columns: List<List<Int>> = (0 until maxWidth).map { c ->
    inputLines.mapNotNull { line -> // Transforms and returns only the non-null items
        line.getOrNull(c) // Safely get character at index c, or null if out of bounds
            ?.takeIf { it != ' ' } // Ignore spaces
            ?.digitToInt() // Convert character to integer
    }
}

println(columns) // Output: [[1], [2, 4], [3, 5, 6], [], [1, 1, 9], [2, 8]]
```

- `mapNotNull` applies the transformation and filters out nulls in one step.
- `getOrNull` prevents exceptions from out-of-bounds access.
- `takeIf` is used to skip spaces.

### Use operators for grid utils

Kotlin allows operator overloading.
For example, defining `plus` and `minus` operators for a `Point` class can simplify neighbor calculations.

```kotlin
data class Point(val x: Int, val y: Int) {
    fun move(dir: Direction) = this + dir.delta
    operator fun plus(other: Point) = Point(x + other.x, y + other.y)
}

enum class Direction(val delta: Point) {
    UP(Point(0, -1)),
    DOWN(Point(0, 1)),
    LEFT(Point(-1, 0)),
    RIGHT(Point(1, 0))
}

// Example usage:
val start = Point(0, 3) // 'S' position
val upNeighbor = start.move(Direction.DOWN) // Point(1, 3))
```

Many puzzles in AOC involve moving around a grid.
Defining `get` and `contains` operators for a `Grid` class make grid access more intuitive.

```kotlin 
data class Grid<T>(val width: Int,
                   val height: Int,
                   val tileMap: Map<Point, T>
) {
    operator fun get(coord: Point): T? = tileMap[coord]
    operator fun contains(coord: Point): Boolean = tileMap.containsKey(coord)
    
    companion object {
        fun of(lines: List<String>): Grid<Char> {
            val tiles: Map<Point, Char> = lines.flatMapIndexed { y, line ->
                line.mapIndexed { x, char -> Point(x, y) to char }
            }.toMap()

            return Grid(lines[0].length, lines.size, tiles)
        }
    }
}

// Example usage:
val gridLines = """
    ...S...
    .......
    ...^...
    .......
    ..^.^..
    """.trimIndent().lines()

val grid = Grid.of(gridLines)
val startCoord = Point(0, 3)
println(grid[startCoord]) // 'S'
println(startCoord in grid) // true
```

### Summary

These are just the tips and idioms I've found useful while solving the Advent of Code 2025 puzzles in Kotlin.
Happy coding!