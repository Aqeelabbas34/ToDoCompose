package com.aqeel.todo.di

import android.content.Context
import com.aqeel.todo.data.AppDatabase
import com.aqeel.todo.data.TodoRepository
import com.aqeel.todo.data.TodoRepositoryImpl

object ServiceLocator {
    @Volatile private var db: AppDatabase? = null
    @Volatile private var repo: TodoRepository? = null

    fun repository(context: Context): TodoRepository {
        val appDb = db ?: AppDatabase.build(context.applicationContext).also { db = it }
        return repo ?: TodoRepositoryImpl(appDb.todoDao()).also { repo = it }
    }
}
