package com.bookshelfmanager.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.bookshelfmanager.model.Book
import com.bookshelfmanager.viewModel.BookViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookManagerScreen(viewModel: BookViewModel) {
    val books by viewModel.booksState.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val showFavorites by viewModel.showFavoritesOnly.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var bookToEdit by remember { mutableStateOf<Book?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("My Book Collection") },
                    actions = {
                        IconButton(onClick = { viewModel.toggleTheme(!isDarkMode) }) {
                            Icon(
                                imageVector = if (isDarkMode) Icons.Default.WbSunny else Icons.Default.Brightness4,
                                contentDescription = "Toggle Theme"
                            )
                        }
                        IconButton(onClick = { showSortMenu = true }) {
                            Icon(Icons.Default.Sort, contentDescription = "Sort")
                        }
                        DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                            DropdownMenuItem(
                                text = { Text("Sort by Title") },
                                onClick = { viewModel.updateSortOrder("TITLE"); showSortMenu = false }
                            )
                            DropdownMenuItem(
                                text = { Text("Sort by Rating") },
                                onClick = { viewModel.updateSortOrder("RATING"); showSortMenu = false }
                            )
                            DropdownMenuItem(
                                text = { Text("Sort by Date") },
                                onClick = { viewModel.updateSortOrder("DATE"); showSortMenu = false }
                            )
                        }
                    }
                )
                TabRow(selectedTabIndex = if (showFavorites) 1 else 0) {
                    Tab(selected = !showFavorites, onClick = { viewModel.setFavoritesFilter(false) }) {
                        Text("All", modifier = Modifier.padding(12.dp))
                    }
                    Tab(selected = showFavorites, onClick = { viewModel.setFavoritesFilter(true) }) {
                        Text("Favorites", modifier = Modifier.padding(12.dp))
                    }
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).fillMaxSize()) {
            items(books, key = { it.id }) { book ->
                val dismissState = rememberSwipeToDismissBoxState(
                    confirmValueChange = { value ->
                        if (value == SwipeToDismissBoxValue.EndToStart) {
                            viewModel.deleteBook(book)
                            scope.launch {
                                val result = snackbarHostState.showSnackbar(
                                    message = "Deleted ${book.title}",
                                    actionLabel = "Undo",
                                    duration = SnackbarDuration.Short
                                )
                                if (result == SnackbarResult.ActionPerformed) {
                                    viewModel.undoDelete()
                                }
                            }
                            true
                        } else false
                    }
                )

                SwipeToDismissBox(
                    state = dismissState,
                    enableDismissFromStartToEnd = false,
                    backgroundContent = {
                        val color = if (dismissState.dismissDirection == SwipeToDismissBoxValue.EndToStart)
                            Color.Red.copy(alpha = 0.8f) else Color.Transparent
                        Box(
                            Modifier.fillMaxSize().background(color).padding(horizontal = 20.dp),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null, tint = Color.White)
                        }
                    },
                    content = {
                        BookItem(
                            book = book,
                            onToggleFavorite = { viewModel.toggleFavorite(book) },
                            onDelete = { viewModel.deleteBook(book) },
                            onClick = { bookToEdit = book } // Triggers Edit Popup
                        )
                    }
                )
            }
        }

        if (showAddDialog) {
            AddEditBookDialog(
                onDismiss = { showAddDialog = false },
                onConfirm = { t, a, r ->
                    viewModel.addBook(t, a, r) // Date is handled inside viewModel.addBook
                    showAddDialog = false
                }
            )
        }

        bookToEdit?.let { book ->
            AddEditBookDialog(
                initialBook = book,
                onDismiss = { bookToEdit = null },
                onConfirm = { t, a, r ->
                    viewModel.updateBook(book.copy(
                        title = t,
                        author = a,
                        rating = r
                    ))
                    bookToEdit = null
                }
            )
        }
    }
}
