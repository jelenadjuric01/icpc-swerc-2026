package visualize

import arcadecrane.parseArcadeCraneOutput
import arcadecrane.simulate
import harness.tokens
import arcadecrane.main as arcadeCraneMain

private const val RAW_OUTPUT_PREVIEW = 2000

internal fun arcadeCraneData(input: String, sampleAnswer: String?): Map<String, Any?> {
    val lines = input.trim().lines()
    val n = lines[0].toInt()
    val initial = lines[1].split(" ").map(String::toInt)
    val run = runProgram(input, ::arcadeCraneMain)
    val parsed = run.output?.let { parseArcadeCraneOutput(n, it) }
    val moves = parsed?.getOrNull()
    return mapOf(
        "n" to n,
        "initial" to initial,
        "moves" to moves.orEmpty().map { listOf(it.from, it.to) },
        "sorted" to moves?.let { simulate(initial, it).last() == (1..n).toList() },
        "runtimeError" to run.error,
        "outputError" to parsed?.exceptionOrNull()?.message,
        "rawOutput" to run.output?.take(RAW_OUTPUT_PREVIEW),
        "sampleMoveCount" to sampleAnswer?.tokens()?.firstOrNull()?.toIntOrNull(),
    )
}
