# Steps

An Android home screen widget that shows your last 7 days of step counts read from Health Connect. Rings turn green when you hit your goal, orange when you're close.

![Ring preview](preview.html)  
*(open `preview.html` in a browser to see the ring design)*

---

## Prerequisites

- Android Studio (Hedgehog 2023.1 or newer) — [download here](https://developer.android.com/studio)
- An Android phone with Health Connect installed
- USB cable or wireless ADB
- Developer Options + USB Debugging enabled on your phone

### Enable Developer Options on your phone

1. Settings → About phone → tap **Build number** 7 times
2. Settings → Developer options → turn on **USB debugging**

---

## Build the APK

### Option A — Android Studio (easiest)

1. Open Android Studio → **Open** → select this folder
2. Android Studio will sync Gradle automatically (first sync downloads dependencies, ~1–2 min)
3. **Build** → **Build Bundle(s) / APK(s)** → **Build APK(s)**
4. Click **locate** in the notification, or find it at:
   ```
   app/build/outputs/apk/debug/app-debug.apk
   ```

### Option B — Command line

You need the Gradle wrapper jar first. Run this once in the project root (requires Gradle installed globally):

```bash
gradle wrapper --gradle-version 8.4
```

Then build:

```bash
# macOS/Linux
./gradlew assembleDebug

# Windows
gradlew.bat assembleDebug
```

APK lands at `app/build/outputs/apk/debug/app-debug.apk`.

---

## Sideload the APK

### Via ADB (USB cable)

1. Plug in your phone, allow the USB debugging prompt
2. Verify it's connected:
   ```bash
   adb devices
   ```
   You should see your device listed. If not, check drivers (Windows) or try a different cable.

3. Install:
   ```bash
   adb install app/build/outputs/apk/debug/app-debug.apk
   ```
   On reinstall use `-r` to replace:
   ```bash
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```

### Via file transfer (no ADB)

1. Copy `app-debug.apk` to your phone (USB transfer, Google Drive, email, etc.)
2. On the phone, open the APK file in Files app
3. Android will prompt to allow installing from unknown sources — tap **Settings** → enable it → go back and install

---

## First-time setup

1. **Open the Steps app** — this is required to grant Health Connect permission
2. A Health Connect permission dialog will appear — tap **Allow**
3. The app triggers an immediate sync in the background
4. **Long-press your home screen** → **Widgets** → find **Steps** → drag it onto your screen

The widget syncs every hour automatically (WorkManager, battery-aware). Tap the widget at any time to open the app and force a refresh.

---

## Changing your step goal

The default goal is **10,000 steps**. To change it, edit this line in `StepRepository.kt` and rebuild:

```kotlin
const val DEFAULT_GOAL = 10_000L
```

---

## How it works

```
Health Connect (on-device)
       │
       ▼
SyncStepsWorker (hourly, WorkManager)
  reads StepsRecord for last 7 days
  aggregates per calendar day
       │
       ▼
SharedPreferences (cache)
       │
       ▼
StepWidgetProvider → StepWidgetRenderer
  draws Canvas arcs → Bitmap → RemoteViews → home screen
```

---

## Troubleshooting

**Widget shows dashes (—) for all days**  
The sync hasn't run yet or Health Connect permission was denied. Open the app and tap Refresh.

**"Health Connect needs to be installed"**  
Install [Health Connect](https://play.google.com/store/apps/details?id=com.google.android.apps.healthdata) from the Play Store.

**ADB device not found**  
- Ensure USB debugging is on
- Try `adb kill-server && adb start-server`
- On Windows, install the [Google USB Driver](https://developer.android.com/studio/run/win-usb)

**App crashes on launch**  
Run `adb logcat -s Steps` while the app is open to see the crash log.
