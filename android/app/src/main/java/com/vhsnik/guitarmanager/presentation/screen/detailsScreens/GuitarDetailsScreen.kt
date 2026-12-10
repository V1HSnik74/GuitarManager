package com.vhsnik.guitarmanager.presentation.screen.detailsScreens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vhsnik.guitarmanager.R
import com.vhsnik.guitarmanager.data.network.model.GuitarResponseDto
import com.vhsnik.guitarmanager.presentation.components.EquipmentDetailsTemplate
import com.vhsnik.guitarmanager.presentation.viewModel.GuitarDetailsViewModel

@Composable
fun GuitarDetailsScreen(
    onSetupClick: (Long) -> Unit,
    guitarDetailsViewModel: GuitarDetailsViewModel = hiltViewModel()
) {
    val guitarDetailsUiState by guitarDetailsViewModel.uiState.collectAsStateWithLifecycle()
    val guitar = guitarDetailsUiState.guitar
    if (guitarDetailsUiState.isScreenLoading) {
        Box(
            Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primaryContainer
            )
        }
    } else if (guitar != null) {
        EquipmentDetailsTemplate(
            guitar.imageUrl,
            R.drawable.guitar_mock,
            guitar.brand,
            guitar.model,
            guitar.description,
            guitarDetailsUiState.linkedSetups,
            onSetupClick
        ) {
            GuitarInfo(guitar)
        }
    }
}

@Composable
private fun GuitarInfo(guitar: GuitarResponseDto) {
    OutlinedCard(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer.copy(0.8f)
        ),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(0.4f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(8.dp, 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GuitarSpecItem(
                "Тип",
                guitar.guitarType,
                Modifier.weight(1f)
            )
            VerticalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(0.4f)
            )
            GuitarSpecItem(
                "Струны",
                guitar.stringsCount.toString(),
                Modifier.weight(1f)
            )
            VerticalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(0.4f)
            )
            GuitarSpecItem(
                "Звукосниматели",
                guitar.pickupType,
                Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun GuitarSpecItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            label, style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            value, style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}