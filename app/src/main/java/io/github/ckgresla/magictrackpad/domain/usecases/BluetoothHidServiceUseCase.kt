package io.github.ckgresla.magictrackpad.domain.usecases

import io.github.ckgresla.magictrackpad.common.utils.REMOTE_REPORT_ID
import io.github.ckgresla.magictrackpad.domain.entities.DeviceHidConnectionState
import io.github.ckgresla.magictrackpad.domain.repositories.BluetoothRepository
import io.github.ckgresla.magictrackpad.domain.repositories.DataStoreRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class BluetoothHidServiceUseCase(
    private val bluetoothRepository: BluetoothRepository,
    private val dataStoreRepository: DataStoreRepository
) {

    fun startHidProfile() {
        val autoConnectDeviceAddress: String
        runBlocking {
            autoConnectDeviceAddress = dataStoreRepository.getAutoConnectDeviceAddressFlow().first()
        }
        bluetoothRepository.startHidProfile(autoConnectDeviceAddress)
    }

    fun stopHidProfile() {
        bluetoothRepository.stopHidProfile()
    }

    fun disconnectDevice(): Boolean {
        return bluetoothRepository.disconnectDevice()
    }

    fun getDeviceHidConnectionState(): StateFlow<DeviceHidConnectionState> {
        return bluetoothRepository.getDeviceHidConnectionState()
    }

    fun sendRemoteReport(bytes: ByteArray): Boolean {
        return bluetoothRepository.sendReport(REMOTE_REPORT_ID, bytes)
    }

    fun showRemoteButtonsInNotification(): Flow<Boolean> = dataStoreRepository.showRemoteButtonsInNotification()
}