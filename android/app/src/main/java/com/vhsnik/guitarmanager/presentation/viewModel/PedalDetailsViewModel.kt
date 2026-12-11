package com.vhsnik.guitarmanager.presentation.viewModel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vhsnik.guitarmanager.data.network.NetworkResult
import com.vhsnik.guitarmanager.data.network.model.PedalResponseDto
import com.vhsnik.guitarmanager.data.network.model.SetupResponseDto
import com.vhsnik.guitarmanager.data.repository.PedalRepository
import com.vhsnik.guitarmanager.data.repository.SetupRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class PedalDetailsUiState(
    val pedal: PedalResponseDto? = null,
    val linkedSetups: List<SetupResponseDto> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class PedalDetailsViewModel @Inject constructor(
    pedalRepository: PedalRepository,
    setupRepository: SetupRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val pedalId: Long = checkNotNull(savedStateHandle["id"])
    private val _errorEvents = MutableSharedFlow<String>()
    val errorEvents = _errorEvents.asSharedFlow()
    val uiState: StateFlow<PedalDetailsUiState> = combine(
        pedalRepository.getPedalById(pedalId),
        setupRepository.getAllSetupsUser()
    ) { pedal, setups ->
        val isLoading = pedal is NetworkResult.Loading || setups is NetworkResult.Loading
        val error =
            (pedal as? NetworkResult.Error)?.message ?: (setups as? NetworkResult.Error)?.message
        error?.let { _errorEvents.emit(it) }
        val pedal = if (pedal is NetworkResult.Success) pedal.data else null
        val setups = if (setups is NetworkResult.Success) setups.data else emptyList()
        val linkedSetups = setups.filter {
            it.pedalboard.orEmpty().any { slot ->
                slot.pedal.id == pedalId
            }
        }
        PedalDetailsUiState(pedal, linkedSetups, isLoading)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        PedalDetailsUiState()
    )
}