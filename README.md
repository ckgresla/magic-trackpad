# Magic Trackpad

An independent Android project for controlling a Mac over Bluetooth.

Magic Trackpad turns a compatible Android phone into a Bluetooth mouse, keyboard and media remote for a Mac. The touch surface fills the display. The bottom dock shows connection status and opens movement keys, remote controls and trackpad settings. The arrow keys and left and right click buttons sit above the dock while the rest of the touch surface stays active. The swipe switch hides the arrow buttons and turns a one-finger swipe into the opposite arrow key until you turn the switch off. The Scroll button beside it pans with one finger and keeps the arrow buttons visible. Tap the active mode again to return to pointer movement.

Magic Trackpad uses Android's Bluetooth Classic HID Device profile. The main app needs Android 9 or newer, device firmware that supports that profile and a host that accepts standard Bluetooth HID. It operates locally without a Mac app, an account or an internet connection. Support for individual Bluetooth stacks and macOS releases varies.

## Install and connect

1. Download the signed APK from [Releases](https://github.com/ckgresla/magic-trackpad/releases). Open it on Android and grant the installer permission to install the APK if Android asks. For a USB installation, enable USB debugging, authorize the Mac and run `adb install -r Magic-Trackpad.apk`.
2. Open Magic Trackpad and allow Nearby devices. If you used Bluetooth Remote or Galaxy Trackpad for testing, stop its Bluetooth session before opening this app. Android allows one HID Device registration at a time.
3. Tap **Connect** in the bottom dock. On the Galaxy, open the device menu and select **Pair from another device**. Make the Galaxy discoverable when prompted. On the Mac, open **System Settings → Bluetooth** and connect to the Galaxy. Confirm the pairing on both devices.
4. Return to the Galaxy app and select the paired Mac if the trackpad has yet to open. If the Mac previously cached the upstream HID descriptor, forget the Galaxy in macOS Bluetooth settings and pair it again to load the new descriptor.
5. Move a finger to point, tap to click and slide two fingers to scroll. Swipe right with two fingers to go back or left to go forward in a browser. Turn off **Swipe between pages** in **Trackpad settings** to scroll horizontally instead. In the same settings, you can change the two-finger tap to double-click or enable a two-finger hold for Look Up. Use the connection dot to see the active host or disconnect. The remote opens inline and includes the keyboard. Tap the larger remote icon beside the keyboard to open the full remote under the same dock. Tap the highlighted remote icon in the dock to return to the trackpad. Swipe from the screen edge to reveal Android's system navigation and return to Home.

The keyboard panel can send text composed with the phone's normal keyboard. To dictate, use that keyboard's microphone and then send the result. Dictation availability, processing and offline support depend on the installed keyboard. Select a matching keyboard layout in the app and on the Mac. The full remote remains available under **Controls**.

## Build

Use JDK 21, Android SDK Platform 36 and Build Tools 36.0.0. Set `ANDROID_HOME` to the SDK directory or let Android Studio create `local.properties` with `sdk.dir`.

```sh
sdkmanager 'platforms;android-36' 'build-tools;36.0.0'
./gradlew :app:testDefaultDebugUnitTest :app:assembleDefaultDebug
adb install -r app/build/outputs/apk/default/debug/app-default-debug.apk
```

A distribution build uses Gradle's release variant. Configure `ANDROID_KEY_STORE_FILE`, `ANDROID_KEY_STORE_PASSWORD`, `ANDROID_KEY_ALIAS` and `ANDROID_KEY_PASSWORD` in the build environment, then run `./gradlew :app:assembleDefaultRelease`. Keep the same signing key for upgrades. The debug APK uses a separate Android package and Gradle's debug key.

- [Gesture compatibility](docs/compatibility.md)
- [Architecture](docs/architecture.md)
- [Native multitouch and hardware testing](docs/multitouch.md)

## License

GPL-3.0. This GitHub fork integrates [jqssun/android-bt-remote](https://github.com/jqssun/android-bt-remote) at `035a3af` and its three patches over [Atharok/BtRemote](https://gitlab.com/Atharok/BtRemote) at `56ea84e6b8f16e45c6467768b72e1bcd8f322f72`. The upstream authors and translator credits remain in the app. The bundled Inter font by Rasmus Andersson and contributors is distributed under the [SIL Open Font License](app/src/main/assets/licenses/inter.txt).
