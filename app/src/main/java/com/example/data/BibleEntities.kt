package com.example.data

import androidx.room.*

@Entity(tableName = "saved_verses")
data class SavedVerse(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val verseText: String,
    val verseReference: String,
    val category: String,
    val userNote: String? = ""
) {
    // compatibility with repository/viewModel expectation
    val reference: String get() = verseReference
    val isFavorite: Boolean get() = userNote?.contains("FAVORITE") == true
    val isBookmarked: Boolean get() = userNote?.contains("BOOKMARK") == true
}

@Entity(tableName = "journal_entries")
data class JournalEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val category: String,
    val verseReference: String? = null,
    val linkedVerseReference: String? = null,
    val date: Long = System.currentTimeMillis()
) {
    // compatibility aliases
    val createdAt: Long get() = date
}
