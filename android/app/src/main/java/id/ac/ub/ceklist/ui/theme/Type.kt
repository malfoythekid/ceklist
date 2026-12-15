package id.ac.ub.ceklist.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import id.ac.ub.ceklist.R

// Font Nunito (file .ttf ada di res/font). Lisensi: SIL Open Font License.
val Nunito = FontFamily(
    Font(R.font.nunito_regular, FontWeight.Normal),
    Font(R.font.nunito_medium, FontWeight.Medium),
    Font(R.font.nunito_semibold, FontWeight.SemiBold),
    Font(R.font.nunito_bold, FontWeight.Bold),
    Font(R.font.nunito_extrabold, FontWeight.ExtraBold)
)

private fun gaya(ukuran: TextUnit, tinggiBaris: TextUnit, tebal: FontWeight) =
    TextStyle(fontFamily = Nunito, fontWeight = tebal, fontSize = ukuran, lineHeight = tinggiBaris)

/**
 * Skala tipografi CEKLIST, mengikuti design system di desain hi-fi.
 * Pakai lewat MaterialTheme.typography.xxx, jangan menulis fontSize sendiri di layar.
 *
 * | Peran                           | Gaya           | Ukuran/baris | Tebal      |
 * | Angka besar di kartu            | displaySmall   | 28/32        | ExtraBold  |
 * | Judul halaman (Tugas Saya)      | headlineLarge  | 32/40        | ExtraBold  |
 * | Judul sheet / judul tugas detail| headlineMedium | 24/32        | ExtraBold  |
 * | Judul bar atas / judul seksi    | titleLarge     | 18/24        | ExtraBold  |
 * | Judul kelompok daftar           | titleMedium    | 16/24        | ExtraBold  |
 * | Judul item tugas                | titleSmall     | 16/24        | Bold       |
 * | Isi utama                       | bodyLarge      | 16/24        | SemiBold   |
 * | Subjudul / isi pendek           | bodyMedium     | 14/20        | SemiBold   |
 * | Keterangan (waktu, label info)  | bodySmall      | 12/16        | SemiBold   |
 * | Tombol, label kartu             | labelLarge     | 14/20        | ExtraBold  |
 * | Chip prioritas / status         | labelMedium    | 12/16        | ExtraBold  |
 * | Teks sangat kecil               | labelSmall     | 11/16        | Bold       |
 */
val Typography = Typography(
    displayLarge = gaya(48.sp, 56.sp, FontWeight.ExtraBold),
    displayMedium = gaya(40.sp, 48.sp, FontWeight.ExtraBold),
    displaySmall = gaya(28.sp, 32.sp, FontWeight.ExtraBold),

    headlineLarge = gaya(32.sp, 40.sp, FontWeight.ExtraBold),
    headlineMedium = gaya(24.sp, 32.sp, FontWeight.ExtraBold),
    headlineSmall = gaya(20.sp, 28.sp, FontWeight.ExtraBold),

    titleLarge = gaya(18.sp, 24.sp, FontWeight.ExtraBold),
    titleMedium = gaya(16.sp, 24.sp, FontWeight.ExtraBold),
    titleSmall = gaya(16.sp, 24.sp, FontWeight.Bold),

    bodyLarge = gaya(16.sp, 24.sp, FontWeight.SemiBold),
    bodyMedium = gaya(14.sp, 20.sp, FontWeight.SemiBold),
    bodySmall = gaya(12.sp, 16.sp, FontWeight.SemiBold),

    labelLarge = gaya(14.sp, 20.sp, FontWeight.ExtraBold),
    labelMedium = gaya(12.sp, 16.sp, FontWeight.ExtraBold),
    labelSmall = gaya(11.sp, 16.sp, FontWeight.Bold)
)
