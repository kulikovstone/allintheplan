package com.mkulikov.taskb.feature.group.api.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.mkulikov.taskb.ui.theme.Palette

enum class GroupColor(val color: Color) {
    Red(color = Palette.Red.s400),
    Pink(color = Palette.Pink.s400),
    Purple(color = Palette.Purple.s400),
    DeepPurple(color = Palette.DeepPurple.s400),
    Indigo(color = Palette.Indigo.s400),
    Blue(color = Palette.Blue.s400),
    LightBlue(color = Palette.LightBlue.s400),
    Cyan(color = Palette.Cyan.s400),
    Teal(color = Palette.Teal.s400),
    Green(color = Palette.Green.s400),
    LightGreen(color = Palette.LightGreen.s400),
    Lime(color = Palette.Lime.s400),
    Yellow(color = Palette.Yellow.s400),
    Amber(color = Palette.Amber.s400),
    Orange(color = Palette.Orange.s400),
    DeepOrange(color = Palette.DeepOrange.s400),
    Brown(color = Palette.Brown.s400),
    Grey(color = Palette.Grey.s400),
    BlueGrey(color = Palette.BlueGrey.s400);

    companion object {
        fun fromArgb(argb: Int): GroupColor = entries.firstOrNull { color -> color.color.toArgb() == argb } ?: Grey
    }
}
