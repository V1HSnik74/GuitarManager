package com.vhsnik.guitarmanager.presentation

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.vhsnik.guitarmanager.presentation.components.*
import com.vhsnik.guitarmanager.presentation.screen.*
import com.vhsnik.guitarmanager.presentation.screen.detailsScreens.AmpDetailsScreen
import com.vhsnik.guitarmanager.presentation.screen.detailsScreens.CabDetailsScreen
import com.vhsnik.guitarmanager.presentation.screen.detailsScreens.GuitarDetailsScreen
import com.vhsnik.guitarmanager.presentation.screen.detailsScreens.PedalDetailsScreen
import com.vhsnik.guitarmanager.presentation.screen.detailsScreens.SetupDetailScreen
import com.vhsnik.guitarmanager.presentation.viewModel.*
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch

sealed class Screen(val route: String) {
    object SignUp : Screen("SignUpScreen")
    object SignIn : Screen("SignInScreen")
    object Home : Screen("HomeScreen")
    object Setups : Screen("SetupsScreen")
    object Equipment : Screen("EquipmentScreen")
    object GuitarDetails : Screen("GuitarDetailsScreen/{id}")
    object AmpDetails : Screen("AmpDetailsScreen/{id}")
    object CabDetails : Screen("CabDetailsScreen/{id}")
    object PedalDetails : Screen("PedalDetailsScreen/{id}")
    object SetupForm : Screen("SetupFormScreen?id={id}&ai={ai}")
    object SetupDetails : Screen("SetupDetailsScreen/{id}")
    object Profile : Screen("ProfileScreen")
}

private val mainTabRoutes = setOf(
    Screen.Home.route,
    Screen.Setups.route,
    Screen.Equipment.route,
    Screen.Profile.route
)

private val detailsRoutes = setOf(
    Screen.GuitarDetails.route,
    Screen.AmpDetails.route,
    Screen.CabDetails.route,
    Screen.PedalDetails.route,
    Screen.SetupDetails.route
)

