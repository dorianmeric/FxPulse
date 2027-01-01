<p align="center">
  <img src="images/logo.png" alt="FxPulse logo - free open source currency converter app for Android" width="140" />
</p>

<h1 align="center">FxPulse - Free Currency Converter for Android</h1>

<p align="center">
  <strong>Convert between 160+ currencies at once, with live exchange rates.</strong><br/>
  Free. Open source. No ads. No sign-up. No trackers.
</p>

<p align="center">
  <a href="https://github.com/dorianmeric/FxPulse/releases/latest"><img src="https://img.shields.io/badge/download-APK-059669?style=flat-square" alt="Download the latest APK" /></a>
  <img src="https://img.shields.io/badge/License-MIT-blue?style=flat-square" alt="MIT License" />
  <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin 2.0.21" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose Material 3" />
</p>

---

FxPulse is a free, open source **currency converter** and **FX converter** for Android.
It's built for **money conversion** and **foreign exchange conversion**: choose as many currencies as you like, type one amount, and see every result at once.
Exchange rates are live. Refresh with one tap.

No ads. No paywall. No account. MIT licensed.

## Screenshots

<p align="center">
  <img src="images/main.png" alt="FxPulse currency converter screen - 1,000 USD converted to EUR, GBP, SGD, JPY and KRW" width="240" />
  &nbsp;
  <img src="images/typing.png" alt="Typing 1,234,567 with comma grouping and live conversion" width="240" />
  &nbsp;
  <img src="images/search.png" alt="Searching currencies by name and adding them" width="240" />
</p>

## Features

- **Many currencies at once.** Convert one amount across 2, 10 or 150 currencies. No limit.
- **Live exchange rate data.** From a public exchange-rate feed, with the last update time and its age, like `(30s ago)`.
- **Any currency can be the base.** Tap a row. It moves to the pinned card at the top and stays visible while you scroll.
- **Drag to reorder.** Grab the handle. The list moves as you drag. A dashed slot shows where the row will land.
- **Fast amount entry.** Commas while you type. Quick-set buttons for 1, 10, 100 and 1,000. Results rounded to 2 decimals.
- **Search by country, name or ISO code.** 160+ currencies, from USD and EUR to KRW and THB.
- **20 languages, dark mode, adjustable text size.** Switch language, theme and font size in Settings.
- **Small and private.** Around 1.4 MB. No ad SDKs, no analytics, no sign-up.

## Install

Grab the APK from [Releases](https://github.com/dorianmeric/FxPulse/releases/latest):

```bash
adb install fxpulse-android-1.0.0.apk
```

Needs Android 8.0 (API 26) or newer.

## Build from source

You need JDK 17, the Android SDK (`platforms;android-35`, `build-tools;35.0.0`) and Gradle 8.9 (wrapper included).

```powershell
# 1. Point Gradle at your Android SDK
Copy-Item local.properties.example local.properties   # then edit sdk.dir

# 2. Build, sign (v1 + v2 + v3 + v4) and verify the release APK
.\run-me-to-build.ps1
```

Output lands in the repo root:

```text
fxpulse-android-1.0.0.apk
fxpulse-android-1.0.0.apk.idsig
```

Gradle directly, if you prefer:

| Task | Windows | Linux / macOS |
| --- | --- | --- |
| Debug APK | `.\gradlew.bat assembleDebug` | `./gradlew assembleDebug` |
| Install debug | `.\gradlew.bat installDebug` | `./gradlew installDebug` |
| Release APK | `.\gradlew.bat assembleRelease` | `./gradlew assembleRelease` |

### Signing

`run-me-to-build.ps1` reads `keystore.properties` from the repo root (gitignored).
Or set `FX_KEYSTORE_FILE`, `FX_KEYSTORE_PASSWORD`, `FX_KEY_ALIAS` and `FX_KEY_PASSWORD`.
See `keystore.properties.example`.

No credentials? The release build still works. It's just unsigned.

## Exchange rate data

Rates come from [ExchangeRate-API Open Access](https://open.er-api.com/). No API key needed.

```http
GET https://open.er-api.com/v6/latest/{BASE_CURRENCY}
```

## Tech

Kotlin, Jetpack Compose, Material 3, Retrofit + OkHttp, Coroutines and StateFlow.
One Activity, one ViewModel, one screen.

## Contributing

Issues and pull requests are welcome. Keep it simple.

## License

[MIT](LICENSE). Use it, fork it, ship it.
