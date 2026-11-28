package com.mkulikov.taskb.feature.hello.screen.hello

import androidx.compose.runtime.Composable
import com.mkulikov.taskb.feature.hello.screen.hello.desktop.HelloDesktopScreen
import com.mkulikov.taskb.ui.layout.DeviceLayout

@Composable
internal fun HelloScreen(error: String? = null, onContinue: () -> Unit) {
    DeviceLayout(desktop = { HelloDesktopScreen(error = error, onContinue = onContinue) })
}
