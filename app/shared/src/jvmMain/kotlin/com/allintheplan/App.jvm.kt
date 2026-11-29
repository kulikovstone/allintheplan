package com.allintheplan

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.allintheplan.core.database.AppDatabase
import com.allintheplan.core.database.open
import com.allintheplan.ui.layout.DeviceType

@Composable
actual fun App() {
    App(databaseFactory = remember { { AppDatabase.open() } }, deviceType = DeviceType.Desktop)
}
