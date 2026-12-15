package id.ac.ub.ceklist.fitur_pantau_status.screen

import androidx.compose.foundation.border
import id.ac.ub.ceklist.ui.komponen.bayanganKartu
import id.ac.ub.ceklist.ui.komponen.kacaBerwarna
import id.ac.ub.ceklist.ui.komponen.kacaPutih
import id.ac.ub.ceklist.ui.komponen.tombolNavy
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import id.ac.ub.ceklist.ui.theme.LightBlue
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.ub.ceklist.data.Tugas
import id.ac.ub.ceklist.fitur_pantau_status.viewmodel.DetailStatusTugasViewModel
import id.ac.ub.ceklist.ui.theme.CeklistBackground
import id.ac.ub.ceklist.ui.theme.CeklistBlue
import id.ac.ub.ceklist.ui.theme.CeklistBorder
import id.ac.ub.ceklist.ui.theme.CeklistSurface
import id.ac.ub.ceklist.ui.theme.HighBackground
import id.ac.ub.ceklist.ui.theme.LowBackground
import id.ac.ub.ceklist.ui.theme.MutedText
import id.ac.ub.ceklist.ui.theme.PriorityHigh
import id.ac.ub.ceklist.ui.theme.PriorityLow
import id.ac.ub.ceklist.ui.theme.PrimaryText
import id.ac.ub.ceklist.ui.theme.SecondaryText
import kotlinx.coroutines.launch
import java.util.Date

/* ------------------------------------------------------------------
 * UC-2: Halaman "Detail tugas"
 * - Label status + keterangan waktu ("Tersisa 2 hari", "Melewati tenggat 32 menit", "Diselesaikan tepat waktu")
 * - Kartu info: Tenggat, Prioritas, Deskripsi
 * - Kartu Riwayat status: Dibuat dan Diselesaikan
 * - Satu tombol bawah untuk mengubah status (PATCH /api/tugas/{id}/status)
 * - Snackbar dengan aksi "Urungkan"
 * ------------------------------------------------------------------ */

