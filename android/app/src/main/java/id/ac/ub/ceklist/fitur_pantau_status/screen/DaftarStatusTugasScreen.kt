package id.ac.ub.ceklist.fitur_pantau_status.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.ub.ceklist.data.Tugas
import id.ac.ub.ceklist.fitur_pantau_status.viewmodel.FilterStatusTugas
import id.ac.ub.ceklist.fitur_pantau_status.viewmodel.PantauStatusViewModel
import id.ac.ub.ceklist.ui.theme.CeklistBackground
import id.ac.ub.ceklist.ui.theme.CeklistBlue
import id.ac.ub.ceklist.ui.theme.CeklistBorder
import id.ac.ub.ceklist.ui.theme.CeklistNeutral
import id.ac.ub.ceklist.ui.theme.CeklistSurface
import id.ac.ub.ceklist.ui.theme.DeepBlue
import id.ac.ub.ceklist.ui.theme.HighBackground
import id.ac.ub.ceklist.ui.theme.LightBlue
import id.ac.ub.ceklist.ui.theme.LowBackground
import id.ac.ub.ceklist.ui.theme.MediumBackground
import id.ac.ub.ceklist.ui.theme.MutedText
import id.ac.ub.ceklist.ui.theme.PriorityHigh
import id.ac.ub.ceklist.ui.theme.PriorityLow
import id.ac.ub.ceklist.ui.theme.PrimaryText
import id.ac.ub.ceklist.ui.theme.SecondaryText
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/* ------------------------------------------------------------------
 * UC-2: Halaman "Tugas Saya"
 * Menampilkan 4 kartu ringkasan (sekaligus filter) dan daftar tugas
 * yang dikelompokkan sesuai kartu: Terlambat, Belum selesai, Selesai.
 * ------------------------------------------------------------------ */

