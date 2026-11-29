package com.allintheplan.feature.group.screen.group_editor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.allintheplan.feature.group.screen.group_editor.desktop.GroupEditorDesktopScreen
import com.allintheplan.feature.group.screen.group_editor.phone.GroupEditorPhoneScreen
import com.allintheplan.ui.layout.DeviceLayout
import com.allintheplan.ui.theme.AppTheme

@Composable
internal fun GroupEditorScreen(state: GroupEditorState, onIntent: (GroupEditorIntent) -> Unit, onBack: () -> Unit) {
    val colors = AppTheme.colors
    val actions = remember(key1 = onIntent) { GroupEditorActions(onIntent = onIntent) }

    DeviceLayout(
        desktop = {
            GroupEditorDesktopScreen(state = state, colors = colors, actions = actions, onBack = onBack)
        },
        phone = {
            GroupEditorPhoneScreen(state = state, colors = colors, actions = actions, onBack = onBack)
        },
    )
}
