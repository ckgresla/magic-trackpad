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
        sendTrackpadReport(0, 0, 0, 0, 0)
        sendReport(REMOTE_REPORT_ID, HidReports.consumer())
    }

    // ---- Send ----

    fun sendReport(id: Int, bytes: ByteArray): Boolean {
        return useCase.sendReport(id, bytes)
    }

    // Remote
    val sendRemoteReport: (ByteArray) -> Unit = { bytes -> sendReport(REMOTE_REPORT_ID, bytes) }

    // Mouse
    val sendMouseReport: (MouseAction, Float, Float, Float) -> Unit = { input, x, y, wheel ->
        sendTrackpadReport(input.byte.toInt(), x.roundToInt(), y.roundToInt(), wheel.roundToInt(), 0)
    }

    private var heldMouseButtons = 0

    fun sendTrackpadReport(buttons: Int, x: Int, y: Int, wheel: Int, pan: Int) {
        heldMouseButtons = buttons
        sendReport(MOUSE_REPORT_ID, HidReports.mouse(buttons, x, y, wheel, pan))
    }

    fun sendMouseClick(action: MouseAction) {
        val button = action.byte.toInt()
        val held = heldMouseButtons
        if (button == 0 || held and button != 0) return
        sendReport(MOUSE_REPORT_ID, HidReports.mouse(held or button))
        sendReport(MOUSE_REPORT_ID, HidReports.mouse(held))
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