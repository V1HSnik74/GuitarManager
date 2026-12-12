package com.vhsnik.guitarmanager.presentation.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vhsnik.guitarmanager.R
import com.vhsnik.guitarmanager.presentation.components.BigButtonGreen
import com.vhsnik.guitarmanager.presentation.components.EquipmentSetupCard
import com.vhsnik.guitarmanager.presentation.components.NoContentCard
import com.vhsnik.guitarmanager.presentation.components.TextFieldAuthorization
import com.vhsnik.guitarmanager.presentation.viewModel.SetupsViewModel

@Composable
fun SetupsScreen(
    isSearchBarVisible: Boolean,
    onSetupClick: () -> Unit,
    onAddSetupClick: () -> Unit,
    onEditSetupClick: (Long) -> Unit,
    setupsViewModel: SetupsViewModel = hiltViewModel()
) {
    val setupsUiState by setupsViewModel.setupsUiState.collectAsStateWithLifecycle()
    var searchQuery by remember { mutableStateOf("") }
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
            Column(
                Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "Пресеты", style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    "Ваши сохраненные пресеты",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            AnimatedVisibility(isSearchBarVisible) {
                TextFieldAuthorization(
                    "Поиск пресетов, гитар...",
                    icon = Icons.Outlined.Search,
                    value = searchQuery
                ) { searchQuery = it }
            }
            if (setupsUiState.isLoading) {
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
            if (setupsUiState.setupsList.isNotEmpty()) {
                LazyColumn(
                    Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    items(setupsUiState.setupsList, key = { it.id }) {
                        EquipmentSetupCard(
                            it.imageUrl, onSetupClick,
                            { onEditSetupClick(it.id) }, {}, it.name,
                            "${it.guitar?.brand} ${it.guitar?.model}•" +
                                    "${it.amp?.brand} ${it.amp?.model}",
                            R.drawable.setup_mock
                        )
                    }
                }
            }
            if (!setupsUiState.isLoading && setupsUiState.setupsList.isEmpty()) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    NoContentCard(
                        "Пресетов пока нет",
                        "Объединяйте инструменты, цепь педалей и " +
                                "настройки усилителя в готовые звуковые пресеты",
                        Icons.Outlined.Layers
                    )
                }
            }
            BigButtonGreen(
                "Добавить пресет", { onAddSetupClick() },
                Icons.Outlined.Add, true
            )
        }
    }
}