import util.Point
import util.printGraphviz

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

        // BFS visits lights in increasing shortest-path distance from this start.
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

        check(distanceByLight.size == graph.size) { "The wire graph must be connected" }
        return distanceByLight
    }

    fun part1(): Int {
        val maxDistByLight = graph.keys.associateWith { light ->
            // Get the farthest light's distance
            distancesFromLight(light).values.max()
        }
        return maxDistByLight.minBy { it.value }.key.toInt()
    }

    fun part2(pointsOf123: List<Point>, checkedLightId: String): Point {
        /*
        Test grid visually:
        4--9--2
        |  |  |
        1--6--5
        |  |  |
        3--8--7

            1 at: Point(11, 20)
            2 at Point(10, 22)
            3 at Point(12, 20)

            test should find 7? It should be at 12, 22
            real should find 2026 at Point(44, 37)

            Try the eight rotations/reflections and a translation until IDs 1, 2, and 3 match pointsOf123;
            apply that same transform to checkedLightId.

            Distances to the three anchors alone aren’t enough here:
            target 2026’s distances (10, 37, 14) fit six coordinates.
            Using the corner-based embedding resolves it to Point(44, 37)
         */
        val cornerIds = graph.filterValues { it.size == 2 }.keys.sorted()
        val distancesBetweenCorners = cornerIds.associateWith { cornerId ->
            val distances = distancesFromLight(cornerId)
            cornerIds
                .filter { it != cornerId }
                .associateWith { otherCornerId -> distances.getValue(otherCornerId) }
        }
        distancesBetweenCorners.forEach { (string, map) ->
            println("$string -> ${map.entries.joinToString { "${it.key}:${it.value}" }}")
        }
        /*
        Test corners and distances:
        2 -> 3:4, 4:2, 7:2
        3 -> 2:4, 4:2, 7:2
        4 -> 2:2, 3:2, 7:4
        7 -> 2:2, 3:2, 4:4

        Real corners and distances:
        1189 -> 1278:40, 226:80, 479:40
        1278 -> 1189:40, 226:40, 479:80
        226 -> 1189:80, 1278:40, 479:40
        479 -> 1189:40, 1278:80, 226:40
         */

        /*
          O -- A
          |    |
          B -- C
         */
        val maxD = distancesBetweenCorners.values.maxOf { it.values.max() }
        val side = maxD / 2
        val o = cornerIds.first()
        val a = distancesBetweenCorners[o]!!.entries.first { it.value == side }.key
        val b = distancesBetweenCorners[o]!!.entries.last { it.value == side }.key
        val c = distancesBetweenCorners[o]!!.entries.first { it.value == maxD }.key

        println("O=$o, A=$a, B=$b, C=$c, side=$side")
        // Test O=2, A=4, B=7, C=3, side=2
        // Real O=1189, A=1278, B=479, C=226, side=40

        // Distances from each selected corner to every light define temporary coordinates.
        val distanceFromO = distancesFromLight(o)
        val distanceFromA = distancesFromLight(a)
        val distanceFromB = distancesFromLight(b)
        val temporaryCoordinatesByLight = graph.keys.associateWith { lightId ->
            val distanceO = distanceFromO.getValue(lightId)
            val distanceA = distanceFromA.getValue(lightId)
            val distanceB = distanceFromB.getValue(lightId)
            val row = (distanceO + distanceA - side) / 2
            val column = (distanceO + distanceB - side) / 2
            Point(x = column, y = row)
        }
        val targetTemporaryCoordinate = temporaryCoordinatesByLight.getValue(checkedLightId)
        println("$checkedLightId temporary coordinate: $targetTemporaryCoordinate")

        // Finally, use the three known light coordinates to translate/rotate/reflect
        // these temporary coordinates into the puzzle’s coordinate system.
        require(pointsOf123.size == 3) { "Expected coordinates for lights 1, 2, and 3" }
        val anchorIds = listOf("1", "2", "3")
        val transforms: List<(Point) -> Point> = listOf(
            { Point(it.x, it.y) },
            { Point(-it.x, it.y) },
            { Point(it.x, -it.y) },
            { Point(-it.x, -it.y) },
            { Point(it.y, it.x) },
            { Point(-it.y, it.x) },
            { Point(it.y, -it.x) },
            { Point(-it.y, -it.x) }
        )
        val alignments = transforms.mapNotNull { transform ->
            // how much should I move the anchor to match the known light coordinate?
            val translation =
                pointsOf123[0] - transform(temporaryCoordinatesByLight.getValue(anchorIds[0]))

            // Do all three anchors match the known light coordinates after this transform and translation?
            val anchorsMatch = anchorIds.indices.all { index ->
                transform(temporaryCoordinatesByLight.getValue(anchorIds[index])) + translation ==
                    pointsOf123[index]
            }
            if (anchorsMatch) transform to translation else null
        }
        check(alignments.size == 1) {
            "Expected one grid orientation matching the known lights, found ${alignments.size}"
        }

        val (transform, translation) = alignments.single()
        return transform(targetTemporaryCoordinate) + translation
    }
}