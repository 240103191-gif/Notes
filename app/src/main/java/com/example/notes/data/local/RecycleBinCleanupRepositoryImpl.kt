package com.example.notes.data.local

import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.notes.data.local.worker.RecycleBinCleanupWorker
import com.example.notes.domain.model.Result
import com.example.notes.domain.repository.RecycleBinCleanupRepository
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first

private const val PERIODIC_CLEANUP_WORK_NAME = "recycle_bin_periodic_cleanup"
private const val IMMEDIATE_CLEANUP_WORK_NAME = "recycle_bin_immediate_cleanup"
private const val CLEANUP_INTERVAL_HOURS = 24L

class RecycleBinCleanupRepositoryImpl(
    private val workManager: WorkManager,
) : RecycleBinCleanupRepository {

    override fun schedulePeriodicCleanup() {
        val request = PeriodicWorkRequestBuilder<RecycleBinCleanupWorker>(
            CLEANUP_INTERVAL_HOURS,
            TimeUnit.HOURS,
        ).build()

        workManager.enqueueUniquePeriodicWork(
            PERIODIC_CLEANUP_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }

    override suspend fun clearRecycleBin(): Result<Unit> = try {
        val request = OneTimeWorkRequestBuilder<RecycleBinCleanupWorker>()
            .setInputData(workDataOf(RecycleBinCleanupWorker.KEY_DELETE_ALL to true))
            .build()

        workManager.enqueueUniqueWork(
            IMMEDIATE_CLEANUP_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request,
        )

        val workInfo = workManager
            .getWorkInfoByIdFlow(request.id)
            .first { it != null && it.state.isFinished }

        if (workInfo?.state == WorkInfo.State.SUCCEEDED) Result.Success(Unit) else Result.Error()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.Error(e.message)
    }
}