@Composable
fun DetailStatusTugasScreen(
    idTugas: Int,
    onKembali: () -> Unit,
    // Disiapkan untuk UC-1 (Nanda): isi dari MainActivity jika fitur edit/hapus sudah ada.
    // Selama masih null, tombol Edit/Hapus tidak ditampilkan.
    onEdit: ((idTugas: Int) -> Unit)? = null,
    onHapus: ((idTugas: Int) -> Unit)? = null,
    detailViewModel: DetailStatusTugasViewModel = viewModel()
) {
    val uiState by detailViewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // idTugas diterima dari route navigasi, lalu dipakai untuk memanggil API
    LaunchedEffect(idTugas) { detailViewModel.muatDetailTugas(idTugas) }

    // Setelah status berhasil disimpan, tampilkan Snackbar dengan tombol "Urungkan"
    LaunchedEffect(uiState.statusBaruDisimpan) {
        val statusBaru = uiState.statusBaruDisimpan ?: return@LaunchedEffect
        detailViewModel.snackbarSudahDitampilkan()
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val hasil = snackbarHostState.showSnackbar(
                message = if (statusBaru) "Tugas ditandai selesai" else "Tugas ditandai belum selesai",
                actionLabel = "Urungkan",
                duration = SnackbarDuration.Short
            )
            if (hasil == SnackbarResult.ActionPerformed) {
                // Kembalikan ke status sebelumnya, tanpa memunculkan Snackbar lagi
                detailViewModel.aturStatusSelesai(selesai = !statusBaru, tampilkanSnackbar = false)
            }
        }
    }

    val tugas = uiState.tugas

    Scaffold(
        containerColor = CeklistBackground,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (tugas != null) {
                TombolUbahStatus(
                    sudahSelesai = tugas.selesai == 1,
                    sedangMenyimpan = uiState.sedangMenyimpan,
                    onKlik = { detailViewModel.ubahStatusSelesai() }
                )
            }
        }
    ) { paddingScaffold ->

        Column(
            modifier = Modifier
                .padding(paddingScaffold)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {

            // BAR ATAS: tombol kembali, judul halaman, lalu ikon Edit dan Hapus di kanan
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Tombol kembali: gaya kaca putih yang sama dengan pil navbar
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .kacaPutih(CircleShape)
                        .clickable(onClick = onKembali),
                    contentAlignment = Alignment.Center
                ) {
                    IkonUc2(jenis = JenisIkon.PANAH_KIRI, warna = PrimaryText, ukuran = 22.dp)
                }
                Text(
                    text = "Detail tugas",
                    style = MaterialTheme.typography.titleLarge,
                    color = PrimaryText,
                    modifier = Modifier.weight(1f)
                )
                // Ikon hanya muncul jika fitur edit/hapus (UC-1) disambungkan dan data sudah ada
                // Ikon tetap tampil saat status sedang disimpan (tidak berkedip);
                // ketukan diabaikan sementara lewat parameter aktif.
                if (tugas != null) {
                    if (onEdit != null) {
                        TombolIkonBulat(
                            ikon = JenisIkon.PENSIL,
                            warna = PrimaryText,
                            aktif = !uiState.sedangMenyimpan,
                            onKlik = { onEdit(tugas.id) }
                        )
                    }
                    if (onHapus != null) {
                        // Konfirmasi hapus tetap lewat dialog dari UC-1
                        TombolIkonBulat(
                            ikon = JenisIkon.SAMPAH,
                            warna = WarnaCrimson,
                            aktif = !uiState.sedangMenyimpan,
                            onKlik = { onHapus(tugas.id) }
                        )
                    }
                }
            }

            uiState.pesanError?.let { pesan ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = HighBackground,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text(pesan, color = PriorityHigh, style = MaterialTheme.typography.bodySmall)
                        TextButton(onClick = { detailViewModel.muatDetailTugas(idTugas) }) {
                            Text("Coba lagi", color = PriorityHigh)
                        }
                    }
                }
            }

            if (uiState.sedangMemuat && tugas == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = CeklistBlue)
                }
            } else if (tugas != null) {
                KepalaDetail(tugas = tugas)
                Spacer(Modifier.height(24.dp))
                KartuInfoTugas(tugas = tugas)
                Spacer(Modifier.height(20.dp))
                KartuRiwayatStatus(tugas = tugas)
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

/** Judul (dicoret jika selesai) + label status + keterangan waktu. */
@Composable
private fun KepalaDetail(tugas: Tugas) {
    val sudahSelesai = tugas.selesai == 1

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = tugas.judul,
            style = MaterialTheme.typography.headlineMedium,
            color = if (sudahSelesai) MutedText else PrimaryText,
            textDecoration = if (sudahSelesai) TextDecoration.LineThrough else TextDecoration.None
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LabelStatusTugas(statusDariServer = tugas.status)
            val keterangan = keteranganWaktu(tugas)
            if (keterangan != null) {
                Text(
                    text = keterangan,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (tugas.status == "overdue") PriorityHigh else SecondaryText
                )
            }
        }
    }
}

/** Kartu putih berisi Tenggat, Prioritas, dan Deskripsi. */
@Composable
private fun KartuInfoTugas(tugas: Tugas) {
    KartuPutih {
        BarisInfo(ikon = JenisIkon.KALENDER, label = "Tenggat") {
            Text(
                text = "${tanggalPanjang(tugas.tenggat)} · ${jamTenggat(tugas.tenggat)}",
                style = MaterialTheme.typography.bodyLarge,
                color = PrimaryText
            )
        }

        HorizontalDivider(color = CeklistBorder)

        // Nilai prioritas bergaya sama dengan baris lain; warnanya cukup di bendera kiri
        val prioritas = gayaPrioritas(tugas.urgensi)
        BarisInfo(
            ikon = JenisIkon.BENDERA_PENUH,
            label = "Prioritas",
            warnaIkon = prioritas.warnaBendera
        ) {
            Text(
                text = prioritas.teks,
                style = MaterialTheme.typography.bodyLarge,
                color = PrimaryText
            )
        }

        HorizontalDivider(color = CeklistBorder)

        BarisInfo(ikon = JenisIkon.DOKUMEN, label = "Deskripsi") {
            // Samakan semua jenis "Enter" (\r\n atau \r dari keyboard laptop/emulator) menjadi \n
            // supaya baris baru selalu tampil sebagai baris baru.
            val catatan = tugas.catatan?.replace("\r\n", "\n")?.replace('\r', '\n')
            Text(
                text = if (catatan.isNullOrBlank()) "Tidak ada deskripsi" else catatan,
                style = MaterialTheme.typography.bodyLarge,
                color = if (catatan.isNullOrBlank()) SecondaryText else PrimaryText
            )
        }
    }
}

