# NOVA Offline Sky Photo Solver Architecture & Specification

## 1. Approach Comparison & Decision

| Approach | Architecture | Offline Capability | Processing Latency | Accuracy / Reliability | Decision |
| :--- | :--- | :---: | :---: | :---: | :---: |
| **Server-Side Astrometry API** | Sends JPEG to cloud endpoint (Astrometry.net REST) | **NO (0%)** | $3\text{s} \dots 15\text{s}$ | High ($0.01^\circ$) | **REJECTED** (Violates NOVA offline requirement) |
| **On-Device Star Quad/Triangle Hashing** | Extracted star centroids hashed against BSC5 catalog quad index | **YES (100%)** | $< 250\text{ms}$ | High ($0.05^\circ$) | **ADOPTED** |

---

## 2. System Limits & Boundary Constraints

1. **Minimum Star Count ($N_{\text{min}} = 4$)**:
   At least 4 distinct star centroids are required to construct an invariant 4-star quad hash. If $N < 4$, the solver immediately returns `"Could not solve: Too few stars detected (minimum 4 required)"`.

2. **Maximum Residual Threshold ($\epsilon_{\text{max}} = 0.25^\circ$)**:
   The Root-Mean-Square (RMS) angular residual error between detected centroids and mapped catalog stars must not exceed $\epsilon_{\text{max}} = 0.25^\circ$ ($15\text{ arcminutes}$). If residual $> 0.25^\circ$, returns `"Could not solve: High fitting residual error"`.

3. **Ambiguity Score Gap ($\Delta S \ge 15$)**:
   The top candidate match score must exceed the second-best candidate match score by at least $\Delta S \ge 15$ confidence points. If $\Delta S < 15$, returns `"Could not solve: Ambiguous match"`.

4. **No-Guessing Guarantee**:
   The solver **never guesses** or returns low-confidence approximations. If any constraint fails, it returns `"Could not solve"`.

5. **EXIF FOV Hint Extraction**:
   Extracts EXIF $35\text{mm}$ equivalent focal length ($f\text{ mm}$) when available to constrain initial scale search bounds:
   $$FOV_{\text{approx}} = 2 \arctan\left(\frac{36.0}{2 f}\right) \times \frac{180^\circ}{\pi}$$

6. **Noise & Lens Distortion Handling**:
   Centroid intensity thresholding filters dead pixels and hot sensor noise. Radial lens distortion correction factor $k_1$ compensates for wide-angle camera distortion.

---

## 3. Plate Solving Execution Flow

```
┌────────────────────────┐      Extracted Centroids     ┌────────────────────────┐
│ Photo Import / EXIF    ├─────────────────────────────► Star Quad Generator     │
└────────────────────────┘                              └───────────┬────────────┘
                                                                    │ Quad Hashes
                                                        ┌───────────▼────────────┐
                                                        │ BSC5 Offline Index     │
                                                        └───────────┬────────────┘
                                                                    │ Candidate Match
                                                        ┌───────────▼────────────┐
                                                        │ Affine / RMS Fit Check │
                                                        └───────────┬────────────┘
                                                                    │ Verified RA/Dec
                                                        ┌───────────▼────────────┐
                                                        │ Save to Sky Memory     │
                                                        └────────────────────────┘
```
