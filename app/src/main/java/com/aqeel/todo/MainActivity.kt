package com.aqeel.todo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aqeel.todo.di.ServiceLocator
import com.aqeel.todo.ui.TodoApp
import com.aqeel.todo.viewmodel.TodoViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repo = ServiceLocator.repository(applicationContext)

        setContent {
            // simple factory without Hilt
            val vm = viewModel<TodoViewModel>(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        @Suppress("UNCHECKED_CAST")
                        return TodoViewModel(repo) as T
                    }
                }
            )
            TodoApp(vm)
        }
    }
}
