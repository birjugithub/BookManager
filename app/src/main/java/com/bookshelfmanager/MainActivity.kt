package com.bookshelfmanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.bookshelfmanager.db.BookDatabase
import com.bookshelfmanager.screen.BookManagerScreen
import com.bookshelfmanager.ui.theme.BookManagerTheme
import com.bookshelfmanager.utils.PreferenceManager
import com.bookshelfmanager.viewModel.BookViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = BookDatabase.getDatabase(this)
        val dao = database.bookDao()
        val prefManager = PreferenceManager(this)

        val viewModel: BookViewModel by viewModels {
            BookViewModelFactory(dao, prefManager)
        }

        enableEdgeToEdge()
        setContent {
            val isDarkMode by viewModel.isDarkMode.collectAsState()
            BookManagerTheme(darkTheme = isDarkMode) {
                BookManagerScreen(viewModel = viewModel)
            }
        }
    }
}