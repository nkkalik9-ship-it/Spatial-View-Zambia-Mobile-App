package com.example.ui.navigation

import android.net.Uri
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.ExploreUiState
import com.example.ui.screens.ExploreViewModel
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ListingDetailScreen
import com.example.ui.screens.TourViewerScreen

private object Routes {
    const val HOME = "home"
    const val EXPLORE = "explore"
    const val SAVED = "saved"
    const val DETAIL = "detail/{listingId}"
    const val TOUR = "tour/{tourUrl}"

    fun detail(id: String) = "detail/${Uri.encode(id)}"
    fun tour(url: String) = "tour/${Uri.encode(url)}"
}

@Composable
fun AppNavHost(viewModel: ExploreViewModel) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val enquiryStatus by viewModel.enquiryStatus.collectAsStateWithLifecycle()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute in listOf(Routes.HOME, Routes.EXPLORE, Routes.SAVED)

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentRoute == Routes.HOME,
                        onClick = {
                            navController.navigate(Routes.HOME) {
                                launchSingleTop = true
                            }
                        },
                        icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_home)) },
                        modifier = Modifier.testTag("bottom_nav_home"),
                    )
                    NavigationBarItem(
                        selected = currentRoute == Routes.EXPLORE,
                        onClick = {
                            viewModel.setSavedOnly(false)
                            navController.navigate(Routes.EXPLORE) {
                                launchSingleTop = true
                            }
                        },
                        icon = { Icon(Icons.Filled.Explore, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_explore)) },
                        modifier = Modifier.testTag("bottom_nav_explore"),
                    )
                    NavigationBarItem(
                        selected = currentRoute == Routes.SAVED,
                        onClick = {
                            viewModel.setSavedOnly(true)
                            navController.navigate(Routes.SAVED) {
                                launchSingleTop = true
                            }
                        },
                        icon = { Icon(Icons.Filled.Favorite, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_saved)) },
                        modifier = Modifier.testTag("bottom_nav_saved"),
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    uiState = uiState,
                    onSearchSubmit = { q ->
                        viewModel.setSavedOnly(false)
                        viewModel.updateSearchQuery(q)
                        navController.navigate(Routes.EXPLORE)
                    },
                    onCategoryClick = { cat ->
                        viewModel.setSavedOnly(false)
                        viewModel.selectCategory(cat)
                        navController.navigate(Routes.EXPLORE)
                    },
                    onDestinationClick = { province ->
                        viewModel.setSavedOnly(false)
                        viewModel.selectProvince(province)
                        navController.navigate(Routes.EXPLORE)
                    },
                    onViewAllClick = {
                        viewModel.setSavedOnly(false)
                        viewModel.selectCategory(null)
                        viewModel.selectProvince("All")
                        navController.navigate(Routes.EXPLORE)
                    },
                    onListingClick = { listing ->
                        navController.navigate(Routes.detail(listing.id))
                    },
                    onBookmarkToggle = viewModel::toggleBookmark,
                    onRetry = viewModel::refresh,
                )
            }

            composable(Routes.EXPLORE) {
                ExploreScreen(
                    uiState = uiState,
                    onQueryChange = viewModel::updateSearchQuery,
                    onCategorySelect = viewModel::selectCategory,
                    onProvinceSelect = viewModel::selectProvince,
                    onListingClick = { listing ->
                        navController.navigate(Routes.detail(listing.id))
                    },
                    onBookmarkToggle = viewModel::toggleBookmark,
                    onRetry = viewModel::refresh,
                )
            }

            composable(Routes.SAVED) {
                ExploreScreen(
                    uiState = uiState,
                    onQueryChange = viewModel::updateSearchQuery,
                    onCategorySelect = viewModel::selectCategory,
                    onProvinceSelect = viewModel::selectProvince,
                    onListingClick = { listing ->
                        navController.navigate(Routes.detail(listing.id))
                    },
                    onBookmarkToggle = viewModel::toggleBookmark,
                    onRetry = viewModel::refresh,
                )
            }

            composable(
                route = Routes.DETAIL,
                arguments = listOf(navArgument("listingId") { type = NavType.StringType }),
            ) { backStack ->
                val listingId = Uri.decode(backStack.arguments?.getString("listingId").orEmpty())
                val successState = uiState as? ExploreUiState.Success
                val listing = successState?.allListings?.firstOrNull { it.id == listingId }
                if (listing != null) {
                    ListingDetailScreen(
                        listing = listing,
                        isBookmarked = listing.id in successState.bookmarkedIds,
                        enquiryStatus = enquiryStatus,
                        onBack = { navController.popBackStack() },
                        onBookmarkToggle = { viewModel.toggleBookmark(listing.id) },
                        onStartTour = { url -> navController.navigate(Routes.tour(url)) },
                        onSubmitEnquiry = viewModel::submitEnquiry,
                        onClearEnquiryStatus = viewModel::clearEnquiryStatus,
                        onViewRecorded = { viewModel.recordListingView(listing.id) },
                    )
                }
            }

            composable(
                route = Routes.TOUR,
                arguments = listOf(navArgument("tourUrl") { type = NavType.StringType }),
            ) { backStack ->
                val tourUrl = Uri.decode(backStack.arguments?.getString("tourUrl").orEmpty())
                TourViewerScreen(
                    tourUrl = tourUrl,
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }
}
