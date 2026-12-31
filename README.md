<p align="center">
  <img src="images/logo.png" alt="FxPulse Logo" width="140" />
</p>

<h1 align="center">FxPulse — Live Multi-Currency Converter</h1>

<p align="center">
  A clean, single-screen Android app written in <strong>Kotlin</strong> and <strong>Jetpack Compose</strong> that lets you select an unlimited number of world currencies and convert any amount across all of them simultaneously with live exchange rates.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Compose" />
  <img src="https://img.shields.io/badge/Min%20SDK-26%20(Android%208.0)-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Min SDK" />
  <img src="https://img.shields.io/badge/Target%20SDK-35-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Target SDK" />
  <img src="https://img.shields.io/badge/License-MIT-blue.svg?style=flat-square" alt="License" />
</p>

---

## Features

- **Unlimited Currency Selection**: Add and track 1, 10, 50, or 100+ currencies at the same time—no artificial cap.
- **Simultaneous Live Conversion**: Type an amount in any active base currency and watch every selected currency recalculate instantaneously.
- **Tap-to-Switch Base Currency**: Tap any currency row to promote it as the new base currency — it jumps to the pinned card at the top, which stays visible while you scroll the rest of the list.
- **Drag to Re-order**: Press and drag the handle on any row to re-order the active currencies. The list re-orders live while dragging, and a dashed empty slot shows exactly where the currency will land.
- **Smart Search & Filtering**: Filter 160+ supported currencies instantly by **3-letter ISO code** (e.g., `SGD`, `EUR`, `KRW`) or **country / currency name** (e.g., `Singapore`, `Japan`, `Won`).
- **Comma-Grouped Input & Quick Set**: Amounts are grouped with thousands separators while you type, and one-tap shortcuts set the base amount to 1, 10, 100 or 1,000.
- **Live Rates & Last-Refreshed Timestamp**: Powered by the free, no-key [ExchangeRate-API Open Access](https://open.er-api.com/) endpoint. Displays the exact local time of the most recent sync plus its live age (`(30s ago)`, `(2min ago)`, …) and provides a one-tap manual refresh button.
- **CLI Ready**: Ships with `local.properties.example`, `run-me-to-build.ps1` and Gradle wrapper scripts so you can build, sign, and install from any terminal without opening Android Studio.

---

## Screenshots

<p align="center">
  <img src="images/main.png" alt="Main converter screen" width="240" />
  &nbsp;
  <img src="images/reorder.png" alt="Drag to re-order with dashed drop slot" width="240" />
  &nbsp;
  <img src="images/typing.png" alt="Comma-grouped amount editing" width="240" />
  &nbsp;
  <img src="images/search.png" alt="Searching and adding currencies" width="240" />
</p>

<p align="center">
  <em>Main screen • live drag re-ordering with the dashed drop slot • comma-grouped input with keyboard • adding currencies from the bottom search field</em>
</p>

---

## Architecture Overview

```text
FxPulse/
├── images/
│   ├── logo.png                  # App brand logo
│   ├── main.png                  # Screenshot: main converter screen
│   ├── reorder.png               # Screenshot: drag-to-reorder with dashed drop slot
│   ├── typing.png                # Screenshot: comma-grouped amount editing
│   └── search.png                # Screenshot: searching and adding currencies
├── app/
│   ├── build.gradle.kts          # Module dependencies (Compose, Retrofit, Coroutines)
│   ├── proguard-rules.pro        # R8/ProGuard keep rules for Retrofit/Gson
│   └── src/main/
│       ├── AndroidManifest.xml   # INTERNET permission & launcher configuration
│       ├── java/com/fxpulse/converter/
│       │   ├── MainActivity.kt               # Edge-to-edge Compose host
│       │   ├── data/
│       │   │   ├── api/ExchangeRateApiService.kt   # Retrofit interface
│       │   │   ├── api/RetrofitClient.kt           # Lazy OkHttp/Retrofit singleton
│       │   │   ├── model/CurrencyItem.kt           # Currency metadata model
│       │   │   ├── model/CurrencyCatalog.kt        # 160+ ISO currency catalog + flags
│       │   │   ├── model/ExchangeRateResponse.kt   # JSON API response schema
│       │   │   └── repository/CurrencyRepository.kt# Network layer wrapper
│       │   └── ui/
│       │       ├── theme/Theme.kt                  # Material 3 Navy & Emerald palette
│       │       ├── viewmodel/CurrencyUiState.kt    # Immutable UI state snapshot
│       │       ├── viewmodel/CurrencyViewModel.kt  # StateFlow & conversion math
│       │       └── screens/CurrencyConverterScreen.kt # Single-screen Compose UI
│       └── res/
│           ├── mipmap-*/ic_launcher*.png           # Pre-generated launcher icons
│           └── values/                             # Strings & base XML theme
├── build.gradle.kts              # Top-level Gradle plugins
├── settings.gradle.kts           # Project name & repositories
├── gradle.properties             # JVM & AndroidX build flags
└── local.properties.example      # Template pointing to your Android SDK
```

---

## Building & Running from the Terminal (No Android Studio Required)

### Prerequisites

1. **JDK 17** installed and available on `PATH` (`java -version`).
2. **Android SDK** installed locally (e.g., via command-line tools) with `platforms;android-35` and `build-tools;35.0.0`.
3. **Gradle** (`gradle --version`) — or generate the Gradle wrapper jar once with `gradle wrapper --gradle-version 8.9`.

### Step 1: Point to Your Android SDK

Copy `local.properties.example` to `local.properties` and set `sdk.dir` to the path where your Android SDK lives:

```properties
# Windows (escape backslashes)
sdk.dir=C:\Users\YourName\AppData\Local\Android\Sdk

# macOS / Linux
sdk.dir=/Users/YourName/Library/Android/sdk
```

*(Alternatively, set the `ANDROID_HOME` environment variable globally and Gradle will detect it automatically.)*

### Step 2: Bootstrap Gradle Wrapper (First Time Only)

If `gradle/wrapper/gradle-wrapper.jar` is not yet present in your environment, run once from the project root:

```bash
gradle wrapper --gradle-version 8.9
```

### Step 3: Build & Install from the Terminal

| Action | Command (macOS/Linux) | Command (Windows PowerShell) |
| :--- | :--- | :--- |
| **Build Debug APK** | `./gradlew assembleDebug` | `.\gradlew.bat assembleDebug` |
| **Install to Device/Emulator** | `./gradlew installDebug` | `.\gradlew.bat installDebug` |
| **Launch App via ADB** | `adb shell am start -n com.fxpulse.converter/.MainActivity` | `adb shell am start -n com.fxpulse.converter/.MainActivity` |
| **Build Release APK** | `./gradlew assembleRelease` | `.\gradlew.bat assembleRelease` |

The compiled debug APK will be located at:
```text
app/build/outputs/apk/debug/app-debug.apk
```

### Step 4: Signed Release Build

The release build type is signed with the full APK Signature Scheme set: **v1 (JAR), v2, v3 and v4 (.idsig)**.
Credentials are read from `keystore.properties` in the repo root (gitignored), with an environment-variable
fallback (`FX_KEYSTORE_FILE`, `FX_KEYSTORE_PASSWORD`, `FX_KEY_ALIAS`, `FX_KEY_PASSWORD`) for CI.

```powershell
# 1. Create a release keystore (keystores are gitignored)
keytool -genkeypair -v -keystore app/release.jks -storetype PKCS12 -alias fxpulse `
        -keyalg RSA -keysize 2048 -validity 10000

# 2. Copy the template and fill in the credentials
Copy-Item keystore.properties.example keystore.properties

# 3. Build + sign + verify v1/v2/v3/v4, then move the APK to the repo root
.\run-me-to-build.ps1
```

Outputs (versionName taken from `app/build.gradle.kts`):
```text
fxpulse-android-1.0.0.apk          # signed release APK in the repo root
fxpulse-android-1.0.0.apk.idsig    # v4 signature
```

The script fails loudly if any of the four signature schemes is missing. Plain
`gradlew assembleRelease` also signs the APK (via `signingConfigs.release`); if
credentials are absent it still builds, just unsigned, and leaves it at
`app/build/outputs/apk/release/app-release.apk`.

---

## Live Exchange Rate API

This app uses the free public endpoint from [ExchangeRate-API](https://open.er-api.com/):

```http
GET https://open.er-api.com/v6/latest/{BASE_CURRENCY_ISO}
```

No API key or billing account is required. Rates are fetched in JSON format with UTC update timestamps, which are automatically converted and displayed in the device's local timezone.

---

## License

Released under the [MIT License](LICENSE).
