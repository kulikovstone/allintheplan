package com.mkulikov.taskb.feature.item.screen.item_editor.desktop

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import com.mkulikov.taskb.feature.item.api.model.ItemChangeScope
import com.mkulikov.taskb.feature.item.api.model.ItemType
import com.mkulikov.taskb.feature.item.resources.*
import com.mkulikov.taskb.feature.item.screen.item_editor.EventSchedule
import com.mkulikov.taskb.feature.item.screen.item_editor.ItemEditorDialog
import com.mkulikov.taskb.feature.item.screen.item_editor.ItemEditorIntent
import com.mkulikov.taskb.feature.item.screen.item_editor.ItemEditorState
import com.mkulikov.taskb.ui.component.date_picker.TaskBDatePicker
import com.mkulikov.taskb.ui.dialog.TaskBChoiceDialog
import com.mkulikov.taskb.ui.dialog.TaskBConfirmationDialog
import com.mkulikov.taskb.ui.dialog.TaskBDialogChoice
import com.mkulikov.taskb.ui.dialog.TaskBMessageDialog
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ItemEditorDialogs(
    state: ItemEditorState,
    onIntent: (ItemEditorIntent) -> Unit,
    availableHeight: Dp,
) {
    val event = state.schedule.details as? EventSchedule
    when (val dialog = state.dialog) {
        ItemEditorDialog.ConfirmDelete -> TaskBConfirmationDialog(
            title = stringResource(
                resource = if (state.type == ItemType.Task) {
                    Res.string.delete_item_task
                } else {
                    Res.string.delete_item_event
                },
            ),
            message = stringResource(Res.string.confirm_delete_named_item, state.normalizedName),
            confirmText = stringResource(resource = Res.string.delete),
            onConfirm = { onIntent(ItemEditorIntent.ConfirmDelete) },
            onDismiss = { onIntent(ItemEditorIntent.DismissDialog) },
        )
        is ItemEditorDialog.Error -> TaskBMessageDialog(
            title = stringResource(
                resource = if (state.type == ItemType.Task) Res.string.type_task else Res.string.type_event,
            ),
            message = stringResource(resource = dialog.message),
        ) {
            onIntent(ItemEditorIntent.DismissDialog)
        }
        ItemEditorDialog.DatePicker -> TaskBDatePicker(
            date = state.schedule.dueDate,
            today = state.today,
            onChoose = { date -> onIntent(ItemEditorIntent.DateChanged(date = date)) },
            onDismiss = { onIntent(ItemEditorIntent.DismissDialog) },
            availableHeight = availableHeight,
        )
        ItemEditorDialog.RepeatEndDatePicker -> TaskBDatePicker(
            date = state.schedule.recurrence?.endDate,
            today = state.today,
            onChoose = { date -> onIntent(ItemEditorIntent.RepeatEndDateChanged(date = date)) },
            onDismiss = { onIntent(ItemEditorIntent.DismissDialog) },
            availableHeight = availableHeight,
        )
        ItemEditorDialog.EventEndDatePicker -> TaskBDatePicker(
            date = event?.endDate,
            today = state.today,
            onChoose = { date -> onIntent(ItemEditorIntent.EventEndDateChanged(date = date)) },
            onDismiss = { onIntent(ItemEditorIntent.DismissDialog) },
            availableHeight = availableHeight,
        )
        ItemEditorDialog.StartTimePicker -> EventTimePickerDialog(
            title = stringResource(resource = Res.string.choose_time),
            initialTime = event?.startTime,
            availableHeight = availableHeight,
            onConfirm = { time -> onIntent(ItemEditorIntent.StartTimeChanged(time = time)) },
            onDismiss = { onIntent(ItemEditorIntent.DismissDialog) },
        )
        ItemEditorDialog.EndTimePicker -> EventTimePickerDialog(
            title = stringResource(resource = Res.string.choose_end_time),
            initialTime = event?.endTime ?: event?.startTime,
            availableHeight = availableHeight,
            onConfirm = { time -> onIntent(ItemEditorIntent.EndTimeChanged(time = time)) },
            onDismiss = { onIntent(ItemEditorIntent.DismissDialog) },
        )
        ItemEditorDialog.DeleteOccurrence -> TaskBChoiceDialog(
            title = stringResource(
                resource = if (state.type == ItemType.Task) {
                    Res.string.delete_repeating_item_task
                } else {
                    Res.string.delete_repeating_item_event
                },
            ),
            message = if (event == null) {
                stringResource(resource = Res.string.delete_task_scope_message)
            } else {
                stringResource(resource = Res.string.delete_event_scope_message)
            },
            choices = listOf(
                TaskBDialogChoice(
                    label = stringResource(resource = Res.string.only_this_event),
                    onClick = {
                        onIntent(
                            ItemEditorIntent.DeleteOccurrence(scope = ItemChangeScope.ThisOccurrence)
                        )
                    },
                    destructive = true,
                ),
                TaskBDialogChoice(
                    label = stringResource(resource = Res.string.this_and_following_events),
                    onClick = {
                        onIntent(
                            ItemEditorIntent.DeleteOccurrence(scope = ItemChangeScope.ThisAndFollowing)
                        )
                    },
                    destructive = true,
                ),
                TaskBDialogChoice(
                    label = stringResource(
                        resource = if (event == null) {
                            Res.string.entire_task_and_all_events
                        } else {
                            Res.string.entire_event_and_all_occurrences
                        },
                    ),
                    onClick = {
                        onIntent(ItemEditorIntent.DeleteOccurrence(scope = ItemChangeScope.EntireItem))
                    },
                    destructive = true,
                ),
            ),
            onDismiss = { onIntent(ItemEditorIntent.DismissDialog) },
        )
        ItemEditorDialog.MoveOccurrence -> TaskBChoiceDialog(
            title = stringResource(
                resource = if (state.type == ItemType.Task) {
                    Res.string.move_repeating_item_task
                } else {
                    Res.string.move_repeating_item_event
                },
            ),
            message = if (event == null) {
                stringResource(resource = Res.string.move_task_scope_message)
            } else {
                stringResource(resource = Res.string.move_event_scope_message)
            },
            choices = listOf(
                TaskBDialogChoice(
                    label = stringResource(resource = Res.string.only_this_event),
                    onClick = {
                        onIntent(ItemEditorIntent.SaveOccurrence(scope = ItemChangeScope.ThisOccurrence))
                    },
                ),
                TaskBDialogChoice(
                    label = stringResource(resource = Res.string.this_and_following_events),
                    onClick = {
                        onIntent(
                            ItemEditorIntent.SaveOccurrence(scope = ItemChangeScope.ThisAndFollowing)
                        )
                    },
                ),
            ),
            onDismiss = { onIntent(ItemEditorIntent.DismissDialog) },
        )
        null -> Unit
    }
}
