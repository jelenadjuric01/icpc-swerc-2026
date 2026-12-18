import arcadecrane.main as arcadeCraneMain
import lastchristmas.main as lastChristmasMain
import arcadecrane.findArcadeCraneInputError
import arcadecrane.parseArcadeCraneOutput
import arcadecrane.simulate
import harness.normalizeInput
import harness.runWithInput
import lastchristmas.findLastChristmasInputError

fun main() {
    lastChristmasSamplesAndEdgeCases()
    lastChristmasInputValidation()
    arcadeCraneSamplesAndPermutations()
    arcadeCraneJudgeRejectsBadOutput()
    messyHandTypedInputIsNormalized()
    println("All contest solution tests passed.")
}

private fun messyHandTypedInputIsNormalized() {
    val messyChristmas = "﻿3 \r\n\r\n elton jose bowie eagles elvis wham nat joni bruce  minnie \r\n" +
        "elton madonna wham elvis andy donny madonna aha chuck judy\r\n" +
        "madonna heart whitney chuck joni wham john yoko nsync stevie\t\r\n\r\n"
    val cleanChristmas = normalizeInput(messyChristmas)
    check(findLastChristmasInputError(cleanChristmas) == null) { "normalized input should be valid" }
    check(solveLastChristmas(cleanChristmas) == "madonna")

    val cleanCrane = normalizeInput("\n 5\n3  5 2 1 4 \n\n")
    check(cleanCrane == "5\n3 5 2 1 4\n") { "unexpected normalization: $cleanCrane" }
    assertArcadeCraneSorts(cleanCrane)
    check(findArcadeCraneInputError("5 3 5 2 1 4") != null) { "single-line input must be rejected" }
}

private fun solveLastChristmas(input: String) = runWithInput(input, ::lastChristmasMain).trim()

private fun solveArcadeCrane(input: String) = runWithInput(input, ::arcadeCraneMain)

private fun lastChristmasSamplesAndEdgeCases() {
    check(
        solveLastChristmas(
            """
                3
                elton jose bowie eagles elvis wham nat joni bruce minnie
                elton madonna wham elvis andy donny madonna aha chuck judy
                madonna heart whitney chuck joni wham john yoko nsync stevie
            """.trimIndent(),
        ) == "madonna",
    )
    check(
        solveLastChristmas(
            """
                3
                maria a b wham c d e f maria wham
                wham g h maria i j k l wham m
                n o p q r s t u v maria
            """.trimIndent(),
        ) == "tie",
    )
    check(
        solveLastChristmas(
            """
                2
                b a b d e a e a b a
                b b b e d a d a a a
            """.trimIndent(),
        ) == "a",
    )

    check(solveLastChristmas("1\na b a c d e f g h i") == "a")
    check(
        solveLastChristmas(
            """
                2
                a b c d e f g h i j
                b a c d e f g h i j
            """.trimIndent(),
        ) == "tie",
    )
}

private fun lastChristmasInputValidation() {
    check(findLastChristmasInputError("1\na b c d e f g h i j") == null)
    check(findLastChristmasInputError("1\na b c") != null) { "too few names must be rejected" }
    check(findLastChristmasInputError("1\nA b c d e f g h i j") != null) { "uppercase must be rejected" }
    check(findLastChristmasInputError("2\na b c d e f g h i j") != null) { "missing line must be rejected" }
}

private fun arcadeCraneSamplesAndPermutations() {
    listOf(
        "5\n3 5 2 1 4",
        "6\n6 5 4 3 2 1",
        "9\n9 2 8 5 4 6 7 3 1",
        "5\n1 2 3 4 5",
    ).forEach(::assertArcadeCraneSorts)

    listOf(5, 6, 7).forEach { size ->
        forEachPermutation((1..size).toMutableList()) { values ->
            assertArcadeCraneSorts("$size\n${values.joinToString(" ")}")
        }
    }
    assertArcadeCraneSorts("1000\n${(1000 downTo 1).joinToString(" ")}")
}

private fun arcadeCraneJudgeRejectsBadOutput() {
    check(parseArcadeCraneOutput(5, "1\n4 1").isFailure) { "position n-1 must be rejected" }
    check(parseArcadeCraneOutput(5, "2\n1 1").isFailure) { "move count mismatch must be rejected" }
    check(parseArcadeCraneOutput(5, "").isFailure) { "empty output must be rejected" }
    // Official sample answer 1 must be accepted by our checker.
    val sampleMoves = parseArcadeCraneOutput(5, "3\n2 1\n3 1\n2 3").getOrThrow()
    check(simulate(listOf(3, 5, 2, 1, 4), sampleMoves).last() == listOf(1, 2, 3, 4, 5))
    check(findArcadeCraneInputError("5\n1 2 2 4 5") != null) { "non-permutation must be rejected" }
}

private fun assertArcadeCraneSorts(input: String) {
    check(findArcadeCraneInputError(input) == null) { "Test input is invalid: $input" }
    val values = input.trim().split(Regex("\\s+")).map(String::toInt)
    val size = values.first()
    val moves = parseArcadeCraneOutput(size, solveArcadeCrane(input)).getOrThrow()
    check(simulate(values.drop(1), moves).last() == (1..size).toList()) { "Moves did not sort input: $input" }
}

private fun forEachPermutation(values: MutableList<Int>, start: Int = 0, action: (List<Int>) -> Unit) {
    if (start == values.size) {
        action(values.toList())
        return
    }

    for (index in start until values.size) {
        swap(values, start, index)
        forEachPermutation(values, start + 1, action)
        swap(values, start, index)
    }
}

private fun swap(values: MutableList<Int>, first: Int, second: Int) {
    val value = values[first]
    values[first] = values[second]
    values[second] = value
}
