package com.mkulikov.taskb.feature.calendar.screen.calendar

import androidx.compose.runtime.Composable
import com.mkulikov.taskb.feature.calendar.screen.calendar.desktop.CalendarDesktopScreen
import com.mkulikov.taskb.feature.item.api.ItemEditorRoute
import com.mkulikov.taskb.ui.layout.DeviceLayout

@Composable
internal fun CalendarScreen(
    state: CalendarState,
    onIntent: (CalendarIntent) -> Unit,
    onOpenGroups: () -> Unit,
    onOpenSettings: () -> Unit,
    onCreateItem: (ItemEditorRoute) -> Unit,
    onOpenItem: (CalendarItem) -> Unit,
) {
    DeviceLayout(
        desktop = {
            CalendarDesktopScreen(
                state = state,
                onIntent = onIntent,
                onOpenGroups = onOpenGroups,
                onOpenSettings = onOpenSettings,
                onCreateItem = onCreateItem,
                onOpenItem = onOpenItem,
            )
        },
    )
}
