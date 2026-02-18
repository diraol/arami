package br.eng.diraol.arami.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import br.eng.diraol.arami.feature.applist.AppListScreen
import br.eng.diraol.arami.feature.home.HomeScreen
import br.eng.diraol.arami.feature.privatespace.PrivateSpaceScreen
import br.eng.diraol.arami.feature.settings.SettingsScreen
import br.eng.diraol.arami.feature.wellbeing.ScreenTimeScreen

object AramiDestinations {
    const val HOME = "home"
    const val APP_LIST = "app_list"
    const val SETTINGS = "settings"
    const val PRIVATE_SPACE = "private_space"
    const val SCREEN_TIME = "screen_time"
}

@Composable
fun AramiNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = AramiDestinations.HOME,
        modifier = modifier,
    ) {
        composable(AramiDestinations.HOME) {
            HomeScreen(
                onOpenAppDrawer = {
                    navController.navigate(AramiDestinations.APP_LIST)
                },
                onOpenSettings = {
                    navController.navigate(AramiDestinations.SETTINGS)
                },
                onOpenScreenTime = {
                    navController.navigate(AramiDestinations.SCREEN_TIME)
                },
                onOpenPrivateSpace = {
                    navController.navigate(AramiDestinations.PRIVATE_SPACE)
                },
                onOpenNotifications = {
                    // Open Android's notification shade - handled by AccessibilityService
                    // This is a no-op here as it's handled by the accessibility service
                },
            )
        }
        composable(AramiDestinations.APP_LIST) {
            AppListScreen(
                onBack = { navController.popBackStack() },
                onOpenPrivateSpace = {
                    navController.navigate(AramiDestinations.PRIVATE_SPACE)
                },
            )
        }
        composable(AramiDestinations.SETTINGS) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onOpenScreenTime = {
                    navController.navigate(AramiDestinations.SCREEN_TIME)
                },
            )
        }
        composable(AramiDestinations.PRIVATE_SPACE) {
            PrivateSpaceScreen(
                onBack = { navController.popBackStack() },
            )
        }
        composable(AramiDestinations.SCREEN_TIME) {
            ScreenTimeScreen(
                onBack = { navController.popBackStack() },
            )
        }
    }
}
