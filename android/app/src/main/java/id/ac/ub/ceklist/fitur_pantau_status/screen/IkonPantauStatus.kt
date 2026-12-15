package id.ac.ub.ceklist.fitur_pantau_status.screen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/*
 * Ikon-ikon kecil untuk UC-2, digambar sendiri dengan Canvas.
 * Tujuannya supaya tidak perlu menambah library ikon baru di build.gradle.
 * Semua ikon digambar pada kotak 24 x 24 lalu diskalakan ke ukuran yang diminta.
 */

/** Jenis ikon yang tersedia. */
enum class JenisIkon {
    CENTANG, JAM, PERINGATAN, DAFTAR, KALENDER, BENDERA, DOKUMEN, PANAH_KIRI, CENTANG_SELESAI,
    PENSIL, SAMPAH, BENDERA_PENUH, CHEVRON_KANAN, URUNGKAN
}

@Composable
fun IkonUc2(
    jenis: JenisIkon,
    warna: Color,
    modifier: Modifier = Modifier,
    ukuran: Dp = 20.dp
) {
    Canvas(modifier = modifier.size(ukuran)) {
        val s = size.minDimension / 24f
        val garis = Stroke(width = 2f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)

        fun p(x: Float, y: Float) = Offset(x * s, y * s)

        fun garisLurus(x1: Float, y1: Float, x2: Float, y2: Float) =
            drawLine(warna, p(x1, y1), p(x2, y2), strokeWidth = 2f * s, cap = StrokeCap.Round)

        when (jenis) {
            JenisIkon.CENTANG -> {
                val path = Path().apply {
                    moveTo(5f * s, 12.5f * s)
                    lineTo(10f * s, 17.5f * s)
                    lineTo(19f * s, 7f * s)
                }
                drawPath(path, warna, style = garis)
            }

            JenisIkon.JAM -> {
                drawCircle(warna, radius = 9f * s, center = p(12f, 12f), style = garis)
                garisLurus(12f, 7.5f, 12f, 12f)
                garisLurus(12f, 12f, 15f, 14f)
            }

            JenisIkon.PERINGATAN -> {
                val path = Path().apply {
                    moveTo(12f * s, 3.5f * s)
                    lineTo(21.5f * s, 20f * s)
                    lineTo(2.5f * s, 20f * s)
                    close()
                }
                drawPath(path, warna, style = garis)
                garisLurus(12f, 9.5f, 12f, 13.5f)
                drawCircle(warna, radius = 1.2f * s, center = p(12f, 16.8f))
            }

            JenisIkon.DAFTAR -> {
                garisLurus(10f, 6f, 20f, 6f)
                garisLurus(10f, 12f, 20f, 12f)
                garisLurus(10f, 18f, 20f, 18f)
                drawCircle(warna, radius = 1.3f * s, center = p(5f, 6f))
                drawCircle(warna, radius = 1.3f * s, center = p(5f, 12f))
                drawCircle(warna, radius = 1.3f * s, center = p(5f, 18f))
            }

            JenisIkon.KALENDER -> {
                drawRoundRect(
                    warna,
                    topLeft = p(3.5f, 5f),
                    size = Size(17f * s, 15.5f * s),
                    cornerRadius = CornerRadius(2.5f * s),
                    style = garis
                )
                garisLurus(3.5f, 10f, 20.5f, 10f)
                garisLurus(8f, 3f, 8f, 6.5f)
                garisLurus(16f, 3f, 16f, 6.5f)
            }

            JenisIkon.BENDERA -> {
                garisLurus(5f, 3.5f, 5f, 21f)
                val path = Path().apply {
                    moveTo(5f * s, 4.5f * s)
                    lineTo(18.5f * s, 4.5f * s)
                    lineTo(15.5f * s, 9f * s)
                    lineTo(18.5f * s, 13.5f * s)
                    lineTo(5f * s, 13.5f * s)
                }
                drawPath(path, warna, style = garis)
            }

            JenisIkon.DOKUMEN -> {
                val path = Path().apply {
                    moveTo(14f * s, 3f * s)
                    lineTo(6.5f * s, 3f * s)
                    lineTo(6.5f * s, 21f * s)
                    lineTo(18.5f * s, 21f * s)
                    lineTo(18.5f * s, 7.5f * s)
                    close()
                }
                drawPath(path, warna, style = garis)
                garisLurus(9.5f, 12.5f, 15.5f, 12.5f)
                garisLurus(9.5f, 16.5f, 15.5f, 16.5f)
            }

            JenisIkon.PANAH_KIRI -> {
                garisLurus(19f, 12f, 5f, 12f)
                garisLurus(5f, 12f, 11f, 6f)
                garisLurus(5f, 12f, 11f, 18f)
            }

            JenisIkon.PENSIL -> {
                val path = Path().apply {
                    moveTo(15.5f * s, 4.5f * s)
                    lineTo(19.5f * s, 8.5f * s)
                    lineTo(8.5f * s, 19.5f * s)
                    lineTo(4f * s, 20f * s)
                    lineTo(4.5f * s, 15.5f * s)
                    close()
                }
                drawPath(path, warna, style = garis)
                garisLurus(13f, 7f, 17f, 11f)
            }

            JenisIkon.SAMPAH -> {
                garisLurus(4f, 6.5f, 20f, 6.5f)
                garisLurus(9.5f, 6.5f, 10f, 3.5f)
                garisLurus(10f, 3.5f, 14f, 3.5f)
                garisLurus(14f, 3.5f, 14.5f, 6.5f)
                val path = Path().apply {
                    moveTo(6f * s, 6.5f * s)
                    lineTo(7f * s, 20.5f * s)
                    lineTo(17f * s, 20.5f * s)
                    lineTo(18f * s, 6.5f * s)
                }
                drawPath(path, warna, style = garis)
                garisLurus(10f, 10.5f, 10f, 16.5f)
                garisLurus(14f, 10.5f, 14f, 16.5f)
            }

            JenisIkon.BENDERA_PENUH -> {
                garisLurus(5f, 3.5f, 5f, 21f)
                val path = Path().apply {
                    moveTo(5f * s, 4f * s)
                    lineTo(19f * s, 4f * s)
                    lineTo(15.5f * s, 9f * s)
                    lineTo(19f * s, 14f * s)
                    lineTo(5f * s, 14f * s)
                    close()
                }
                drawPath(path, warna) // terisi penuh
                drawPath(path, warna, style = garis)
            }

            JenisIkon.CHEVRON_KANAN -> {
                garisLurus(9f, 5.5f, 15.5f, 12f)
                garisLurus(15.5f, 12f, 9f, 18.5f)
            }

            JenisIkon.CENTANG_SELESAI -> gambarCentangTebal(warna, s)

            // Panah putar balik (undo), dipakai di tombol "Tandai belum selesai"
            JenisIkon.URUNGKAN -> {
                val busur = Path().apply {
                    moveTo(5f * s, 10f * s)
                    lineTo(14.5f * s, 10f * s)
                    cubicTo(18f * s, 10f * s, 20f * s, 12.5f * s, 20f * s, 15f * s)
                    cubicTo(20f * s, 17.5f * s, 18f * s, 19.5f * s, 14.5f * s, 19.5f * s)
                    lineTo(11f * s, 19.5f * s)
                }
                drawPath(busur, warna, style = garis)
                val kepala = Path().apply {
                    moveTo(9f * s, 6f * s)
                    lineTo(5f * s, 10f * s)
                    lineTo(9f * s, 14f * s)
                }
                drawPath(kepala, warna, style = garis)
            }
        }
    }
}

/** Centang yang sedikit lebih tebal, dipakai di dalam lingkaran status. */
private fun DrawScope.gambarCentangTebal(warna: Color, s: Float) {
    val path = Path().apply {
        moveTo(6f * s, 12.5f * s)
        lineTo(10.5f * s, 17f * s)
        lineTo(18f * s, 8f * s)
    }
    drawPath(path, warna, style = Stroke(width = 2.6f * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
}
