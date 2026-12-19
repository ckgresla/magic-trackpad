package io.github.ckgresla.magictrackpad.common.injections

import android.bluetooth.BluetoothHidDevice
import android.bluetooth.BluetoothHidDeviceAppSdpSettings
import android.bluetooth.BluetoothManager
import android.content.Context
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import io.github.ckgresla.magictrackpad.R
import io.github.ckgresla.magictrackpad.common.utils.bluetoothHidDescriptor
import io.github.ckgresla.magictrackpad.data.bluetooth.BluetoothHidCore
import io.github.ckgresla.magictrackpad.data.bluetooth.BluetoothLocalData
import io.github.ckgresla.magictrackpad.data.bluetooth.BluetoothScanner
import io.github.ckgresla.magictrackpad.data.bluetooth.BluetoothStatus
import io.github.ckgresla.magictrackpad.data.dataStore.SettingsDataStore
import io.github.ckgresla.magictrackpad.data.repositories.BluetoothRepositoryImpl
import io.github.ckgresla.magictrackpad.data.repositories.DataStoreRepositoryImpl
import io.github.ckgresla.magictrackpad.data.repositories.GyroscopeSensorRepositoryImpl
import io.github.ckgresla.magictrackpad.data.sensor.GyroscopeSensor
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.advancedKeyboard.ArabicAdvancedKeyboardLayout
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.advancedKeyboard.BulgarianAdvancedKeyboardLayout
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.advancedKeyboard.CzechAdvancedKeyboardLayout
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.advancedKeyboard.EnglishUKAdvancedKeyboardLayout
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.advancedKeyboard.EnglishUSAdvancedKeyboardLayout
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.advancedKeyboard.FrenchAdvancedKeyboardLayout
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.advancedKeyboard.GermanAdvancedKeyboardLayout
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.advancedKeyboard.GreekAdvancedKeyboardLayout
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.advancedKeyboard.HebrewAdvancedKeyboardLayout
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.advancedKeyboard.PersianAdvancedKeyboardLayout
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.advancedKeyboard.PolishAdvancedKeyboardLayout
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.advancedKeyboard.PortugueseAdvancedKeyboardLayout
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.advancedKeyboard.PortugueseBRAdvancedKeyboardLayout
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.advancedKeyboard.RussianAdvancedKeyboardLayout
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.advancedKeyboard.SpanishAdvancedKeyboardLayout
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.advancedKeyboard.TurkishAdvancedKeyboardLayout
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.advancedKeyboard.UkrainianAdvancedKeyboardLayout
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.virtualKeyboard.ArabicVirtualKeyboardLayout
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.virtualKeyboard.BulgarianVirtualKeyboardLayout
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.virtualKeyboard.CzechVirtualKeyboardLayout
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.virtualKeyboard.EnglishUKVirtualKeyboardLayout
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.virtualKeyboard.EnglishUSVirtualKeyboardLayout
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.virtualKeyboard.FrenchVirtualKeyboardLayout
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.virtualKeyboard.GermanVirtualKeyboardLayout
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.virtualKeyboard.GreekVirtualKeyboardLayout
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.virtualKeyboard.HebrewVirtualKeyboardLayout
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.virtualKeyboard.PersianVirtualKeyboardLayout
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.virtualKeyboard.PolishVirtualKeyboardLayout
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.virtualKeyboard.PortugueseBRVirtualKeyboardLayout
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.virtualKeyboard.PortugueseVirtualKeyboardLayout
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.virtualKeyboard.RussianVirtualKeyboardLayout
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.virtualKeyboard.SpanishVirtualKeyboardLayout
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.virtualKeyboard.TurkishVirtualKeyboardLayout
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.virtualKeyboard.UkrainianVirtualKeyboardLayout
import io.github.ckgresla.magictrackpad.domain.repositories.BluetoothRepository
import io.github.ckgresla.magictrackpad.domain.repositories.DataStoreRepository
import io.github.ckgresla.magictrackpad.domain.repositories.GyroscopeSensorRepository
import io.github.ckgresla.magictrackpad.domain.usecases.AppScopeUseCase
import io.github.ckgresla.magictrackpad.domain.usecases.BluetoothActivationUseCase
import io.github.ckgresla.magictrackpad.domain.usecases.BluetoothHidServiceUseCase
import io.github.ckgresla.magictrackpad.domain.usecases.DeviceDiscoveryUseCase
import io.github.ckgresla.magictrackpad.domain.usecases.DeviceSelectionUseCase
import io.github.ckgresla.magictrackpad.domain.usecases.GyroscopeSensorUseCase
import io.github.ckgresla.magictrackpad.domain.usecases.RemoteUseCase
import io.github.ckgresla.magictrackpad.domain.usecases.SettingsUseCase
import io.github.ckgresla.magictrackpad.presentation.viewmodel.AppScopeViewModel
import io.github.ckgresla.magictrackpad.presentation.viewmodel.BluetoothActivationViewModel
import io.github.ckgresla.magictrackpad.presentation.viewmodel.DeviceDiscoveryViewModel
import io.github.ckgresla.magictrackpad.presentation.viewmodel.DeviceSelectionViewModel
import io.github.ckgresla.magictrackpad.presentation.viewmodel.GyroscopeSensorViewModel
import io.github.ckgresla.magictrackpad.presentation.viewmodel.RemoteViewModel
import io.github.ckgresla.magictrackpad.presentation.viewmodel.SettingsViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import java.util.Locale

