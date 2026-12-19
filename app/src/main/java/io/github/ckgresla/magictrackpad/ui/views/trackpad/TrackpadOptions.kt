package io.github.ckgresla.magictrackpad.ui.views.trackpad

import android.content.SharedPreferences
import io.github.ckgresla.magictrackpad.domain.trackpad.Gesture

private const val COMMAND = 0x08
private const val CONTROL = 0x01
private const val SHIFT = 0x02

internal enum class MacCommand(val title: String, val modifiers: Int = 0, val key: Int = 0) {
    NONE("Off"),
    MISSION_CONTROL("Mission Control", CONTROL, 0x52),
    APP_EXPOSE("App Exposé", CONTROL, 0x51),
    PREVIOUS_DESKTOP("Previous desktop", CONTROL, 0x50),
    NEXT_DESKTOP("Next desktop", CONTROL, 0x4F),
    APP_SWITCH("Switch apps", COMMAND, 0x2B),
    SHOW_DESKTOP("Show Desktop (F11)", key = 0x44),
    APPLICATIONS("Applications (F4)", key = 0x3D),
    LOOK_UP("Look Up", CONTROL or COMMAND, 0x07),
    BACK("Browser back", COMMAND, 0x2F),
    FORWARD("Browser forward", COMMAND, 0x30),
    ZOOM_IN("Zoom in", COMMAND, 0x2E),
    ZOOM_OUT("Zoom out", COMMAND, 0x2D),
    ZOOM_RESET("Reset zoom", COMMAND, 0x27),
    ROTATE_LEFT("Rotate left in Preview", COMMAND, 0x0F),
    ROTATE_RIGHT("Rotate right in Preview", COMMAND, 0x15),
    COPY("Copy", COMMAND, 0x06),
    PASTE("Paste", COMMAND, 0x19),
    UNDO("Undo", COMMAND, 0x1D),
    REDO("Redo", COMMAND or SHIFT, 0x1D),
    SPOTLIGHT("Spotlight", COMMAND, 0x2C)
}

internal data class TrackpadOptions(
    val haptics: Boolean = true,
    val acceleration: Boolean = false,
    val dim: Boolean = false,
    val threeFingerDrag: Boolean = true,
    val browserNavigation: Boolean = false,
    val appZoom: Boolean = false,
    val twoFingerDoubleClick: Boolean = false,
    val twoFingerLookUp: Boolean = false,
    val shortcuts: Map<Gesture, MacCommand> = emptyMap()
) {
    fun shortcut(gesture: Gesture): MacCommand = when (gesture) {
        Gesture.TWO_HOLD -> if (twoFingerLookUp) MacCommand.LOOK_UP else MacCommand.NONE
        Gesture.TWO_LEFT -> if (browserNavigation) MacCommand.BACK else MacCommand.NONE
        Gesture.TWO_RIGHT -> if (browserNavigation) MacCommand.FORWARD else MacCommand.NONE
        Gesture.PINCH_IN -> if (appZoom) MacCommand.ZOOM_OUT else MacCommand.NONE
        Gesture.PINCH_OUT -> if (appZoom) MacCommand.ZOOM_IN else MacCommand.NONE
        Gesture.TWO_DOUBLE_TAP -> if (appZoom) MacCommand.ZOOM_RESET else MacCommand.NONE
        Gesture.ROTATE_LEFT -> if (appZoom) MacCommand.ROTATE_LEFT else MacCommand.NONE
        Gesture.ROTATE_RIGHT -> if (appZoom) MacCommand.ROTATE_RIGHT else MacCommand.NONE
        else -> shortcuts[gesture] ?: MacCommand.NONE
    }

    fun save(prefs: SharedPreferences) {
        val edit = prefs.edit()
            .putBoolean("haptics", haptics)
            .putBoolean("acceleration", acceleration)
            .putBoolean("dim", dim)
            .putBoolean("threeFingerDrag", threeFingerDrag)
            .putBoolean("browserNavigation", browserNavigation)
            .putBoolean("appZoom", appZoom)
            .putBoolean("twoFingerDoubleClick", twoFingerDoubleClick)
            .putBoolean("twoFingerLookUp", twoFingerLookUp)
        shortcuts.forEach { (gesture, command) -> edit.putString(gesture.name, command.name) }
        edit.apply()
    }

    companion object {
        fun read(prefs: SharedPreferences) = TrackpadOptions(
            haptics = prefs.getBoolean("haptics", true),
            acceleration = prefs.getBoolean("acceleration", false),
            dim = prefs.getBoolean("dim", false),
            threeFingerDrag = prefs.getBoolean("threeFingerDrag", true),
            browserNavigation = prefs.getBoolean("browserNavigation", false),
            appZoom = prefs.getBoolean("appZoom", false),
            twoFingerDoubleClick = prefs.getBoolean("twoFingerDoubleClick", false),
            twoFingerLookUp = prefs.getBoolean("twoFingerLookUp", false),
            shortcuts = Gesture.entries.associateWith { gesture ->
                MacCommand.entries.firstOrNull { it.name == prefs.getString(gesture.name, null) } ?: MacCommand.NONE
            }
        )
    }
}
