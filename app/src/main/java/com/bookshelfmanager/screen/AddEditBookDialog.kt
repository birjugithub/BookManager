package com.bookshelfmanager.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.bookshelfmanager.model.Book

@Composable
fun AddEditBookDialog(
    initialBook: Book? = null,
    onDismiss: () -> Unit,
    onConfirm: (String, String, Int) -> Unit
) {
    var title by remember { mutableStateOf(initialBook?.title ?: "") }
    var author by remember { mutableStateOf(initialBook?.author ?: "") }
    var rating by remember { mutableIntStateOf(initialBook?.rating ?: 3) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialBook == null) "Add New Book" else "Edit Book") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Book Title") })
                OutlinedTextField(value = author, onValueChange = { author = it }, label = { Text("Author Name") })

                Column {
                    Text("Rating", style = MaterialTheme.typography.labelMedium)
                    Slider(
                        value = rating.toFloat(),
                        onValueChange = { rating = it.toInt() },
                        valueRange = 1f..5f,
                        steps = 3
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(title, author, rating) }, enabled = title.isNotBlank()) {
                Text("Save")
            }
        }
    )
}