package com.example.notes.domain.model

data class NoteExportDocument(
    val fileName: String,
    val text: String,
) {

    companion object {

        private const val DEFAULT_FILE_NAME = "Untitled note"
        private const val MAX_FILE_NAME_LENGTH = 60
        private val INVALID_FILE_NAME_REGEX = Regex("""[\\/:*?"<>|\r\n\t]""")

        fun create(
            title: String,
            content: String,
        ): NoteExportDocument {
            val sanitizedName = title
                .trim()
                .replace(INVALID_FILE_NAME_REGEX, "_")
                .trimEnd(' ', '.')
                .let { if (it.endsWith(".txt", ignoreCase = true)) it.dropLast(4) else it }
                .take(MAX_FILE_NAME_LENGTH)
                .trimEnd(' ', '.')
                .ifBlank { DEFAULT_FILE_NAME }

            val text = listOf(title.trim(), content)
                .filter(String::isNotBlank)
                .joinToString("\n\n")

            return NoteExportDocument(
                fileName = "$sanitizedName.txt",
                text = text,
            )
        }
    }
}
