package com.vhsnik.guitarmanager.presentation.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Speaker
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vhsnik.guitarmanager.R
import com.vhsnik.guitarmanager.data.network.model.AmpResponseDto
import com.vhsnik.guitarmanager.data.network.model.CabResponseDto
import com.vhsnik.guitarmanager.data.network.model.GuitarResponseDto
import com.vhsnik.guitarmanager.data.network.model.PedalResponseDto
import com.vhsnik.guitarmanager.presentation.components.*
import com.vhsnik.guitarmanager.presentation.viewModel.EquipmentViewModel

private enum class EquipmentTabs(val label: String) {
    ALL("Все"),
    GUITARS("Гитары"),
    AMPS("Усилители"),
    PEDALS("Педали"),
    CABS("Кабинеты")
}

data class EquipmentDisplayItem(
    val id: Long,
    val imageUrl: String?,
    val title: String,
    val subtitle: String,
    val mockImage: Int
)

fun Any.toDisplayItem(): EquipmentDisplayItem? = when (this) {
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
                    items(currentList, key = { it.toDisplayItem()?.id ?: it.hashCode().toLong() }) {
                        val item = it.toDisplayItem() ?: return@items
                        EquipmentSetupCard(
                            item.imageUrl, onEquipmentClick,
                            {}, item.title,
                            item.subtitle,
                            item.mockImage
                        )
                    }
                }
            }
            if (!equipmentUiState.isLoading && equipmentUiState.allEquipment.isEmpty()) {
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
                "Добавить оборудование", {},
                Icons.Outlined.Add, true
            )
        }
    }
}

@Composable
private fun EquipmentFilterBar(
    selectedTab: EquipmentTabs,
    onTabClick: (EquipmentTabs) -> Unit
) {
    val tabs = EquipmentTabs.entries
    val selectedIndex = tabs.indexOf(selectedTab)

    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.85f),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.40f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        BoxWithConstraints(
            Modifier
                .fillMaxWidth()
                .padding(4.dp)
                .height(40.dp)
        ) {
            val tabWidth = maxWidth / tabs.size
            val indicatorOffset by animateDpAsState(
                tabWidth * selectedIndex,
                tween(durationMillis = 220, easing = FastOutSlowInEasing)
            )
            Box(
                modifier = Modifier
                    .offset(indicatorOffset)
                    .width(tabWidth)
                    .fillMaxHeight()
                    .background(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = CircleShape
                    )
            )
            Row(Modifier.fillMaxSize()) {
                tabs.forEach {
                    val isSelected = it == selectedTab
                    val textColor by animateColorAsState(
                        if (isSelected) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        tween(durationMillis = 180)
                    )
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { onTabClick(it) }
                            )
                    ) {
                        Text(
                            text = it.label,
                            style = MaterialTheme.typography.bodySmall,
                            color = textColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}