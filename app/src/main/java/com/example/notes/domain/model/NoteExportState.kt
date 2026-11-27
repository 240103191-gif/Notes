package com.example.notes.domain.model

sealed interface NoteExportState {

    data object Idle : NoteExportState

    data class ChooseDestination(
        val requestId: Long,
        val document: NoteExportDocument,
    ) : NoteExportState

    data class AwaitingDestination(
        val document: NoteExportDocument,
    ) : NoteExportState

    data object Writing : NoteExportState

    data object Success : NoteExportState

    data object Error : NoteExportState
}
