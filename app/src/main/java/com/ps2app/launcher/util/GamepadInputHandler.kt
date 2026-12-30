package com.ps2app.launcher.util

import android.os.SystemClock
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlin.math.abs

enum class GamepadAction {
    NAVIGATE_LEFT,
    NAVIGATE_RIGHT,
    NAVIGATE_UP,
    NAVIGATE_DOWN,
    JUMP_LEFT,
    JUMP_RIGHT,
    CONFIRM,
    BACK,
    INFO_OR_REFRESH,
    OPEN_SETTINGS,
    OPEN_FOLDER
}

/**
 * Mengelola input gamepad (D-Pad digital, Analog Stick kiri, HAT axis, serta tombol X/A, O/B, △/Y, □/X, L1/R1)
 * agar navigasi XMB terasa responsif dengan deadzone & repeat rate ala konsol.
 */
class GamepadInputHandler {

    private val _actions = MutableSharedFlow<GamepadAction>(extraBufferCapacity = 32)
    val actions: SharedFlow<GamepadAction> = _actions.asSharedFlow()

    private var activeAxisDirection: GamepadAction? = null
    private var lastAxisEmitTimeMs: Long = 0L
    private var hasRepeatedCurrentHold: Boolean = false
    private var lastKeyRepeatTimeMs: Long = 0L

    fun mapKeyEvent(nativeEvent: KeyEvent): GamepadAction? {
        if (nativeEvent.action != KeyEvent.ACTION_DOWN) return null

        val isDirectionalKey = when (nativeEvent.keyCode) {
            KeyEvent.KEYCODE_DPAD_LEFT,
            KeyEvent.KEYCODE_DPAD_RIGHT,
            KeyEvent.KEYCODE_DPAD_UP,
            KeyEvent.KEYCODE_DPAD_DOWN -> true
            else -> false
        }

        if (isDirectionalKey) {
            if (nativeEvent.repeatCount > 0) {
                val now = SystemClock.uptimeMillis()
                if (now - lastKeyRepeatTimeMs < KEY_REPEAT_THROTTLE_MS) {
                    return null
                }
                lastKeyRepeatTimeMs = now
            } else {
                lastKeyRepeatTimeMs = SystemClock.uptimeMillis()
            }
        } else if (nativeEvent.repeatCount > 0) {
            return null
        }

        return when (nativeEvent.keyCode) {
            KeyEvent.KEYCODE_DPAD_LEFT -> GamepadAction.NAVIGATE_LEFT
            KeyEvent.KEYCODE_DPAD_RIGHT -> GamepadAction.NAVIGATE_RIGHT
            KeyEvent.KEYCODE_DPAD_UP -> GamepadAction.NAVIGATE_UP
            KeyEvent.KEYCODE_DPAD_DOWN -> GamepadAction.NAVIGATE_DOWN
            KeyEvent.KEYCODE_BUTTON_L1 -> GamepadAction.JUMP_LEFT
            KeyEvent.KEYCODE_BUTTON_R1 -> GamepadAction.JUMP_RIGHT
            KeyEvent.KEYCODE_BUTTON_A,
            KeyEvent.KEYCODE_DPAD_CENTER,
            KeyEvent.KEYCODE_ENTER,
            KeyEvent.KEYCODE_NUMPAD_ENTER -> GamepadAction.CONFIRM
            KeyEvent.KEYCODE_BUTTON_B,
            KeyEvent.KEYCODE_ESCAPE -> GamepadAction.BACK
            KeyEvent.KEYCODE_BUTTON_Y,
            KeyEvent.KEYCODE_INFO,
            KeyEvent.KEYCODE_F1 -> GamepadAction.INFO_OR_REFRESH
            KeyEvent.KEYCODE_BUTTON_X -> GamepadAction.OPEN_FOLDER
            KeyEvent.KEYCODE_BUTTON_START,
            KeyEvent.KEYCODE_MENU -> GamepadAction.OPEN_SETTINGS
            else -> null
        }
    }

    fun handleGenericMotionEvent(event: MotionEvent): Boolean {
        if (event.action != MotionEvent.ACTION_MOVE) return false
        val fromJoystickOrGamepad = event.isFromSource(InputDevice.SOURCE_JOYSTICK) ||
            event.isFromSource(InputDevice.SOURCE_GAMEPAD) ||
            event.isFromSource(InputDevice.SOURCE_DPAD)
        if (!fromJoystickOrGamepad) return false

        val device = event.device
        val hatX = getCenteredAxis(event, device, MotionEvent.AXIS_HAT_X, HAT_DEADZONE)
        val hatY = getCenteredAxis(event, device, MotionEvent.AXIS_HAT_Y, HAT_DEADZONE)
        val stickX = getCenteredAxis(event, device, MotionEvent.AXIS_X, STICK_DEADZONE)
        val stickY = getCenteredAxis(event, device, MotionEvent.AXIS_Y, STICK_DEADZONE)

        val x = if (abs(hatX) > abs(stickX)) hatX else stickX
        val y = if (abs(hatY) > abs(stickY)) hatY else stickY

        val direction = when {
            abs(x) < 0.01f && abs(y) < 0.01f -> null
            abs(x) >= abs(y) -> if (x < 0f) GamepadAction.NAVIGATE_LEFT else GamepadAction.NAVIGATE_RIGHT
            else -> if (y < 0f) GamepadAction.NAVIGATE_UP else GamepadAction.NAVIGATE_DOWN
        }

        if (direction == null) {
            activeAxisDirection = null
            hasRepeatedCurrentHold = false
            return false
        }

        val now = SystemClock.uptimeMillis()
        if (direction != activeAxisDirection) {
            activeAxisDirection = direction
            hasRepeatedCurrentHold = false
            lastAxisEmitTimeMs = now
            _actions.tryEmit(direction)
        } else {
            val requiredDelay = if (hasRepeatedCurrentHold) {
                STICK_REPEAT_INTERVAL_MS
            } else {
                STICK_INITIAL_DELAY_MS
            }
            if (now - lastAxisEmitTimeMs >= requiredDelay) {
                hasRepeatedCurrentHold = true
                lastAxisEmitTimeMs = now
                _actions.tryEmit(direction)
            }
        }
        return true
    }

    private fun getCenteredAxis(
        event: MotionEvent,
        device: InputDevice?,
        axis: Int,
        minDeadzone: Float
    ): Float {
        val value = event.getAxisValue(axis)
        val range = device?.getMotionRange(axis, event.source)
        val flat = range?.flat ?: 0f
        val threshold = maxOf(minDeadzone, flat)
        return if (abs(value) > threshold) value else 0f
    }

    companion object {
        private const val STICK_DEADZONE = 0.55f
        private const val HAT_DEADZONE = 0.50f
        private const val STICK_INITIAL_DELAY_MS = 260L
        private const val STICK_REPEAT_INTERVAL_MS = 160L
        private const val KEY_REPEAT_THROTTLE_MS = 135L
    }
}
