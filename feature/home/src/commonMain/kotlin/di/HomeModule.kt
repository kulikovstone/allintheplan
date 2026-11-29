package com.allintheplan.feature.home.di

import com.allintheplan.core.navigation.INavEntry
import com.allintheplan.feature.home.navigation.HomeNavEntry
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module

fun homeModule(appVersion: String): Module = module {
    single<INavEntry>(qualifier = named<HomeNavEntry>()) { HomeNavEntry(appVersion = appVersion) }
}
