package com.bookshelfmanager.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bookshelfmanager.dto.BookDao
import com.bookshelfmanager.model.Book
import com.bookshelfmanager.utils.PreferenceManager
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BookViewModel(
    private val dao: BookDao,
    private val dataStore: PreferenceManager
) : ViewModel() {

    private var recentlyDeletedBook: Book? = null

    private val _showFavoritesOnly = MutableStateFlow(false)
    val showFavoritesOnly = _showFavoritesOnly.asStateFlow()

    val booksState = combine(
        dao.getAllBooks(),
        dataStore.sortOrderFlow,
        _showFavoritesOnly
    ) { list, sortOrder, favoritesOnly ->
        val filteredList = if (favoritesOnly) list.filter { it.isFavorite } else list

        when (sortOrder) {
            "TITLE" -> filteredList.sortedBy { it.title }
            "AUTHOR" -> filteredList.sortedBy { it.author }
            "RATING" -> filteredList.sortedByDescending { it.rating }
            "DATE" -> filteredList.sortedByDescending { it.dateAdded } // Most recent first
            else -> filteredList.sortedByDescending { it.dateAdded }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val isDarkMode = dataStore.isDarkModeFlow.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), false
    )


    fun addBook(title: String, author: String, rating: Int) {
        val currentDate = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date())
        viewModelScope.launch {
            dao.insertBook(
                Book(
                    title = title,
                    author = author,
                    date = currentDate,
                    rating = rating
                )
            )
        }
    }

    fun updateBook(book: Book) {
        viewModelScope.launch {
            dao.updateBook(book)
        }
    }

    fun deleteBook(book: Book) {
        recentlyDeletedBook = book
        viewModelScope.launch {
            dao.deleteBook(book)
        }
    }

    fun undoDelete() {
        recentlyDeletedBook?.let { book ->
            viewModelScope.launch {
                dao.insertBook(book)
                recentlyDeletedBook = null
            }
        }
    }


    fun toggleFavorite(book: Book) {
        viewModelScope.launch {
            dao.updateBook(book.copy(isFavorite = !book.isFavorite))
        }
    }

    fun setFavoritesFilter(showOnly: Boolean) {
        _showFavoritesOnly.value = showOnly
    }

    fun updateSortOrder(order: String) = viewModelScope.launch {
        dataStore.saveSortOrder(order)
    }

    fun toggleTheme(enabled: Boolean) = viewModelScope.launch {
        dataStore.toggleTheme(enabled)
    }
}