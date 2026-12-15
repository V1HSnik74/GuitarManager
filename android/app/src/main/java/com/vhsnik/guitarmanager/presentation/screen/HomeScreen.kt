package com.vhsnik.guitarmanager.presentation.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vhsnik.guitarmanager.R
import com.vhsnik.guitarmanager.presentation.components.*
import com.vhsnik.guitarmanager.presentation.utils.getGreetingByTimeOfDay
import com.vhsnik.guitarmanager.presentation.viewModel.HomeViewModel

@Composable
fun HomeScreen(
    onViewAllEquipClick: () -> Unit,
    onViewAllSetupsClicked: () -> Unit,
    onSetupClick: (Long) -> Unit,
    onAddSetupClick: () -> Unit,
    homeViewModel: HomeViewModel = hiltViewModel()
) {
    val homeUiState by homeViewModel.homeUiState.collectAsStateWithLifecycle()
    if (homeUiState.isLoading) {
        Box(
            Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) { CircularProgressIndicator(color = MaterialTheme.colorScheme.primaryContainer) }
        return
    }
    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            val greeting = if (homeUiState.username.isNotBlank()) {
                "${getGreetingByTimeOfDay()}, ${homeUiState.username}!"
            } else "${getGreetingByTimeOfDay()}!"
            Text(
                greeting,
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 12.dp)
            )
            YourEquipmentCard(
                homeUiState.guitarsCount,
                homeUiState.ampsCount,
                homeUiState.cabsCount,
                homeUiState.pedalsCount,
                onViewAllEquipClick
            )
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Недавние пресеты",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    ViewAllButton { onViewAllSetupsClicked() }
                }
                Column(
                    Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    homeUiState.recentSetups.forEach {
                        val subtitle = listOfNotNull(
                            it.guitar?.let { g -> "${g.brand} ${g.model}" },
                            it.amp?.let { a -> "${a.brand} ${a.model}" }
                        ).joinToString("•").ifBlank { "Гитара и усилитель не указаны" }
                        EquipmentSetupCard(
                            it.imageUrl,
                            { onSetupClick(it.id) },
                            {},
                            {},
                            it.name,
                            subtitle,
                            R.drawable.setup_mock,
                            hasExpandedMenu = false,
                            hasArrowIcon = true
                        )
                    }
                }
            }
        }
        BigButtonGreen(
            "Создать пресет", { onAddSetupClick() },
            Icons.Outlined.Add, true
        )
    }
}


@Composable
private fun YourEquipmentCard(
    guitarsCount: Int,
    ampsCount: Int,
    cabsCount: Int,
    pedalsCount: Int,
    onClickViewAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedCard(
        modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
                .copy(0.85f)
        ),
        border = BorderStroke(
            1.dp, MaterialTheme.colorScheme.outlineVariant
                .copy(0.5f)
        )
    ) {
        Column(
            Modifier.padding(16.dp, 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Ваше оборудование", style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                ViewAllButton(onClickViewAll)
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
            ) {
                EquipmentCountItem(
                    R.drawable.guitar,
                    guitarsCount,
                    "Гитары",
                    Modifier.weight(1f)
                )
                VerticalDividerYourEquip()
                EquipmentCountItem(
                    R.drawable.amp,
                    ampsCount,
                    "Усилители",
                    Modifier.weight(1f)
                )
                VerticalDividerYourEquip()
                EquipmentCountItem(
                    R.drawable.cab,
                    cabsCount,
                    "Кабинеты",
                    Modifier.weight(1f)
                )
                VerticalDividerYourEquip()
                EquipmentCountItem(
                    R.drawable.pedal,
                    pedalsCount,
                    "Педали",
                    Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun EquipmentCountItem(
    icon: Int,
    count: Int,
    label: String,
    modifier: Modifier
) {
    Column(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            painterResource(icon), null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(28.dp)
        )
        Text(
            count.toString(), style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            label, style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ViewAllButton(onClick: () -> Unit) {
    Row(
        Modifier
            .clip(RoundedCornerShape(4.dp))
            .clickable(onClick = onClick)
            .padding(4.dp, 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            "Посмотреть все", style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primaryContainer
        )
        Icon(
            Icons.AutoMirrored.Outlined.ArrowForward, null,
            tint = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun VerticalDividerYourEquip() {
    VerticalDivider(
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(0.4f)
    )
}