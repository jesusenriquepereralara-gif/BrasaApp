package com.ejemplo.brasa.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Paleta tomada de los diseños (tonos de brasa, crema y carbón)
val Brasa = Color(0xFFB8430F)
val BrasaOscuro = Color(0xFF8A2E06)
val BrasaClaro = Color(0xFFFCE9DC)
val Crema = Color(0xFFFFF8F2)
val Carbon = Color(0xFF2A1810)
val TextoSuave = Color(0xFF7A6458)
val Borde = Color(0xFFF0E2D8)
val Verde = Color(0xFF2E7D32)
val VerdeClaro = Color(0xFFE6F4E7)
val Dorado = Color(0xFFF2A93B)

private val Esquema = lightColorScheme(
    primary = Brasa,
    onPrimary = Color.White,
    primaryContainer = BrasaClaro,
    onPrimaryContainer = BrasaOscuro,
    secondary = Verde,
    onSecondary = Color.White,
    background = Crema,
    onBackground = Carbon,
    surface = Color.White,
    onSurface = Carbon,
    surfaceVariant = Color(0xFFF7EFE9),
    onSurfaceVariant = TextoSuave,
    outline = Borde,
)

private val Tipografia = Typography(
    headlineSmall = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, lineHeight = 28.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 24.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 20.sp),
    titleSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 18.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 15.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 11.sp, lineHeight = 14.sp),
)

@Composable
fun BrasaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Esquema, typography = Tipografia, content = content)
}
