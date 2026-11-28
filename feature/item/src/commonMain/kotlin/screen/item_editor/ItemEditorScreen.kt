package com.mkulikov.taskb.feature.item.screen.item_editor

import androidx.compose.runtime.Composable
import com.mkulikov.taskb.feature.item.screen.item_editor.desktop.ItemEditorDesktopScreen
import com.mkulikov.taskb.ui.layout.DeviceLayout

@Composable
internal fun ItemEditorScreen(
    state: ItemEditorState,
    onIntent: (ItemEditorIntent) -> Unit,
    onBack: () -> Unit,
    onChooseGroup: () -> Unit,
) {
    DeviceLayout(
        desktop = {
            ItemEditorDesktopScreen(state = state, onIntent = onIntent, onBack = onBack, onChooseGroup = onChooseGroup)
        },
    )
}
