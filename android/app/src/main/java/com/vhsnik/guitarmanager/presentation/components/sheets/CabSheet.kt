package com.vhsnik.guitarmanager.presentation.components.sheets

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.vhsnik.guitarmanager.R
import com.vhsnik.guitarmanager.data.network.model.CabRequestDto
import com.vhsnik.guitarmanager.data.network.model.CabResponseDto
import com.vhsnik.guitarmanager.presentation.components.TextFieldForm

private val cabPlaceholders = Placeholders("Marshall", "1960A", "", "Фото кабинета")

@Composable
fun CabSheet(
    cab: CabResponseDto? = null,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onSaveCab: (cab: CabRequestDto, uri: Uri?) -> Unit
) {
    var speakers by rememberSaveable { mutableStateOf(cab?.speakers ?: "") }
    SheetTemplate(
        onDismiss, "кабинет", cab != null, R.drawable.cab_mock, cab?.brand.orEmpty(),
        cab?.model.orEmpty(), cab?.description.orEmpty(), cab?.imageUrl.orEmpty(),
        cabPlaceholders,
        isLoading,
        { brand, model, description, uri ->
            onSaveCab(CabRequestDto(brand, model, speakers, description, cab?.imageUrl), uri)
        }
    ) {
        TextFieldForm(speakers, { speakers = it }, "Динамики", "4*12 Celestion G12T-75")
    }
}