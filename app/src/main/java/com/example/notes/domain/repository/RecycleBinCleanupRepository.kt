package com.example.notes.domain.repository

import com.example.notes.domain.model.Result

interface RecycleBinCleanupRepository {

    fun schedulePeriodicCleanup()

    suspend fun clearRecycleBin(): Result<Unit>
}
