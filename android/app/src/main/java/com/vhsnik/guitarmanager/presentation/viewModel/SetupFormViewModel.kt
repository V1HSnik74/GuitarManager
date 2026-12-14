package com.vhsnik.guitarmanager.presentation.viewModel

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vhsnik.guitarmanager.data.network.ImagePartMapper
import com.vhsnik.guitarmanager.data.network.NetworkResult
import com.vhsnik.guitarmanager.data.network.model.AmpConfigDto
import com.vhsnik.guitarmanager.data.network.model.AmpResponseDto
import com.vhsnik.guitarmanager.data.network.model.CabResponseDto
import com.vhsnik.guitarmanager.data.network.model.GuitarResponseDto
import com.vhsnik.guitarmanager.data.network.model.PedalResponseDto
import com.vhsnik.guitarmanager.data.network.model.SetupRequestDto
import com.vhsnik.guitarmanager.data.network.model.SetupResponseDto
import com.vhsnik.guitarmanager.data.repository.AmpRepository
import com.vhsnik.guitarmanager.data.repository.CabRepository
import com.vhsnik.guitarmanager.data.repository.CloudinaryRepository
import com.vhsnik.guitarmanager.data.repository.GuitarRepository
import com.vhsnik.guitarmanager.data.repository.PedalRepository
import com.vhsnik.guitarmanager.data.repository.SetupRepository
import com.vhsnik.guitarmanager.presentation.components.SelectedEquipment
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

data class SetupFormUiState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val setup: SetupResponseDto? = null,
    val guitars: List<GuitarResponseDto> = emptyList(),
    val amps: List<AmpResponseDto> = emptyList(),
    val cabs: List<CabResponseDto> = emptyList(),
    val pedals: List<PedalResponseDto> = emptyList(),
    val selectedEquipment: List<SelectedEquipment> = emptyList(),
    val ampConfig: AmpConfigDto = AmpConfigDto()
)

