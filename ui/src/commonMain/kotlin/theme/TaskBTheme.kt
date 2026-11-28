package com.mkulikov.taskb.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import com.mkulikov.taskb.core.utils.time.DateLabels

@Composable
fun TaskBTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkTaskBColors else LightTaskBColors
    val dates = rememberDateLabels() ?: return
    CompositionLocalProvider(LocalTaskBColors provides colors, LocalDateLabels provides dates) {
        MaterialTheme(
            colors = colors.toMaterialColors(darkTheme = darkTheme),
            typography = TaskBTypography.material,
            content = content,
        )
    }
}

object TaskBTheme {
    val colors: TaskBColors
        @Composable @ReadOnlyComposable get() = LocalTaskBColors.current

    val dates: DateLabels
        @Composable @ReadOnlyComposable get() = LocalDateLabels.current

    val typography: TaskBTypography
        get() = TaskBTypography
}
