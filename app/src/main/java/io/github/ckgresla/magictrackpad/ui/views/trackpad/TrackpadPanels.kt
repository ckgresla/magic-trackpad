package io.github.ckgresla.magictrackpad.ui.views.trackpad

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.ckgresla.magictrackpad.domain.trackpad.Gesture

@Composable
internal fun TrackpadControls(
    deviceName: String,
    onDismiss: () -> Unit,
    onShortcut: (MacCommand) -> Unit,
    onConsumerAction: (Int) -> Unit,
    openLegacyRemote: () -> Unit
) {
    TrackpadPanel("Controls", onDismiss) {
        if (deviceName.isNotBlank()) {
            Text(deviceName, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Section("Display and sound")
        ControlPair("Brightness down", "Brightness up", { onConsumerAction(0x70) }, { onConsumerAction(0x6F) })
        ControlPair("Volume down", "Volume up", { onConsumerAction(0xEA) }, { onConsumerAction(0xE9) })
        ControlPair("Mute", "Play / pause", { onConsumerAction(0xE2) }, { onConsumerAction(0xCD) })
        ControlPair("Previous track", "Next track", { onConsumerAction(0xB6) }, { onConsumerAction(0xB5) })
        HorizontalDivider(Modifier.padding(vertical = 8.dp))
        Section("Mac shortcuts")
        ShortcutPair(MacCommand.COPY, MacCommand.PASTE, onShortcut)
        ShortcutPair(MacCommand.UNDO, MacCommand.REDO, onShortcut)
        ShortcutPair(MacCommand.APP_SWITCH, MacCommand.MISSION_CONTROL, onShortcut)
        ShortcutPair(MacCommand.APP_EXPOSE, MacCommand.SHOW_DESKTOP, onShortcut)
        ShortcutPair(MacCommand.PREVIOUS_DESKTOP, MacCommand.NEXT_DESKTOP, onShortcut)
        Text(
            "Shortcuts follow your Mac’s keyboard settings. Brightness depends on the display.",
            modifier = Modifier.padding(vertical = 8.dp),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedButton(onClick = openLegacyRemote) { Text("Open full remote") }
    }
}

@Composable
internal fun TrackpadSettings(
    options: TrackpadOptions,
    onOptions: (TrackpadOptions) -> Unit,
    onDismiss: () -> Unit,
    onOpenAppSettings: () -> Unit
) {
    TrackpadPanel("Trackpad settings", onDismiss) {
        Toggle("Haptic feedback", options.haptics) { onOptions(options.copy(haptics = it)) }
        Toggle("Dim trackpad", options.dim) { onOptions(options.copy(dim = it)) }
        Toggle("Phone-side pointer acceleration", options.acceleration) { onOptions(options.copy(acceleration = it)) }
        Toggle("Two-finger double-click", options.twoFingerDoubleClick, "Use two fingers for double-click instead of secondary click") {
            onOptions(options.copy(twoFingerDoubleClick = it))
        }
        Toggle("Two-finger hold for Look Up", options.twoFingerLookUp, "Sends the macOS Look Up shortcut") {
            onOptions(options.copy(twoFingerLookUp = it))
        }
        Toggle("Three-finger drag", options.threeFingerDrag) { onOptions(options.copy(threeFingerDrag = it)) }
        Toggle("Two-finger browser navigation", options.browserNavigation, "Uses browser back and forward shortcuts") {
            onOptions(options.copy(browserNavigation = it))
        }
        Toggle("App zoom and rotation shortcuts", options.appZoom, "Pinch steps zoom, double tap resets zoom, and rotation targets Preview") {
            onOptions(options.copy(appZoom = it))
        }
        HorizontalDivider(Modifier.padding(vertical = 8.dp))
        Section("Gesture shortcuts")
        val gestures = listOf(
            Gesture.THREE_TAP to "Three-finger tap",
            Gesture.THREE_LEFT to "Three-finger swipe left",
            Gesture.THREE_RIGHT to "Three-finger swipe right",
            Gesture.THREE_UP to "Three-finger swipe up",
            Gesture.THREE_DOWN to "Three-finger swipe down",
            Gesture.FOUR_TAP to "Four-finger tap",
            Gesture.FOUR_LEFT to "Four-finger swipe left",
            Gesture.FOUR_RIGHT to "Four-finger swipe right",
            Gesture.FOUR_UP to "Four-finger swipe up",
            Gesture.FOUR_DOWN to "Four-finger swipe down"
        )
        for ((gesture, label) in gestures) {
            if (options.threeFingerDrag && gesture in Gesture.THREE_LEFT..Gesture.THREE_DOWN) continue
            GestureSetting(label, options.shortcut(gesture)) { command ->
                onOptions(options.copy(shortcuts = options.shortcuts + (gesture to command)))
            }
        }
        HorizontalDivider(Modifier.padding(vertical = 8.dp))
        OutlinedButton(onClick = onOpenAppSettings) { Text("Appearance, speed and scrolling") }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TrackpadPanel(title: String, onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(title, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(bottom = 8.dp))
            content()
        }
    }
}

@Composable
private fun Section(label: String) {
    Text(label, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(vertical = 4.dp))
}

@Composable
private fun ControlPair(left: String, right: String, onLeft: () -> Unit, onRight: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = onLeft, modifier = Modifier.weight(1f)) { Text(left) }
        OutlinedButton(onClick = onRight, modifier = Modifier.weight(1f)) { Text(right) }
    }
}

@Composable
private fun ShortcutPair(left: MacCommand, right: MacCommand, onShortcut: (MacCommand) -> Unit) {
    ControlPair(left.title, right.title, { onShortcut(left) }, { onShortcut(right) })
}

@Composable
private fun Toggle(label: String, checked: Boolean, description: String? = null, onChange: (Boolean) -> Unit) {
    ListItem(
        headlineContent = { Text(label) },
        supportingContent = description?.let { { Text(it) } },
        trailingContent = { Switch(checked = checked, onCheckedChange = onChange) },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = Modifier.clickable { onChange(!checked) }
    )
}

@Composable
private fun GestureSetting(label: String, selected: MacCommand, onSelected: (MacCommand) -> Unit) {
    var open by remember { mutableStateOf(false) }
    ListItem(
        headlineContent = { Text(label) },
        supportingContent = { Text(selected.title) },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = Modifier.clickable { open = true }
    )
    DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
        MacCommand.entries.forEach { command ->
            DropdownMenuItem(
                text = { Text(command.title) },
                onClick = {
                    onSelected(command)
                    open = false
                }
            )
        }
    }
}
