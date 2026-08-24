# Sky Tracker
### Sky Intelligence + Celestial Navigation + Field Safety

Sky Tracker is a professional-grade astronomical instrument evolved from a high-precision sensor prototype. It bridges deterministic celestial mathematics with real-time sensor fusion to provide situational awareness for both amateur astronomers and field professionals.

## 🚀 Key Features

### 1. Sky Intelligence (SkyFusion)
- **High-Precision Astrometry:** Uses Meeus algorithms for RA/Dec to Alt/Az conversion with sub-degree accuracy.
- **Dynamic Target Locking:** Real-time error tracking (Heading/Altitude) for celestial targets with visual lock confirmation.
- **Astrometric Ranking:** Dynamically calculates the "Best Objects Tonight" based on your local horizon, magnitude, and Moon interference.

### 2. Celestial & Field Navigation
- **True North Engine:** Automatically corrects Magnetic Heading using local Magnetic Declination (Geomagnetic Field model).
- **Guardian Mode:** An ultra-dim, dark-adapted red HUD designed for high visibility in total darkness without compromising night vision.
- **Offline Waypoints:** Save GPS markers in the field and navigate back using purely offline distance and bearing math.

### 3. Data Integrity & Health
- **Confidence Engine:** Real-time system health monitoring (0-100%) based on GPS fix quality and magnetometer accuracy.
- **Sky Fingerprint:** Generates unique session-based IDs for local sky states to verify and compare observations.
- **Anomaly Detection:** Detects sensor jumps or magnetic interference to maintain data reliability.

## 🛠 Tech Stack
- **Language:** Kotlin
- **Architecture:** MVVM (Model-View-ViewModel) with LiveData
- **Rendering:** Custom 2D Canvas (Sky Radar)
- **Math:** Spherical Trigonometry / Meeus Algorithms

## 🛡 Disclaimer & Safety
Sky Tracker is intended for navigation, emergency orientation, and astronomical observation. 
- **No Offensive Use:** This application does not implement weapon targeting, firing solutions, or any offensive military functionality.
- **Offline First:** All core calculations are performed locally to ensure reliability in areas with zero connectivity.

---
© 2026 Richard Facman. Licensed under the MIT License.
