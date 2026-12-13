package com.vhsnik.guitarmanager.presentation.screen.detailsScreens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.vhsnik.guitarmanager.presentation.components.EquipmentType
import com.vhsnik.guitarmanager.presentation.components.SelectedEquipment
import com.vhsnik.guitarmanager.presentation.components.sheets.PedalConfigSheet
import com.vhsnik.guitarmanager.presentation.viewModel.SetupDetailViewModel
import java.util.Locale

@Composable
fun SetupDetailScreen(
    onEquipmentClick: (Long, EquipmentType) -> Unit,
    setupDetailViewModel: SetupDetailViewModel = hiltViewModel()
) {
    val uiState by setupDetailViewModel.uiState.collectAsStateWithLifecycle()
    val selectedPedal = uiState.selectedPedal
    val setup = uiState.setup
    val chain = uiState.chain
    if (uiState.isLoading) {
        Box(
            Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
    } else if (setup != null) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    setup.name, style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                val subtitle = listOfNotNull(
                    setup.guitar?.let { "${it.brand} ${it.model}" },
                    setup.amp?.let { "${it.brand} ${it.model}" }
                ).joinToString("•")
                if (subtitle.isNotBlank()) {
                    Text(
                        subtitle, style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (chain.isNotEmpty())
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
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        TextWithTrailingIcon(Icons.Rounded.Link, "Цепь оборудования")
                        LazyRow(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            itemsIndexed(
                                items = chain
                            ) { index, equip ->
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (index > 0) ChainArrow()
                                    when (equip) {
                                        is SelectedEquipment.Amp ->
                                            ChainGearNode(
                                                "${equip.item.brand} ${equip.item.model}",
                                                equip.item.imageUrl,
                                                R.drawable.amp_mock
                                            ) { onEquipmentClick(equip.item.id, EquipmentType.AMP) }

                                        is SelectedEquipment.Cab -> {
                                            ChainGearNode(
                                                "${equip.item.brand} ${equip.item.model}",
                                                equip.item.imageUrl,
                                                R.drawable.cab_mock
                                            ) { onEquipmentClick(equip.item.id, EquipmentType.CAB) }
                                        }

                                        is SelectedEquipment.Guitar -> {
                                            ChainGearNode(
                                                "${equip.item.brand} ${equip.item.model}",
                                                equip.item.imageUrl,
                                                R.drawable.guitar_mock
                                            ) {
                                                onEquipmentClick(
                                                    equip.item.id,
                                                    EquipmentType.GUITAR
                                                )
                                            }
                                        }

                                        is SelectedEquipment.Pedal -> {
                                            ChainGearNode(
                                                "${equip.item.brand} ${equip.item.model}",
                                                equip.item.imageUrl,
                                                R.drawable.pedal_mock
                                            ) { setupDetailViewModel.onSelectPedal(equip) }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            if (setup.ampConfig != null)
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
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TextWithTrailingIcon(Icons.Rounded.Tune, "Настройки усилителя")
                        AmpReadOnlyBarRow("Gain", setup.ampConfig.gain?.toFloat() ?: 0.0f)
                        AmpReadOnlyBarRow("Bass", setup.ampConfig.bass?.toFloat() ?: 0.0f)
                        AmpReadOnlyBarRow("Mid", setup.ampConfig.mid?.toFloat() ?: 0.0f)
                        AmpReadOnlyBarRow("High", setup.ampConfig.high?.toFloat() ?: 0.0f)
                        AmpReadOnlyBarRow("Volume", setup.ampConfig.volume?.toFloat() ?: 0.0f)
                    }
                }
            if (!setup.ampConfig?.description.isNullOrBlank())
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
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TextWithTrailingIcon(Icons.Rounded.Description, "Заметки по усилителю")
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow.copy(0.7f),
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(0.3f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                setup.ampConfig.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
            if (!setup.description.isNullOrBlank())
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
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextWithTrailingIcon(Icons.AutoMirrored.Rounded.Notes, "Описание пресета")
                        Text(
                            setup.description, style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
        }
        selectedPedal?.let {
            PedalConfigSheet(
                "${it.item.brand} ${it.item.model}",
                it.config
            ) { setupDetailViewModel.onSelectPedal(null) }
        }
    }
}

@Composable
private fun TextWithTrailingIcon(icon: ImageVector, text: String) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            icon, null,
            tint = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text, style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun ChainGearNode(
    title: String,
    imageUrl: String?,
    mockImage: Int,
    onClick: () -> Unit,
) {
    Column(
        Modifier
            .width(56.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        val imageModifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .border(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant.copy(0.4f),
                shape = RoundedCornerShape(12.dp)
            )
        if (imageUrl != null) {
            AsyncImage(
                imageUrl, null,
                contentScale = ContentScale.Crop,
                modifier = imageModifier
            )
        } else {
            Image(
                painterResource(mockImage), null,
                contentScale = ContentScale.Crop,
                modifier = imageModifier
            )
        }
        Text(
            title, style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ChainArrow() {
    Icon(
        Icons.AutoMirrored.Rounded.ArrowForward, null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .padding(top = 16.dp)
            .size(16.dp)
    )
}

@Composable
private fun AmpReadOnlyBarRow(
    label: String,
    value: Float,
) {
    val fraction = (value / 12f).coerceIn(0f, 1f)
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val activeColor = MaterialTheme.colorScheme.primaryContainer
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
        Canvas(
            Modifier
                .weight(1f)
                .height(14.dp)
        ) {
            val trackHeight = 6.dp.toPx()
            val radius = trackHeight / 2f
            val centerY = size.height / 2f
            val thumbRadius = 7.dp.toPx()
            val activeWidth = size.width * fraction
            drawRoundRect(
                color = trackColor,
                topLeft = Offset(0f, centerY - radius),
                size = Size(size.width, trackHeight),
                cornerRadius = CornerRadius(radius, radius)
            )
            drawRoundRect(
                color = activeColor,
                topLeft = Offset(0f, centerY - radius),
                size = Size(activeWidth, trackHeight),
                cornerRadius = CornerRadius(radius, radius)
            )
            drawCircle(
                color = activeColor,
                radius = thumbRadius,
                center = Offset(
                    x = activeWidth.coerceIn(thumbRadius, size.width - thumbRadius),
                    y = centerY
                )
            )
        }
        Text(
            String.format(Locale.US, "%.1f", value),
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            modifier = Modifier.width(36.dp)
        )
    }
}