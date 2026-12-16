package com.vhsnik.guitarmanager.presentation.components.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.vhsnik.guitarmanager.presentation.components.AppSnackbarHost
import com.vhsnik.guitarmanager.presentation.components.LocalSnackbarHostState
import com.vhsnik.guitarmanager.presentation.components.TextFieldAuthorization
import com.vhsnik.guitarmanager.presentation.components.TopBarButton
import kotlinx.coroutines.launch

enum class ProfileSheetType(val title: String, val subtitle: String) {
    USERNAME("Обновить имя пользователя", "Выберите уникальный никнейм"),
    EMAIL("Обновить почтовый адрес", "Используется для входа и восстановления"),
    PASSWORD("Поменять пароль", "Введите нынешний и новый пароли")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSheet(
    sheetType: ProfileSheetType,
    currentUsername: String,
    currentEmail: String,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSaveUsername: (String) -> Unit,
    onSaveEmail: (String) -> Unit,
    onSavePassword: (currentPassword: String, newPassword: String) -> Unit
) {
    val currentIsSaving by rememberUpdatedState(isSaving)
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { !(it == SheetValue.Hidden && currentIsSaving) })
    val scope = rememberCoroutineScope()
    val closeAnimation: () -> Unit = {
        if (!currentIsSaving) {
            scope.launch { sheetState.hide() }.invokeOnCompletion {
                if (!sheetState.isVisible) onDismiss()
            }
        }
    }
    var username by rememberSaveable { mutableStateOf(currentUsername) }
    var email by rememberSaveable { mutableStateOf(currentEmail) }
    var currentPassword by rememberSaveable { mutableStateOf("") }
    var newPassword by rememberSaveable { mutableStateOf("") }
    val snackbarHostState = LocalSnackbarHostState.current
    ModalBottomSheet(
        { if (!currentIsSaving) onDismiss() },
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Box(Modifier.fillMaxWidth()) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            sheetType.title,
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            sheetType.subtitle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    TopBarButton(closeAnimation, Icons.Outlined.Close, "Закрыть")
                }
                when (sheetType) {
                    ProfileSheetType.USERNAME -> {
                        TextFieldAuthorization(
                            "Крутой никнейм",
                            Icons.Outlined.Person,
                            username
                        ) { username = it }
                    }

                    ProfileSheetType.EMAIL -> {
                        TextFieldAuthorization(
                            "mail@example.com",
                            Icons.Outlined.Email,
                            email,
                            false,
                            KeyboardType.Email
                        ) { email = it }
                    }

                    ProfileSheetType.PASSWORD -> {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            TextFieldAuthorization(
                                "Введите текущий пароль",
                                Icons.Outlined.Lock,
                                currentPassword,
                                true,
                                KeyboardType.Password
                            ) { currentPassword = it }
                            TextFieldAuthorization(
                                "Введите новый пароль",
                                Icons.Outlined.Lock,
                                newPassword,
                                true,
                                KeyboardType.Password
                            ) { newPassword = it }
                        }
                    }
                }
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = closeAnimation,
                        shape = CircleShape,
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(0.5f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        enabled = !currentIsSaving
                    ) {
                        Text("Отмена", style = MaterialTheme.typography.labelMedium)
                    }
                    Button(
                        onClick = {
                            when (sheetType) {
                                ProfileSheetType.USERNAME -> {
                                    val trimmed = username.trim()
                                    if (trimmed.isNotEmpty()) onSaveUsername(trimmed)
                                }

                                ProfileSheetType.EMAIL -> {
                                    val trimmed = email.trim()
                                    if (trimmed.isNotEmpty()) onSaveEmail(trimmed)
                                }

                                ProfileSheetType.PASSWORD -> {
                                    if (currentPassword.isNotEmpty() && newPassword.isNotEmpty()) {
                                        onSavePassword(currentPassword, newPassword)
                                    }
                                }
                            }
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        enabled = !currentIsSaving
                    ) {
                        Text(
                            text = if (sheetType == ProfileSheetType.PASSWORD) "Обновить" else "Сохранить",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
            if (snackbarHostState != null) {
                AppSnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                )
            }
        }

    }
}