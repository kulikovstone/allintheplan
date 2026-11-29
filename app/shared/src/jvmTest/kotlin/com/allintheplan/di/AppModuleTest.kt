package com.allintheplan.di

import com.allintheplan.core.database.AppDatabase
import com.allintheplan.core.database.open
import com.allintheplan.core.navigation.IAppNavigator
import com.allintheplan.feature.group.api.repository.IGroupRepository
import com.allintheplan.feature.settings.api.IAppSettings
import com.allintheplan.feature.settings.api.IThemeSettings
import com.allintheplan.feature.settings.api.model.AppLocation
import com.allintheplan.feature.settings.api.model.ThemeMode
import com.allintheplan.feature.settings.api.repository.IAppLocationRepository
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class AppModuleTest {
    @Test
    fun `application modules create a shared lazy database and retain settings after restart`() {
        runBlocking {
            val directory = Files.createTempDirectory("allintheplan-di-test")
            val file = directory.resolve("allintheplan.db")
            var opens = 0
            try {
                repeat(times = 2) { launch ->
                    val graph = AppDependencyGraph {
                        opens++
                        AppDatabase.open(file = file)
                    }
                    val application = graph.application
                    lateinit var database: AppDatabase
                    try {
                        val settings = application.koin.get<IAppSettings>()
                        val themes = application.koin.get<IThemeSettings>()
                        val navigator = application.koin.get<IAppNavigator>()
                        assertSame(expected = navigator, actual = application.koin.get<IAppNavigator>())
                        val locations = application.koin.get<IAppLocationRepository>()
                        val city = AppLocation(
                            name = "Paris, France",
                            latitude = 48.85,
                            longitude = 2.35,
                            timeZone = "Europe/Paris",
                            countryCode = "FR",
                            regionName = "Île-de-France",
                        )
                        val groups = application.koin.get<IGroupRepository>()
                        assertSame(expected = groups, actual = application.koin.get<IGroupRepository>())
                        assertEquals(expected = launch, actual = opens)
                        themes.loadThemeMode()
                        if (launch == 0) {
                            assertEquals(expected = ThemeMode.System, actual = themes.themeMode.value)
                            themes.setThemeMode(mode = ThemeMode.Dark)
                            assertTrue(actual = settings.markWelcomeShownIfNewer(version = "1.9"))
                            locations.setLocation(location = city)
                        } else {
                            assertEquals(expected = ThemeMode.Dark, actual = themes.themeMode.value)
                            assertFalse(actual = settings.markWelcomeShownIfNewer(version = "1.9"))
                            assertEquals(expected = city, actual = locations.observeLocation().first())
                        }
                        assertEquals(expected = launch + 1, actual = opens)
                        assertSame(
                            expected = application.koin.get<AppDatabase>(),
                            actual = application.koin.get<AppDatabase>(),
                        )
                        database = application.koin.get()
                    } finally {
                        if (launch == 0) graph.onForgotten() else graph.onAbandoned()
                        graph.close()
                    }
                    assertFailsWith<IllegalStateException> {
                        database.settingsDao().getValue(key = "example")
                    }
                }
            } finally {
                Files.walk(directory).use { paths ->
                    paths.sorted(Comparator.reverseOrder()).forEach(Files::deleteIfExists)
                }
            }
        }
    }
}
