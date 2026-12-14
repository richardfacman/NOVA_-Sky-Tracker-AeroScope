# NOVA Astronomical Formulas & Mathematical Specifications

This document defines every mathematical formula and its domain limits implemented in the `:astronomy` module.

---

## 1. Julian Date & Epoch Conversions

### Formula
Converts UTC calendar date $(Y, M, D, \text{hour}, \text{minute}, \text{second})$ to Julian Date ($JD$):
$$JD = \lfloor 365.25(Y + 4716) \rfloor + \lfloor 30.6001(M + 1) \rfloor + D + B - 1524.5$$
where for $M \le 2$: $Y = Y - 1, M = M + 12$.
$A = \lfloor Y / 100 \rfloor$, $B = 2 - A + \lfloor A / 4 \rfloor$.

Days since J2000.0 epoch ($JD = 2451545.0$):
$$d = JD - 2451545.0$$

Julian Centuries since J2000.0:
$$T = \frac{d}{36525.0}$$

### Domain Limits & Precision
- **Validity Range**: Years $1900\text{ to }2100$.
- **Precision**: Exact to within $<0.1\text{ milliseconds}$ for millisecond epoch input.

---

## 2. Sidereal Time (GMST & LST)

### Formula
Greenwich Mean Sidereal Time ($GMST$) in degrees:
$$GMST = (280.46061837 + 360.98564736629 \times d) \bmod 360^\circ$$

Local Sidereal Time ($LST$) for observer longitude $\lambda$ in degrees (positive East):
$$LST = (GMST + \lambda + 360^\circ) \bmod 360^\circ$$

Hour Angle ($HA$) for celestial object with Right Ascension $\alpha$:
$$HA = (LST - \alpha + 360^\circ) \bmod 360^\circ$$

### Domain Limits & Precision
- **Precision**: $\pm 0.1\text{ arcseconds}$ against IAU 1982/1994 GMST formulas.

---

## 3. Equatorial to Horizontal Coordinate Transformation

### Formula
Converts Hour Angle ($HA$), Declination ($\delta$), and Observer Latitude ($\phi$) to true geometric Altitude ($h$) and Azimuth ($A$ measured North through East):
$$\sin h = \sin \delta \sin \phi + \cos \delta \cos \phi \cos HA$$
$$h = \arcsin(\text{clamp}(\sin h, -1, 1))$$

$$y = \sin HA$$
$$x = \cos HA \sin \phi - \tan \delta \cos \phi$$
$$A = (\text{atan2}(y, x) + 180^\circ) \bmod 360^\circ$$

### Domain Limits & Singularity Avoidance
- **Poles ($\phi = \pm 90^\circ$)**: $\cos \phi \to 0$; Azimuth defaults to hour angle alignment.
- **Zenith ($h = 90^\circ$)**: $\sin h \to 1$; argument clamped to $[-1.0, 1.0]$ to prevent `NaN`.

---

## 4. Atmospheric Refraction (Saemundsson 1986)

### Formula
Converts true geometric altitude $h$ (degrees) to apparent optical altitude $h_{\text{apparent}}$:
$$R = \left( \frac{1.02}{\tan\left(h + \frac{10.3}{h + 5.11}\right)} \right) \times \left(\frac{P}{1010}\right) \times \left(\frac{283}{273 + T}\right) \quad (\text{arcminutes})$$
$$h_{\text{apparent}} = h + \frac{R}{60}$$
where $P$ is pressure in mbar (default 1010) and $T$ is temperature in $^\circ\text{C}$ (default 10).

### Domain Limits
- **Horizon ($h = 0^\circ$)**: Refraction $R \approx 34\text{ arcminutes} \approx 0.566^\circ$.
- **Below Horizon ($h < -5^\circ$)**: $R = 0$ (refraction suppressed for subterranean vectors).

---

## 5. Delta T ($\Delta T = TT - UT1$)

### Formula
Stephenson & Morrison polynomial approximation for Delta T in seconds:
$$\Delta T = 62.92 + 0.32217 t + 0.005589 t^2 \quad \text{seconds}$$
where $t = \text{Year} - 2000$.

---

## 6. Moon Phase, Illuminated Fraction & Phase Angle

### Formula
1. **Apparent Angular Elongation** $\psi$ between Sun $(\alpha_S, \delta_S)$ and Moon $(\alpha_M, \delta_M)$:
   $$\cos \psi = \sin \delta_S \sin \delta_M + \cos \delta_S \cos \delta_M \cos(\alpha_M - \alpha_S)$$
   $$\psi = \arccos(\text{clamp}(\cos \psi, -1, 1))$$

