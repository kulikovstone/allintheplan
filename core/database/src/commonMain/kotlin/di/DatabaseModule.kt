package com.allintheplan.core.database.di

import com.allintheplan.core.database.AppDatabase
import org.koin.core.module.Module
import org.koin.dsl.module
import org.koin.dsl.onClose

fun databaseModule(databaseFactory: () -> AppDatabase): Module = module {
    single { databaseFactory() } onClose { database -> database?.close() }
}