@Composable
fun AppNavigation(mainViewModel: MainViewModel = hiltViewModel()) {
    val enterEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val exitEasing = CubicBezierEasing(0.3f, 0f, 1f, 1f)
    val navController = rememberNavController()
    val isAuthorized by mainViewModel.isUserAuthorized.collectAsStateWithLifecycle()
    val user by mainViewModel.currentUser.collectAsStateWithLifecycle()
    if (isAuthorized == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        )
        return
    }
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val selectedTab = when (currentRoute) {
        Screen.Home.route -> BottomNavTab.Home
        Screen.Setups.route, Screen.SetupDetails.route -> BottomNavTab.Setups
        Screen.Equipment.route, in detailsRoutes -> BottomNavTab.Equipment
        Screen.Profile.route -> BottomNavTab.Profile
        else -> BottomNavTab.Home
    }
    val startDestination = if (isAuthorized == true)
        Screen.Home.route
    else Screen.SignIn.route
    val isSetupForm = currentRoute == Screen.SetupForm.route
    val showTopBarVar1 = isAuthorized == true && currentRoute in mainTabRoutes
    val showTopBarVar2 = isAuthorized == true && (currentRoute in detailsRoutes || isSetupForm)
    val showBottomBar = showTopBarVar1 || (isAuthorized == true && currentRoute in detailsRoutes)
    var isSearchActive by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val globalSnackbarHostState = remember { SnackbarHostState() }
    val showSnackbar: (String, String) -> Unit = { title, message ->
        coroutineScope.launch {
            globalSnackbarHostState.currentSnackbarData?.dismiss()
            globalSnackbarHostState.showSnackbar(ErrorToastVisuals(message, title))
        }
    }
    LaunchedEffect(currentRoute) {
        isSearchActive = false
    }
    LaunchedEffect(isAuthorized) {
        if (isAuthorized == false && currentRoute != Screen.SignIn.route &&
            currentRoute != Screen.SignUp.route
        ) {
            navController.navigate(Screen.SignIn.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }
    CompositionLocalProvider(LocalSnackbarHostState provides globalSnackbarHostState) {
        Scaffold(
            topBar = {
                when {
                    showTopBarVar1 && (currentRoute == Screen.Home.route || currentRoute == Screen.Profile.route) ->
                        TopBarVar1(
                            TopBarObjects.PROFILE,
                            onClickProfile =
                                {
                                    if (currentRoute == Screen.Home.route) navController.navigate(
                                        Screen.Profile.route
                                    )
                                },
                            profileLetter = user?.username?.firstOrNull()?.uppercase() ?: "U"
                        )

                    showTopBarVar1 ->
                        TopBarVar1(TopBarObjects.SEARCH, { isSearchActive = !isSearchActive })

                    showTopBarVar2 -> {
                        val title = when (currentRoute) {
                            Screen.GuitarDetails.route -> "Гитара"
                            Screen.AmpDetails.route -> "Усилитель"
                            Screen.CabDetails.route -> "Кабинет"
                            Screen.PedalDetails.route -> "Педаль"
                            Screen.SetupForm.route -> {
                                val isEdit =
                                    (navBackStackEntry?.arguments?.getLong("id") ?: -1L) > 0
                                if (isEdit) "Редактировать пресет" else "Новый пресет"
                            }

                            Screen.SetupDetails.route -> "Пресет"
                            else -> ""
                        }
                        TopBarVar2({ navController.popBackStack() }, title)
                    }
                }
            },
            bottomBar = {
                if (showBottomBar) {
                    BottomBar(
                        selectedTab,
                        onTabSelected = {
                            val target = when (it) {
                                BottomNavTab.Home -> Screen.Home.route
                                BottomNavTab.Setups -> Screen.Setups.route
                                BottomNavTab.Equipment -> Screen.Equipment.route
                                BottomNavTab.Profile -> Screen.Profile.route
                            }
                            if (currentRoute != target) {
                                navController.navigate(target) {
                                    popUpTo(Screen.Home.route) { inclusive = false }
                                    launchSingleTop = true
                                }
                            }
                        })
                }
            },
            snackbarHost = {
                AppSnackbarHost(
                    globalSnackbarHostState,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            },
            contentColor = MaterialTheme.colorScheme.background
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = Modifier.padding(innerPadding),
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
                    val authViewModel: AuthViewModel = hiltViewModel()
                    ShowErrors(authViewModel.errorEvents, "Ошибка входа", showSnackbar)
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
                    val authViewModel: AuthViewModel = hiltViewModel()
                    ShowErrors(authViewModel.errorEvents, "Ошибка регистрации", showSnackbar)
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
                    val homeViewModel: HomeViewModel = hiltViewModel()
                    ShowErrors(homeViewModel.errorEvents, "Ошибка загрузки данных", showSnackbar)
                    HomeScreen(
                        {
                            navController.navigate(Screen.Equipment.route) {
                                popUpTo(Screen.Home.route) { inclusive = false }
                                launchSingleTop = true
                            }
                        }, {
                            navController.navigate(Screen.Setups.route) {
                                popUpTo(Screen.Home.route) { inclusive = false }
                                launchSingleTop = true
                            }
                        }, { id -> navController.navigate("SetupDetailsScreen/$id") },
                        { navController.navigate("SetupFormScreen") }
                    )
                }

                composable(Screen.Setups.route) {
                    val setupsViewModel: SetupsViewModel = hiltViewModel()
                    ShowErrorsEquipment(
                        setupsViewModel.errorEvents,
                        "Ошибка загрузки пресетов",
                        showSnackbar
                    )
                    SetupsScreen(
                        isSearchActive,
                        { id -> navController.navigate("SetupDetailsScreen/$id") },
                        { navController.navigate("SetupFormScreen") },
                        { id -> navController.navigate("SetupFormScreen?id=$id") },
                        { navController.navigate("SetupFormScreen?ai=true") })
                }

                composable(Screen.Equipment.route) {
                    val equipmentViewModel: EquipmentViewModel = hiltViewModel()
                    ShowErrorsEquipment(
                        equipmentViewModel.errorEvents,
                        "Ошибка загрузки оборудования",
                        showSnackbar
                    )
                    EquipmentScreen(isSearchActive, { id, type ->
                        val targetRoute = when (type) {
                            EquipmentType.GUITAR -> "GuitarDetailsScreen/$id"
                            EquipmentType.AMP -> "AmpDetailsScreen/$id"
                            EquipmentType.CAB -> "CabDetailsScreen/$id"
                            else -> "PedalDetailsScreen/$id"
                        }
                        navController.navigate(targetRoute)
                    })
                }

                composable(
                    Screen.GuitarDetails.route,
                    arguments = listOf(navArgument("id") { type = NavType.LongType })
                ) {
                    val guitarDetailsViewModel: GuitarDetailsViewModel = hiltViewModel()
                    ShowErrors(
                        guitarDetailsViewModel.errorEvents,
                        "Ошибка загрузки данных гитары",
                        showSnackbar
                    )
                    GuitarDetailsScreen(
                        { id -> navController.navigate("SetupDetailsScreen/$id") },
                        guitarDetailsViewModel
                    )
                }

                composable(
                    Screen.AmpDetails.route,
                    arguments = listOf(navArgument("id") { type = NavType.LongType })
                ) {
                    val ampDetailsViewModel: AmpDetailsViewModel = hiltViewModel()
                    ShowErrors(
                        ampDetailsViewModel.errorEvents,
                        "Ошибка загрузки данных усилителя",
                        showSnackbar
                    )
                    AmpDetailsScreen(
                        { id -> navController.navigate("SetupDetailsScreen/$id") },
                        ampDetailsViewModel
                    )
                }

                composable(
                    Screen.CabDetails.route,
                    arguments = listOf(navArgument("id") { type = NavType.LongType })
                ) {
                    val cabDetailsViewModel: CabDetailsViewModel = hiltViewModel()
                    ShowErrors(
                        cabDetailsViewModel.errorEvents,
                        "Ошибка загрузки данных кабинета",
                        showSnackbar
                    )
                    CabDetailsScreen(
                        { id -> navController.navigate("SetupDetailsScreen/$id") },
                        cabDetailsViewModel
                    )
                }

                composable(
                    Screen.PedalDetails.route,
                    arguments = listOf(navArgument("id") { type = NavType.LongType })
                ) {
                    val pedalDetailsViewModel: PedalDetailsViewModel = hiltViewModel()
                    ShowErrors(
                        pedalDetailsViewModel.errorEvents,
                        "Ошибка загрузки данных педали",
                        showSnackbar
                    )
                    PedalDetailsScreen(
                        { id -> navController.navigate("SetupDetailsScreen/$id") },
                        pedalDetailsViewModel
                    )
                }

                composable(
                    Screen.SetupForm.route,
                    arguments = listOf(
                        navArgument("id") {
                            type = NavType.LongType
                            defaultValue = -1L
                        },
                        navArgument("ai") {
                            type = NavType.BoolType
                            defaultValue = false
                        })
                ) {
                    val setupFormViewModel: SetupFormViewModel = hiltViewModel()
                    ShowErrorsEquipment(
                        setupFormViewModel.events,
                        "Ошибка пресета",
                        showSnackbar,
                        onSuccess = { navController.popBackStack() }
                    )
                    SetupFormScreen(
                        it.arguments?.getBoolean("ai") ?: false,
                        setupFormViewModel
                    )
                }

                composable(
                    Screen.SetupDetails.route,
                    arguments = listOf(navArgument("id") { type = NavType.LongType })
                ) {
                    val setupDetailViewModel: SetupDetailViewModel = hiltViewModel()
                    ShowErrors(
                        setupDetailViewModel.events,
                        "Ошибка загрузки пресета",
                        showSnackbar
                    )
                    SetupDetailScreen({ id, type ->
                        val route = when (type) {
                            EquipmentType.GUITAR -> "GuitarDetailsScreen/$id"
                            EquipmentType.AMP -> "AmpDetailsScreen/$id"
                            EquipmentType.PEDAL -> "PedalDetailsScreen/$id"
                            EquipmentType.CAB -> "CabDetailsScreen/$id"
                        }
                        navController.navigate(route)
                    }, setupDetailViewModel)
                }

                composable(
                    Screen.Profile.route
                ) {
                    val profileViewModel: ProfileViewModel = hiltViewModel()
                    ShowErrorsEquipment(profileViewModel.events, "Ошибка профиля", showSnackbar)
                    ProfileScreen(profileViewModel)
                }
            }
        }
    }
}

@Composable
private fun ShowErrors(
    errorEvents: SharedFlow<String>,
    title: String,
    onShowError: (String, String) -> Unit
) {
    LaunchedEffect(Unit) {
        errorEvents.collect {
            onShowError(title, it)
        }
    }
}

@Composable
private fun ShowErrorsEquipment(
    errorEvents: SharedFlow<UiEvents>,
    title: String,
    onShowError: (String, String) -> Unit,
    onSuccess: () -> Unit = {}
) {
    LaunchedEffect(Unit) {
        errorEvents.collect {
            if (it.success) onSuccess()
            else if (it.error != null)
                onShowError(title, it.error)
        }
    }
}