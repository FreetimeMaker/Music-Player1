package com.freetime.mp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.freetime.mp.presentation.viewmodel.AuthViewModel
import com.freetime.mp.presentation.viewmodel.MusicViewModel
import com.freetime.mp.presentation.viewmodel.SettingsViewModel
import com.freetime.mp.ui.screens.HomeScreen
import com.freetime.mp.ui.screens.LibraryScreen
import com.freetime.mp.ui.screens.FavoritesScreen
import com.freetime.mp.ui.screens.ProfileScreen
import com.freetime.mp.ui.screens.SettingsScreen
import com.freetime.mp.ui.screens.LoginScreen
import com.freetime.mp.ui.screens.MusicLibraryScreen
import com.freetime.mp.ui.theme.MusicPlayerTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    @Inject
    lateinit var authViewModel: AuthViewModel
    
    @Inject
    lateinit var musicViewModel: MusicViewModel
    
    @Inject
    lateinit var settingsViewModel: SettingsViewModel
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MusicPlayerTheme {
                MusicPlayerApp(
                    authViewModel = authViewModel,
                    musicViewModel = musicViewModel,
                    settingsViewModel = settingsViewModel
                )
            }
        }
    }
}

@PreviewScreenSizes
@Composable
fun MusicPlayerApp(
    authViewModel: AuthViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    musicViewModel: MusicViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    settingsViewModel: SettingsViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val navController = rememberNavController()
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.HOME) }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            AppDestinations.entries.forEach {
                item(
                    icon = {
                        Icon(
                            it.icon,
                            contentDescription = it.label
                        )
                    },
                    label = { Text(it.label) },
                    selected = it == currentDestination,
                    onClick = { 
                        currentDestination = it
                        when (it) {
                            AppDestinations.HOME -> navController.navigate("home") { popUpTo("home") }
                            AppDestinations.LIBRARY -> navController.navigate("library") { popUpTo("home") }
                            AppDestinations.FAVORITES -> navController.navigate("favorites") { popUpTo("home") }
                            AppDestinations.PROFILE -> navController.navigate("profile") { popUpTo("home") }
                            AppDestinations.SETTINGS -> navController.navigate("settings") { popUpTo("home") }
                        }
                    }
                )
            }
        }
    ) {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            NavigationHost(
                navController = navController,
                modifier = Modifier.padding(innerPadding),
                onDestinationChanged = { destination ->
                    currentDestination = when (destination) {
                        "home" -> AppDestinations.HOME
                        "library", "music_library", "provider_selection" -> AppDestinations.LIBRARY
                        "favorites" -> AppDestinations.FAVORITES
                        "profile" -> AppDestinations.PROFILE
                        "settings" -> AppDestinations.SETTINGS
                        else -> AppDestinations.HOME
                    }
                },
                authViewModel = authViewModel,
                musicViewModel = musicViewModel,
                settingsViewModel = settingsViewModel
            )
        }
    }
}

@Composable
fun NavigationHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    onDestinationChanged: (String) -> Unit = {},
    authViewModel: AuthViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    musicViewModel: MusicViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    settingsViewModel: SettingsViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    NavHost(
        navController = navController,
        startDestination = "login",
        modifier = modifier
    ) {
        composable("login") {
            onDestinationChanged("login")
            LoginScreen(
                navController = navController,
                authViewModel = authViewModel
            )
        }
        composable("home") {
            onDestinationChanged("home")
            HomeScreen(
                navController = navController,
                musicViewModel = musicViewModel
            )
        }
        composable("library") {
            onDestinationChanged("library")
            LibraryScreen(
                navController = navController,
                musicViewModel = musicViewModel
            )
        }
        composable("provider_selection") {
            onDestinationChanged("provider_selection")
            LibraryScreen(
                navController = navController,
                musicViewModel = musicViewModel
            )
        }
        composable("music_library/{providerId}") { backStackEntry ->
            onDestinationChanged("music_library")
            val providerId = backStackEntry.arguments?.getString("providerId") ?: "local"
            MusicLibraryScreen(
                navController = navController,
                providerId = providerId,
                musicViewModel = musicViewModel
            )
        }
        composable("favorites") {
            onDestinationChanged("favorites")
            FavoritesScreen(
                navController = navController,
                musicViewModel = musicViewModel
            )
        }
        composable("profile") {
            onDestinationChanged("profile")
            ProfileScreen(
                navController = navController,
                authViewModel = authViewModel
            )
        }
        composable("settings") {
            onDestinationChanged("settings")
            SettingsScreen(
                navController = navController,
                settingsViewModel = settingsViewModel
            )
        }
    }
}

enum class AppDestinations(
    val label: String,
    val icon: ImageVector,
) {
    HOME("Home", Icons.Default.Home),
    LIBRARY("Library", Icons.Default.LibraryMusic),
    FAVORITES("Favorites", Icons.Default.Favorite),
    PROFILE("Profile", Icons.Default.AccountBox),
    SETTINGS("Settings", Icons.Default.Settings),
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MusicPlayerTheme {
        Text("Hello Music Player!")
    }
}
