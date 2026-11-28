package com.mkulikov.taskb.feature.item.screen.item_editor.desktop

import androidx.compose.foundation.layout.*
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mkulikov.taskb.feature.item.resources.*
import com.mkulikov.taskb.feature.item.screen.item_editor.EventSchedule
import com.mkulikov.taskb.feature.item.screen.item_editor.ItemEditorIntent
import com.mkulikov.taskb.ui.button.TaskBSelectionButton
import com.mkulikov.taskb.ui.icon.TaskBIcons
import com.mkulikov.taskb.ui.theme.TaskBTheme
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun EventDateSection(
    state: EventSchedule,
    today: LocalDate,
    onIntent: (ItemEditorIntent) -> Unit,
    end: Boolean,
    enabled: Boolean,
) {
    val date = if (end) state.endDate else state.dueDate
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(resource = if (end) Res.string.end_date else Res.string.date),
            style = TaskBTheme.typography.label,
            color = TaskBTheme.colors.text,
            modifier = Modifier.height(height = 18.dp),
        )
        Spacer(modifier = Modifier.height(height = 8.dp))
        ItemSelectionField(
            label = TaskBTheme.dates.dateLabel(date = date, today = today, includeDate = true),
            icon = TaskBIcons.Calendar,
            tint = TaskBTheme.colors.muted,
            placeholder = false,
            description = stringResource(
                resource = if (end) Res.string.choose_event_end_date else Res.string.choose_date,
            ),
            enabled = enabled,
            onClick = { onIntent(if (end) ItemEditorIntent.ChooseEventEndDate else ItemEditorIntent.ChooseDate) },
            onClear = null,
            clearDescription = "",
        )
        if (!end) {
            Spacer(modifier = Modifier.height(height = 8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(space = 8.dp)) {
                TaskBSelectionButton(
                    label = stringResource(resource = Res.string.today),
                    selected = state.dueDate == today,
                    onClick = { onIntent(ItemEditorIntent.DateChanged(date = today)) },
                    modifier = Modifier.weight(weight = 1f),
                    enabled = enabled,
                )
                TaskBSelectionButton(
                    label = stringResource(resource = Res.string.tomorrow),
                    selected = state.dueDate == today.plus(value = 1, unit = DateTimeUnit.DAY),
                    onClick = {
                        onIntent(
                            ItemEditorIntent.DateChanged(date = today.plus(value = 1, unit = DateTimeUnit.DAY))
                        )
                    },
                    modifier = Modifier.weight(weight = 1f),
                    enabled = enabled,
                )
            }
        }
    }
}
