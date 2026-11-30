package com.example.notes.presentation.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.example.notes.domain.model.NoteExportState

@Composable
fun DocumentExportEffect(
    request: NoteExportState.ChooseDestination?,
    onPickerLaunched: (Long) -> Unit,
    onPickerFailed: (Long) -> Unit,
    onDestinationSelected: (String?) -> Unit,
) {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain"),
        onResult = { uri -> onDestinationSelected(uri?.toString()) },
    )

    LaunchedEffect(request?.requestId) {
        val currentRequest = request ?: return@LaunchedEffect
        try {
            launcher.launch(currentRequest.document.fileName)
            onPickerLaunched(currentRequest.requestId)
        } catch (_: Exception) {
            onPickerFailed(currentRequest.requestId)
        }
    }
}
