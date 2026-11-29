package mg.alphaproduction.mreservation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import mg.alphaproduction.mreservation.i18n.LocalStrings
import mg.alphaproduction.mreservation.i18n.stringsFor
import mg.alphaproduction.mreservation.ui.AppTheme
import mg.alphaproduction.mreservation.ui.CalendarScreen
import mg.alphaproduction.mreservation.ui.CatalogScreen
import mg.alphaproduction.mreservation.ui.HomeScreen
import mg.alphaproduction.mreservation.ui.MainViewModel
import mg.alphaproduction.mreservation.ui.ReservationEditScreen
import mg.alphaproduction.mreservation.ui.ReservationsScreen
import mg.alphaproduction.mreservation.ui.SettingsScreen
import mg.alphaproduction.mreservation.ui.SetupScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val vm: MainViewModel = viewModel()
            val language by vm.language.collectAsState()
            AppTheme {
                CompositionLocalProvider(LocalStrings provides stringsFor(language)) {
                    ReservationApp(vm)
                }
            }
        }
    }
}

private data class BottomTab(val route: String, val label: @Composable () -> String, val icon: ImageVector)

@Composable
private fun ReservationApp(vm: MainViewModel) {
    val navController = rememberNavController()
    val ready by vm.ready.collectAsState()
    val establishment by vm.establishment.collectAsState()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val s = LocalStrings.current

    val tabs = listOf(
        BottomTab("home", { s.navHome }, Icons.Filled.Home),
        BottomTab("calendar", { s.navCalendar }, Icons.Filled.DateRange),
        BottomTab("reservations", { s.navReservations }, Icons.Filled.List),
        BottomTab("catalog", { s.navCatalog }, Icons.Filled.Category),
        BottomTab("settings", { s.navSettings }, Icons.Filled.Settings)
    )
    val showBottomBar = currentRoute in tabs.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo("home") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(tab.label()) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "loading",
            modifier = Modifier.padding(padding)
        ) {
            composable("loading") {
                LaunchedRoute(
                    ready = ready,
                    hasEstablishment = establishment != null,
                    navigate = { route ->
                        navController.navigate(route) {
                            popUpTo("loading") { inclusive = true }
                        }
                    }
                )
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            composable("setup") {
                SetupScreen(vm) {
                    navController.navigate("home") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            }
            composable("home") {
                HomeScreen(
                    vm = vm,
                    onNewReservation = { navController.navigate("reservation/0") },
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo("home") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
            composable("calendar") { CalendarScreen(vm) }
            composable("reservations") {
                ReservationsScreen(
                    vm = vm,
                    onOpen = { id -> navController.navigate("reservation/$id") },
                    onNew = { navController.navigate("reservation/0") }
                )
            }
            composable("catalog") { CatalogScreen(vm) }
            composable("settings") { SettingsScreen(vm) }
            composable(
                route = "reservation/{id}",
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                ReservationEditScreen(
                    vm = vm,
                    reservationId = id,
                    onDone = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
private fun LaunchedRoute(ready: Boolean, hasEstablishment: Boolean, navigate: (String) -> Unit) {
    androidx.compose.runtime.LaunchedEffect(ready, hasEstablishment) {
        if (ready) {
            navigate(if (hasEstablishment) "home" else "setup")
        }
    }
}
