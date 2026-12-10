package com.vhsnik.guitarmanager.presentation.components.sheets

import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vhsnik.guitarmanager.R
import com.vhsnik.guitarmanager.data.network.model.GuitarRequestDto
import com.vhsnik.guitarmanager.data.network.model.GuitarResponseDto
import com.vhsnik.guitarmanager.presentation.components.TextFieldForm
import com.vhsnik.guitarmanager.presentation.viewModel.EquipmentViewModel

private val guitarTypes =
    listOf("Страт", "Теле", "Les Paul", "Суперстрат", "SG", "Акустика", "Стрела")

private val guitarPlaceholders = Placeholders("Ibanez", "RG-421", "", "Фото гитары")

@Composable
fun GuitarSheet(
    guitar: GuitarResponseDto?,
    onDismiss: () -> Unit,
    onSave: (guitarRequest: GuitarRequestDto, uri: Uri?) -> Unit,
    viewModel: EquipmentViewModel = hiltViewModel()
) {
    var stringsCount by remember { mutableIntStateOf(guitar?.stringsCount ?: 6) }
    var guitarType by remember { mutableStateOf(guitar?.guitarType.orEmpty()) }
    var pickupType by remember { mutableStateOf(guitar?.pickupType.orEmpty()) }
    val equipmentUiState by viewModel.equipmentUiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.errorEvents.collect {
            if (it.success) onDismiss()
        }
    }
    SheetTemplate(
        onDismiss, "гитару", guitar != null,
        R.drawable.guitar_mock, guitar?.brand.orEmpty(),
        guitar?.model.orEmpty(), guitar?.description.orEmpty(),
        guitar?.imageUrl.orEmpty(), guitarPlaceholders,
        equipmentUiState.isOperationLoading,
        { b, m, d, u ->
            onSave(
                GuitarRequestDto(
                    b, m, stringsCount,
                    pickupType, guitarType, d, guitar?.imageUrl
                ), u
            )
        }) {
        GuitarTypeField(
            guitarType,
            { guitarType = it },
            { guitarType = it },
            { guitarType == it })
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            StringsStepper(stringsCount, { stringsCount = it }, Modifier.weight(1f))
            TextFieldForm(
                pickupType, { pickupType = it }, "Звукосниматели", "HH",
                Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun StringsStepper(
    count: Int,
    onCountChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    minCount: Int = 1,
    maxCount: Int = 25
) {
    Column(
        modifier, verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            "Количество струн", style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(0.6f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Row(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    { if (count > minCount) onCountChange(count - 1) },
                    enabled = count > minCount,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Default.Remove, "Decrease",
                        tint = if (count > minCount)
                            MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(18.dp)
                    )
                }
                AnimatedContent(
                    count,
                    transitionSpec = {
                        fadeIn(tween(120))
                            .togetherWith(fadeOut(tween(100)))
                    }
                ) {
                    Text(
                        it.toString(), style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(
                    { if (count < maxCount) onCountChange(count + 1) },
                    enabled = count < maxCount,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Default.Add, "Increase",
                        tint = if (count < maxCount)
                            MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun GuitarTypeField(
    value: String,
    onValueChange: (String) -> Unit,
    onClickChip: (String) -> Unit,
    selected: (String) -> Boolean
) {
    Column(
        Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        TextFieldForm(value, onValueChange, "Тип гитары", "Стратокастер")
        FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            guitarTypes.forEach {
                GuitarTypeChip(it, selected, onClickChip)
            }
        }
    }
}

@Composable
private fun GuitarTypeChip(
    label: String,
    selected: (String) -> Boolean,
    onClick: (String) -> Unit
) {
    val containerColor by animateColorAsState(
        if (selected(label))
            MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceContainer,
        animationSpec = tween(160)
    )
    val contentColor by animateColorAsState(
        if (selected(label))
            MaterialTheme.colorScheme.onPrimaryContainer
        else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(160)
    )
    val borderColor by animateColorAsState(
        if (selected(label)) Color.Transparent
        else MaterialTheme.colorScheme.outlineVariant.copy(0.5f),
        animationSpec = tween(160)
    )
    Surface(
        onClick = { onClick(label) },
        shape = CircleShape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.height(32.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            Text(
                label, style = MaterialTheme.typography.labelSmall,
                color = contentColor
            )
        }
    }
}