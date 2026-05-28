package com.example.data

import kotlinx.coroutines.flow.Flow

class BibleRepository(private val dao: BibleDao) {

    val allSavedVerses: Flow<List<SavedVerse>> = dao.getAllSavedVerses()
    val favoriteVerses: Flow<List<SavedVerse>> = dao.getFavoriteVerses()
    val bookmarkedVerses: Flow<List<SavedVerse>> = dao.getBookmarkedVerses()
    val allJournalEntries: Flow<List<JournalEntry>> = dao.getAllJournalEntries()

    suspend fun toggleFavorite(verseText: String, reference: String, category: String) {
        val existing = dao.getSavedVerseByRef(reference)
        if (existing == null) {
            val nv = SavedVerse(
                verseText = verseText,
                verseReference = reference,
                category = category,
                userNote = "FAVORITE"
            )
            dao.insertSavedVerse(nv)
        } else {
            val notes = existing.userNote ?: ""
            val newNote = if (notes.contains("FAVORITE")) {
                notes.replace("FAVORITE", "").replace("||", "|").trim('|')
            } else {
                if (notes.isEmpty()) "FAVORITE" else "$notes|FAVORITE"
            }
            if (newNote.isEmpty()) {
                dao.deleteSavedVerseByRef(reference)
            } else {
                dao.updateSavedVerse(existing.copy(userNote = newNote))
            }
        }
    }

    suspend fun toggleBookmark(verseText: String, reference: String, category: String) {
        val existing = dao.getSavedVerseByRef(reference)
        if (existing == null) {
            val nv = SavedVerse(
                verseText = verseText,
                verseReference = reference,
                category = category,
                userNote = "BOOKMARK"
            )
            dao.insertSavedVerse(nv)
        } else {
            val notes = existing.userNote ?: ""
            val newNote = if (notes.contains("BOOKMARK")) {
                notes.replace("BOOKMARK", "").replace("||", "|").trim('|')
            } else {
                if (notes.isEmpty()) "BOOKMARK" else "$notes|BOOKMARK"
            }
            if (newNote.isEmpty()) {
                dao.deleteSavedVerseByRef(reference)
            } else {
                dao.updateSavedVerse(existing.copy(userNote = newNote))
            }
        }
    }

    suspend fun updateJournalEntry(entry: JournalEntry) {
        dao.updateJournalEntry(entry)
    }

    suspend fun insertJournalEntry(entry: JournalEntry) {
        dao.insertJournalEntry(entry)
    }

    suspend fun deleteJournalEntryById(id: Int) {
        dao.deleteJournalEntryById(id)
    }
}
