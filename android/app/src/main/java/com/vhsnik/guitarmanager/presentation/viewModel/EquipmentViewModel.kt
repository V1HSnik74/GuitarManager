package com.vhsnik.guitarmanager.presentation.viewModel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vhsnik.guitarmanager.data.network.NetworkResult
import com.vhsnik.guitarmanager.data.network.model.*
import com.vhsnik.guitarmanager.data.repository.*
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject

data class EquipmentUiState(
    val isLoading: Boolean = true,
    val guitars: List<GuitarResponseDto> = emptyList(),
    val amps: List<AmpResponseDto> = emptyList(),
    val pedals: List<PedalResponseDto> = emptyList(),
    val cabs: List<CabResponseDto> = emptyList(),
    val allEquipment: List<Any> = emptyList()
)

@HiltViewModel
class EquipmentViewModel @Inject constructor(
    private val guitarRepository: GuitarRepository,
    private val ampRepository: AmpRepository,
    private val pedalRepository: PedalRepository,
    private val cabRepository: CabRepository,
    private val cloudinaryRepository: CloudinaryRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {
    private val _errorEvents = MutableSharedFlow<String>()
    val errorEvents: SharedFlow<String> = _errorEvents.asSharedFlow()

    private val _equipmentUiState = MutableStateFlow(EquipmentUiState())
    val equipmentUiState: StateFlow<EquipmentUiState> = _equipmentUiState.asStateFlow()

    init {
        loadEquipment()
    }

    fun loadEquipment() {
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
                error?.let { _errorEvents.emit(error) }
                EquipmentUiState(
                    isLoading, allGuitars, allAmps, allPedals, allCabs,
                    allGuitars + allAmps + allPedals + allCabs
                )
            }.collect { _equipmentUiState.value = it }
        }
    }

    fun addGuitar(request: GuitarRequestDto, uri: Uri?) {
        viewModelScope.launch {
            val url = uploadPhoto(uri)
            if (uri != null && url == null) {
                _errorEvents.emit("Ошибка загрузки фото")
                return@launch
            }
            getStatus(
                "Ошибка добавления гитары",
                { guitarRepository.addGuitar(request.copy(imageUrl = url)) }
            ) { data ->
                _equipmentUiState.update {
                    it.copy(guitars = it.guitars + data).withAllEquipment()
                }
            }
        }
    }

    fun updateGuitar(request: GuitarRequestDto, id: Long, uri: Uri?) {
        viewModelScope.launch {
            val url = uploadPhoto(uri)
            if (uri != null && url == null) {
                _errorEvents.emit("Ошибка загрузки фото")
                return@launch
            }
            val finalUrl = url ?: request.imageUrl
            getStatus(
                "Ошибка обновления гитары",
                { guitarRepository.updateGuitar(request.copy(imageUrl = finalUrl), id) }) { data ->
                _equipmentUiState.update {
                    it.copy(guitars = it.guitars.map { g -> if (g.id == id) data else g })
                        .withAllEquipment()
                }
            }
        }
    }

    fun deleteGuitar(id: Long) {
        viewModelScope.launch {
            getStatus("Ошибка удаления гитары", { guitarRepository.deleteGuitar(id) }) { _ ->
                _equipmentUiState.update {
                    it.copy(guitars = it.guitars.filterNot { g -> g.id == id }).withAllEquipment()
                }
            }
        }
    }

    fun addAmp(request: AmpRequestDto, uri: Uri?) {
        viewModelScope.launch {
            val url = uploadPhoto(uri)
            if (uri != null && url == null) {
                _errorEvents.emit("Ошибка загрузки фото")
                return@launch
            }
            getStatus(
                "Ошибка добавления усилителя",
                { ampRepository.addAmp(request.copy(imageUrl = url)) }
            ) { data ->
                _equipmentUiState.update {
                    it.copy(amps = it.amps + data).withAllEquipment()
                }
            }
        }
    }

    fun updateAmp(request: AmpRequestDto, id: Long, uri: Uri?) {
        viewModelScope.launch {
            val url = uploadPhoto(uri)
            if (uri != null && url == null) {
                _errorEvents.emit("Ошибка загрузки фото")
                return@launch
            }
            val finalUrl = url ?: request.imageUrl
            getStatus(
                "Ошибка обновления усилителя",
                { ampRepository.updateAmp(request.copy(imageUrl = finalUrl), id) }) { data ->
                _equipmentUiState.update {
                    it.copy(amps = it.amps.map { a -> if (a.id == id) data else a })
                        .withAllEquipment()
                }
            }
        }
    }

    fun deleteAmp(id: Long) {
        viewModelScope.launch {
            getStatus("Ошибка удаления усилителя", { ampRepository.deleteAmp(id) }) { _ ->
                _equipmentUiState.update {
                    it.copy(amps = it.amps.filterNot { a -> a.id == id }).withAllEquipment()
                }
            }
        }
    }

    fun addPedal(request: PedalRequestDto, uri: Uri?) {
        viewModelScope.launch {
            val url = uploadPhoto(uri)
            if (uri != null && url == null) {
                _errorEvents.emit("Ошибка загрузки фото")
                return@launch
            }
            getStatus(
                "Ошибка добавления педали",
                { pedalRepository.addPedal(request.copy(imageUrl = url)) }) { data ->
                _equipmentUiState.update {
                    it.copy(pedals = it.pedals + data).withAllEquipment()
                }
            }
        }
    }

    fun updatePedal(request: PedalRequestDto, id: Long, uri: Uri?) {
        viewModelScope.launch {
            val url = uploadPhoto(uri)
            if (uri != null && url == null) {
                _errorEvents.emit("Ошибка загрузки фото")
                return@launch
            }
            val finalUrl = url ?: request.imageUrl
            getStatus(
                "Ошибка обновления педали",
                { pedalRepository.updatePedal(request.copy(imageUrl = finalUrl), id) }) { data ->
                _equipmentUiState.update {
                    it.copy(pedals = it.pedals.map { p -> if (p.id == id) data else p })
                        .withAllEquipment()
                }
            }
        }
    }

    fun deletePedal(id: Long) {
        viewModelScope.launch {
            getStatus(
                "Ошибка удаления педали",
                { pedalRepository.deletePedal(id) }) { _ ->
                _equipmentUiState.update {
                    it.copy(pedals = it.pedals.filterNot { p -> p.id == id }).withAllEquipment()
                }
            }
        }
    }

    fun addCab(request: CabRequestDto, uri: Uri?) {
        viewModelScope.launch {
            val url = uploadPhoto(uri)
            if (uri != null && url == null) {
                _errorEvents.emit("Ошибка загрузки фото")
                return@launch
            }
            getStatus(
                "Ошибка добавления кабинета",
                { cabRepository.addCab(request.copy(imageUrl = url)) }) { data ->
                _equipmentUiState.update {
                    it.copy(cabs = it.cabs + data).withAllEquipment()
                }
            }
        }
    }

    fun updateCab(request: CabRequestDto, id: Long, uri: Uri?) {
        viewModelScope.launch {
            val url = uploadPhoto(uri)
            if (uri != null && url == null) {
                _errorEvents.emit("Ошибка загрузки фото")
                return@launch
            }
            val finalUrl = url ?: request.imageUrl
            getStatus(
                "Ошибка обновления кабинета",
                { cabRepository.updateCab(request.copy(imageUrl = finalUrl), id) }) { data ->
                _equipmentUiState.update {
                    it.copy(cabs = it.cabs.map { c -> if (c.id == id) data else c })
                        .withAllEquipment()
                }
            }
        }
    }

    fun deleteCab(id: Long) {
        viewModelScope.launch {
            getStatus("Ошибка удаления кабинета",
                { cabRepository.deleteCab(id)}) {
                _ -> _equipmentUiState.update {
                it.copy(cabs = it.cabs.filterNot { c -> c.id == id }).withAllEquipment()
            }
            }
        }
    }

    private suspend fun <T> getStatus(
        errorDefaultMsg: String,
        call: suspend () -> NetworkResult<T>,
        onSuccess: (T) -> Unit
    ): NetworkResult<T> {
        val result = call()
        when (result) {
            is NetworkResult.Error -> _errorEvents.emit(result.message ?: errorDefaultMsg)
            is NetworkResult.Success -> onSuccess(result.data)
            is NetworkResult.Loading -> Unit
        }
        return result
    }

    private fun EquipmentUiState.withAllEquipment(): EquipmentUiState =
        copy(allEquipment = guitars + amps + pedals + cabs)

    private suspend fun uploadPhoto(uri: Uri?): String? {
        if (uri == null) return null
        val photoFile = uriToPhotoPart(context, uri) ?: return null
        return when (val result = cloudinaryRepository.uploadPhoto(photoFile)) {
            is NetworkResult.Error -> {
                _errorEvents.emit(result.message ?: "Ошибка загрузки фото"); null
            }

            NetworkResult.Loading -> null
            is NetworkResult.Success -> result.data.imageUrl
        }
    }

    private fun uriToPhotoPart(context: Context, uri: Uri): MultipartBody.Part? {
        val resolver = context.contentResolver
        val mime = resolver.getType(uri) ?: "image/*"
        val bytes =
            resolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
        return MultipartBody.Part.createFormData(
            "file",
            "${System.currentTimeMillis()}photo.jpg",
            bytes.toRequestBody(mime.toMediaType())
        )
    }
}