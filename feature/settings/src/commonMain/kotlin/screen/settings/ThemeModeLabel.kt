package com.allintheplan.feature.settings.screen.settings

import com.allintheplan.feature.settings.api.model.ThemeMode
import com.allintheplan.feature.settings.resources.*
import org.jetbrains.compose.resources.StringResource

internal val ThemeMode.labelResource: StringResource
    get() = when (this) {
        ThemeMode.System -> Res.string.theme_system
        ThemeMode.Light -> Res.string.theme_light
        ThemeMode.Dark -> Res.string.theme_dark
    }
