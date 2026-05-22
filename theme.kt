package com.mindmatrix.nammovastra.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Ilkal silk-inspired palette
val IlkalDeepRed = Color(0xFF8B1A1A)
val IlkalGold = Color(0xFFD4A017)
val IlkalCream = Color(0xFFFAF3E0)
val IlkalDarkBrown = Color(0xFF3E2723)
val IlkalTeal = Color(0xFF00695C)
val IlkalLightGold = Color(0xFFF5D67C)
val IlkalSurface = Color(0xFFFFF8F0)
val IlkalOnSurface = Color(0xFF1C1008)

private val LightColorScheme = lightColorScheme(
    primary = IlkalDeepRed,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDAD6),
    onPrimaryContainer = IlkalDarkBrown,
    secondary = IlkalGold,
    onSecondary = IlkalDarkBrown,
    secondaryContainer = Color(0xFFFFF0C2),
    onSecondaryContainer = Color(0xFF251A00),
    tertiary = IlkalTeal,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFB2DFDB),
    onTertiaryContainer = Color(0xFF00201C),
    background = IlkalSurface,
    onBackground = IlkalOnSurface,
    surface = IlkalCream,
    onSurface = IlkalOnSurface,
    surfaceVariant = Color(0xFFF3E5D4),
    onSurfaceVariant = Color(0xFF52443C),
    outline = Color(0xFF85736A),
    error = Color(0xFFBA1A1A),
    onError = Color.White,
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFFFB4AB),
    onPrimary = Color(0xFF690005),
    primaryContainer = IlkalDeepRed,
    onPrimaryContainer = Color(0xFFFFDAD6),
    secondary = IlkalLightGold,
    onSecondary = Color(0xFF3E2E00),
    secondaryContainer = Color(0xFF5A4300),
    onSecondaryContainer = Color(0xFFFFF0C2),
    tertiary = Color(0xFF80CBC4),
    onTertiary = Color(0xFF00352F),
    tertiaryContainer = IlkalTeal,
    onTertiaryContainer = Color(0xFFB2DFDB),
    background = Color(0xFF1A0F0A),
    onBackground = Color(0xFFF0E0D0),
    surface = Color(0xFF261810),
    onSurface = Color(0xFFEDD5C5),
    surfaceVariant = Color(0xFF52443C),
    onSurfaceVariant = Color(0xFFD7C2B8),
    outline = Color(0xFFA08D84),
)

@Composable
fun NammaVastraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = NammaVastraTypography,
        shapes = NammaVastraShapes,
        content = content
    )
}