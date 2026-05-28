package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.data.BriefCounselResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class Tab {
    DAILY,
    SAVED,
    LIBRARY,
    FAVS,
    JOURNAL
}

sealed interface CounselState {
    object Idle : CounselState
    object Loading : CounselState
    data class Success(val response: BriefCounselResponse) : CounselState
    data class Error(val message: String) : CounselState
}

class BibleViewModel(private val repository: BibleRepository) : ViewModel() {

    // --- Tab Navigation State ---
    private val _currentTab = MutableStateFlow(Tab.DAILY)
    val currentTab: StateFlow<Tab> = _currentTab.asStateFlow()

    // --- Active Selected Library Category ---
    private val _selectedCategoryId = MutableStateFlow<String?>(null)
    val selectedCategoryId: StateFlow<String?> = _selectedCategoryId.asStateFlow()

    // --- Search counseling AI State ---
    val counselQuery = MutableStateFlow("")
    private val _counselState = MutableStateFlow<CounselState>(CounselState.Idle)
    val counselState: StateFlow<CounselState> = _counselState.asStateFlow()

    // --- Journal Form State ---
    private val _isWritingJournal = MutableStateFlow(false)
    val isWritingJournal: StateFlow<Boolean> = _isWritingJournal.asStateFlow()

    private val _editingJournalEntry = MutableStateFlow<JournalEntry?>(null)
    val editingJournalEntry: StateFlow<JournalEntry?> = _editingJournalEntry.asStateFlow()

    val journalTitleInput = MutableStateFlow("")
    val journalContentInput = MutableStateFlow("")
    val journalCategoryInput = MutableStateFlow("General")
    val journalVerseRefInput = MutableStateFlow<String?>(null)

    // --- Reactive Data Lists from Room DB ---
    val allSavedVerses: StateFlow<List<SavedVerse>> = repository.allSavedVerses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteVerses: StateFlow<List<SavedVerse>> = repository.favoriteVerses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarkedVerses: StateFlow<List<SavedVerse>> = repository.bookmarkedVerses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val journalEntries: StateFlow<List<JournalEntry>> = repository.allJournalEntries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Practical Helper states for dynamic bookmark check in UI ---
    val savedVersesMap: StateFlow<Map<String, SavedVerse>> = allSavedVerses
        .map { list -> list.associateBy { it.verseReference } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    // --- Action Handlers ---

    fun selectTab(tab: Tab) {
        _currentTab.value = tab
    }

    fun selectCategory(categoryId: String?) {
        _selectedCategoryId.value = categoryId
    }

    fun toggleFavorite(verseText: String, reference: String, category: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.toggleFavorite(verseText, reference, category)
        }
    }

    fun toggleBookmark(verseText: String, reference: String, category: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.toggleBookmark(verseText, reference, category)
        }
    }

    fun searchCounsel() {
        val query = counselQuery.value.trim()
        if (query.isEmpty()) return

        viewModelScope.launch {
            _counselState.value = CounselState.Loading
            try {
                val result = GeminiCounselor.seekCounsel(query)
                _counselState.value = CounselState.Success(result)
            } catch (e: Exception) {
                _counselState.value = CounselState.Error(e.message ?: "An unknown error occurred.")
            }
        }
    }

    fun clearCounsel() {
        _counselState.value = CounselState.Idle
        counselQuery.value = ""
    }

    // --- Journal Logic ---

    fun startWritingJournal(
        prefilledVerseRef: String? = null,
        prefilledVerseText: String? = null,
        prefilledCategory: String = "General"
    ) {
        journalTitleInput.value = if (prefilledVerseRef != null) "Reflection: $prefilledVerseRef" else ""
        journalContentInput.value = if (prefilledVerseText != null) "\"$prefilledVerseText\"\n\n" else ""
        journalCategoryInput.value = prefilledCategory
        journalVerseRefInput.value = prefilledVerseRef
        _editingJournalEntry.value = null
        _isWritingJournal.value = true
    }

    fun startEditingJournal(entry: JournalEntry) {
        journalTitleInput.value = entry.title
        journalContentInput.value = entry.content
        journalCategoryInput.value = entry.category
        journalVerseRefInput.value = entry.verseReference ?: entry.linkedVerseReference
        _editingJournalEntry.value = entry
        _isWritingJournal.value = true
    }

    fun cancelWritingJournal() {
        _isWritingJournal.value = false
        _editingJournalEntry.value = null
        journalTitleInput.value = ""
        journalContentInput.value = ""
        journalCategoryInput.value = "General"
        journalVerseRefInput.value = null
    }

    fun saveJournalEntry() {
        val title = journalTitleInput.value.trim()
        val content = journalContentInput.value.trim()
        val category = journalCategoryInput.value.trim()
        val verseRef = journalVerseRefInput.value

        if (title.isEmpty() || content.isEmpty()) return

        viewModelScope.launch(Dispatchers.IO) {
            val existing = _editingJournalEntry.value
            if (existing != null) {
                val updated = existing.copy(
                    title = title,
                    content = content,
                    category = category,
                    verseReference = verseRef,
                    linkedVerseReference = verseRef
                )
                repository.updateJournalEntry(updated)
            } else {
                val newEntry = JournalEntry(
                    title = title,
                    content = content,
                    category = category,
                    verseReference = verseRef,
                    linkedVerseReference = verseRef,
                    date = System.currentTimeMillis()
                )
                repository.insertJournalEntry(newEntry)
            }
            _isWritingJournal.value = false
            _editingJournalEntry.value = null
        }
    }

    fun deleteJournalEntry(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteJournalEntryById(id)
        }
    }
}

// --- Factory for ViewModel creation ---
class BibleViewModelFactory(private val repository: BibleRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BibleViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BibleViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
