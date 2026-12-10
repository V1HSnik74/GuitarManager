package com.vhsnik.guitarmanager.presentation.components.sheets

import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vhsnik.guitarmanager.R
import com.vhsnik.guitarmanager.data.network.model.PedalRequestDto
import com.vhsnik.guitarmanager.data.network.model.PedalResponseDto
import com.vhsnik.guitarmanager.data.network.model.PedalTypesDto
import com.vhsnik.guitarmanager.presentation.viewModel.EquipmentViewModel

private val pedalPlaceholders = Placeholders("Ibanez", "Tubescreamer", "", "Фото педали")

@Composable
fun PedalSheet(
    pedal: PedalResponseDto?, onDismiss: () -> Unit,
    viewModel: EquipmentViewModel = hiltViewModel(),
    onSave: (pedalRequest: PedalRequestDto, uri: Uri?) -> Unit
) {
    var selectedPedalType by remember {
        mutableStateOf(
            pedal?.pedalType ?: PedalTypesDto.OVERDRIVE
        )
    }
    val equipmentUiState by viewModel.equipmentUiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.errorEvents.collect {
            if (it.success) onDismiss()
        }
    }
    SheetTemplate(
        onDismiss, "педаль", pedal != null,
        R.drawable.pedal_mock, pedal?.brand.orEmpty(), pedal?.model.orEmpty(),
        pedal?.description.orEmpty(), pedal?.imageUrl.orEmpty(), pedalPlaceholders,
        equipmentUiState.isOperationLoading,
        { brand, model, desc, uri ->
            onSave(
                PedalRequestDto(
                    brand, model, selectedPedalType,
                    desc, pedal?.imageUrl
                ), uri
            )
        }
    ) {
        PedalTypeDropdown(selectedPedalType) { selectedPedalType = it }
    }
}

private val PedalTypesDto.label: String
    get() = when (this) {
        PedalTypesDto.TUNER -> "Tuner"
        PedalTypesDto.OCTAVER -> "Octaver"
        PedalTypesDto.PITCH_SHIFTER -> "Pitch shifter"
        PedalTypesDto.HARMONIZER -> "Harmonizer"
        PedalTypesDto.WAH -> "WAH"
        PedalTypesDto.AUTO_WAH -> "Auto WAH"
        PedalTypesDto.TALK_BOX -> "Talk box"
        PedalTypesDto.COMPRESSOR -> "Compressor"
        PedalTypesDto.SUSTAIN -> "Sustain"
        PedalTypesDto.BOOST -> "Boost"
        PedalTypesDto.OVERDRIVE -> "Overdrive"
        PedalTypesDto.DISTORTION -> "Distortion"
        PedalTypesDto.FUZZ -> "Fuzz"
        PedalTypesDto.NOISE_GATE -> "Noise gate"
        PedalTypesDto.VOLUME -> "Volume"
        PedalTypesDto.EQ -> "EQ"
        PedalTypesDto.PHASER -> "Phaser"
        PedalTypesDto.FLANGER -> "Flanger"
        PedalTypesDto.CHORUS -> "Chorus"
        PedalTypesDto.TREMOLO -> "Tremolo"
        PedalTypesDto.DELAY -> "Delay"
        PedalTypesDto.REVERB -> "Reverb"
        PedalTypesDto.LOOPER -> "Looper"
    }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PedalTypeDropdown(
    selectedType: PedalTypesDto,
    onTypeSelected: (PedalTypesDto) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    val borderColor by animateColorAsState(
        if (expanded)
            MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.outlineVariant.copy(0.6f),
        animationSpec = tween(150)
    )
    val arrowRotation by animateFloatAsState(
        if (expanded) 180f else 0f,
        animationSpec = tween(180)
    )
    Column(
        Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            "Тип педали", style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, borderColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
            ) {
                Row(
                    Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        selectedType.label, style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Icon(
                        Icons.Default.KeyboardArrowDown, null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .size(20.dp)
                            .rotate(arrowRotation)
                    )
                }
            }
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                shape = RoundedCornerShape(12.dp),
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                PedalTypesDto.entries.forEach { type ->
                    val isSelected = type == selectedType
                    DropdownMenuItem(
                        text = {
                            Text(
                                type.label, style = MaterialTheme.typography.bodyMedium,
                                color = if (isSelected)
                                    MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.onSurface
                            )
                        },
                        onClick = {
                            onTypeSelected(type)
                            expanded = false
                        },
                        modifier = if (isSelected) {
                            Modifier.background(
                                MaterialTheme.colorScheme.primaryContainer.copy(0.1f)
                            )
                        } else Modifier
                    )
                }
            }
        }
    }
}
