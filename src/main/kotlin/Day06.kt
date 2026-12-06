import util.Point

// See puzzle in https://adventofcode.com/2026/day/6

class Day06(val inputLines: List<String>) {
    @OptIn(ExperimentalStdlibApi::class)
    private val graph: Map<String, MutableSet<String>> = buildMap {
        inputLines.forEach { line ->
            val (from, to) = line.split("-")
            to.split(",").forEach { toNode ->
                getOrPutIfMissing(from) { mutableSetOf() }.add(toNode)
                getOrPutIfMissing(toNode) { mutableSetOf() }.add(from)
            }
        }
    }

    private fun distancesFromLight(start: String): Map<String, Int> {
        val distanceByLight = mutableMapOf(start to 0)
        val queue = ArrayDeque<String>().apply { addLast(start) }

        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            val nextDistance = distanceByLight.getValue(current) + 1
            graph.getValue(current).forEach { neighbor ->
                if (neighbor !in distanceByLight) {
                    distanceByLight[neighbor] = nextDistance
                    queue.addLast(neighbor)
                }
            }
        }

        return distanceByLight
    }

    fun part1(): Int = graph.keys.associateWith { light ->
            // Get the farthest light's distance
            distancesFromLight(light).values.max()
        }
        // Center light is the one with the minimum of the farthest distances
        .minBy { it.value }.key.toInt()

    private fun temporaryCoordinatesByLight(): Map<String, Point> {
        val corners = graph.filterValues { it.size == 2 }.keys.sorted()

        // Use an arbitrary corner as the origin; the two adjacent corners define the axes.
        val origin = corners.first()
        val distanceFromOrigin = distancesFromLight(origin)
        val maxDist = corners.maxOf { distanceFromOrigin.getValue(it) }
        val sideLength = maxDist / 2

        val adjacentCorners = corners.filter {
            it != origin && distanceFromOrigin.getValue(it) == sideLength
        }

        val distanceFromColumnCorner = distancesFromLight(adjacentCorners[0])
        val distanceFromRowCorner = distancesFromLight(adjacentCorners[1])
        val coordinates = graph.keys.associateWith { lightId ->
            val distanceO = distanceFromOrigin.getValue(lightId)
            val distanceA = distanceFromColumnCorner.getValue(lightId)
            val distanceB = distanceFromRowCorner.getValue(lightId)
            // Each pair of distances counts one axis twice and the other once across the side.
            val rowNumerator = distanceO + distanceA - sideLength
            val columnNumerator = distanceO + distanceB - sideLength
            Point(x = columnNumerator / 2, y = rowNumerator / 2)
        }

        return coordinates
    }

    private fun findPuzzleCoordinateTransform(
        temporaryCoordinates: Map<String, Point>,
        knownCoordinates: Map<String, Point>
    ): (Point) -> Point {
        val orientations: List<(Point) -> Point> = listOf(
            { Point(it.x, it.y) },
            { Point(-it.x, it.y) },
            { Point(it.x, -it.y) },
            { Point(-it.x, -it.y) },
            { Point(it.y, it.x) },
            { Point(-it.y, it.x) },
            { Point(it.y, -it.x) },
            { Point(-it.y, -it.x) }
        )

        val (referenceLightId, referenceCoordinate) = knownCoordinates.entries.first()
        // Try each grid symmetry, translating it to match one light and checking the others.
        val (orient, translation) = orientations.firstNotNullOf { orient ->
            val translation =
                referenceCoordinate - orient(temporaryCoordinates.getValue(referenceLightId))
            val anchorsMatch = knownCoordinates.all { (lightId, coordinate) ->
                orient(temporaryCoordinates.getValue(lightId)) + translation == coordinate
            }
            if (anchorsMatch) orient to translation else null
        }

        return { point -> orient(point) + translation }
    }

    fun part2(knownCoordinates: Map<String, Point>, checkedLightId: String): Point {
        val temporaryCoordinates = temporaryCoordinatesByLight()
        val toPuzzleCoordinates = findPuzzleCoordinateTransform(temporaryCoordinates, knownCoordinates)
        return toPuzzleCoordinates(temporaryCoordinates.getValue(checkedLightId))
    }
}