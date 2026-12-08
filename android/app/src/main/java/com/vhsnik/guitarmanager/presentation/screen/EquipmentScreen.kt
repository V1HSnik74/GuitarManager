package com.vhsnik.guitarmanager.presentation.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Speaker
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vhsnik.guitarmanager.R
import com.vhsnik.guitarmanager.data.network.model.AmpResponseDto
import com.vhsnik.guitarmanager.data.network.model.CabResponseDto
import com.vhsnik.guitarmanager.data.network.model.GuitarResponseDto
import com.vhsnik.guitarmanager.data.network.model.PedalResponseDto
import com.vhsnik.guitarmanager.presentation.components.*
import com.vhsnik.guitarmanager.presentation.components.sheets.AddEquipmentSheet
import com.vhsnik.guitarmanager.presentation.components.sheets.AmpSheet
import com.vhsnik.guitarmanager.presentation.components.sheets.CabSheet
import com.vhsnik.guitarmanager.presentation.components.sheets.GuitarSheet
import com.vhsnik.guitarmanager.presentation.components.sheets.PedalSheet
import com.vhsnik.guitarmanager.presentation.viewModel.EquipmentViewModel

private enum class EquipmentTabs(val label: String) {
    ALL("Все"),
    GUITARS("Гитары"),
    AMPS("Усилители"),
    PEDALS("Педали"),
    CABS("Кабинеты")
}

private data class EquipmentDisplayItem(
    val id: Long,
    val imageUrl: String?,
    val title: String,
    val subtitle: String,
    val mockImage: Int
)

private sealed interface SheetsEquipment {
    data object AddEquip : SheetsEquipment
    data object Guitar : SheetsEquipment
    data object Amp : SheetsEquipment
    data object Pedal : SheetsEquipment
    data object Cab : SheetsEquipment
    data object Delete : SheetsEquipment
}

private fun Any.toDisplayItem(): EquipmentDisplayItem? = when (this) {
    is GuitarResponseDto -> EquipmentDisplayItem(
        id,
        imageUrl,
        "$brand $model",
        "Гитара",
        R.drawable.guitar_mock
    )

    is AmpResponseDto -> EquipmentDisplayItem(
        id,
        imageUrl,
        "$brand $model",
        "Усилитель",
        R.drawable.amp_mock
    )

    is CabResponseDto -> EquipmentDisplayItem(
        id,
        imageUrl,
        "$brand $model",
        "Кабинет",
        R.drawable.cab_mock
    )

    is PedalResponseDto -> EquipmentDisplayItem(
        id,
        imageUrl,
        "$brand $model",
        "Педаль",
        R.drawable.pedal_mock
    )

    else -> null
}

