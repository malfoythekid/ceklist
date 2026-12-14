package id.ac.ub.ceklist.fitur_catat_tugas.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.ub.ceklist.data.ApiClient
import id.ac.ub.ceklist.data.TambahTugasRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale
import id.ac.ub.ceklist.data.Tugas

// Menyimpan keadaan formulir tambah tugas
data class CatatTugasUiState(
    val judul: String = "",
    val catatan: String = "",
    val tanggal: String = "",
    val jam: String = "",
    val urgensi: String = "sedang",
    val sedangMenyimpan: Boolean = false,
    val berhasil: Boolean = false,
    val pesanError: String? = null,
    val idEdit: Int? = null
)

class CatatTugasViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CatatTugasUiState())
    val uiState: StateFlow<CatatTugasUiState> = _uiState.asStateFlow()

    // Mengatur input pengguna
    fun isiJudul(nilai: String) = ubah {
        it.copy(judul = nilai)
    }

    fun isiCatatan(nilai: String) = ubah {
        it.copy(catatan = nilai)
    }

    fun pilihTanggal(nilai: String) = ubah {
        it.copy(tanggal = nilai)
    }

    fun pilihJam(nilai: String) = ubah {
        it.copy(jam = nilai)
    }

    fun pilihUrgensi(nilai: String) = ubah {
        it.copy(urgensi = nilai)
    }

    private fun ubah(
        perubahan: (CatatTugasUiState) -> CatatTugasUiState
    ) {
        _uiState.update {
            if (it.sedangMenyimpan || it.berhasil) it
            else perubahan(it).copy(pesanError = null)
        }
    }

    fun isiFormEdit(tugas: Tugas) {
        val tenggat = tugas.tenggat.replace('T', ' ')

        _uiState.value = CatatTugasUiState(
            idEdit = tugas.id,
            judul = tugas.judul,
            catatan = tugas.catatan.orEmpty(),
            tanggal = tenggat.take(10),
            jam = tenggat.drop(11).take(5),
            urgensi = tugas.urgensi
        )
    }

    // Menyimpan tugas ke database melalui API
    fun simpanTugas() {

        val state = _uiState.value

        if (state.sedangMenyimpan || state.berhasil) return

        val tenggat = "${state.tanggal} ${state.jam}:00"

        val format = SimpleDateFormat(
            "yyyy-MM-dd HH:mm:ss",
            Locale.US
        ).apply {
            isLenient = false
        }

        val tenggatValid = runCatching {
            val hasil = format.parse(tenggat)
            hasil != null && format.format(hasil) == tenggat
        }.getOrDefault(false)

        // Validasi input
        val error = when {
            state.judul.isBlank() ->
                "Judul tugas wajib diisi."

            state.judul.trim().length > 150 ->
                "Judul maksimal 150 karakter."

            state.tanggal.isBlank() || state.jam.isBlank() ->
                "Tanggal dan jam tenggat wajib diisi."

            !tenggatValid ->
                "Tanggal atau jam tenggat tidak valid."

            state.urgensi !in listOf("rendah", "sedang", "tinggi") ->
                "Urgensi tidak valid."

            else -> null
        }

        if (error != null) {
            _uiState.update {
                it.copy(pesanError = error)
            }
            return
        }

        _uiState.update {
            it.copy(
                sedangMenyimpan = true,
                pesanError = null
            )
        }

        // Mengirim data ke backend
        viewModelScope.launch {
            try {

                val request = TambahTugasRequest(
                    judul = state.judul.trim(),
                    catatan = state.catatan.trim().ifBlank { null },
                    tenggat = tenggat,
                    urgensi = state.urgensi
                )

                val idEdit = state.idEdit

                if (idEdit == null) {
                    // Create tugas baru
                    ApiClient.api.tambahTugas(request)
                } else {
                    // Update tugas yang sudah ada
                    ApiClient.api.editTugas(idEdit, request)
                }

                _uiState.update {
                    it.copy(
                        sedangMenyimpan = false,
                        berhasil = true
                    )
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {

                _uiState.update {
                    it.copy(
                        sedangMenyimpan = false,
                        pesanError = "Gagal menyimpan tugas: ${e.message}"
                    )
                }
            }
        }
    }
    fun resetFormulir() {
        if (!_uiState.value.sedangMenyimpan) {
            _uiState.value = CatatTugasUiState()
        }
    }

}