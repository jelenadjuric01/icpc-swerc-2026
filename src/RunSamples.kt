import arcadecrane.main as arcadeCraneMain
import lastchristmas.main as lastChristmasMain
import arcadecrane.findArcadeCraneInputError
import arcadecrane.parseArcadeCraneOutput
import arcadecrane.simulate
import harness.normalizeInput
import harness.runWithInput
import harness.tokens
import lastchristmas.findLastChristmasInputError
import lastchristmas.isLastChristmasAnswerCorrect
import java.io.File

private val SAMPLES_ROOT = File("samples")
private const val TRACE_MAX_N = 15

private sealed interface Verdict {
    data class Accepted(val details: List<String> = emptyList()) : Verdict
    data class WrongAnswer(val reason: String, val details: List<String> = emptyList()) : Verdict
    data object NoExpectedAnswer : Verdict
    data object InvalidInput : Verdict
}

private class Task(
    val id: String,
    val title: String,
    val solution: () -> Unit,
    val findInputError: (String) -> String?,
    val judge: (input: String, expected: String?, actual: String) -> Verdict,
)

private val TASKS = listOf(
    Task("lastchristmas", "Last Christmas", ::lastChristmasMain, ::findLastChristmasInputError, ::judgeLastChristmas),
    Task("arcadecrane", "Arcade Crane", ::arcadeCraneMain, ::findArcadeCraneInputError, ::judgeArcadeCrane),
)

/**
 * Usage: no args runs every task; `<task>` runs all its cases; `<task> <case>...` runs only those,
 * e.g. `arcadecrane 1 custom` — handy for debugging one input at a time.
 */
fun main(args: Array<String>) {
    check(SAMPLES_ROOT.isDirectory) { "No '${SAMPLES_ROOT.path}' folder — set the working directory to the project root" }
    if (args.isEmpty()) return TASKS.forEach { runTask(it) }
    val task = requireNotNull(TASKS.find { it.id == args[0] }) {
        "Unknown task '${args[0]}', expected one of ${TASKS.map { it.id }}"
    }
    runTask(task, args.drop(1).toSet())
}

private fun runTask(task: Task, onlyCases: Set<String> = emptySet()) {
    println("════════ ${task.title} ════════")
    val inputs = File(SAMPLES_ROOT, task.id).listFiles { f -> f.extension == "in" }.orEmpty()
        .filter { onlyCases.isEmpty() || it.nameWithoutExtension in onlyCases }
        .sortedWith(compareBy({ it.nameWithoutExtension.toIntOrNull() == null }, { it.nameWithoutExtension.toIntOrNull() }, { it.name }))
    require(inputs.isNotEmpty()) { "No case named $onlyCases in samples/${task.id}" }
    val verdicts = inputs.map { runCase(task, it) }
    val accepted = verdicts.count { it is Verdict.Accepted }
    val judged = verdicts.count { it is Verdict.Accepted || it is Verdict.WrongAnswer }
    val invalid = verdicts.count { it is Verdict.InvalidInput }
    val unjudged = verdicts.count { it is Verdict.NoExpectedAnswer }
    println("${task.title}: $accepted/$judged judged cases accepted, $unjudged without .ans, $invalid invalid input\n")
}

private fun runCase(task: Task, inputFile: File): Verdict {
    val raw = inputFile.readText()
    val input = normalizeInput(raw)
    val expected = File(inputFile.parentFile, "${inputFile.nameWithoutExtension}.ans").takeIf { it.exists() }?.readText()
    println("▶ ${inputFile.name}")
    printBlock("input", input)
    if (input != raw) println("    (whitespace cleaned up — this is exactly what the solution receives)")

    task.findInputError(input)?.let {
        println("  ⚠️  INVALID INPUT: $it\n")
        return Verdict.InvalidInput
    }
    expected?.let { printBlock("sample answer", it) }

    val actual = try {
        runWithInput(input, task.solution)
    } catch (e: Throwable) { // also StackOverflowError / TODO() from an edited solution; reported, then next case
        println("  💥 RUNTIME ERROR: ${e::class.simpleName}: ${e.message}")
        println("     at ${e.stackTrace.firstOrNull { it.className.startsWith(task.id) } ?: e.stackTrace.firstOrNull()}\n")
        return Verdict.WrongAnswer("runtime error")
    }
    printBlock("your output", actual)

    return task.judge(input, expected, actual).also(::printVerdict)
}

private fun judgeLastChristmas(input: String, expected: String?, actual: String): Verdict = when {
    expected == null -> Verdict.NoExpectedAnswer
    isLastChristmasAnswerCorrect(expected, actual) -> Verdict.Accepted()
    else -> Verdict.WrongAnswer("expected '${expected.trim()}', got '${actual.trim()}'")
}

// Any sorting sequence is accepted, so the sample answer is only displayed, never compared.
private fun judgeArcadeCrane(input: String, @Suppress("UNUSED_PARAMETER") expected: String?, actual: String): Verdict {
    val numbers = input.tokens().map(String::toInt)
    val n = numbers.first()
    val moves = parseArcadeCraneOutput(n, actual).getOrElse { return Verdict.WrongAnswer(it.message.orEmpty()) }
    val states = simulate(numbers.drop(1), moves)
    val trace = if (n <= TRACE_MAX_N) craneTrace(states, moves.map { "${it.from} → ${it.to}" }) else emptyList()
    return if (states.last() == (1..n).toList()) {
        Verdict.Accepted(trace)
    } else {
        Verdict.WrongAnswer("row is not sorted at the end: ${states.last().joinToString(" ")}", trace)
    }
}

private fun craneTrace(states: List<List<Int>>, labels: List<String>): List<String> =
    (listOf("start") + labels).zip(states) { label, row -> "%-8s %s".format(label, row.joinToString(" ")) }

private fun printVerdict(verdict: Verdict) {
    when (verdict) {
        is Verdict.Accepted -> {
            printDetails(verdict.details)
            println("  ✅ ACCEPTED\n")
        }
        is Verdict.WrongAnswer -> {
            printDetails(verdict.details)
            println("  ❌ WRONG ANSWER: ${verdict.reason}\n")
        }
        Verdict.NoExpectedAnswer -> println("  ℹ️  no .ans file — add one next to the .in to get a verdict\n")
        Verdict.InvalidInput -> Unit
    }
}

private fun printDetails(details: List<String>) {
    if (details.isNotEmpty()) printBlock("crane moves", details.joinToString("\n"))
}

private fun printBlock(label: String, text: String) {
    println("  $label:")
    text.trimEnd().lines().forEach { println("    $it") }
}
