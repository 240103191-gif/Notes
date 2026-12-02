package com.example.notes.data.local.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.notes.data.local.db.entity.NoteEntity

@Dao
interface NoteDao {

    @Query("SELECT * FROM notes WHERE is_deleted = 0 ORDER BY created_at DESC")
    suspend fun getAllNotes(): List<NoteEntity>

    @Query("SELECT * FROM notes WHERE is_deleted = 0 AND is_favourite = 1 ORDER BY created_at DESC")
    suspend fun getFavouriteNotes(): List<NoteEntity>

    @Query("SELECT * FROM notes WHERE is_deleted = 1 ORDER BY COALESCE(deleted_at, created_at) DESC")
    suspend fun getDeletedNotes(): List<NoteEntity>

    @Query("SELECT * FROM notes WHERE id = :id LIMIT 1")
    suspend fun getNoteById(id: Long): NoteEntity?

    @Insert
    suspend fun insertNote(note: NoteEntity)

    @Update
    suspend fun updateNote(note: NoteEntity)

    @Delete
    suspend fun deleteNote(note: NoteEntity)

    @Query("DELETE FROM notes WHERE is_deleted = 1 AND deleted_at IS NOT NULL AND deleted_at <= :cutoffTimestamp")
    suspend fun deleteExpiredNotes(cutoffTimestamp: Long)

    @Query("DELETE FROM notes WHERE is_deleted = 1")
    suspend fun clearDeletedNotes()
}