/** Kartu Riwayat status: kapan tugas dibuat dan kapan diselesaikan. */
@Composable
private fun KartuRiwayatStatus(tugas: Tugas) {
    Text(
        text = "Riwayat status",
        // Judul seksi: sama dengan judul kelompok di Tugas Saya (18 ExtraBold)
        style = MaterialTheme.typography.titleLarge,
        color = PrimaryText,
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
    )

    KartuPutih {
        // Baris "Dibuat" hanya muncul jika server mengirim dibuat_pada
        val dibuatPada = tugas.dibuat_pada
        if (!dibuatPada.isNullOrBlank()) {
            BarisInfo(ikon = JenisIkon.JAM, label = "Dibuat") {
                Text(
                    text = "${tanggalPanjang(dibuatPada)} · ${jamTenggat(dibuatPada)}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = PrimaryText
                )
            }
            HorizontalDivider(color = CeklistBorder)
        }

        BarisInfo(ikon = JenisIkon.CENTANG, label = "Diselesaikan") {
            val waktuSelesai = tugas.waktu_selesai
            Text(
                text = if (waktuSelesai.isNullOrBlank()) {
                    "Belum diselesaikan"
                } else {
                    "${tanggalPanjang(waktuSelesai)} · ${jamTenggat(waktuSelesai)}"
                },
                style = MaterialTheme.typography.bodyLarge,
                color = if (waktuSelesai.isNullOrBlank()) SecondaryText else PrimaryText
            )
        }
    }
}

/** Wadah kartu putih bersudut bulat. */
@Composable
private fun KartuPutih(isi: @Composable () -> Unit) {
    Surface(
        // Bayangan kartu sama dengan kartu daftar di Tugas Saya (token bayanganKartu)
        modifier = Modifier
            .fillMaxWidth()
            .bayanganKartu(RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        color = CeklistSurface
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            isi()
        }
    }
}

/** Satu baris info: ikon dalam lingkaran abu, label kecil, lalu isi. */
@Composable
private fun BarisInfo(
    ikon: JenisIkon,
    label: String,
    warnaIkon: Color = SecondaryText,
    isi: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(CeklistBackground, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            IkonUc2(jenis = ikon, warna = warnaIkon, ukuran = 20.dp)
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = SecondaryText)
            isi()
        }
    }
}

private data class GayaStatus(val teks: String, val ikon: JenisIkon, val warna: Color, val latar: Color)

/** Label status (pil) dengan ikon: Belum selesai / Selesai / Terlambat. */
@Composable
fun LabelStatusTugas(statusDariServer: String) {
    val gaya = when (statusDariServer) {
        "selesai" -> GayaStatus("Selesai", JenisIkon.CENTANG, PriorityLow, LowBackground)
        "overdue" -> GayaStatus("Terlambat", JenisIkon.PERINGATAN, PriorityHigh, HighBackground)
        else -> GayaStatus("Belum selesai", JenisIkon.JAM, WarnaOranyeBelumTeks, WarnaOranyeBelumLembut)
    }

    Surface(shape = RoundedCornerShape(50), color = gaya.latar) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IkonUc2(jenis = gaya.ikon, warna = gaya.warna, ukuran = 15.dp)
            Text(text = gaya.teks, color = gaya.warna, style = MaterialTheme.typography.labelMedium)
        }
    }
}

