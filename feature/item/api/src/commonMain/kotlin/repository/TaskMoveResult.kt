package com.allintheplan.feature.item.api.repository

enum class TaskMoveResult {
    MovedOccurrence,
    MovedFollowing,
    CompletedOnDate,
    Conflict,
}
