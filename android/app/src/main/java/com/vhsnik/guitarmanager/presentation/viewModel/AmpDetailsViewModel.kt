package com.vhsnik.guitarmanager.presentation.viewModel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vhsnik.guitarmanager.data.network.NetworkResult
import com.vhsnik.guitarmanager.data.network.model.AmpResponseDto
import com.vhsnik.guitarmanager.data.network.model.SetupResponseDto
import com.vhsnik.guitarmanager.data.repository.AmpRepository
import com.vhsnik.guitarmanager.data.repository.SetupRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class AmpDetailsUiState(
    val amp: AmpResponseDto? = null,
    val linkedSetups: List<SetupResponseDto> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class AmpDetailsViewModel @Inject constructor(
    ampRepository: AmpRepository,
    setupRepository: SetupRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val ampId: Long = checkNotNull(savedStateHandle["id"])
    private val _errorEvents = MutableSharedFlow<String>()
    val errorEvents = _errorEvents.asSharedFlow()
    val uiState: StateFlow<AmpDetailsUiState> = combine(
        ampRepository.getAmpById(ampId),
        setupRepository.getAllSetupsUser()
    ) { amp, setups ->
        val isLoading = amp is NetworkResult.Loading || setups is NetworkResult.Loading
        val error =
            (amp as? NetworkResult.Error)?.message ?: (setups as? NetworkResult.Error)?.message
        error?.let { _errorEvents.emit(it) }
        val amp = if (amp is NetworkResult.Success) amp.data else null
        val setups = if (setups is NetworkResult.Success) setups.data else emptyList()
        val linkedSetups = setups.filter { it.amp?.id == ampId }
        AmpDetailsUiState(
            amp, linkedSetups, isLoading
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        AmpDetailsUiState()
    )
}