@Composable
fun DaftarStatusTugasScreen(
    onBukaDetailTugas: (idTugas: Int) -> Unit,
    onKeBeranda: () -> Unit = {},
    onTambahTugas: () -> Unit = {},
    pantauStatusViewModel: PantauStatusViewModel = viewModel()
) {
    val uiState by pantauStatusViewModel.uiState.collectAsState()

    // Muat data setiap kali layar ini tampil (termasuk saat kembali dari halaman detail)
    LaunchedEffect(Unit) { pantauStatusViewModel.muatDaftarTugas() }

    // Jumlah tugas per status untuk kartu ringkasan (dari SEMUA tugas, bukan hasil filter)
    val semua = uiState.semuaTugas
    val jumlahPerFilter = mapOf(
        FilterStatusTugas.SEMUA to semua.size,
        FilterStatusTugas.BELUM_SELESAI to semua.count { it.status == "belum" },
        FilterStatusTugas.SELESAI to semua.count { it.status == "selesai" },
        FilterStatusTugas.OVERDUE to semua.count { it.status == "overdue" }
    )

    // Tugas hasil filter disusun jadi baris-baris (judul kelompok + item)
    val barisDaftar = susunBarisDaftar(uiState.daftarTugas, uiState.filterAktif)

    Scaffold(
        containerColor = CeklistBackground,
        bottomBar = {
            BarNavigasiBawah(onKeBeranda = onKeBeranda, onTambahTugas = onTambahTugas)
        }
    ) { paddingScaffold ->

        LazyColumn(
            modifier = Modifier
                .padding(paddingScaffold)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 24.dp)
        ) {

            // JUDUL HALAMAN
            item {
                Text(
                    text = "Tugas Saya",
                    style = MaterialTheme.typography.headlineLarge,
                    color = PrimaryText,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            // KARTU RINGKASAN 2 x 2 (sekaligus tombol filter)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        KartuRingkasan(
                            filter = FilterStatusTugas.SEMUA,
                            jumlah = jumlahPerFilter.getValue(FilterStatusTugas.SEMUA),
                            dipilih = uiState.filterAktif == FilterStatusTugas.SEMUA,
                            onKlik = { pantauStatusViewModel.pilihFilter(FilterStatusTugas.SEMUA) },
                            modifier = Modifier.weight(1f)
                        )
                        KartuRingkasan(
                            filter = FilterStatusTugas.BELUM_SELESAI,
                            jumlah = jumlahPerFilter.getValue(FilterStatusTugas.BELUM_SELESAI),
                            dipilih = uiState.filterAktif == FilterStatusTugas.BELUM_SELESAI,
                            onKlik = { pantauStatusViewModel.pilihFilter(FilterStatusTugas.BELUM_SELESAI) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        KartuRingkasan(
                            filter = FilterStatusTugas.SELESAI,
                            jumlah = jumlahPerFilter.getValue(FilterStatusTugas.SELESAI),
                            dipilih = uiState.filterAktif == FilterStatusTugas.SELESAI,
                            onKlik = { pantauStatusViewModel.pilihFilter(FilterStatusTugas.SELESAI) },
                            modifier = Modifier.weight(1f)
                        )
                        KartuRingkasan(
                            filter = FilterStatusTugas.OVERDUE,
                            jumlah = jumlahPerFilter.getValue(FilterStatusTugas.OVERDUE),
                            dipilih = uiState.filterAktif == FilterStatusTugas.OVERDUE,
                            onKlik = { pantauStatusViewModel.pilihFilter(FilterStatusTugas.OVERDUE) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            // Garis loading tipis saat memuat ulang (data lama tetap terlihat)
            if (uiState.sedangMemuat && uiState.daftarTugas.isNotEmpty()) {
                item {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 4.dp),
                        color = CeklistBlue,
                        trackColor = LightBlue
                    )
                }
            }

            when {
                // Pertama kali memuat: loading di tengah
                uiState.sedangMemuat && uiState.daftarTugas.isEmpty() -> item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = CeklistBlue)
                    }
                }

                uiState.pesanError != null -> item {
                    KotakPesan(
                        judul = "Ups, ada masalah",
                        isi = uiState.pesanError.orEmpty(),
                        warnaJudul = PriorityHigh,
                        teksTombol = "Coba lagi",
                        onTombol = { pantauStatusViewModel.muatDaftarTugas() }
                    )
                }

                // DAFTAR TUGAS: semua baris digabung sehingga tampak satu kartu putih.
                // Setiap kelompok selalu tampil, walaupun kosong.
                else -> itemsIndexed(
                    items = barisDaftar,
                    key = { _, baris -> baris.kunci }
                ) { index, baris ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                CeklistSurface,
                                bentukBaris(
                                    pertama = index == 0,
                                    terakhir = index == barisDaftar.lastIndex
                                )
                            )
                            .padding(horizontal = 16.dp)
                            .padding(bottom = if (index == barisDaftar.lastIndex) 8.dp else 0.dp)
                    ) {
                        when (baris) {
                            is BarisDaftar.Judul -> JudulKelompok(
                                kelompok = baris.kelompok,
                                jumlah = baris.jumlah,
                                pertama = index == 0
                            )

                            // Rata kiri, sejajar dengan judul kelompok
                            is BarisDaftar.Kosong -> Text(
                                text = "Tidak ada tugas",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedText,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )

                            is BarisDaftar.Item -> ItemStatusTugas(
                                tugas = baris.tugas,
                                tampilkanGaris = !baris.terakhirDiKelompok,
                                onCentangSelesai = { pantauStatusViewModel.ubahStatusSelesai(baris.tugas) },
                                onKlikItem = { onBukaDetailTugas(baris.tugas.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

/* ---------------------- Kartu ringkasan (filter) ---------------------- */

/** Warna, ikon, dan teks untuk tiap kartu ringkasan. */
private data class GayaKartu(
    val label: String,
    val ikon: JenisIkon,
    val warnaKuat: Color,
    val warnaKuat2: Color,
    val warnaLembut: Color
)

private fun gayaKartu(filter: FilterStatusTugas): GayaKartu = when (filter) {
    FilterStatusTugas.SEMUA ->
        GayaKartu("Semua", JenisIkon.DAFTAR, DeepBlue, CeklistBlue, LightBlue)
    FilterStatusTugas.BELUM_SELESAI ->
        GayaKartu("Belum selesai", JenisIkon.JAM, WarnaAbuGelap, Color(0xFF5B677A), CeklistNeutral)
    FilterStatusTugas.SELESAI ->
        GayaKartu("Selesai", JenisIkon.CENTANG, PriorityLow, Color(0xFF2E9E66), LowBackground)
    FilterStatusTugas.OVERDUE ->
        GayaKartu("Terlambat", JenisIkon.PERINGATAN, WarnaMerahGelap, PriorityHigh, HighBackground)
}

@Composable
private fun KartuRingkasan(
    filter: FilterStatusTugas,
    jumlah: Int,
    dipilih: Boolean,
    onKlik: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gaya = gayaKartu(filter)
    val bentuk = RoundedCornerShape(24.dp)

    // Kartu terpilih: gradasi warna kuat + teks putih. Tidak terpilih: warna lembut.
    val latar = if (dipilih) {
        Brush.linearGradient(listOf(gaya.warnaKuat, gaya.warnaKuat2))
    } else {
        Brush.linearGradient(listOf(gaya.warnaLembut, gaya.warnaLembut))
    }
    val warnaAngka = if (dipilih) Color.White else gaya.warnaKuat
    val warnaLabel = if (dipilih) Color.White else PrimaryText
    val warnaLingkaranIkon = if (dipilih) Color.White.copy(alpha = 0.22f) else gaya.warnaKuat

    Box(
        modifier = modifier
            .height(104.dp)
            .clip(bentuk)
            .background(latar)
            .then(
                if (dipilih) Modifier.border(2.dp, gaya.warnaKuat2.copy(alpha = 0.45f), bentuk)
                else Modifier
            )
            .clickable(onClick = onKlik)
    ) {
        // Hiasan lingkaran transparan di pojok kanan atas (seperti di desain)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val warnaHiasan = Color.White.copy(alpha = if (dipilih) 0.10f else 0.45f)
            val pusat = Offset(size.width * 0.95f, size.height * 0.05f)
            drawCircle(color = warnaHiasan, radius = size.height * 0.75f, center = pusat)
            drawCircle(color = warnaHiasan, radius = size.height * 0.42f, center = pusat)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(warnaLingkaranIkon, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    IkonUc2(jenis = gaya.ikon, warna = Color.White, ukuran = 18.dp)
                }
                Spacer(Modifier.weight(1f))
                Text(
                    text = jumlah.toString(),
                    color = warnaAngka,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Text(
                text = gaya.label,
                color = warnaLabel,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/* ---------------------- Satu baris tugas ---------------------- */

/** Satu baris tugas: lingkaran status, judul, waktu, dan label prioritas. */
@Composable
fun ItemStatusTugas(
    tugas: Tugas,
    tampilkanGaris: Boolean,
    onCentangSelesai: () -> Unit,
    onKlikItem: () -> Unit
) {
    val sudahSelesai = tugas.selesai == 1

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onKlikItem)
                .padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            LingkaranStatus(selesai = sudahSelesai, onKlik = onCentangSelesai, ukuran = 22.dp)

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tugas.judul,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (sudahSelesai) MutedText else PrimaryText,
                    textDecoration = if (sudahSelesai) TextDecoration.LineThrough else TextDecoration.None
                )
                Text(
                    text = waktuRelatif(tugas.tenggat),
                    style = MaterialTheme.typography.bodySmall,
                    // Waktu tugas terlambat diberi warna merah supaya cepat terlihat
                    color = if (tugas.status == "overdue") PriorityHigh else SecondaryText
                )
            }

            LabelPrioritas(urgensi = tugas.urgensi)
        }

        if (tampilkanGaris) {
            HorizontalDivider(
                modifier = Modifier.padding(start = 36.dp),
                color = CeklistBorder
            )
        }
    }
}

/* ---------------------- Komponen bersama UC-2 ---------------------- */
/* (dipakai juga oleh DetailStatusTugasScreen) */

internal val WarnaAbuGelap = Color(0xFF3D4A5C)
internal val WarnaMerahGelap = Color(0xFFB42318)
internal val WarnaMediumTeks = Color(0xFF925600) // sama dengan teks "Medium" di Beranda
private val WarnaLingkaranSelesai = Color(0xFF5F6675)

/** Lingkaran status yang bisa diketuk: kosong = belum, terisi + centang = selesai. */
@Composable
fun LingkaranStatus(
    selesai: Boolean,
    onKlik: () -> Unit,
    ukuran: Dp
) {
    Box(
        modifier = Modifier
            .size(ukuran)
            .clip(CircleShape)
            .then(
                if (selesai) Modifier.background(WarnaLingkaranSelesai, CircleShape)
                else Modifier.border(BorderStroke(2.dp, MutedText), CircleShape)
            )
            .clickable(onClick = onKlik),
        contentAlignment = Alignment.Center
    ) {
        if (selesai) {
            IkonUc2(jenis = JenisIkon.CENTANG_SELESAI, warna = Color.White, ukuran = ukuran * 0.8f)
        }
    }
}

/** Label prioritas Low / Medium / High (warnanya sama dengan Beranda). */
@Composable
fun LabelPrioritas(urgensi: String) {
    val (teks, warna, latar) = when (urgensi) {
        "rendah" -> Triple("Low", PriorityLow, LowBackground)
        "tinggi" -> Triple("High", PriorityHigh, HighBackground)
        else -> Triple("Medium", WarnaMediumTeks, MediumBackground)
    }
    Surface(shape = RoundedCornerShape(50), color = latar) {
        Text(
            text = teks,
            color = warna,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

/** Kotak putih untuk pesan kosong atau error. */
@Composable
private fun KotakPesan(
    judul: String,
    isi: String,
    warnaJudul: Color,
    teksTombol: String? = null,
    onTombol: () -> Unit = {}
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = CeklistSurface
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(judul, style = MaterialTheme.typography.titleMedium, color = warnaJudul)
            Text(isi, style = MaterialTheme.typography.bodySmall, color = SecondaryText)
            if (teksTombol != null) {
                TextButton(onClick = onTombol) { Text(teksTombol, color = CeklistBlue) }
            }
        }
    }
}

/** Bar navigasi bawah, gayanya mengikuti BerandaScreen (di sini "Tugas" yang aktif). */
@Composable
private fun BarNavigasiBawah(onKeBeranda: () -> Unit, onTambahTugas: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(50),
            color = CeklistSurface,
            shadowElevation = 6.dp
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onKeBeranda) {
                    Text("Beranda", color = SecondaryText, fontSize = 12.sp)
                }
                TextButton(onClick = {}) {
                    Text("Tugas", color = CeklistBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                // UC-3 belum dihubungkan
                TextButton(onClick = {}, enabled = false) {
                    Text("Rekap", fontSize = 12.sp)
                }
            }
        }

        FloatingActionButton(
            onClick = onTambahTugas,
            shape = RoundedCornerShape(50),
            containerColor = CeklistBlue,
            contentColor = Color.White,
            modifier = Modifier.size(52.dp)
        ) {
            Text("+", fontSize = 28.sp)
        }
    }
}

/* ---------------------- Pengelompokan & format tanggal ---------------------- */

/** Kelompok di daftar, sama persis dengan kartu ringkasan di atas. */
enum class KelompokTugas(val judul: String) {
    TERLAMBAT("Terlambat"),
    BELUM_SELESAI("Belum selesai"),
    SELESAI("Selesai")
}

/** Satu baris di LazyColumn: judul kelompok, keterangan kosong, atau item tugas. */
sealed class BarisDaftar(val kunci: String) {
    class Judul(val kelompok: KelompokTugas, val jumlah: Int) : BarisDaftar("judul_${kelompok.name}")
    class Kosong(val kelompok: KelompokTugas) : BarisDaftar("kosong_${kelompok.name}")
    class Item(
        val tugas: Tugas,
        val kelompok: KelompokTugas,
        val terakhirDiKelompok: Boolean
    ) : BarisDaftar("tugas_${tugas.id}")
}

/**
 * Filter Semua -> tampil 3 kelompok dengan urutan tetap: Terlambat, Belum selesai, Selesai.
 * Filter lain   -> hanya kelompok yang sesuai.
 * Kelompok yang kosong tetap tampil dengan tulisan "Tidak ada tugas".
 */
private fun susunBarisDaftar(daftar: List<Tugas>, filter: FilterStatusTugas): List<BarisDaftar> {
    val kelompokDitampilkan = when (filter) {
        FilterStatusTugas.SEMUA -> KelompokTugas.entries.toList()
        FilterStatusTugas.BELUM_SELESAI -> listOf(KelompokTugas.BELUM_SELESAI)
        FilterStatusTugas.SELESAI -> listOf(KelompokTugas.SELESAI)
        FilterStatusTugas.OVERDUE -> listOf(KelompokTugas.TERLAMBAT)
    }

    fun isiKelompok(kelompok: KelompokTugas): List<Tugas> = when (kelompok) {
        // Terlambat & belum selesai: tenggat paling dekat di atas
        KelompokTugas.TERLAMBAT -> daftar.filter { it.status == "overdue" }.sortedBy { it.tenggat }
        KelompokTugas.BELUM_SELESAI -> daftar.filter { it.status == "belum" }.sortedBy { it.tenggat }
        // Selesai: yang paling baru diselesaikan di atas
        KelompokTugas.SELESAI -> daftar.filter { it.status == "selesai" }
            .sortedByDescending { it.waktu_selesai ?: it.tenggat }
    }

    val hasil = mutableListOf<BarisDaftar>()
    kelompokDitampilkan.forEach { kelompok ->
        val isi = isiKelompok(kelompok)
        hasil.add(BarisDaftar.Judul(kelompok, isi.size))
        if (isi.isEmpty()) {
            hasil.add(BarisDaftar.Kosong(kelompok))
        } else {
            isi.forEachIndexed { index, tugas ->
                hasil.add(BarisDaftar.Item(tugas, kelompok, terakhirDiKelompok = index == isi.lastIndex))
            }
        }
    }
    return hasil
}

/** Judul kelompok + jumlah tugas kecil di sebelahnya, misalnya "Belum selesai  1". */
@Composable
private fun JudulKelompok(kelompok: KelompokTugas, jumlah: Int, pertama: Boolean) {
    Row(
        modifier = Modifier.padding(top = if (pertama) 16.dp else 20.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = kelompok.judul,
            style = MaterialTheme.typography.titleMedium,
            color = PrimaryText
        )
        Text(
            text = jumlah.toString(),
            style = MaterialTheme.typography.bodyMedium,
            color = MutedText
        )
    }
}

/** Sudut membulat hanya di baris paling atas dan paling bawah, jadi terlihat satu kartu. */
private fun bentukBaris(pertama: Boolean, terakhir: Boolean): Shape = when {
    pertama && terakhir -> RoundedCornerShape(24.dp)
    pertama -> RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    terakhir -> RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
    else -> RectangleShape
}

internal val LOCALE_INDONESIA: Locale = Locale.forLanguageTag("id-ID")

/** "2026-12-12 23:59:00" -> Date */
internal fun bacaTenggat(tenggat: String): Date? = try {
    SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).parse(tenggat.replace('T', ' ').take(16))
} catch (e: Exception) {
    null
}

/** "2026-12-12 23:59:00" -> "23.59" */
internal fun jamTenggat(tenggat: String): String =
    tenggat.replace('T', ' ').drop(11).take(5).replace(':', '.')

/** "2026-12-12 23:59:00" -> "Sab, 12 Des" */
internal fun tanggalSingkat(tenggat: String): String =
    bacaTenggat(tenggat)?.let { SimpleDateFormat("EEE, d MMM", LOCALE_INDONESIA).format(it) }
        ?: tenggat.take(10)

/** "2026-12-12 23:59:00" -> "Sabtu, 12 Desember 2026" */
internal fun tanggalPanjang(tenggat: String): String =
    bacaTenggat(tenggat)?.let { SimpleDateFormat("EEEE, d MMMM yyyy", LOCALE_INDONESIA).format(it) }
        ?: tenggat.take(10)

/**
 * Tanggal relatif untuk daftar:
 * "Hari ini · 16.30", "Besok · 09.00", "Kemarin · 08.00", selain itu "Rab, 16 Des · 23.59".
 * Jika tahunnya berbeda dari tahun ini, tahun ikut ditampilkan.
 */
internal fun waktuRelatif(tenggat: String): String {
    val jam = jamTenggat(tenggat)
    val tanggal = bacaTenggat(tenggat) ?: return "${tenggat.take(10)} · $jam"

    val formatHari = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val kalender = Calendar.getInstance()
    val hariIni = formatHari.format(kalender.time)
    kalender.add(Calendar.DAY_OF_MONTH, 1)
    val besok = formatHari.format(kalender.time)
    kalender.add(Calendar.DAY_OF_MONTH, -2)
    val kemarin = formatHari.format(kalender.time)

    val hariTugas = formatHari.format(tanggal)
    val tahunIni = hariIni.take(4) == hariTugas.take(4)

    val label = when (hariTugas) {
        hariIni -> "Hari ini"
        besok -> "Besok"
        kemarin -> "Kemarin"
        else -> SimpleDateFormat(if (tahunIni) "EEE, d MMM" else "EEE, d MMM yyyy", LOCALE_INDONESIA)
            .format(tanggal)
    }
    return "$label · $jam"
}