/** Tombol ikon bulat di bar atas (Edit / Hapus): gaya kaca putih yang sama dengan tombol kembali. */
@Composable
private fun TombolIkonBulat(ikon: JenisIkon, warna: Color, aktif: Boolean, onKlik: () -> Unit) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .kacaPutih(CircleShape)
            .clickable(enabled = aktif, onClick = onKlik),
        contentAlignment = Alignment.Center
    ) {
        IkonUc2(jenis = ikon, warna = warna, ukuran = 20.dp)
    }
}

/** Merah crimson yang sama dengan kartu filter "Terlambat" (khusus aksi Hapus). */
private val WarnaCrimson = Color(0xFFB91C1C)

/** Warna navy yang sama dengan kartu filter "Semua" dan tombol "+". */
private val WarnaNavy = Color(0xFF1E40AF)

/** Satu tombol utama di bawah: "Tandai selesai" (navy penuh) atau "Tandai belum selesai" (garis tepi navy). */
@Composable
private fun TombolUbahStatus(
    sudahSelesai: Boolean,
    sedangMenyimpan: Boolean,
    onKlik: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        val bentuk = RoundedCornerShape(50)
        val dasar = Modifier
            .fillMaxWidth()
            .height(56.dp)
            // Saat sedang menyimpan, tombol dibuat pudar dan tidak bisa diketuk
            .alpha(if (sedangMenyimpan) 0.6f else 1f)

        // Tandai selesai: gaya tombol "+" (navy). Tandai belum selesai: gaya kaca putih seperti navbar.
        val modifierTombol = if (sudahSelesai) dasar.kacaPutih(bentuk) else dasar.tombolNavy(bentuk)

        Box(
            modifier = modifierTombol.clickable(enabled = !sedangMenyimpan, onClick = onKlik),
            contentAlignment = Alignment.Center
        ) {
            // Tandai belum selesai: hitam netral di atas kaca putih, supaya tidak bersaing dengan aksi utama
            val warnaIsi = if (sudahSelesai) PrimaryText else Color.White
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Ikon di depan teks: centang untuk menandai selesai, panah putar balik untuk membatalkan
                IkonUc2(
                    jenis = if (sudahSelesai) JenisIkon.URUNGKAN else JenisIkon.CENTANG,
                    warna = warnaIsi,
                    ukuran = 20.dp
                )
                Text(
                    text = if (sudahSelesai) "Tandai belum selesai" else "Tandai selesai",
                    style = MaterialTheme.typography.labelLarge,
                    color = warnaIsi
                )
            }
        }
    }
}

/* ---------------------- Keterangan waktu ---------------------- */

/**
 * Kalimat di samping label status:
 * - Belum selesai, tenggat belum lewat -> "Tersisa 59 menit"
 * - Belum selesai, tenggat sudah lewat -> "Melewati tenggat 1 jam"
 * - Selesai setelah tenggat            -> "Diselesaikan terlambat 1 jam"
 * - Selesai sebelum/tepat tenggat      -> "Diselesaikan tepat waktu"
 */
private fun keteranganWaktu(tugas: Tugas): String? {
    val tenggat = bacaTenggat(tugas.tenggat) ?: return null

    if (tugas.selesai == 1) {
        val waktuSelesai = tugas.waktu_selesai?.let { bacaTenggat(it) } ?: return null
        val telatMs = waktuSelesai.time - tenggat.time
        return if (telatMs <= 0) "Diselesaikan tepat waktu"
        else "Diselesaikan terlambat ${lamaWaktu(telatMs)}"
    }

    val selisihMs = tenggat.time - Date().time
    return if (selisihMs < 0) "Melewati tenggat ${lamaWaktu(-selisihMs)}"
    else "Tersisa ${lamaWaktu(selisihMs)}"
}

/** Mengubah milidetik menjadi teks "N menit" / "N jam" / "N hari". */
private fun lamaWaktu(ms: Long): String {
    val menit = ms / 60_000
    val jam = menit / 60
    val hari = jam / 24
    return when {
        menit < 1 -> "kurang dari 1 menit"
        menit < 60 -> "$menit menit"
        jam < 24 -> "$jam jam"
        else -> "$hari hari"
    }
}
