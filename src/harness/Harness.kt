package harness

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.PrintStream

/**
 * Runs an unmodified contest solution (which reads stdin with `readln()` and writes with `println()`)
 * against [input] and returns everything it printed.
 * Works because Kotlin's `readln()` reads `System.in` afresh on every call, without buffering ahead.
 */
fun runWithInput(input: String, solution: () -> Unit): String {
    val originalIn = System.`in`
    val originalOut = System.out
    val captured = ByteArrayOutputStream()
    try {
        System.setIn(ByteArrayInputStream(input.toByteArray()))
        System.setOut(PrintStream(captured, true))
        solution()
    } finally {
        System.setIn(originalIn)
        System.setOut(originalOut)
    }
    return captured.toString()
}

/**
 * Contest solutions split on single spaces, so hand-typed input is cleaned first:
 * BOM, CRLF, blank lines, leading/trailing and repeated whitespace.
 */
fun normalizeInput(raw: String): String =
    raw.removePrefix("﻿").lines()
        .map { it.trim().replace(Regex("\\s+"), " ") }
        .filter { it.isNotEmpty() }
        .joinToString("\n", postfix = "\n")

fun String.tokens(): List<String> = trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
