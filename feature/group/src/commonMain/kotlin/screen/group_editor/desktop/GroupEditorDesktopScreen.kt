package com.allintheplan.feature.group.screen.group_editor.desktop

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
import com.allintheplan.feature.group.preview.previewGroups
import com.allintheplan.feature.group.resources.*
import com.allintheplan.feature.group.screen.group_editor.GroupEditorActions
import com.allintheplan.feature.group.screen.group_editor.GroupEditorState
import com.allintheplan.ui.component.AppEditorButton
import com.allintheplan.ui.component.AppEditorTopAppBar
import com.allintheplan.ui.icon.AppIcons
import com.allintheplan.ui.theme.AppColors
import com.allintheplan.ui.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun GroupEditorDesktopScreen(
    state: GroupEditorState,
    colors: AppColors,
    actions: GroupEditorActions,
    onBack: () -> Unit,
) {
    val deleteDescription = stringResource(resource = Res.string.delete_group)
    val saveDescription = stringResource(resource = Res.string.save_group)
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            AppEditorTopAppBar(
                title = stringResource(resource = if (state.isNew) Res.string.new_group else Res.string.edit_group),
                onBack = onBack,
                backEnabled = !state.isWriting,
                height = 70.dp,
            ) {
                if (!state.isNew)
                    AppEditorButton(
                        label = stringResource(resource = Res.string.delete),
                        icon = AppIcons.Delete,
                        onClick = actions::requestDelete,
                        enabled = state.canDelete,
                        destructive = true,
                        modifier = Modifier.semantics { contentDescription = deleteDescription },
                    )
                AppEditorButton(
                    label = stringResource(
                        resource = if (state.isNew) Res.string.create_group else Res.string.save_changes,
                    ),
                    icon = if (state.isNew) AppIcons.Add else AppIcons.Done,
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
    AppTheme(darkTheme = false) {
        GroupEditorDesktopScreen(
            state = state,
            colors = AppTheme.colors,
            actions = GroupEditorActions(onIntent = {}),
            onBack = {},
        )
    }
}
