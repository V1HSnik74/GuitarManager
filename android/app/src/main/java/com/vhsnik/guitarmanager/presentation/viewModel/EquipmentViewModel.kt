package com.vhsnik.guitarmanager.presentation.viewModel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vhsnik.guitarmanager.data.network.ImagePartMapper
import com.vhsnik.guitarmanager.data.network.NetworkResult
import com.vhsnik.guitarmanager.data.network.model.*
import com.vhsnik.guitarmanager.data.repository.*
import com.vhsnik.guitarmanager.presentation.components.EquipmentType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

data class EquipmentUiState(
    val isScreenLoading: Boolean = true,
    val isOperationLoading: Boolean = false,
    val guitars: List<GuitarResponseDto> = emptyList(),
    val amps: List<AmpResponseDto> = emptyList(),
    val pedals: List<PedalResponseDto> = emptyList(),
    val cabs: List<CabResponseDto> = emptyList(),
    val allEquipment: List<EquipmentItem> = emptyList()
)

data class UiEvents(
    val error: String? = null,
    val success: Boolean = false
)

data class EquipmentItem(
    val id: Long,
    val type: EquipmentType,
    val title: String,
    val imageUrl: String?
)

sealed interface SearchState<out T> {
    data class Results<T>(val items: List<T>) : SearchState<T>
    data class Searching(val query: String) : SearchState<Nothing>
    data  object Idle : SearchState<Nothing>
}

