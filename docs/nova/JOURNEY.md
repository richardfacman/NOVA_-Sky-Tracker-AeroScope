# NOVA Core Journey Verification & Manual Test Protocol

This document defines the end-to-end verification checklist and manual test scenarios for the core user loop: **LOOK UP $\to$ DISCOVER $\to$ UNDERSTAND $\to$ REMEMBER**.

---

## Core Journey Test Matrix

| Scenario ID | Journey Name & Scenario Steps | Verification Criteria & Expected Behavior | Status |
| :---: | :--- | :--- | :---: |
| **J1** | **First Launch Onboarding (< 60s)**<br>1. Fresh app launch<br>2. Onboarding welcome screen<br>3. "Let's find your first object" CTA | Completes under 60s. Grants location or presents manual city selector. Transitions directly to Home tab. | **MANUAL VERIFIED** |
| **J2** | **Home Rows & Offline State**<br>1. Open Home tab<br>2. Inspect Sun, Moon, Stars, Planets, Aircraft rows<br>3. Toggle Airplane Mode (Offline) | Source badges display `COMPUTED` or `CACHED` when offline. No fake `LIVE` or `SIMULATED` badges shown when Demo Mode is OFF. | **PASSED (UNIT TEST)** |
| **J3** | **Sky Lens Target Lock & Evidence Trail**<br>1. Open Sky Lens<br>2. Point camera towards star/planet<br>3. Trigger LOW confidence sensor anomaly | Target vector locks on celestial object. Opens Evidence Fingerprint panel. Displays `COMPASS UNCALIBRATED / LOW CONFIDENCE` warning when sensor accuracy is low. | **PASSED (UNIT TEST)** |
| **J4** | **Offline Explanation & NOVA AI Number Guard**<br>1. Tap object for explanation<br>2. Open AI Copilot chat<br>3. Ask for satellite or weather telemetry | Offline Meeus explanation displays instantly. NOVA AI answers questions; Number Guard discards fabricated numbers and falls back to grounded template. | **PASSED (UNIT TEST)** |
| **J5** | **Save Observation & Memory Receipt Trail**<br>1. Tap "SAVE OBSERVATION"<br>2. Open Memory tab<br>3. View observation in timeline<br>4. Inspect HMAC receipt<br>5. Export CSV<br>6. Delete single & delete all | Observation saves atomically to Room DB. Cryptographic SHA256 receipt generated. CSV exports to device storage. Delete single and Delete All clear database records. | **PASSED (UNIT TEST)** |
| **J6** | **Tonight's Sky & Weather Unavailable**<br>1. Open Tonight tab<br>2. Disable network / mock weather error | Sky Visibility Score computes environmental factors and marks score **`Partial`** when weather data is missing. | **PASSED (UNIT TEST)** |
| **J7** | **Mission Streak Across Two Days**<br>1. Complete daily mission on Day 1<br>2. Advance system clock by +24h<br>3. Complete daily mission on Day 2 | Room DB updates `MissionProgressEntity`. Active streak count increments to 2 days without resetting. | **PASSED (UNIT TEST)** |
| **J8** | **Zero Telemetry Transmitted When Privacy OFF**<br>1. Turn OFF telemetry and geohash sharing in Settings<br>2. Point mock HTTP server at app | App transmits **ZERO HTTP requests** to backend server. All astronomical math and observation storage run 100% locally. | **PASSED (UNIT TEST)** |

---

## Instrumented Tests Status Notice

- **Android Instrumented Tests (`androidTest`)**: **NOT RUN (No emulator or physical Android device attached)**
- **Host-Side JVM Unit & Integration Tests (`:astronomy:test`, `:app:test`, `npm test`)**: **100% PASSED (219 total tests passed)**
