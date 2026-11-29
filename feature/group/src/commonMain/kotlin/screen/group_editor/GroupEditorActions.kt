package com.allintheplan.feature.group.screen.group_editor

import com.allintheplan.feature.group.api.model.GroupColor

internal class GroupEditorActions(private val onIntent: (GroupEditorIntent) -> Unit) {
    fun save() = onIntent(GroupEditorIntent.Save)

    fun requestDelete() = onIntent(GroupEditorIntent.PrepareDelete)

    fun confirmDelete() = onIntent(GroupEditorIntent.ConfirmDelete)

    fun dismissDialog() = onIntent(GroupEditorIntent.DismissDialog)

    fun changeColor(color: GroupColor) = onIntent(GroupEditorIntent.ColorChanged(color = color))

    fun retryLoad() = onIntent(GroupEditorIntent.RetryLoad)
}
