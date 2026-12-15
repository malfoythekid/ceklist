package id.ac.ub.ceklist.fitur_rekap_produktivitas.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.ub.ceklist.data.ApiClient
import id.ac.ub.ceklist.data.RekapBulanan
import id.ac.ub.ceklist.data.Tugas
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

data class TitikRekapBulanan(
    val bulan: Int,
    val labelSingkat: String,
    val jumlahSelesai: Int
)

data class RekapProduktivitasUiState(
    val sedangMemuat: Boolean = false,
    val pesanError: String? = null,
    val tahunDipilih: Int = Calendar.getInstance().get(Calendar.YEAR),
    val bulanDipilih: Int = Calendar.getInstance().get(Calendar.MONTH) + 1,
    val labelBulanTahun: String = formatLabelBulanTahun(
        Calendar.getInstance().get(Calendar.YEAR),
        Calendar.getInstance().get(Calendar.MONTH) + 1
    ),
    val jumlahSelesai: Int = 0,
    val jumlahBelum: Int = 0,
    val jumlahTerlambat: Int = 0,
    val totalTugas: Int = 0,
    val persenSelesai: Int = 0,
    val selisihSelesaiBulanLalu: Int? = null,
    val titikBulanan: List<TitikRekapBulanan> = emptyList(),
    val totalSelesaiTahunIni: Int = 0,
    val tugasSelesaiBulanIni: List<Tugas> = emptyList()
)

class RekapProduktivitasViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(RekapProduktivitasUiState())
    val uiState: StateFlow<RekapProduktivitasUiState> = _uiState.asStateFlow()

    private var daftarTugasCache: List<Tugas> = emptyList()
    private var rekapTahunanCache: List<RekapBulanan> = emptyList()

    init {
        muatRekap()
    }

    fun muatRekap(tahun: Int = _uiState.value.tahunDipilih) {
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true, pesanError = null) }
            try {
                val (rekapTahunan, semuaTugas) = coroutineScope {
                    val rekapDeferred = async { ApiClient.api.getRekap(tahun) }
                    val tugasDeferred = async { ApiClient.api.getTugas() }
                    rekapDeferred.await() to tugasDeferred.await()
                }
                rekapTahunanCache = rekapTahunan
                daftarTugasCache = semuaTugas
                _uiState.update {
                    hitungState(
                        stateSebelumnya = it.copy(
                            sedangMemuat = false,
                            pesanError = null,
                            tahunDipilih = tahun
                        ),
                        daftarTugas = daftarTugasCache,
                        rekapTahunan = rekapTahunanCache
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        sedangMemuat = false,
                        pesanError = "Gagal memuat rekap: ${e.message ?: "Periksa koneksi ke server"}"
                    )
                }
            }
        }
    }

    fun bulanSebelumnya() {
        val state = _uiState.value
        val (tahunBaru, bulanBaru) = if (state.bulanDipilih <= 1) {
            (state.tahunDipilih - 1) to 12
        } else {
            state.tahunDipilih to (state.bulanDipilih - 1)
        }
        val tahunBerubah = tahunBaru != state.tahunDipilih
        _uiState.update {
            hitungState(
                stateSebelumnya = it.copy(tahunDipilih = tahunBaru, bulanDipilih = bulanBaru),
                daftarTugas = daftarTugasCache,
                rekapTahunan = if (tahunBerubah) emptyList() else rekapTahunanCache
            )
        }
        if (tahunBerubah) {
            muatRekap(tahunBaru)
        }
    }

    fun bulanBerikutnya() {
        val state = _uiState.value
        val (tahunBaru, bulanBaru) = if (state.bulanDipilih >= 12) {
            (state.tahunDipilih + 1) to 1
        } else {
            state.tahunDipilih to (state.bulanDipilih + 1)
        }
        val tahunBerubah = tahunBaru != state.tahunDipilih
        _uiState.update {
            hitungState(
                stateSebelumnya = it.copy(tahunDipilih = tahunBaru, bulanDipilih = bulanBaru),
                daftarTugas = daftarTugasCache,
                rekapTahunan = if (tahunBerubah) emptyList() else rekapTahunanCache
            )
        }
        if (tahunBerubah) {
            muatRekap(tahunBaru)
        }
    }

    fun pilihBulan(bulan: Int) {
        val bulanValid = bulan.coerceIn(1, 12)
        _uiState.update {
            hitungState(
                stateSebelumnya = it.copy(bulanDipilih = bulanValid),
                daftarTugas = daftarTugasCache,
                rekapTahunan = rekapTahunanCache
            )
        }
    }

    private fun hitungState(
        stateSebelumnya: RekapProduktivitasUiState,
        daftarTugas: List<Tugas>,
        rekapTahunan: List<RekapBulanan>
    ): RekapProduktivitasUiState {
        val tahun = stateSebelumnya.tahunDipilih
        val bulan = stateSebelumnya.bulanDipilih

        val rekapMap = rekapTahunan.associate { it.bulan to it.jumlah_selesai }
        val titikBulanan = (1..12).map { b ->
            TitikRekapBulanan(
                bulan = b,
                labelSingkat = NAMA_BULAN_SINGKAT[b - 1],
                jumlahSelesai = rekapMap[b] ?: 0
            )
        }
        val totalSelesaiTahunIni = titikBulanan.sumOf { it.jumlahSelesai }

        val tugasBulanIni = daftarTugas.filter { tugas ->
            val tahunBulan = tahunBulanTugas(tugas)
            tahunBulan?.first == tahun && tahunBulan.second == bulan
        }

        val tugasSelesaiBulanIni = tugasBulanIni
            .filter { it.selesai == 1 }
            .sortedByDescending { it.waktu_selesai ?: it.tenggat }

        val jumlahSelesai = if (daftarTugas.isEmpty()) {
            rekapMap[bulan] ?: 0
        } else {
            tugasSelesaiBulanIni.size
        }
        val jumlahBelum = tugasBulanIni.count { it.status == "belum" }
        val jumlahTerlambat = tugasBulanIni.count { it.status == "overdue" }
        val totalTugas = if (daftarTugas.isEmpty()) {
            jumlahSelesai
        } else {
            tugasBulanIni.size
        }
        val persenSelesai = if (totalTugas == 0) {
            0
        } else {
            ((jumlahSelesai.toFloat() / totalTugas.toFloat()) * 100f).toInt()
        }

        val (tahunLalu, bulanLalu) = if (bulan <= 1) {
            (tahun - 1) to 12
        } else {
            tahun to (bulan - 1)
        }
        val tugasBulanLalu = daftarTugas.filter { tugas ->
            val tahunBulan = tahunBulanTugas(tugas)
            tahunBulan?.first == tahunLalu && tahunBulan.second == bulanLalu
        }
        val selesaiBulanLalu = if (daftarTugas.isNotEmpty()) {
            tugasBulanLalu.count { it.selesai == 1 }
        } else if (tahunLalu == tahun) {
            rekapMap[bulanLalu] ?: 0
        } else {
            0
        }
        val adaPembanding = tugasBulanLalu.isNotEmpty() || selesaiBulanLalu > 0
        val selisihSelesaiBulanLalu = if (adaPembanding) jumlahSelesai - selesaiBulanLalu else null

        return stateSebelumnya.copy(
            labelBulanTahun = formatLabelBulanTahun(tahun, bulan),
            jumlahSelesai = jumlahSelesai,
            jumlahBelum = jumlahBelum,
            jumlahTerlambat = jumlahTerlambat,
            totalTugas = totalTugas,
            persenSelesai = persenSelesai,
            selisihSelesaiBulanLalu = selisihSelesaiBulanLalu,
            titikBulanan = titikBulanan,
            totalSelesaiTahunIni = totalSelesaiTahunIni,
            tugasSelesaiBulanIni = tugasSelesaiBulanIni
        )
    }
}

