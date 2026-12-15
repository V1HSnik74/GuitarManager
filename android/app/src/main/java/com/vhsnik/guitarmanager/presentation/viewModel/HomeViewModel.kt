package com.vhsnik.guitarmanager.presentation.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vhsnik.guitarmanager.data.local.RecentlyOpenedSetupsDataStore
import com.vhsnik.guitarmanager.data.network.NetworkResult
import com.vhsnik.guitarmanager.data.network.model.SetupResponseDto
import com.vhsnik.guitarmanager.data.repository.AmpRepository
import com.vhsnik.guitarmanager.data.repository.CabRepository
import com.vhsnik.guitarmanager.data.repository.GuitarRepository
import com.vhsnik.guitarmanager.data.repository.PedalRepository
import com.vhsnik.guitarmanager.data.repository.SetupRepository
import com.vhsnik.guitarmanager.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class HomeUiState(
    val recentSetups: List<SetupResponseDto> = emptyList(),
    val guitarsCount: Int = 0,
    val ampsCount: Int = 0,
    val cabsCount: Int = 0,
    val pedalsCount: Int = 0,
    val isLoading: Boolean = true,
    val username: String = ""
)

private data class EquipmentCounts(
    val guitarsCount: Int = 0,
    val ampsCount: Int = 0,
    val cabsCount: Int = 0,
    val pedalsCount: Int = 0,
    val isLoading: Boolean = true
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    guitarRepository: GuitarRepository,
    ampRepository: AmpRepository,
    cabRepository: CabRepository,
    pedalRepository: PedalRepository,
    setupRepository: SetupRepository,
    userRepository: UserRepository,
    recentlyOpenedSetupsDataStore: RecentlyOpenedSetupsDataStore
) : ViewModel() {

    private val _errorEvents = MutableSharedFlow<String>()
    val errorEvents: SharedFlow<String> = _errorEvents.asSharedFlow()
    private val equipmentFlow = combine(
        guitarRepository.getAllGuitarsUser(),
        ampRepository.getAllAmpsUser(),
        cabRepository.getAllCabsUser(),
        pedalRepository.getAllPedalsUser()
    ) { guitars, amps, cabs, pedals->
        val isLoading = guitars is NetworkResult.Loading ||
                amps is NetworkResult.Loading ||
                cabs is NetworkResult.Loading ||
                pedals is NetworkResult.Loading
        val guitarsCount = if (guitars is NetworkResult.Success) guitars.data.size else 0
        val ampsCount = if (amps is NetworkResult.Success) amps.data.size else 0
        val cabsCount = if (cabs is NetworkResult.Success) cabs.data.size else 0
        val pedalsCount = if (pedals is NetworkResult.Success) pedals.data.size else 0
        val error = (guitars as? NetworkResult.Error)?.message
            ?: (amps as? NetworkResult.Error)?.message
            ?: (cabs as? NetworkResult.Error)?.message
            ?: (pedals as? NetworkResult.Error)?.message
        if (error != null) _errorEvents.emit(error)
        EquipmentCounts(guitarsCount, ampsCount, cabsCount, pedalsCount, isLoading)
    }
    val homeUiState: StateFlow<HomeUiState> = combine(
        setupRepository.getAllSetupsUser(),
        equipmentFlow,
        recentlyOpenedSetupsDataStore.recentSetupIdsFlow,
        userRepository.currentUser
    ) { setups, equipment, recentSetupsIds, user ->
        val username = user?.username.orEmpty()
        val isLoading = equipment.isLoading || setups is NetworkResult.Loading
        val allSetups = if (setups is NetworkResult.Success) setups.data else emptyList()
        val recentSetups = if (recentSetupsIds.isNotEmpty()) {
            allSetups.filter { recentSetupsIds.contains(it.id) }
                .sortedBy { recentSetupsIds.indexOf(it.id) }
                .take(3)
        } else allSetups.take(3)
        if (setups is NetworkResult.Error) {
            setups.message?.let {_errorEvents.emit(it)}
        }
        HomeUiState(
            recentSetups,
            equipment.guitarsCount,
            equipment.ampsCount,
            equipment.cabsCount,
            equipment.pedalsCount,
            isLoading,
            username
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        HomeUiState()
    )
}