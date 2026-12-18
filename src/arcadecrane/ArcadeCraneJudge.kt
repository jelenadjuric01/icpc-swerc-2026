package arcadecrane

import harness.tokens

private const val MAX_OPERATIONS = 5000

data class CraneMove(val from: Int, val to: Int)

/** Returns a human-readable problem with [input], or null if it matches the statement's constraints. */
fun findArcadeCraneInputError(input: String): String? {
    val lines = input.trim().lines()
    if (lines.size != 2) return "Expected exactly 2 lines (n, then the n values), found ${lines.size}"
    val n = lines[0].trim().toIntOrNull() ?: return "First line must be an integer n"
    if (n !in 5..1000) return "n = $n must be in 5..1000"
    val plushies = lines[1].tokens().map { it.toIntOrNull() ?: return "'$it' is not an integer" }
    if (plushies.size != n) return "Expected $n cuteness values, found ${plushies.size}"
    if (plushies.sorted() != (1..n).toList()) return "Cuteness values must be a permutation of 1..$n"
    return null
}

/**
 * Any sequence of moves that sorts the row is accepted, so the output is checked by simulation
 * rather than compared to the sample answer. Returns the moves, or an error describing why the output is wrong.
 */
fun parseArcadeCraneOutput(n: Int, output: String): Result<List<CraneMove>> = runCatching {
    val numbers = output.tokens().map { requireNotNull(it.toIntOrNull()) { "'$it' is not an integer" } }
    val q = requireNotNull(numbers.firstOrNull()) { "Output is empty" }
    require(q in 0..MAX_OPERATIONS) { "q = $q must be in 0..$MAX_OPERATIONS" }
    require(numbers.size == 1 + 2 * q) { "q = $q needs ${2 * q} positions, found ${numbers.size - 1}" }
    numbers.drop(1).chunked(2).mapIndexed { index, (from, to) ->
        require(from in 1..n - 2 && to in 1..n - 2) {
            "Move ${index + 1} ($from $to): positions must be in 1..${n - 2}"
        }
        CraneMove(from, to)
    }
}

/** Grabs plushies at 1-indexed positions from..from+2 and re-inserts them so they end up at to..to+2. */
fun applyMove(row: List<Int>, move: CraneMove): List<Int> {
    val block = row.subList(move.from - 1, move.from + 2)
    val rest = row.subList(0, move.from - 1) + row.subList(move.from + 2, row.size)
    return rest.subList(0, move.to - 1) + block + rest.subList(move.to - 1, rest.size)
}

fun simulate(row: List<Int>, moves: List<CraneMove>): List<List<Int>> =
    moves.runningFold(row, ::applyMove)
