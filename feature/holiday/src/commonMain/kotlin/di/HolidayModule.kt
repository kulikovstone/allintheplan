package com.allintheplan.feature.holiday.di

import com.allintheplan.core.database.AppDatabase
import com.allintheplan.feature.holiday.HolidayRepository
import com.allintheplan.feature.holiday.api.database.IHolidayDao
import com.allintheplan.feature.holiday.api.repository.IHolidayRepository
import com.allintheplan.feature.holiday.network.EnricoApi
import com.allintheplan.feature.holiday.network.HolidayClient
import org.koin.core.module.Module
import org.koin.dsl.module
import org.koin.dsl.onClose

fun holidayModule(): Module = module {
    single<IHolidayDao> { get<AppDatabase>().holidayDao() }
    single { HolidayClient() } onClose { client -> client?.close() }
    single { EnricoApi(client = get<HolidayClient>().client) }
    single<IHolidayRepository> { HolidayRepository(api = get(), locations = get(), dao = inject()) }
}
