package com.allintheplan.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import com.allintheplan.core.utils.time.DateLabels

@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkAppColors else LightAppColors
    val dates = rememberDateLabels() ?: return
    CompositionLocalProvider(LocalAppColors provides colors, LocalDateLabels provides dates) {
        MaterialTheme(
            colors = colors.toMaterialColors(darkTheme = darkTheme),
            typography = AppTypography.material,
            content = content,
        )
    }
}

object AppTheme {
    val colors: AppColors
        @Composable @ReadOnlyComposable get() = LocalAppColors.current

    val dates: DateLabels
        @Composable @ReadOnlyComposable get() = LocalDateLabels.current

    val typography: AppTypography
        get() = AppTypography
}
