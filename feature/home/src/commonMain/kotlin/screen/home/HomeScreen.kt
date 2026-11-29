package com.allintheplan.feature.home.screen.home

import androidx.compose.runtime.Composable
import com.allintheplan.feature.home.screen.home.desktop.HomeDesktopScreen
import com.allintheplan.ui.layout.DeviceLayout

@Composable
internal fun HomeScreen(
    appVersion: String,
    onGroupsClick: () -> Unit,
    onCalendarClick: () -> Unit,
    onSettingsClick: () -> Unit = {},
) {
    DeviceLayout(
        desktop = {
            HomeDesktopScreen(
                appVersion = appVersion,
                onGroupsClick = onGroupsClick,
                onCalendarClick = onCalendarClick,
                onSettingsClick = onSettingsClick,
            )
        },
    )
}
