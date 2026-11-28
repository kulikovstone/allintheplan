package com.mkulikov.taskb.feature.group.screen.group_editor.desktop

import androidx.compose.runtime.Composable
import com.mkulikov.taskb.feature.group.resources.*
import com.mkulikov.taskb.feature.group.screen.group_editor.GroupEditorActions
import com.mkulikov.taskb.feature.group.screen.group_editor.GroupEditorDialog
import com.mkulikov.taskb.ui.dialog.TaskBConfirmationDialog
import com.mkulikov.taskb.ui.dialog.TaskBMessageDialog
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun GroupEditorDialogs(dialog: GroupEditorDialog?, actions: GroupEditorActions) {
    when (dialog) {
        GroupEditorDialog.NameConflict -> TaskBMessageDialog(
            title = stringResource(resource = Res.string.name_conflict),
            message = stringResource(resource = Res.string.group_name_conflict),
            onDismiss = actions::dismissDialog,
        )
        GroupEditorDialog.ConfirmDelete -> TaskBConfirmationDialog(
            title = stringResource(resource = Res.string.delete_group),
            message = stringResource(resource = Res.string.group_delete_message),
            confirmText = stringResource(resource = Res.string.delete),
            onConfirm = actions::confirmDelete,
            onDismiss = actions::dismissDialog,
        )
        is GroupEditorDialog.Error -> TaskBMessageDialog(
            title = stringResource(resource = Res.string.group_error),
            message = stringResource(resource = dialog.message),
            onDismiss = actions::dismissDialog,
        )
        null -> Unit
    }
}
