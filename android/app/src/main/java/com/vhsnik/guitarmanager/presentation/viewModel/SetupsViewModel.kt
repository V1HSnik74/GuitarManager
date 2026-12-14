package com.vhsnik.guitarmanager.presentation.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vhsnik.guitarmanager.data.local.RecentlyOpenedSetupsDataStore
import com.vhsnik.guitarmanager.data.network.NetworkResult
import com.vhsnik.guitarmanager.data.network.model.SetupResponseDto
import com.vhsnik.guitarmanager.data.repository.SetupRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.transformLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.collections.emptyList
import kotlin.time.Duration.Companion.milliseconds

data class SetupsUiState(
    val isLoading: Boolean = true,
    val setupsList: List<SetupResponseDto> = emptyList(),
    val isDeletingLoading: Boolean = false
)

@HiltViewModel
class SetupsViewModel @Inject constructor(
    private val setupRepository: SetupRepository,
    private val recentlyOpenedSetupsDataStore: RecentlyOpenedSetupsDataStore
) : ViewModel() {

    private val _errorEvents = MutableSharedFlow<UiEvents>()
    val errorEvents: SharedFlow<UiEvents> = _errorEvents.asSharedFlow()
    private val _setupsUiState = MutableStateFlow(SetupsUiState())
    val setupsUiState = _setupsUiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val searchResults: StateFlow<SearchState<SetupResponseDto>> = combine(
        setupsUiState.map { it.setupsList }.distinctUntilChanged(),
        searchQuery.map { it.trim() }.debounce(300.milliseconds).distinctUntilChanged()
    ) { setups, query ->
        setups to query
    }.transformLatest { (setups, query) ->
        if (query.isEmpty()) emit(SearchState.Idle)
        else {
            emit(SearchState.Searching(query))
            val found = setups.filter { it.name.contains(query, ignoreCase = true) }
            emit(SearchState.Results(found))
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        SearchState.Idle
    )

    fun loadSetups() {
        viewModelScope.launch {
            setupRepository.getAllSetupsUser().collect {
                val isLoading =
                    it is NetworkResult.Loading && _setupsUiState.value.setupsList.isEmpty()
                val error = (it as? NetworkResult.Error)?.message
                error?.let { e -> _errorEvents.emit(UiEvents(e, false)) }
                val setups = (it as? NetworkResult.Success)?.data ?: _setupsUiState.value.setupsList
                _setupsUiState.value = SetupsUiState(isLoading, setups)
            }
        }
    }

    fun deleteSetup(id: Long) {
        viewModelScope.launch {
            _setupsUiState.update { it.copy(isDeletingLoading = true) }
            val result = setupRepository.deleteSetup(id)
            _setupsUiState.update { it.copy(isDeletingLoading = false) }
            when (result) {
                is NetworkResult.Success -> {
                    _setupsUiState.update {
                        it.copy(setupsList = it.setupsList.filterNot { p -> p.id == id })
                    }
                    recentlyOpenedSetupsDataStore.removeSetup(id)
                    _errorEvents.emit(UiEvents(null, true))
                }

                is NetworkResult.Error ->
                    _errorEvents.emit(
                        UiEvents(
                            result.message ?: "Ошибка удаления пресета", false
                        )
                    )

                is NetworkResult.Loading -> Unit
            }
        }
    }
}