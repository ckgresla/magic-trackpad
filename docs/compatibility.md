# Gesture compatibility

The phone recognizes the gestures. macOS receives ordinary pointer movement, buttons, wheel ticks, keyboard chords or consumer-control reports. Host support and settings determine what the Mac does with each report.

| Input | Mac output | Settings and limits |
| --- | --- | --- |
| One-finger motion | Relative mouse | Speed adjustment and optional phone-side acceleration. macOS applies its own mouse tracking settings. |
| One-finger tap or double tap | One click or a pair of clicks | macOS decides whether the pair qualifies as a double-click. |
| Hold and move, or tap then touch and move | Left-button drag | Releases on lift, cancellation or disconnect. |
| Two-finger tap | Secondary mouse button or double-click | Secondary click is the default. Enabling app zoom adds a short interval to distinguish a two-finger double tap. |
| Two-finger hold | Look Up shortcut | Optional. Sends Control + Command + D; depends on the focused Mac app. |
| Two-finger slide | Vertical wheel or horizontal AC Pan | Whole wheel ticks with fractional motion accumulation. Reverse direction in mouse settings. |
| Two-finger horizontal swipe | Browser navigation shortcut | On by default. Swipe right for Back or left for Forward. Turn it off to use the gesture for horizontal scrolling. |
| Pinch, rotate, two-finger double tap | App zoom step, Preview rotation chord, or reset zoom | Optional. Results depend on the active app. |
| Three-finger drag | Left-button drag | On by default. Turn it off to assign three-finger swipes. |
| Three- or four-finger tap or swipe | Configured Mac keyboard chord | Off by default. Choose actions such as Mission Control, App Exposé, Look Up, desktop switching, Show Desktop or Applications. Set matching keyboard shortcuts in macOS. |
| Text and commands | Standard keyboard reports | The full keyboard supports modifiers. Dictation uses the phone's configured keyboard. |
| One-finger scroll | Vertical wheel and horizontal pan | Tap Scroll next to Swipe arrows. Both scroll modes use the same speed and **Reverse scroll direction** setting. |
| Dock arrows and click buttons | Arrow keys and left and right mouse clicks | Tap the movement icon to open them. Swipe arrows hides the arrow buttons and sends the opposite arrow key from one-finger swipes. |
| Full remote | Dedicated remote control surface | Open it from the inline remote. The highlighted dock icon returns to the trackpad. |
| Brightness, volume and media | Consumer HID usages | Results depend on the Mac, monitor and media app. |

Continuous native zoom and rotation, trackpad scrolling phases and momentum, and interactive macOS gesture animations remain research items. Standard HID mouse reports have no host cursor-visibility control.
