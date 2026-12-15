package id.ac.ub.ceklist.ui.komponen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/*
 * Token gaya bersama CEKLIST (gaya kaca/glass + bayangan).
 * Dipakai oleh bar navigasi, kartu putih, dan tombol ikon supaya tampilannya konsisten.
 */

/** Warna dasar bayangan (biru tua kehitaman, bukan hitam murni, supaya lembut). */
val WarnaBayangan = Color(0xFF12172B)

/** Kaca putih: putih keabuan 88% opak. Tetap terbaca di atas kartu putih. */
val WarnaKacaPutih = Color(0xFFF7F8FB).copy(alpha = 0.88f)

/** Garis tepi kaca putih. */
val GarisKacaPutih = Color(0xFFD5DAE3)

/**
 * Bayangan kartu (kartu putih di Detail dan kartu daftar di Tugas Saya).
 * Hanya bayangan "spot" (jatuh ke bawah), tanpa bayangan "ambient" di sekeliling,
 * supaya kartu yang tersusun dari banyak baris tidak memunculkan garis di sambungannya.
 */
fun Modifier.bayanganKartu(bentuk: Shape): Modifier = shadow(
    elevation = 6.dp,
    shape = bentuk,
    ambientColor = Color.Transparent,
    spotColor = WarnaBayangan.copy(alpha = 0.14f)
)

/** Bayangan elemen melayang (bar navigasi bawah dan tombol "+"). */
fun Modifier.bayanganMelayang(bentuk: Shape): Modifier = shadow(
    elevation = 20.dp,
    shape = bentuk,
    ambientColor = WarnaBayangan.copy(alpha = 0.16f),
    spotColor = WarnaBayangan.copy(alpha = 0.22f)
)

/**
 * Kaca berwarna (tombol ikon Edit/Hapus): gradasi dari kilau putih di atas ke warna tint di bawah,
 * dengan garis tepi warna tipis. Tetap jelas biru/merah tapi terasa seperti kaca.
 */
fun Modifier.kacaBerwarna(warna: Color, bentuk: Shape): Modifier = this
    .bayanganKartu(bentuk)
    .clip(bentuk)
    .background(
        Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.85f), warna.copy(alpha = 0.22f))
        )
    )
    .background(warna.copy(alpha = 0.08f))
    .border(1.dp, warna.copy(alpha = 0.30f), bentuk)

/** Gradasi navy: tombol "+", tombol "Tandai selesai", dan kartu filter "Semua". */
val GradasiNavy = listOf(Color(0xFF1E40AF), Color(0xFF1E3A8A))

/**
 * Kaca putih melayang: pil navbar dan tombol kembali.
 * Bayangan melayang + isi kaca putih 88% + garis tepi tipis.
 */
fun Modifier.kacaPutih(bentuk: Shape): Modifier = this
    .bayanganMelayang(bentuk)
    .clip(bentuk)
    .background(WarnaKacaPutih)
    .border(1.dp, GarisKacaPutih, bentuk)

/** Tombol utama navy: sama dengan tombol "+" (bayangan melayang + gradasi navy). */
fun Modifier.tombolNavy(bentuk: Shape): Modifier = this
    .bayanganMelayang(bentuk)
    .clip(bentuk)
    .background(Brush.linearGradient(GradasiNavy))
