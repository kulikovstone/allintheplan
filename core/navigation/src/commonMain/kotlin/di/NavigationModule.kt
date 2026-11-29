package com.allintheplan.core.navigation.di

import com.allintheplan.core.navigation.AppNavigator
import com.allintheplan.core.navigation.IAppNavigator
import org.koin.core.module.Module
import org.koin.dsl.module

fun navigationModule(): Module = module {
    single { AppNavigator() }
    single<IAppNavigator> { get<AppNavigator>() }
}
