package io.github.ckgresla.magictrackpad.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.ckgresla.magictrackpad.common.utils.KEYBOARD_REPORT_ID
import io.github.ckgresla.magictrackpad.common.utils.MOUSE_REPORT_ID
import io.github.ckgresla.magictrackpad.common.utils.REMOTE_REPORT_ID
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.MouseAction
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.virtualKeyboard.VirtualKeyboardLayout
import io.github.ckgresla.magictrackpad.domain.entities.settings.RemoteSettings
import io.github.ckgresla.magictrackpad.domain.usecases.RemoteUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import io.github.ckgresla.magictrackpad.domain.trackpad.HidReports
import kotlin.math.roundToInt

class RemoteViewModel(
    private val useCase: RemoteUseCase
): ViewModel() {

    // ---- Settings ----

    val remoteSettingsFlow: Flow<RemoteSettings> = useCase.remoteSettingsFlow

    // ---- Connection ----

    fun disconnectDevice(): Boolean {
        cancelInput()
        return useCase.disconnectDevice()
    }

    fun cancelInput() {
        sendTextJob?.cancel()
        sendReport(KEYBOARD_REPORT_ID, HidReports.keyboard())
        padButtons = 0
        remoteButtons = 0
        sendMouse()
        sendReport(REMOTE_REPORT_ID, HidReports.consumer())
    }

    // ---- Send ----

    fun sendReport(id: Int, bytes: ByteArray): Boolean {
        return useCase.sendReport(id, bytes)
    }

    // Remote
    val sendRemoteReport: (ByteArray) -> Unit = { bytes -> sendReport(REMOTE_REPORT_ID, bytes) }

    // Touch gestures and the full remote's dedicated buttons can be held independently.
    private var padButtons = 0
    private var remoteButtons = 0

    private fun sendMouse(x: Int = 0, y: Int = 0, wheel: Int = 0, pan: Int = 0) {
        sendReport(MOUSE_REPORT_ID, HidReports.mouse(padButtons or remoteButtons, x, y, wheel, pan))
    }

    fun sendTrackpadReport(buttons: Int, x: Int, y: Int, wheel: Int, pan: Int) {
        padButtons = buttons
        sendMouse(x, y, wheel, pan)
    }

    fun setRemoteMouseButton(action: MouseAction, pressed: Boolean) {
        val button = action.byte.toInt()
        val next = if (pressed) remoteButtons or button else remoteButtons and button.inv()
        if (remoteButtons == next) return
        remoteButtons = next
        sendMouse()
    }

    fun clearRemoteMouseButtons() {
        if (remoteButtons == 0) return
        remoteButtons = 0
        sendMouse()
    }

    fun moveRemotePointer(x: Float, y: Float) {
        sendMouse(x.roundToInt(), y.roundToInt())
    }

    fun scrollRemoteWheel(wheel: Int) {
        sendMouse(wheel = wheel)
    }

    fun sendMouseClick(action: MouseAction) {
        val button = action.byte.toInt()
        val held = padButtons or remoteButtons
        if (button == 0 || held and button != 0) return
        sendReport(MOUSE_REPORT_ID, HidReports.mouse(held or button))
        sendMouse()
    }

    fun sendShortcut(modifiers: Int, usage: Int) {
        if (sendTextJob?.isActive == true) return
        sendReport(KEYBOARD_REPORT_ID, HidReports.keyboard(modifiers, usage))
        sendReport(KEYBOARD_REPORT_ID, HidReports.keyboard())
    }

    fun sendConsumerAction(usage: Int) {
        sendReport(REMOTE_REPORT_ID, HidReports.consumer(usage))
        sendReport(REMOTE_REPORT_ID, HidReports.consumer())
    }

    // Keyboard
    val sendKeyboardReport: (ByteArray) -> Unit = { bytes -> sendReport(KEYBOARD_REPORT_ID, bytes) }

    // Text (Keyboard)
    private var sendTextJob: Job? = null
    val sendTextReport: (String, VirtualKeyboardLayout, Boolean) -> Unit = { text, virtualKeyboardLayout, shouldSendEnter ->
        if(sendTextJob?.isActive != true) {
            sendTextJob = viewModelScope.launch {
                useCase.sendTextReport(text, virtualKeyboardLayout, shouldSendEnter)
            }
        }
    }
}