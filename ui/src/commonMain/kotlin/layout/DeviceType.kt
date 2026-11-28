package com.mkulikov.taskb.ui.layout

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

enum class DeviceType {
    Desktop,
    Tablet,
    Phone,
}

val LocalDeviceType = staticCompositionLocalOf { DeviceType.Desktop }

internal fun <T> DeviceType.selectLayout(desktop: T, tablet: T? = null, phone: T? = null): T? = when (this) {
    DeviceType.Desktop -> desktop
    DeviceType.Tablet -> tablet
    DeviceType.Phone -> phone
}

@Composable
fun DeviceLayout(
    desktop: @Composable () -> Unit,
    tablet: (@Composable () -> Unit)? = null,
    phone: (@Composable () -> Unit)? = null,
) {
    val content = LocalDeviceType.current.selectLayout(desktop = desktop, tablet = tablet, phone = phone)
    if (content == null) MissingDeviceLayout() else content()
}
