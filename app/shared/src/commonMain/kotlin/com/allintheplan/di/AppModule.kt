package com.allintheplan.di

import com.allintheplan.AppVersion
import com.allintheplan.core.database.AppDatabase
import com.allintheplan.core.database.di.databaseModule
import com.allintheplan.core.navigation.di.navigationModule
import com.allintheplan.feature.calendar.di.calendarModule
import com.allintheplan.feature.group.di.groupModule
import com.allintheplan.feature.hello.di.helloModule
import com.allintheplan.feature.holiday.di.holidayModule
import com.allintheplan.feature.home.di.homeModule
import com.allintheplan.feature.item.di.itemModule
import com.allintheplan.feature.settings.di.settingsModule
import com.allintheplan.feature.weather.di.weatherModule
import org.koin.core.module.Module
import org.koin.dsl.module

internal fun appModule(databaseFactory: () -> AppDatabase): Module = module {
    includes(
        databaseModule(databaseFactory = databaseFactory),
        settingsModule(),
        weatherModule(),
        holidayModule(),
        navigationModule(),
        calendarModule(),
        helloModule(),
        homeModule(appVersion = AppVersion.value),
        groupModule(),
        itemModule(),
    )
}
