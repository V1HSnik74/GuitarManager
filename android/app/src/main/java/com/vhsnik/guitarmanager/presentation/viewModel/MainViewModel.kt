package com.vhsnik.guitarmanager.presentation.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vhsnik.guitarmanager.data.network.model.UserProfileResponseDto
import com.vhsnik.guitarmanager.data.repository.AuthRepository
import com.vhsnik.guitarmanager.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    authRepository: AuthRepository,
    private val userRepository: UserRepository
) : ViewModel() {
    val isUserAuthorized: StateFlow<Boolean?> = authRepository.isUserLoggedInFlow
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            null
        )
    val currentUser: StateFlow<UserProfileResponseDto?> = userRepository.currentUser

    init {
        viewModelScope.launch {
            isUserAuthorized.collectLatest {
                when (it) {
                    true -> userRepository.getMe().collect {}
                    false -> userRepository.clearCache()
                    null -> Unit
                }
            }
        }
    }
}