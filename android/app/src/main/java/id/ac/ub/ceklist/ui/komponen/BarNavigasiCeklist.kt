package id.ac.ub.ceklist.ui.komponen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.ac.ub.ceklist.ui.theme.CeklistTheme

/** Menu di bar navigasi bawah. */
enum class MenuNavigasi { BERANDA, TUGAS, REKAP }

// Warna dan ukuran mengikuti desain hi-fi (ceklist-high-fidelity.html)
private val WarnaIkonAktif = Color(0xFF2F6BFF)
private val WarnaIkonPasif = Color(0xFF7A8296)
// Kaca: cukup tembus supaya daftar di belakang terlihat samar, tapi tetap kontras di atas kartu putih
private val WarnaPil = Color(0xFFF7F8FB).copy(alpha = 0.88f)
private val WarnaGarisPil = Color(0xFFD5DAE3)
private val WarnaMenuAktif = Color.White.copy(alpha = 0.95f)
// Sama dengan kartu filter "Semua" di Tugas Saya (navy)
private val GradasiTambah = listOf(Color(0xFF1E40AF), Color(0xFF1E3A8A))
private val TinggiBar = 72.dp
// Ukuran tombol "+". Ubah angka ini kalau ingin lebih besar/kecil
private val UkuranTombolTambah = 64.dp
private val UkuranTombolDalam = 56.dp   // sama dengan tombol menu di dalam pil
private val WarnaBayangan = Color(0xFF12172B)

/**
 * Bar navigasi bawah yang dipakai bersama oleh Beranda, Tugas Saya, dan Rekap.
 * Pil kaca transparan berisi 3 ikon dan tombol bulat "+" diletakkan berdampingan di tengah layar.
 * Latar bar transparan: daftar di layar terlihat tembus di belakang pil (layar memakai contentPadding bawah).
 */
@Composable
fun BarNavigasiCeklist(
    menuAktif: MenuNavigasi,
    onKeBeranda: () -> Unit,
    onKeTugas: () -> Unit,
    onKeRekap: () -> Unit,
    onTambahTugas: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(top = 24.dp, bottom = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            // Jarak pil dan tombol "+"
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Pil kaca berisi 3 menu
            Row(
                modifier = Modifier
                    .height(TinggiBar)
                    .shadow(
                        elevation = 20.dp,
                        shape = RoundedCornerShape(50),
                        ambientColor = WarnaBayangan.copy(alpha = 0.16f),
                        spotColor = WarnaBayangan.copy(alpha = 0.22f)
                    )
                    .clip(RoundedCornerShape(50))
                    .background(WarnaPil)
                    .border(1.dp, WarnaGarisPil, RoundedCornerShape(50))
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TombolMenu("Beranda", menuAktif == MenuNavigasi.BERANDA, onKeBeranda) { w -> gambarRumah(w) }
                TombolMenu("Tugas", menuAktif == MenuNavigasi.TUGAS, onKeTugas) { w -> gambarDaftar(w) }
                TombolMenu("Rekap", menuAktif == MenuNavigasi.REKAP, onKeRekap) { w -> gambarGrafik(w) }
            }

            // Tombol "+": lingkaran navy solid, sedikit lebih kecil dari tinggi pil supaya tampak setara
            Box(
                modifier = Modifier
                    .size(UkuranTombolTambah)
                    .shadow(
                        elevation = 20.dp,
                        shape = CircleShape,
                        ambientColor = WarnaBayangan.copy(alpha = 0.16f),
                        spotColor = WarnaBayangan.copy(alpha = 0.22f)
                    )
                    .clip(CircleShape)
                    .background(Brush.linearGradient(GradasiTambah))
                    .clickable(role = Role.Button, onClick = onTambahTugas)
                    .semantics { contentDescription = "Tambah tugas" },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(28.dp)) { gambarPlus(Color.White) }
            }
        }
    }
}

/** Satu tombol menu bulat 48dp. Menu aktif: lingkaran putih dengan bayangan tipis dan ikon biru. */
@Composable
private fun TombolMenu(
    label: String,
    aktif: Boolean,
    onKlik: () -> Unit,
    gambar: DrawScope.(Color) -> Unit
) {
    val dasar = Modifier.size(UkuranTombolDalam)
    val latar = if (aktif) {
        dasar
            .shadow(4.dp, CircleShape, spotColor = WarnaBayangan.copy(alpha = 0.10f))
            .clip(CircleShape)
            .background(WarnaMenuAktif)
            .border(1.dp, WarnaIkonAktif.copy(alpha = 0.10f), CircleShape)
    } else {
        dasar.clip(CircleShape)
    }
    Box(
        modifier = latar
            .clickable(role = Role.Button, onClick = onKlik)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) {
        val warna = if (aktif) WarnaIkonAktif else WarnaIkonPasif
        Canvas(modifier = Modifier.size(26.dp)) { gambar(warna) }
    }
}

// ---------- Gambar ikon (koordinat kotak 24 x 24, sama dengan SVG di desain) ----------

private fun DrawScope.t(x: Float, y: Float) = Offset(x / 24f * size.width, y / 24f * size.height)
private fun DrawScope.tebal(nilai: Float) = nilai / 24f * size.width

private fun DrawScope.garisPath(warna: Color, lebar: Float, tutup: Boolean, vararg titik: Pair<Float, Float>) {
    val path = Path().apply {
        titik.forEachIndexed { i, (x, y) ->
            val p = t(x, y)
            if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
        }
        if (tutup) close()
    }
    drawPath(path, warna, style = Stroke(width = tebal(lebar), cap = StrokeCap.Round, join = StrokeJoin.Round))
}

/** Rumah (Beranda). */
private fun DrawScope.gambarRumah(warna: Color) {
    garisPath(
        warna, 2f, true,
        4f to 10.5f, 12f to 4f, 20f to 10.5f, 20f to 19f, 19f to 20f, 14.5f to 20f,
        14.5f to 14.5f, 9.5f to 14.5f, 9.5f to 20f, 5f to 20f, 4f to 19f
    )
}

/** Daftar dengan centang (Tugas). */
private fun DrawScope.gambarDaftar(warna: Color) {
    listOf(6.5f, 12f, 17.5f).forEach { y ->
        garisPath(warna, 2f, false, 10.5f to y, 20f to y)
        garisPath(warna, 2f, false, 4f to y, 5.5f to (y + 1.5f), 8f to (y - 1f))
    }
}

/** Grafik batang (Rekap). */
private fun DrawScope.gambarGrafik(warna: Color) {
    garisPath(warna, 2f, false, 5f to 20f, 5f to 14f)
    garisPath(warna, 2f, false, 10f to 20f, 10f to 9f)
    garisPath(warna, 2f, false, 15f to 20f, 15f to 12f)
    garisPath(warna, 2f, false, 20f to 20f, 20f to 5f)
}

/** Tanda tambah (+). */
private fun DrawScope.gambarPlus(warna: Color) {
    garisPath(warna, 2.4f, false, 12f to 5f, 12f to 19f)
    garisPath(warna, 2.4f, false, 5f to 12f, 19f to 12f)
}

@Preview(showBackground = true, backgroundColor = 0xFFF1F2F5, widthDp = 360)
@Composable
fun PreviewBarNavigasiCeklist() {
    CeklistTheme {
        BarNavigasiCeklist(
            menuAktif = MenuNavigasi.TUGAS,
            onKeBeranda = {},
            onKeTugas = {},
            onKeRekap = {},
            onTambahTugas = {}
        )
    }
}
