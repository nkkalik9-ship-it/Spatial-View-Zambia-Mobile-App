package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.Listing
import com.example.domain.model.ListingCategory
import com.example.ui.components.ListingCard

@Composable
fun HomeScreen(
    uiState: ExploreUiState,
    onSearchSubmit: (String) -> Unit,
    onCategoryClick: (ListingCategory) -> Unit,
    onDestinationClick: (String) -> Unit,
    onViewAllClick: () -> Unit,
    onListingClick: (Listing) -> Unit,
    onBookmarkToggle: (String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by remember { mutableStateOf("") }

    when (uiState) {
        is ExploreUiState.Loading -> {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(modifier = Modifier.testTag("home_loading"))
            }
        }
        is ExploreUiState.Error -> {
            Box(modifier = modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = uiState.message, style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = onRetry) {
                        Text(text = stringResource(R.string.retry))
                    }
                }
            }
        }
        is ExploreUiState.Success -> {
            val featured = remember(uiState.allListings) {
                uiState.allListings.filter { it.featured }.ifEmpty { uiState.allListings.take(4) }
            }

            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF1F1916),
                                        Color(0xFF3A2418),
                                    )
                                )
                            )
                            .padding(horizontal = 20.dp, vertical = 28.dp),
                    ) {
                        Column(modifier = Modifier.widthIn(max = 600.dp)) {
                            Text(
                                text = "ZAMBIA'S 360° VIRTUAL TOUR PLATFORM",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFF3B58E),
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.tagline),
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White,
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    OutlinedTextField(
                                        value = query,
                                        onValueChange = { query = it },
                                        placeholder = { Text(stringResource(R.string.search_placeholder)) },
                                        leadingIcon = {
                                            Icon(Icons.Filled.Search, contentDescription = null)
                                        },
                                        singleLine = true,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("home_search_input"),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Button(
                                        onClick = { onSearchSubmit(query) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .height(52.dp)
                                            .testTag("home_search_button"),
                                    ) {
                                        Text("Go")
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Column(modifier = Modifier.padding(top = 20.dp, start = 20.dp, end = 20.dp)) {
                        Text(
                            text = "Browse Categories",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ListingCategory.entries) { cat ->
                                FilterChip(
                                    selected = false,
                                    onClick = { onCategoryClick(cat) },
                                    label = { Text(cat.shortLabel) },
                                    modifier = Modifier.testTag("home_cat_${cat.name.lowercase()}"),
                                )
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 12.dp, top = 22.dp, bottom = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Featured Spaces",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        TextButton(onClick = onViewAllClick) {
                            Text("View all")
                        }
                    }
                }

                items(featured, key = { it.id }) { listing ->
                    Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                        ListingCard(
                            listing = listing,
                            isBookmarked = listing.id in uiState.bookmarkedIds,
                            onBookmarkToggle = { onBookmarkToggle(listing.id) },
                            onClick = { onListingClick(listing) },
                        )
                    }
                }

                item {
                    Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                        Text(
                            text = "Popular Destinations",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf("Lusaka" to "Lusaka", "Livingstone" to "Southern", "South Luangwa" to "Eastern")
                                .forEach { (label, province) ->
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { onDestinationClick(province) }
                                            .testTag("dest_${province.lowercase()}"),
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            modifier = Modifier.padding(vertical = 14.dp, horizontal = 10.dp),
                                        )
                                    }
                                }
                        }
                    }
                }
            }
        }
    }
}
