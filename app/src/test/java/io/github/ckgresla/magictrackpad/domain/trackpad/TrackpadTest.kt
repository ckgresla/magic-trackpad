package io.github.ckgresla.magictrackpad.domain.trackpad

import io.github.ckgresla.magictrackpad.common.utils.KEYBOARD_REPORT_ID
import io.github.ckgresla.magictrackpad.common.utils.MOUSE_REPORT_ID
import io.github.ckgresla.magictrackpad.common.utils.REMOTE_REPORT_ID
import io.github.ckgresla.magictrackpad.common.utils.bluetoothHidDescriptor
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import io.github.ckgresla.magictrackpad.ui.views.trackpad.MacCommand
import io.github.ckgresla.magictrackpad.ui.views.trackpad.TrackpadOptions

class TrackpadTest {
    private class RecordingOutput : TrackpadOutput {
        val buttons = mutableListOf<Int>()
        val moves = mutableListOf<Pair<Float, Float>>()
        val wheels = mutableListOf<Pair<Float, Float>>()
        val gestures = mutableListOf<Gesture>()

        override fun move(x: Float, y: Float, elapsedMillis: Long) { moves += x to y }
        override fun scroll(x: Float, y: Float) { wheels += x to y }
        override fun buttons(value: Int) { buttons += value }
        override fun gesture(value: Gesture) { gestures += value }
    }

    @Test
    fun serializersUseSignedAxesAndLittleEndianConsumerUsage() {
        assertArrayEquals(byteArrayOf(3, -127, 127, -1, 2), HidReports.mouse(11, -400, 600, -1, 2))
        val keyboard = byteArrayOf(0x08, 0, 0x2B, 0, 0, 0, 0, 0)
        assertArrayEquals(keyboard, HidReports.keyboard(0x08, 0x2B))
        assertArrayEquals(keyboard, HidReports.normalizeKeyboard(byteArrayOf(0x08, 0x2B)))
        assertArrayEquals(byteArrayOf(0xBC.toByte(), 0x03), HidReports.consumer(0x03BC))
    }

    @Test
    fun descriptorInputLengthsMatchSerializedReports() {
        assertArrayEquals(byteArrayOf(0x05, 0x01, 0x09, 0x02), bluetoothHidDescriptor.copyOfRange(0, 4))
        val sizes = mutableMapOf<Int, Int>()
        var index = 0
        var id = 0
        var size = 0
        var count = 0
        while (index < bluetoothHidDescriptor.size) {
            val prefix = bluetoothHidDescriptor[index++].toInt() and 0xff
            val length = if (prefix and 3 == 3) 4 else prefix and 3
            val value = if (length > 0) bluetoothHidDescriptor[index].toInt() and 0xff else 0
            when (prefix and 0xfc) {
                0x74 -> size = value
                0x84 -> id = value
                0x94 -> count = value
                0x80 -> sizes[id] = (sizes[id] ?: 0) + size * count
            }
            index += length
        }
        assertEquals(HidReports.mouse().size * 8, sizes[MOUSE_REPORT_ID])
        assertEquals(HidReports.keyboard().size * 8, sizes[KEYBOARD_REPORT_ID])
        assertEquals(HidReports.consumer().size * 8, sizes[REMOTE_REPORT_ID])
    }

    @Test
    fun singleAndDoubleTapEmitIndividualClickPairs() {
        val output = RecordingOutput()
        val engine = TrackpadGestures(output, true, false, false)
        engine.update(0, touches(0f))
        engine.update(65, emptyList())
        engine.update(155, touches(0f))
        engine.update(205, emptyList())
        assertEquals(listOf(1, 0, 1, 0), output.buttons)
    }

    @Test
    fun staggeredTwoFingerTapProducesOnlySecondaryClick() {
        val output = RecordingOutput()
        val engine = TrackpadGestures(output, true, false, false)
        engine.update(0, touches(0f, 40f))
        engine.update(35, listOf(Touch(1, 40f, 0f)))
        engine.update(65, emptyList())
        assertEquals(listOf(2, 0), output.buttons)
        assertTrue(output.moves.isEmpty())
    }

    @Test
    fun twoFingerDoubleClickOptionRoutesTapToTheClickSequencer() {
        val output = RecordingOutput()
        val engine = TrackpadGestures(output, true, false, false, twoFingerDoubleClick = true)
        engine.update(0, touches(0f, 40f))
        engine.update(100, emptyList())
        assertEquals(listOf(Gesture.TWO_TAP), output.gestures)
        assertTrue(output.buttons.isEmpty())
    }

