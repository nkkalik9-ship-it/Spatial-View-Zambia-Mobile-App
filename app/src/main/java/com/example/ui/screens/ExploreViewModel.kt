package com.example.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.BookmarksStore
import com.example.data.repository.ListingRepository
import com.example.domain.model.EnquiryPayload
import com.example.domain.model.Listing
import com.example.domain.model.ListingCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ExploreUiState {
    data object Loading : ExploreUiState
    data class Success(
        val allListings: List<Listing>,
        val filteredListings: List<Listing>,
        val bookmarkedIds: Set<String>,
        val searchQuery: String,
        val selectedCategory: ListingCategory?,
        val selectedProvince: String,
        val savedOnly: Boolean,
    ) : ExploreUiState
    data class Error(val message: String) : ExploreUiState
}

class ExploreViewModel(
    private val repository: ListingRepository,
    private val bookmarksStore: BookmarksStore,
) : ViewModel() {

    private val rawListings = MutableStateFlow<List<Listing>>(emptyList())
    private val isLoading = MutableStateFlow(true)
    private val errorMessage = MutableStateFlow<String?>(null)

    private val searchQuery = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow<ListingCategory?>(null)
    private val selectedProvince = MutableStateFlow("All")
    private val savedOnly = MutableStateFlow(false)

    private val _enquiryStatus = MutableStateFlow<String?>(null)
    val enquiryStatus: StateFlow<String?> = _enquiryStatus.asStateFlow()

    val uiState: StateFlow<ExploreUiState> = combine(
        rawListings,
        isLoading,
        errorMessage,
        bookmarksStore.bookmarkedIds,
        combine(searchQuery, selectedCategory, selectedProvince, savedOnly) { q, cat, prov, saved ->
            FilterParams(q, cat, prov, saved)
        },
    ) { listings, loading, error, bookmarks, filters ->
        if (loading) {
            ExploreUiState.Loading
        } else if (error != null && listings.isEmpty()) {
            ExploreUiState.Error(error)
        } else {
            val filtered = applyFilters(listings, bookmarks, filters)
            ExploreUiState.Success(
                allListings = listings,
                filteredListings = filtered,
                bookmarkedIds = bookmarks,
                searchQuery = filters.query,
                selectedCategory = filters.category,
                selectedProvince = filters.province,
                savedOnly = filters.savedOnly,
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ExploreUiState.Loading,
    )

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            isLoading.value = true
            errorMessage.value = null
            repository.fetchPublishedListings()
                .onSuccess { rawListings.value = it }
                .onFailure { errorMessage.value = it.message ?: "Failed to load listings." }
            isLoading.value = false
        }
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun selectCategory(category: ListingCategory?) {
        selectedCategory.value = category
    }

    fun selectProvince(province: String) {
        selectedProvince.value = province
    }

    fun setSavedOnly(saved: Boolean) {
        savedOnly.value = saved
    }

    fun toggleBookmark(listingId: String) {
        viewModelScope.launch {
            bookmarksStore.toggleBookmark(listingId)
        }
    }

    fun recordListingView(listingId: String) {
        viewModelScope.launch {
            repository.incrementViews(listingId)
        }
    }

    fun submitEnquiry(payload: EnquiryPayload) {
        viewModelScope.launch {
            _enquiryStatus.value = null
            repository.submitEnquiry(payload)
                .onSuccess { _enquiryStatus.value = "SENT" }
                .onFailure { _enquiryStatus.value = it.message ?: "Failed to send enquiry." }
        }
    }

    fun clearEnquiryStatus() {
        _enquiryStatus.value = null
    }

    private fun applyFilters(
        listings: List<Listing>,
        bookmarks: Set<String>,
        filters: FilterParams,
    ): List<Listing> {
        return listings.filter { item ->
            val matchesSaved = !filters.savedOnly || item.id in bookmarks
            val matchesCat = filters.category == null || item.category == filters.category
            val matchesProv = filters.province == "All" ||
                item.province.equals(filters.province, ignoreCase = true)
            val q = filters.query.trim()
            val matchesQuery = q.isEmpty() ||
                item.name.contains(q, ignoreCase = true) ||
                item.location.contains(q, ignoreCase = true) ||
                item.province.contains(q, ignoreCase = true) ||
                item.description.contains(q, ignoreCase = true)

            matchesSaved && matchesCat && matchesProv && matchesQuery
        }
    }

    private data class FilterParams(
        val query: String,
        val category: ListingCategory?,
        val province: String,
        val savedOnly: Boolean,
    )

    companion object {
        fun factory(
            repository: ListingRepository,
            bookmarksStore: BookmarksStore,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ExploreViewModel(repository, bookmarksStore) as T
            }
        }
    }
}
