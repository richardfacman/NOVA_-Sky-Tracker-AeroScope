# NOVA Beta Release & Google Play Deployment Guide

This document provides exact step-by-step instructions for building signed release artifacts (APK & Android App Bundle AAB), installing the release APK onto a physical device via ADB, and completing the Google Play Data Safety declaration form based on actual code.

---

## 1. Prerequisites & Signing Configuration

Ensure local signing credentials are configured in your git-ignored `local.properties` file:

```properties
sdk.dir=C\:\\Users\\mdfai\\AppData\\Local\\Android\\Sdk
NOVA_KEYSTORE_PATH=C\:/Users/mdfai/nova-release.jks
NOVA_KEYSTORE_PASSWORD=your_keystore_password
NOVA_KEY_ALIAS=nova
NOVA_KEY_PASSWORD=your_key_password
BACKEND_BASE_URL=https://aeroscope-ai.vercel.app
```

> **IMPORTANT**: The release build fails-closed with a `GradleException` if `NOVA_KEYSTORE_PATH`, `NOVA_KEYSTORE_PASSWORD`, `NOVA_KEY_ALIAS`, or `NOVA_KEY_PASSWORD` are missing or invalid in `local.properties`.

---

## 2. Release Artifact Build Commands

### Build Signed Release APK
```bash
./gradlew :app:assembleRelease
```
- Output Path: `app/build/outputs/apk/release/app-release.apk`
- Package Name / Application ID: `com.nova.skyintelligence`
- Version: `0.1.0-beta` (Version Code: `1`)

### Build Signed Release Android App Bundle (AAB for Google Play Console)
```bash
./gradlew :app:bundleRelease
```
- Output Path: `app/build/outputs/bundle/release/app-release.aab`

---

## 3. Installing Release APK on Device via ADB

1. Enable **Developer Options** and **USB Debugging** on the target Android phone.
2. Connect phone via USB cable and verify device connection:
   ```bash
   adb devices
   ```
3. Install or update the signed release APK:
   ```bash
   adb install -r app/build/outputs/apk/release/app-release.apk
   ```

---

## 4. Google Play Data Safety Declaration Table

Derived directly from actual codebase analysis (`NovaSettingsDataStore.kt`, `AeroScopeAircraftProvider.kt`, `CelesTrakSatelliteProvider.kt`, `route.ts`):

| Data Category & Type | Collected | Shared | Purpose | Optional / Required | Encrypted in Transit | Deletable by User |
| :--- | :---: | :---: | :--- | :---: | :---: | :---: |
| **Exact GPS Location** | **NO** | **NO** | Sensor vector alignment on device | Local-Only | N/A (Does not leave device) | N/A |
| **Coarse Geohash (Level 5 ~5km)** | **YES** | **YES** | Airspace flight density & weather station queries | **Optional** (Opt-In) | **YES** (TLS 1.3 / HTTPS) | **YES** (`DELETE /api/user/data`) |
| **App Activity & Observations** | **YES** | **NO** | Stargazing observation journal & HMAC receipts | **Optional** | **YES** (TLS 1.3 / HTTPS) | **YES** (`DELETE /api/user/data`) |
| **Device / Installation Identifier** | **YES** | **NO** | Device authentication & watchlist synchronization | **Optional** | **YES** (TLS 1.3 / HTTPS) | **YES** (`DELETE /api/user/data`) |
| **User Preferences & Settings** | **YES** | **NO** | Dark mode, language, units, and notification quiet hours | Required for preferences | **YES** (TLS 1.3 / HTTPS) | **YES** (`DELETE /api/user/data`) |
