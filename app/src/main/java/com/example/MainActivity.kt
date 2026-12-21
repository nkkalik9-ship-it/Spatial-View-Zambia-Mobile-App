package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.di.AppContainer
import com.example.ui.navigation.AppNavHost
import com.example.ui.screens.ExploreViewModel
import com.example.ui.theme.SpatialViewTheme

class MainActivity : ComponentActivity() {
    private val appContainer by lazy { AppContainer(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SpatialViewTheme {
                val exploreViewModel: ExploreViewModel = viewModel(
                    factory = ExploreViewModel.factory(
                        repository = appContainer.listingRepository,
                        bookmarksStore = appContainer.bookmarksStore,
                    )
                )
                AppNavHost(viewModel = exploreViewModel)
            }
        }
    }
}
