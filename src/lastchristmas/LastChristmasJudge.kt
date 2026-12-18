package lastchristmas

import harness.tokens

private val NAME = Regex("[a-z]{1,20}")

/** Returns a human-readable problem with [input], or null if it matches the statement's constraints. */
fun findLastChristmasInputError(input: String): String? {
    val lines = input.trim().lines()
    val n = lines.first().trim().toIntOrNull() ?: return "First line must be an integer n"
    if (n !in 1..100) return "n = $n must be in 1..100"
    if (lines.size - 1 != n) return "Expected $n top-10 lines, found ${lines.size - 1}"
    lines.drop(1).forEachIndexed { index, line ->
        val names = line.trim().split(" ")
        if (names.size != 10) return "List ${index + 1} has ${names.size} names, expected exactly 10 (single spaces)"
        names.firstOrNull { !NAME.matches(it) }?.let {
            return "List ${index + 1}: '$it' must be 1..20 lowercase letters a-z"
        }
    }
    return null
}

fun isLastChristmasAnswerCorrect(expected: String, actual: String): Boolean =
    expected.tokens() == actual.tokens()
