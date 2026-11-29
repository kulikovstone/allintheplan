package com.allintheplan.core.database.di

import com.allintheplan.core.database.AppDatabase
import com.allintheplan.core.database.DatabasePaths
import com.allintheplan.core.database.open
import java.nio.file.Path
import org.koin.core.module.Module

fun databaseModule(databaseFile: Path = DatabasePaths.databaseFile()): Module {
    return databaseModule {
        AppDatabase.open(file = databaseFile)
    }
}
