package com.example.keepnote.for_note

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface NoteDao {
    @Insert
    suspend fun insert(note: Note)

    @Update
    suspend fun update(note: Note)

    @Delete
    suspend fun delete(note: Note)

    @Query("SELECT * FROM notes ORDER BY id DESC")
    suspend  fun getNewNotes(): List<Note>

    @Query("SELECT * FROM notes ORDER BY title COLLATE NOCASE ASC")
    suspend fun getNotesByTitle(): List<Note>

    @Query("SELECT * FROM notes ORDER BY id ASC")
    suspend  fun getNotesOld(): List<Note>

    @Query(" SELECT * FROM notes WHERE title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%'")
    suspend fun searchNotes(query: String): List<Note>
}