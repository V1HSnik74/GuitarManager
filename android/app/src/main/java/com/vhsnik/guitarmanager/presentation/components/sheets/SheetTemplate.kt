package com.vhsnik.guitarmanager.presentation.components.sheets

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vhsnik.guitarmanager.presentation.components.*
import kotlinx.coroutines.launch


data class Placeholders(
    val brand: String,
    val model: String,
    val description: String,
    val photo: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SheetTemplate(
    onDismiss: () -> Unit,
    entityName: String,
    isEditing: Boolean,
    mockImage: Int,
    brand: String,
    model: String,
    description: String,
    imageUrl: String,
    placeholders: Placeholders,
    isLoading: Boolean,
    onSave: (brand: String, model: String, description: String?, uri: Uri?) -> Unit,
    content: @Composable () -> Unit,
) {
    val currentIsLoading by rememberUpdatedState(isLoading)
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { !(it == SheetValue.Hidden && currentIsLoading) })
    val scope = rememberCoroutineScope()
    val closeAnimation: () -> Unit = {
        if (!currentIsLoading) {
            scope.launch { sheetState.hide() }.invokeOnCompletion {
                if (!sheetState.isVisible) onDismiss()
            }
        }
    }
    var brand by rememberSaveable { mutableStateOf(brand) }
    var model by rememberSaveable { mutableStateOf(model) }
    var description by rememberSaveable { mutableStateOf(description) }
    var uri by rememberSaveable { mutableStateOf<Uri?>(null) }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { it?.let { uri = it } }
    val snackbarHostState = LocalSnackbarHostState.current
    ModalBottomSheet(
        { if (!currentIsLoading) onDismiss() }, sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 16.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .background(
                        color = MaterialTheme.colorScheme.outlineVariant,
                        shape = CircleShape
                    )
            )
        }
    ) {
        Box(Modifier.fillMaxWidth()) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (isEditing) "Редактировать $entityName" else "Добавить $entityName",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    TopBarButton(closeAnimation, Icons.Default.Close, "Close sheet")
                }
                Spacer(Modifier.height(8.dp))
                PhotoCardForm(mockImage, placeholders.photo, {
                    launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }, uri?.toString() ?: imageUrl)
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    TextFieldForm(
                        brand, { brand = it },
                        "Бренд", placeholders.brand, Modifier.weight(1f)
                    )
                    TextFieldForm(
                        model, { model = it },
                        "Модель", placeholders.model, Modifier.weight(1f)
                    )
                }
                content()
                TextFieldForm(
                    description, { description = it },
                    "Описание", placeholders.description
                )
                BigButtonGreen(
                    if (isLoading) "Сохранение..." else "Сохранить $entityName",
                    { onSave(brand, model, description, uri) },
                    isEnabled = brand.isNotEmpty() && model.isNotEmpty() && !isLoading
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