package ru.fefu.publicholidays.ui.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ru.fefu.publicholidays.ui.screen.FavouritesScreen
import ru.fefu.publicholidays.ui.screen.HolidayDetailScreen
import ru.fefu.publicholidays.ui.screen.HolidaysListScreen
import ru.fefu.publicholidays.ui.viewmodel.HolidayDetailViewModel
import ru.fefu.publicholidays.ui.viewmodel.HolidaysViewModel

@Composable
fun HolidaysNavGraph() {
    val navController = rememberNavController()
    val holidaysViewModel: HolidaysViewModel = hiltViewModel()

    NavHost(
        navController = navController,
        startDestination = Routes.LIST
    ) {
        composable(Routes.LIST) {
            HolidaysListScreen(
                viewModel = holidaysViewModel,
                onItemClick = { id -> navController.navigate(Routes.detailRoute(id)) },
                onOpenFavourites = { navController.navigate(Routes.FAVOURITES) }
            )
        }

        composable(Routes.FAVOURITES) {
            FavouritesScreen(
                viewModel = holidaysViewModel,
                onBack = { navController.popBackStack() },
                onItemClick = { id -> navController.navigate(Routes.detailRoute(id)) }
            )
        }

        composable(
            route = Routes.DETAIL_ROUTE,
            arguments = listOf(navArgument(Routes.ARG_ID) { type = NavType.StringType })
        ) {
            val detailViewModel: HolidayDetailViewModel = hiltViewModel()

            HolidayDetailScreen(
                onBack = { navController.popBackStack() },
                viewModel = detailViewModel
            )
        }
    }
}