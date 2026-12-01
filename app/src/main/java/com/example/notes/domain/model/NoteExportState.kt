package com.example.notes.domain.model

sealed interface NoteExportState {

    data object Idle : NoteExportState

    data object Success : NoteExportState

    data object Error : NoteExportState
}
