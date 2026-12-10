package com.vhsnik.guitarmanager.presentation.components.sheets

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vhsnik.guitarmanager.R
import com.vhsnik.guitarmanager.data.network.model.CabRequestDto
import com.vhsnik.guitarmanager.data.network.model.CabResponseDto
import com.vhsnik.guitarmanager.presentation.components.TextFieldForm
import com.vhsnik.guitarmanager.presentation.viewModel.EquipmentViewModel

private val cabPlaceholders = Placeholders("Marshall", "1960A", "", "Фото кабинета")

@Composable
fun CabSheet(
    cab: CabResponseDto? = null, onDismiss: () -> Unit,
    viewModel: EquipmentViewModel = hiltViewModel(),
    onSaveCab: (cab: CabRequestDto, uri: Uri?) -> Unit
) {
    var speakers by remember { mutableStateOf(cab?.speakers ?: "") }
    val equipmentUiState by viewModel.equipmentUiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.errorEvents.collect {
            if (it.success) onDismiss()
        }
    }
    SheetTemplate(
        onDismiss, "кабинет", cab != null, R.drawable.cab_mock, cab?.brand.orEmpty(),
        cab?.model.orEmpty(), cab?.description.orEmpty(), cab?.imageUrl.orEmpty(),
        cabPlaceholders,
        equipmentUiState.isOperationLoading,
        { brand, model, description, uri ->
            onSaveCab(CabRequestDto(brand, model, speakers, description, cab?.imageUrl), uri)
        }
    ) {
        TextFieldForm(speakers, { speakers = it }, "Динамики", "4*12 Celestion G12T-75")
    }
}