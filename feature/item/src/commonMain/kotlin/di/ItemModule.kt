package com.allintheplan.feature.item.di

import com.allintheplan.core.database.AppDatabase
import com.allintheplan.core.navigation.INavEntry
import com.allintheplan.feature.item.api.repository.IEventRepository
import com.allintheplan.feature.item.api.repository.ITaskRepository
import com.allintheplan.feature.item.navigation.ItemNavEntry
import com.allintheplan.feature.item.repository.EventRepository
import com.allintheplan.feature.item.repository.TaskRepository
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module

fun itemModule(): Module = module {
    single<IEventRepository> { EventRepository(database = lazy { get<AppDatabase>() }) }
    single<ITaskRepository> { TaskRepository(database = lazy { get<AppDatabase>() }) }
    single<INavEntry>(qualifier = named<ItemNavEntry>()) { ItemNavEntry() }
}
