package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.bookmarksDataStore by preferencesDataStore(name = "spatialview_bookmarks")

class BookmarksStore(private val context: Context) {
    private val bookmarksKey = stringSetPreferencesKey("saved_listing_ids")

    val bookmarkedIds: Flow<Set<String>> = context.bookmarksDataStore.data.map { prefs ->
        prefs[bookmarksKey] ?: emptySet()
    }

    suspend fun toggleBookmark(listingId: String) {
        context.bookmarksDataStore.edit { prefs ->
            val current = prefs[bookmarksKey] ?: emptySet()
            prefs[bookmarksKey] = if (listingId in current) {
                current - listingId
            } else {
                current + listingId
            }
        }
    }
}
