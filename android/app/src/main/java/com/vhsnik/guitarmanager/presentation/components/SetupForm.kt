package com.vhsnik.guitarmanager.presentation.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.vhsnik.guitarmanager.R
import com.vhsnik.guitarmanager.data.network.model.AmpResponseDto
import com.vhsnik.guitarmanager.data.network.model.CabResponseDto
import com.vhsnik.guitarmanager.data.network.model.GuitarResponseDto
import com.vhsnik.guitarmanager.data.network.model.PedalResponseDto
import com.vhsnik.guitarmanager.data.network.model.PedalSlotRequestDto
import com.vhsnik.guitarmanager.data.network.model.SetupRequestDto
import com.vhsnik.guitarmanager.presentation.components.sheets.AiGenerateSheet
import com.vhsnik.guitarmanager.presentation.components.sheets.SelectEquipmentSheet
import com.vhsnik.guitarmanager.presentation.viewModel.SetupFormViewModel
import java.util.Locale
import kotlin.math.roundToInt

sealed interface SelectedEquipment {
    data class Guitar(val item: GuitarResponseDto) : SelectedEquipment
    data class Amp(val item: AmpResponseDto) : SelectedEquipment
    data class Cab(val item: CabResponseDto) : SelectedEquipment
    data class Pedal(val item: PedalResponseDto, val config: String = "") : SelectedEquipment
}

@Composable
fun SetupFormScreen(
    openAiOnStart: Boolean = false,
    setupFormViewModel: SetupFormViewModel = hiltViewModel()
) {
    var uri by rememberSaveable { mutableStateOf<Uri?>(null) }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { it?.let { uri = it } }
    var isSelectEquipmentOpened by remember { mutableStateOf(false) }
    var isAiSheetOpened by rememberSaveable { mutableStateOf(openAiOnStart) }
    val uiState by setupFormViewModel.uiState.collectAsStateWithLifecycle()
    val searchQuery by setupFormViewModel.searchQuery.collectAsStateWithLifecycle()
    val searchState by setupFormViewModel.searchResults.collectAsStateWithLifecycle()
    val setup = uiState.setup
    var name by rememberSaveable(setup?.id) { mutableStateOf(setup?.name ?: "") }
    var notes by rememberSaveable(setup?.id) { mutableStateOf(setup?.description ?: "") }
    val ampConfig = uiState.ampConfig
    val selectedEquipment = uiState.selectedEquipment
    LaunchedEffect(Unit) {
        setupFormViewModel.generatedEvents.collect {
            name = it.name
            notes = it.description.orEmpty()
            isAiSheetOpened = false
        }
    }
    if (uiState.isLoading) {
        Box(
            Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primaryContainer)
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
        ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 8.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                PhotoCardForm(
                    R.drawable.setup_mock,
                    "Фото пресета",
                    {
                        launcher.launch(
                            PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly
                            )
                        )
                    },
                    uri?.toString() ?: setup?.imageUrl
                )
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    TextFieldForm(
                        name, { name = it },
                        "Название пресета",
                        "Метал, жесткий метал"
                    )
                    TextFieldForm(
                        notes, { notes = it },
                        "Заметки",
                        "Песня называется металлика...",
                        singleLine = false,
                        minLines = 3
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Оборудование",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            onClick = { isSelectEquipmentOpened = true },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(0.5f)
                            )
                        ) {
                            Row(
                                Modifier
                                    .height(32.dp)
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Add, null,
                                    tint = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    "Добавить оборудование",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primaryContainer
                                )
                            }
                        }
                    }
                    OutlinedCard(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.outlinedCardColors(
                            MaterialTheme.colorScheme.surfaceContainer.copy(0.85f)
                        ),
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(0.4f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            if (selectedEquipment.isEmpty()) {
                                Text(
                                    "Нажмите \"Добавить оборудование\", чтобы собрать цепь",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp)
                                )
                            } else {
                                selectedEquipment.forEachIndexed { index, equipment ->
                                    if (index > 0) {
                                        HorizontalDivider(
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(
                                                0.3f
                                            )
                                        )
                                    }
                                    when (equipment) {
                                        is SelectedEquipment.Guitar ->
                                            EquipmentRow(
                                                EquipmentType.GUITAR,
                                                equipment.item.brand,
                                                equipment.item.model,
                                                R.drawable.guitar_mock,
                                                equipment.item.imageUrl,
                                                onRemoveClick = {
                                                    setupFormViewModel.removeEquipment(
                                                        index
                                                    )
                                                })

                                        is SelectedEquipment.Amp ->
                                            EquipmentRow(
                                                EquipmentType.AMP,
                                                equipment.item.brand,
                                                equipment.item.model,
                                                R.drawable.amp_mock,
                                                equipment.item.imageUrl,
                                                onRemoveClick = {
                                                    setupFormViewModel.removeEquipment(
                                                        index
                                                    )
                                                }
                                            )

                                        is SelectedEquipment.Cab ->
                                            EquipmentRow(
                                                EquipmentType.CAB,
                                                equipment.item.brand,
                                                equipment.item.model,
                                                R.drawable.cab_mock,
                                                equipment.item.imageUrl,
                                                onRemoveClick = {
                                                    setupFormViewModel.removeEquipment(
                                                        index
                                                    )
                                                }
                                            )

                                        is SelectedEquipment.Pedal ->
                                            EquipmentRow(
                                                EquipmentType.PEDAL,
                                                equipment.item.brand,
                                                equipment.item.model,
                                                R.drawable.pedal_mock,
                                                equipment.item.imageUrl,
                                                true,
                                                equipment.config,
                                                {
                                                    setupFormViewModel.onPedalConfigChange(
                                                        index, it
                                                    )
                                                }
                                            ) { setupFormViewModel.removeEquipment(index) }
                                    }
                                }
                            }
                        }
                    }
                }
                OutlinedCard(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.outlinedCardColors(
                        MaterialTheme.colorScheme.surfaceContainer.copy(0.85f)
                    ),
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(0.4f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            "Настройки усилителя",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Column(
                            Modifier.fillMaxWidth()
                        ) {
                            AmpSliderRow("Gain", ampConfig.gain?.toFloat() ?: 0f) {
                                setupFormViewModel.onAmpConfigChange(
                                    ampConfig.copy(
                                        gain = it.toDouble()
                                    )
                                )
                            }
                            AmpSliderRow("Bass", ampConfig.bass?.toFloat() ?: 0f) {
                                setupFormViewModel.onAmpConfigChange(
                                    ampConfig.copy(bass = it.toDouble())
                                )
                            }
                            AmpSliderRow("Mid", ampConfig.mid?.toFloat() ?: 0f) {
                                setupFormViewModel.onAmpConfigChange(
                                    ampConfig.copy(mid = it.toDouble())
                                )
                            }
                            AmpSliderRow("High", ampConfig.high?.toFloat() ?: 0f) {
                                setupFormViewModel.onAmpConfigChange(
                                    ampConfig.copy(high = it.toDouble())
                                )
                            }
                            AmpSliderRow("Volume", ampConfig.volume?.toFloat() ?: 0f) {
                                setupFormViewModel.onAmpConfigChange(
                                    ampConfig.copy(volume = it.toDouble())
                                )
                            }
                        }
                        TextFieldForm(
                            ampConfig.description.orEmpty(),
                            {
                                setupFormViewModel.onAmpConfigChange(
                                    ampConfig.copy(description = it)
                                )
                            },
                            "Заметки по усилителю",
                            "Brit красный канал...",
                            singleLine = false,
                            minLines = 2
                        )
                    }
                }
                BigButtonGreen("Сохранить пресет", {
                    val request = SetupRequestDto(
                        name, notes.ifBlank { null },
                        selectedEquipment.firstNotNullOfOrNull {
                            (it as? SelectedEquipment.Guitar)?.item?.id
                        },
                        selectedEquipment.firstNotNullOfOrNull {
                            (it as? SelectedEquipment.Amp)?.item?.id
                        },
                        selectedEquipment.firstNotNullOfOrNull {
                            (it as? SelectedEquipment.Cab)?.item?.id
                        },
                        ampConfig,
                        selectedEquipment.filterIsInstance<SelectedEquipment.Pedal>()
                            .map {
                                PedalSlotRequestDto(
                                    it.item.id, it.config.trim()
                                        .ifBlank { null })
                            },
                        setup?.imageUrl
                    )
                    if (setup != null)
                        setupFormViewModel.updateSetup(request, setup.id, uri)
                    else setupFormViewModel.addSetup(request, uri)
                }, isEnabled = name.isNotBlank() && !uiState.isSaving)
            }
        }
    }
    if (isSelectEquipmentOpened) {
        SelectEquipmentSheet(
            uiState.guitars, uiState.amps, uiState.cabs, uiState.pedals, selectedEquipment,
            searchQuery, searchState,
            { setupFormViewModel.onSearchQueryChange(it) },
            { setupFormViewModel.toggleEquipment(it) }
        ) {
            setupFormViewModel.onSearchQueryChange("")
            isSelectEquipmentOpened = false
        }
    }
    if (isAiSheetOpened && !uiState.isLoading) {
        AiGenerateSheet(
            uiState.isGenerating,
            { isAiSheetOpened = false },
            { setupFormViewModel.generateSetup(it) })
    }
}

