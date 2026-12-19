package io.github.ckgresla.magictrackpad.presentation.viewmodel

import androidx.lifecycle.ViewModel
import io.github.ckgresla.magictrackpad.domain.entities.DeviceHidConnectionState
import io.github.ckgresla.magictrackpad.domain.entities.settings.AppearanceSettings
import io.github.ckgresla.magictrackpad.domain.usecases.AppScopeUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

class AppScopeViewModel(
    private val useCase: AppScopeUseCase
): ViewModel() {

    // ---- App Appearance ----

    val appearanceSettingsFlow: Flow<AppearanceSettings> = useCase.appearanceSettingsFlow

    // ---- Local Device Name ----

    val localDeviceName: String get() = useCase.getLocalDeviceName()

    // ---- Connection States ----

    val isBluetoothSupported: Boolean get() = useCase.isBluetoothSupported()

    val isBluetoothEnabled: Boolean get() = useCase.isBluetoothEnabled()

    val isBluetoothServiceRunning: StateFlow<Boolean> get() = useCase.isBluetoothServiceRunning()

    val isBluetoothHidProfileRegistered: StateFlow<Boolean> get() = useCase.isBluetoothHidProfileRegistered()

    val deviceHidConnectionState: StateFlow<DeviceHidConnectionState> get() = useCase.getDeviceHidConnectionState()
}