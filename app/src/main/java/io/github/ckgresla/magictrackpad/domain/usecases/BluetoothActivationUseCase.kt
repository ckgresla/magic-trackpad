package io.github.ckgresla.magictrackpad.domain.usecases

import io.github.ckgresla.magictrackpad.domain.repositories.DataStoreRepository
import kotlinx.coroutines.flow.Flow

class BluetoothActivationUseCase(
    private val dataStoreRepository: DataStoreRepository
) {
    fun hideBluetoothActivationButton(): Flow<Boolean> = dataStoreRepository.hideBluetoothActivationButton()
}