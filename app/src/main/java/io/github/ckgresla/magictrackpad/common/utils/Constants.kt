package io.github.ckgresla.magictrackpad.common.utils

import io.github.ckgresla.magictrackpad.domain.entities.RemoteNavigationEntity
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.KeyboardLanguage
import io.github.ckgresla.magictrackpad.domain.entities.settings.ThemeEntity

const val NOTIFICATION_ID = 1
const val NOTIFICATION_CHANNEL_ID = "notificationChannelId"

const val SOURCE_CODE_LINK = "https://github.com/ckgresla/magic-trackpad"
const val WEB_SITE_LINK = "https://github.com/ckgresla/magic-trackpad"

const val DATA_STORE_PREFERENCES_SETTINGS_NAME = "dataStoreSettings"

// ---- Settings default value ----

// ---- Appearance ----
val DEFAULT_THEME = ThemeEntity.SYSTEM
const val DEFAULT_USE_BLACK_COLOR_FOR_DARK_THEME: Boolean = false
const val DEFAULT_USE_FULL_SCREEN: Boolean = false

// ---- Mouse ----
const val DEFAULT_MOUSE_SPEED: Float = 1f
const val DEFAULT_MOUSE_SCROLL_SPEED: Float = 1f
const val DEFAULT_SHOULD_INVERT_MOUSE_SCROLLING_DIRECTION: Boolean = false
const val DEFAULT_USE_GYROSCOPE: Boolean = false
const val TAP_DURATION_MAX: Long = 200L
const val TAP_DRIFT_MAX_PX: Float = 5f

// ---- Keyboard ----
val DEFAULT_KEYBOARD_LANGUAGE: KeyboardLanguage = KeyboardLanguage.ENGLISH_US
const val DEFAULT_MUST_CLEAR_INPUT_FIELD: Boolean = true
const val DEFAULT_USE_ADVANCED_KEYBOARD: Boolean = false
const val DEFAULT_USE_ADVANCED_KEYBOARD_INTEGRATED: Boolean = false

// ---- Remote ----
val DEFAULT_REMOTE_NAVIGATION: RemoteNavigationEntity = RemoteNavigationEntity.D_PAD
const val DEFAULT_USE_MINIMALIST_REMOTE: Boolean = false
const val DEFAULT_USE_ENTER_FOR_SELECTION: Boolean = false

const val DELAY_BETWEEN_KEY_PRESSES_IN_MILLIS = 25L

const val USE_MOUSE_NAVIGATION_BY_DEFAULT = true

// ---- HID Descriptor ----

const val KEYBOARD_REPORT_ID = 0x01
const val MOUSE_REPORT_ID = 0x02
const val REMOTE_REPORT_ID = 0x03

val REMOTE_INPUT_NONE = byteArrayOf(0x00, 0x00)

// Adapted from Atharok’s BtRemote and jqssun/android-bt-remote (GPL-3.0).
val bluetoothHidDescriptor = byteArrayOf(
    // Mouse first so hosts that select one primary usage see a pointer.
    0x05, 0x01, 0x09, 0x02, 0xA1.toByte(), 0x01, 0x85.toByte(), MOUSE_REPORT_ID.toByte(),
    0x09, 0x01, 0xA1.toByte(), 0x00,
    0x05, 0x09, 0x19, 0x01, 0x29, 0x03, 0x15, 0x00, 0x25, 0x01,
    0x75, 0x01, 0x95.toByte(), 0x03, 0x81.toByte(), 0x02,
    0x75, 0x05, 0x95.toByte(), 0x01, 0x81.toByte(), 0x03,
    0x05, 0x01, 0x09, 0x30, 0x09, 0x31, 0x09, 0x38, 0x15, 0x81.toByte(), 0x25, 0x7F,
    0x75, 0x08, 0x95.toByte(), 0x03, 0x81.toByte(), 0x06,
    // Consumer AC Pan is the fourth signed relative axis.
    0x05, 0x0C, 0x0A, 0x38, 0x02, 0x95.toByte(), 0x01, 0x81.toByte(), 0x06,
    0xC0.toByte(), 0xC0.toByte(),

    // Standard eight-byte keyboard input report: modifier, reserved, six key usages.
    0x05, 0x01, 0x09, 0x06, 0xA1.toByte(), 0x01, 0x85.toByte(), KEYBOARD_REPORT_ID.toByte(),
    0x05, 0x07, 0x19, 0xE0.toByte(), 0x29, 0xE7.toByte(), 0x15, 0x00, 0x25, 0x01,
    0x75, 0x01, 0x95.toByte(), 0x08, 0x81.toByte(), 0x02,
    0x75, 0x08, 0x95.toByte(), 0x01, 0x81.toByte(), 0x03,
    0x19, 0x00, 0x29, 0xFF.toByte(), 0x15, 0x00, 0x26, 0xFF.toByte(), 0x00,
    0x75, 0x08, 0x95.toByte(), 0x06, 0x81.toByte(), 0x00,
    0xC0.toByte(),

    // Consumer control sends one little-endian usage value per report.
    0x05, 0x0C, 0x09, 0x01, 0xA1.toByte(), 0x01, 0x85.toByte(), REMOTE_REPORT_ID.toByte(),
    0x19, 0x00, 0x2A, 0xFF.toByte(), 0x03, 0x15, 0x00, 0x26, 0xFF.toByte(), 0x03,
    0x75, 0x10, 0x95.toByte(), 0x01, 0x81.toByte(), 0x00, 0xC0.toByte()
)