    @Test
    fun twoFingerHoldEmitsAnActionWithoutASecondaryClickOnRelease() {
        val output = RecordingOutput()
        val engine = TrackpadGestures(output, true, false, false)
        engine.update(0, touches(0f, 40f))
        engine.holdTwoFingers()
        engine.update(600, emptyList())
        assertEquals(listOf(Gesture.TWO_HOLD), output.gestures)
        assertTrue(output.buttons.isEmpty())
    }

    @Test
    fun cancelReleasesTapAndDragAndResetsPreviousTap() {
        val output = RecordingOutput()
        val engine = TrackpadGestures(output, true, false, false)
        engine.update(0, touches(0f))
        engine.update(50, emptyList())
        engine.update(100, touches(0f))
        engine.update(120, touches(12f))
        engine.cancel()
        engine.update(140, touches(0f))
        engine.update(160, touches(15f))
        assertEquals(listOf(1, 0, 1, 0), output.buttons)
        assertEquals(listOf(12f to 0f, 15f to 0f), output.moves)
    }

    @Test
    fun scrollTracksIdsDespiteReorderedContactList() {
        val output = RecordingOutput()
        val engine = TrackpadGestures(output, true, false, false)
        engine.update(0, touches(0f, 50f))
        engine.update(16, listOf(Touch(1, 60f, 9f), Touch(0, 10f, 9f)))
        engine.update(30, listOf(Touch(0, 16f, 12f), Touch(1, 66f, 12f)))
        engine.update(80, emptyList())
        assertEquals(listOf(10f to 9f, 6f to 3f), output.wheels)
        assertTrue(output.buttons.isEmpty())
    }

    @Test
    fun twoFingerHorizontalSwipesPageInTheirDirectionAndLeaveVerticalScrollingAvailable() {
        val output = RecordingOutput()
        val engine = TrackpadGestures(output, true, true, false)
        engine.update(0, touches(0f, 50f))
        engine.update(25, touches(15f, 65f))
        engine.update(45, touches(40f, 90f))
        engine.update(60, touches(54f, 104f))
        engine.update(70, emptyList())
        engine.update(150, touches(0f, 50f))
        engine.update(180, touches(-40f, 10f))
        engine.update(190, emptyList())
        engine.update(250, touches(0f, 50f))
        engine.update(270, listOf(Touch(0, 1f, 18f), Touch(1, 51f, 18f)))
        assertEquals(listOf(Gesture.TWO_RIGHT, Gesture.TWO_LEFT), output.gestures)
        assertEquals(listOf(1f to 18f), output.wheels)

        val options = TrackpadOptions()
        assertEquals(MacCommand.BACK, options.shortcut(Gesture.TWO_RIGHT))
        assertEquals(MacCommand.FORWARD, options.shortcut(Gesture.TWO_LEFT))
        assertEquals(MacCommand.NONE, options.copy(browserNavigation = false).shortcut(Gesture.TWO_LEFT))
    }

    @Test
    fun swipeArrowsSendTheOppositeKeyOnceAndKeepTapToClick() {
        val output = RecordingOutput()
        val engine = TrackpadGestures(output, true, true, false, pointerMode = PointerMode.SWIPE_ARROWS)
        val start = Touch(2, 80f, 80f)
        val offsets = listOf(44f to 3f, -43f to -4f, 3f to 42f, -3f to -44f)
        for ((index, offset) in offsets.withIndex()) {
            val time = index * 200L
            val target = start.copy(x = start.x + offset.first, y = start.y + offset.second)
            engine.update(time, listOf(start))
            engine.update(time + 15, listOf(start.copy(x = start.x + 9f)))
            engine.update(time + 35, listOf(target))
            engine.update(time + 50, listOf(target.copy(x = target.x + 5f)))
            engine.update(time + 70, emptyList())
        }
        assertEquals(
            listOf(ArrowKey.LEFT, ArrowKey.RIGHT, ArrowKey.UP, ArrowKey.DOWN),
            output.gestures.map(Gesture::arrowKey)
        )
        assertTrue(output.moves.isEmpty())
        assertTrue(output.buttons.isEmpty())

        engine.update(900, listOf(start))
        engine.update(960, emptyList())
        assertEquals(listOf(1, 0), output.buttons)
    }

    @Test
    fun pinchAndFourFingerSwipeEachEmitOneAction() {
        val output = RecordingOutput()
        val engine = TrackpadGestures(output, true, false, false)
        engine.update(0, touches(0f, 40f))
        engine.update(50, touches(-14f, 54f))
        engine.update(70, touches(-20f, 60f))
        engine.update(95, emptyList())
        engine.update(200, touches(0f, 30f, 60f, 90f))
        engine.update(250, touches(-45f, -15f, 15f, 45f))
        engine.update(300, touches(-55f, -25f, 5f, 35f))
        engine.update(310, emptyList())
        assertEquals(listOf(Gesture.PINCH_OUT, Gesture.FOUR_LEFT), output.gestures)
        assertTrue(output.buttons.isEmpty())
    }

