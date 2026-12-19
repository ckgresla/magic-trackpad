package io.github.ckgresla.magictrackpad.data.bluetooth

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothHidDevice
import android.bluetooth.BluetoothHidDeviceAppSdpSettings
import android.bluetooth.BluetoothProfile
import android.bluetooth.BluetoothProfile.ServiceListener
import android.content.Context
import androidx.annotation.RequiresPermission
import io.github.ckgresla.magictrackpad.common.utils.DELAY_BETWEEN_KEY_PRESSES_IN_MILLIS
import io.github.ckgresla.magictrackpad.common.utils.KEYBOARD_REPORT_ID
import io.github.ckgresla.magictrackpad.common.utils.MOUSE_REPORT_ID
import io.github.ckgresla.magictrackpad.common.utils.REMOTE_REPORT_ID
import io.github.ckgresla.magictrackpad.domain.trackpad.HidReports
import io.github.ckgresla.magictrackpad.common.utils.REMOTE_INPUT_NONE
import io.github.ckgresla.magictrackpad.common.utils.checkBluetoothConnectPermission
import io.github.ckgresla.magictrackpad.common.utils.isMacAddress
import io.github.ckgresla.magictrackpad.domain.entities.DeviceHidConnectionState
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.RemoteButtonProperties
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.virtualKeyboard.VirtualKeyboardLayout
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale

