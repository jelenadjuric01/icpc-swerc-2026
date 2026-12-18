package visualize

/** Minimal JSON writer for the visualization data (maps, lists, strings, numbers, booleans, null). */
internal fun toJson(value: Any?): String = when (value) {
    null -> "null"
    is String -> quote(value)
    is Number, is Boolean -> value.toString()
    is Map<*, *> -> value.entries.joinToString(",", "{", "}") { (key, item) -> "${quote(key.toString())}:${toJson(item)}" }
    is Iterable<*> -> value.joinToString(",", "[", "]") { toJson(it) }
    else -> throw IllegalArgumentException("Unsupported JSON value: ${value::class}")
}

// '<' is escaped so a name like "</script>" can't break out of the page's <script> tag.
private fun quote(text: String): String = buildString {
    append('"')
    for (c in text) {
        when {
            c == '"' -> append("\\\"")
            c == '\\' -> append("\\\\")
            c == '<' -> append("\\u003c")
            c < ' ' -> append("\\u%04x".format(c.code))
            else -> append(c)
        }
    }
    append('"')
}
