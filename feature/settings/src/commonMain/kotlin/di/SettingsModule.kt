package com.allintheplan.feature.settings.di

import com.allintheplan.core.database.AppDatabase
import com.allintheplan.core.navigation.INavEntry
import com.allintheplan.feature.settings.AppLocationRepository
import com.allintheplan.feature.settings.AppSettings
import com.allintheplan.feature.settings.ItemGroupSettings
import com.allintheplan.feature.settings.ThemeSettings
import com.allintheplan.feature.settings.api.IAppSettings
import com.allintheplan.feature.settings.api.IItemGroupSettings
import com.allintheplan.feature.settings.api.IThemeSettings
import com.allintheplan.feature.settings.api.repository.IAppLocationRepository
import com.allintheplan.feature.settings.navigation.SettingsNavEntry
import com.allintheplan.feature.settings.network.LocationClient
import com.allintheplan.feature.settings.network.OpenMeteoGeocodingApi
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module
import org.koin.dsl.onClose

fun settingsModule(): Module = module {
    single<INavEntry>(qualifier = named<SettingsNavEntry>()) { SettingsNavEntry() }
    single { get<AppDatabase>().settingsDao() }
    single<IItemGroupSettings> { ItemGroupSettings(database = inject()) }
    single<IAppSettings> { AppSettings(database = inject()) }
    single<IThemeSettings> { ThemeSettings(settings = inject()) }
    single { LocationClient() } onClose { client -> client?.close() }
    single { OpenMeteoGeocodingApi(client = get<LocationClient>().client) }
    single<IAppLocationRepository> { AppLocationRepository(api = get(), settings = inject()) }
}
