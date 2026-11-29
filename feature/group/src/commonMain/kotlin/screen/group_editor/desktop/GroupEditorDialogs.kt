package com.allintheplan.feature.group.screen.group_editor.desktop

import androidx.compose.runtime.Composable
import com.allintheplan.feature.group.resources.*
import com.allintheplan.feature.group.screen.group_editor.GroupEditorActions
import com.allintheplan.feature.group.screen.group_editor.GroupEditorDialog
import com.allintheplan.ui.dialog.AppConfirmationDialog
import com.allintheplan.ui.dialog.AppMessageDialog
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun GroupEditorDialogs(dialog: GroupEditorDialog?, actions: GroupEditorActions) {
    when (dialog) {
        GroupEditorDialog.NameConflict -> AppMessageDialog(
            title = stringResource(resource = Res.string.name_conflict),
            message = stringResource(resource = Res.string.group_name_conflict),
            onDismiss = actions::dismissDialog,
        )
        GroupEditorDialog.ConfirmDelete -> AppConfirmationDialog(
            title = stringResource(resource = Res.string.delete_group),
            message = stringResource(resource = Res.string.group_delete_message),
            confirmText = stringResource(resource = Res.string.delete),
            onConfirm = actions::confirmDelete,
            onDismiss = actions::dismissDialog,
        )
        is GroupEditorDialog.Error -> AppMessageDialog(
            title = stringResource(resource = Res.string.group_error),
            message = stringResource(resource = dialog.message),
            onDismiss = actions::dismissDialog,
        )
        null -> Unit
    }
}