2. **Phase Angle** $i$:
   $$i = 180^\circ - \psi$$

3. **Illuminated Fraction** $k$ (Range $0.0\text{ to }1.0$):
   $$k = \frac{1 + \cos i}{2} = \frac{1 - \cos \psi}{2}$$
   $$\text{Illuminated Percentage} = \text{round}(k \times 100\%)$$

> **CRITICAL RULE**: Illuminated fraction $k$ is derived strictly from phase angle $i$. It is **NOT** synodic cycle position / phase fraction ($d / 29.53$).

---

## 7. Celestial Events (Rise, Set, Transit) & Twilights

### Geometric Altitude Limits
- **Sun Horizon Rise/Set**: $h_0 = -0.833^\circ$ (reflects $34'$ refraction $+ 16'$ solar semidiameter).
- **Moon Horizon Rise/Set**: $h_0 = +0.125^\circ$ (reflects parallax adjustment vs refraction).
- **Star / Planet Horizon Rise/Set**: $h_0 = -0.5667^\circ$ ($34'$ refraction).
- **Civil Twilight**: $h_0 = -6.0^\circ$
- **Nautical Twilight**: $h_0 = -12.0^\circ$
- **Astronomical Twilight**: $h_0 = -18.0^\circ$
- **Astronomical Darkness Window**: Period when Sun altitude $h < -18.0^\circ$ (between Evening Astronomical Dusk and Morning Astronomical Dawn).

### Rise, Set & Transit Test Accuracy Tolerance
> **OWNER DECISION**: For rise and set tests against USNO reference responses only, the allowed tolerance is **2.5 minutes** (accounting for 1-minute USNO tabulation rounding and 1-minute numerical ray-march step resolution). All other astronomical position tolerances remain strictly as documented.

---

## 8. Star Proper Motion Correction

### Formula
Apparent position $(\alpha_t, \delta_t)$ at year $t$ from J2000.0 epoch ($2000.0$):
$$\Delta t = t - 2000.0$$
$$\alpha_t = \alpha_0 + \frac{\mu_\alpha \Delta t}{3600000 \cos \delta_0} \quad (\text{degrees})$$
$$\delta_t = \delta_0 + \frac{\mu_\delta \Delta t}{3600000} \quad (\text{degrees})$$
where $\mu_\alpha, \mu_\delta$ are proper motion components in milliarcseconds per year (mas/yr).

---

## 9. Sky Visibility Score ("CAN I SEE THE STARS?") & 30-Minute Sliding Window

### Formula & Factor Weights
The Sky Visibility Score $S$ (Range $0\text{ to }100$) quantifies stargazing observation conditions based on six environmental factors:

$$S = \frac{\sum_{i=1}^{N} w_i \cdot s_i}{\sum_{i=1}^{N} w_i}$$

where $w_i$ is the weight of factor $i$ and $s_i$ is the normalized score ($0..100$) of factor $i$:

1. **Cloud Cover Factor ($w_{\text{cloud}} = 0.40$)**:
   $$s_{\text{cloud}} = \max(0, 100 - \text{cloudCover}\%)$$
2. **Moon Interference Factor ($w_{\text{moon}} = 0.20$)**:
   If Moon Altitude $h_{\text{moon}} \le 0^\circ \implies s_{\text{moon}} = 100$.
   If Moon Altitude $h_{\text{moon}} > 0^\circ \implies s_{\text{moon}} = \max\left(0, 100 - \text{illuminatedPercent} \times \frac{h_{\text{moon}}}{90^\circ}\right)$.
3. **Light Pollution / Bortle Factor ($w_{\text{bortle}} = 0.15$)**:
   $$s_{\text{bortle}} = \max\left(0, 100 - (\text{bortleClass} - 1) \times 12.5\right)$$
4. **Visibility Distance Factor ($w_{\text{vis}} = 0.10$)**:
   $$s_{\text{vis}} = \min\left(100, \frac{\text{visibilityMeters}}{10000} \times 100\right)$$
5. **Relative Humidity Factor ($w_{\text{humidity}} = 0.10$)**:
   $$s_{\text{humidity}} = \max(0, 100 - \text{humidity}\%)$$
6. **Astronomical Darkness Factor ($w_{\text{darkness}} = 0.05$)**:
   If Sun Altitude $h_{\text{sun}} \le -18^\circ \implies s_{\text{darkness}} = 100$.
   If $-18^\circ < h_{\text{sun}} \le 0^\circ \implies s_{\text{darkness}} = \max\left(0, \frac{-h_{\text{sun}}}{18^\circ} \times 100\right)$.
   If $h_{\text{sun}} > 0^\circ \implies s_{\text{darkness}} = 0$.

### Missing Factor Exclusions & Partial Scores
If any factor $i$ is missing/unavailable (e.g., offline weather failure), factor $i$ is excluded from both numerator and denominator. The resulting score is explicitly labelled `Partial` in the UI.

### Score Qualifiers
- $S \ge 80$: `EXCELLENT`
- $60 \le S < 80$: `GOOD`
- $40 \le S < 60$: `FAIR`
- $20 \le S < 40$: `POOR`
- $S < 20$: `OBSCURED`

### Best 30-Minute Stargazing Window Algorithm
1. Samples 30-minute time intervals across the astronomical darkness period ($h_{\text{sun}} \le -18^\circ$).
2. Evaluates average Sky Visibility Score $S_t$ for each 30-minute interval $t$.
3. Returns the interval $t^*$ that maximizes $S_t$.

---

## 10. Real-Horizon Terrain Occlusion & SRTM Ray-Marching

### Ray-Marching Formula with Earth Curvature & Atmospheric Refraction
For an observer at elevation $h_{\text{obs}}$ (meters) viewing along azimuth $\alpha$, the apparent terrain elevation angle $\theta_{\text{apparent}}(d)$ at distance $d$ (meters) with terrain height $H(d)$ is:

$$\Delta h = H(d) - h_{\text{obs}} - \frac{(1 - k) \cdot d^2}{2 R_{\text{earth}}}$$

$$\theta_{\text{apparent}}(d) = \arctan\left(\frac{\Delta h}{d}\right) \times \frac{180^\circ}{\pi}$$

where:
- $R_{\text{earth}} = 6,371,000\text{ meters}$ (Mean Earth radius)
- $k = 0.14$ (Standard terrestrial atmospheric refraction coefficient)

The terrain horizon elevation profile $E(\alpha)$ for azimuth $\alpha \in [0^\circ, 360^\circ)$ is the maximum apparent elevation angle along ray-march distance $d \in [100\text{m}, 50,000\text{m}]$:

$$E(\alpha) = \max_{d} \left( \theta_{\text{apparent}}(d) \right)$$

### User Skyline Trace Integration
When a user sweeps their phone along the visible skyline, measured elevation $\theta_{\text{trace}}(\alpha)$ is merged with DEM profile $E_{\text{DEM}}(\alpha)$ via element-wise maximum:

$$E_{\text{merged}}(\alpha) = \max\left( E_{\text{DEM}}(\alpha), \theta_{\text{trace}}(\alpha) \right)$$

### Domain Limits & Accuracy Disclaimer
> **TERRAIN PROFILE LIMITATIONS**: SRTM Digital Elevation Model (DEM) data reflects bare-earth topographic terrain and **contains no man-made buildings, structures, or vegetation/trees**. Occlusion precision depends on SRTM $1\text{ arc-second}$ raster resolution ($\sim 30\text{ meters}$).

### Solar Safety Rule
> **SOLAR SAFETY WARNING**: Never view or point optical sensors directly at the Sun without certified solar filters. Unfiltered solar observation causes instantaneous, irreversible eye injury and thermal camera sensor burn.

---

## 11. Hilal Crescent Visibility Criteria (Yallop 1998 & Odeh 2004)

### Astronomical Input Definitions at Sunset
At the exact moment of sunset:
- $ARCV$: Arc of Vision (Altitude difference between Moon and Sun in degrees, $ARCV = h_{\text{moon}} - h_{\text{sun}}$).
- $DAZ$: Relative Azimuth (Azimuth difference between Sun and Moon in degrees, $DAZ = |Az_{\text{moon}} - Az_{\text{sun}}|$).
- $ARCL$: Arc of Light (Elongation angle $\psi$ between Sun and Moon in degrees).
- $W$: Topocentric Crescent Width in arcminutes:
  $$W = \text{SD}_{\text{topo}} \cdot (1 - \cos ARCL) \times 60'$$
  where $\text{SD}_{\text{topo}}$ is topocentric semidiameter ($\approx 15.5'$).

### Yallop $q$-Test Criterion (HMNAO Technical Note 69, 1998)
Formula:
$$q = \frac{ARCV - (11.8371 - 6.3226 W + 0.7319 W^2 - 0.1018 W^3)}{10}$$

Categories:
- $q > +0.216$: **Category A** (Easily visible to naked eye)
- $+0.216 \ge q > -0.014$: **Category B** (Visible under perfect atmospheric conditions)
- $-0.160 \ge q > -0.232$: **Category D** (Requires optical aid only)
- $-0.232 \ge q > -0.293$: **Category E** (Not visible even with telescope)
- $q \le -0.293$: **Category F** (Below theoretical limit / impossible)

### Odeh Criterion (Experimental Astronomy 16, 2004)
Formula:
$$V = ARCV - (-0.1018 DAZ^2 + 0.017 DAZ + 5.597)$$

Categories:
- $V \ge 5.65$: **Category A** (Easily visible to naked eye)
- $2.00 \le V < 5.65$: **Category B** (Visible with optical aid)
- $V < 2.00$: **Category C** (Impossible / Below horizon)

### Religious Ruling Disclaimer
> **DISCLAIMER**: This calculation is an astronomical prediction of lunar visibility. It is **NOT** a religious ruling or official declaration. Final moon-sighting decisions rest exclusively with official local religious authorities.

---

## 12. SGP4 Orbital Propagation & Satellite Transit Geometry

### SGP4 Model Overview (Vallado et al., 2006)
SGP4 (Simplified General Perturbations Satellite Orbit Model 4) calculates the TEME (True Equator, Mean Equinox) position vector $\vec{r}(t)$ and velocity vector $\vec{v}(t)$ of Earth-orbiting satellites from NORAD Two-Line Element (TLE) sets, incorporating $J_2, J_3, J_4$ zonal geopotential harmonics and atmospheric drag factor $B^*$.

### TLE Expiration & Accuracy Thresholds
- **Fresh TLE Age ($\le 3\text{ days}$)**: Sub-kilometer position accuracy ($< 0.5\text{ km}$).
- **Acceptable TLE Age ($3\text{ to }14\text{ days}$)**: Orbital drift within $\le 5\text{ km}$; acceptable for general sky tracking.
- **Stale TLE Threshold ($> 14\text{ days}$)**: Orbital drift exceeds $> 25\text{ km}$. Displays explicit UI warning: **"TLE DATA STALE (>14d) — PASS PREDICTIONS DEGRADED"**.

### Satellite Estimated Apparent Magnitude Formula (McCants / Schaefer Standard Model)
For a satellite at slant range $R$ (kilometers), solar phase angle $\theta$, intrinsic standard magnitude $M_0$ (at $1000\text{km}$ range, $0^\circ$ phase):

$$M = M_0 + 5 \log_{10}\left(\frac{R}{1000}\right) - 2.5 \log_{10}\left( \frac{\sin \theta + (\pi - \theta)\cos \theta}{\pi} \right)$$

where $M_0 \approx -1.8$ for ISS (Zarya), $M_0 \approx +0.5$ for Tiangong (CSS).

### Sun / Moon Optical Disk Transit Condition
A satellite transits the disk of a celestial body (Sun or Moon) when its angular separation $\theta_{\text{separation}}$ from the center of the body is less than the angular radius $R_{\text{disk}}$ of the body:

$$\theta_{\text{separation}} = \arccos(\sin \delta_{\text{sat}} \sin \delta_{\text{body}} + \cos \delta_{\text{sat}} \cos \delta_{\text{body}} \cos(\alpha_{\text{sat}} - \alpha_{\text{body}})) \le R_{\text{disk}}$$

where $R_{\text{sun}} \approx 0.266^\circ = 16'$ and $R_{\text{moon}} \approx 0.25^\circ \dots 0.27^\circ$.

---

## 13. Mystery Sky Probabilistic Likelihood Model & Evidence Scoring

### Bayesian Likelihood Model
For an observed trajectory sample sequence $\{ (\alpha_i, \theta_i, t_i) \}_{i=1}^N$ with angular velocity $\omega$ ($^\circ/\text{s}$), track straightness $S_{\text{straight}} \in [0, 1]$, and blinking flag $B \in \{0, 1\}$:

1. **Angular Rate Likelihoods $L(\omega | C)$**:
   - **Fixed Star / Planet ($C_{\text{star}}$)**:
     $$L(\omega | C_{\text{star}}) = \exp\left( -\frac{\omega^2}{2 \sigma_{\text{star}}^2} \right), \quad \sigma_{\text{star}} = 0.05^\circ/\text{s}$$
   - **Satellite ($C_{\text{sat}}$)**:
     $$L(\omega | C_{\text{sat}}) = \exp\left( -\frac{(\omega - 0.5)^2}{2 \sigma_{\text{sat}}^2} \right), \quad \sigma_{\text{sat}} = 0.35^\circ/\text{s}$$
   - **Aircraft ($C_{\text{aircraft}}$)**:
     $$L(\omega | C_{\text{aircraft}}) = \exp\left( -\frac{(\omega - 0.8)^2}{2 \sigma_{\text{aircraft}}^2} \right), \quad \sigma_{\text{aircraft}} = 0.60^\circ/\text{s}$$

2. **Blinking Feature Weighting**:
   If $B = 1$ (blinking lights enabled):
   $$L(B=1 | C_{\text{aircraft}}) = 0.95, \quad L(B=1 | C_{\text{sat}}) = 0.02, \quad L(B=1 | C_{\text{star}}) = 0.05$$

3. **Normalized Evidence Score $S(C_k)$**:
   $$P(C_k | \text{Data}) \propto P(C_k) \cdot L(\text{Data} | C_k)$$
   $$S(C_k) = \text{round}\left( \frac{P(C_k | \text{Data})}{\sum_{j} P(C_j | \text{Data})} \times 100 \right)$$

### Insufficient Evidence Criteria
The engine returns `"Insufficient evidence, continue observing"` without making a hard classification if any condition holds:
1. $N < 3$ trajectory samples collected.
2. Orientation sensor confidence is `LOW`.
3. Top candidate evidence score fails to beat second candidate by $\Delta S \ge 15$ points.

---

## 14. Sensor Confidence v2 & Data Integrity Engine

### Sensor Confidence v2 Evaluation Criteria
The system confidence level $C \in \{\text{HIGH}, \text{MEDIUM}, \text{LOW}\}$ is evaluated dynamically based on four hardware metrics:

1. **Magnetometer Accuracy $Acc_{\text{mag}} \in \{0, 1, 2, 3\}$**:
   - Heading Uncertainty: $\sigma_{\text{heading}} = 1.5^\circ$ ($Acc=3$), $5.0^\circ$ ($Acc=2$), $15.0^\circ$ ($Acc=1$), $45.0^\circ$ ($Acc=0$).
2. **Geomagnetic Anomaly Delta $\Delta B$ ($\mu\text{T}$)**:
   $$\Delta B = \left| \|\vec{B}_{\text{measured}}\| - \|\vec{B}_{\text{expected}}\| \right|$$
   where $\|\vec{B}_{\text{expected}}\|$ is derived from `GeomagneticField(lat, lon, alt, t)`.
3. **Location Fix Age $Age_{\text{loc}}$ (seconds)**:
   $$Age_{\text{loc}} = \frac{t_{\text{now}} - t_{\text{fix}}}{1000}$$
4. **Gyroscope Motion Angular Rate $\omega_{\text{gyro}}$ ($^\circ/\text{s}$)**:
   $$\omega_{\text{gyro}} = \sqrt{\omega_x^2 + \omega_y^2 + \omega_z^2} \times \frac{180^\circ}{\pi}$$

### Confidence Level Assignment
- **`LOW` Confidence** (Triggered if ANY condition holds):
  - $Acc_{\text{mag}} = 0$
  - $\Delta B > 25.0\ \mu\text{T}$
  - $Age_{\text{loc}} > 300\text{ seconds}$
  - Pitch angle within $5^\circ$ of zenith ($\text{pitch} \ge 85^\circ$)
  - *Action*: AR Overlay Refusal (`"COMPASS UNCALIBRATED / LOW CONFIDENCE"` warning displayed).
- **`MEDIUM` Confidence** (Triggered if ANY condition holds):
  - $Acc_{\text{mag}} = 1$
  - $10.0\ \mu\text{T} < \Delta B \le 25.0\ \mu\text{T}$
  - $60\text{s} < Age_{\text{loc}} \le 300\text{s}$
  - $\omega_{\text{gyro}} > 45.0^\circ/\text{s}$
- **`HIGH` Confidence**:
  - $Acc_{\text{mag}} \ge 2$, $\Delta B \le 10.0\ \mu\text{T}$, $Age_{\text{loc}} \le 60\text{s}$, and $\omega_{\text{gyro}} \le 45.0^\circ/\text{s}$.

### GPS Jump Anomaly Detection (Haversine Velocity Check)
For consecutive GPS fixes $(P_1, t_1)$ and $(P_2, t_2)$:
$$d = \text{HaversineDistance}(P_1, P_2) \quad (\text{meters})$$
$$v_{\text{implied}} = \frac{d}{(t_2 - t_1) / 1000} \quad (\text{m/s})$$

If $v_{\text{implied}} > 300\text{ m/s}$ ($\sim 1080\text{ km/h}$) and $d > 500\text{ meters} \implies$ **GPS JUMP ANOMALY DETECTED** (Fix rejected as invalid).
