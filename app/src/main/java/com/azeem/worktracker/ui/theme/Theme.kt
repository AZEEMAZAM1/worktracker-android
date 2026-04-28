package com.azeem.worktracker.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary           = Green40,
    onPrimary         = Color.White,
    primaryContainer  = GreenContainer,
    onPrimaryContainer = OnGreenContainer,
    secondary         = Green40,
    onSecondary       = Color.White,
    error             = ErrorRed,
    onError           = Color.White,
    errorContainer    = ErrorContainer,
    background        = Neutral99,
    onBackground      = Neutral10,
    surface           = Neutral99,
    onSurface         = Neutral10,
    surfaceVariant    = NeutralVariant90,
    onSurfaceVariant  = NeutralVariant30,
    outline           = NeutralVariant80,
)

private val DarkColorScheme = darkColorScheme(
    primary           = Green80,
    onPrimary         = Color(0xFF003910),
    primaryContainer  = Green40,
    onPrimaryContainer = Green90,
    secondary         = Green80,
    onSecondary       = Color(0xFF003910),
    error             = Color(0xFFF2B8B5),
    onError           = Color(0xFF601410),
    errorContainer    = Color(0xFF8C1D18),
    background        = Neutral10,
    onBackground      = Neutral90,
    surface           = Neutral10,
    onSurface         = Neutral90,
    surfaceVariant    = NeutralVariant30,
    onSurfaceVariant  = NeutralVariant80,
    outline           = NeutralVariant30,
)

/**
 * WorkTracker Material 3 theme.
 * Uses dynamic color on Android 12+ and falls back to the green palette on older devices.
 */
@Composable
fun WorkTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else      -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = WorkTrackerTypography,
        content     = content,
    )
}
