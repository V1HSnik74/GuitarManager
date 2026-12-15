package com.vhsnik.guitarmanager.presentation.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vhsnik.guitarmanager.data.network.NetworkResult
import com.vhsnik.guitarmanager.data.network.model.UserProfileResponseDto
import com.vhsnik.guitarmanager.data.repository.AuthRepository
import com.vhsnik.guitarmanager.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val user: UserProfileResponseDto? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _isLoading = MutableStateFlow(false)
    private val _isSaving = MutableStateFlow(false)
    private val _events = MutableSharedFlow<UiEvents>()
    val events: SharedFlow<UiEvents> = _events.asSharedFlow()
    val uiState: StateFlow<ProfileUiState> = combine(
        userRepository.currentUser, _isSaving, _isLoading
    ) { user, isSaving, isLoading ->
        ProfileUiState(user, isLoading && user == null, isSaving)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        ProfileUiState(user = userRepository.currentUser.value)
    )

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            userRepository.getMe().collect {
                when (it) {
                    is NetworkResult.Loading -> _isLoading.value = true
                    is NetworkResult.Error -> {
                        _isLoading.value = false
                        _events.emit(
                            UiEvents(
                                it.message ?: "Не удалось загрузить профиль пользователя"
                            )
                        )
                    }

                    is NetworkResult.Success -> _isLoading.value = false
                }
            }
        }
    }

    fun updateUsername(newUsername: String) {
        val current = userRepository.currentUser.value ?: return
        updateProfile(newUsername, current.email)
    }

    fun updateEmail(newEmail: String) {
        val current = userRepository.currentUser.value ?: return
        updateProfile(current.username, newEmail)
    }

    private fun updateProfile(username: String, email: String) {
        viewModelScope.launch {
            _isSaving.value = true
            when (val result = userRepository.updateProfile(username, email)) {
                is NetworkResult.Error -> _events.emit(
                    UiEvents(
                        result.message ?: "Ошибка обновления профиля", false
                    )
                )

                is NetworkResult.Success -> _events.emit(
                    UiEvents(success = true)
                )

                is NetworkResult.Loading -> Unit
            }
            _isSaving.value = false
        }
    }

    fun changePassword(currentPassword: String, newPassword: String) {
        viewModelScope.launch {
            _isSaving.value = true
            when (val result = userRepository.changePassword(currentPassword, newPassword)) {
                is NetworkResult.Success -> _events.emit(UiEvents(success = true))
                is NetworkResult.Error -> _events.emit(
                    UiEvents(
                        result.message ?: "Ошибка обновления пароля", false
                    )
                )
                is NetworkResult.Loading -> Unit
            }
            _isSaving.value = false
        }
    }

    fun logout() {
        viewModelScope.launch {
            _isSaving.value = true
            authRepository.logout()
            userRepository.clearCache()
            _isSaving.value = false
        }
    }
}

