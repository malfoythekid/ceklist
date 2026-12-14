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
    val sedangMenyimpan: Boolean = false,
    val tugas: Tugas? = null,
    val pesanError: String? = null,
    // Diisi setelah status berhasil diubah, supaya layar menampilkan Snackbar.
    // true = baru saja ditandai selesai, false = baru saja ditandai belum selesai.
    val statusBaruDisimpan: Boolean? = null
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

    /** Tombol bawah: membalik status selesai <-> belum. */
    fun ubahStatusSelesai() {
        val tugasSaatIni = _uiState.value.tugas ?: return
        aturStatusSelesai(tugasSaatIni.selesai == 0)
    }

    /**
     * PATCH /api/tugas/{id}/status dengan nilai yang jelas (true/false).
     * Dipakai juga oleh tombol "Urungkan" di Snackbar, supaya hasilnya pasti kembali ke status semula.
     */
    fun aturStatusSelesai(selesai: Boolean, tampilkanSnackbar: Boolean = true) {
        val tugasSaatIni = _uiState.value.tugas ?: return
        if (_uiState.value.sedangMenyimpan) return
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenyimpan = true, pesanError = null) }
            try {
                ApiClient.api.ubahStatus(tugasSaatIni.id, UbahStatusRequest(selesai))
                val tugasTerbaru = ApiClient.api.getDetail(tugasSaatIni.id)
                _uiState.update {
                    it.copy(
                        sedangMenyimpan = false,
                        tugas = tugasTerbaru,
                        statusBaruDisimpan = if (tampilkanSnackbar) selesai else null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(sedangMenyimpan = false, pesanError = "Gagal mengubah status: ${e.message}")
                }
            }
        }
    }

    /** Dipanggil layar setelah Snackbar ditampilkan, supaya tidak muncul dua kali. */
    fun snackbarSudahDitampilkan() {
        _uiState.update { it.copy(statusBaruDisimpan = null) }
    }
}
