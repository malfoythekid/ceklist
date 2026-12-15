package id.ac.ub.ceklist.fitur_rekap_produktivitas.screen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.ub.ceklist.data.Tugas
import id.ac.ub.ceklist.fitur_rekap_produktivitas.viewmodel.RekapProduktivitasViewModel
import id.ac.ub.ceklist.fitur_rekap_produktivitas.viewmodel.TitikRekapBulanan
import id.ac.ub.ceklist.fitur_rekap_produktivitas.viewmodel.formatTanggalIndonesia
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
import id.ac.ub.ceklist.ui.theme.PrimaryText
import id.ac.ub.ceklist.ui.theme.PriorityHigh
import id.ac.ub.ceklist.ui.theme.PriorityLow
import id.ac.ub.ceklist.ui.theme.SecondaryText
import kotlin.math.max

/* ------------------------------------------------------------------
 * UC-3: Halaman "Rekap"
 * Menampilkan ringkasan produktivitas bulanan:
 * 1. Pemilih bulan & tahun
 * 2. Kartu statistik 2x2 (Selesai, Belum selesai, Terlambat, Tingkat selesai)
 * 3. Progress bar tingkat penyelesaian + pembanding bulan lalu
 * 4. Grafik donat distribusi status tugas
 * 5. Grafik batang tren bulanan sepanjang tahun (GET /api/rekap?tahun=)
 * 6. Daftar tugas selesai pada bulan terpilih
 * ------------------------------------------------------------------ */

