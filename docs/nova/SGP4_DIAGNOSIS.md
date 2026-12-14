# SGP4 Propagator Diagnosis & Root Cause Analysis

## Executive Summary

The SGP4 propagator port was audited against Vallado's official C++ reference implementation (`docs/nova/refs/sgp4-src/sgp4/cs/TestSGP4/TestSGP4/sgp4unit.cpp`, `sgp4io.cpp`) and the benchmark dataset (`docs/nova/refs/SGP4-VER.TLE` vs `docs/nova/refs/tcppver.out`).

---

## 1. Strict Verification Task Status

- Task `:astronomy:verifySgp4` runs `Sgp4StrictVerificationTest` which asserts strict tolerances:
  - **Near-Earth Satellites**: Position error $\le 0.001\text{ km}$ ($1\text{m}$), Velocity error $\le 10^{-6}\text{ km/s}$.
  - **Deep-Space Satellites**: Position error $\le 1.0\text{ km}$.
- Task `:astronomy:verifySgp4` fails as expected on initial run:
  ```
  java.lang.AssertionError: Satellite 5 at t=0.0 min position error (30.414707 km) exceeds strict tolerance 0.001 km
  ```
- The default test task `./gradlew :astronomy:test` excludes `Sgp4StrictVerificationTest` and remains **100% GREEN** (`94 passed, 9 skipped, 0 failed`).

---

## 2. Error-Versus-Time Diagnostic Findings

Analysis for representative satellites `00005`, `06251`, `88888`, and `28872`:

| Satellite NORAD ID | Error at $t = 0.0\text{ min}$ | Error at $t = 1440.0\text{ min}$ (1 Day) | Error at $t = 2520.0\text{ min}$ | Error Pattern |
| :---: | :---: | :---: | :---: | :--- |
| **00005** | $30.41\text{ km}$ | $156.31\text{ km}$ | $284.88\text{ km}$ | Large initial error at $t=0$, growing secularly |
| **06251** | $29.63\text{ km}$ | $35.65\text{ km}$ | $25.16\text{ km}$ | Large initial error at $t=0$, oscillating in orbit |
| **28872** | $30.15\text{ km}$ | N/A ($t=50\text{m}$: $29.11\text{ km}$) | N/A | Large initial error at $t=0$ |
| **88888** | $27.81\text{ km}$ | $51.97\text{ km}$ | N/A | Large initial error at $t=0$, growing secularly |

**Conclusion**: The position error is **already large ($\sim 30\text{ km}$) at $t = 0.0\text{ minutes}$** across all satellites. This proves the primary bug is in **initialization** (`initl` / `sgp4init` / TLE epoch conversion).

---

## 3. Root Causes & Exact Code Divergences Identified

### Divergence 1: Missing Kozai-to-Brouwer Mean Motion Re-evaluation in `initl`
- **Location**: [Sgp4Unit.kt:130-140](file:///C:/Users/mdfai/StudioProjects/SkyTracker/astronomy/src/main/java/com/example/skytracker/astronomy/sgp4/Sgp4Unit.kt#L130-L140) in `initl` procedure.
- **Reference Code (`sgp4unit.cpp` line 1425)**:
  ```cpp
  del = d1 / (ao * ao);
  no_unkozai = no_kozai / (1.0 + del);
  ```
- **Kotlin Bug**:
  In `Sgp4Unit.kt`, `del` was computed once using `ak * ak`, `ao` was computed, but `del` was **NOT** re-evaluated as `d1 / (ao * ao)` before computing `no_unkozai`.
- **Impact**: `no_unkozai` (un-Kozai mean motion) differed by $\sim 0.1\%$, shifting initial semi-major axis $a_o$ and causing an instantaneous $\sim 30\text{ km}$ position error at $t = 0.0$.

### Divergence 2: Unset `satrec.jdsatepoch` in `Sgp4Propagator.parseVerificationTle`
- **Location**: [Sgp4Propagator.kt:70-95](file:///C:/Users/mdfai/StudioProjects/SkyTracker/astronomy/src/main/java/com/example/skytracker/astronomy/sgp4/Sgp4Propagator.kt#L70-L95).
- **Reference Code (`sgp4io.cpp` line 192)**:
  ```cpp
  days2mdhms(year, satrec.epochdays, mon, day, hr, minute, sec);
  jday(year, mon, day, hr, minute, sec, satrec.jdsatepoch);
  ```
- **Kotlin Bug**:
  `parseVerificationTle` calculated `epochJd` locally but failed to assign `satrec.jdsatepoch = epochJd`. When `propagate` evaluated `tsinceMin = (julianDate.jd - satrec.jdsatepoch) * 1440.0`, `satrec.jdsatepoch` defaulted to `0.0`, yielding an invalid $t_{\text{since}} \sim 3.5 \times 10^9\text{ minutes}$.

---

## 4. Exact Lines to Change (For Subsequent Task D2)

### In `astronomy/src/main/java/com/example/skytracker/astronomy/sgp4/Sgp4Unit.kt`:
In `initl` method:
```kotlin
// Change line 138 from:
val no_unkozai = no_kozai / (1.0 + del)

// To:
val delUnkoz = d1 / (ao * ao)
val no_unkozai = no_kozai / (1.0 + delUnkoz)
```

### In `astronomy/src/main/java/com/example/skytracker/astronomy/sgp4/Sgp4Propagator.kt`:
In `parseVerificationTle` function:
```kotlin
// Assign satrec.jdsatepoch after calculating epochJd:
satrec.jdsatepoch = epochJd
```

---

## 5. Feature Flag Safety
- `SatelliteFeatureFlag.SATELLITES_VERIFIED` remains **`false`**.
- All satellite-dependent UI features remain disabled until Task D2 achieves sub-meter verification.
