package com.example.appfase1.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = MarronPan,
    onPrimary = Blanco,
    primaryContainer = MarronTostado,
    onPrimaryContainer = Blanco,
    secondary = AmarilloQueso,
    onSecondary = MarronTexto,
    background = Crema,
    onBackground = MarronTexto,
    surface = Blanco,
    onSurface = MarronTexto,
    error = RojoError
)

private val DarkColorScheme = darkColorScheme(
    primary = TostadoClaro,
    onPrimary = MarronTexto,
    primaryContainer = MarronPan,
    onPrimaryContainer = CremaTexto,
    secondary = AmarilloQueso,
    onSecondary = MarronTexto,
    background = MarronNoche,
    onBackground = CremaTexto,
    surface = MarronSuperficie,
    onSurface = CremaTexto,
    error = RojoErrorClaro
)

//Siempre usamos nuestra paleta: no usamos los colores dinámicos de Android 12+,
//que cogerían los colores del fondo de pantalla del móvil
@Composable
fun AppBocadillosIesValledelJerteTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
