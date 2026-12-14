# NOVA Field Test Protocol & Hardware Verification Guide

This document defines the mandatory night-time field test procedure for the device owner using at least two physical Android smartphones.

---

## 1. Field Test Setup & Equipment
- **Test Device A**: Primary Flagship Smartphone (e.g. Pixel / Galaxy)
- **Test Device B**: Secondary / Budget Smartphone (e.g. Redmi / Galaxy A-series)
- **Reference Celestial Objects**:
  - Polaris (Dhruvatara) — True North Altitude Reference
  - Moon or Sirius — Bright Object AR Alignment
  - Known Physical Landmark — Local Azimuth Ground Truth

---

## 2. Night-Time Test Checklist & Log Table

Please execute the following tests in an open outdoor location and record results in the table below:

| Test ID | Test Description | Device A Result | Device B Result | Pass / Fail |
| :---: | :--- | :--- | :--- | :---: |
| **FT-01** | Heading error against local physical landmark ($\le 3.0^\circ$) | | | [ ] |
| **FT-02** | Heading & Altitude error against Polaris ($\le 3.0^\circ$) | | | [ ] |
| **FT-03** | Sky Lens AR overlay alignment on Moon (Reticle centered $\le 2.0^\circ$) | | | [ ] |
| **FT-04** | Sky Lens AR overlay alignment on Sirius (Reticle centered $\le 2.0^\circ$) | | | [ ] |
| **FT-05** | Figure-8 Magnetometer recalibration indoors & near structural metal | | | [ ] |
| **FT-06** | GPS Signal Loss fallback (`LOCATION STALE` banner, no crash) | | | [ ] |
| **FT-07** | Airplane Mode complete offline functionality | | | [ ] |
| **FT-08** | Battery drain over 30 minutes active Sky Lens tracking ($< 6\%$) | | | [ ] |
| **FT-09** | Cold start app launch time ($< 1.2\text{ seconds}$) | | | [ ] |
| **FT-10** | CameraX AR overlay frame rate ($\ge 30\text{ FPS}$ sustained) | | | [ ] |

---

## 3. Battery Stats Analysis Commands (`adb`)

Run the following ADB commands to capture 30-minute battery consumption statistics:

```bash
# Reset batterystats before beginning 30-minute observation session
adb shell dumpsys batterystats --reset

# Run 30-minute Sky Lens observation session on device...

# Dump batterystats log file
adb shell dumpsys batterystats > batterystats_nova_30min.txt

# Extract battery drain percentage for com.nova.skyintelligence
adb shell dumpsys batterystats | grep -E "com.nova.skyintelligence|Capacity"
```

---

## 4. Logcat Diagnostic Capture Commands

Paste back the output of the following logcat command after completing the field test:

```bash
adb logcat -v time -d *:E com.nova.skyintelligence:D > nova_field_test.log
```
