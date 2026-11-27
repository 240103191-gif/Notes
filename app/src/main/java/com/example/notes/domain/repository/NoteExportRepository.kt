package com.example.notes.domain.repository

import com.example.notes.domain.model.NoteExportDocument
import com.example.notes.domain.model.Result

interface NoteExportRepository {

    suspend fun export(
        destination: String,
        document: NoteExportDocument,
    ): Result<Unit>
}
