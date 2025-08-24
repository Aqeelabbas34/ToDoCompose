package com.aqeel.todo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aqeel.todo.data.TodoRepository
import com.aqeel.todo.domain.Todo
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class Filter { ALL, ACTIVE, DONE }

data class TodoUiState(
    val all: List<Todo> = emptyList(),
    val filter: Filter = Filter.ALL
) {
    val visible: List<Todo>
        get() = when (filter) {
            Filter.ALL -> all
            Filter.ACTIVE -> all.filter { !it.done }
            Filter.DONE -> all.filter { it.done }
        }

    val counts: Triple<Int, Int, Int>
        get() = Triple(all.size, all.count { !it.done }, all.count { it.done })
}

class TodoViewModel(
    private val repository: TodoRepository
) : ViewModel() {

    private val filter = MutableStateFlow(Filter.ALL)

    val state: StateFlow<TodoUiState> =
        combine(repository.observeTodos(), filter) { list, f ->
            TodoUiState(all = list, filter = f)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TodoUiState())

    fun setFilter(f: Filter) { filter.value = f }

    fun add(title: String) = viewModelScope.launch { repository.add(title) }
    fun toggle(id: Long) = viewModelScope.launch { repository.toggle(id) }
    fun delete(id: Long) = viewModelScope.launch { repository.delete(id) }
}