@Composable
fun EquipmentScreen(
    isSearchBarVisible: Boolean,
    onEquipmentClick: () -> Unit,
    equipmentViewModel: EquipmentViewModel = hiltViewModel()
) {
    var selectedTab by remember { mutableStateOf(EquipmentTabs.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    val equipmentUiState by equipmentViewModel.equipmentUiState.collectAsStateWithLifecycle()
    val currentList: List<Any> = when (selectedTab) {
        EquipmentTabs.ALL -> equipmentUiState.allEquipment
        EquipmentTabs.GUITARS -> equipmentUiState.guitars
        EquipmentTabs.AMPS -> equipmentUiState.amps
        EquipmentTabs.CABS -> equipmentUiState.cabs
        EquipmentTabs.PEDALS -> equipmentUiState.pedals
    }
    val displayItems = remember(currentList) {
        currentList.mapNotNull { it.toDisplayItem() }.sortedBy { it.title.lowercase() }
    }
    var currentSheet by remember { mutableStateOf<SheetsEquipment?>(null) }
    var idToEdit by remember { mutableStateOf<Long?>(null) }
    var itemToDelete by remember { mutableStateOf<EquipmentDisplayItem?>(null) }
    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        Column(
            Modifier
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Text(
                "Оборудование", style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            EquipmentFilterBar(selectedTab) { selectedTab = it }
            AnimatedVisibility(isSearchBarVisible) {
                TextFieldAuthorization(
                    "Поиск пресетов, гитар...",
                    icon = Icons.Outlined.Search,
                    value = searchQuery
                ) { searchQuery = it }
            }
            if (equipmentUiState.isLoading) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primaryContainer
                    )
                }
            }
            if (currentList.isNotEmpty()) {
                LazyColumn(
                    Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    items(
                        displayItems,
                        key = { "${it.subtitle}:${it.id}" }) {
                        EquipmentSetupCard(
                            it.imageUrl, onEquipmentClick,
                            {
                                idToEdit = it.id
                                currentSheet = when (it.subtitle) {
                                    "Гитара" -> SheetsEquipment.Guitar
                                    "Усилитель" -> SheetsEquipment.Amp
                                    "Педаль" -> SheetsEquipment.Pedal
                                    else -> SheetsEquipment.Cab
                                }
                            }, {
                                itemToDelete = it
                                currentSheet = SheetsEquipment.Delete
                            }, it.title,
                            it.subtitle,
                            it.mockImage
                        )
                    }
                }
            }
            if (!equipmentUiState.isLoading && currentList.isEmpty()) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    NoContentCard(
                        "Оборудования пока нет",
                        "Добавляйте гитары, усилители, кабинеты и педали, " +
                                "чтобы начать создавать пресеты",
                        Icons.Outlined.Speaker
                    )
                }
            }
            BigButtonGreen(
                "Добавить оборудование", { currentSheet = SheetsEquipment.AddEquip },
                Icons.Outlined.Add, true
            )
        }
    }
    when (currentSheet) {
        SheetsEquipment.AddEquip -> {
            AddEquipmentSheet({ currentSheet = null }) {
                currentSheet = when (it) {
                    EquipmentType.GUITAR -> SheetsEquipment.Guitar
                    EquipmentType.AMP -> SheetsEquipment.Amp
                    EquipmentType.PEDAL -> SheetsEquipment.Pedal
                    EquipmentType.CAB -> SheetsEquipment.Cab
                }
            }
        }

        SheetsEquipment.Amp -> {
            val amp = equipmentUiState.amps.find { it.id == idToEdit }
            AmpSheet(
                amp,
                { req, uri ->
                    if (amp != null) {
                        equipmentViewModel.updateAmp(req, amp.id, uri)
                        idToEdit = null
                    } else equipmentViewModel.addAmp(req, uri)
                    currentSheet = null
                }) {
                idToEdit = null
                currentSheet = null
            }
        }

        SheetsEquipment.Cab -> {
            val cab = equipmentUiState.cabs.find { it.id == idToEdit }
            CabSheet(
                cab,
                {
                    idToEdit = null
                    currentSheet = null
                }) { req, uri ->
                if (cab != null) {
                    equipmentViewModel.updateCab(req, cab.id, uri)
                    idToEdit = null
                } else equipmentViewModel.addCab(req, uri)
                currentSheet = null
            }
        }

        SheetsEquipment.Guitar -> {
            val guitar = equipmentUiState.guitars.find { it.id == idToEdit }
            GuitarSheet(guitar, {
                idToEdit = null
                currentSheet = null
            }) { req, uri ->
                if (guitar != null) {
                    equipmentViewModel.updateGuitar(req, guitar.id, uri)
                    idToEdit = null
                } else equipmentViewModel.addGuitar(req, uri)
                currentSheet = null
            }
        }

        SheetsEquipment.Pedal -> {
            val pedal = equipmentUiState.pedals.find { it.id == idToEdit }
            PedalSheet(pedal, {
                idToEdit = null
                currentSheet = null
            }) { req, uri ->
                if (pedal != null) {
                    equipmentViewModel.updatePedal(req, pedal.id, uri)
                    idToEdit = null
                } else equipmentViewModel.addPedal(req, uri)
                currentSheet = null
            }
        }

        SheetsEquipment.Delete -> {
            DeleteDialog({
                itemToDelete = null
                currentSheet = null
            }) {
                when (itemToDelete?.subtitle) {
                    "Гитара" -> equipmentViewModel.deleteGuitar(itemToDelete!!.id)
                    "Усилитель" -> equipmentViewModel.deleteAmp(itemToDelete!!.id)
                    "Кабинет" -> equipmentViewModel.deleteCab(itemToDelete!!.id)
                    else -> equipmentViewModel.deletePedal(itemToDelete!!.id)
                }
                itemToDelete = null
                currentSheet = null
            }
        }

        null -> {}
    }
}

@Composable
private fun EquipmentFilterBar(
    selectedTab: EquipmentTabs,
    onTabClick: (EquipmentTabs) -> Unit
) {
    val tabs = EquipmentTabs.entries
    val selectedIndex = tabs.indexOf(selectedTab)
    val density = LocalDensity.current
    val tabBounds = remember { mutableStateMapOf<Int, Pair<Int, Int>>() }
    val targetBounds = tabBounds[selectedIndex] ?: (0 to 0)
    val indicatorOffset by animateIntAsState(
        targetBounds.first,
        animationSpec = tween(220, easing = FastOutSlowInEasing)
    )
    val indicatorWidth by animateIntAsState(
        targetBounds.second,
        animationSpec = tween(220, easing = FastOutSlowInEasing)
    )
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainer.copy(0.8f),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(0.4f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(4.dp)
                .height(40.dp)
        ) {
            if (indicatorWidth > 0) {
                Box(
                    Modifier
                        .offset { IntOffset(indicatorOffset, 0) }
                        .width(with(density) { indicatorWidth.toDp() })
                        .fillMaxHeight()
                        .background(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = CircleShape
                        )
                )
            }
            Row(
                Modifier.fillMaxHeight(),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEachIndexed { index, tab ->
                    val isSelected = tab == selectedTab
                    val textColor by animateColorAsState(
                        if (isSelected)
                            MaterialTheme.colorScheme.onPrimaryContainer
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = tween(180),
                    )
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxHeight()
                            .onGloballyPositioned {
                                tabBounds[index] =
                                    it.positionInParent().x.toInt() to it.size.width
                            }
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { onTabClick(tab) }
                            )
                            .padding(horizontal = 14.dp)
                    ) {
                        Text(
                            tab.label, style = MaterialTheme.typography.labelMedium,
                            color = textColor
                        )
                    }
                }
            }
        }
    }
}