class BluetoothHidCore(
    private val context: Context,
    private val adapter: BluetoothAdapter?,
    private val hidSettings: BluetoothHidDeviceAppSdpSettings
) {
    private var bluetoothHidDevice: BluetoothHidDevice? = null

    private val _isBluetoothServiceRunning: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isBluetoothServiceRunning: StateFlow<Boolean> = _isBluetoothServiceRunning

    private val _isBluetoothHidProfileRegistered: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isBluetoothHidProfileRegistered: StateFlow<Boolean> = _isBluetoothHidProfileRegistered

    private var autoConnectDeviceAddress: String = ""
    private var profileRequested = false
    private var pendingDevice: BluetoothDevice? = null

    // ---- HID Profile ----

    fun startBluetoothHidProfile(autoConnectDeviceAddress: String) {
        if (profileRequested) return
        this.autoConnectDeviceAddress = autoConnectDeviceAddress
        profileRequested = adapter?.getProfileProxy(context, serviceListener, BluetoothProfile.HID_DEVICE) == true
    }

    fun stopBluetoothHidProfile() {
        profileRequested = false
        bluetoothHidDevice?.let { hidDevice ->
            if (checkBluetoothConnectPermission(context)) {
                disconnectDevice(hidDevice)
                hidDevice.unregisterApp()
            }
            adapter?.closeProfileProxy(BluetoothProfile.HID_DEVICE, hidDevice)
        }
        bluetoothHidDevice = null
        bluetoothDevice = null
        pendingDevice = null
        _isBluetoothHidProfileRegistered.value = false
        _deviceHidConnectionState.value = DeviceHidConnectionState()
        _isBluetoothServiceRunning.value = false
    }

    // ---- BluetoothProfile.ServiceListener implementation ----

    private val serviceListener = object : ServiceListener {
        override fun onServiceConnected(i: Int, bluetoothProfile: BluetoothProfile?) {
            val hidDevice = bluetoothProfile as? BluetoothHidDevice ?: return
            if (!profileRequested) {
                adapter?.closeProfileProxy(BluetoothProfile.HID_DEVICE, hidDevice)
                return
            }
            bluetoothHidDevice = hidDevice
            if (checkBluetoothConnectPermission(context)) {
                _isBluetoothHidProfileRegistered.value =
                    hidDevice.registerApp(hidSettings, null, null, context.mainExecutor, callback)
            }
            _isBluetoothServiceRunning.value = true
        }

        override fun onServiceDisconnected(i: Int) {
            bluetoothHidDevice = null
            bluetoothDevice = null
            pendingDevice = null
            profileRequested = false
            _isBluetoothHidProfileRegistered.value = false
            _deviceHidConnectionState.value = DeviceHidConnectionState()
            _isBluetoothServiceRunning.value = false
        }
    }

    // ---- BluetoothHidDevice.Callback implementation ----

    private val callback = object : BluetoothHidDevice.Callback() {

        override fun onAppStatusChanged(pluggedDevice: BluetoothDevice?, registered: Boolean) {
            if (!profileRequested) return
            _isBluetoothHidProfileRegistered.value = registered
            if (!registered) {
                bluetoothDevice = null
                pendingDevice = null
                _deviceHidConnectionState.value = DeviceHidConnectionState()
            } else if (isMacAddress(autoConnectDeviceAddress)) {
                connectDevice(autoConnectDeviceAddress)
            }
        }

        override fun onConnectionStateChanged(device: BluetoothDevice?, state: Int) {
            if (!profileRequested || device == null || !checkBluetoothConnectPermission(context)) return
            val active = bluetoothDevice
            val pending = pendingDevice
            if (state == BluetoothProfile.STATE_CONNECTED) {
                if (device.bondState != BluetoothDevice.BOND_BONDED ||
                    (active != null && device != active) || (pending != null && device != pending)
                ) {
                    bluetoothHidDevice?.disconnect(device)
                    return
                }
                bluetoothDevice = device
                pendingDevice = null
                releaseInput()
            } else if (device == active || device == pending) {
                if (state == BluetoothProfile.STATE_DISCONNECTED) {
                    if (device == active) bluetoothDevice = null
                    if (device == pending) pendingDevice = null
                }
            } else {
                return
            }
            _deviceHidConnectionState.value = DeviceHidConnectionState(state, device.name ?: "Bluetooth host")
        }
    }

    // ---- Device Connection ----

    private var bluetoothDevice: BluetoothDevice? = null

    fun connectDevice(deviceAddress: String): Boolean {
        if (checkBluetoothConnectPermission(context)) {
            bluetoothHidDevice?.let {
                return connectDevice(it, deviceAddress)
            }
        }
        return false
    }

    fun disconnectDevice(): Boolean {
        if (checkBluetoothConnectPermission(context)) {
            bluetoothHidDevice?.let {
                return disconnectDevice(it)
            }
        }
        return false
    }

    @RequiresPermission(value = "android.permission.BLUETOOTH_CONNECT")
    private fun connectDevice(hidDevice: BluetoothHidDevice, deviceAddress: String): Boolean {
        val target = adapter?.getRemoteDevice(deviceAddress.uppercase(Locale.ROOT)) ?: return false
        if (bluetoothDevice == target || pendingDevice == target) return true
        if (bluetoothDevice != null || pendingDevice != null) return false
        pendingDevice = target
        if (hidDevice.connect(target)) return true
        pendingDevice = null
        return false
    }

    @RequiresPermission(value = "android.permission.BLUETOOTH_CONNECT")
    private fun disconnectDevice(hidDevice: BluetoothHidDevice): Boolean {
        val target = bluetoothDevice ?: pendingDevice ?: return false
        releaseInput()
        val accepted = hidDevice.disconnect(target)
        if (accepted) {
            bluetoothDevice = null
            pendingDevice = target
            _deviceHidConnectionState.value = DeviceHidConnectionState(
                BluetoothProfile.STATE_DISCONNECTING, target.name ?: "Bluetooth host"
            )
        }
        return accepted
    }

    private fun releaseInput() {
        sendReport(MOUSE_REPORT_ID, HidReports.mouse())
        sendReport(KEYBOARD_REPORT_ID, HidReports.keyboard())
        sendReport(REMOTE_REPORT_ID, HidReports.consumer())
    }

    // ---- StateFlow ----

    private val _deviceHidConnectionState: MutableStateFlow<DeviceHidConnectionState> = MutableStateFlow(
        DeviceHidConnectionState()
    )
    val deviceHidConnectionState: StateFlow<DeviceHidConnectionState> = _deviceHidConnectionState

    // ---- Send Report ----

    private fun sendAndroidReport(
        hidDevice: BluetoothHidDevice,
        device: BluetoothDevice,
        id: Int,
        bytes: ByteArray
    ): Boolean {
        val report = if (id == KEYBOARD_REPORT_ID) HidReports.normalizeKeyboard(bytes) else bytes
        return hidDevice.sendReport(device, id, report)
    }

    fun sendReport(id: Int, bytes: ByteArray): Boolean {
        var success = false
        bluetoothDevice?.let { device ->
            bluetoothHidDevice?.let { hidDevice ->
                if (checkBluetoothConnectPermission(context)) {
                    success = sendAndroidReport(hidDevice, device, id, bytes)
                }
            }
        }
        return success
    }

    suspend fun sendTextReport(
        text: String,
        virtualKeyboardLayout: VirtualKeyboardLayout,
        shouldSendEnter: Boolean
    ): Boolean {
        val device = bluetoothDevice ?: return false
        val hidDevice = bluetoothHidDevice ?: return false
        if (!checkBluetoothConnectPermission(context)) return false

        fun deliver(bytes: ByteArray): Boolean =
            bluetoothDevice == device && bluetoothHidDevice == hidDevice &&
                checkBluetoothConnectPermission(context) && sendAndroidReport(hidDevice, device, KEYBOARD_REPORT_ID, bytes)

        try {
            for (character in text) {
                if (!deliver(virtualKeyboardLayout.getKeyboardKey(character))) return false
                delay(DELAY_BETWEEN_KEY_PRESSES_IN_MILLIS)
                if (!deliver(REMOTE_INPUT_NONE)) return false
                delay(DELAY_BETWEEN_KEY_PRESSES_IN_MILLIS)
            }
            if (shouldSendEnter) {
                if (!deliver(RemoteButtonProperties.KeyboardEnterButton.input)) return false
                delay(DELAY_BETWEEN_KEY_PRESSES_IN_MILLIS)
            }
            return true
        } finally {
            deliver(REMOTE_INPUT_NONE)
        }
    }
}
