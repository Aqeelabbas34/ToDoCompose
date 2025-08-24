package com.aqeel.todo.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.aqeel.todo.domain.Todo

@Entity(tableName = "todos")
data class TodoEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val done: Boolean,
    val createdAt: Long
)

fun TodoEntity.toDomain() = Todo(id, title, done, createdAt)
fun Todo.toEntity() = TodoEntity(id, title, done, createdAt)
