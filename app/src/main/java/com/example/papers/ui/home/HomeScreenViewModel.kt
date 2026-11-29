package com.example.papers.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.papers.model.DocumentType
import com.example.papers.model.RecentDoc
import com.example.papers.storage.RecentDocumentsStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class HomeScreenViewModel(application: Application) : AndroidViewModel(application) {

    private val recentStore = RecentDocumentsStore.getInstance(application)

    private val _recentDocs = MutableStateFlow<List<RecentDoc>>(emptyList())
    private val _searchQuery = MutableStateFlow("")
    private val _selectedTypeFilter = MutableStateFlow<DocumentType?>(null)

    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    val selectedTypeFilter: StateFlow<DocumentType?> = _selectedTypeFilter.asStateFlow()
    val recentDocs: StateFlow<List<RecentDoc>> = _recentDocs.asStateFlow()

    val filteredDocs: StateFlow<List<RecentDoc>> = combine(
        _recentDocs,
        _searchQuery,
        _selectedTypeFilter
    ) { docs, query, typeFilter ->
        docs.filter { doc ->
            val matchesType = typeFilter == null || doc.fileType == typeFilter
            val matchesQuery = query.isBlank() ||
                doc.fileName.contains(query, ignoreCase = true) ||
                doc.fileType.displayLabel.contains(query, ignoreCase = true)
            matchesType && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun loadRecentDocs() {
        _recentDocs.value = recentStore.getRecentDocuments()
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onTypeFilterChanged(type: DocumentType?) {
        _selectedTypeFilter.value = if (_selectedTypeFilter.value == type) null else type
    }

    fun togglePin(uriString: String) {
        recentStore.togglePin(uriString)
        loadRecentDocs()
    }

    fun removeRecentDoc(uriString: String) {
        recentStore.removeRecentDocument(uriString)
        loadRecentDocs()
    }

    fun clearRecentDocs() {
        recentStore.clearRecentDocuments()
        loadRecentDocs()
    }
}