@HiltViewModel
class EquipmentViewModel @Inject constructor(
    private val guitarRepository: GuitarRepository,
    private val ampRepository: AmpRepository,
    private val pedalRepository: PedalRepository,
    private val cabRepository: CabRepository,
    private val cloudinaryRepository: CloudinaryRepository,
    private val imagePartMapper: ImagePartMapper
) : ViewModel() {
    private val _errorEvents = MutableSharedFlow<UiEvents>()
    val errorEvents: SharedFlow<UiEvents> = _errorEvents.asSharedFlow()

    private val _equipmentUiState = MutableStateFlow(EquipmentUiState())
    val equipmentUiState: StateFlow<EquipmentUiState> = _equipmentUiState.asStateFlow()

    init {
        loadEquipment()
    }

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val searchResults: StateFlow<SearchState<EquipmentItem>> = combine(
        equipmentUiState.map { it.allEquipment }.distinctUntilChanged(),
        searchQuery.map { it.trim() }.debounce(300.milliseconds).distinctUntilChanged()
    ) { allEquipment, query ->
        allEquipment to query
    }.transformLatest { (allEquipment, query) ->
        if (query.isEmpty()) emit(SearchState.Idle)
        else {
            emit(SearchState.Searching(query))
            val found = allEquipment.filter { it.title.contains(query, ignoreCase = true) }
            emit(SearchState.Results(found))
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        SearchState.Idle
    )

    private fun loadEquipment() {
        viewModelScope.launch {
            combine(
                guitarRepository.getAllGuitarsUser(),
                ampRepository.getAllAmpsUser(),
                pedalRepository.getAllPedalsUser(),
                cabRepository.getAllCabsUser()
            ) { guitars, amps, pedals, cabs ->
                val isLoading = guitars is NetworkResult.Loading ||
                        amps is NetworkResult.Loading ||
                        pedals is NetworkResult.Loading ||
                        cabs is NetworkResult.Loading
                val allGuitars = if (guitars is NetworkResult.Success) guitars.data else emptyList()
                val allAmps = if (amps is NetworkResult.Success) amps.data else emptyList()
                val allPedals = if (pedals is NetworkResult.Success) pedals.data else emptyList()
                val allCabs = if (cabs is NetworkResult.Success) cabs.data else emptyList()
                val error = (guitars as? NetworkResult.Error)?.message
                    ?: (amps as? NetworkResult.Error)?.message
                    ?: (cabs as? NetworkResult.Error)?.message
                    ?: (pedals as? NetworkResult.Error)?.message
                error?.let { _errorEvents.emit(UiEvents(error, false)) }
                EquipmentUiState(
                    isLoading, false, allGuitars, allAmps, allPedals, allCabs
                ).withAllEquipment()
            }.collect { _equipmentUiState.value = it }
        }
    }

    fun addGuitar(request: GuitarRequestDto, uri: Uri?) {
        return executeOperation(
            uri, null, "Ошибка добавления гитары",
            { guitarRepository.addGuitar(request.copy(imageUrl = it)) },
            { data ->
                _equipmentUiState.update {
                    it.copy(guitars = it.guitars + data).withAllEquipment()
                }
            })
    }

    fun updateGuitar(request: GuitarRequestDto, id: Long, uri: Uri?) {
        return executeOperation(
            uri, request.imageUrl, "Ошибка обновления гитары",
            { guitarRepository.updateGuitar(request.copy(imageUrl = it), id) },
            { data ->
                _equipmentUiState.update {
                    it.copy(guitars = it.guitars.map { g -> if (g.id == id) data else g })
                        .withAllEquipment()
                }
            }
        )
    }

    fun deleteGuitar(id: Long) {
        return executeOperation(
            null, null, "Ошибка удаления гитары",
            { guitarRepository.deleteGuitar(id) },
            { _ ->
                _equipmentUiState.update {
                    it.copy(guitars = it.guitars.filterNot { g -> g.id == id })
                        .withAllEquipment()
                }
            }
        )
    }

    fun addAmp(request: AmpRequestDto, uri: Uri?) {
        return executeOperation(
            uri, null, "Ошибка добавления усилителя",
            { ampRepository.addAmp(request.copy(imageUrl = it)) },
            { data ->
                _equipmentUiState.update {
                    it.copy(amps = it.amps + data).withAllEquipment()
                }
            })
    }

    fun updateAmp(request: AmpRequestDto, id: Long, uri: Uri?) {
        return executeOperation(
            uri, request.imageUrl, "Ошибка обновления усилителя",
            { ampRepository.updateAmp(request.copy(imageUrl = it), id) },
            { data ->
                _equipmentUiState.update {
                    it.copy(amps = it.amps.map { a -> if (a.id == id) data else a })
                        .withAllEquipment()
                }
            }
        )
    }

    fun deleteAmp(id: Long) {
        return executeOperation(
            null, null, "Ошибка удаления усилителя",
            { ampRepository.deleteAmp(id) },
            { _ ->
                _equipmentUiState.update {
                    it.copy(amps = it.amps.filterNot { a -> a.id == id })
                        .withAllEquipment()
                }
            }
        )
    }

    fun addPedal(request: PedalRequestDto, uri: Uri?) {
        return executeOperation(
            uri, null, "Ошибка добавления педали",
            { pedalRepository.addPedal(request.copy(imageUrl = it)) },
            { data ->
                _equipmentUiState.update {
                    it.copy(pedals = it.pedals + data).withAllEquipment()
                }
            })
    }

    fun updatePedal(request: PedalRequestDto, id: Long, uri: Uri?) {
        return executeOperation(
            uri, request.imageUrl, "Ошибка обновления педали",
            { pedalRepository.updatePedal(request.copy(imageUrl = it), id) },
            { data ->
                _equipmentUiState.update {
                    it.copy(pedals = it.pedals.map { p -> if (p.id == id) data else p })
                        .withAllEquipment()
                }
            }
        )
    }

    fun deletePedal(id: Long) {
        return executeOperation(
            null, null, "Ошибка удаления педали",
            { pedalRepository.deletePedal(id) },
            { _ ->
                _equipmentUiState.update {
                    it.copy(pedals = it.pedals.filterNot { p -> p.id == id })
                        .withAllEquipment()
                }
            }
        )
    }

    fun addCab(request: CabRequestDto, uri: Uri?) {
        return executeOperation(
            uri, null, "Ошибка добавления кабинета",
            { cabRepository.addCab(request.copy(imageUrl = it)) },
            { data ->
                _equipmentUiState.update {
                    it.copy(cabs = it.cabs + data).withAllEquipment()
                }
            })
    }

    fun updateCab(request: CabRequestDto, id: Long, uri: Uri?) {
        return executeOperation(
            uri, request.imageUrl, "Ошибка обновления кабинета",
            { cabRepository.updateCab(request.copy(imageUrl = it), id) },
            { data ->
                _equipmentUiState.update {
                    it.copy(cabs = it.cabs.map { c -> if (c.id == id) data else c })
                        .withAllEquipment()
                }
            }
        )
    }

    fun deleteCab(id: Long) {
        return executeOperation(
            null, null, "Ошибка удаления кабинета",
            { cabRepository.deleteCab(id) },
            { _ ->
                _equipmentUiState.update {
                    it.copy(cabs = it.cabs.filterNot { c -> c.id == id })
                        .withAllEquipment()
                }
            }
        )
    }

    private fun <T> executeOperation(
        uri: Uri? = null,
        oldUrl: String? = null,
        errorDefaultMsg: String,
        apiCall: suspend (String?) -> NetworkResult<T>,
        onSuccess: (T) -> Unit
    ) {
        viewModelScope.launch {
            _equipmentUiState.update { it.copy(isOperationLoading = true) }
            val newUrl = if (uri != null) uploadPhoto(uri) else null
            if (uri != null && newUrl == null) {
                _equipmentUiState.update { it.copy(isOperationLoading = false) }
                return@launch
            }
            val finalUrl = newUrl ?: oldUrl
            val result = apiCall(finalUrl)
            _equipmentUiState.update { it.copy(isOperationLoading = false) }
            when (result) {
                is NetworkResult.Error -> {
                    _errorEvents.emit(UiEvents(result.message ?: errorDefaultMsg, false))
                }

                is NetworkResult.Success -> {
                    onSuccess(result.data)
                    _errorEvents.emit(UiEvents(null, true))
                }

                is NetworkResult.Loading -> Unit
            }
        }
    }

    private fun EquipmentUiState.withAllEquipment(): EquipmentUiState =
        copy(
            allEquipment = (
                    guitars.map {
                        EquipmentItem(
                            it.id,
                            EquipmentType.GUITAR,
                            "${it.brand} ${it.model}",
                            it.imageUrl
                        )
                    } + amps.map {
                        EquipmentItem(
                            it.id,
                            EquipmentType.AMP,
                            "${it.brand} ${it.model}",
                            it.imageUrl
                        )
                    } + pedals.map {
                        EquipmentItem(
                            it.id,
                            EquipmentType.PEDAL,
                            "${it.brand} ${it.model}",
                            it.imageUrl
                        )
                    } + cabs.map {
                        EquipmentItem(
                            it.id,
                            EquipmentType.CAB,
                            "${it.brand} ${it.model}",
                            it.imageUrl
                        )
                    }
                    ).sortedBy { it.title.lowercase() })

    private suspend fun uploadPhoto(uri: Uri?): String? {
        if (uri == null) return null
        val photoFile = imagePartMapper.uriToPhotoPart(uri)
        if (photoFile == null) {
            _errorEvents.emit(UiEvents("Не удалось прочитать файл фото", false))
            return null
        }
        return when (val result = cloudinaryRepository.uploadPhoto(photoFile)) {
            is NetworkResult.Error -> {
                _errorEvents.emit(UiEvents(result.message ?: "Ошибка загрузки фото", false))
                null
            }

            NetworkResult.Loading -> null
            is NetworkResult.Success -> result.data.imageUrl
        }
    }
}