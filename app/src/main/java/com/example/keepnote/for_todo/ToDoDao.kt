package com.example.keepnote.for_todo

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
@Dao
interface ToDoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(todo: ToDo)

    @Update
    suspend fun update(toDo: ToDo)

    @Delete
    suspend fun delete(toDo: ToDo)

    @Query("SELECT * FROM ToDos ORDER BY id DESC")
    suspend  fun getNewToDos(): List<ToDo>

    @Query("SELECT * FROM ToDos ORDER BY title COLLATE NOCASE ASC")
    suspend fun getToDosByTitle(): List<ToDo>

    @Query("SELECT * FROM ToDos ORDER BY id ASC")
    suspend  fun getToDosOld(): List<ToDo>

    @Query(" SELECT * FROM ToDos WHERE title LIKE '%' || :query || '%'")
    suspend fun searchToDos(query: String): List<ToDo>

    @Query("UPDATE ToDos SET notifyTime = NULL WHERE id = :todoId")
    suspend fun clearNotifyTime(todoId: Int)
}