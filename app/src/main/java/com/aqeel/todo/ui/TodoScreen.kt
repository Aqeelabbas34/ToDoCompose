package com.aqeel.todo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aqeel.todo.viewmodel.Filter
import com.aqeel.todo.viewmodel.TodoUiState
import com.aqeel.todo.viewmodel.TodoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoApp(vm: TodoViewModel) {
    val state by vm.state.collectAsState()

    MaterialTheme(colorScheme = lightColorScheme()) {
        Scaffold(
            topBar = { TopAppBar(title = { Text("Compose To-Do") }) },
            floatingActionButton = { AddTodoFab(onAdd = vm::add) }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                FilterRow(
                    state = state,
                    onChange = vm::setFilter
                )
                Divider()
                if (state.visible.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No tasks here. Add one!")
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.visible, key = { it.id }) { todo ->
                            ElevatedCard(Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = todo.done,
                                        onCheckedChange = { vm.toggle(todo.id) }
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = todo.title,
                                        modifier = Modifier.weight(1f),
                                        textDecoration = if (todo.done) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                    IconButton(onClick = { vm.delete(todo.id) }) {
                                        Icon(
                                            imageVector = Icons.Filled.Delete,
                                            contentDescription = "Delete"
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterRow(state: TodoUiState, onChange: (Filter) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChipX(
            selected = state.filter == Filter.ALL,
            onClick = { onChange(Filter.ALL) },
            label = "All (${state.counts.first})"
        )
        FilterChipX(
            selected = state.filter == Filter.ACTIVE,
            onClick = { onChange(Filter.ACTIVE) },
            label = "Active (${state.counts.second})"
        )
        FilterChipX(
            selected = state.filter == Filter.DONE,
            onClick = { onChange(Filter.DONE) },
            label = "Done (${state.counts.third})"
        )
    }
}

@Composable
private fun FilterChipX(selected: Boolean, onClick: () -> Unit, label: String) {
    AssistChip(
        onClick = onClick,
        label = { Text(label) },
        leadingIcon = if (selected) {
            { Icon(imageVector = Icons.Filled.Check, contentDescription = null) }
        } else null
    )
}

@Composable
private fun AddTodoFab(onAdd: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    FloatingActionButton(onClick = { open = true }) {
        Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = "Add"
        )
    }
    if (open) {
        AddTodoDialog(
            onDismiss = { open = false },
            onConfirm = { title ->
                onAdd(title)
                open = false
            }
        )
    }
}

@Composable
private fun AddTodoDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    val focus = LocalFocusManager.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Task") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = { Text("e.g., Buy milk") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (text.isNotBlank()) onConfirm(text)
                        focus.clearFocus()
                    }
                )
            )
        },
        confirmButton = {
            TextButton(
                enabled = text.isNotBlank(),
                onClick = { onConfirm(text) }
            ) { Text("Add") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )

}
@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun TodoAppPreview() {
    // Fake state with some sample tasks
    val fakeState = TodoUiState(
        all = listOf(
            com.aqeel.todo.domain.Todo(1, "Buy milk", false, System.currentTimeMillis()),
            com.aqeel.todo.domain.Todo(2, "Walk the dog", true, System.currentTimeMillis()),
            com.aqeel.todo.domain.Todo(3, "Study Compose", false, System.currentTimeMillis())
        ),
        filter = Filter.ALL
    )

    // Instead of using real ViewModel, directly show UI using parts of your screen
    MaterialTheme {
        Scaffold(
            topBar = { TopAppBar(title = { Text("Compose To-Do") }) },
            floatingActionButton = { FloatingActionButton(onClick = {}) {
                Icon(imageVector = Icons.Filled.Add, contentDescription = "Add")
            }}
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                FilterRow(state = fakeState, onChange = {})
                Divider()
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(fakeState.visible, key = { it.id }) { todo ->
                        ElevatedCard(Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(checked = todo.done, onCheckedChange = {})
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = todo.title,
                                    modifier = Modifier.weight(1f),
                                    textDecoration = if (todo.done) TextDecoration.LineThrough else TextDecoration.None
                                )
                                IconButton(onClick = {}) {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = "Delete"
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

