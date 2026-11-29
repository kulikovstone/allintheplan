package com.allintheplan.feature.settings.api

import com.allintheplan.feature.settings.api.model.ThemeMode
import kotlinx.coroutines.flow.StateFlow

interface IThemeSettings {
    val themeMode: StateFlow<ThemeMode>

    suspend fun loadThemeMode()

    suspend fun setThemeMode(mode: ThemeMode)
}
