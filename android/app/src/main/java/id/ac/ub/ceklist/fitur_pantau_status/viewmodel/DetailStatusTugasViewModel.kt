package id.ac.ub.ceklist.fitur_pantau_status.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.ub.ceklist.data.ApiClient
import id.ac.ub.ceklist.data.Tugas
import id.ac.ub.ceklist.data.UbahStatusRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** State layar detail satu tugas. */
data class DetailStatusTugasUiState(
    val sedangMemuat: Boolean = true,
    val tugas: Tugas? = null,
    val pesanError: String? = null
)

class DetailStatusTugasViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(DetailStatusTugasUiState())
    val uiState: StateFlow<DetailStatusTugasUiState> = _uiState.asStateFlow()

    /** GET /api/tugas/{id} */
    fun muatDetailTugas(idTugas: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true, pesanError = null) }
            try {
                val tugasDariServer = ApiClient.api.getDetail(idTugas)
                _uiState.update { it.copy(sedangMemuat = false, tugas = tugasDariServer) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(sedangMemuat = false, pesanError = "Gagal memuat detail: ${e.message}")
                }
            }
        }
    }

    /** PATCH /api/tugas/{id}/status dari tombol di halaman detail. */
    fun ubahStatusSelesai() {
        val tugasSaatIni = _uiState.value.tugas ?: return
        viewModelScope.launch {
            try {
                val tandaiSelesai = tugasSaatIni.selesai == 0
                ApiClient.api.ubahStatus(tugasSaatIni.id, UbahStatusRequest(tandaiSelesai))
                muatDetailTugas(tugasSaatIni.id)
            } catch (e: Exception) {
                _uiState.update { it.copy(pesanError = "Gagal mengubah status: ${e.message}") }
            }
        }
    }
}