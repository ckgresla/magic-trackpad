# Architecture

The Android Gradle project lives at the root. The source imports the pinned upstream and its patches directly. This keeps review and builds in one checkout and avoids relying on the upstream patch script's Git state and platform-specific shell commands.

| Responsibility | Source |
| --- | --- |
| Touch collection and cancellation | `ui/views/trackpad/TrackpadSurface.kt` converts MotionEvent contacts to density-independent coordinates using their Android pointer IDs. |
| Gesture classification | `domain/trackpad/TrackpadGestures.kt` tracks contact count, drift, time and two-finger geometry. |
| Pointer and scrolling | `domain/trackpad/TrackpadMotion.kt` handles fractional motion, optional acceleration and vertical and horizontal scroll accumulation. |
| Report serialization | `domain/trackpad/HidReports.kt` encodes standard reports. The descriptor in `common/utils/Constants.kt` declares mouse, keyboard and consumer collections. |
| Bluetooth lifecycle | `data/bluetooth/BluetoothHidCore.kt` and the connected-device foreground service own the profile, single active host and report delivery. |
| Mac chords and preferences | `ui/views/trackpad/TrackpadOptions.kt` defines choices. The phone stores preferences locally. |
| Connected interface | `TrackpadScreen.kt` hosts the immersive pad, keyboard, controls and settings. The upstream remote remains accessible from Controls. |

The main and full-remote touchpads use the same touch and gesture code. Pointer movement uses physical-pixel scale while gesture thresholds and scrolling stay density-independent. The full remote's dedicated mouse-button holds are combined with buttons pressed by touch gestures.

Touch samples are processed on arrival and sent as relative reports. There is no input queue or network transport. The touch pad cancels its current gesture when it leaves the screen or loses the active Activity. The connection can stay active while the phone is in use elsewhere. The Android Bluetooth bond is the trust boundary for an incoming HID session. The app delivers reports to one active bonded host.

The mouse uses report ID 2 with five bytes for buttons, X, Y, wheel and pan. The keyboard uses ID 1 with the standard eight-byte layout. The upstream UI's two-byte key representation is expanded at the Bluetooth boundary. Consumer control uses ID 3 with one 16-bit usage. Android receives these IDs separately from the report payloads.

There is no app internet permission, microphone permission, telemetry, or stored gesture or keystroke history. The Android input method has its own privacy settings.
