package es.ieselrincon.saul.rutasgastronomicas.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Los mismos colores que usan las pantallas XML (res/values/colors.xml).
val Primario = Color(0xFFB3541E)
val PrimarioContenedor = Color(0xFFFFDBCB)
val SobrePrimarioContenedor = Color(0xFF3A1700)
val Secundario = Color(0xFF6B5D2F)
val SecundarioContenedor = Color(0xFFF4E2A7)
val SobreSecundarioContenedor = Color(0xFF221B00)
val Fondo = Color(0xFFFFF8F3)
val Tarjeta = Color(0xFFFFFFFF)
val Texto = Color(0xFF231A14)
val TextoSecundario = Color(0xFF53443B)
val Borde = Color(0xFFD8C2B8)
val Estrella = Color(0xFFE6A100)
val ErrorColor = Color(0xFFBA1A1A)

private val Colores = lightColorScheme(
    primary = Primario,
    onPrimary = Color.White,
    primaryContainer = PrimarioContenedor,
    onPrimaryContainer = SobrePrimarioContenedor,
    secondary = Secundario,
    onSecondary = Color.White,
    secondaryContainer = SecundarioContenedor,
    onSecondaryContainer = SobreSecundarioContenedor,
    background = Fondo,
    onBackground = Texto,
    surface = Fondo,
    onSurface = Texto,
    onSurfaceVariant = TextoSecundario,
    outline = Borde,
    error = ErrorColor
)

@Composable
fun RutasGastronomicasTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colores, content = content)
}
