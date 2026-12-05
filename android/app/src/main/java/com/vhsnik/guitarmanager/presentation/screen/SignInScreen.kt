package com.vhsnik.guitarmanager.presentation.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vhsnik.guitarmanager.presentation.components.*
import com.vhsnik.guitarmanager.presentation.viewModel.AuthUiState
import com.vhsnik.guitarmanager.presentation.viewModel.AuthViewModel

@Composable
fun SignInScreen(
    onSignUpRedirect: () -> Unit, authorizedRedirect: () -> Unit,
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var login by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val authUiState by authViewModel.authUiState.collectAsStateWithLifecycle()
    LaunchedEffect(authUiState) {
        when (val state = authUiState) {
            is AuthUiState.Success -> authorizedRedirect()
            is AuthUiState.Error -> snackbarHostState.showSnackbar(
                ErrorToastVisuals(state.message)
            )
            else -> {}
        }
    }
    Box(Modifier.fillMaxSize()) {
        Scaffold(
            snackbarHost = {
                SnackbarHost(snackbarHostState) {
                    ErrorToast(
                        "Ошибка входа",
                        it.visuals.message,
                        {
                            it.dismiss()
                            authViewModel.resetState()
                        }
                    )
                }
            }, containerColor = MaterialTheme.colorScheme.background
        ) { innerPadding ->
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp), verticalArrangement = Arrangement.Center
            ) {
                AuthorizationPageLogo()
                Spacer(Modifier.height(24.dp))
                Text(
                    "С возвращением!", style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Войдите, чтобы получить доступ к оборудованию и пресетам",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(30.dp))
                TextFieldAuthorization(
                    "Имя пользователя или почта",
                    Icons.Outlined.Person,
                    login
                ) { login = it }
                Spacer(Modifier.height(16.dp))
                TextFieldAuthorization(
                    "Пароль",
                    Icons.Outlined.Lock,
                    password,
                    true,
                    keyboardType = KeyboardType.Password
                ) { password = it }
                Spacer(Modifier.height(24.dp))
                BigButtonGreen(
                    "Войти",
                    isEnabled = login.isNotBlank() && password.isNotBlank()
                            && authUiState !is AuthUiState.Loading,
                    onClick = { authViewModel.login(login, password) }
                )
                Spacer(Modifier.height(30.dp))
                AuthorizationRedirect("Нет аккаунта?", "Зарегистрироваться") {
                    onSignUpRedirect()
                }
            }
        }
        if (authUiState is AuthUiState.Loading) {
            Box(
                Modifier
                    .fillMaxSize()
                    .clickable(enabled = false) {},
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primaryContainer
                )
            }
        }
    }
}