val appModules by lazy {
    listOf<Module>(androidModule, viewModelModule, useCaseModule, repositoryModule, dataModule)
}

private val androidModule: Module = module {
    single<SensorManager> {
        androidContext().getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }

    single<DisplayManager> {
        androidContext().getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
    }

    single<BluetoothManager> {
        androidContext().getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    }

    single<BluetoothHidDeviceAppSdpSettings> {
        BluetoothHidDeviceAppSdpSettings(
            androidContext().getString(R.string.app_name),
            "Bluetooth HID Device",
            "Atharok",
            BluetoothHidDevice.SUBCLASS2_UNCATEGORIZED,
            bluetoothHidDescriptor
        )
    }

    single { EnglishUSVirtualKeyboardLayout() }
    single { EnglishUKVirtualKeyboardLayout() }
    single { SpanishVirtualKeyboardLayout() }
    single { FrenchVirtualKeyboardLayout() }
    single { GermanVirtualKeyboardLayout() }
    single { RussianVirtualKeyboardLayout() }
    single { CzechVirtualKeyboardLayout() }
    single { PolishVirtualKeyboardLayout() }
    single { PortugueseVirtualKeyboardLayout() }
    single { PortugueseBRVirtualKeyboardLayout() }
    single { GreekVirtualKeyboardLayout() }
    single { TurkishVirtualKeyboardLayout() }
    single { HebrewVirtualKeyboardLayout() }
    single { BulgarianVirtualKeyboardLayout() }
    single { UkrainianVirtualKeyboardLayout() }
    single { PersianVirtualKeyboardLayout() }
    single { ArabicVirtualKeyboardLayout() }

    single { EnglishUSAdvancedKeyboardLayout(context = androidContext()) }
    single { EnglishUKAdvancedKeyboardLayout(context = androidContext()) }
    single { SpanishAdvancedKeyboardLayout(context = androidContext()) }
    single { FrenchAdvancedKeyboardLayout(context = androidContext()) }
    single { GermanAdvancedKeyboardLayout(context = androidContext()) }
    single { RussianAdvancedKeyboardLayout(context = androidContext()) }
    single { CzechAdvancedKeyboardLayout(context = androidContext()) }
    single { PolishAdvancedKeyboardLayout(context = androidContext()) }
    single { PortugueseAdvancedKeyboardLayout(context = androidContext()) }
    single { PortugueseBRAdvancedKeyboardLayout(context = androidContext()) }
    single { GreekAdvancedKeyboardLayout(context = androidContext()) }
    single { TurkishAdvancedKeyboardLayout(context = androidContext()) }
    single { HebrewAdvancedKeyboardLayout(context = androidContext()) }
    single { BulgarianAdvancedKeyboardLayout(context = androidContext()) }
    single { UkrainianAdvancedKeyboardLayout(context = androidContext()) }
    single { PersianAdvancedKeyboardLayout(context = androidContext()) }
    single { ArabicAdvancedKeyboardLayout(context = androidContext()) }

    factory<Locale> {
        androidContext().resources.configuration.locales[0]
    }
}

