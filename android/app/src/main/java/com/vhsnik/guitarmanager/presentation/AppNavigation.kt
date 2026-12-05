package com.vhsnik.guitarmanager.presentation

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.vhsnik.guitarmanager.presentation.screen.HomeScreen
import com.vhsnik.guitarmanager.presentation.screen.SignInScreen
import com.vhsnik.guitarmanager.presentation.screen.SignUpScreen
import com.vhsnik.guitarmanager.presentation.viewModel.MainViewModel

sealed class Screen(val route: String) {
    object SignUp : Screen("SignUpScreen")
    object SignIn : Screen("SignInScreen")
    object Home : Screen("HomeScreen")
}

@Composable
fun AppNavigation(mainViewModel: MainViewModel = hiltViewModel()) {
    val enterEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val exitEasing = CubicBezierEasing(0.3f, 0f, 1f, 1f)
    val navController = rememberNavController()
    val isAuthorized by mainViewModel.isUserAuthorized.collectAsStateWithLifecycle()
    val startDestination = if (isAuthorized == true)
        Screen.Home.route
    else Screen.SignIn.route
    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = {
            fadeIn(tween(240, easing = enterEasing)) +
                    slideInHorizontally(tween(240, easing = enterEasing)) { it / 6 }
        },
        exitTransition = {
            fadeOut(tween(160, easing = exitEasing)) +
                    slideOutHorizontally(tween(160, easing = exitEasing)) { -it / 6 }
        },
        popEnterTransition = {
            fadeIn(tween(240, easing = enterEasing)) +
                    slideInHorizontally(tween(240, easing = enterEasing)) { -it / 6 }
        },
        popExitTransition = {
            fadeOut(tween(160, easing = exitEasing)) +
                    slideOutHorizontally(tween(160, easing = exitEasing)) { it / 6 }
        }
    ) {
        composable(Screen.SignIn.route) {
            SignInScreen(
                onSignUpRedirect = { navController.navigate((Screen.SignUp.route)) },
                authorizedRedirect = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.SignIn.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.SignUp.route) {
            SignUpScreen(
                onRedirectToSignIn = { navController.navigate(Screen.SignIn.route) },
                authorizedRedirect = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.SignUp.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                {}, {}, {}
            )
        }
    }
}