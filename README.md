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
| [Day 8: Word Pass](https://adventofcode.com/2026/day/8) | [`Day08.kt`](src/main/kotlin/Day08.kt) | 42 | Triangular growth and backward character lookup |
| [Day 9: Damaged Traces](https://adventofcode.com/2026/day/9) | [`Day09.kt`](src/main/kotlin/Day09.kt) | 182 | Pipe-shape candidate propagation, cluster search, and premature-loop pruning |
| [Day 10: Icy Expanse](https://adventofcode.com/2026/day/10) | [`Day10.kt`](src/main/kotlin/Day10.kt) | 158 | BFS distances, memoized assignment, and A* search |
| [Day 11: Sprawling Warehouse](https://adventofcode.com/2026/day/11) | [`Day11.kt`](src/main/kotlin/Day11.kt) | 77 | Reverse interval propagation and conditional range merging |
| [Day 12: Unfathomable Workshop](https://adventofcode.com/2026/day/12) | [`Day12.kt`](src/main/kotlin/Day12.kt) | 129 | Memoized recursive Dijkstra over room templates |

## Blog 2026 - days

### Day 0: What's new in Kotlin?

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

### Day 8: Word Pass - finding characters without building the whole string

The task is to grow a seed string like this:
```
Start: abcde
Step 1: copy reversed "a"  -> abcdea
Step 2: copy reversed "bc" -> abcdeacb
Step 3: copy reversed "cde" -> abcdeacbedc
```

The result is a substring of the final string from a given starting index. 
Part 1 is easy: the string is small enough to build in memory. 
I just built the string and then took the requested characters.

Part 2 was tricky, because you have to add 100000000000000 to the password start. Building the string is impossible.

I first tried to find a cycle in the string growth, but that was a dead end. The string grows on every step, so there is no repeating cycle.

Then I checked Reddit for tips. The solution is to trace each requested character's index backwards through the steps that created it.

On step N, the algorithm copies N characters, so each step adds N characters. After step N, the total length is:
```
L(N) = seed.length + 1 + 2 + ... + N
     = seed.length + N * (N + 1) / 2
```

You need the block start index for each step, which is `L(step - 1)`.

After step `n`, the string has grown by `1 + 2 + ... + n` characters. If the seed length is `S`, the total length is:

```text
L(n) = S + n * (n + 1) / 2
```

Step `n` copies the old string's zero-based indices `n - 1` to ` (n - 1) + (n - 1) = 2n - 2`, then appends those characters in reverse order. 
The appended block begins at index `L(n - 1)`. For a requested index `i` in that block:

```text
offset      = i - L(n - 1)
sourceIndex = 2n - 2 - offset
```

If `sourceIndex` is itself in an appended block, apply the same mapping again. Once the index is within the seed, the answer is simply that seed character.

For example, use the seed `abcde`:

1. Step 1 copies `a` and appends it, so the string becomes `abcdea` and has length 6.
2. Step 2 copies `bc` from indices 1 and 2, reverses it to `cb`, and appends it at indices 6 and 7. The string is now `abcdeacb`.
3. To find the character at index 7:
   - Step 2 created it, and its appended block starts at index 6.
   - Its offset in the block is `7 - 6 = 1`.
   - Mapping back gives `sourceIndex = 2 * 2 - 2 - 1 = 1`.
   - Index 1 in the seed is `b`, so the character at index 7 is `b`.

### Day 9: Repairing damaged traces

Each cell stores the pipe shapes it could contain. Local propagation removes shapes that cannot connect consistently with a neighboring cell or that point outside the board or into a wall. Part 1 repeats this propagation until stable, then scores cells with a single remaining shape.

For Part 2, the solver groups undecided cells into orthogonally connected clusters and recursively tries candidate assignments in each cluster. It keeps only shapes that appear in at least one valid assignment, rejecting assignments that close a loop smaller than the total number of non-wall traces. Local propagation and cluster pruning repeat until no more candidates are removed, and the remaining resolved shapes are scored.

### Day 10: Getting robots to shelters

For Part 1, robots move independently, but each shelter can only be used once. A BFS from each robot finds its shortest distance to every reachable shelter. A memoized assignment search then chooses distinct shelters to minimize the total distance; assigning each robot to its nearest shelter independently can produce conflicts or a non-minimal result.

Part 2 broadcasts the same direction to every robot, so their movements must be searched together. The search state contains all robot positions, sorted to treat robots as interchangeable. A* prioritizes states by steps taken plus a lower bound: the greatest distance from any robot to its nearest shelter. Since one instruction moves a robot by at most one tile, this is a valid lower bound. `bestDistance` records the fewest steps found for each state so routes that do not improve it are not queued again.

### Day 12: Unfathomable Workshop

The fully expanded workshop is far too large to build in memory. Instead, each mundane room gets a door-to-door distance map: a BFS from each of its four doors records the shortest distance to every reachable door.

`recursiveDist` searches one small recursive room grid at a time. At depth zero it uses the mundane room's distance map. At greater depths, it runs Dijkstra over the room IDs in the recursive grid. A search state includes both the current tile and the direction of arrival, because the cost to cross that tile depends on which side the child room was entered from. Each move's weight is the recursively computed cost through the child room plus one step to cross into the neighboring room.

The memo key is `(depth, roomId, entry, exit)`, so the same recursive route is calculated only once. The top-level call uses depth 9: the initial recursive deployment of `T`, eight further recursive expansions, and mundane rooms at the leaves. Distances use `Long`, since the real-input answer exceeds `Int`.

This implementation follows the center-port assumption: it searches from the center of the outer left edge to the center of the outer right edge. The puzzle wording permits any empty position on those edges, so this is an explicit assumption of the solution.

The sample's depth-1 and depth-2 routes are 40 and 222 steps; its full answer is 19,472,200.

## Kotlin tips for AoC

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

These are tips and idioms that can be useful across Advent of Code puzzles.