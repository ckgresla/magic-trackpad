package io.github.ckgresla.magictrackpad.domain.entities.settings

import io.github.ckgresla.magictrackpad.common.utils.DEFAULT_KEYBOARD_LANGUAGE
import io.github.ckgresla.magictrackpad.common.utils.DEFAULT_MOUSE_SCROLL_SPEED
import io.github.ckgresla.magictrackpad.common.utils.DEFAULT_MOUSE_SPEED
import io.github.ckgresla.magictrackpad.common.utils.DEFAULT_MUST_CLEAR_INPUT_FIELD
import io.github.ckgresla.magictrackpad.common.utils.DEFAULT_REMOTE_NAVIGATION
import io.github.ckgresla.magictrackpad.common.utils.DEFAULT_SHOULD_INVERT_MOUSE_SCROLLING_DIRECTION
import io.github.ckgresla.magictrackpad.common.utils.DEFAULT_USE_ADVANCED_KEYBOARD
import io.github.ckgresla.magictrackpad.common.utils.DEFAULT_USE_ADVANCED_KEYBOARD_INTEGRATED
import io.github.ckgresla.magictrackpad.common.utils.DEFAULT_USE_ENTER_FOR_SELECTION
import io.github.ckgresla.magictrackpad.common.utils.DEFAULT_USE_GYROSCOPE
import io.github.ckgresla.magictrackpad.common.utils.DEFAULT_USE_MINIMALIST_REMOTE
import io.github.ckgresla.magictrackpad.common.utils.USE_MOUSE_NAVIGATION_BY_DEFAULT
import io.github.ckgresla.magictrackpad.domain.entities.RemoteNavigationEntity
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.PhysicalVolumeButtonAction
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.KeyboardLanguage

data class RemoteSettings(
    // ---- Mouse ----
    val mouseSpeed: Float = DEFAULT_MOUSE_SPEED,
    val mouseScrollSpeed: Float = DEFAULT_MOUSE_SCROLL_SPEED,
    val shouldInvertMouseScrollingDirection: Boolean = DEFAULT_SHOULD_INVERT_MOUSE_SCROLLING_DIRECTION,
    val useGyroscope: Boolean = DEFAULT_USE_GYROSCOPE,

    // ---- Keyboard ----
    val keyboardLanguage: KeyboardLanguage = DEFAULT_KEYBOARD_LANGUAGE,
    val mustClearInputField: Boolean = DEFAULT_MUST_CLEAR_INPUT_FIELD,
    val useAdvancedKeyboard: Boolean = DEFAULT_USE_ADVANCED_KEYBOARD,
    val useAdvancedKeyboardIntegrated: Boolean = DEFAULT_USE_ADVANCED_KEYBOARD_INTEGRATED,

    // ---- Remote ----
    val remoteNavigationEntity: RemoteNavigationEntity = DEFAULT_REMOTE_NAVIGATION,
    val useMinimalistRemote: Boolean = DEFAULT_USE_MINIMALIST_REMOTE,
    val useEnterForSelection: Boolean = DEFAULT_USE_ENTER_FOR_SELECTION,
    val useMouseNavigationByDefault: Boolean = USE_MOUSE_NAVIGATION_BY_DEFAULT,
    val physicalVolumeUpButtonAction: PhysicalVolumeButtonAction = PhysicalVolumeButtonAction.DEFAULT,
    val physicalVolumeDownButtonAction: PhysicalVolumeButtonAction = PhysicalVolumeButtonAction.DEFAULT
)