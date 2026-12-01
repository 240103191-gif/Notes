package com.example.notes.presentation.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect

@Composable
fun DocumentExportEffect(
    fileName: String?,
    onPickerLaunched: () -> Unit,
    onDestinationSelected: (String?) -> Unit,
) {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain"),
        onResult = { uri -> onDestinationSelected(uri?.toString()) },
    )

    LaunchedEffect(fileName) {
        if (fileName == null) return@LaunchedEffect
        launcher.launch(fileName)
        onPickerLaunched()
    }
}
