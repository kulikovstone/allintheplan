package com.mkulikov.taskb.feature.group.screen.group_editor

import androidx.compose.foundation.text.input.TextFieldState
import com.mkulikov.taskb.feature.group.api.model.Group
import com.mkulikov.taskb.feature.group.api.model.GroupColor
import com.mkulikov.taskb.feature.group.resources.*
import org.jetbrains.compose.resources.StringResource

internal data class GroupEditorState(
    val isNew: Boolean,
    val original: Group? = null,
    // Keep text, selection and IME composition synchronous, outside the Store's intent queue.
    val name: TextFieldState = TextFieldState(),
    val color: GroupColor = GroupColor.Grey,
    val isLoading: Boolean = !isNew,
    val isSaving: Boolean = false,
    val isDeleting: Boolean = false,
    val isFinished: Boolean = false,
    val loadError: StringResource? = null,
    val dialog: GroupEditorDialog? = null,
) {
    val isWriting: Boolean
        get() = isSaving || isDeleting

    val isBusy: Boolean
        get() = isLoading || isWriting

    val canEdit: Boolean
        get() = !isBusy && !isFinished && dialog == null && loadError == null

    val canDelete: Boolean
        get() = canEdit && original != null

    val statistics: List<Pair<StringResource, Int>>
        get() = original?.let { group ->
            listOf(
                Res.string.events to group.eventCount,
                Res.string.planned to group.tasks.planned,
                Res.string.completed to group.tasks.completed,
            )
        }.orEmpty()

    val normalizedName: String
        get() = name.text.toString().trim()

    val canSave: Boolean
        get() = canEdit &&
            normalizedName.isNotEmpty() &&
            (isNew || original?.let { group -> group.name != normalizedName || group.color != color } == true)
}

internal sealed interface GroupEditorDialog {
    data object NameConflict : GroupEditorDialog

    data object ConfirmDelete : GroupEditorDialog

    data class Error(val message: StringResource) : GroupEditorDialog
}
