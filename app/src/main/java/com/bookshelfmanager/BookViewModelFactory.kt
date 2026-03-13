package com.bookshelfmanager

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.bookshelfmanager.dto.BookDao
import com.bookshelfmanager.utils.PreferenceManager
import com.bookshelfmanager.viewModel.BookViewModel

class BookViewModelFactory(
    private val dao: BookDao,
    private val prefManager: PreferenceManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BookViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BookViewModel(dao, prefManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}