import com.microsoft.z3.Context
import com.microsoft.z3.RatNum
import com.microsoft.z3.RealExpr
import com.microsoft.z3.Status
import util.Point
import util.parseInts

class Day07(inputLines: List<String>) {
    data class Item(val name: String, val instruction: Instruction)
    sealed interface Instruction
    data class IsAt(val p: Point) : Instruction
    data class IsFrom(val p: Point, val fromName: String) : Instruction
    data class IsBetween(val item1Name: String, val item2Name: String) : Instruction

    private val items = inputLines.map(::parseItem)
    private val itemMap = items.associateBy { it.name }

    private fun parseItem(line: String): Item {
        val (name, instructionText) = line.split(" is ", limit = 2)
        val instruction = when {
            instructionText.startsWith("at ") -> {
                val (x, y) = parseInts(instructionText)
                IsAt(Point(x, y))
            }
            " from " in instructionText -> {
                val (x, y) = parseInts(instructionText)
                IsFrom(Point(x, y), instructionText.substringAfter(" from ").trim())
            }
            instructionText.startsWith("between ") -> {
                val (item1, item2) = instructionText.substringAfter("between ").split(" and ", limit = 2)
                IsBetween(item1, item2)
            }
            else -> throw IllegalArgumentException("Unknown instruction: $line")
        }
        return Item(name, instruction)
    }

    private fun findLocation(item: Item): Point =
        when (val instruction = item.instruction) {
            is IsAt -> instruction.p
            is IsFrom -> instruction.p + findLocation(itemMap.getValue(instruction.fromName))
            is IsBetween -> {
                val item1 = findLocation(itemMap.getValue(instruction.item1Name))
                val item2 = findLocation(itemMap.getValue(instruction.item2Name))
                (item1 + item2) / 2
            }
        }

    fun part1(): Point = findLocation(itemMap.getValue("SHOVEL"))

    fun part2(): Point = Context().use { ctx ->
        val solver = ctx.mkSolver()
        val variables = mutableMapOf<String, Pair<RealExpr, RealExpr>>()
        val two = ctx.mkReal(2)

        fun point(name: String) = variables.getOrPut(name) {
            ctx.mkRealConst("${name}_x") to ctx.mkRealConst("${name}_y")
        }

        for ((name, instruction) in items) {
            when (instruction) {
                is IsAt -> {
                    // name is fixed at an absolute coordinate: (x, y) = (p.x, p.y)
                    val (x, y) = point(name)
                    solver.add(
                        ctx.mkEq(x, ctx.mkReal(instruction.p.x)),
                        ctx.mkEq(y, ctx.mkReal(instruction.p.y)),
                    )
                }

                is IsFrom -> {
                    // name sits at an offset p from fromName: (ax, ay) = (bx, by) + (p.x, p.y)
                    val (ax, ay) = point(name)
                    val (bx, by) = point(instruction.fromName)
                    solver.add(
                        ctx.mkEq(ax, ctx.mkAdd(bx, ctx.mkReal(instruction.p.x))),
                        ctx.mkEq(ay, ctx.mkAdd(by, ctx.mkReal(instruction.p.y))),
                    )
                }

                is IsBetween -> {
                    // name is the midpoint of i1 and i2
                    // PointC = (PointA + PointB) / 2
                    // 2*(cx, cy) = (ax, ay) + (bx, by)
                    val (cx, cy) = point(name)
                    val (ax, ay) = point(instruction.item1Name)
                    val (bx, by) = point(instruction.item2Name)
                    solver.add(
                        ctx.mkEq(ctx.mkMul(cx, two), ctx.mkAdd(ax, bx)),
                        ctx.mkEq(ctx.mkMul(cy, two), ctx.mkAdd(ay, by)),
                    )
                }
            }
        }

        val status = solver.check()
        check(status == Status.SATISFIABLE) {
            "Z3 could not find a solution: $status"
        }

        val model = solver.model
        val (x, y) = point("X")
        // Evaluate the model's real-valued solution for X; Z3 reals come back as RatNum (numerator/denominator)
        val xr = model.eval(x, true) as RatNum
        val yr = model.eval(y, true) as RatNum
        Point(xr.numerator.int, yr.numerator.int)
    }
}