@Composable
fun RekapProduktivitasScreen(
    onKeBeranda: () -> Unit = {},
    onKeTugas: () -> Unit = {},
    onTambahTugas: () -> Unit = {},
    onBukaDetailTugas: (Int) -> Unit = {},
    rekapViewModel: RekapProduktivitasViewModel = viewModel()
) {
    val uiState by rekapViewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        rekapViewModel.muatRekap()
    }

    Scaffold(
        containerColor = CeklistBackground,
        bottomBar = {
            BarNavigasiRekap(
                onKeBeranda = onKeBeranda,
                onKeTugas = onKeTugas,
                onTambahTugas = onTambahTugas
            )
        }
    ) { paddingScaffold ->
        LazyColumn(
            modifier = Modifier
                .padding(paddingScaffold)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // HEADER REKAP
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Rekap",
                            style = MaterialTheme.typography.headlineLarge,
                            color = PrimaryText
                        )
                        Text(
                            text = "Ringkasan produktivitas bulanan",
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = CeklistSurface,
                        shadowElevation = 2.dp
                    ) {
                        IconButton(onClick = { rekapViewModel.muatRekap() }) {
                            IkonRekap(
                                jenis = JenisIkonRekap.MUAT_ULANG,
                                warna = CeklistBlue,
                                ukuran = 20.dp
                            )
                        }
                    }
                }
            }

            // PEMILIH BULAN & TAHUN
            item {
                PemilihBulanCard(
                    labelBulanTahun = uiState.labelBulanTahun,
                    onSebelumnya = { rekapViewModel.bulanSebelumnya() },
                    onBerikutnya = { rekapViewModel.bulanBerikutnya() }
                )
            }

            // GARIS LOADING TIPIS SAAT REFRESH
            if (uiState.sedangMemuat && uiState.titikBulanan.isNotEmpty()) {
                item {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        color = CeklistBlue,
                        trackColor = LightBlue
                    )
                }
            }

            when {
                uiState.sedangMemuat && uiState.titikBulanan.isEmpty() -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = CeklistBlue)
                        }
                    }
                }

                uiState.pesanError != null && uiState.titikBulanan.isEmpty() -> {
                    item {
                        KartuErrorRekap(
                            pesan = uiState.pesanError.orEmpty(),
                            onCobaLagi = { rekapViewModel.muatRekap() }
                        )
                    }
                }

                else -> {
                    if (uiState.pesanError != null) {
                        item {
                            KartuErrorRekap(
                                pesan = uiState.pesanError.orEmpty(),
                                onCobaLagi = { rekapViewModel.muatRekap() }
                            )
                        }
                    }

                    // KARTU STATISTIK 2x2
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                KartuStatistikRekap(
                                    label = "Tugas selesai",
                                    nilai = uiState.jumlahSelesai.toString(),
                                    ikon = JenisIkonRekap.CENTANG,
                                    gradasi = listOf(PriorityLow, Color(0xFF2E9E66)),
                                    modifier = Modifier.weight(1f)
                                )
                                KartuStatistikRekap(
                                    label = "Belum selesai",
                                    nilai = uiState.jumlahBelum.toString(),
                                    ikon = JenisIkonRekap.JAM,
                                    gradasi = listOf(Color(0xFF3D4A5C), Color(0xFF5B677A)),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                KartuStatistikRekap(
                                    label = "Terlambat",
                                    nilai = uiState.jumlahTerlambat.toString(),
                                    ikon = JenisIkonRekap.PERINGATAN,
                                    gradasi = listOf(Color(0xFFB42318), PriorityHigh),
                                    modifier = Modifier.weight(1f)
                                )
                                KartuStatistikRekap(
                                    label = "Tingkat selesai",
                                    nilai = "${uiState.persenSelesai}%",
                                    ikon = JenisIkonRekap.GRAFIK,
                                    gradasi = listOf(DeepBlue, CeklistBlue),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // KARTU TINGKAT PENYELESAIAN
                    item {
                        KartuProgresPenyelesaian(
                            selesai = uiState.jumlahSelesai,
                            total = uiState.totalTugas,
                            persen = uiState.persenSelesai,
                            selisihBulanLalu = uiState.selisihSelesaiBulanLalu
                        )
                    }

                    // GRAFIK DONAT DISTRIBUSI STATUS
                    item {
                        KartuDistribusiStatus(
                            selesai = uiState.jumlahSelesai,
                            belum = uiState.jumlahBelum,
                            terlambat = uiState.jumlahTerlambat,
                            total = uiState.totalTugas
                        )
                    }

                    // GRAFIK BATANG TREN BULANAN
                    item {
                        KartuTrenTahunan(
                            tahun = uiState.tahunDipilih,
                            bulanDipilih = uiState.bulanDipilih,
                            totalSelesaiTahunIni = uiState.totalSelesaiTahunIni,
                            titikBulanan = uiState.titikBulanan,
                            onPilihBulan = { bulan -> rekapViewModel.pilihBulan(bulan) }
                        )
                    }

                    // DAFTAR TUGAS SELESAI BULAN INI
                    item {
                        KartuDaftarSelesaiBulanIni(
                            daftarTugas = uiState.tugasSelesaiBulanIni,
                            onKlikTugas = onBukaDetailTugas
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PemilihBulanCard(
    labelBulanTahun: String,
    onSebelumnya: () -> Unit,
    onBerikutnya: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = CeklistSurface,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onSebelumnya) {
                IkonRekap(
                    jenis = JenisIkonRekap.PANAH_KIRI,
                    warna = PrimaryText,
                    ukuran = 20.dp
                )
            }
            Text(
                text = labelBulanTahun,
                style = MaterialTheme.typography.titleMedium,
                color = PrimaryText,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = onBerikutnya) {
                IkonRekap(
                    jenis = JenisIkonRekap.PANAH_KANAN,
                    warna = PrimaryText,
                    ukuran = 20.dp
                )
            }
        }
    }
}

@Composable
private fun KartuStatistikRekap(
    label: String,
    nilai: String,
    ikon: JenisIkonRekap,
    gradasi: List<Color>,
    modifier: Modifier = Modifier
) {
    val bentuk = RoundedCornerShape(24.dp)
    Box(
        modifier = modifier
            .height(104.dp)
            .clip(bentuk)
            .background(Brush.linearGradient(gradasi))
    ) {
        // Hiasan lingkaran transparan di pojok kanan atas sesuai desain hi-fi
        Canvas(modifier = Modifier.fillMaxSize()) {
            val warnaHiasan = Color.White.copy(alpha = 0.12f)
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
                        .background(Color.White.copy(alpha = 0.22f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    IkonRekap(jenis = ikon, warna = Color.White, ukuran = 18.dp)
                }
                Spacer(Modifier.weight(1f))
                Text(
                    text = nilai,
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Text(
                text = label,
                color = Color.White,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun KartuProgresPenyelesaian(
    selesai: Int,
    total: Int,
    persen: Int,
    selisihBulanLalu: Int?
) {
    val progres = if (total == 0) 0f else (selesai.toFloat() / total.toFloat()).coerceIn(0f, 1f)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = CeklistSurface
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Tingkat penyelesaian",
                    style = MaterialTheme.typography.titleMedium,
                    color = PrimaryText
                )
                Text(
                    text = "$persen%",
                    style = MaterialTheme.typography.titleLarge,
                    color = CeklistBlue,
                    fontWeight = FontWeight.Bold
                )
            }

            LinearProgressIndicator(
                progress = { progres },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = CeklistBlue,
                trackColor = LightBlue
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "$selesai dari $total tugas selesai",
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText
                )
                if (selisihBulanLalu != null) {
                    val (teks, warnaTeks, warnaLatar) = when {
                        selisihBulanLalu > 0 -> Triple("+$selisihBulanLalu vs bln lalu", PriorityLow, LowBackground)
                        selisihBulanLalu < 0 -> Triple("$selisihBulanLalu vs bln lalu", PriorityHigh, HighBackground)
                        else -> Triple("Sama dgn bln lalu", SecondaryText, CeklistNeutral)
                    }
                    Surface(shape = RoundedCornerShape(50), color = warnaLatar) {
                        Text(
                            text = teks,
                            color = warnaTeks,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KartuDistribusiStatus(
    selesai: Int,
    belum: Int,
    terlambat: Int,
    total: Int
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = CeklistSurface
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Distribusi status",
                style = MaterialTheme.typography.titleMedium,
                color = PrimaryText
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Box(
                    modifier = Modifier.size(116.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val ketebalan = 16.dp.toPx()
                        val diameter = size.minDimension - ketebalan
                        val topLeft = Offset(ketebalan / 2f, ketebalan / 2f)
                        val ukuranArc = Size(diameter, diameter)
                        val gayaStroke = Stroke(width = ketebalan, cap = StrokeCap.Butt)

                        if (total <= 0) {
                            drawArc(
                                color = CeklistNeutral,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = ukuranArc,
                                style = gayaStroke
                            )
                        } else {
                            val segmen = listOf(
                                selesai to PriorityLow,
                                belum to CeklistBlue,
                                terlambat to PriorityHigh
                            ).filter { it.first > 0 }

                            val sisaTotal = segmen.sumOf { it.first }.coerceAtLeast(1)
                            var sudutMulai = -90f
                            segmen.forEach { (jumlah, warna) ->
                                val sweep = (jumlah.toFloat() / sisaTotal.toFloat()) * 360f
                                drawArc(
                                    color = warna,
                                    startAngle = sudutMulai,
                                    sweepAngle = sweep,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = ukuranArc,
                                    style = gayaStroke
                                )
                                sudutMulai += sweep
                            }
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = total.toString(),
                            style = MaterialTheme.typography.titleLarge,
                            color = PrimaryText,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Tugas",
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BarisLegendaDonat("Selesai", selesai, total, PriorityLow)
                    BarisLegendaDonat("Belum selesai", belum, total, CeklistBlue)
                    BarisLegendaDonat("Terlambat", terlambat, total, PriorityHigh)
                }
            }
        }
    }
}

@Composable
private fun BarisLegendaDonat(
    label: String,
    jumlah: Int,
    total: Int,
    warna: Color
) {
    val persen = if (total == 0) 0 else ((jumlah.toFloat() / total.toFloat()) * 100f).toInt()
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(warna, CircleShape)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = PrimaryText,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "$jumlah ($persen%)",
            style = MaterialTheme.typography.bodySmall,
            color = SecondaryText,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun KartuTrenTahunan(
    tahun: Int,
    bulanDipilih: Int,
    totalSelesaiTahunIni: Int,
    titikBulanan: List<TitikRekapBulanan>,
    onPilihBulan: (Int) -> Unit
) {
    val maksimum = max(1, titikBulanan.maxOfOrNull { it.jumlahSelesai } ?: 1)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = CeklistSurface
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Tren produktivitas $tahun",
                    style = MaterialTheme.typography.titleMedium,
                    color = PrimaryText
                )
                Surface(shape = RoundedCornerShape(50), color = LightBlue) {
                    Text(
                        text = "Total: $totalSelesaiTahunIni selesai",
                        color = DeepBlue,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                titikBulanan.forEach { titik ->
                    val dipilih = titik.bulan == bulanDipilih
                    val rasio = (titik.jumlahSelesai.toFloat() / maksimum.toFloat()).coerceIn(0f, 1f)
                    val tinggiBatangDp = (92f * rasio).dp.coerceAtLeast(4.dp)

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onPilihBulan(titik.bulan) }
                            .padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Text(
                            text = if (titik.jumlahSelesai > 0 || dipilih) titik.jumlahSelesai.toString() else "",
                            fontSize = 10.sp,
                            fontWeight = if (dipilih) FontWeight.Bold else FontWeight.Medium,
                            color = if (dipilih) CeklistBlue else SecondaryText,
                            maxLines = 1
                        )
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.68f)
                                .height(tinggiBatangDp)
                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 3.dp, bottomEnd = 3.dp))
                                .background(
                                    when {
                                        dipilih -> CeklistBlue
                                        titik.jumlahSelesai > 0 -> CeklistBlue.copy(alpha = 0.35f)
                                        else -> CeklistNeutral
                                    }
                                )
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = titik.labelSingkat,
                            fontSize = 10.sp,
                            fontWeight = if (dipilih) FontWeight.Bold else FontWeight.Normal,
                            color = if (dipilih) CeklistBlue else SecondaryText,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KartuDaftarSelesaiBulanIni(
    daftarTugas: List<Tugas>,
    onKlikTugas: (Int) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = CeklistSurface
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Tugas selesai bulan ini",
                    style = MaterialTheme.typography.titleMedium,
                    color = PrimaryText
                )
                Text(
                    text = daftarTugas.size.toString(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedText
                )
            }

            if (daftarTugas.isEmpty()) {
                Text(
                    text = "Belum ada tugas selesai di bulan ini",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedText,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                daftarTugas.forEachIndexed { index, tugas ->
                    val (labelPrioritas, warnaPrioritas, latarPrioritas) = when (tugas.urgensi) {
                        "rendah" -> Triple("Low", PriorityLow, LowBackground)
                        "tinggi" -> Triple("High", PriorityHigh, HighBackground)
                        else -> Triple("Medium", Color(0xFF925600), MediumBackground)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onKlikTugas(tugas.id) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(PriorityLow, CircleShape)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tugas.judul,
                                style = MaterialTheme.typography.bodyMedium,
                                color = PrimaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Selesai ${formatTanggalIndonesia(tugas.waktu_selesai ?: tugas.tenggat)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SecondaryText
                            )
                        }
                        Surface(shape = RoundedCornerShape(50), color = latarPrioritas) {
                            Text(
                                text = labelPrioritas,
                                color = warnaPrioritas,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                    if (index < daftarTugas.lastIndex) {
                        HorizontalDivider(color = CeklistBorder)
                    }
                }
            }
        }
    }
}

@Composable
private fun KartuErrorRekap(
    pesan: String,
    onCobaLagi: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = CeklistSurface
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Ups, ada masalah",
                style = MaterialTheme.typography.titleMedium,
                color = PriorityHigh
            )
            Text(
                text = pesan,
                style = MaterialTheme.typography.bodySmall,
                color = SecondaryText
            )
            TextButton(onClick = onCobaLagi) {
                Text("Coba lagi", color = CeklistBlue)
            }
        }
    }
}

@Composable
private fun BarNavigasiRekap(
    onKeBeranda: () -> Unit,
    onKeTugas: () -> Unit,
    onTambahTugas: () -> Unit
) {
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
                TextButton(onClick = onKeTugas) {
                    Text("Tugas", color = SecondaryText, fontSize = 12.sp)
                }
                TextButton(onClick = {}) {
                    Text("Rekap", color = CeklistBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
