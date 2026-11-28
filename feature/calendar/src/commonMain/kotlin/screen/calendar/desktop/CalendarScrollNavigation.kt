package com.mkulikov.taskb.feature.calendar.screen.calendar.desktop

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.isCtrlPressed
import androidx.compose.ui.input.pointer.pointerInput
import com.mkulikov.taskb.feature.calendar.screen.calendar.CalendarIntent
import kotlin.time.TimeMark
import kotlin.time.TimeSource

@Composable
internal fun Modifier.calendarScrollNavigation(onIntent: (CalendarIntent) -> Unit): Modifier {
    val latestIntent by rememberUpdatedState(newValue = onIntent)
    return pointerInput(key1 = Unit) {
        awaitPointerEventScope {
            var lastScroll: TimeMark? = null
            while (true) {
                val event = awaitPointerEvent()
                if (event.type != PointerEventType.Scroll) continue
                val delta = event.changes.sumOf { change -> change.scrollDelta.y.toDouble() }
                if (delta == 0.0) continue
                if (lastScroll == null || lastScroll.elapsedNow().inWholeMilliseconds >= 250) {
                    val intent = if (event.keyboardModifiers.isCtrlPressed) {
                        if (delta > 0) CalendarIntent.NextYear else CalendarIntent.PreviousYear
                    } else {
                        if (delta > 0) CalendarIntent.NextMonth else CalendarIntent.PreviousMonth
                    }
                    latestIntent(intent)
                    lastScroll = TimeSource.Monotonic.markNow()
                }
                event.changes.forEach(action = PointerInputChange::consume)
            }
        }
    }
}
