package com.aqeel.todo.domain

data class Todo(
    val id: Long,
    val title: String,
    val done: Boolean,
    val createdAt: Long
)
