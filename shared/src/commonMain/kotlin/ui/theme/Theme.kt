package ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.MaterialTheme
import androidx.compose.material.darkColors
import androidx.compose.material.lightColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import model.preferences.DisplayMode
import org.koin.compose.viewmodel.koinViewModel
import ui.preferences.SettingsViewModel


private val DarkColorPalette = darkColors(
    primary = Purple700,
    primaryVariant = Purple500,
    secondary = Teal700,
    background = Color.Black,
    onBackground = Color.White,
    onSurface = Color.LightGray,
    onPrimary = Color.White
)

private val LightColorPalette = lightColors(
    primary = Purple500,
    primaryVariant = Purple700,
    secondary = Teal200,
    background = Color.White
)


@Composable
fun DnDHelperTheme(darkTheme: Boolean = isSystemInDarkTheme(), settingsViewModel: SettingsViewModel = koinViewModel(), content: @Composable() () -> Unit) {
    val colors = when(settingsViewModel.userSettings.collectAsStateWithLifecycle().value.displayMode)  {
        DisplayMode.Dark -> DarkColorPalette
        DisplayMode.Light -> LightColorPalette
        DisplayMode.System -> if(darkTheme) DarkColorPalette else LightColorPalette
    }

    MaterialTheme(
        colors = colors,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}