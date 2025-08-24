package com.aqeel.todo.data

import com.aqeel.todo.domain.Todo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface TodoRepository {
    fun observeTodos(): Flow<List<Todo>>
    suspend fun add(title: String)
    suspend fun toggle(id: Long)
    suspend fun delete(id: Long)
}

class TodoRepositoryImpl(
    private val dao: TodoDao
) : TodoRepository {

    override fun observeTodos(): Flow<List<Todo>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun add(title: String) {
        if (title.isBlank()) return
        val now = System.currentTimeMillis()
        val todo = Todo(
            id = System.nanoTime(), // simple unique id
            title = title.trim(),
            done = false,
            createdAt = now
        )
        dao.upsert(todo.toEntity())
    }

    override suspend fun toggle(id: Long) {
        dao.toggle(id)
    }

    override suspend fun delete(id: Long) {
        dao.delete(id)
    }
}
