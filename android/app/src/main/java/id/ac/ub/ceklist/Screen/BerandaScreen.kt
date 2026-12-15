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

                        TextButton(
                            onClick = {
                                tanggalDipilih = tanggalHariIni
                            }
                        ) {
                            Text("Beranda", fontSize = 12.sp)
                        }

                        TextButton(
                            onClick = onPantauTugas
                        ) {
                            Text(
                                "Tugas",
                                color = SecondaryText,
                                fontSize = 12.sp
                            )
                        }

                        // UC-3: Rekap produktivitas bulanan
                        TextButton(
                            onClick = onKeRekap
                        ) {
                            Text(
                                "Rekap",
                                color = SecondaryText,
                                fontSize = 12.sp
                            )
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

    ) { paddingScaffold ->

        LazyColumn(
            modifier = Modifier
                .padding(paddingScaffold)
                .fillMaxSize(),

            contentPadding = PaddingValues(20.dp),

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

                Card(
                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(24.dp),

                    colors = CardDefaults.cardColors(
                        containerColor = DeepBlue
                    ),

                    elevation = CardDefaults.cardElevation(6.dp)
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
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                            }

                            Column {

                                Text(
                                    text = "Progres hari ini",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )

                                Text(
                                    text = "$selesai dari $total tugas selesai",
                                    color = Color.White.copy(alpha = 0.85f),
                                    style = MaterialTheme.typography.bodySmall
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
                            Text("‹", fontSize = 24.sp)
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
                            Text("›", fontSize = 24.sp)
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
                                    fontSize = 12.sp
                                )

                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(
                                            if (dipilih)
                                                CeklistBlue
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
                                            PrimaryText
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .background(
                                            if (adaTugas)
                                                CeklistBlue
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
                    style = MaterialTheme.typography.titleMedium,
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

                            TextButton(
                                onClick = onTambahTugas,

                                colors = ButtonDefaults.textButtonColors(
                                    containerColor = LightBlue
                                )
                            ) {
                                Text("Tambah tugas")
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
            fontSize = 10.sp,
            modifier = Modifier.padding(
                horizontal = 8.dp,
                vertical = 5.dp
            )
        )
    }
}

// Kartu tugas berdasarkan data API
@Composable
private fun KartuTugasBeranda(
    tugas: Tugas,
    onKlik: () -> Unit
) {

    val sudahSelesai = tugas.selesai == 1

    val (label, warna, latar) = when (tugas.urgensi) {

        "rendah" -> Triple(
            "Low",
            PriorityLow,
            LowBackground
        )

        "tinggi" -> Triple(
            "High",
            PriorityHigh,
            HighBackground
        )

        else -> Triple(
            "Medium",
            Color(0xFF925600),
            MediumBackground
        )
    }

    Row(
        modifier = Modifier.fillMaxWidth(),

        verticalAlignment = Alignment.CenterVertically,

        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        Text(
            text = tugas.tenggat.drop(11).take(5),
            fontSize = 11.sp,
            color = SecondaryText
        )

        Card(
            modifier = Modifier
                .weight(1f)
                .clickable(onClick = onKlik),

            shape = RoundedCornerShape(18.dp),

            colors = CardDefaults.cardColors(
                containerColor = CeklistSurface
            ),

            elevation = CardDefaults.cardElevation(3.dp)
        ) {

            Row(
                modifier = Modifier.padding(14.dp),

                verticalAlignment = Alignment.CenterVertically,

                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                Text(
                    text = if (sudahSelesai) "●" else "○",
                    color = if (sudahSelesai)
                        StatusSelesai else SecondaryText,
                    fontSize = 20.sp
                )

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = tugas.judul,

                        style = MaterialTheme.typography.bodyMedium,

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

                Surface(
                    shape = RoundedCornerShape(50),
                    color = latar
                ) {

                    Text(
                        text = label,
                        color = warna,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(
                            horizontal = 9.dp,
                            vertical = 5.dp
                        )
                    )
                }
            }
        }
    }
}