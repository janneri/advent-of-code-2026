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

    private val items = inputLines.map { line ->
        val parts = line.split(" is ", limit = 2)
        val name = parts[0]
        val instructionText = parts[1]
        val ints = parseInts(instructionText)
        val instruction = when {
            instructionText.contains("at") -> IsAt(Point(ints[0], ints[1]))
            instructionText.contains("from") ->
                IsFrom(Point(ints[0], ints[1]), instructionText.substringAfter("from").trim())
            instructionText.contains("between") -> {
                instructionText.substringAfter("between").split(" and ").let { (i1, i2) ->
                    IsBetween(i1.trim(), i2.trim())
                }
            }
            else -> throw IllegalArgumentException("Unknown instruction: $line")
        }
        Item(name, instruction)
    }
    private val itemMap = items.associateBy { it.name }

    private fun findLocation(item: Item): Point {
        return when (item.instruction) {
            is IsAt -> item.instruction.p
            is IsFrom -> {
                val location = findLocation(itemMap.getValue(item.instruction.fromName))
                item.instruction.p + location
            }

            is IsBetween -> {
                val i1Pos = findLocation(itemMap.getValue(item.instruction.item1Name))
                val i2Pos = findLocation(itemMap.getValue(item.instruction.item2Name))
                Point((i1Pos.x + i2Pos.x) / 2, (i1Pos.y + i2Pos.y) / 2)
            }
        }
    }

    fun part1(): Point = findLocation(itemMap.getValue("SHOVEL"))

    fun part2(): Point {
        return Context().use { ctx ->
            val solver = ctx.mkSolver()
            val vars = mutableMapOf<String, Pair<RealExpr, RealExpr>>()
            val two = ctx.mkReal(2)

            fun point(name: String) = vars.getOrPut(name) {
                ctx.mkRealConst("${name}_x") to ctx.mkRealConst("${name}_y")
            }

            for ((name, instruction) in items) {
                when (instruction) {
                    is IsAt -> {
                        // name is fixed at an absolute coordinate: (x, y) = (p.x, p.y)
                        val (x, y) = point(name)
                        solver.add(ctx.mkEq(x, ctx.mkReal(instruction.p.x)))
                        solver.add(ctx.mkEq(y, ctx.mkReal(instruction.p.y)))
                    }

                    is IsFrom -> {
                        // name sits at an offset p from fromName: (ax, ay) = (bx, by) + (p.x, p.y)
                        val (ax, ay) = point(name)
                        val (bx, by) = point(instruction.fromName)
                        solver.add(ctx.mkEq(ax, ctx.mkAdd(bx, ctx.mkReal(instruction.p.x))))
                        solver.add(ctx.mkEq(ay, ctx.mkAdd(by, ctx.mkReal(instruction.p.y))))
                    }

                    is IsBetween -> {
                        // name is the midpoint of i1 and i2
                        // PointC = (PointA + PointB) / 2
                        // 2*(cx, cy) = (ax, ay) + (bx, by)
                        val (cx, cy) = point(name)
                        val (ax, ay) = point(instruction.item1Name)
                        val (bx, by) = point(instruction.item2Name)
                        solver.add(ctx.mkEq(ctx.mkMul(cx, two), ctx.mkAdd(ax, bx)))
                        solver.add(ctx.mkEq(ctx.mkMul(cy, two), ctx.mkAdd(ay, by)))
                    }
                }
            }

            val status = solver.check()
            check(status == Status.SATISFIABLE) {
                "Z3 could not find a solution: $status"
            }

            val model = solver.model
            val (x, y) = point("X")
            // evaluate the model's real-valued solution for X; Z3 reals come back as RatNum (numerator/denominator)
            val xr = model.eval(x, true) as RatNum
            val yr = model.eval(y, true) as RatNum
            Point(xr.numerator.int, yr.numerator.int)
        }
    }
}