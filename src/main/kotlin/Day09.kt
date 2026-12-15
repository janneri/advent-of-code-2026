import util.Direction
import util.Direction.*
import util.Point

class Day09(inputLines: List<String>) {

    private val shapes = mapOf(
        '|' to setOf(UP, DOWN),
        '-' to setOf(LEFT, RIGHT),
        'F' to setOf(DOWN, RIGHT),
        '7' to setOf(DOWN, LEFT),
        'L' to setOf(UP, RIGHT),
        'J' to setOf(UP, LEFT)
    )

    private fun Char.dirs(): Set<Direction> = shapes.getValue(this)

    private val board = buildMap {
        inputLines.forEachIndexed { y, line ->
            line.forEachIndexed { x, c ->
                val possibleShapes = when (c) {
                    '#' -> emptySet()
                    in shapes -> setOf(c)
                    else -> shapes.keys
                }
                put(Point(x, y), possibleShapes.toMutableSet())
            }
        }
    }

    private val walls = board.filterValues { it.isEmpty() }.keys

    private fun Map<Point, MutableSet<Char>>.shapesAt(point: Point): MutableSet<Char> =
        getValue(point)

    private val microsecondsPerTrace =
        mapOf('|' to 2, '-' to 3, 'F' to 5, '7' to 7, 'L' to 11, 'J' to 13)

    private fun printTime(traces: List<Pair<Point, Char>>): Long =
        traces.sumOf { (coord, shape) ->
            val basePrintTime = microsecondsPerTrace[shape]!!
            basePrintTime * (1L + coord.y + 1000L * coord.x)
        }

    private fun resolvedShapeMap(): Map<Point, Char> =
        board.mapNotNull { (point, candidates) ->
            candidates.singleOrNull()?.let { point to it }
        }.toMap()

    private fun isPossible(point: Point, shape: Char): Boolean {
        for (dir in Direction.entries) {
            val neighborPoint = point.move(dir)
            if (neighborPoint !in board || neighborPoint in walls) {
                // Cannot point towards a wall or outside the board
                if (dir in shape.dirs()) return false
                continue
            }

            // If neighbor points towards us, we must point back AND
            // If neighbor does not point towards us, we must not point towards it
            val neighborShapes = board.shapesAt(neighborPoint)
            val currentConnectsToNeighbor = dir in shape.dirs()
            val hasCompatibleNeighborShape = neighborShapes.any { neighborShape ->
                val neighborConnectsBack = dir.turnOpposite() in neighborShape.dirs()
                currentConnectsToNeighbor == neighborConnectsBack
            }
            if (!hasCompatibleNeighborShape) return false
        }
        return true
    }

    private fun crossOutImpossibleShapes(): Boolean {
        var changed = false
        board.forEach { (point, candidates) ->
            if (candidates.size > 1) {
                candidates.toList().forEach { shape ->
                    if (!isPossible(point, shape)) {
                        candidates.remove(shape)
                        changed = true
                    }
                }
            }
        }
        return changed
    }

    fun part1(): Long {
        var changed = true
        while (changed) changed = crossOutImpossibleShapes()
        return printTime(resolvedShapeMap().toList())
    }

    fun findUndecidedClusters(): List<List<Point>> {
        val undecidedPoints = board.filterValues { it.size > 1 }.keys
        val visited = mutableSetOf<Point>()

        return undecidedPoints.mapNotNull { start ->
            if (!visited.add(start)) return@mapNotNull null
            val queue = ArrayDeque<Point>().apply { add(start) }

            buildList {
                while (queue.isNotEmpty()) {
                    val point = queue.removeFirst()
                    add(point)
                    point.neighbors().forEach { neighbor ->
                        if (neighbor in undecidedPoints && visited.add(neighbor)) {
                            queue.add(neighbor)
                        }
                    }
                }
            }
        }
    }

    fun shapesThatWork(cluster: List<Point>, totalTraceCount: Int): Map<Point, Set<Char>> {
        // Collect shapes used by at least one valid assignment for each point in [cluster]
        val working = cluster.associateWith { mutableSetOf<Char>() }

        fun fill(index: Int) {
            if (index == cluster.size) {
                val resolved = resolvedShapeMap()
                val hasPrematureLoop = cluster.any { point ->
                    closedLoopLength(resolved, point)?.let { it < totalTraceCount } == true
                }

                if (!hasPrematureLoop) {
                    cluster.forEach { point ->
                        working.shapesAt(point).add(board.shapesAt(point).single())
                    }
                }
                return
            }

            val point = cluster[index]
            val candidates = board.shapesAt(point).toList()

            for (shape in candidates) {
                if (!isPossible(point, shape)) continue

                val original = board.shapesAt(point).toSet()
                try {
                    board.shapesAt(point).apply {
                        clear()
                        add(shape)
                    }
                    fill(index + 1)
                } finally {
                    // Restore original candidates
                    board.shapesAt(point).apply {
                        clear()
                        addAll(original)
                    }
                }
            }
        }

        fill(0)
        return working
    }

    private fun crossOutByClusters(totalTraceCount: Int): Boolean {
        val clusters = findUndecidedClusters()
        var changed = false
        clusters.forEach { cluster ->
            val supportedShapes = shapesThatWork(cluster, totalTraceCount)
            cluster.forEach { point ->
                val candidates = board.shapesAt(point)
                val supported = supportedShapes.getValue(point)
                if (candidates.retainAll(supported)) {
                    changed = true
                }
            }
        }
        return changed
    }

    fun closedLoopLength(loop: Map<Point, Char>, start: Point): Int? {
        val startDirs = loop[start]?.let(shapes::get) ?: return null
        var current = start
        var incoming: Direction? = null
        val visited = mutableSetOf(start)

        while (true) {
            val directions = loop[current]?.let(shapes::get) ?: return null
            val backDirection = incoming?.turnOpposite()
            if (backDirection != null && backDirection !in directions) return null

            val outgoing = directions.firstOrNull { it != backDirection } ?: return null
            val next = current.move(outgoing)

            if (next == start) {
                return visited.size.takeIf { outgoing.turnOpposite() in startDirs }
            }
            if (next !in loop || !visited.add(next)) return null

            current = next
            incoming = outgoing
        }
    }

    private fun deduce(totalTraceCount: Int) {
        while (true) {
            while (crossOutImpossibleShapes()) {
                // Keep applying local constraints until stable.
            }
            if (!crossOutByClusters(totalTraceCount)) return
        }
    }

    fun part2(): Long {
        deduce(board.size - walls.size)
        return printTime(resolvedShapeMap().toList())
    }
}