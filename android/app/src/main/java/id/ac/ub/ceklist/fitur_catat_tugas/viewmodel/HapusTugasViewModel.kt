package id.ac.ub.ceklist.fitur_catat_tugas.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.ub.ceklist.data.ApiClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Menyimpan keadaan proses penghapusan tugas
data class HapusTugasUiState(
    val sedangMenghapus: Boolean = false,
    val berhasil: Boolean = false,
    val pesanError: String? = null
)

class HapusTugasViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(HapusTugasUiState())

    val uiState: StateFlow<HapusTugasUiState> =
        _uiState.asStateFlow()

    // Menghapus tugas berdasarkan ID
    fun hapusTugas(idTugas: Int) {

        if (_uiState.value.sedangMenghapus ||
            _uiState.value.berhasil) return

        _uiState.update {
            it.copy(
                sedangMenghapus = true,
                berhasil = false,
                pesanError = null
            )
        }

        viewModelScope.launch {

            try {

                // Mengirim request DELETE ke backend
                ApiClient.api.hapusTugas(idTugas)

                _uiState.update {
                    it.copy(
                        sedangMenghapus = false,
                        berhasil = true
                    )
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                _uiState.update {
                    it.copy(
                        sedangMenghapus = false,
                        pesanError = "Gagal menghapus tugas: ${e.message}"
                    )
                }
            }
        }
    }

    // Mengembalikan state ke kondisi awal
    fun resetState() {
        if (!_uiState.value.sedangMenghapus) {
            _uiState.value = HapusTugasUiState()
        }
    }
}