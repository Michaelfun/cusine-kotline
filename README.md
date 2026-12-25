# Cuisine — Native Android (Kotlin + Jetpack Compose)

A native Android cooking assistant built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Navigation Compose**, **Room**, **DataStore**, and **Firebase AI Logic (Gemini)**.

> **Principle:** Database first, AI assisted. Offline recipes are fast, free, and predictable; AI helps when saved recipes are not enough.

## Current Architecture & Design
- **UI:** Jetpack Compose + Material 3, edge-to-edge with dark system bar icons.
- **Warm Light Theme:** Background `#F5EDE4`, cards `#FBF7EE`, sheets/inputs `#EFE6DA`, dividers `#E3D8CA`, primary text `#241C18`, secondary text `#6B5D54`, single accent `#C2461F` with white text/icons, soft shallow shadows, no glows, and a single sans-serif font style (`FontFamily.SansSerif`).
- **Navigation & Key Components:**
  - `CuisineBottomNavBar`: 5 tabs (`Home`, `Menu`, `Pantry`, `Chef`, `Profile`) with a curved concave notch and animated jumping accent ball.
  - `YourSpecialsArc`: Personal cooking diary displayed along a curved Canvas arc (newest cooked meals first, empty state when none are logged yet).
- **Data & AI:**
  - **Room** (offline recipes, pantry items, cooked history, chat history).
  - **DataStore** (user preferences).
  - **Firebase AI Logic** (`gemini-4-hydrogen` with automatic `gemini-3.5-flash-lite` fallback) protected by Firebase App Check.
- **SDK Targets:** `minSdk 24`, `compileSdk 36`, `targetSdk 36`, JDK 17.

## Fresh Clone Setup

Secrets and signing keys are intentionally excluded from git. Follow these steps after cloning:

### 1. Supply `app/google-services.json`
- **With Firebase (live AI Chef):** Download `google-services.json` for package `com.aistudio.cuisine.kmpzqt` from your Firebase Console (with Firebase AI Logic & App Check enabled) and save it to:
  ```text
  app/google-services.json
  ```
- **Without Firebase (compile & offline UI only):** Copy the sanitized placeholder:
  ```bash
  cp app/google-services.json.example app/google-services.json
  ```
  *(AI Chef requests will fail gracefully with this placeholder, while offline recipes, pantry, and UI work normally.)*

### 2. Optional Release App Check Config
For release builds using reCAPTCHA Enterprise App Check, create `app/src/main/res/values/firebase_applet_config.xml` (gitignored):
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="recaptcha_site_key" translatable="false">YOUR_RECAPTCHA_SITE_KEY</string>
</resources>
```
Debug builds use Firebase App Check's debug provider automatically.

### 3. Debug Signing Keystore
The `debugConfig` signing block in `app/build.gradle.kts` expects `debug.keystore` at the repo root (gitignored). Generate one locally:
```bash
keytool -genkeypair -v \
  -keystore debug.keystore \
  -storepass android \
  -alias androiddebugkey \
  -keypass android \
  -keyalg RSA \
  -keysize 2048 \
  -validity 3650 \
  -dname "CN=Android Debug,O=Android,C=US"
```
Never commit `debug.keystore`, `debug.keystore.base64`, or any release `.jks`/`.keystore` file.

### 4. Release Signing (Local / CI Only)
Do **not** ship a release build signed with `debugConfig`. On your local repo branch, remove `signingConfig = signingConfigs.getByName("debugConfig")` from `buildTypes.release` and supply a private release keystore via environment variables or an untracked `keystore.properties` file.

## Build & Test Commands
```bash
# Build debug APK
./gradlew :app:assembleDebug

# Run local JVM unit tests
./gradlew :app:testDebugUnitTest
```

## Contributing
- Never push directly to `main`. Use one branch and pull request per phase/topic.
- Ensure CI (`Android CI`) passes before merging.
- Never commit secrets, `google-services.json`, `.gradle/`, or release signing keys.
