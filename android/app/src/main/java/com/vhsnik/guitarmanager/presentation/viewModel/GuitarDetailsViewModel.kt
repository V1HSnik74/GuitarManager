package com.vhsnik.guitarmanager.presentation.viewModel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vhsnik.guitarmanager.data.network.NetworkResult
import com.vhsnik.guitarmanager.data.network.model.GuitarResponseDto
import com.vhsnik.guitarmanager.data.network.model.SetupResponseDto
import com.vhsnik.guitarmanager.data.repository.GuitarRepository
import com.vhsnik.guitarmanager.data.repository.SetupRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class GuitarDetailsUiState(
    val guitar: GuitarResponseDto? = null,
    val linkedSetups: List<SetupResponseDto> = emptyList(),
    val isScreenLoading: Boolean = true
)

@HiltViewModel
class GuitarDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    guitarRepository: GuitarRepository,
    setupRepository: SetupRepository
) : ViewModel() {
    private val guitarId: Long = checkNotNull(savedStateHandle["id"])
    private val _errorEvents = MutableSharedFlow<String>()
    val errorEvents = _errorEvents.asSharedFlow()
    val uiState: StateFlow<GuitarDetailsUiState> = combine(
        guitarRepository.getGuitarById(guitarId),
        setupRepository.getAllSetupsUser()
    ) { guitarResult, setupsResult ->
        val isLoading =
            guitarResult is NetworkResult.Loading || setupsResult is NetworkResult.Loading
        val error = (guitarResult as? NetworkResult.Error)?.message
            ?: (setupsResult as? NetworkResult.Error)?.message
        error?.let { _errorEvents.emit(it) }
        val guitar = if (guitarResult is NetworkResult.Success) guitarResult.data else null
        val setups = if (setupsResult is NetworkResult.Success) setupsResult.data else emptyList()
        val linkedSetups = setups.filter { it.guitar?.id == guitarId }
        GuitarDetailsUiState(
            guitar = guitar,
            linkedSetups = linkedSetups,
            isScreenLoading = isLoading
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        GuitarDetailsUiState()
    )
}