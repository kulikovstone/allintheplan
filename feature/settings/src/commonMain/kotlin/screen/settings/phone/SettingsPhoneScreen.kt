package com.mkulikov.taskb.feature.settings.screen.settings.phone

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mkulikov.taskb.feature.settings.api.model.AppLocation
import com.mkulikov.taskb.feature.settings.api.model.ThemeMode
import com.mkulikov.taskb.feature.settings.resources.*
import com.mkulikov.taskb.feature.settings.screen.settings.SettingsIntent
import com.mkulikov.taskb.feature.settings.screen.settings.SettingsState
import com.mkulikov.taskb.feature.settings.screen.settings.labelResource
import com.mkulikov.taskb.ui.button.TaskBSelectionButton
import com.mkulikov.taskb.ui.component.TaskBOptionSwitch
import com.mkulikov.taskb.ui.component.TaskBTextField
import com.mkulikov.taskb.ui.component.TaskBTopAppBar
import com.mkulikov.taskb.ui.theme.TaskBColors
import com.mkulikov.taskb.ui.theme.TaskBTheme
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SettingsPhoneScreen(
    state: SettingsState,
    query: TextFieldState,
    colors: TaskBColors,
    onIntent: (SettingsIntent) -> Unit,
    onOpenUri: (String) -> Unit,
    onBack: () -> Unit,
) {
    Surface(modifier = Modifier.fillMaxSize(), color = colors.surface) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            TaskBTopAppBar(title = stringResource(resource = Res.string.settings), onBack = onBack)
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .verticalScroll(state = rememberScrollState())
                    .padding(all = 24.dp),
                verticalArrangement = Arrangement.spacedBy(space = 16.dp),
            ) {
                Text(
                    text = stringResource(resource = Res.string.location),
                    style = TaskBTheme.typography.title,
                    color = colors.heading,
                )
                Text(
                    text = stringResource(resource = Res.string.location_description),
                    style = TaskBTheme.typography.body,
                    color = colors.secondary,
                )
                if (state.isLoading) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = colors.accent)
                } else {
                    Text(
                        text = state.location?.name
                            ?: stringResource(resource = Res.string.location_missing),
                        style = TaskBTheme.typography.button,
                        color = colors.text,
                        modifier = Modifier.testTag(tag = "settings-app-location"),
                    )
                    if (state.location != null)
                        TextButton(
                            onClick = { onIntent(SettingsIntent.ClearLocation) },
                            enabled = !state.isSaving,
                        ) {
                            Text(text = stringResource(resource = Res.string.clear_location), color = colors.accent)
                        }
                }
                if (state.location != null && state.location.countryCode == null) {
                    Text(
                        text =
                            (stringResource(resource = Res.string.location_country_hint)),
                        style = TaskBTheme.typography.small,
                        color = colors.muted,
                    )
                }
                TaskBTextField(
                    state = query,
                    description = stringResource(resource = Res.string.search_city),
                    placeholder = stringResource(resource = Res.string.city_name),
                    search = true,
                    enabled = !state.isLoading && !state.isSaving,
                    modifier = Modifier.fillMaxWidth().testTag(tag = "settings-city-search"),
                )
                if (state.isSearching || state.isSaving)
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = colors.accent)
                state.error?.let { message ->
                    Text(
                        text = stringResource(resource = message),
                        color = colors.danger,
                        style = TaskBTheme.typography.body,
                    )
                    TextButton(
                        onClick = {
                            if (state.query.trim().length >= 2) {
                                onIntent(SettingsIntent.Search(query = state.query))
                            } else {
                                onIntent(SettingsIntent.RetryLoad)
                            }
                        }
                    ) {
                        Text(text = stringResource(resource = Res.string.try_again), color = colors.accent)
                    }
                }
                if (state.hasSearched && state.results.isEmpty())
                    Text(text = stringResource(resource = Res.string.city_search_empty), color = colors.muted)
                state.results.forEach { location ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !state.isSaving, role = Role.Button) {
                                onIntent(SettingsIntent.SelectLocation(location = location))
                            }
                            .padding(vertical = 12.dp)
                    ) {
                        Text(text = location.name, style = TaskBTheme.typography.body, color = colors.text)
                        Text(
                            text = location.timeZone,
                            style = TaskBTheme.typography.small,
                            color = colors.muted,
                        )
                    }
                    Divider(color = colors.border)
                }
                Text(
                    text =
                        (stringResource(resource = Res.string.location_forecast_hint)),
                    style = TaskBTheme.typography.small,
                    color = colors.muted,
                )
                Spacer(modifier = Modifier.height(height = 8.dp))
                Text(
                    text = stringResource(resource = Res.string.theme),
                    style = TaskBTheme.typography.section,
                    color = colors.heading,
                )
                Row(
                    modifier = Modifier.fillMaxWidth().selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(space = 8.dp),
                ) {
                    ThemeMode.entries.forEach { mode ->
                        TaskBSelectionButton(
                            label = stringResource(resource = mode.labelResource),
                            selected = state.themeMode == mode,
                            onClick = { onIntent(SettingsIntent.SetThemeMode(mode = mode)) },
                            modifier = Modifier.weight(weight = 1f),
                            enabled = !state.isSavingTheme,
                        )
                    }
                }
                if (state.themeSaveFailed) {
                    Text(
                        text = stringResource(resource = Res.string.theme_save_error),
                        color = colors.danger,
                        style = TaskBTheme.typography.body,
                    )
                }
                Spacer(modifier = Modifier.height(height = 8.dp))
                Text(
                    text = stringResource(resource = Res.string.miscellaneous),
                    style = TaskBTheme.typography.section,
                    color = colors.heading,
                )
                if (state.rememberLastGroup != null) {
                    TaskBOptionSwitch(
                        label = stringResource(resource = Res.string.remember_last_selected_group),
                        checked = state.rememberLastGroup,
                        enabled = !state.isUpdatingGroupSetting,
                        minHeight = 48.dp,
                        onCheckedChange = { enabled ->
                            onIntent(SettingsIntent.SetRememberLastGroup(enabled = enabled))
                        },
                    )
                } else if (!state.groupSettingError) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = colors.accent)
                }
                if (state.groupSettingError) {
                    val message = if (state.rememberLastGroup == null) {
                        stringResource(resource = Res.string.setting_load_error)
                    } else {
                        stringResource(resource = Res.string.setting_save_error)
                    }
                    Text(text = message, color = colors.danger, style = TaskBTheme.typography.body)
                    if (state.rememberLastGroup == null) {
                        TextButton(onClick = { onIntent(SettingsIntent.LoadGroupSetting) }) {
                            Text(text = stringResource(resource = Res.string.try_again), color = colors.accent)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(height = 8.dp))
                Text(
                    text = stringResource(resource = Res.string.data_sources),
                    style = TaskBTheme.typography.section,
                    color = colors.heading,
                )
                Column(verticalArrangement = Arrangement.spacedBy(space = 6.dp)) {
                    Text(
                        text = stringResource(resource = Res.string.weather_and_location_data_by_open_meteo),
                        style = TaskBTheme.typography.small,
                        color = colors.accent,
                        modifier = Modifier
                            .clickable(role = Role.Button) {
                                onOpenUri("https://open-meteo.com/")
                            },
                    )
                    Text(
                        text = stringResource(resource = Res.string.creative_commons_license),
                        style = TaskBTheme.typography.small,
                        color = colors.accent,
                        modifier = Modifier
                            .clickable(role = Role.Button) {
                                onOpenUri("https://creativecommons.org/licenses/by/4.0/")
                            },
                    )
                    Text(
                        text = stringResource(resource = Res.string.public_holidays_by_enrico),
                        style = TaskBTheme.typography.small,
                        color = colors.accent,
                        modifier = Modifier
                            .clickable(role = Role.Button) {
                                onOpenUri("https://kayaposoft.com/enrico/")
                            },
                    )
                }
            }
        }
    }
}

@Preview(name = "Settings – city search results, dark", widthDp = 400, heightDp = 820)
@Composable
private fun SettingsSearchResultsPreview() {
    val state = SettingsState(
        location = AppLocation(
            name = "London, United Kingdom",
            latitude = 51.51,
            longitude = -0.13,
            timeZone = "Europe/London",
            countryCode = "GB",
        ),
        query = "York",
        results = listOf(
            AppLocation(
                name = "York, United Kingdom",
                latitude = 53.96,
                longitude = -1.08,
                timeZone = "Europe/London",
                countryCode = "GB",
            ),
            AppLocation(
                name = "New York, United States",
                latitude = 40.71,
                longitude = -74.01,
                timeZone = "America/New_York",
                countryCode = "US",
            ),
        ),
        isLoading = false,
        hasSearched = true,
        rememberLastGroup = true,
        themeMode = ThemeMode.Dark,
    )
    TaskBTheme(darkTheme = true) {
        SettingsPhoneScreen(
            state = state,
            query = rememberTextFieldState(initialText = state.query),
            colors = TaskBTheme.colors,
            onIntent = {},
            onOpenUri = {},
            onBack = {},
        )
    }
}
