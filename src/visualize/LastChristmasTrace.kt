package visualize

import lastchristmas.isLastChristmasAnswerCorrect
import lastchristmas.main as lastChristmasMain

/**
 * Only counts what is in the lists (appearances overall and per position); it never decides a winner,
 * so the students apply the statement's rule themselves. The expected answer comes from the sample's .ans file.
 */
internal fun lastChristmasData(input: String, sampleAnswer: String?): Map<String, Any?> {
    val lists = input.trim().lines().drop(1).map { it.split(" ") }
    val run = runProgram(input, ::lastChristmasMain)
    val expected = sampleAnswer?.trim()
    return mapOf(
        "lists" to lists,
        "output" to run.output?.trim(),
        "error" to run.error,
        "expected" to expected,
        "match" to if (expected == null || run.output == null) null else isLastChristmasAnswerCorrect(expected, run.output),
        "counts" to artistCounts(lists),
    )
}

/** One row per artist: [name, total appearances, [hits at position 1..10]], most appearances first. */
private fun artistCounts(lists: List<List<String>>): List<List<Any>> {
    val totals = lists.flatten().groupingBy { it }.eachCount()
    return totals.entries
        .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
        .map { (artist, total) ->
            listOf(artist, total, (0 until 10).map { position -> lists.count { it[position] == artist } })
        }
}
