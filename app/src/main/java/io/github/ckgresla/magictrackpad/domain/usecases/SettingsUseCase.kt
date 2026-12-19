package io.github.ckgresla.magictrackpad.domain.usecases

import io.github.ckgresla.magictrackpad.domain.entities.RemoteNavigationEntity
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.PhysicalVolumeButtonAction
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.KeyboardLanguage
import io.github.ckgresla.magictrackpad.domain.entities.settings.AppearanceSettings
import io.github.ckgresla.magictrackpad.domain.entities.settings.RemoteSettings
import io.github.ckgresla.magictrackpad.domain.entities.settings.ThemeEntity
import io.github.ckgresla.magictrackpad.domain.repositories.DataStoreRepository
import kotlinx.coroutines.flow.Flow

class SettingsUseCase(private val dataStoreRepository: DataStoreRepository) {

    // ---- Appearance ----

    val appearanceSettingsFlow: Flow<AppearanceSettings>
        get() = dataStoreRepository.appearanceSettingsFlow

    suspend fun saveTheme(themeEntity: ThemeEntity) {
        dataStoreRepository.saveTheme(themeEntity)
    }

    suspend fun saveUseDynamicColors(useDynamicColors: Boolean) {
        dataStoreRepository.saveUseDynamicColors(useDynamicColors)
    }

    suspend fun saveUseBlackColorForDarkTheme(useBlackColorForDarkTheme: Boolean) {
        dataStoreRepository.saveUseBlackColorForDarkTheme(useBlackColorForDarkTheme)
    }

    suspend fun saveUseFullScreen(useFullScreen: Boolean) {
        dataStoreRepository.saveUseFullScreen(useFullScreen)
    }

    // ---- Remote ----

    val remoteSettingsFlow: Flow<RemoteSettings>
        get() = dataStoreRepository.remoteSettingsFlow

    suspend fun saveMouseSpeed(mouseSpeed: Float) {
        dataStoreRepository.saveMouseSpeed(mouseSpeed)
    }

    suspend fun saveMouseScrollSpeed(scrollSpeed: Float) {
        dataStoreRepository.saveMouseScrollSpeed(scrollSpeed)
    }

    suspend fun saveInvertMouseScrollingDirection(invertScrollingDirection: Boolean) {
        dataStoreRepository.saveInvertMouseScrollingDirection(invertScrollingDirection)
    }

    suspend fun saveUseGyroscope(useGyroscope: Boolean) {
        dataStoreRepository.saveUseGyroscope(useGyroscope)
    }

    suspend fun saveKeyboardLanguage(language: KeyboardLanguage) {
        dataStoreRepository.saveKeyboardLanguage(language)
    }

    suspend fun saveMustClearInputField(mustClearInputField: Boolean) {
        dataStoreRepository.saveMustClearInputField(mustClearInputField)
    }

    suspend fun saveUseAdvancedKeyboard(useAdvancedKeyboard: Boolean) {
        dataStoreRepository.saveUseAdvancedKeyboard(useAdvancedKeyboard)
    }

    suspend fun saveUseAdvancedKeyboardIntegrated(useAdvancedKeyboardIntegrated: Boolean) {
        dataStoreRepository.saveUseAdvancedKeyboardIntegrated(useAdvancedKeyboardIntegrated)
    }

    suspend fun saveUseMinimalistRemote(useMinimalistRemote: Boolean) {
        dataStoreRepository.saveUseMinimalistRemote(useMinimalistRemote)
    }

    suspend fun saveRemoteNavigation(remoteNavigationEntity: RemoteNavigationEntity) {
        dataStoreRepository.saveRemoteNavigation(remoteNavigationEntity)
    }

    suspend fun saveUseEnterForSelection(useEnterForSelection: Boolean) {
        dataStoreRepository.saveUseEnterForSelection(useEnterForSelection)
    }

    suspend fun saveUseMouseNavigationByDefault(useMouseNavigationByDefault: Boolean) {
        dataStoreRepository.saveUseMouseNavigationByDefault(useMouseNavigationByDefault)
    }

    suspend fun savePhysicalVolumeUpButtonAction(physicalVolumeButtonAction: PhysicalVolumeButtonAction) {
        dataStoreRepository.savePhysicalVolumeUpButtonAction(physicalVolumeButtonAction)
    }

    suspend fun savePhysicalVolumeDownButtonAction(physicalVolumeButtonAction: PhysicalVolumeButtonAction) {
        dataStoreRepository.savePhysicalVolumeDownButtonAction(physicalVolumeButtonAction)
    }

    // ---- Others ----

    fun showRemoteButtonsInNotification(): Flow<Boolean> = dataStoreRepository.showRemoteButtonsInNotification()
    suspend fun saveShowRemoteButtonsInNotification(show: Boolean) {
        dataStoreRepository.saveShowRemoteButtonsInNotification(show)
    }

    fun hideBluetoothActivationButton(): Flow<Boolean> = dataStoreRepository.hideBluetoothActivationButton()
    suspend fun saveHideBluetoothActivationButton(hide: Boolean) {
        dataStoreRepository.saveHideBluetoothActivationButton(hide)
    }
}