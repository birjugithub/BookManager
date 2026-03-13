package com.bookshelfmanager.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "books")
data class Book(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val author: String,
    val date: String, // This will store the formatted date (e.g., "Mar 13, 2026")
    val rating: Int = 1,
    val dateAdded: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false
)