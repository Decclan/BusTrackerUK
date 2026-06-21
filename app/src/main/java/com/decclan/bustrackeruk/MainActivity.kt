package com.decclan.bustrackeruk

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.decclan.bustrackeruk.ui.departures.DeparturesScreen
import com.decclan.bustrackeruk.ui.saved.SavedStopsScreen
import com.decclan.bustrackeruk.ui.search.SearchScreen
import com.decclan.bustrackeruk.ui.theme.BusTrackerUKTheme
import dagger.hilt.android.AndroidEntryPoint
import java.net.URLDecoder
import java.net.URLEncoder
import com.decclan.bustrackeruk.ui.map.MapScreen
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding


sealed class BottomNavScreen(val route: String, val label: String, val icon: ImageVector) {
    object Saved : BottomNavScreen("saved", "Saved", Icons.Filled.Favorite)
    object Search : BottomNavScreen("search", "Search", Icons.Filled.Search)
    object Map : BottomNavScreen("map", "Map", Icons.Filled.Place)
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BusTrackerUKTheme {
                val navController = rememberNavController()
                val bottomNavScreens = listOf(BottomNavScreen.Saved, BottomNavScreen.Map, BottomNavScreen.Search)
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route


                // Only show bottom bar on top-level screens
                val showBottomBar = currentRoute in bottomNavScreens.map { it.route }

                Scaffold(
                    bottomBar = {
                        if (showBottomBar) {
                            NavigationBar {
                                bottomNavScreens.forEach { screen ->
                                    NavigationBarItem(
                                        icon = { Icon(screen.icon, contentDescription = screen.label) },
                                        label = { Text(screen.label) },
                                        selected = currentRoute == screen.route,
                                        onClick = {
                                            navController.navigate(screen.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                ) { paddingValues ->
                    NavHost(
                        navController = navController,
                        startDestination = "saved",
                        modifier = Modifier.padding(paddingValues)
                    ) {
                        composable("saved") {
                            SavedStopsScreen(
                                onStopSelected = { stop ->
                                    val encodedName = URLEncoder.encode(stop.commonName, "UTF-8")
                                    navController.navigate(
                                        "departures/${stop.atcoCode}/$encodedName/${stop.latitude}/${stop.longitude}"
                                    )
                                }
                            )
                        }
                        composable("search") {
                            SearchScreen(
                                onStopSelected = { stop ->
                                    val encodedName = URLEncoder.encode(stop.commonName, "UTF-8")
                                    navController.navigate(
                                        "departures/${stop.atcoCode}/$encodedName/${stop.latitude}/${stop.longitude}"
                                    )
                                }
                            )
                        }
                        composable("map") {
                            MapScreen()
                        }
                        composable("departures/{atcoCode}/{stopName}/{lat}/{lon}") { backStackEntry ->
                            val atcoCode = backStackEntry.arguments?.getString("atcoCode") ?: ""
                            val stopName = URLDecoder.decode(
                                backStackEntry.arguments?.getString("stopName") ?: "", "UTF-8"
                            )
                            val lat = backStackEntry.arguments?.getString("lat")?.toDoubleOrNull() ?: 0.0
                            val lon = backStackEntry.arguments?.getString("lon")?.toDoubleOrNull() ?: 0.0
                            DeparturesScreen(
                                atcoCode = atcoCode,
                                stopName = stopName,
                                lat = lat,
                                lon = lon,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}