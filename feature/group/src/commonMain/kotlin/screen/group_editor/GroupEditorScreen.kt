package com.mkulikov.taskb.feature.group.screen.group_editor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.mkulikov.taskb.feature.group.screen.group_editor.desktop.GroupEditorDesktopScreen
import com.mkulikov.taskb.feature.group.screen.group_editor.phone.GroupEditorPhoneScreen
import com.mkulikov.taskb.ui.layout.DeviceLayout
import com.mkulikov.taskb.ui.theme.TaskBTheme

@Composable
internal fun GroupEditorScreen(state: GroupEditorState, onIntent: (GroupEditorIntent) -> Unit, onBack: () -> Unit) {
    val colors = TaskBTheme.colors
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
