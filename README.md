# CTS

CTS is a lightweight Android utility for launching Google's **Circle to Search** on any device running Android 9–16. Depending on your setup and permissions, it can trigger Circle to Search directly, replace your system assistant gesture, or use optional LSPosed hooks for additional trigger methods.

> **Note:** CTS only handles triggering Circle to Search. It cannot fix or influence problems that happen inside the Circle to Search interface after it opens.

---

## Features

- Launch Circle to Search on Android 9–16.
- Trigger from other apps, gestures, or automation tools by simply opening CTS.
- Replace the system assistant gesture (long-press Home/Power) without root — requires a one-time adb permission.
- Quick Settings tile for one-tap triggering.
- Xiaomi extras: long-press gesture handle and long-press Home button triggers (via LSPosed).
- Google device spoofing profile for devices where Circle to Search is disabled (via LSPosed).
- Configurable trigger delays, vibration feedback, async triggering, hidden/visible launcher icon, and language selection.

---

## Requirements

- Android 9 (API 28) or newer.
- Latest version of the [Google app](https://play.google.com/store/apps/details?id=com.google.android.googlequicksearchbox), with:
  - Auto-start enabled.
  - Battery/background restrictions disabled.
  - Set as the default assistant app (needed for the default `VIS` trigger path).
- Optional: [LSPosed](https://github.com/LSPosed/LSPosed) for the Xposed module features.
- Optional: adb access on a computer for granting `WRITE_SECURE_SETTINGS`.

---

## Getting Started

1. Install the latest Google app, allow it to auto-start, remove background restrictions, and set it as the default assistant app.
2. Install and open **CTS**.
   - On some devices, Circle to Search opens immediately without root.
   - If nothing happens, check Logcat for `Omni invocation failed: not enabled`. If you see it, Google has disabled Circle to Search for your device model. Try one of these with root:
     - Enable the CTS module in LSPosed, add **Google** to its scope, turn on **Device spoof for Google** in CTS settings, then force-stop Google.
     - Alternatively, change flag `45631784` for `com.google.android.apps.search.omnient.device` to `true` using [GMS-Flags](https://github.com/polodarb/GMS-Flags).
3. Pick how you want to trigger Circle to Search:
   - **Open CTS from another app or gesture tool** (e.g. Quick Ball, Xposed Edge, ShortX) — launching CTS is the trigger.
   - **Replace assistant gesture** — enable it in App Settings so long-pressing Home/Power opens Circle to Search. No root required, but a one-time adb grant is needed.
   - **Quick Settings tile** — add the CTS tile to your Quick Settings panel.
   - **Xiaomi devices** — enable long-press gesture handle or long-press Home button in Module Settings after activating the LSPosed module.
   - **Samsung devices (Android 13+)** — use Routines+ or Modes and Routines to launch CTS from a button action such as long-pressing Power.

---

## Settings

CTS settings can be opened in several ways:

- Long-press the CTS app icon and choose **Settings** (when the launcher icon is visible).
- From the LSPosed **Modules** page, open CTS and tap its settings icon.
- Long-press the Quick Settings tile.
- Open the system **App info** page for CTS and use the additional settings entry.

### App Settings

| Setting | Description |
| --- | --- |
| **Replace assistant gesture** | Redirects the system assistant gesture to CTS. Needs a one-time adb permission and a reboot-friendly setup; keep Google as the default assistant. |
| **Default trigger delay** | Delay applied when CTS is launched normally. |
| **Tile trigger delay** | Delay applied when triggered from the Quick Settings tile. |
| **Vibrate** | Vibrate when Circle to Search is triggered. |
| **Async trigger** | Trigger without blocking the app launch flow. |
| **Show app icon** | Shows or hides the CTS launcher icon. |
| **Language** | Choose the app language or follow the system language. |

To grant the one-time permission for **Replace assistant gesture**, connect the device with USB debugging enabled and run:

```bash
adb shell pm grant com.cts android.permission.WRITE_SECURE_SETTINGS
```

Then enable the switch in App Settings. Remember to turn it off before uninstalling CTS to restore your original assistant gesture.

### Module Settings (LSPosed)

Activate the CTS module in LSPosed and add the required apps to its scope.

| Setting | Scope | Notes |
| --- | --- | --- |
| **System trigger service** | System Framework | Choose the service used to invoke Circle to Search. Available options are shown based on your Android version. |
| — **VIS** | System Framework | Supports Android 9–16. Requires Google as the default assistant app. May flash the screen edge on some devices. Also the only service used when the module is not active. |
| — **CSHelper** | System Framework | Supports Android 14 QPR3 and newer. Does not require Google as the default assistant and avoids the edge flash. |
| — **CSService** | System Framework | Supports Android 15 and newer. Dedicated Circle to Search service with the same behavior as CSHelper. |
| **Trigger by long press gesture handle** | System Launcher / POCO Launcher | Xiaomi devices only. |
| **Trigger by long press home button** | System Framework | Xiaomi devices only. |
| **Device spoof for Google** | Google | Changes the manufacturer, brand, model, and device values Google reads. Useful when Circle to Search is restricted by device model. |

Device spoof values:

- **Manufacturer** → `ro.product.manufacturer`
- **Brand** → `ro.product.brand`
- **Model** → `ro.product.model`
- **Device** → `ro.product.device`

---

## Troubleshooting

### "Trigger failed!"

Google is probably not set as the default assistant app. Verify the default assistant setting and try again.

### Google Assistant opens instead of Circle to Search

Update the Google app to the latest version.

### Circle to Search only appears after manually opening Google

This is usually caused by aggressive background/tombstone restrictions. Whitelist Google in battery optimization settings (e.g. set it to "No restrictions"). Using **CSHelper** as the System trigger service in Module Settings also avoids this issue.

### App icon is missing

The launcher icon is hidden by default. Open CTS settings from the LSPosed Modules page, the Quick Settings tile, or the system App info page and enable **Show app icon**.

---

## Building from Source

Requirements:

- JDK 17
- Android SDK with API 36 installed

Build the main CTS flavor:

```bash
./gradlew :app:assembleCTSDebug
# or
./gradlew :app:assembleCTSRelease
```

Build the VIS-only `VISTrigger` flavor:

```bash
./gradlew :app:assembleVISTriggerDebug
```

APKs are written under `app/build/outputs/apk/`.

The project has two product flavors:

- **CTS** (`com.cts`) — the main app.
- **VISTrigger** (`com.cts.vistrigger`) — a minimal variant focused on triggering the system Voice Interaction Service.

---

## Disclaimer

CTS is provided as-is, without any warranty. Use it at your own risk. Modifying system settings, using LSPosed, or spoofing device properties may affect other apps or system behavior.
