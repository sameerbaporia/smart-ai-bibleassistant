package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface BibleDao {
    @Query("SELECT * FROM saved_verses")
    fun getAllSavedVerses(): Flow<List<SavedVerse>>

    @Query("SELECT * FROM saved_verses WHERE userNote LIKE '%FAVORITE%'")
    fun getFavoriteVerses(): Flow<List<SavedVerse>>

    @Query("SELECT * FROM saved_verses WHERE userNote LIKE '%BOOKMARK%'")
    fun getBookmarkedVerses(): Flow<List<SavedVerse>>

    @Query("SELECT * FROM saved_verses WHERE verseReference = :reference LIMIT 1")
    suspend fun getSavedVerseByRef(reference: String): SavedVerse?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedVerse(verse: SavedVerse)

    @Update
    suspend fun updateSavedVerse(verse: SavedVerse)

    @Query("DELETE FROM saved_verses WHERE verseReference = :reference")
    suspend fun deleteSavedVerseByRef(reference: String)

    // Journal queries
    @Query("SELECT * FROM journal_entries ORDER BY date DESC")
    fun getAllJournalEntries(): Flow<List<JournalEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJournalEntry(entry: JournalEntry)

    @Update
    suspend fun updateJournalEntry(entry: JournalEntry)

    @Query("DELETE FROM journal_entries WHERE id = :id")
    suspend fun deleteJournalEntryById(id: Int)
}
