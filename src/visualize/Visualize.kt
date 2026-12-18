package visualize

import arcadecrane.findArcadeCraneInputError
import harness.normalizeInput
import harness.runWithInput
import lastchristmas.findLastChristmasInputError
import com.sun.net.httpserver.HttpServer
import java.awt.Desktop
import java.io.File
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.URI
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

private val SAMPLES_ROOT = File("samples")
private val TEMPLATES_ROOT = File("visualizer")
private const val DATA_PLACEHOLDER = "/*DATA*/null"
private const val SERVE_TIMEOUT_SECONDS = 120L

internal data class ProgramRun(val output: String?, val error: String?)

/**
 * Runs the CURRENT code of a task on one sample and opens an interactive page of what it did.
 * Usage: `<lastchristmas|arcadecrane> <case>`, e.g. `arcadecrane 1` or `lastchristmas custom`.
 */
fun main(args: Array<String>) {
    require(args.size == 2) { "Usage: <lastchristmas|arcadecrane> <case>, e.g. arcadecrane 1" }
    val (taskId, caseName) = args
    val inputFile = File(SAMPLES_ROOT, "$taskId/$caseName.in")
    require(inputFile.isFile) { "No ${inputFile.path} — check the case name and that the working directory is the project root" }
    val input = normalizeInput(inputFile.readText())
    val sampleAnswer = File(SAMPLES_ROOT, "$taskId/$caseName.ans").takeIf { it.isFile }?.readText()

    val data = when (taskId) {
        "lastchristmas" -> validated(input, ::findLastChristmasInputError) { lastChristmasData(it, sampleAnswer) }
        "arcadecrane" -> validated(input, ::findArcadeCraneInputError) { arcadeCraneData(it, sampleAnswer) }
        else -> throw IllegalArgumentException("Unknown task '$taskId', expected lastchristmas or arcadecrane")
    } + mapOf("case" to inputFile.name)

    serveUntilOpened(renderPage(File(TEMPLATES_ROOT, "$taskId.html"), data))
}

/**
 * Serves the page from memory on 127.0.0.1 (nothing is written to disk), opens the browser,
 * and stops once the page has been loaded — the page is self-contained, so it keeps working in the tab.
 */
private fun serveUntilOpened(page: String) {
    val body = page.toByteArray()
    val loaded = CountDownLatch(1)
    val server = HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0)
    server.createContext("/") { exchange ->
        exchange.use {
            if (it.requestURI.path == "/") {
                it.responseHeaders.add("Content-Type", "text/html; charset=utf-8")
                it.sendResponseHeaders(200, body.size.toLong())
                it.responseBody.write(body)
                loaded.countDown()
            } else {
                it.sendResponseHeaders(404, -1) // e.g. the browser asking for /favicon.ico
            }
        }
    }
    server.start()
    val url = "http://127.0.0.1:${server.address.port}/"
    println("Visualization at $url")
    openInBrowser(URI(url))
    if (!loaded.await(SERVE_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
        println("The page wasn't opened within $SERVE_TIMEOUT_SECONDS s — run the configuration again.")
    }
    server.stop(0)
}

internal fun runProgram(input: String, program: () -> Unit): ProgramRun = try {
    ProgramRun(runWithInput(input, program), null)
} catch (e: Throwable) { // a crash of the students' code is shown on the page, not hidden
    val where = e.stackTrace.firstOrNull { frame -> LIBRARY_PREFIXES.none { frame.className.startsWith(it) } }
    val message = listOfNotNull(e::class.simpleName, e.message).joinToString(": ")
    ProgramRun(null, if (where == null) message else "$message (at ${where.fileName}:${where.lineNumber})")
}

private val LIBRARY_PREFIXES = listOf("java.", "jdk.", "kotlin.", "sun.")

private fun validated(input: String, findError: (String) -> String?, build: (String) -> Map<String, Any?>): Map<String, Any?> {
    findError(input)?.let { throw IllegalArgumentException("Invalid input: $it") }
    return build(input)
}

private fun renderPage(template: File, data: Map<String, Any?>): String {
    check(template.isFile) { "Missing template ${template.path}" }
    val html = template.readText()
    check(DATA_PLACEHOLDER in html) { "Template ${template.path} has no $DATA_PLACEHOLDER placeholder" }
    return html.replace(DATA_PLACEHOLDER, toJson(data))
}

private fun openInBrowser(url: URI) {
    val canBrowse = Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)
    val opened = canBrowse && runCatching { Desktop.getDesktop().browse(url) }
        .onFailure { println("Couldn't open the browser automatically: ${it.message}") }
        .isSuccess
    if (!opened) println("Click the link above to open it.")
}
