package com.example.notes.domain.formatter

import com.example.notes.domain.model.NoteExportDocument

class NoteExportFormatter(
    private val fallbackName: String,
) {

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
            fileName = "$fallbackName.txt",
            text = text,
        )
    }
}
