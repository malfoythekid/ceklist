package id.ac.ub.ceklist.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// Tema utama sesuai desain Figma CEKLIST
private val LightColorScheme = lightColorScheme(

    primary = CeklistBlue,
    onPrimary = Color.White,
    primaryContainer = LightBlue,
    onPrimaryContainer = DeepBlue,

    secondary = SecondaryText,
    onSecondary = Color.White,
    secondaryContainer = CeklistNeutral,
    onSecondaryContainer = PrimaryText,

    tertiary = PriorityLow,
    onTertiary = Color.White,

    background = CeklistBackground,
    onBackground = PrimaryText,

    surface = CeklistSurface,
    onSurface = PrimaryText,

    surfaceVariant = CeklistNeutral,
    onSurfaceVariant = SecondaryText,

    outline = CeklistBorder,
    outlineVariant = CeklistBorder,

    error = PriorityHigh,
    onError = Color.White,
    errorContainer = HighBackground,
    onErrorContainer = PriorityHigh
)

// Tema gelap alternatif
private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFADC2FF),
    onPrimary = Color(0xFF12285F),

    secondary = Color(0xFFB9C2D1),

    background = Color(0xFF101521),
    onBackground = Color(0xFFF1F2F5),

    surface = Color(0xFF1B2230),
    onSurface = Color(0xFFF1F2F5),

    error = Color(0xFFFFB4AB)
)

@Composable
fun CeklistTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {

    val colorScheme = when {

        dynamicColor &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {

            val context = LocalContext.current

            if (darkTheme) {
                dynamicDarkColorScheme(context)
            } else {
                dynamicLightColorScheme(context)
            }
        }

        darkTheme -> DarkColorScheme

        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}