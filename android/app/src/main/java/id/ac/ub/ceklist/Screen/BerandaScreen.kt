package id.ac.ub.ceklist.Screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.ub.ceklist.data.Tugas
import id.ac.ub.ceklist.fitur_pantau_status.viewmodel.PantauStatusViewModel
import id.ac.ub.ceklist.ui.komponen.BarNavigasiCeklist
import id.ac.ub.ceklist.ui.komponen.MenuNavigasi
import id.ac.ub.ceklist.fitur_pantau_status.screen.LabelPrioritas
import id.ac.ub.ceklist.fitur_pantau_status.screen.LingkaranStatus
import id.ac.ub.ceklist.ui.komponen.bayanganKartu
import id.ac.ub.ceklist.ui.komponen.tombolNavy
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import id.ac.ub.ceklist.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun BerandaScreen(
    onTambahTugas: () -> Unit,
    onPantauTugas: () -> Unit,
    onBukaDetail: (Int) -> Unit,
    onKeRekap: () -> Unit = {},
    berandaViewModel: PantauStatusViewModel = viewModel()
) {

    val uiState by berandaViewModel.uiState.collectAsState()

    val locale = Locale("id", "ID")
    val formatTanggal = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val formatJudul = SimpleDateFormat("EEEE, dd MMMM", locale)
    val formatBulan = SimpleDateFormat("MMMM yyyy", locale)

    val hariIni = Calendar.getInstance()
    val tanggalHariIni = formatTanggal.format(hariIni.time)

    var tanggalDipilih by rememberSaveable {
        mutableStateOf(tanggalHariIni)
    }

    // Mengambil data dari backend
    LaunchedEffect(Unit) {
        berandaViewModel.muatDaftarTugas()
    }

    // Menghitung progres hari ini
    val tugasHariIni = uiState.daftarTugas.filter {
        it.tenggat.take(10) == tanggalHariIni
    }

    val total = tugasHariIni.size
    val selesai = tugasHariIni.count { it.selesai == 1 }
    val terlambat = tugasHariIni.count {
        it.status == "overdue" && it.selesai == 0
    }

    val sisa = total - selesai - terlambat

    val progres = if (total == 0) {
        0f
    } else {
        selesai.toFloat() / total
    }

    val persen = (progres * 100).toInt()

    // Daftar tugas berdasarkan tanggal pilihan
    val tugasTerpilih = uiState.daftarTugas
        .filter {
            it.tenggat.take(10) == tanggalDipilih
        }
        .sortedBy { it.tenggat }

    // Membuat kalender mingguan
    val kalenderTerpilih = Calendar.getInstance().apply {
        time = formatTanggal.parse(tanggalDipilih)
            ?: hariIni.time
    }

    val awalMinggu = kalenderTerpilih.clone() as Calendar

    val selisihHari =
        (awalMinggu.get(Calendar.DAY_OF_WEEK) + 5) % 7

    awalMinggu.add(Calendar.DAY_OF_MONTH, -selisihHari)

    val daftarHari = (0..6).map { index ->
        (awalMinggu.clone() as Calendar).apply {
            add(Calendar.DAY_OF_MONTH, index)
        }
    }

    Scaffold(
        containerColor = CeklistBackground,

        bottomBar = {
            BarNavigasiCeklist(
                menuAktif = MenuNavigasi.BERANDA,
                // Menekan Beranda saat sudah di Beranda: kembali ke tanggal hari ini
                onKeBeranda = { tanggalDipilih = tanggalHariIni },
                onKeTugas = onPantauTugas,
                onKeRekap = onKeRekap,
                onTambahTugas = onTambahTugas
            )
        }

    ) { paddingScaffold ->

        LazyColumn(
            // Bar navigasi melayang di atas daftar: hanya padding atas yang dipakai,
            // padding bawah dipindah ke contentPadding supaya daftar terlihat tembus di belakang bar
            modifier = Modifier
                .padding(top = paddingScaffold.calculateTopPadding())
                .fillMaxSize(),

            contentPadding = PaddingValues(
                start = 20.dp, end = 20.dp, top = 20.dp,
                bottom = paddingScaffold.calculateBottomPadding() + 20.dp
            ),

            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            // HEADER BERANDA
            item {

                Text(
                    text = formatJudul.format(hariIni.time),
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText
                )

                Text(
                    text = "Halo!",
                    style = MaterialTheme.typography.headlineLarge,
                    color = PrimaryText
                )

                Text(
                    text = "Satu langkah kecil tetap berarti.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText
                )
            }

            // PROGRESS CARD
            item {

                // Kartu progres: gradasi navy + hiasan lingkaran, sama dengan kartu filter "Semua" di Tugas Saya
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .tombolNavy(RoundedCornerShape(24.dp))
                        .drawBehind {
                            val hiasan = Color.White.copy(alpha = 0.10f)
                            val pusat = Offset(size.width, 0f)
                            drawCircle(hiasan, radius = size.height * 0.95f, center = pusat)
                            drawCircle(hiasan, radius = size.height * 0.55f, center = pusat)
                        }
                ) {

                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {

                            Box(
                                modifier = Modifier.size(76.dp),
                                contentAlignment = Alignment.Center
                            ) {

                                CircularProgressIndicator(
                                    progress = { progres },
                                    modifier = Modifier.fillMaxSize(),
                                    color = Color.White,
                                    trackColor = Color.White.copy(alpha = 0.25f),
                                    strokeWidth = 6.dp
                                )

                                Text(
                                    text = "$persen%",
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }

                            Column {

                                Text(
                                    text = "Progres hari ini",
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleLarge
                                )

                                Text(
                                    text = "$selesai dari $total tugas selesai",
                                    color = Color.White.copy(alpha = 0.85f),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            LabelProgres("Selesai $selesai")
                            LabelProgres("Sisa $sisa")
                            LabelProgres("Terlambat $terlambat")
                        }
                    }
                }
            }

            // KALENDER
            item {

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(
                            text = formatBulan.format(
                                kalenderTerpilih.time
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            color = PrimaryText,
                            modifier = Modifier.weight(1f)
                        )

                        TextButton(
                            onClick = {
                                val sebelumnya =
                                    kalenderTerpilih.clone() as Calendar

                                sebelumnya.add(Calendar.DAY_OF_MONTH, -7)

                                tanggalDipilih =
                                    formatTanggal.format(sebelumnya.time)
                            }
                        ) {
                            Text("‹", style = MaterialTheme.typography.titleLarge, color = PrimaryText)
                        }

                        TextButton(
                            onClick = {
                                val berikutnya =
                                    kalenderTerpilih.clone() as Calendar

                                berikutnya.add(Calendar.DAY_OF_MONTH, 7)

                                tanggalDipilih =
                                    formatTanggal.format(berikutnya.time)
                            }
                        ) {
                            Text("›", style = MaterialTheme.typography.titleLarge, color = PrimaryText)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        daftarHari.forEach { hari ->

                            val tanggal =
                                formatTanggal.format(hari.time)

                            val dipilih = tanggal == tanggalDipilih

                            val adaTugas = uiState.daftarTugas.any {
                                it.tenggat.take(10) == tanggal
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        tanggalDipilih = tanggal
                                    },

                                horizontalAlignment = Alignment.CenterHorizontally,

                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {

                                Text(
                                    text = SimpleDateFormat(
                                        "EEE",
                                        locale
                                    ).format(hari.time).take(1),

                                    color = SecondaryText,
                                    style = MaterialTheme.typography.bodySmall
                                )

                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(
                                            if (dipilih)
                                                WarnaNavyBeranda
                                            else
                                                Color.Transparent,

                                            RoundedCornerShape(50)
                                        ),

                                    contentAlignment = Alignment.Center
                                ) {

                                    Text(
                                        text = hari.get(
                                            Calendar.DAY_OF_MONTH
                                        ).toString(),

                                        color = if (dipilih)
                                            Color.White
                                        else
                                            PrimaryText,
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .background(
                                            if (adaTugas)
                                                WarnaNavyBeranda
                                            else
                                                Color.Transparent,

                                            RoundedCornerShape(50)
                                        )
                                )
                            }
                        }
                    }
                }
            }

            // JUDUL DAFTAR TUGAS
            item {

                Text(
                    text = "${formatJudul.format(kalenderTerpilih.time)} · ${tugasTerpilih.size} tugas",
                    style = MaterialTheme.typography.titleLarge,
                    color = PrimaryText
                )
            }

            // INFORMASI TUGAS TERLAMBAT
            val jumlahTerlambat = tugasTerpilih.count {
                it.status == "overdue" && it.selesai == 0
            }

            if (jumlahTerlambat > 0) {

                item {

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = HighBackground
                    ) {

                        Text(
                            text = "$jumlahTerlambat tugas lewat tenggat",

                            color = PriorityHigh,

                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),

                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            when {

                uiState.sedangMemuat -> {

                    item {

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),

                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }

                uiState.pesanError != null -> {

                    item {

                        Text(
                            text = uiState.pesanError.orEmpty(),
                            color = PriorityHigh
                        )

                        TextButton(
                            onClick = {
                                berandaViewModel.muatDaftarTugas()
                            }
                        ) {
                            Text("Coba lagi")
                        }
                    }
                }

                tugasTerpilih.isEmpty() -> {

                    item {

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 30.dp),

                            horizontalAlignment = Alignment.CenterHorizontally,

                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {

                            Text(
                                text = "Tidak ada tugas",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                text = "Pilih tanggal lain atau tambah tugas baru",
                                style = MaterialTheme.typography.bodySmall,
                                color = SecondaryText
                            )

                            // Tombol bergaya sama dengan tombol "+" (token tombolNavy)
                            Box(
                                modifier = Modifier
                                    .height(48.dp)
                                    .tombolNavy(RoundedCornerShape(50))
                                    .clickable(onClick = onTambahTugas)
                                    .padding(horizontal = 24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Tambah tugas",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }

                else -> {

                    items(
                        items = tugasTerpilih,
                        key = { it.id }
                    ) { tugas ->

                        KartuTugasBeranda(
                            tugas = tugas,
                            onKlik = {
                                onBukaDetail(tugas.id)
                            },
                            // Memakai logika ubah status dari PantauStatusViewModel (UC-2),
                            // ViewModel yang memang sudah dipakai Beranda untuk memuat tugas
                            onCentang = {
                                berandaViewModel.ubahStatusSelesai(tugas)
                            }
                        )
                    }
                }
            }
        }
    }
}

// Label kecil pada kartu progres
@Composable
private fun LabelProgres(teks: String) {

    Surface(
        shape = RoundedCornerShape(50),
        color = Color.White.copy(alpha = 0.15f)
    ) {
        Text(
            text = teks,
            color = Color.White,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(
                horizontal = 8.dp,
                vertical = 5.dp
            )
        )
    }
}

// Kartu tugas berdasarkan data API.
// Lingkaran centang dan label prioritas memakai komponen yang sama dengan item di Tugas Saya (UC-2),
// supaya tampilan tugas sama di semua halaman.
@Composable
private fun KartuTugasBeranda(
    tugas: Tugas,
    onKlik: () -> Unit,
    onCentang: () -> Unit
) {

    val sudahSelesai = tugas.selesai == 1

    Row(
        modifier = Modifier.fillMaxWidth(),

        verticalAlignment = Alignment.CenterVertically,

        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        Text(
            text = tugas.tenggat.drop(11).take(5),
            style = MaterialTheme.typography.bodySmall,
            color = SecondaryText
        )

        // Kartu putih dengan bayangan yang sama seperti kartu di Tugas Saya (token bayanganKartu)
        Box(
            modifier = Modifier
                .weight(1f)
                .bayanganKartu(RoundedCornerShape(18.dp))
                .background(CeklistSurface, RoundedCornerShape(18.dp))
                .clip(RoundedCornerShape(18.dp))
                .clickable(onClick = onKlik)
        ) {

            Row(
                modifier = Modifier.padding(14.dp),

                verticalAlignment = Alignment.CenterVertically,

                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                // Lingkaran centang: kosong = belum, terisi + centang = selesai (sama dengan UC-2)
                LingkaranStatus(
                    selesai = sudahSelesai,
                    onKlik = onCentang,
                    ukuran = 22.dp
                )

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = tugas.judul,

                        style = MaterialTheme.typography.titleSmall,

                        color = if (sudahSelesai)
                            MutedText else PrimaryText,

                        textDecoration = if (sudahSelesai)
                            TextDecoration.LineThrough
                        else
                            TextDecoration.None
                    )

                    Text(
                        text = tugas.tenggat.drop(11).take(5),
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText
                    )
                }

                // Bendera + label Indonesia (Rendah / Sedang / Tinggi), sama dengan UC-2
                LabelPrioritas(urgensi = tugas.urgensi)
            }
        }
    }
}

/** Navy yang sama dengan kartu "Semua", tombol "+", dan tombol "Tandai selesai". */
private val WarnaNavyBeranda = Color(0xFF1E40AF)
