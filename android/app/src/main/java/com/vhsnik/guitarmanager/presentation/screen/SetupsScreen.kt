package com.vhsnik.guitarmanager.presentation.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vhsnik.guitarmanager.R
import com.vhsnik.guitarmanager.presentation.components.BigButtonGreen
import com.vhsnik.guitarmanager.presentation.components.DeleteDialog
import com.vhsnik.guitarmanager.presentation.components.EquipmentSetupCard
import com.vhsnik.guitarmanager.presentation.components.NoContentCard
import com.vhsnik.guitarmanager.presentation.components.TextFieldAuthorization
import com.vhsnik.guitarmanager.presentation.viewModel.SearchState
import com.vhsnik.guitarmanager.presentation.viewModel.SetupsViewModel

@Composable
fun SetupsScreen(
    isSearchBarVisible: Boolean,
    onSetupClick: (Long) -> Unit,
    onAddSetupClick: () -> Unit,
    onEditSetupClick: (Long) -> Unit,
    onAiGenerateClick: () -> Unit,
    setupsViewModel: SetupsViewModel = hiltViewModel()
) {
    val setupsUiState by setupsViewModel.setupsUiState.collectAsStateWithLifecycle()
    val searchQuery by setupsViewModel.searchQuery.collectAsStateWithLifecycle()
    val searchState by setupsViewModel.searchResults.collectAsStateWithLifecycle()
    val displaySetups = when (val state = searchState) {
        is SearchState.Idle -> setupsUiState.setupsList
        is SearchState.Results -> state.items
        is SearchState.Searching -> emptyList()
    }
    var isDeleteOpened by remember { mutableStateOf(false) }
    var idToDelete by remember { mutableStateOf<Long?>(null) }
    LaunchedEffect(isSearchBarVisible) {
        if (!isSearchBarVisible) setupsViewModel.onSearchQueryChange("")
    }
    LaunchedEffect(Unit) {
        setupsViewModel.errorEvents.collect {
            if (it.success) {
                isDeleteOpened = false
                idToDelete = null
            }
        }
    }
    LifecycleResumeEffect(Unit) {
        setupsViewModel.loadSetups()
        onPauseOrDispose { }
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
                    "Поиск пресетов...",
                    icon = Icons.Outlined.Search,
                    value = searchQuery
                ) { setupsViewModel.onSearchQueryChange(it) }
            }
            when {
                setupsUiState.isLoading || searchState is SearchState.Searching -> {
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

                displaySetups.isNotEmpty() -> {
                    LazyColumn(
                        Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        items(displaySetups, key = { it.id }) {
                            val subtitle = listOfNotNull(
                                it.guitar?.let { g -> "${g.brand} ${g.model}" },
                                it.amp?.let { a -> "${a.brand} ${a.model}" }
                            ).joinToString("•").ifBlank { "Гитара и усилитель не указаны" }
                            EquipmentSetupCard(
                                it.imageUrl, { onSetupClick(it.id) },
                                { onEditSetupClick(it.id) },
                                {
                                    idToDelete = it.id
                                    isDeleteOpened = true
                                },
                                it.name,
                                subtitle,
                                R.drawable.setup_mock,
                                hasExpandedMenu = true,
                                hasArrowIcon = false
                            )
                        }
                    }
                }

                else -> {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        if (searchState is SearchState.Results) {
                            NoContentCard(
                                "Ничего не найдено",
                                "По запросу \"${searchQuery.trim()}\" пресеты не найдены",
                                Icons.Outlined.SearchOff
                            )
                        } else
                            NoContentCard(
                                "Пресетов пока нет",
                                "Объединяйте инструменты, цепь педалей и " +
                                        "настройки усилителя в готовые звуковые пресеты",
                                Icons.Outlined.Layers
                            )
                    }
                }
            }
            BigButtonGreen(
                "Добавить пресет", { onAddSetupClick() },
                Icons.Outlined.Add, true
            )
            OutlinedButton(
                onClick = onAiGenerateClick,
                shape = CircleShape,
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(
                    Icons.Outlined.AutoAwesome,
                    null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "Сгенерировать пресет",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
    if (isDeleteOpened) {
        DeleteDialog(
            {
                isDeleteOpened = false
                idToDelete = null
            },
            setupsUiState.isDeletingLoading
        ) {
            idToDelete?.let { setupsViewModel.deleteSetup(it) }
        }
    }
}