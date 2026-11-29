package com.allintheplan

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.allintheplan.core.database.AppDatabase
import com.allintheplan.di.AppDependencyGraph
import com.allintheplan.feature.settings.api.IThemeSettings
import com.allintheplan.ui.layout.DeviceType
import com.allintheplan.ui.layout.LocalDeviceType
import com.allintheplan.ui.theme.AppTheme
import org.koin.compose.KoinIsolatedContext
import org.koin.compose.koinInject

@Composable expect fun App()

@Composable
internal fun App(
    databaseFactory: () -> AppDatabase,
    deviceType: DeviceType,
    platformTheme: @Composable (Boolean) -> Unit = {},
) {
    val graph = remember(key1 = databaseFactory) { AppDependencyGraph(databaseFactory = databaseFactory) }
    KoinIsolatedContext(context = graph.application) {
        val themeSettings = koinInject<IThemeSettings>()
        val mode by themeSettings.themeMode.collectAsState()
        val darkTheme = mode.isDark(systemIsDark = isSystemInDarkTheme())
        AppTheme(darkTheme = darkTheme) {
            platformTheme(darkTheme)
            CompositionLocalProvider(value = LocalDeviceType provides deviceType) {
                AllInThePlanApp(settings = koinInject(), themeSettings = themeSettings)
            }
        }
    }
}
