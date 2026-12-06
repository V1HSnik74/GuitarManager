package com.vhsnik.guitarmanager.presentation.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vhsnik.guitarmanager.data.network.NetworkResult
import com.vhsnik.guitarmanager.data.network.model.SetupResponseDto
import com.vhsnik.guitarmanager.data.repository.SetupRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class SetupsUiState(
    val isLoading: Boolean = true,
    val setupsList: List<SetupResponseDto> = emptyList(),
)

@HiltViewModel
class SetupsViewModel @Inject constructor(
    setupRepository: SetupRepository
) : ViewModel() {

    private val _errorEvents = MutableSharedFlow<String>()
    val errorEvents: SharedFlow<String> = _errorEvents.asSharedFlow()
    val setupsUiState: StateFlow<SetupsUiState> = setupRepository.getAllSetupsUser()
        .onEach {
            if (it is NetworkResult.Error)
                _errorEvents.emit(it.message ?: "Ошибка загрузки пресетов")
        }
        .map {
            when (it) {
                is NetworkResult.Loading -> SetupsUiState(isLoading = true)
                is NetworkResult.Success -> SetupsUiState(
                    isLoading = false,
                    setupsList = it.data
                )

                is NetworkResult.Error -> SetupsUiState(
                    isLoading = false,
                    setupsList = emptyList()
                )
            }
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            SetupsUiState()
        )
}