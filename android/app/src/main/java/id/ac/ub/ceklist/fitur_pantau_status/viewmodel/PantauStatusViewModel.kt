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

/** Pilihan filter status pada halaman daftar (nilaiApi dikirim ke server sebagai ?status=). */
enum class FilterStatusTugas(val label: String, val nilaiApi: String?) {
    SEMUA("Semua", null),
    BELUM_SELESAI("Belum", "belum"),
    SELESAI("Selesai", "selesai"),
    OVERDUE("Overdue", "overdue")
}

/** State (keadaan) layar daftar status tugas. */
data class PantauStatusUiState(
    val sedangMemuat: Boolean = false,
    val daftarTugas: List<Tugas> = emptyList(),
    // Semua tugas tanpa filter, dipakai untuk angka di kartu ringkasan
    val semuaTugas: List<Tugas> = emptyList(),
    val filterAktif: FilterStatusTugas = FilterStatusTugas.SEMUA,
    val pesanError: String? = null
)

class PantauStatusViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(PantauStatusUiState())
    val uiState: StateFlow<PantauStatusUiState> = _uiState.asStateFlow()

    /** Dipanggil saat pengguna memilih chip filter. */
    fun pilihFilter(filterBaru: FilterStatusTugas) {
        _uiState.update { it.copy(filterAktif = filterBaru) }
        muatDaftarTugas()
    }

    /** GET /api/tugas?status=... dijalankan di Coroutine agar UI tidak macet. */
    fun muatDaftarTugas() {
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true, pesanError = null) }
            try {
                val filterDipakai = _uiState.value.filterAktif.nilaiApi
                val hasilDariServer = ApiClient.api.getTugas(filterDipakai)
                // Jika filter = Semua, hasilnya sudah lengkap; jika tidak, ambil semua untuk angka ringkasan
                val semuaDariServer =
                    if (filterDipakai == null) hasilDariServer else ApiClient.api.getTugas(null)
                _uiState.update {
                    it.copy(
                        sedangMemuat = false,
                        daftarTugas = hasilDariServer,
                        semuaTugas = semuaDariServer
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(sedangMemuat = false, pesanError = "Gagal memuat tugas: ${e.message}")
                }
            }
        }
    }

    /** PATCH /api/tugas/{id}/status membalik status selesai <-> belum, lalu memuat ulang daftar. */
    fun ubahStatusSelesai(tugasDipilih: Tugas) {
        viewModelScope.launch {
            try {
                val tandaiSelesai = tugasDipilih.selesai == 0
                ApiClient.api.ubahStatus(tugasDipilih.id, UbahStatusRequest(tandaiSelesai))
                muatDaftarTugas()
            } catch (e: Exception) {
                _uiState.update { it.copy(pesanError = "Gagal mengubah status: ${e.message}") }
            }
        }
    }
}