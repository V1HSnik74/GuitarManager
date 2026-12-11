package com.vhsnik.guitarmanager.presentation.screen.detailsScreens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vhsnik.guitarmanager.R
import com.vhsnik.guitarmanager.presentation.components.EquipmentDetailsTemplate
import com.vhsnik.guitarmanager.presentation.components.SingleSpecCard
import com.vhsnik.guitarmanager.presentation.viewModel.CabDetailsViewModel

@Composable
fun CabDetailsScreen(
    onClickSetup: (Long) -> Unit,
    cabDetailsViewModel: CabDetailsViewModel = hiltViewModel()
) {
    val cabDetailsUiState by cabDetailsViewModel.uiState.collectAsStateWithLifecycle()
    val cab = cabDetailsUiState.cab
    if (cabDetailsUiState.isLoading) {
        Box(
            Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primaryContainer
            )
        }
    } else if (cab != null) {
        EquipmentDetailsTemplate(
            cab.imageUrl, R.drawable.cab_mock,
            cab.brand, cab.model, cab.description,
            cabDetailsUiState.linkedSetups,
            onClickSetup
        ) {
            if (cab.speakers.isNotBlank())
                SingleSpecCard("Динамики", cab.speakers)
        }
    }
}