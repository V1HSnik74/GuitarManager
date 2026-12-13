package com.vhsnik.guitarmanager.presentation.viewModel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vhsnik.guitarmanager.data.local.RecentlyOpenedSetupsDataStore
import com.vhsnik.guitarmanager.data.network.NetworkResult
import com.vhsnik.guitarmanager.data.network.model.ChainZoneDto
import com.vhsnik.guitarmanager.data.network.model.SetupResponseDto
import com.vhsnik.guitarmanager.data.repository.SetupRepository
import com.vhsnik.guitarmanager.presentation.components.SelectedEquipment
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SetupDetailsUiState(
    val isLoading: Boolean = true,
    val setup: SetupResponseDto? = null,
    val selectedPedal: SelectedEquipment.Pedal? = null,
    val chain: List<SelectedEquipment> = emptyList()
)

@HiltViewModel
class SetupDetailViewModel @Inject constructor(
    private val setupRepository: SetupRepository,
    savedStateHandle: SavedStateHandle,
    recentlyOpenedSetupsDataStore: RecentlyOpenedSetupsDataStore
) : ViewModel() {
    private val _events = MutableSharedFlow<String>()
    val events = _events.asSharedFlow()
    val id: Long = checkNotNull(savedStateHandle["id"])
    private val _uiState = MutableStateFlow(SetupDetailsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            setupRepository.getSetupById(id).collect {
                val isLoading = it is NetworkResult.Loading
                val error = (it as? NetworkResult.Error)?.message
                error?.let { _events.emit(error) }
                val setup = (it as? NetworkResult.Success)?.data
                if (setup != null)
                    recentlyOpenedSetupsDataStore.rememberSetupOpened(id)
                _uiState.value = SetupDetailsUiState(
                    isLoading, setup,
                    chain = setup?.let(::buildChain) ?: emptyList()
                )
            }
        }
    }

    fun onSelectPedal(pedal: SelectedEquipment.Pedal?) {
        _uiState.update { it.copy(selectedPedal = pedal) }
    }

    private fun buildChain(setup: SetupResponseDto): List<SelectedEquipment> = buildList {
        val sortedPedals = setup.pedalboard?.sortedBy { it.orderIndex }.orEmpty()
        setup.guitar?.let { add(SelectedEquipment.Guitar(it)) }
        sortedPedals.filter { it.chainZone == ChainZoneDto.PRE_AMP }
            .forEach { add(SelectedEquipment.Pedal(it.pedal, it.config.orEmpty())) }
        setup.amp?.let { add(SelectedEquipment.Amp(it)) }
        sortedPedals.filter { it.chainZone == ChainZoneDto.FX_LOOP }
            .forEach { add(SelectedEquipment.Pedal(it.pedal, it.config.orEmpty())) }
        setup.cab?.let { add(SelectedEquipment.Cab(it)) }
    }
}