package com.example.notes.domain.formatter

import com.example.notes.domain.model.NoteExportDocument

class NoteExportFormatter(
    private val fallbackName: String,
) {

    private val invalidFileNameCharacters = Regex("""[\\/:*?"<>|\p{Cntrl}]""")

    fun format(
        title: String,
        content: String,
    ): NoteExportDocument {
        val trimmedTitle = title.trim()
        val text = when {
            trimmedTitle.isBlank() -> content
            content.isBlank() -> trimmedTitle
            else -> "$trimmedTitle\n\n$content"
        }

        return NoteExportDocument(
            fileName = createFileName(title),
            text = text,
        )
    }

    private fun createFileName(title: String): String {
        var name = title
            .trim()
            .replace(invalidFileNameCharacters, "_")
            .trimEnd { it.isWhitespace() || it == '.' }

        while (name.endsWith(".txt", ignoreCase = true)) {
            name = name.dropLast(4).trimEnd { it.isWhitespace() || it == '.' }
        }

        val limitedName = name
            .take(80)
            .let { if (it.lastOrNull()?.isHighSurrogate() == true) it.dropLast(1) else it }
            .trimEnd { it.isWhitespace() || it == '.' }
            .ifBlank { fallbackName }

        return "$limitedName.txt"
    }
}
