package com.allintheplan.feature.home.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.allintheplan.core.navigation.IAppNavigator
import com.allintheplan.core.navigation.INavEntry
import com.allintheplan.feature.calendar.api.CalendarRoute
import com.allintheplan.feature.group.api.GroupsRoute
import com.allintheplan.feature.home.api.HomeRoute
import com.allintheplan.feature.home.screen.home.HomeScreen
import com.allintheplan.feature.settings.api.SettingsRoute

internal class HomeNavEntry(private val appVersion: String) : INavEntry {
    override fun register(scope: EntryProviderScope<NavKey>, navigator: IAppNavigator) {
        scope.entry<HomeRoute> {
            HomeScreen(
                appVersion = appVersion,
                onGroupsClick = { navigator.navigate(key = GroupsRoute) },
                onCalendarClick = { navigator.replaceAll(key = CalendarRoute) },
                onSettingsClick = { navigator.navigate(key = SettingsRoute) },
            )
        }
    }
}
