package io.github.ckgresla.magictrackpad.presentation.viewmodel

import androidx.lifecycle.ViewModel
import io.github.ckgresla.magictrackpad.domain.usecases.BluetoothActivationUseCase
import kotlinx.coroutines.flow.Flow

class BluetoothActivationViewModel(
    private val useCase: BluetoothActivationUseCase
): ViewModel() {
    val hideBluetoothActivationButton: Flow<Boolean> get() = useCase.hideBluetoothActivationButton()
}