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
import com.vhsnik.guitarmanager.data.network.model.AmpTypesDto
import com.vhsnik.guitarmanager.presentation.components.EquipmentDetailsTemplate
import com.vhsnik.guitarmanager.presentation.components.SingleSpecCard
import com.vhsnik.guitarmanager.presentation.viewModel.AmpDetailsViewModel


private fun AmpTypesDto.toRussianString(): String = when (this) {
    AmpTypesDto.HEAD -> "Голова"
    AmpTypesDto.COMBO -> "Комбо"
}

@Composable
fun AmpDetailsScreen(
    onSetupClick: (Long) -> Unit,
    ampDetailsViewModel: AmpDetailsViewModel = hiltViewModel()
) {
    val ampDetailsUiState by ampDetailsViewModel.uiState.collectAsStateWithLifecycle()
    val amp = ampDetailsUiState.amp
    if (ampDetailsUiState.isLoading) {
        Box(
            Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primaryContainer
            )
        }
    } else if (amp != null) {
        EquipmentDetailsTemplate(
            amp.imageUrl, R.drawable.amp_mock,
            amp.brand, amp.model, amp.description,
            ampDetailsUiState.linkedSetups, onSetupClick
        ) {
            SingleSpecCard("Тип усилителя", amp.ampType.toRussianString())
        }
    }
}