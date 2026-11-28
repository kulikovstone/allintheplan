package com.mkulikov.taskb.feature.group.screen.group_editor.desktop

import androidx.compose.runtime.Composable
import com.mkulikov.taskb.feature.group.screen.group_editor.GroupEditorActions
import com.mkulikov.taskb.feature.group.screen.group_editor.GroupEditorDialog
import com.mkulikov.taskb.ui.dialog.TaskBConfirmationDialog
import com.mkulikov.taskb.ui.dialog.TaskBMessageDialog

@Composable
internal fun GroupEditorDialogs(dialog: GroupEditorDialog?, actions: GroupEditorActions) {
    when (dialog) {
        GroupEditorDialog.NameConflict -> TaskBMessageDialog(
            title = "Name conflict",
            message = "A group with this name already exists.",
            onDismiss = actions::dismissDialog,
        )
        GroupEditorDialog.ConfirmDelete -> TaskBConfirmationDialog(
            title = "Delete group",
            message = "The group will be deleted. Its tasks will be kept.",
            confirmText = "Delete",
            onConfirm = actions::confirmDelete,
            onDismiss = actions::dismissDialog,
        )
        is GroupEditorDialog.Error -> TaskBMessageDialog(
            title = "Group error",
            message = dialog.message,
            onDismiss = actions::dismissDialog,
        )
        null -> Unit
    }
}
