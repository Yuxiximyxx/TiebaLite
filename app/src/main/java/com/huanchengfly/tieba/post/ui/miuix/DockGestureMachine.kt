package com.huanchengfly.tieba.post.ui.miuix

import kotlin.math.floor
import kotlin.math.roundToInt

sealed interface DockGestureEvent {
    data class Down(val xPx: Float, val currentIndex: Int) : DockGestureEvent
    data class Move(val xPx: Float) : DockGestureEvent
    data object Up : DockGestureEvent
    data object Cancel : DockGestureEvent
}

sealed interface DockGestureIntent {
    data class PressStarted(val index: Int) : DockGestureIntent
    data class DragTo(val value: Float, val deltaPx: Float) : DockGestureIntent
    data class ReleaseSelect(val index: Int) : DockGestureIntent
    data object ReleaseCancel : DockGestureIntent
}

/**
 * Pure gesture-decision state machine for the floating tab dock (MagicCube reference).
 * Tap is a zero-length drag; release selects the slot nearest the tracked value.
 */
class DockGestureMachine(
    private val slotWidthPx: Float,
    private val tabCount: Int,
    private val isLtr: Boolean,
) {
    private var pressed = false
    private var homeIndex = 0
    private var pressedIndex = 0
    private var downXPx = 0f
    private var lastXPx = 0f
    private var value = 0f

    val isPressed: Boolean get() = pressed
    val gestureHomeIndex: Int get() = homeIndex
    private val direction: Float get() = if (isLtr) 1f else -1f

    fun onEvent(event: DockGestureEvent): List<DockGestureIntent> = when (event) {
        is DockGestureEvent.Down -> {
            pressed = true
            homeIndex = event.currentIndex.coerceIn(0, tabCount - 1)
            pressedIndex = slotIndexAt(event.xPx)
            downXPx = event.xPx
            lastXPx = event.xPx
            value = pressedIndex.toFloat()
            listOf(DockGestureIntent.PressStarted(pressedIndex))
        }
        is DockGestureEvent.Move -> {
            if (!pressed) emptyList() else {
                val deltaPx = event.xPx - lastXPx
                lastXPx = event.xPx
                value = (pressedIndex + (event.xPx - downXPx) / slotWidthPx * direction)
                    .coerceIn(0f, (tabCount - 1).toFloat())
                listOf(DockGestureIntent.DragTo(value, deltaPx))
            }
        }
        DockGestureEvent.Up -> {
            if (!pressed) emptyList() else {
                pressed = false
                val index = value.roundToInt().coerceIn(0, tabCount - 1)
                listOf(DockGestureIntent.ReleaseSelect(index))
            }
        }
        DockGestureEvent.Cancel -> {
            if (!pressed) emptyList() else {
                pressed = false
                listOf(DockGestureIntent.ReleaseCancel)
            }
        }
    }

    private fun slotIndexAt(xPx: Float): Int {
        val raw = floor(xPx / slotWidthPx).toInt()
        val index = if (isLtr) raw else tabCount - 1 - raw
        return index.coerceIn(0, tabCount - 1)
    }
}
