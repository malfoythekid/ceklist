package id.ac.ub.ceklist.fitur_rekap_produktivitas.screen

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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/*
 * Ikon-ikon Canvas untuk UC-3 (Rekap Produktivitas), mengikuti gaya IkonUc2
 * agar tidak perlu menambah dependensi material-icons baru di build.gradle.
 */
enum class JenisIkonRekap {
    CENTANG, JAM, PERINGATAN, GRAFIK, PANAH_KIRI, PANAH_KANAN, MUAT_ULANG
}

@Composable
fun IkonRekap(
    jenis: JenisIkonRekap,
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
            JenisIkonRekap.CENTANG -> {
                val path = Path().apply {
                    moveTo(5f * s, 12.5f * s)
                    lineTo(10f * s, 17.5f * s)
                    lineTo(19f * s, 7f * s)
                }
                drawPath(path, warna, style = garis)
            }

            JenisIkonRekap.JAM -> {
                drawCircle(warna, radius = 9f * s, center = p(12f, 12f), style = garis)
                garisLurus(12f, 7.5f, 12f, 12f)
                garisLurus(12f, 12f, 15f, 14f)
            }

            JenisIkonRekap.PERINGATAN -> {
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

            JenisIkonRekap.GRAFIK -> {
                drawRoundRect(
                    color = warna,
                    topLeft = p(4f, 13f),
                    size = Size(3.5f * s, 7f * s),
                    cornerRadius = CornerRadius(1f * s),
                    style = garis
                )
                drawRoundRect(
                    color = warna,
                    topLeft = p(10.25f, 8.5f),
                    size = Size(3.5f * s, 11.5f * s),
                    cornerRadius = CornerRadius(1f * s),
                    style = garis
                )
                drawRoundRect(
                    color = warna,
                    topLeft = p(16.5f, 4f),
                    size = Size(3.5f * s, 16f * s),
                    cornerRadius = CornerRadius(1f * s),
                    style = garis
                )
            }

            JenisIkonRekap.PANAH_KIRI -> {
                val path = Path().apply {
                    moveTo(15f * s, 6f * s)
                    lineTo(9f * s, 12f * s)
                    lineTo(15f * s, 18f * s)
                }
                drawPath(path, warna, style = garis)
            }

            JenisIkonRekap.PANAH_KANAN -> {
                val path = Path().apply {
                    moveTo(9f * s, 6f * s)
                    lineTo(15f * s, 12f * s)
                    lineTo(9f * s, 18f * s)
                }
                drawPath(path, warna, style = garis)
            }

            JenisIkonRekap.MUAT_ULANG -> {
                drawArc(
                    color = warna,
                    startAngle = -45f,
                    sweepAngle = 290f,
                    useCenter = false,
                    topLeft = p(4.5f, 4.5f),
                    size = Size(15f * s, 15f * s),
                    style = garis
                )
                val path = Path().apply {
                    moveTo(15.5f * s, 4f * s)
                    lineTo(19.5f * s, 7.5f * s)
                    lineTo(14.5f * s, 9f * s)
                }
                drawPath(path, warna, style = garis)
            }
        }
    }
}