private val viewModelModule: Module = module {
    viewModel {
        AppScopeViewModel(
            useCase = get<AppScopeUseCase>()
        )
    }

    viewModel {
        GyroscopeSensorViewModel(
            useCase = get<GyroscopeSensorUseCase>()
        )
    }

    viewModel {
        SettingsViewModel(
            useCase = get<SettingsUseCase>()
        )
    }

    viewModel {
        BluetoothActivationViewModel(
            useCase = get<BluetoothActivationUseCase>()
        )
    }

    viewModel {
        DeviceSelectionViewModel(
            useCase = get<DeviceSelectionUseCase>()
        )
    }

    viewModel {
        DeviceDiscoveryViewModel(
            useCase = get<DeviceDiscoveryUseCase>()
        )
    }

    viewModel {
        RemoteViewModel(
            useCase = get<RemoteUseCase>()
        )
    }
}

private val useCaseModule: Module = module {
    single {
        AppScopeUseCase(
            bluetoothRepository = get<BluetoothRepository>(),
            dataStoreRepository = get<DataStoreRepository>()
        )
    }

    single {
        GyroscopeSensorUseCase(
            repository = get<GyroscopeSensorRepository>()
        )
    }

    single {
        BluetoothHidServiceUseCase(
            bluetoothRepository = get<BluetoothRepository>(),
            dataStoreRepository = get<DataStoreRepository>()
        )
    }

    single {
        SettingsUseCase(
            dataStoreRepository = get<DataStoreRepository>()
        )
    }

    single {
        BluetoothActivationUseCase(
            dataStoreRepository = get<DataStoreRepository>()
        )
    }

    single {
        DeviceSelectionUseCase(
            bluetoothRepository = get<BluetoothRepository>(),
            dataStoreRepository = get<DataStoreRepository>()
        )
    }

    single {
        DeviceDiscoveryUseCase(
            bluetoothRepository = get<BluetoothRepository>()
        )
    }

    single {
        RemoteUseCase(
            bluetoothRepository = get<BluetoothRepository>(),
            dataStoreRepository = get<DataStoreRepository>()
        )
    }
}

private val repositoryModule: Module = module {
    single<GyroscopeSensorRepository> {
        GyroscopeSensorRepositoryImpl(
            sensor = get<GyroscopeSensor>()
        )
    }

    single<BluetoothRepository> {
        BluetoothRepositoryImpl(
            bluetoothStatus = get<BluetoothStatus>(),
            bluetoothScanner = get<BluetoothScanner>(),
            bluetoothLocalData = get<BluetoothLocalData>(),
            bluetoothHidCore = get<BluetoothHidCore>()
        )
    }

    single<DataStoreRepository> {
        DataStoreRepositoryImpl(
            settingsDataStore = get<SettingsDataStore>()
        )
    }
}

private val dataModule: Module = module {
    single {
        GyroscopeSensor(
            sensorManager = get<SensorManager>(),
            displayManager = get<DisplayManager>()
        )
    }

    single {
        BluetoothStatus(
            adapter = get<BluetoothManager>().adapter
        )
    }

    single {
        BluetoothScanner(
            context = androidContext(),
            adapter = get<BluetoothManager>().adapter
        )
    }

    single {
        BluetoothLocalData(
            context = androidContext(),
            adapter = get<BluetoothManager>().adapter
        )
    }

    single {
        BluetoothHidCore(
            context = androidContext(),
            adapter = get<BluetoothManager>().adapter,
            hidSettings = get<BluetoothHidDeviceAppSdpSettings>()
        )
    }

    single {
        SettingsDataStore(
            context = androidContext()
        )
    }
}