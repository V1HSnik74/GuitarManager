package com.vhsnik.guitarmanager.presentation.components.sheets

import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vhsnik.guitarmanager.R
import com.vhsnik.guitarmanager.data.network.model.AmpRequestDto
import com.vhsnik.guitarmanager.data.network.model.AmpResponseDto
import com.vhsnik.guitarmanager.data.network.model.AmpTypesDto
import com.vhsnik.guitarmanager.presentation.viewModel.EquipmentViewModel

private val ampPlaceholders = Placeholders("Peavey", "Vypyr 30", "", "Фото усилителя")

@Composable
fun AmpSheet(
    amp: AmpResponseDto?,
    onSave: (ampRequest: AmpRequestDto, uri: Uri?) -> Unit,
    viewModel: EquipmentViewModel = hiltViewModel(),
    onDismiss: () -> Unit
) {
    var ampType by remember { mutableStateOf(amp?.ampType ?: AmpTypesDto.HEAD) }
    val equipmentUiState by viewModel.equipmentUiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.errorEvents.collect {
            if (it.success) onDismiss()
        }
    }
    SheetTemplate(
        onDismiss, "усилитель", amp != null,
        R.drawable.amp_mock, amp?.brand.orEmpty(), amp?.model.orEmpty(),
        amp?.description.orEmpty(), amp?.imageUrl.orEmpty(), ampPlaceholders,
        equipmentUiState.isOperationLoading,
        { brand, model, desc, uri ->
            onSave(
                AmpRequestDto(
                    brand,
                    model,
                    ampType,
                    desc,
                    amp?.imageUrl
                ), uri
            )
        }
    ) {
        AmpTypeSelector(ampType) { ampType = it }
    }
}

private val AmpTypesDto.label: String
    get() = when (this) {
        AmpTypesDto.HEAD -> "Голова"
        AmpTypesDto.COMBO -> "Комбо"
    }

@Composable
private fun AmpTypeSelector(
    selectedType: AmpTypesDto,
    onClick: (AmpTypesDto) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            "Тип усилителя", style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AmpTypesDto.entries.forEach {
                val isSelected = it == selectedType
                val containerColor by animateColorAsState(
                    if (isSelected)
                        MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceContainer,
                    animationSpec = tween(180)
                )
                val contentColor by animateColorAsState(
                    if (isSelected)
                        MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = tween(180)
                )
                val borderColor by animateColorAsState(
                    if (isSelected) Color.Transparent
                    else MaterialTheme.colorScheme.outlineVariant.copy(0.5f),
                    animationSpec = tween(180)
                )
                Button(
                    { onClick(it) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor, contentColor
                    ),
                    border = BorderStroke(1.dp, borderColor),
                    contentPadding = PaddingValues(12.dp, 0.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Text(it.label, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}