package com.allintheplan.feature.calendar.di

import com.allintheplan.core.navigation.INavEntry
import com.allintheplan.feature.calendar.navigation.CalendarNavEntry
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module

fun calendarModule(): Module = module {
    single<INavEntry>(qualifier = named<CalendarNavEntry>()) { CalendarNavEntry() }
}
