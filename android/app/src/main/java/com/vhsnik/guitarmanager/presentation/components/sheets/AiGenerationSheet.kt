package com.vhsnik.guitarmanager.presentation.components.sheets

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vhsnik.guitarmanager.presentation.components.AppSnackbarHost
import com.vhsnik.guitarmanager.presentation.components.BigButtonGreen
import com.vhsnik.guitarmanager.presentation.components.LocalSnackbarHostState
import com.vhsnik.guitarmanager.presentation.components.TextFieldForm
import com.vhsnik.guitarmanager.presentation.components.TopBarButton
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiGenerateSheet(
    isGenerating: Boolean,
    onDismiss: () -> Unit,
    onGenerate: (String) -> Unit
) {
    val currentIsGenerating by rememberUpdatedState(isGenerating)
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { !(it == SheetValue.Hidden && currentIsGenerating) }
    )
    val scope = rememberCoroutineScope()
    val closeAnimation: () -> Unit = {
        if (!currentIsGenerating) {
            scope.launch { sheetState.hide() }.invokeOnCompletion {
                if (!sheetState.isVisible) onDismiss()
            }
        }
    }
    var prompt by rememberSaveable { mutableStateOf("") }
    val snackbarHostState = LocalSnackbarHostState.current
    ModalBottomSheet(
        onDismissRequest = { if (!currentIsGenerating) onDismiss() },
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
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
                            "AI-генерация пресета",
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            "Подберём настройки под твоё оборудование",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    TopBarButton(closeAnimation, Icons.Outlined.Close, "Закрыть")
                }
                TextFieldForm(
                    prompt,
                    { prompt = it },
                    "Какой звук нужен?",
                    "Например: плотный металл в духе Metallica...",
                    singleLine = false,
                    minLines = 3
                )
                BigButtonGreen(
                    text = if (currentIsGenerating) "Генерация..." else "Сгенерировать",
                    onClick = { onGenerate(prompt) },
                    icon = Icons.Outlined.AutoAwesome,
                    isEnabled = prompt.isNotBlank() && !currentIsGenerating
                )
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