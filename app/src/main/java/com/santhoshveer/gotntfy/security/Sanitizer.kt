package com.santhoshveer.gotntfy.security

object Sanitizer {
    const val TITLE_MAX = 100
    const val MESSAGE_MAX = 1000

    private val blockedBlocks = listOf(
        Regex("<script[^>]*>.*?</script>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)),
        Regex("<style[^>]*>.*?</style>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)),
        Regex("<iframe[^>]*>.*?</iframe>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)),
        Regex("<object[^>]*>.*?</object>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)),
        Regex("<embed[^>]*>.*?</embed>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
    )

    private val htmlTag = Regex("<[^>]*>")
    private val dangerousScheme = Regex("(?i)\\b(?:javascript|vbscript|file)\\s*:")
    private val dataHtmlScheme = Regex("(?i)\\bdata\\s*:\\s*text/html[^\\s]*")
    private val inlineWhitespace = Regex("[ \\t\\r\\n]+")
    private val excessiveNewlines = Regex("\\n{3,}")

    private fun stripUnsafe(input: String, allowMultiline: Boolean): String {
        var text = input.replace("\r\n", "\n").replace("\r", "\n")
        for (pattern in blockedBlocks) {
            text = pattern.replace(text, "")
        }
        text = htmlTag.replace(text, "")
        text = dangerousScheme.replace(text, "")
        text = dataHtmlScheme.replace(text, "")
        text = text.replace("<", "").replace(">", "")
        val filtered = buildString(text.length) {
            for (ch in text) {
                val isBidi = ch in '\u202a'..'\u202e' ||
                    ch in '\u2066'..'\u2069' ||
                    ch == '\u200e' ||
                    ch == '\u200f' ||
                    ch == '\u061c'
                if (isBidi) continue
                if (ch.isISOControl()) {
                    if (allowMultiline && (ch == '\n' || ch == '\t')) {
                        append(ch)
                    } else if (!allowMultiline && (ch == '\n' || ch == '\t')) {
                        append(' ')
                    }
                    continue
                }
                append(ch)
            }
        }
        return if (allowMultiline) {
            excessiveNewlines.replace(filtered, "\n\n").trim()
        } else {
            inlineWhitespace.replace(filtered, " ").trim()
        }
    }

    fun cleanTitle(raw: String, fallback: String): String {
        val cleaned = stripUnsafe(raw, allowMultiline = false)
        return cleaned.ifBlank { fallback }.take(TITLE_MAX)
    }

    fun cleanMessage(raw: String): String {
        return stripUnsafe(raw, allowMultiline = true).take(MESSAGE_MAX)
    }
}
