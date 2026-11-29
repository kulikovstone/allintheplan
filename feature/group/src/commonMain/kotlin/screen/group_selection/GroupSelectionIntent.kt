package com.allintheplan.feature.group.screen.group_selection

internal sealed interface GroupSelectionIntent {
    data class Select(val groupId: Int?) : GroupSelectionIntent

    data object RetryLoad : GroupSelectionIntent
}
