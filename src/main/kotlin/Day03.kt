import util.Point
import util.Vec
import util.permutations

class Day03(inputLines: List<String>) {
    private val treeList = buildList {
        inputLines.forEachIndexed { y, line ->
            line.forEachIndexed { x, tile ->
                if (tile == '#') add(Point(x, y))
            }
        }
    }
    private val treeSet = treeList.toSet()

    private fun isSquare(p1: Point, p2: Point): Boolean {
        val edge1 = Vec(p2.x - p1.x, p2.y - p1.y)
        val edge2 = edge1.turnRight()
        val edge3 = edge2.turnRight()

        val p3 = p2 + edge2
        val p4 = p3 + edge3

        return p3 in treeSet && p4 in treeSet
    }


    fun part1(): Int = treeList.permutations().count { (p1, p2) ->
        p1.y == p2.y && p1.x < p2.x && isSquare(p1, p2)
    }

    fun part2(): Int =
        treeList.permutations().count { (p1, p2) -> isSquare(p1, p2) } / 2
}