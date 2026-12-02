package com.example.notes.data.local.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.notes.domain.model.Result as DomainResult
import com.example.notes.domain.repository.NoteRepository
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class RecycleBinCleanupWorker(
    appContext: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams), KoinComponent {

    private val noteRepository: NoteRepository by inject()

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val deleteAll = inputData.getBoolean(KEY_DELETE_ALL, false)

        if (deleteAll) {
            when (noteRepository.clearDeletedNotes()) {
                is DomainResult.Success -> Result.success()
                is DomainResult.Error -> Result.failure()
            }
        } else {
            val cutoffTimestamp = System.currentTimeMillis() - RETENTION_MILLIS
            when (noteRepository.deleteExpiredNotes(cutoffTimestamp)) {
                is DomainResult.Success -> Result.success()
                is DomainResult.Error -> Result.retry()
            }
        }
    }

    companion object {
        const val KEY_DELETE_ALL = "delete_all"
        private val RETENTION_MILLIS = TimeUnit.DAYS.toMillis(7L)
    }
}
