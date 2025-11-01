package com.example.soal2.ui.route

import android.util.Log
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.soal2.data.repository.ArtistRepository
import com.example.soal2.ui.view.AlbumDetailScreen
import com.example.soal2.ui.view.ArtistDetailScreen
import com.example.soal2.ui.view.ErrorScreen
import com.example.soal2.ui.view.LoadingScreen
import com.example.soal2.ui.viewmodel.ArtistViewModel
import com.example.soal2.ui.viewmodel.UiState

sealed class Screen(val route: String) {
    object ArtistDetail : Screen("artist/{artistId}") {
        fun createRoute(artistId: String) = "artist/$artistId"
    }
    object AlbumDetail : Screen("album/{albumId}") {
        fun createRoute(albumId: String) = "album/$albumId"
    }
    object Loading : Screen("loading")
    object Error : Screen("error")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val viewModel: ArtistViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                ArtistViewModel(ArtistRepository())
            }
        }
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when {
                            currentRoute?.startsWith("artist/") == true -> "John Mayer"
                            currentRoute?.startsWith("album/") == true -> "Sob Rock"
                            currentRoute == "error" -> "Error"
                            else -> "Loading..."
                        },
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1C1C1E)
                )
            )
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Screen.ArtistDetail.createRoute("111239"),
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(
                route = Screen.ArtistDetail.route,
                arguments = listOf(
                    navArgument("artistId") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val artistId = backStackEntry.arguments?.getString("artistId") ?: ""
                ArtistDetailScreen(
                    artistId = artistId,
                    onAlbumClick = { albumId ->
                        navController.navigate(Screen.AlbumDetail.createRoute(albumId))
                    },
                    viewModel = viewModel
                )
            }


            composable(
                route = Screen.AlbumDetail.route,
                arguments = listOf(
                    navArgument("albumId") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val albumId = backStackEntry.arguments?.getString("albumId") ?: ""
                val albumDetailState by viewModel.albumDetailState.collectAsState()

                LaunchedEffect(albumId) {
                    viewModel.loadAlbumDetail(albumId)
                }

                when (val state = albumDetailState) {
                    is UiState.Loading -> LoadingScreen()
                    is UiState.Error -> ErrorScreen(onRetryClick = { viewModel.loadAlbumDetail(albumId) })
                    is UiState.Success -> {
                        AlbumDetailScreen(
                            album = state.data,
                            viewModel = viewModel
                        )
                    }
                }
            }

            composable(route = Screen.Loading.route) {
                LoadingScreen()
            }

            composable(route = Screen.Error.route) {
                ErrorScreen(
                    onRetryClick = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
