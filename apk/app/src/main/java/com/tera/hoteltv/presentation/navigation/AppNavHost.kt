package com.tera.hoteltv.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tera.hoteltv.domain.model.ContentCategory
import com.tera.hoteltv.presentation.app.AppScreen
import com.tera.hoteltv.presentation.common.HeaderViewModel
import com.tera.hoteltv.presentation.content.ContentListScreen
import com.tera.hoteltv.presentation.hotelprofile.HotelProfileScreen
import com.tera.hoteltv.presentation.main.MainMenuScreen
import com.tera.hoteltv.presentation.promoevent.PromoEventScreen
import com.tera.hoteltv.presentation.restaurant.FacilityScreen
import com.tera.hoteltv.presentation.restaurant.NearbyScreen
import com.tera.hoteltv.presentation.restaurant.RestaurantScreen
import com.tera.hoteltv.presentation.settings.SettingsScreen
import com.tera.hoteltv.presentation.setup.SetupWizardScreen
import com.tera.hoteltv.presentation.splash.SplashScreen
import com.tera.hoteltv.presentation.tv.TvScreen
import com.tera.hoteltv.presentation.welcome.WelcomeScreen

@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController(),
    headerViewModel: HeaderViewModel = hiltViewModel()
) {
    val header by headerViewModel.header.collectAsStateWithLifecycle()

    NavHost(navController = navController, startDestination = Routes.SPLASH) {

        composable(Routes.SPLASH) {
            SplashScreen(onDone = { route ->
                navController.navigate(route) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }
            })
        }

        composable(Routes.SETUP) {
            SetupWizardScreen(onDone = {
                navController.navigate(Routes.MAIN) {
                    popUpTo(Routes.SETUP) { inclusive = true }
                }
            })
        }

        composable(Routes.WELCOME) {
            WelcomeScreen(onEnter = { navController.navigate(Routes.MAIN) })
        }

        composable(Routes.MAIN) {
            MainMenuScreen(
                header = header,
                onOpen = { menuRoute -> navController.navigate(Routes.fromMenuRoute(menuRoute)) }
            )
        }

        composable(Routes.TV) {
            TvScreen(header = header, onBack = { navController.popBackStack() })
        }

        composable(Routes.HOTEL_PROFILE) {
            HotelProfileScreen(header = header, onBack = { navController.popBackStack() })
        }

        composable(Routes.RESTAURANT) {
            RestaurantScreen(header = header, onBack = { navController.popBackStack() })
        }

        composable(Routes.NEARBY) {
            NearbyScreen(header = header, onBack = { navController.popBackStack() })
        }

        composable(Routes.FACILITY) {
            FacilityScreen(header = header, onBack = { navController.popBackStack() })
        }

        composable(Routes.PROMO_EVENT) {
            PromoEventScreen(header = header, onBack = { navController.popBackStack() })
        }

        composable(Routes.APP) {
            AppScreen(header = header, onBack = { navController.popBackStack() })
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                header = header,
                onBack = { navController.popBackStack() },
                onLoggedOut = {
                    navController.navigate(Routes.SETUP) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}
