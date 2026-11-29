package com.allintheplan.feature.hello.di

import com.allintheplan.core.navigation.INavEntry
import com.allintheplan.feature.hello.navigation.HelloNavEntry
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module

fun helloModule(): Module = module {
    single<INavEntry>(qualifier = named<HelloNavEntry>()) { HelloNavEntry(settings = get()) }
}
