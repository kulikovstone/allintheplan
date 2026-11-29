package com.allintheplan.feature.hello.screen.hello

import androidx.compose.runtime.Composable
import com.allintheplan.feature.hello.screen.hello.desktop.HelloDesktopScreen
import com.allintheplan.ui.layout.DeviceLayout

@Composable
internal fun HelloScreen(error: String? = null, onContinue: () -> Unit) {
    DeviceLayout(desktop = { HelloDesktopScreen(error = error, onContinue = onContinue) })
}
