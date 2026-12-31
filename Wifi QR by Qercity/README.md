# Wifi QR by Qercity

A fully offline Android app built with Kotlin and Jetpack Compose that converts Wi-Fi network credentials into crisp, scannable QR codes.

- **Package ID:** `com.alqercity.wifiqr`
- **Version:** `1`
- **Min SDK:** Android 7.0 (API 24)

## Features
- Enter Wi-Fi name (SSID), password (with show/hide toggle), security type (`WPA/WPA2`, `WPA3`, `WEP`, or `None`), and hidden-network status.
- Standard `WIFI:` QR payload generation using **ZXing Core** with proper escaping for `\`, `;`, `,`, `:`, and `"`.
- Always renders black QR modules on a pure white background with a quiet zone for reliable scanning.
- Share or save the generated QR code image with the network name printed below it.
- Customize the accent color with a color wheel dialog (preview first, apply only when confirmed) and automatic text/icon contrast adjustment.
- Smooth 300 ms slide transitions between Main and Settings while keeping entered details and generated QR codes intact.
- **Privacy first:** 100% offline, no ads, no analytics, no accounts, and Wi-Fi passwords are never stored.

## Tech Stack
- Kotlin & Jetpack Compose (Material 3)
- Navigation Compose
- Jetpack DataStore Preferences (stores only the chosen accent color)
- ZXing Core (`com.google.zxing:core`)

## Build from Source
1. Clone or download this repository.
2. Open the project folder in **Android Studio**.
3. Wait for Gradle sync to finish.
4. Build via **Build > Generate App Bundles or APKs > Generate APKs** or run:
   ```bash
   ./gradlew assembleDebug
   ```
5. Run unit tests:
   ```bash
   ./gradlew testDebugUnitTest
   ```

## Support
If you find this app useful, you can support development via [PayPal](https://www.paypal.com/donate/?hosted_button_id=DD3TQ9JF6B7EC).
