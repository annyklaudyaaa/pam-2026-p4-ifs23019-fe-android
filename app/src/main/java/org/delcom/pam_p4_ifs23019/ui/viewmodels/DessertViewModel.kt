package org.delcom.pam_p4_ifs23019.ui.viewmodels

import androidx.annotation.Keep
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import okhttp3.RequestBody
import org.delcom.pam_p4_ifs23019.network.desserts.data.ResponseDessertData
import org.delcom.pam_p4_ifs23019.network.desserts.data.ResponseProfile
import org.delcom.pam_p4_ifs23019.network.desserts.service.IDessertRepository
import javax.inject.Inject

sealed interface DessertProfileUIState {
    data class Success(val data: ResponseProfile) : DessertProfileUIState
    data class Error(val message: String) : DessertProfileUIState
    object Loading : DessertProfileUIState
}

sealed interface DessertsUIState {
    data class Success(val data: List<ResponseDessertData>) : DessertsUIState
    data class Error(val message: String) : DessertsUIState
    object Loading : DessertsUIState
}

sealed interface DessertUIState {
    data class Success(val data: ResponseDessertData) : DessertUIState
    data class Error(val message: String) : DessertUIState
    object Loading : DessertUIState
}

sealed interface DessertActionUIState {
    data class Success(val message: String) : DessertActionUIState
    data class Error(val message: String) : DessertActionUIState
    object Loading : DessertActionUIState
    // --- TAMBAHAN: State Idle agar notifikasi tidak nyangkut ---
    object Idle : DessertActionUIState
}

data class UIStateDessert(
    val profile: DessertProfileUIState = DessertProfileUIState.Loading,
    val desserts: DessertsUIState = DessertsUIState.Loading,
    var dessert: DessertUIState = DessertUIState.Loading,
    // --- UBAH: Default awal adalah Idle ---
    var dessertAction: DessertActionUIState = DessertActionUIState.Idle
)

@HiltViewModel
@Keep
class DessertViewModel @Inject constructor(
    private val repository: IDessertRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(UIStateDessert())
    val uiState = _uiState.asStateFlow()

    // --- FUNGSI BARU: Untuk membersihkan status aksi ---
    fun resetActionState() {
        _uiState.update { it.copy(dessertAction = DessertActionUIState.Idle) }
    }

    fun getProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(profile = DessertProfileUIState.Loading) }
            val tmpState = runCatching {
                repository.getProfile()
            }.fold(
                onSuccess = {
                    if (it.status == "success") DessertProfileUIState.Success(it.data!!)
                    else DessertProfileUIState.Error(it.message)
                },
                onFailure = { DessertProfileUIState.Error(it.message ?: "Unknown error") }
            )
            _uiState.update { it.copy(profile = tmpState) }
        }
    }

    fun getAllDesserts(search: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(desserts = DessertsUIState.Loading) }
            val tmpState = runCatching {
                repository.getAllDesserts(search)
            }.fold(
                onSuccess = {
                    if (it.status == "success") DessertsUIState.Success(it.data!!.desserts)
                    else DessertsUIState.Error(it.message)
                },
                onFailure = { DessertsUIState.Error(it.message ?: "Unknown error") }
            )
            _uiState.update { it.copy(desserts = tmpState) }
        }
    }

    fun postDessert(
        nama: RequestBody,
        deskripsi: RequestBody,
        bahanUtama: RequestBody,
        kategori: RequestBody,
        file: MultipartBody.Part
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(dessertAction = DessertActionUIState.Loading) }
            val tmpState = runCatching {
                repository.postDessert(
                    nama = nama,
                    deskripsi = deskripsi,
                    bahanUtama = bahanUtama,
                    kategori = kategori,
                    file = file
                )
            }.fold(
                onSuccess = {
                    if (it.status == "success") DessertActionUIState.Success(it.data!!.dessertId)
                    else DessertActionUIState.Error(it.message)
                },
                onFailure = { DessertActionUIState.Error(it.message ?: "Unknown error") }
            )
            _uiState.update { it.copy(dessertAction = tmpState) }
        }
    }

    fun getDessertById(dessertId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(dessert = DessertUIState.Loading) }
            val tmpState = runCatching {
                repository.getDessertById(dessertId)
            }.fold(
                onSuccess = {
                    if (it.status == "success") DessertUIState.Success(it.data!!.dessert)
                    else DessertUIState.Error(it.message)
                },
                onFailure = { DessertUIState.Error(it.message ?: "Unknown error") }
            )
            _uiState.update { it.copy(dessert = tmpState) }
        }
    }

    fun putDessert(
        dessertId: String,
        nama: RequestBody,
        deskripsi: RequestBody,
        bahanUtama: RequestBody,
        kategori: RequestBody,
        file: MultipartBody.Part?
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(dessertAction = DessertActionUIState.Loading) }
            val tmpState = runCatching {
                repository.putDessert(
                    dessertId = dessertId,
                    nama = nama,
                    deskripsi = deskripsi,
                    bahanUtama = bahanUtama,
                    kategori = kategori,
                    file = file
                )
            }.fold(
                onSuccess = {
                    if (it.status == "success") DessertActionUIState.Success(it.message)
                    else DessertActionUIState.Error(it.message)
                },
                onFailure = { DessertActionUIState.Error(it.message ?: "Unknown error") }
            )
            _uiState.update { it.copy(dessertAction = tmpState) }
        }
    }

    fun deleteDessert(dessertId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(dessertAction = DessertActionUIState.Loading) }
            val tmpState = runCatching {
                repository.deleteDessert(dessertId = dessertId)
            }.fold(
                onSuccess = {
                    if (it.status == "success") DessertActionUIState.Success(it.message)
                    else DessertActionUIState.Error(it.message)
                },
                onFailure = { DessertActionUIState.Error(it.message ?: "Unknown error") }
            )
            _uiState.update { it.copy(dessertAction = tmpState) }
        }
    }
}