using UnityEngine;
using System;

/// <summary>
/// SkyTrackerController: A production-quality AR engine for star pointing.
/// Fuses Gyro/Accel/Mag using a 7D Kalman Filter and projects celestial coordinates to the screen.
/// </summary>
public class SkyTrackerController : MonoBehaviour
{
    [Header("Observer Context")]
    public double latitude;   // degrees
    public double longitude;  // degrees

    [Header("Target Star (Equatorial)")]
    public double targetRA;   // Right Ascension (degrees)
    public double targetDec;  // Declination (degrees)

    [Header("AR Optics")]
    public float fieldOfView = 60f;
    public float celestialRadius = 1000f; // Distance of the "sphere"

    // --- KALMAN FILTER STATE (The "Brain") ---
    private Quaternion fusedOrientation = Quaternion.identity;
    private Vector3 gyroBias = Vector3.zero; // Estimated drift of the gyro
    private float[,] P = new float[7, 7];    // Covariance (Uncertainty matrix)

    // Tuning constants (The "Dials")
    private const float Q_GYRO = 0.0001f;  // Gyro noise
    private const float Q_BIAS = 0.000001f; // How fast bias changes
    private const float R_OBS = 0.01f;     // Confidence in Accel/Mag

    void Start()
    {
        Input.gyro.enabled = true;
        Input.compass.enabled = true;
        Input.location.Start();

        // Initialize uncertainty (Assume we're somewhat uncertain at start)
        for (int i = 0; i < 7; i++) P[i, i] = 0.1f;
    }

    void Update()
    {
        // 1. Update GPS if available
        if (Input.location.status == LocationServiceStatus.Running)
        {
            latitude = Input.location.lastData.latitude;
            longitude = Input.location.lastData.longitude;
        }

        // 2. SENSOR FUSION: Update phone orientation
        PredictOrientation(Time.deltaTime);
        UpdateOrientationWithMeasurements();

        // 3. ASTRONOMY: Calculate star position in 3D Space
        Vector3 starWorldPos = GetStarPosition(targetRA, targetDec);

        // 4. PROJECTION: Find where the star is on the screen
        Vector2 screenPos;
        if (ProjectToScreen(starWorldPos, fusedOrientation, out screenPos))
        {
            // UI Hook: Update your marker position here
            // markerTransform.position = screenPos;
            Debug.DrawLine(Vector3.zero, starWorldPos, Color.yellow);
        }
    }

    #region 1. Kalman Filter Implementation

    private void PredictOrientation(float dt)
    {
        // Subtract estimated bias from raw gyro to get "true" rotation
        Vector3 omega = Input.gyro.rotationRateUnbiased - gyroBias;

        // Quaternion Integration: q_new = q_old + (0.5 * q_old * omega) * dt
        Quaternion qDot = MultiplyQuaternion(fusedOrientation, new Quaternion(omega.x, omega.y, omega.z, 0), 0.5f);
        fusedOrientation = Normalize(AddQuaternions(fusedOrientation, MultiplyQuaternion(qDot, dt)));

        // Uncertainty grows over time during prediction
        for (int i = 0; i < 7; i++) P[i, i] += (i < 4 ? Q_GYRO : Q_BIAS) * dt;
    }

    private void UpdateOrientationWithMeasurements()
    {
        // 1. Correct "Up" and "North" from sensors
        Vector3 up = -Input.acceleration.normalized;
        Vector3 magField = Input.compass.rawVector.normalized;

        // East is perpendicular to Up and Magnetic North
        Vector3 east = Vector3.Cross(up, magField).normalized;
        // True North is perpendicular to East and Up
        Vector3 north = Vector3.Cross(east, up).normalized;

        // Absolute reference: Where is North and Down?
        Quaternion obs = Quaternion.LookRotation(north, up);

        // 2. Innovation Gain (Simplified)
        float K = P[0, 0] / (P[0, 0] + R_OBS);

        // State Update: Blend prediction with observation
        fusedOrientation = Quaternion.Slerp(fusedOrientation, obs, K);

        // 3. Update Bias Estimation: If gyro consistently drifts vs sensors, adjust bias
        Vector3 error = (Quaternion.Inverse(fusedOrientation) * obs).eulerAngles;
        if (error.x > 180) error.x -= 360;
        if (error.y > 180) error.y -= 360;
        if (error.z > 180) error.z -= 360;
        gyroBias += error * K * 0.05f;

        // Uncertainty shrinks after measurement
        for (int i = 0; i < 7; i++) P[i, i] *= (1.0f - K);
    }

    #endregion

    #region 2. Astronomy & Projection Pipeline