@Composable
private fun EquipmentRow(
    equipmentType: EquipmentType,
    brand: String,
    model: String,
    mockImage: Int,
    imageUrl: String?,
    isPedal: Boolean = false,
    pedalConfig: String = "",
    onPedalConfigChange: (String) -> Unit = {},
    onRemoveClick: () -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (imageUrl != null) {
                AsyncImage(
                    imageUrl, null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                )
            } else {
                Image(
                    painterResource(mockImage), null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                )
            }
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    equipmentType.title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primaryContainer
                )
                Text(
                    "$brand $model",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onRemoveClick,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    Icons.Rounded.Close, "Удалить",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        if (isPedal) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 10.dp, bottom = 10.dp)
            ) {
                TextFieldForm(
                    pedalConfig,
                    onPedalConfigChange,
                    "Настройки педали",
                    "Drive 6, Tone 7..."
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AmpSliderRow(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
) {
    val fraction = (value / 12f).coerceIn(0f, 1f)
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            label, style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(56.dp)
        )
        Slider(
            value,
            { onValueChange((it * 2f).roundToInt() / 2f) },
            valueRange = 0f..12f, steps = 23,
            thumb = {
                Box(
                    Modifier
                        .size(14.dp)
                        .background(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = CircleShape
                        )
                )
            },
            track = {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(fraction)
                            .fillMaxHeight()
                            .background(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = CircleShape
                            )
                    )
                }
            },
            modifier = Modifier.weight(1f)
        )
        Text(
            String.format(Locale.US, "%.1f", value),
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            modifier = Modifier.width(36.dp)
        )
    }
}