package com.aqeel.todo.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TodoDao {
    @Query("SELECT * FROM todos ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<TodoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(todo: TodoEntity)

    @Query("UPDATE todos SET done = NOT done WHERE id = :id")
    suspend fun toggle(id: Long)

    @Query("DELETE FROM todos WHERE id = :id")
    suspend fun delete(id: Long)
}
