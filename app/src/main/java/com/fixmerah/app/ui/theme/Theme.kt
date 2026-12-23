package com.fixmerah.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.darkColorScheme
import io.github.suqi8.coui.kmp.theme.lightColorScheme

// F-Red keeps its own red brand color instead of following the device's Monet/dynamic color,
// so the app looks the same red on every phone — mirrors the original FixMerahTheme intent.
private val LightColors = lightColorScheme(primary = FRedPrimary)
private val DarkColors = darkColorScheme(primary = FRedPrimaryDark)

/**
 * App-wide COUI theme. Wraps [COUITheme] with F-Red's red color scheme and keeps the Android
 * status bar in sync with the current background color (COUI itself is a Compose Multiplatform
 * library and does not touch the platform window).
 */
@Composable
fun FRedTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkColors else LightColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        val context = LocalContext.current
        SideEffect {
            val activity = context as? Activity
            activity?.window?.let { window ->
                window.statusBarColor = colors.backgroundWithCard.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            }
        }
    }

    COUITheme(colors = colors, content = content)
}
