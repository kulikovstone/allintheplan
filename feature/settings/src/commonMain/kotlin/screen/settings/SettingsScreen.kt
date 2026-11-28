package com.mkulikov.taskb.feature.settings.screen.settings

import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.LocalUriHandler
import com.mkulikov.taskb.feature.settings.screen.settings.desktop.SettingsDesktopScreen
import com.mkulikov.taskb.feature.settings.screen.settings.phone.SettingsPhoneScreen
import com.mkulikov.taskb.ui.layout.DeviceLayout
import com.mkulikov.taskb.ui.theme.TaskBTheme

@Composable
internal fun SettingsScreen(state: SettingsState, onIntent: (SettingsIntent) -> Unit, onBack: () -> Unit) {
    val colors = TaskBTheme.colors
    val openUri = LocalUriHandler.current::openUri
    val query = rememberTextFieldState(initialText = state.query)
    val currentQuery by rememberUpdatedState(newValue = state.query)
    val currentOnIntent by rememberUpdatedState(newValue = onIntent)
    LaunchedEffect(key1 = state.query) {
        if (query.text.toString() != state.query) query.setTextAndPlaceCursorAtEnd(text = state.query)
    }
    LaunchedEffect(key1 = query) {
        snapshotFlow { query.text.toString() }.collect { text ->
            if (text != currentQuery) currentOnIntent(SettingsIntent.Search(query = text))
        }
    }

    DeviceLayout(
        desktop = {
            SettingsDesktopScreen(
                state = state,
                query = query,
                colors = colors,
                onIntent = onIntent,
                onOpenUri = openUri,
                onBack = onBack,
            )
        },
        phone = {
            SettingsPhoneScreen(
                state = state,
                query = query,
                colors = colors,
                onIntent = onIntent,
                onOpenUri = openUri,
                onBack = onBack,
            )
        },
    )
}
