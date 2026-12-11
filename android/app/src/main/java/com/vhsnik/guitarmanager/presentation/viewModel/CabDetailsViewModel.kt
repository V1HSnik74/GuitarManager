package com.vhsnik.guitarmanager.presentation.viewModel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vhsnik.guitarmanager.data.network.NetworkResult
import com.vhsnik.guitarmanager.data.network.model.CabResponseDto
import com.vhsnik.guitarmanager.data.network.model.SetupResponseDto
import com.vhsnik.guitarmanager.data.repository.CabRepository
import com.vhsnik.guitarmanager.data.repository.SetupRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class CabDetailsUiState(
    val cab: CabResponseDto? = null,
    val linkedSetups: List<SetupResponseDto> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class CabDetailsViewModel @Inject constructor(
    cabRepository: CabRepository,
    setupRepository: SetupRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val cabId: Long = checkNotNull(savedStateHandle["id"])
    private val _errorEvents = MutableSharedFlow<String>()
    val errorEvents = _errorEvents.asSharedFlow()
    val uiState: StateFlow<CabDetailsUiState> = combine(
        cabRepository.getCabById(cabId),
        setupRepository.getAllSetupsUser()
    ) { cab, setups ->
        val isLoading = cab is NetworkResult.Loading || setups is NetworkResult.Loading
        val error =
            (cab as? NetworkResult.Error)?.message ?: (setups as? NetworkResult.Error)?.message
        error?.let { _errorEvents.emit(it) }
        val cab = if (cab is NetworkResult.Success) cab.data else null
        val setups = if (setups is NetworkResult.Success) setups.data else emptyList()
        val linkedSetups = setups.filter { it.cab?.id == cabId }
        CabDetailsUiState(cab, linkedSetups, isLoading)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        CabDetailsUiState()
    )
}