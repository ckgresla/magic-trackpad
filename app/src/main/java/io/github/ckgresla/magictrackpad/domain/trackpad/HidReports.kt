package io.github.ckgresla.magictrackpad.domain.trackpad

internal object HidReports {
    // Report identifiers are supplied separately to BluetoothHidDevice.
    fun mouse(buttons: Int = 0, x: Int = 0, y: Int = 0, wheel: Int = 0, pan: Int = 0) =
        byteArrayOf(
            (buttons and 0x07).toByte(),
            axis(x), axis(y), axis(wheel), axis(pan)
        )

    fun keyboard(modifiers: Int = 0, usage: Int = 0) =
        byteArrayOf(modifiers.toByte(), 0, usage.toByte(), 0, 0, 0, 0, 0)

    fun normalizeKeyboard(bytes: ByteArray): ByteArray =
        if (bytes.size == 2) keyboard(bytes[0].toInt(), bytes[1].toInt()) else bytes

    fun consumer(usage: Int = 0): ByteArray {
        require(usage in 0..0x03ff)
        return byteArrayOf(usage.toByte(), (usage shr 8).toByte())
    }

    private fun axis(value: Int) = value.coerceIn(-127, 127).toByte()
}
