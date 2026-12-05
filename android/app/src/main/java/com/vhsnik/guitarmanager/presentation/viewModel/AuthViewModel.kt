package com.vhsnik.guitarmanager.presentation.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vhsnik.guitarmanager.data.network.NetworkResult
import com.vhsnik.guitarmanager.data.network.model.AuthResponseDto
import com.vhsnik.guitarmanager.data.network.model.LoginRequestDto
import com.vhsnik.guitarmanager.data.network.model.RegisterRequestDto
import com.vhsnik.guitarmanager.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data class Success(val data: AuthResponseDto) : AuthUiState
    data class Error(val message: String) : AuthUiState
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _authUiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val authUiState: StateFlow<AuthUiState> = _authUiState.asStateFlow()

    fun register(username: String, email: String, password: String) {
        viewModelScope.launch {
            val request = RegisterRequestDto(username, email, password)
            authRepository.register(request).collect {
                when (it) {
                    is NetworkResult.Loading -> _authUiState.value = AuthUiState.Loading
                    is NetworkResult.Success -> _authUiState.value = AuthUiState.Success(it.data)
                    is NetworkResult.Error -> _authUiState.value = AuthUiState.Error(
                        it.message ?: "Ошибка регистрации"
                    )
                }
            }
        }
    }

    fun login(login: String, password: String) {
        viewModelScope.launch {
            val request = LoginRequestDto(login, password)
            authRepository.login(request).collect {
                when (it) {
                    is NetworkResult.Loading -> _authUiState.value = AuthUiState.Loading
                    is NetworkResult.Success -> _authUiState.value = AuthUiState.Success(it.data)
                    is NetworkResult.Error -> _authUiState.value = AuthUiState.Error(
                        it.message ?: "Ошибка входа"
                    )
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            _authUiState.value = AuthUiState.Loading
            authRepository.logout()
            _authUiState.value = AuthUiState.Idle
        }
    }

    fun resetState() {
        _authUiState.value = AuthUiState.Idle
    }
}