    @Test
    fun threeFingerDragReleasesOnFirstLiftWithoutClickingAgain() {
        val output = RecordingOutput()
        val engine = TrackpadGestures(output, true, false, false)
        engine.update(0, touches(0f, 40f, 80f))
        engine.update(40, touches(11f, 51f, 91f))
        engine.update(70, touches(15f, 55f))
        engine.update(90, emptyList())
        assertEquals(listOf(1, 0), output.buttons)
        assertEquals(listOf(11f to 0f), output.moves)
        assertTrue(output.gestures.isEmpty())
    }

    @Test
    fun pointerMotionKeepsDistanceBeforeTheTapThreshold() {
        val output = RecordingOutput()
        val engine = TrackpadGestures(output, true, true, false)
        engine.update(0, touches(0f))
        engine.update(10, touches(1f))
        engine.update(20, touches(3f))
        assertTrue(output.moves.isEmpty())
        engine.update(30, touches(5f))
        engine.update(40, touches(8f))
        engine.update(50, emptyList())
        assertEquals(listOf(5f to 0f, 3f to 0f), output.moves)
        assertTrue(output.buttons.isEmpty())
    }

    @Test
    fun pointerPixelsPerDpDoNotChangeScrollSensitivity() {
        val reports = mutableListOf<List<Int>>()
        val motion = TrackpadMotion(1f, 1f, true, false, pointerPixelsPerDp = 2.625f) { buttons, x, y, wheel, pan ->
            reports += listOf(buttons, x, y, wheel, pan)
        }
        motion.move(16f, -8f, 16)
        motion.scroll(13f, 26f)
        assertEquals(listOf(listOf(0, 42, -21, 0, 0), listOf(0, 0, 0, 2, -1)), reports)
    }

    @Test
    fun oneFingerScrollKeepsItsAxisAndPreservesTapAndBrowserGestures() {
        val output = RecordingOutput()
        val engine = TrackpadGestures(output, true, true, false, pointerMode = PointerMode.SCROLL)
        val start = Touch(2, 80f, 80f)
        engine.update(0, listOf(start))
        engine.update(10, listOf(start.copy(y = 82f)))
        engine.update(20, listOf(start.copy(x = 81f, y = 87f)))
        engine.update(35, listOf(start.copy(x = 84f, y = 93f)))
        engine.update(45, emptyList())
        engine.update(200, listOf(start))
        engine.update(220, listOf(start.copy(x = 88f, y = 81f)))
        engine.update(235, emptyList())
        engine.update(400, listOf(start))
        engine.update(420, listOf(start.copy(x = 87f, y = 87f)))
        engine.update(440, emptyList())
        engine.update(600, listOf(start))
        engine.update(660, emptyList())
        engine.update(800, touches(10f, 60f))
        engine.update(820, touches(50f, 100f))
        engine.update(850, emptyList())
        assertEquals(listOf(0f to 7f, 0f to 6f, 8f to 0f, 7f to 7f), output.wheels)
        assertEquals(listOf(1, 0), output.buttons)
        assertEquals(listOf(Gesture.TWO_RIGHT), output.gestures)
        assertTrue(output.moves.isEmpty())
    }

    @Test
    fun defaultWheelDirectionIsReversedOnBothAxesAndCanBeRestored() {
        val reports = mutableListOf<Pair<Int, Int>>()
        for (reverse in listOf(false, true)) {
            val motion = TrackpadMotion(1f, 1f, reverse, false) { _, _, _, wheel, pan ->
                reports += wheel to pan
            }
            motion.scroll(13f, 26f)
        }
        assertEquals(listOf(-2 to 1, 2 to -1), reports)
    }

    @Test
    fun fractionalMotionAccumulatesAndScrollPreservesBothAxes() {
        val reports = mutableListOf<List<Int>>()
        val motion = TrackpadMotion(1f, 1f, true, false) { button, x, y, wheel, pan ->
            reports += listOf(button, x, y, wheel, pan)
        }
        repeat(3) { motion.move(.4f, -.4f, 12) }
        motion.scroll(-15f, 15f)
        assertEquals(listOf(listOf(0, 1, -1, 0, 0), listOf(0, 0, 0, 1, 1)), reports)
    }

    private fun touches(vararg x: Float) = x.mapIndexed { id, position -> Touch(id.toLong(), position, 0f) }
}
