package io.github.ckgresla.magictrackpad.domain.entities.settings

import io.github.ckgresla.magictrackpad.common.utils.DEFAULT_THEME
import io.github.ckgresla.magictrackpad.common.utils.DEFAULT_USE_BLACK_COLOR_FOR_DARK_THEME
import io.github.ckgresla.magictrackpad.common.utils.DEFAULT_USE_FULL_SCREEN

data class AppearanceSettings(
    val theme: ThemeEntity = DEFAULT_THEME,
    val useDynamicColors: Boolean = false,
    val useBlackColorForDarkTheme: Boolean = DEFAULT_USE_BLACK_COLOR_FOR_DARK_THEME,
    val useFullScreen: Boolean = DEFAULT_USE_FULL_SCREEN
)