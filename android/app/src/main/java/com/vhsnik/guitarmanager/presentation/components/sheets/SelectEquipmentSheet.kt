package com.vhsnik.guitarmanager.presentation.components.sheets

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.vhsnik.guitarmanager.R
import com.vhsnik.guitarmanager.data.network.model.AmpResponseDto
import com.vhsnik.guitarmanager.data.network.model.CabResponseDto
import com.vhsnik.guitarmanager.data.network.model.GuitarResponseDto
import com.vhsnik.guitarmanager.data.network.model.PedalResponseDto
import com.vhsnik.guitarmanager.presentation.components.*
import com.vhsnik.guitarmanager.presentation.components.SelectedEquipment.*
import com.vhsnik.guitarmanager.presentation.viewModel.SearchState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectEquipmentSheet(
    guitars: List<GuitarResponseDto>,
    amps: List<AmpResponseDto>,
    cabs: List<CabResponseDto>,
    pedals: List<PedalResponseDto>,
    selectedEquipment: List<SelectedEquipment>,
    searchQuery: String,
    searchState: SearchState<SelectedEquipment>,
    onSearchQueryChange: (String) -> Unit,
    onToggleItem: (SelectedEquipment) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    var selectedTab by rememberSaveable { mutableStateOf(EquipmentType.GUITAR) }
    val displayGuitars = when (searchState) {
        is SearchState.Idle -> guitars
        is SearchState.Results -> searchState.items.filterIsInstance<Guitar>().map { it.item }
        is SearchState.Searching -> emptyList()
    }
    val displayAmps = when (searchState) {
        is SearchState.Idle -> amps
        is SearchState.Results -> searchState.items.filterIsInstance<Amp>().map { it.item }
        is SearchState.Searching -> emptyList()
    }
    val displayPedals = when (searchState) {
        is SearchState.Idle -> pedals
        is SearchState.Results -> searchState.items.filterIsInstance<Pedal>().map { it.item }
        is SearchState.Searching -> emptyList()
    }
    val displayCabs = when (searchState) {
        is SearchState.Idle -> cabs
        is SearchState.Results -> searchState.items.filterIsInstance<Cab>().map { it.item }
        is SearchState.Searching -> emptyList()
    }
    val isCurrentTabEmpty = when (selectedTab) {
        EquipmentType.GUITAR -> displayGuitars.isEmpty()
        EquipmentType.AMP -> displayAmps.isEmpty()
        EquipmentType.PEDAL -> displayPedals.isEmpty()
        EquipmentType.CAB -> displayCabs.isEmpty()
    }
    val closeSheet: () -> Unit = {
        scope.launch { sheetState.hide() }.invokeOnCompletion {
            if (!sheetState.isVisible) onDismiss()
        }
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        dragHandle = {
            Box(
                Modifier
                    .padding(top = 12.dp, bottom = 8.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .background(
                        color = MaterialTheme.colorScheme.outlineVariant,
                        shape = CircleShape
                    )
            )
        }
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.6f)
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "Выбрать оборудование",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        "Подберите оборудование для пресета",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TopBarButton(
                    closeSheet,
                    Icons.Rounded.Close,
                    "Закрыть"
                )
            }
            TextFieldAuthorization(
                "Найти гитары, педали...",
                Icons.Outlined.Search, searchQuery
            ) { onSearchQueryChange(it) }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant.copy(0.4f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    EquipmentType.entries.forEach { tab ->
                        val isSelected = tab == selectedTab
                        val bgColor by animateColorAsState(
                            if (isSelected) MaterialTheme.colorScheme.primaryContainer
                            else Color.Transparent
                        )
                        val textColor by animateColorAsState(
                            if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Box(
                            Modifier
                                .weight(1f)
                                .height(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(bgColor)
                                .clickable { selectedTab = tab },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tab.title,
                                style = MaterialTheme.typography.labelSmall,
                                color = textColor
                            )
                        }
                    }
                }
            }
            when {
                searchState is SearchState.Searching -> {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primaryContainer)
                    }
                }

                isCurrentTabEmpty -> {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (searchState is SearchState.Results)
                                "По запросу \"${searchQuery.trim()}\" ничего не найдено"
                            else
                                "В этой категории пока нет оборудования",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        when (selectedTab) {
                            EquipmentType.GUITAR -> items(displayGuitars, key = { it.id }) {
                                val item = Guitar(it)
                                PickerEquipmentItemCard(
                                    "${it.brand} ${it.model}",
                                    "${it.guitarType}•${it.stringsCount} струн•${it.pickupType}",
                                    R.drawable.guitar_mock,
                                    item in selectedEquipment,
                                    it.imageUrl
                                ) { onToggleItem(item) }
                            }

                            EquipmentType.AMP -> items(displayAmps, key = { it.id }) {
                                val item = Amp(it)
                                PickerEquipmentItemCard(
                                    "${it.brand} ${it.model}",
                                    it.ampType.label,
                                    R.drawable.amp_mock,
                                    item in selectedEquipment,
                                    it.imageUrl
                                ) { onToggleItem(item) }
                            }

                            EquipmentType.PEDAL -> items(displayPedals, key = { it.id }) {
                                val item = Pedal(it)
                                PickerEquipmentItemCard(
                                    "${it.brand} ${it.model}",
                                    it.pedalType.label,
                                    R.drawable.pedal_mock,
                                    selectedEquipment.any { sel ->
                                        sel is Pedal && sel.item.id == it.id
                                    },
                                    it.imageUrl
                                ) { onToggleItem(item) }
                            }

                            EquipmentType.CAB -> items(displayCabs, key = { it.id }) {
                                val item = Cab(it)
                                PickerEquipmentItemCard(
                                    "${it.brand} ${it.model}",
                                    it.speakers,
                                    R.drawable.cab_mock,
                                    item in selectedEquipment,
                                    it.imageUrl
                                ) { onToggleItem(item) }
                            }
                        }
                    }
                }
            }

            BigButtonGreen("Применить", closeSheet, isEnabled = true)
        }
    }
}

@Composable
private fun PickerEquipmentItemCard(
    title: String,
    subtitle: String,
    mockImage: Int,
    isSelected: Boolean,
    imageUrl: String? = null,
    onClick: () -> Unit,
) {
    val borderColor by animateColorAsState(
        if (isSelected) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.outlineVariant.copy(0.4f)
    )
    OutlinedCard(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = borderColor
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp)
                .padding(start = 10.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val photoModifier = Modifier
                .size(width = 56.dp, height = 48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            if (imageUrl != null) {
                AsyncImage(
                    imageUrl, null,
                    contentScale = ContentScale.Crop,
                    modifier = photoModifier
                )
            } else {
                Image(
                    painterResource(mockImage), null,
                    contentScale = ContentScale.Crop,
                    modifier = photoModifier
                )
            }
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    title, style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    subtitle, style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = if (isSelected) Icons.Rounded.CheckCircle
                else Icons.Rounded.RadioButtonUnchecked, null,
                tint = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}