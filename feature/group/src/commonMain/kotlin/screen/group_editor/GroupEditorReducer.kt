package com.mkulikov.taskb.feature.group.screen.group_editor

import androidx.compose.foundation.text.input.TextFieldState
import com.mkulikov.taskb.feature.group.api.model.Group
import com.mkulikov.taskb.feature.group.api.model.GroupColor
import com.mkulikov.taskb.feature.group.api.repository.GroupWriteResult
import com.mkulikov.taskb.feature.group.resources.*

internal sealed interface GroupEditorMessage {
    data class ColorChanged(val color: GroupColor) : GroupEditorMessage

    data object Loading : GroupEditorMessage

    data class Loaded(val group: Group?) : GroupEditorMessage

    data object LoadFailed : GroupEditorMessage

    data object Saving : GroupEditorMessage

    data class Saved(val result: GroupWriteResult) : GroupEditorMessage

    data object SaveFailed : GroupEditorMessage

    data object AskDelete : GroupEditorMessage

    data object Deleting : GroupEditorMessage

    data object Deleted : GroupEditorMessage

    data object DeleteFailed : GroupEditorMessage

    data object DismissDialog : GroupEditorMessage
}

internal fun reduceGroupEditor(state: GroupEditorState, message: GroupEditorMessage): GroupEditorState {
    return when (message) {
        is GroupEditorMessage.ColorChanged -> state.copy(color = message.color)
        GroupEditorMessage.Loading -> state.copy(isLoading = true, loadError = null)
        is GroupEditorMessage.Loaded -> if (message.group == null) {
            state.copy(isLoading = false, loadError = Res.string.missing_group)
        } else {
            state.copy(
                isLoading = false,
                original = message.group,
                name = TextFieldState(initialText = message.group.name),
                color = message.group.color,
            )
        }
        GroupEditorMessage.LoadFailed -> state.copy(
            isLoading = false,
            loadError = Res.string.group_load_error,
        )
        GroupEditorMessage.Saving -> state.copy(isSaving = true, dialog = null)
        is GroupEditorMessage.Saved -> when (message.result) {
            GroupWriteResult.Saved -> state.copy(isSaving = false, isFinished = true)
            GroupWriteResult.NameConflict -> state.copy(isSaving = false, dialog = GroupEditorDialog.NameConflict)
            GroupWriteResult.NotFound -> state.copy(
                isSaving = false,
                dialog = GroupEditorDialog.Error(message = Res.string.missing_group),
            )
        }
        GroupEditorMessage.SaveFailed -> state.copy(
            isSaving = false,
            dialog = GroupEditorDialog.Error(message = Res.string.group_save_error),
        )
        GroupEditorMessage.AskDelete -> state.copy(dialog = GroupEditorDialog.ConfirmDelete)
        GroupEditorMessage.Deleting -> state.copy(isDeleting = true, dialog = null)
        GroupEditorMessage.Deleted -> state.copy(isDeleting = false, isFinished = true)
        GroupEditorMessage.DeleteFailed -> state.copy(
            isDeleting = false,
            dialog = GroupEditorDialog.Error(message = Res.string.group_delete_error),
        )
        GroupEditorMessage.DismissDialog -> state.copy(dialog = null)
    }
}
