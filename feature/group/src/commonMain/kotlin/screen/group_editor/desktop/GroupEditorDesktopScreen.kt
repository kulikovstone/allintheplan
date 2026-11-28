package com.mkulikov.taskb.feature.group.screen.group_editor.desktop

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mkulikov.taskb.feature.group.preview.previewGroups
import com.mkulikov.taskb.feature.group.resources.*
import com.mkulikov.taskb.feature.group.screen.group_editor.GroupEditorActions
import com.mkulikov.taskb.feature.group.screen.group_editor.GroupEditorState
import com.mkulikov.taskb.ui.component.TaskBEditorButton
import com.mkulikov.taskb.ui.component.TaskBEditorTopAppBar
import com.mkulikov.taskb.ui.icon.TaskBIcons
import com.mkulikov.taskb.ui.theme.TaskBColors
import com.mkulikov.taskb.ui.theme.TaskBTheme
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun GroupEditorDesktopScreen(
    state: GroupEditorState,
    colors: TaskBColors,
    actions: GroupEditorActions,
    onBack: () -> Unit,
) {
    val deleteDescription = stringResource(resource = Res.string.delete_group)
    val saveDescription = stringResource(resource = Res.string.save_group)
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            TaskBEditorTopAppBar(
                title = stringResource(resource = if (state.isNew) Res.string.new_group else Res.string.edit_group),
                onBack = onBack,
                backEnabled = !state.isWriting,
                height = 70.dp,
            ) {
                if (!state.isNew)
                    TaskBEditorButton(
                        label = stringResource(resource = Res.string.delete),
                        icon = TaskBIcons.Delete,
                        onClick = actions::requestDelete,
                        enabled = state.canDelete,
                        destructive = true,
                        modifier = Modifier.semantics { contentDescription = deleteDescription },
                    )
                TaskBEditorButton(
                    label = stringResource(
                        resource = if (state.isNew) Res.string.create_group else Res.string.save_changes,
                    ),
                    icon = if (state.isNew) TaskBIcons.Add else TaskBIcons.Done,
                    onClick = actions::save,
                    enabled = state.canSave,
                    modifier = Modifier.semantics { contentDescription = saveDescription },
                )
            }
            Box(
                modifier = Modifier.weight(weight = 1f).fillMaxWidth().padding(horizontal = 32.dp),
                contentAlignment = Alignment.TopCenter,
            ) {
                GroupEditorForm(
                    state = state,
                    colors = colors,
                    actions = actions,
                    modifier = Modifier.widthIn(max = 724.dp).fillMaxSize(),
                )
            }
        }
    }
    GroupEditorDialogs(dialog = state.dialog, actions = actions)
}

@Preview(name = "Edit group – wide", widthDp = 1900, heightDp = 1180)
@Composable
private fun GroupEditorDesktopPreview() {
    val group = previewGroups.first()
    val state = remember {
        GroupEditorState(
            isNew = false,
            original = group,
            name = TextFieldState(initialText = group.name),
            color = group.color,
            isLoading = false,
        )
    }
    TaskBTheme(darkTheme = false) {
        GroupEditorDesktopScreen(
            state = state,
            colors = TaskBTheme.colors,
            actions = GroupEditorActions(onIntent = {}),
            onBack = {},
        )
    }
}
