package com.allintheplan.feature.item.screen.item_editor.desktop

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.allintheplan.feature.item.api.model.ItemType
import com.allintheplan.feature.item.resources.*
import com.allintheplan.feature.item.screen.item_editor.EventSchedule
import com.allintheplan.feature.item.screen.item_editor.ItemEditorIntent
import com.allintheplan.feature.item.screen.item_editor.ItemEditorState
import com.allintheplan.feature.item.screen.item_editor.TaskSchedule
import com.allintheplan.ui.button.AppSelectionButton
import com.allintheplan.ui.component.AppEditorButton
import com.allintheplan.ui.component.AppEditorTopAppBar
import com.allintheplan.ui.component.AppLoadError
import com.allintheplan.ui.component.AppLoading
import com.allintheplan.ui.component.AppTextArea
import com.allintheplan.ui.component.AppTextField
import com.allintheplan.ui.icon.AppIcons
import com.allintheplan.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ItemEditorDesktopScreen(
    state: ItemEditorState,
    onIntent: (ItemEditorIntent) -> Unit,
    onBack: () -> Unit,
    onChooseGroup: () -> Unit,
) {
    Surface(modifier = Modifier.fillMaxSize(), color = AppTheme.colors.surface) {
        BoxWithConstraints {
            ItemEditorContent(
                state = state,
                onIntent = onIntent,
                onBack = onBack,
                onChooseGroup = onChooseGroup,
            )
            ItemEditorDialogs(state = state, onIntent = onIntent, availableHeight = maxHeight)
        }
    }
}

@Composable
private fun ItemEditorContent(
    state: ItemEditorState,
    onIntent: (ItemEditorIntent) -> Unit,
    onBack: () -> Unit,
    onChooseGroup: () -> Unit,
) {
    val editing = !state.isNew
    val enabled = state.enabled
    val type = state.type
    Column(modifier = Modifier.fillMaxSize().testTag(tag = if (editing) "item-editor" else "task-creation")) {
        AppEditorTopAppBar(
            title = stringResource(resource = if (editing) Res.string.edit_item else Res.string.new_item),
            onBack = onBack,
            backEnabled = !state.isSaving,
            height = 70.dp,
        ) {
            if (editing) {
                AppEditorButton(
                    label = stringResource(resource = Res.string.delete),
                    icon = AppIcons.Delete,
                    onClick = { onIntent(ItemEditorIntent.PrepareDelete) },
                    enabled = enabled,
                    destructive = true,
                    modifier = Modifier.widthIn(min = 96.dp),
                )
            }
            AppEditorButton(
                label = stringResource(resource = if (editing) Res.string.save_changes else Res.string.create_item),
                icon = if (editing) AppIcons.Done else AppIcons.Add,
                onClick = { onIntent(ItemEditorIntent.Save) },
                enabled = state.canSave,
                modifier = Modifier.widthIn(min = if (editing) 150.dp else 135.dp),
            )
        }
        Box(
            modifier = Modifier
                .weight(weight = 1f)
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            val error = state.loadError ?: state.groupsLoadError
            when {
                state.isLoading || state.isLoadingGroups -> AppLoading()
                error != null -> AppLoadError(
                    message = stringResource(resource = error),
                    onRetry = {
                        val retry = if (state.loadError != null) {
                            ItemEditorIntent.RetryLoad
                        } else {
                            ItemEditorIntent.RetryGroups
                        }
                        onIntent(retry)
                    },
                )
                else -> Column(
                    modifier = Modifier
                        .widthIn(max = 724.dp)
                        .fillMaxWidth()
                        .verticalScroll(state = rememberScrollState())
                        .padding(vertical = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(space = 24.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(space = 24.dp)) {
                        Column(modifier = Modifier.weight(weight = 1f)) {
                            val name = stringResource(
                                resource = if (type == ItemType.Task) {
                                    Res.string.item_name_task
                                } else {
                                    Res.string.item_name_event
                                },
                            )
                            ItemEditorLabel(text = name)
                            AppTextField(
                                state = state.name,
                                description = name,
                                placeholder = stringResource(
                                    resource = if (type == ItemType.Task) {
                                        Res.string.enter_item_name_task
                                    } else {
                                        Res.string.enter_item_name_event
                                    },
                                ),
                                enabled = enabled,
                                autoFocus = true,
                                onDone = { if (state.canSave) onIntent(ItemEditorIntent.Save) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        Column(modifier = Modifier.weight(weight = 1f)) {
                            val group = state.groups.find { group -> group.id == state.groupId }
                            ItemGroupField(
                                group = group,
                                onClearGroup = group?.let { { onIntent(ItemEditorIntent.GroupChanged(id = null)) } },
                                onChooseGroup = onChooseGroup,
                                enabled = enabled,
                                description = stringResource(resource = Res.string.choose_group),
                                clearDescription = stringResource(resource = Res.string.clear_group),
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(space = 24.dp)) {
                        Column(modifier = Modifier.weight(weight = 1f)) {
                            ItemEditorLabel(text = stringResource(resource = Res.string.description))
                            AppTextArea(
                                state = state.description,
                                description = stringResource(
                                    resource = if (type == ItemType.Task) {
                                        Res.string.item_description_task
                                    } else {
                                        Res.string.item_description_event
                                    },
                                ),
                                placeholder = stringResource(resource = Res.string.add_a_description),
                                enabled = enabled,
                                minLines = 2,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        Column(modifier = Modifier.weight(weight = 1f)) {
                            ItemEditorLabel(text = stringResource(resource = Res.string.type))
                            Row(horizontalArrangement = Arrangement.spacedBy(space = 8.dp)) {
                                val visibleTypes = if (editing) listOf(element = type) else ItemType.entries
                                visibleTypes.forEach { option ->
                                    AppSelectionButton(
                                        label = stringResource(
                                            resource = if (option == ItemType.Task) {
                                                Res.string.type_task
                                            } else {
                                                Res.string.type_event
                                            },
                                        ),
                                        selected = type == option,
                                        enabled = enabled && state.isNew,
                                        modifier = Modifier.weight(weight = 1f),
                                        onClick = { onIntent(ItemEditorIntent.SelectType(type = option)) },
                                    )
                                }
                            }
                        }
                    }
                    when (val details = state.schedule.details) {
                        is TaskSchedule -> TaskItemEditorSchedule(state = state, details = details, onIntent = onIntent)
                        is EventSchedule -> EventItemEditorSchedule(
                            state = state,
                            details = details,
                            onIntent = onIntent,
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun ItemEditorLabel(text: String) {
    Text(
        text = text,
        style = AppTheme.typography.label,
        color = AppTheme.colors.text,
        modifier = Modifier.height(height = 18.dp),
    )
    Spacer(modifier = Modifier.height(height = 8.dp))
}

@Preview(name = "Task creation", widthDp = 1900, heightDp = 1180)
@Composable
private fun TaskCreationPreview() {
    AppTheme(darkTheme = false) {
        ItemEditorContent(
            state = ItemEditorState(isLoadingGroups = false),
            onIntent = {},
            onBack = {},
            onChooseGroup = {},
        )
    }
}
