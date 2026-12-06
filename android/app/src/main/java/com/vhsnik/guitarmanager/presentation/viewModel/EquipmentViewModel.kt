package com.vhsnik.guitarmanager.presentation.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vhsnik.guitarmanager.data.network.NetworkResult
import com.vhsnik.guitarmanager.data.network.model.AmpResponseDto
import com.vhsnik.guitarmanager.data.network.model.CabResponseDto
import com.vhsnik.guitarmanager.data.network.model.GuitarResponseDto
import com.vhsnik.guitarmanager.data.network.model.PedalResponseDto
import com.vhsnik.guitarmanager.data.repository.AmpRepository
import com.vhsnik.guitarmanager.data.repository.CabRepository
import com.vhsnik.guitarmanager.data.repository.GuitarRepository
import com.vhsnik.guitarmanager.data.repository.PedalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class EquipmentUiState(
    val isLoading: Boolean = true,
    val guitars: List<GuitarResponseDto> = emptyList(),
    val amps: List<AmpResponseDto> = emptyList(),
    val pedals: List<PedalResponseDto> = emptyList(),
    val cabs: List<CabResponseDto> = emptyList(),
    val allEquipment: List<Any> = emptyList()
)

@HiltViewModel
class EquipmentViewModel @Inject constructor(
    guitarRepository: GuitarRepository,
    ampRepository: AmpRepository,
    pedalRepository: PedalRepository,
    cabRepository: CabRepository
) : ViewModel() {
    private val _errorEvents = MutableSharedFlow<String>()
    val errorEvents: SharedFlow<String> = _errorEvents.asSharedFlow()
    val equipmentUiState: StateFlow<EquipmentUiState> = combine(
        guitarRepository.getAllGuitarsUser(),
        ampRepository.getAllAmpsUser(),
        pedalRepository.getAllPedalsUser(),
        cabRepository.getAllCabsUser()
    ) { guitars, amps, pedals, cabs ->
        val isLoading = guitars is NetworkResult.Loading ||
                amps is NetworkResult.Loading ||
                pedals is NetworkResult.Loading ||
                cabs is NetworkResult.Loading
        val allGuitars = if (guitars is NetworkResult.Success) guitars.data else emptyList()
        val allAmps = if (amps is NetworkResult.Success) amps.data else emptyList()
        val allPedals = if (pedals is NetworkResult.Success) pedals.data else emptyList()
        val allCabs = if (cabs is NetworkResult.Success) cabs.data else emptyList()
        val error = (guitars as? NetworkResult.Error)?.message
            ?: (amps as? NetworkResult.Error)?.message
            ?: (cabs as? NetworkResult.Error)?.message
            ?: (pedals as? NetworkResult.Error)?.message
        error?.let { _errorEvents.emit(error) }
        EquipmentUiState(
            isLoading, allGuitars, allAmps, allPedals, allCabs,
            allGuitars + allAmps + allPedals + allCabs
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        EquipmentUiState()
    )

}