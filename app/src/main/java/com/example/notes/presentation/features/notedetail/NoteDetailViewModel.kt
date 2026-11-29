package com.example.notes.presentation.features.notedetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.notes.domain.formatter.NoteExportFormatter
import com.example.notes.domain.model.LoadState
import com.example.notes.domain.model.NoteExportState
import com.example.notes.domain.model.Result
import com.example.notes.domain.model.toItemLoadState
import com.example.notes.domain.repository.NoteExportRepository
import com.example.notes.domain.repository.NoteRepository
import com.example.notes.presentation.components.withMinLoadingDelay
import com.example.notes.presentation.navigation.AppNavigator
import com.example.notes.presentation.navigation.Screen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val EXPORT_PENDING_KEY = "note_export_pending"

class NoteDetailViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val noteRepository: NoteRepository,
    private val exportFormatter: NoteExportFormatter,
    private val exportRepository: NoteExportRepository,
    private val navigator: AppNavigator,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<Screen.NoteDetailRoute>()

    private val _state = MutableStateFlow(
        NoteDetailState(
            exportState = if (savedStateHandle.get<Boolean>(EXPORT_PENDING_KEY) == true)
                NoteExportState.Error else NoteExportState.Idle,
        ),
    )
    val state: StateFlow<NoteDetailState> = _state.asStateFlow()

    private var nextExportRequestId = 0L

    init {
        if (savedStateHandle.get<Boolean>(EXPORT_PENDING_KEY) == true)
            savedStateHandle.remove<Boolean>(EXPORT_PENDING_KEY)
        loadNote()
    }

    fun onTitleChange(title: String) {
        _state.update { it.copy(title = title) }
    }

    fun onContentChange(content: String) {
        _state.update { it.copy(content = content) }
    }

    fun onFavouriteClick() {
        _state.update { it.copy(isFavourite = !it.isFavourite) }
    }

    fun onBackClick() {
        navigator.navigateBack()
    }

    fun onRetryClick() {
        loadNote()
    }

    fun onExportClick() {
        val currentState = _state.value
        if (!currentState.canExport) return

        nextExportRequestId += 1
        val document = exportFormatter.format(currentState.title, currentState.content)
        savedStateHandle[EXPORT_PENDING_KEY] = true
        _state.update {
            it.copy(
                exportState = NoteExportState.ChooseDestination(
                    requestId = nextExportRequestId,
                    document = document,
                ),
            )
        }
    }

    fun onExportPickerLaunched(requestId: Long) {
        _state.update { currentState ->
            val request = currentState.exportState as? NoteExportState.ChooseDestination
            if (request?.requestId != requestId) currentState
            else currentState.copy(exportState = NoteExportState.AwaitingDestination(request.document))
        }
    }

    fun onExportPickerFailed(requestId: Long) {
        val request = _state.value.exportState as? NoteExportState.ChooseDestination ?: return
        if (request.requestId != requestId) return

        savedStateHandle.remove<Boolean>(EXPORT_PENDING_KEY)
        _state.update { currentState ->
            val currentRequest = currentState.exportState as? NoteExportState.ChooseDestination
            if (currentRequest?.requestId != requestId) currentState
            else currentState.copy(exportState = NoteExportState.Error)
        }
    }

    fun onExportDestinationSelected(destination: String?) {
        val request = _state.value.exportState as? NoteExportState.AwaitingDestination ?: return

        if (destination == null) {
            savedStateHandle.remove<Boolean>(EXPORT_PENDING_KEY)
            _state.update { it.copy(exportState = NoteExportState.Idle) }
            return
        }

        if (destination.isBlank()) {
            savedStateHandle.remove<Boolean>(EXPORT_PENDING_KEY)
            _state.update { it.copy(exportState = NoteExportState.Error) }
            return
        }

        _state.update { it.copy(exportState = NoteExportState.Writing) }

        viewModelScope.launch {
            val result = exportRepository.export(destination, request.document)
            _state.update { currentState ->
                if (currentState.exportState !is NoteExportState.Writing) currentState
                else currentState.copy(
                    exportState = when (result) {
                        is Result.Success -> NoteExportState.Success
                        is Result.Error -> NoteExportState.Error
                    },
                )
            }
            savedStateHandle.remove<Boolean>(EXPORT_PENDING_KEY)
        }
    }

    fun onDismissExportResult() {
        _state.update { currentState ->
            if (currentState.exportState is NoteExportState.Success ||
                currentState.exportState is NoteExportState.Error
            ) currentState.copy(exportState = NoteExportState.Idle)
            else currentState
        }
    }

    fun onSaveClick() {
        val currentState = _state.value
        val originalNote = (currentState.noteState as? LoadState.Success)?.data ?: return
        if (currentState.title.isBlank() && currentState.content.isBlank()) return

        viewModelScope.launch {
            val updatedNote = originalNote.copy(
                title = currentState.title.trim(),
                content = currentState.content.trim(),
                isFavourite = currentState.isFavourite,
            )
            if (noteRepository.updateNote(updatedNote) is Result.Success) navigator.navigateBack()
        }
    }

    fun onDeleteClick() {
        val note = (_state.value.noteState as? LoadState.Success)?.data ?: return

        viewModelScope.launch {
            val deletedNote = note.copy(isDeleted = true)
            if (noteRepository.updateNote(deletedNote) is Result.Success) navigator.navigateBack()
        }
    }

    private fun loadNote() {
        viewModelScope.launch {
            _state.update { it.copy(noteState = LoadState.Loading) }

            val noteResult = withMinLoadingDelay {
                noteRepository.getNoteById(route.noteId)
            }

            val loadedNote = (noteResult as? Result.Success)?.data
            _state.update {
                it.copy(
                    noteState = noteResult.toItemLoadState(),
                    title = loadedNote?.title.orEmpty(),
                    content = loadedNote?.content.orEmpty(),
                    isFavourite = loadedNote?.isFavourite == true,
                )
            }
        }
    }
}
