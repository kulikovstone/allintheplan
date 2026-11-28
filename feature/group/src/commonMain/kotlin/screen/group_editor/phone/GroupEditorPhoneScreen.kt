package com.mkulikov.taskb.feature.group.screen.group_editor.phone

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mkulikov.taskb.feature.group.resources.*
import com.mkulikov.taskb.feature.group.screen.group_editor.GroupEditorActions
import com.mkulikov.taskb.feature.group.screen.group_editor.GroupEditorState
import com.mkulikov.taskb.ui.component.TaskBTopAppBar
import com.mkulikov.taskb.ui.icon.TaskBIcons
import com.mkulikov.taskb.ui.theme.TaskBColors
import com.mkulikov.taskb.ui.theme.TaskBTheme
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun GroupEditorPhoneScreen(
    state: GroupEditorState,
    colors: TaskBColors,
    actions: GroupEditorActions,
    onBack: () -> Unit,
) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            TaskBTopAppBar(
                title = stringResource(resource = if (state.isNew) Res.string.new_group else Res.string.edit_group),
                onBack = onBack,
                backEnabled = !state.isWriting,
                titleSpacing = 4.dp,
            ) {
                if (!state.isNew) {
                    IconButton(onClick = actions::requestDelete, enabled = state.canDelete) {
                        Icon(
                            imageVector = TaskBIcons.Delete,
                            contentDescription = stringResource(resource = Res.string.delete_group),
                            tint = if (state.canDelete) colors.danger else colors.muted.copy(alpha = 0.5f),
                        )
                    }
                }
                IconButton(onClick = actions::save, enabled = state.canSave) {
                    Icon(
                        imageVector = TaskBIcons.Done,
                        contentDescription = stringResource(resource = Res.string.save_group),
                        tint = if (state.canSave) colors.accent else colors.muted.copy(alpha = 0.5f),
                    )
                }
            }
            GroupEditorForm(
                state = state,
                colors = colors,
                actions = actions,
                modifier = Modifier.weight(weight = 1f).padding(horizontal = 24.dp),
            )
        }
    }
    GroupEditorDialogs(dialog = state.dialog, actions = actions)
}

@Preview(name = "New group – compact", widthDp = 400, heightDp = 640)
@Composable
private fun GroupEditorPhonePreview() {
    val state = remember { GroupEditorState(isNew = true) }
    TaskBTheme(darkTheme = false) {
        GroupEditorPhoneScreen(
            state = state,
            colors = TaskBTheme.colors,
            actions = GroupEditorActions(onIntent = {}),
            onBack = {},
        )
    }
}
