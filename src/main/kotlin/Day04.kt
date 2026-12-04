class Day04(val inputLines: List<String>) {
    private val colors = "roygbv"

    private fun isValidBarcode(candidate: String, barcode: String): Boolean =
        barcode.indices.all { index ->
            barcode[index] == '?' || candidate[index % candidate.length] == barcode[index]
        }

    private fun findValidCandidate(barcode: String): String {
        for (candidateLength in 1..barcode.length) {
            val candidate = CharArray(candidateLength) { '?' }

            for (index in barcode.indices) {
                val color = barcode[index]
                if (color == '?') continue

                val candidateIndex = index % candidateLength
                if (candidate[candidateIndex] == '?') candidate[candidateIndex] = color
            }

            val result = String(candidate).replace('?', colors.first())
            if (isValidBarcode(result, barcode)) return result
        }

        throw IllegalStateException("Could not find a valid barcode of $barcode")
    }
    
    fun part1(): Int = inputLines.sumOf { barcode -> findValidCandidate(barcode).length }

    fun part2(): Int =
        findValidCandidate(inputLines.joinToString(separator = "") { it }).length
}