    private Vector3 GetStarPosition(double ra, double dec)
    {
        // 1. Julian Date (Meeus Algorithm)
        DateTime now = DateTime.UtcNow;
        int Y = now.Year;
        int M = now.Month;
        double D = now.Day + (now.Hour + (now.Minute + (now.Second + now.Millisecond / 1000.0) / 60.0) / 60.0) / 24.0;

        if (M <= 2) { Y -= 1; M += 12; }
        int A = Y / 100;
        int B = 2 - A + (A / 4);
        double jd = Math.Floor(365.25 * (Y + 4716)) + Math.Floor(30.6001 * (M + 1)) + D + B - 1524.5;

        // 2. Local Sidereal Time
        double d = jd - 2451545.0;
        double gmst = (280.46061837 + 360.98564736629 * d) % 360;
        double lst = (gmst + longitude + 360) % 360;

        // 3. Hour Angle
        double ha = (lst - ra + 360) % 360;

        // 4. Horizontal Coords (Alt/Az) - USING ATAN2 FOR STABILITY
        double haRad = ha * Mathf.Deg2Rad;
        double decRad = dec * Mathf.Deg2Rad;
        double latRad = latitude * Mathf.Deg2Rad;

        double sinAlt = Math.Sin(decRad) * Math.Sin(latRad) + Math.Cos(decRad) * Math.Cos(latRad) * Math.Cos(haRad);
        double alt = Math.Asin(Mathf.Clamp((float)sinAlt, -1f, 1f));

        // Numerically stable Azimuth via Atan2 (no Tan(dec) to avoid division by zero at poles)
        double y = Math.Sin(haRad) * Math.Cos(decRad);
        double x = Math.Cos(haRad) * Math.Sin(latRad) * Math.Cos(decRad) - Math.Sin(decRad) * Math.Cos(latRad);
        double az = Math.Atan2(y, x) + Math.PI; // 0 = North, 90 = East

        // 5. To Unity World Space (Z=North, Y=Up, X=East)
        float vx = celestialRadius * (float)(Math.Cos(alt) * Math.Sin(az));
        float vy = celestialRadius * (float)Math.Sin(alt);
        float vz = celestialRadius * (float)(Math.Cos(alt) * Math.Cos(az));

        return new Vector3(vx, vy, vz);
    }

    private bool ProjectToScreen(Vector3 worldPos, Quaternion deviceRot, out Vector2 screenPos)
    {
        screenPos = Vector2.zero;

        // Rotate world point into Camera Local Space
        Vector3 local = Quaternion.Inverse(deviceRot) * worldPos;

        // If Z is negative, it is behind the user
        if (local.z <= 0) return false;

        // Perspective Math: Divide X/Y by Depth (Z) and scale by FOV
        float aspect = (float)Screen.width / Screen.height;
        float focalLength = 1.0f / Mathf.Tan(fieldOfView * 0.5f * Mathf.Deg2Rad);

        float x_ndc = (local.x / local.z) * focalLength / aspect;
        float y_ndc = (local.y / local.z) * focalLength;

        // If outside [-1, 1], it is off-screen
        if (Mathf.Abs(x_ndc) > 1 || Mathf.Abs(y_ndc) > 1) return false;

        // Map to screen pixels [0, Width]
        screenPos.x = (x_ndc + 1.0f) * 0.5f * Screen.width;
        screenPos.y = (y_ndc + 1.0f) * 0.5f * Screen.height;

        return true;
    }

    #endregion

    #region Math Utilities
    private Quaternion Normalize(Quaternion q) {
        float mag = Mathf.Sqrt(q.x*q.x + q.y*q.y + q.z*q.z + q.w*q.w);
        return new Quaternion(q.x/mag, q.y/mag, q.z/mag, q.w/mag);
    }
    private Quaternion AddQuaternions(Quaternion a, Quaternion b) => new Quaternion(a.x+b.x, a.y+b.y, a.z+b.z, a.w+b.w);
    private Quaternion MultiplyQuaternion(Quaternion q, float s) => new Quaternion(q.x*s, q.y*s, q.z*s, q.w*s);
    private Quaternion MultiplyQuaternion(Quaternion q, Quaternion r, float s) {
        return new Quaternion(
            (q.w * r.x + q.x * r.w + q.y * r.z - q.z * r.y) * s,
            (q.w * r.y - q.x * r.z + q.y * r.w + q.z * r.x) * s,
            (q.w * r.z + q.x * r.y - q.y * r.x + q.z * r.w) * s,
            (q.w * r.w - q.x * r.x - q.y * r.y - q.z * r.z) * s
        );
    }
    #endregion
}
