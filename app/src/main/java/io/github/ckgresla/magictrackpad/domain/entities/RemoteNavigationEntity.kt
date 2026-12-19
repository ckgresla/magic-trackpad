package io.github.ckgresla.magictrackpad.domain.entities

import androidx.annotation.StringRes
import io.github.ckgresla.magictrackpad.R

enum class RemoteNavigationEntity(@param:StringRes val type: Int, @param:StringRes val description: Int) {
    D_PAD(R.string.d_pad, R.string.d_pad_description),
    TOUCHPAD(R.string.touchpad, R.string.touchpad_description)
}