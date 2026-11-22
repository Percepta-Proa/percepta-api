package com.example.Percepta.util

object MarkdownSanitizer {
    private val fencedBlockRegex = Regex(
        """^\s*```(?:[A-Za-z0-9_-]+)?\s*\r?\n?([\s\S]*?)\r?\n?```\s*$""",
        RegexOption.DOT_MATCHES_ALL
    )

    fun sanitize(text: String?): String? {
        if (text == null) return null

        val trimmed = text.trim()
        if (trimmed.isEmpty()) return trimmed

        val fencedMatch = fencedBlockRegex.find(trimmed)
        if (fencedMatch != null) {
            val sanitized = fencedMatch.groupValues[1].trim()
            return sanitized.ifEmpty { trimmed }
        }

        val withoutOpeningFence = trimmed
            .replace(Regex("""^\s*```(?:[A-Za-z0-9_-]+)?\s*"""), "")
            .trim()

        val withoutClosingFence = withoutOpeningFence
            .replace(Regex("""\s*```\s*$"""), "")
            .trim()

        return withoutClosingFence.ifEmpty { trimmed }
    }
}
