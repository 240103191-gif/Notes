package com.example.notes.data.local

import android.content.ContentResolver
import android.net.Uri
import com.example.notes.domain.model.NoteExportDocument
import com.example.notes.domain.model.Result
import com.example.notes.domain.repository.NoteExportRepository
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class NoteExportRepositoryImpl(
    private val contentResolver: ContentResolver,
) : NoteExportRepository {

    override suspend fun export(
        destination: String,
        document: NoteExportDocument,
    ): Result<Unit> = try {
        withContext(Dispatchers.IO) {
            val uri = Uri.parse(destination)
            val outputStream = contentResolver.openOutputStream(uri, "wt")
                ?: contentResolver.openOutputStream(uri)
                ?: throw IOException("Unable to open export document")

            outputStream.use {
                it.write(document.text.toByteArray(Charsets.UTF_8))
            }
        }
        Result.Success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.Error(e.message)
    }
}
