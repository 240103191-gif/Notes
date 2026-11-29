package com.example.notes.presentation.features.notedetail

import com.example.notes.domain.model.LoadState
import com.example.notes.domain.model.Note
import com.example.notes.domain.model.NoteExportState

data class NoteDetailState(
    val noteState: LoadState<Note> = LoadState.Loading,
    val title: String = "",
    val content: String = "",
    val isFavourite: Boolean = false,
    val exportState: NoteExportState = NoteExportState.Idle,
) {

    val canExport: Boolean
        get() = noteState is LoadState.Success &&
            (title.isNotBlank() || content.isNotBlank()) &&
            (exportState is NoteExportState.Idle ||
                exportState is NoteExportState.Success ||
                exportState is NoteExportState.Error)
}