@HiltViewModel
class SetupFormViewModel @Inject constructor(
    private val guitarRepository: GuitarRepository,
    private val cabRepository: CabRepository,
    private val ampRepository: AmpRepository,
    private val setupRepository: SetupRepository,
    private val pedalRepository: PedalRepository,
    private val imagePartMapper: ImagePartMapper,
    private val cloudinaryRepository: CloudinaryRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val setupId: Long? = savedStateHandle.get<Long>("id")?.takeIf { it > 0 }
    private val _events = MutableSharedFlow<UiEvents>()
    val events = _events.asSharedFlow()

    private val _uiState = MutableStateFlow(SetupFormUiState())
    val uiState = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val searchResults: StateFlow<SearchState<SelectedEquipment>> = combine(
        uiState.map {
            it.guitars.map { g -> SelectedEquipment.Guitar(g) } +
                    it.amps.map { a -> SelectedEquipment.Amp(a) } +
                    it.pedals.map { p -> SelectedEquipment.Pedal(p) } +
                    it.cabs.map { c -> SelectedEquipment.Cab(c) }
        }.distinctUntilChanged(),
        searchQuery.map { it.trim() }.debounce(300.milliseconds).distinctUntilChanged()
    ) { all, query ->
        all to query
    }.transformLatest { (all, query) ->
        if (query.isEmpty()) emit(SearchState.Idle)
        else {
            emit(SearchState.Searching(query))
            val found = all.filter { equip ->
                val title = when (equip) {
                    is SelectedEquipment.Guitar -> "${equip.item.brand} ${equip.item.model}"
                    is SelectedEquipment.Amp -> "${equip.item.brand} ${equip.item.model}"
                    is SelectedEquipment.Pedal -> "${equip.item.brand} ${equip.item.model}"
                    is SelectedEquipment.Cab -> "${equip.item.brand} ${equip.item.model}"
                }
                title.contains(query, ignoreCase = true)
            }
            emit(SearchState.Results(found))
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        SearchState.Idle
    )

    init {
        loadInitData()
    }

    private fun loadInitData() {
        viewModelScope.launch {
            val setupFlow: Flow<NetworkResult<SetupResponseDto?>> =
                if (setupId != null) setupRepository.getSetupById(setupId)
                else flowOf(NetworkResult.Success(null))
            combine(
                guitarRepository.getAllGuitarsUser(),
                ampRepository.getAllAmpsUser(),
                pedalRepository.getAllPedalsUser(),
                cabRepository.getAllCabsUser(),
                setupFlow
            ) { guitars, amps, pedals, cabs, setup ->
                val isLoading = guitars is NetworkResult.Loading ||
                        amps is NetworkResult.Loading ||
                        pedals is NetworkResult.Loading ||
                        cabs is NetworkResult.Loading ||
                        setup is NetworkResult.Loading
                val allGuitars = if (guitars is NetworkResult.Success) guitars.data else emptyList()
                val allAmps = if (amps is NetworkResult.Success) amps.data else emptyList()
                val allPedals = if (pedals is NetworkResult.Success) pedals.data else emptyList()
                val allCabs = if (cabs is NetworkResult.Success) cabs.data else emptyList()
                val error = (setup as? NetworkResult.Error)?.message
                    ?: (guitars as? NetworkResult.Error)?.message
                    ?: (amps as? NetworkResult.Error)?.message
                    ?: (cabs as? NetworkResult.Error)?.message
                    ?: (pedals as? NetworkResult.Error)?.message
                error?.let { _events.emit(UiEvents(error, false)) }
                val loadedSetup = if (setup is NetworkResult.Success) setup.data else null
                SetupFormUiState(
                    isLoading, false, loadedSetup, allGuitars, allAmps,
                    allCabs, allPedals, loadedSetup?.let(::buildSelectedEquipment) ?: emptyList(),
                    loadedSetup?.ampConfig ?: AmpConfigDto()
                )
            }.collect { _uiState.value = it }
        }
    }

    fun addSetup(request: SetupRequestDto, uri: Uri?) {
        executeOperation(
            uri, null, "Ошибка создания пресета"
        ) { setupRepository.addSetup(request.copy(imageUrl = it)) }
    }

    fun updateSetup(request: SetupRequestDto, id: Long, uri: Uri?) {
        executeOperation(uri, request.imageUrl, "Ошибка обновления пресета") {
            setupRepository.updateSetup(request.copy(imageUrl = it), id)
        }
    }

    fun onPedalConfigChange(index: Int, config: String) {
        _uiState.update { state ->
            val list = state.selectedEquipment.toMutableList()
            val pedal = list.getOrNull(index) as? SelectedEquipment.Pedal ?: return@update state
            list[index] = pedal.copy(config = config)
            state.copy(selectedEquipment = list)
        }
    }

    fun onAmpConfigChange(config: AmpConfigDto) {
        _uiState.update { it.copy(ampConfig = config) }
    }

    private fun buildSelectedEquipment(setup: SetupResponseDto): List<SelectedEquipment> =
        buildList {
            setup.guitar?.let { add(SelectedEquipment.Guitar(it)) }
            setup.pedalboard?.sortedBy { it.orderIndex }?.forEach {
                add(
                    SelectedEquipment.Pedal(
                        it.pedal,
                        it.config.orEmpty()
                    )
                )
            }
            setup.amp?.let { add(SelectedEquipment.Amp(it)) }
            setup.cab?.let { add(SelectedEquipment.Cab(it)) }
        }

    fun toggleEquipment(item: SelectedEquipment) {
        _uiState.update {
            val list = it.selectedEquipment.toMutableList()
            when (item) {
                is SelectedEquipment.Pedal -> {
                    val idx = list.indexOfFirst {
                        it is SelectedEquipment.Pedal && it.item.id == item.item.id
                    }
                    if (idx != -1) list.removeAt(idx) else list.add(item)
                }

                else -> {
                    val idx = list.indexOfFirst { it::class == item::class }
                    when {
                        idx == -1 -> list.add(item)
                        list[idx] == item -> list.removeAt(idx)
                        else -> list[idx] = item
                    }
                }
            }
            it.copy(selectedEquipment = list)
        }
    }

    fun removeEquipment(index: Int) {
        _uiState.update { state ->
            val list = state.selectedEquipment.toMutableList()
            if (index in list.indices) list.removeAt(index)
            state.copy(selectedEquipment = list)
        }
    }

    private fun executeOperation(
        uri: Uri? = null,
        oldUrl: String? = null,
        errorDefaultMsg: String,
        apiCall: suspend (String?) -> NetworkResult<SetupResponseDto>
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val newUrl = if (uri != null) uploadPhoto(uri) else null
            if (uri != null && newUrl == null) {
                _uiState.update { it.copy(isSaving = false) }
                return@launch
            }
            val finalUrl = newUrl ?: oldUrl
            val result = apiCall(finalUrl)
            _uiState.update { it.copy(isSaving = false) }
            when (result) {
                is NetworkResult.Error -> {
                    _events.emit(UiEvents(result.message ?: errorDefaultMsg, false))
                }

                is NetworkResult.Success -> {
                    _events.emit(UiEvents(null, true))
                }

                is NetworkResult.Loading -> Unit
            }
        }
    }

    private suspend fun uploadPhoto(uri: Uri?): String? {
        if (uri == null) return null
        val photoFile = imagePartMapper.uriToPhotoPart(uri)
        if (photoFile == null) {
            _events.emit(UiEvents("Не удалось прочитать файл фото", false))
            return null
        }
        return when (val result = cloudinaryRepository.uploadPhoto(photoFile)) {
            is NetworkResult.Error -> {
                _events.emit(UiEvents(result.message ?: "Ошибка загрузки фото", false))
                null
            }

            NetworkResult.Loading -> null
            is NetworkResult.Success -> result.data.imageUrl
        }
    }
}