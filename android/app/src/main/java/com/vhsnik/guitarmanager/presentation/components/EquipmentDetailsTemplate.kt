package com.vhsnik.guitarmanager.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.vhsnik.guitarmanager.R
import com.vhsnik.guitarmanager.data.network.model.SetupResponseDto

@Composable
fun EquipmentDetailsTemplate(
    imageUrl: String?, mockImage: Int, brand: String, model: String,
    description: String?,
    linkedSetups: List<SetupResponseDto>,
    onSetupClick: (Long) -> Unit,
    content: @Composable () -> Unit
) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            OutlinedCard(
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke
                    (1.dp, MaterialTheme.colorScheme.outlineVariant.copy(0.4f)),
                colors = CardDefaults.outlinedCardColors(
                    MaterialTheme.colorScheme.surfaceContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                AsyncImage(
                    imageUrl, null,
                    placeholder = painterResource(mockImage),
                    error = painterResource(mockImage),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(208.dp)
                )
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    brand, style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primaryContainer
                )
                Text(
                    model, style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        item { content() }
        if (!description.isNullOrBlank()) {
            item {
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
                        Text(
                            "Описание", style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            description, style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Пресеты", style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    getPresetsPlural(linkedSetups.size),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        items(linkedSetups, key = { it.id }) {
            val subtitle = listOfNotNull(
                it.guitar?.let { g -> "${g.brand} ${g.model}" },
                it.amp?.let { a -> "${a.brand} ${a.model}" }
            ).joinToString("•").ifBlank { "Гитара и усилитель не указаны" }
            EquipmentSetupCard(
                it.imageUrl, { onSetupClick(it.id) }, {}, {},
                it.name, subtitle, R.drawable.setup_mock,
                hasExpandedMenu = false
            )
        }
    }
}

@Composable
fun SingleSpecCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    OutlinedCard(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.outlinedCardColors(
            MaterialTheme.colorScheme.surfaceContainer.copy(0.85f)
        ),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(0.4f)
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                label, style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(end = 16.dp)
            )
            Text(
                value, style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

private fun getPresetsPlural(count: Int): String {
    val mod10 = count % 10
    val mod100 = count % 100
    return when {
        mod100 in 11..19 -> "$count пресетов"
        mod10 == 1 -> "$count пресет"
        mod10 in 2..4 -> "$count пресета"
        else -> "$count пресетов"
    }
}