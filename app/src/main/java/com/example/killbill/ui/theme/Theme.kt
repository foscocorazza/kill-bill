package com.example.killbill.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = KillBillYellow,
    secondary = KillBillBlack,
    tertiary = KillBillRed,
    background = KillBillBlack,
    surface = KillBillBlack,
    onPrimary = KillBillBlack,
    onSecondary = KillBillYellow,
    onTertiary = KillBillBlack,
    onBackground = KillBillYellow,
    onSurface = KillBillYellow,
)

private val LightColorScheme = lightColorScheme(
    primary = KillBillYellow,
    secondary = KillBillBlack,
    tertiary = KillBillRed,
    background = KillBillBlack,
    surface = KillBillBlack,
    onPrimary = KillBillBlack,
    onSecondary = KillBillYellow,
    onTertiary = KillBillBlack,
    onBackground = KillBillYellow,
    onSurface = KillBillYellow,
)

object KillBillTheme {
    val colorScheme: androidx.compose.material3.ColorScheme
        @Composable
        @ReadOnlyComposable
        get() = LocalColorScheme.current

    val typography: androidx.compose.material3.Typography
        @Composable
        @ReadOnlyComposable
        get() = LocalTypography.current
}

private val LocalColorScheme = staticCompositionLocalOf {
    lightColorScheme()
}

private val LocalTypography = staticCompositionLocalOf {
    Typography
}


@Composable
fun KillBillTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = darkTheme
        }
    }

    CompositionLocalProvider(
        LocalColorScheme provides colorScheme,
        LocalTypography provides Typography
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
