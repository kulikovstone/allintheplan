package com.mkulikov.taskb.feature.group.screen.group_editor

import com.mkulikov.taskb.feature.group.api.model.GroupColor
import com.mkulikov.taskb.feature.group.resources.*
import org.jetbrains.compose.resources.StringResource

internal val GroupColor.labelResource: StringResource
    get() = when (this) {
        GroupColor.Red -> Res.string.color_red
        GroupColor.Pink -> Res.string.color_pink
        GroupColor.Purple -> Res.string.color_purple
        GroupColor.DeepPurple -> Res.string.color_deep_purple
        GroupColor.Indigo -> Res.string.color_indigo
        GroupColor.Blue -> Res.string.color_blue
        GroupColor.LightBlue -> Res.string.color_light_blue
        GroupColor.Cyan -> Res.string.color_cyan
        GroupColor.Teal -> Res.string.color_teal
        GroupColor.Green -> Res.string.color_green
        GroupColor.LightGreen -> Res.string.color_light_green
        GroupColor.Lime -> Res.string.color_lime
        GroupColor.Yellow -> Res.string.color_yellow
        GroupColor.Amber -> Res.string.color_amber
        GroupColor.Orange -> Res.string.color_orange
        GroupColor.DeepOrange -> Res.string.color_deep_orange
        GroupColor.Brown -> Res.string.color_brown
        GroupColor.Grey -> Res.string.color_grey
        GroupColor.BlueGrey -> Res.string.color_blue_grey
    }
