package bg.pu.mobileapps.tasks.util

data class ParsedText(val title: String, val description: String)


object SharedTextParser {

    fun parse(text: String): ParsedText {
        val trimmed = text.trim()
        val firstLine = trimmed.substringBefore('\n').trim()
        val rest = trimmed.substringAfter('\n', "").trim()

        return if (firstLine.length <= TaskValidator.MAX_TITLE_LENGTH) {
            ParsedText(title = firstLine, description = rest)
        } else {
            ParsedText(
                title = firstLine.take(TaskValidator.MAX_TITLE_LENGTH).trim(),
                description = trimmed
            )
        }
    }
}