package io.github.ckgresla.magictrackpad.common.utils

import android.os.Build
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.KeyboardLanguage
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.advancedKeyboard.AdvancedKeyboardLayout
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
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.virtualKeyboard.VirtualKeyboardLayout
import org.koin.mp.KoinPlatform.getKoin

fun isDynamicColorsAvailable(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

fun getKeyboardLayout(language: KeyboardLanguage): VirtualKeyboardLayout {
    return when(language) {
        KeyboardLanguage.ENGLISH_US -> getKoin().get<EnglishUSVirtualKeyboardLayout>()
        KeyboardLanguage.ENGLISH_UK -> getKoin().get<EnglishUKVirtualKeyboardLayout>()
        KeyboardLanguage.SPANISH -> getKoin().get<SpanishVirtualKeyboardLayout>()
        KeyboardLanguage.FRENCH -> getKoin().get<FrenchVirtualKeyboardLayout>()
        KeyboardLanguage.GERMAN -> getKoin().get<GermanVirtualKeyboardLayout>()
        KeyboardLanguage.RUSSIAN -> getKoin().get<RussianVirtualKeyboardLayout>()
        KeyboardLanguage.CZECH -> getKoin().get<CzechVirtualKeyboardLayout>()
        KeyboardLanguage.POLISH -> getKoin().get<PolishVirtualKeyboardLayout>()
        KeyboardLanguage.PORTUGUESE -> getKoin().get<PortugueseVirtualKeyboardLayout>()
        KeyboardLanguage.BRAZILIAN -> getKoin().get<PortugueseBRVirtualKeyboardLayout>()
        KeyboardLanguage.GREEK -> getKoin().get<GreekVirtualKeyboardLayout>()
        KeyboardLanguage.TURKISH -> getKoin().get<TurkishVirtualKeyboardLayout>()
        KeyboardLanguage.HEBREW -> getKoin().get<HebrewVirtualKeyboardLayout>()
        KeyboardLanguage.BULGARIAN -> getKoin().get<BulgarianVirtualKeyboardLayout>()
        KeyboardLanguage.UKRAINIAN -> getKoin().get<UkrainianVirtualKeyboardLayout>()
        KeyboardLanguage.PERSIAN -> getKoin().get<PersianVirtualKeyboardLayout>()
        KeyboardLanguage.ARABIC -> getKoin().get<ArabicVirtualKeyboardLayout>()
    }
}

fun getAdvancedKeyboardLayout(language: KeyboardLanguage): AdvancedKeyboardLayout {
    return when(language) {
        KeyboardLanguage.ENGLISH_US -> getKoin().get<EnglishUSAdvancedKeyboardLayout>()
        KeyboardLanguage.ENGLISH_UK -> getKoin().get<EnglishUKAdvancedKeyboardLayout>()
        KeyboardLanguage.SPANISH -> getKoin().get<SpanishAdvancedKeyboardLayout>()
        KeyboardLanguage.FRENCH -> getKoin().get<FrenchAdvancedKeyboardLayout>()
        KeyboardLanguage.GERMAN -> getKoin().get<GermanAdvancedKeyboardLayout>()
        KeyboardLanguage.RUSSIAN -> getKoin().get<RussianAdvancedKeyboardLayout>()
        KeyboardLanguage.CZECH -> getKoin().get<CzechAdvancedKeyboardLayout>()
        KeyboardLanguage.POLISH -> getKoin().get<PolishAdvancedKeyboardLayout>()
        KeyboardLanguage.PORTUGUESE -> getKoin().get<PortugueseAdvancedKeyboardLayout>()
        KeyboardLanguage.BRAZILIAN -> getKoin().get<PortugueseBRAdvancedKeyboardLayout>()
        KeyboardLanguage.GREEK -> getKoin().get<GreekAdvancedKeyboardLayout>()
        KeyboardLanguage.TURKISH -> getKoin().get<TurkishAdvancedKeyboardLayout>()
        KeyboardLanguage.HEBREW -> getKoin().get<HebrewAdvancedKeyboardLayout>()
        KeyboardLanguage.BULGARIAN -> getKoin().get<BulgarianAdvancedKeyboardLayout>()
        KeyboardLanguage.UKRAINIAN -> getKoin().get<UkrainianAdvancedKeyboardLayout>()
        KeyboardLanguage.PERSIAN -> getKoin().get<PersianAdvancedKeyboardLayout>()
        KeyboardLanguage.ARABIC -> getKoin().get<ArabicAdvancedKeyboardLayout>()
    }
}

fun isMacAddress(macAddress: String): Boolean {
    val regex = "^([0-9A-Fa-f]{2}:){5}[0-9A-Fa-f]{2}$".toRegex()
    return macAddress.matches(regex)
}