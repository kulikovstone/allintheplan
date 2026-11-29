package com.allintheplan.ui.component.date_picker

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.allintheplan.ui.button.AppSelectionButton
import com.allintheplan.ui.component.AppTextField
import com.allintheplan.ui.icon.AppIcons
import com.allintheplan.ui.resources.*
import com.allintheplan.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DatePickerMonths(state: DatePickerState) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val names = if (maxWidth < 280.dp) AppTheme.dates.shortMonths else AppTheme.dates.months
        Column(
            modifier = Modifier.fillMaxWidth().heightIn(min = 276.dp),
            verticalArrangement = Arrangement.spacedBy(space = 12.dp),
        ) {
            Text(
                text = stringResource(Res.string.choose_month_in_year, state.month.year),
                color = AppTheme.colors.muted,
                style = AppTheme.typography.body,
            )
            repeat(times = 4) { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(space = 8.dp),
                ) {
                    repeat(times = 3) { column ->
                        val index = row * 3 + column
                        val description = stringResource(
                            Res.string.choose_month_year,
                            AppTheme.dates.months.names[index],
                            state.month.year,
                        )
                        AppSelectionButton(
                            label = names.names[index],
                            selected = index == state.month.month.ordinal,
                            onClick = { state.chooseMonth(number = index + 1) },
                            modifier = Modifier
                                .weight(weight = 1f)
                                .semantics {
                                    contentDescription =
                                        description
                                },
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun DatePickerYears(state: DatePickerState) {
    val clearError = remember(key1 = state) { InputTransformation { state.clearYearError() } }
    Column(
        modifier = Modifier.fillMaxWidth().heightIn(min = 340.dp),
        verticalArrangement = Arrangement.spacedBy(space = 8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(space = 8.dp),
        ) {
            AppTextField(
                state = state.yearText,
                description = stringResource(resource = Res.string.year),
                modifier = Modifier.weight(weight = 1f),
                showClear = false,
                keyboardType = KeyboardType.Number,
                onDone = state::applyYear,
                inputTransformation = clearError,
            )
            AppSelectionButton(
                label = stringResource(resource = Res.string.go),
                selected = false,
                onClick = state::applyYear,
                modifier = Modifier.width(width = 64.dp),
            )
        }
        if (state.yearError)
            Text(
                text = stringResource(resource = Res.string.year_out_of_range),
                color = AppTheme.colors.danger,
                style = AppTheme.typography.small,
            )
        Row(
            modifier = Modifier.fillMaxWidth().height(height = 40.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DatePickerArrow(
                description = stringResource(resource = Res.string.previous_20_years),
                icon = AppIcons.ChevronLeft,
                onClick = { state.moveYearRange(forward = false) },
                enabled = state.canShowPreviousYears,
                height = 40.dp,
            )
            Text(
                text = stringResource(Res.string.year_range, state.firstVisibleYear, state.lastVisibleYear),
                modifier = Modifier.weight(weight = 1f).wrapContentWidth(),
                style = AppTheme.typography.section,
                color = AppTheme.colors.text,
            )
            DatePickerArrow(
                description = stringResource(resource = Res.string.next_20_years),
                icon = AppIcons.ChevronRight,
                onClick = { state.moveYearRange(forward = true) },
                enabled = state.canShowNextYears,
                height = 40.dp,
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(space = 4.dp)) {
            repeat(times = 5) { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(space = 8.dp),
                ) {
                    repeat(times = 4) { column ->
                        val year = state.yearRangeStart + row * 4 + column
                        val description = stringResource(Res.string.choose_year_value, year)
                        if (year in DatePickerState.FirstYear..DatePickerState.LastYear) {
                            AppSelectionButton(
                                label = year.toString(),
                                selected = year == state.month.year,
                                onClick = { state.chooseYear(year = year) },
                                modifier = Modifier
                                    .weight(weight = 1f)
                                    .semantics {
                                        contentDescription = description
                                    },
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(weight = 1f).height(height = 44.dp))
                        }
                    }
                }
            }
        }
    }
}
