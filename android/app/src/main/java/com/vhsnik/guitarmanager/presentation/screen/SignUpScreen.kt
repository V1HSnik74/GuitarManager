package com.vhsnik.guitarmanager.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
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
fun SignUpScreen(
    onRedirectToSignIn: () -> Unit, authorizedRedirect: () -> Unit,
    authViewModel: AuthViewModel = hiltViewModel()
) {
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val authUiState by authViewModel.authUiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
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
                        "Ошибка регистрации",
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
                Text("Создать аккаунт", style = MaterialTheme.typography.displayLarge)
                Spacer(Modifier.height(30.dp))
                TextFieldAuthorization(
                    "Имя пользователя",
                    Icons.Outlined.Person,
                    username
                ) { username = it }
                Spacer(Modifier.height(16.dp))
                TextFieldAuthorization(
                    "Почтовый адрес",
                    Icons.Outlined.Email,
                    email,
                    keyboardType = KeyboardType.Email
                ) { email = it }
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
                    "Зарегистрироваться",
                    isEnabled = username.isNotBlank() && email.isNotBlank() && password.isNotBlank()
                            && authUiState !is AuthUiState.Loading,
                    onClick = { authViewModel.register(username, email, password) }
                )
                Spacer(Modifier.height(30.dp))
                AuthorizationRedirect("Уже зарегистрированы?", "Войти") {
                    onRedirectToSignIn()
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