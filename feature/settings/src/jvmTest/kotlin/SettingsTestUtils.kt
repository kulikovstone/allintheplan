package com.allintheplan.feature.settings

import com.allintheplan.core.database.AppDatabase
import com.allintheplan.core.database.di.databaseModule
import com.allintheplan.feature.settings.api.IAppSettings
import com.allintheplan.feature.settings.di.settingsModule
import java.nio.file.Path
import org.koin.dsl.koinApplication

internal inline fun <T> AppDatabase.useDatabase(block: (AppDatabase) -> T): T {
    return try {
        block(this)
    } finally {
        close()
    }
}

internal inline fun <T> withSettings(file: Path, block: (IAppSettings) -> T): T {
    val application = koinApplication { modules(databaseModule(databaseFile = file), settingsModule()) }
    return try {
        block(application.koin.get())
    } finally {
        application.close()
    }
}
