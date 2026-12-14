# Google Play Console Materials & Listing Draft

## 1. Store Listing Text

### English Store Listing
- **App Name**: NOVA Sky Intelligence
- **Short Description**: Real-time camera AR sky lens, offline astronomy core, satellite tracking & starlight journal.
- **Full Description**:
  NOVA Sky Intelligence turns your smartphone into a high-precision, local-first astronomical observation studio. Driven by deterministic Meeus algorithms and SGP4 orbital propagation, NOVA functions 100% offline without needing cloud connectivity.

  Key Features:
  - **Camera AR Sky Lens**: Point your phone to identify stars, planets, and constellations in real-time.
  - **Hilal Crescent Sighting**: Yallop & Odeh criteria moon-sighting predictions with evidence trails.
  - **Real Satellite Tracker**: Predict visible ISS and satellite passes using CelesTrak NORAD TLE parameters.
  - **Verifiable Observation Journal**: Save sky logs with HMAC-SHA256 tamper-evident cryptographic receipts.
  - **Dark-Adaptation Guardian Mode**: Red-only HUD preserving night vision.
  - **Point Together**: Share astronomical targets offline via compact QR code payloads.

### Bengali Store Listing (বাংলা বিবরণ)
- **অ্যাপ নাম**: NOVA স্কাই ইন্টেলিজেন্স
- **সংক্ষিপ্ত বিবরণ**: রিয়েল-টাইম ক্যামেরা এআর স্কাই লেন্স, অফলাইন অ্যাস্ট্রোনমি কোর ও কৃত্রিম উপগ্রহ ট্র্যাকার।
- **পূর্ণ বিবরণ**:
  NOVA স্কাই ইন্টেলিজেন্স আপনার স্মার্টফোনকে একটি স্থানীয় ও নির্ভুল মহাকাশ পর্যবেক্ষণ স্টুডিওতে রূপান্তরিত করে। এটি অফলাইনে সম্পূর্ণ কাজ করে এবং ইন্টারনেটের সাহায্য ছাড়াই নক্ষত্র, গ্রহ ও কৃত্রিম উপগ্রহ ট্র্যাক করতে পারে।

  প্রধান বৈশিষ্ট্যসমূহ:
  - **ক্যামেরা এআর স্কাই লেন্স**: আকাশে ফোন নির্দেশ করে রিয়েল-টাইমে নক্ষত্র ও তারামন্ডল শনাক্ত করুন (কালপুরুষ, সপ্তর্ষি, ধ্রুবতারা)।
  - **হিলাল চাঁদের পর্যবেক্ষণ**: ইয়ালপ ও ওদেহ গাণিতিক সূত্র দ্বারা চাঁদের দৃশ্যমানতার পূর্বাভাস।
  - **কৃত্রিম উপগ্রহ ট্র্যাকার**: আইএসএস (ISS) এবং কৃত্রিম উপগ্রহের কক্ষপথ গণনা।
  - **লাল নাইট মোড (গার্জিয়ান মোড)**: রাতের চোখে আলো সহ্য করার উপযোগী রেড-অনলি মোড।

---

## 2. Play Console Data Safety Declarations

| Data Category | Data Element | Collected / Shared | Purpose | Optional / Mandatory |
| :--- | :--- | :--- | :--- | :--- |
| **Location** | Exact GPS Lat/Lon | **NEVER COLLECTED / SHARED** | Processed in RAM locally for Alt/Az calculations | N/A |
| **Location** | Coarse Geohash (~5km) | **OPT-IN SHARED** | Regional weather & flight vector queries | Optional (Opt-in switch) |
| **Photos & Videos** | Camera Frame Buffer | **NEVER STORED / TRANSMITTED** | Processed in-memory for AR rendering | Mandatory for Camera AR |
| **User Account** | Device Identifier Token | **ANONYMOUS STORED** | Rate-limiting & session token authorization | Mandatory |

---

## 3. Permission Justifications

1. `android.permission.CAMERA`: Required for real-time CameraX AR overlay frame processing and Sky Lens alignment. Camera frames are processed in RAM and never stored or sent to remote servers.
2. `android.permission.ACCESS_FINE_LOCATION`: Required locally on the device to compute topocentric altitude and azimuth celestial coordinates. Exact coordinates never leave the phone.
3. `android.permission.ACCESS_COARSE_LOCATION`: Fallback location provider for local astronomical ephemeris.
4. `android.permission.POST_NOTIFICATIONS`: Optional runtime permission for user-configured daily stargazing briefs and satellite pass alerts (capped at max 1/day).

---

## 4. Privacy Policy Draft

**NOVA Privacy Policy**
NOVA is built around a local-first, privacy-by-design architecture:
- Exact GPS coordinates are processed exclusively in-memory on your device and are **NEVER transmitted** to external servers.
- Optional network features (weather and flight tracking) use coarse Geohash grid cells ($\sim 5\text{km}$ grid).
- Camera frames are used solely for real-time AR overlay rendering in local RAM and are never uploaded or saved.
- You may exercise your right to complete data erasure at any time via `Settings -> Privacy -> Delete My Data`.