private val NAMA_BULAN_SINGKAT = listOf(
    "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
    "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
)

private val NAMA_BULAN_PANJANG = listOf(
    "Januari", "Februari", "Maret", "April", "Mei", "Juni",
    "Juli", "Agustus", "September", "Oktober", "November", "Desember"
)

private fun formatLabelBulanTahun(tahun: Int, bulan: Int): String {
    val index = (bulan - 1).coerceIn(0, 11)
    return "${NAMA_BULAN_PANJANG[index]} $tahun"
}

private fun tahunBulanTugas(tugas: Tugas): Pair<Int, Int>? {
    val sumber = if (tugas.selesai == 1) {
        tugas.waktu_selesai?.takeIf { it.isNotBlank() } ?: tugas.tenggat
    } else {
        tugas.tenggat
    }
    return ekstrakTahunBulan(sumber)
}

internal fun ekstrakTahunBulan(tanggalRaw: String?): Pair<Int, Int>? {
    val tanggal = tanggalRaw?.trim()?.take(10) ?: return null
    val bagian = tanggal.split("-")
    if (bagian.size < 2) return null
    val tahun = bagian[0].toIntOrNull() ?: return null
    val bulan = bagian[1].toIntOrNull() ?: return null
    if (bulan !in 1..12) return null
    return tahun to bulan
}

internal fun formatTanggalIndonesia(tanggalRaw: String?): String {
    val tanggal = tanggalRaw?.trim()?.take(10) ?: return "-"
    val bagian = tanggal.split("-")
    if (bagian.size != 3) return tanggal
    val tahun = bagian[0]
    val bulan = bagian[1].toIntOrNull() ?: return tanggal
    val hari = bagian[2].toIntOrNull() ?: return tanggal
    if (bulan !in 1..12) return tanggal
    return String.format(Locale.forLanguageTag("id-ID"), "%d %s %s", hari, NAMA_BULAN_SINGKAT[bulan - 1], tahun)
}
