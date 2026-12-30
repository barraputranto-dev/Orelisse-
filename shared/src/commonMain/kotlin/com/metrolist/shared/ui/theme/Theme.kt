package com.metrolist.shared.ui.theme

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.metrolist.shared.ui.haptics.MetrolistHapticsProvider

private val LightColors =
    lightColorScheme(
        primary = Color(0xFFC9757A),
        onPrimary = Color(0xFF121214),
        secondary = Color(0xFFB5995A),
        onSecondary = Color(0xFF121214),
        background = Color(0xFF121214),
        onBackground = Color(0xFFF3EDEA),
        surface = Color(0xFF1E1A19),
        onSurface = Color(0xFFF3EDEA),
        error = Color(0xFFB00020),
        onError = Color.White,
    )

private val DarkColors =
    darkColorScheme(
        primary = Color(0xFFC9757A),
        onPrimary = Color(0xFF121214),
        secondary = Color(0xFFB5995A),
        onSecondary = Color(0xFF121214),
        background = Color(0xFF121214),
        onBackground = Color(0xFFF3EDEA),
        surface = Color(0xFF1E1A19),
        onSurface = Color(0xFFF3EDEA),
        error = Color(0xFFCF6679),
        onError = Color.Black,
    )

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MetrolistTheme(
    useDarkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colors = if (useDarkTheme) DarkColors else LightColors

    val motionScheme = rememberAppMotionScheme()
    MaterialExpressiveTheme(
        colorScheme = animateColorScheme(colors, motionScheme),
        motionScheme = motionScheme,
        typography = Typography(),
        content = { AppMotionProvider { MetrolistHapticsProvider(content) } },
    )
}
