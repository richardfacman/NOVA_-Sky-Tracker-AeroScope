package com.example.skytracker

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.material.bottomnavigation.BottomNavigationView
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity(), SensorEventListener, LocationListener {
    
    private val permissionRequestCode = 100
    private val viewModel: SkyViewModel by viewModels()
    
    private lateinit var sensorManager: SensorManager
    private lateinit var locationManager: LocationManager
    
    // UI References
    private lateinit var tvTime: TextView
    private lateinit var tvDemoBadge: TextView
    private lateinit var tvGpsStatus: TextView
    private lateinit var tvSensorStatus: TextView
    private lateinit var tvHeadingCenter: TextView
    private lateinit var tvTargetLabel: TextView
    private lateinit var tvTargetAz: TextView
    private lateinit var tvTargetAlt: TextView
    private lateinit var tvLocation: TextView
    private lateinit var tvTrueHeadingLabel: TextView
    private lateinit var tvMagneticLabel: TextView
    private lateinit var skyRadar: SkyRadarView
    private lateinit var tonightContainer: View
    private lateinit var navContainer: View
    private lateinit var targetsContainer: View
    private lateinit var targetsList: LinearLayout
    private lateinit var tvTonightList: TextView
    private lateinit var tvNavHdg: TextView
    private lateinit var tvNavDetails: TextView
    private lateinit var earthContainer: View
    private lateinit var satelliteContainer: View
    private lateinit var tvEarthStats: TextView
    private lateinit var tvSatelliteInfo: TextView
    private lateinit var btnNightMode: Button
    private lateinit var targetPanel: LinearLayout
    private lateinit var bottomNav: BottomNavigationView

    private var currentStarIndex = 0
    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.US)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        WaypointManager.init(applicationContext)
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        locationManager = getSystemService(LOCATION_SERVICE) as LocationManager
        
        initUI()
        setupListeners()
        populateTargetsList()
        observeViewModel()
        checkPermissions()
        startTimeUpdates()
    }

    private fun populateTargetsList() {
        CelestialCatalog.STARS.forEach { star ->
            val itemView = TextView(this).apply {
                text = getString(R.string.star_list_format, star.name, star.magnitude)
                textSize = 18f
                setTextColor(Color.WHITE)
                setPadding(32, 32, 32, 32)
                isClickable = true
                isFocusable = true
                val outValue = android.util.TypedValue()
                context.theme.resolveAttribute(android.R.attr.selectableItemBackground, outValue, true)
                setBackgroundResource(outValue.resourceId)
                
                setOnClickListener {
                    viewModel.selectTarget(star.id)
                    bottomNav.selectedItemId = R.id.nav_sky
                }
            }
            targetsList.addView(itemView)
        }
    }

    private fun initUI() {
        tvTime = findViewById(R.id.tv_time)
        tvDemoBadge = findViewById(R.id.tv_demo_badge)
        tvGpsStatus = findViewById(R.id.tv_gps_status)
        tvSensorStatus = findViewById(R.id.tv_sensor_status)
        btnNightMode = findViewById(R.id.btn_night_mode)
        tvHeadingCenter = findViewById(R.id.tv_heading_center)
        tvTargetLabel = findViewById(R.id.tv_target_label)
        tvTargetAz = findViewById(R.id.tv_target_az)
        tvTargetAlt = findViewById(R.id.tv_target_alt)
        tvLocation = findViewById(R.id.tv_location)
        tvTrueHeadingLabel = findViewById(R.id.tv_true_heading_label)
        tvMagneticLabel = findViewById(R.id.tv_magnetic_label)
        skyRadar = findViewById(R.id.sky_radar_view)
        tonightContainer = findViewById(R.id.tonight_container)
        navContainer = findViewById(R.id.nav_container)
        targetsContainer = findViewById(R.id.targets_container)
        targetsList = findViewById(R.id.targets_list)
        tvTonightList = findViewById(R.id.tv_tonight_list)
        tvNavHdg = findViewById(R.id.tv_nav_hdg)
        tvNavDetails = findViewById(R.id.tv_nav_details)
        earthContainer = findViewById(R.id.earth_container)
        tvEarthStats = findViewById(R.id.tv_earth_stats)
        satelliteContainer = findViewById(R.id.satellite_container)
        tvSatelliteInfo = findViewById(R.id.tv_satellite_info)
        targetPanel = findViewById(R.id.target_panel)
        bottomNav = findViewById(R.id.bottom_nav)
    }

    private fun setupListeners() {
        findViewById<View>(R.id.tv_title).setOnLongClickListener {
            viewModel.toggleDemoMode()
            true
        }

        btnNightMode.setOnClickListener {
            viewModel.cycleNightMode()
        }
        
        targetPanel.setOnClickListener {
            currentStarIndex = (currentStarIndex + 1) % CelestialCatalog.STARS.size
            viewModel.selectTarget(CelestialCatalog.STARS[currentStarIndex].id)
        }

        targetPanel.setOnLongClickListener {
            viewModel.saveCurrentObservation("Logged via Long-Click Gesture")
            viewModel.saveCurrentWaypoint("MARKER-${System.currentTimeMillis() % 1000}")
            true
        }

        bottomNav.setOnItemSelectedListener { item ->
            hideAllScreens()
            when (item.itemId) {
                R.id.nav_sky -> switchToSky()
                R.id.nav_targets -> targetsContainer.visibility = View.VISIBLE
                R.id.nav_tonight -> tonightContainer.visibility = View.VISIBLE
                R.id.nav_satellites -> satelliteContainer.visibility = View.VISIBLE
                R.id.nav_earth -> earthContainer.visibility = View.VISIBLE
                R.id.nav_nav -> navContainer.visibility = View.VISIBLE
            }
            true
        }
    }

    private fun hideAllScreens() {
        skyRadar.visibility = View.GONE
        tvHeadingCenter.visibility = View.GONE
        tonightContainer.visibility = View.GONE
        navContainer.visibility = View.GONE
        earthContainer.visibility = View.GONE
        targetsContainer.visibility = View.GONE
        satelliteContainer.visibility = View.GONE
    }

    private fun switchToSky() {
        skyRadar.visibility = View.VISIBLE
        tvHeadingCenter.visibility = View.VISIBLE
    }

    private fun observeViewModel() {
        viewModel.state.observe(this) { state ->
            if (state == null) return@observe
            
            tvDemoBadge.visibility = if (state.isDemoMode) View.VISIBLE else View.GONE
            updateNightModeUI(state.nightMode)
            
            tvGpsStatus.text = getString(R.string.gps_status_format, state.gpsStatus.name)
            tvGpsStatus.setTextColor(
                if (state.gpsStatus == GpsStatus.READY) {
                    ContextCompat.getColor(this, R.color.astro_green)
                } else {
                    ContextCompat.getColor(this, R.color.astro_red)
                }
            )
                
            tvHeadingCenter.text = String.format(Locale.US, "NOVA | %s %.1f° [%s]", state.cardinalDirection, state.trueHeading, state.confidenceLevel.name)
            tvNavHdg.text = String.format(Locale.US, "%.1f°", state.trueHeading)
            
            val navText = StringBuilder()
            navText.append("MAGNETIC: ${String.format(Locale.US, "%.1f°", state.magneticHeading)}\n")
            navText.append("DECLINATION: ${String.format(Locale.US, "%+.1f°", state.declination)}\n")
            navText.append("PITCH/ROLL: ${state.pitch.toInt()}° / ${state.roll.toInt()}°\n")
            navText.append("CONFIDENCE: ${state.sensorConfidenceScore}% (${state.confidenceReason})\n\n")
            if (state.activeWaypoint.isNotEmpty()) {
                navText.append("WAYPOINT: ${state.activeWaypoint}\n")
                navText.append("DIST/BRG: ${state.waypointDistance.toInt()}m / ${state.waypointBearing.toInt()}°")
            }
            tvNavDetails.text = navText.toString()
            
            tvTrueHeadingLabel.text = String.format(Locale.US, "TRUE HDG: %.1f°", state.trueHeading)
            tvMagneticLabel.text = String.format(Locale.US, "MAG: %.1f°", state.magneticHeading)

            // AI Sky Lens Target Card
            tvTargetLabel.text = getString(R.string.target_format, state.selectedTargetName)
            if (state.isLocked) {
                tvTargetLabel.text = getString(R.string.target_locked_format, state.selectedTargetName)
                tvTargetLabel.setTextColor(ContextCompat.getColor(this, R.color.astro_cyan))
            } else {
                val targetColor = if (state.nightMode != NightMode.DAY) {
                    ContextCompat.getColor(this, R.color.astro_red)
                } else {
                    ContextCompat.getColor(this, R.color.astro_green)
                }
                tvTargetLabel.setTextColor(targetColor)
            }

            tvTargetAz.text = String.format(Locale.US, "AZ: %.1f° (ERR: %.1f°)", state.targetAzimuth, state.headingError)
            tvTargetAlt.text = String.format(Locale.US, "ALT: %.1f° (ERR: %.1f°)", state.targetAltitude, state.altitudeError)
            
            // Build Tonight's Sky AI Story
            val bestText = StringBuilder("WHAT'S ABOVE YOU?\n")
            bestText.append("${state.homeSummaryText}\n\n")
            bestText.append("TONIGHT'S SKY FORECAST\n")
            bestText.append("${state.tonightSkyStory}\n")
            bestText.append("BEST WINDOW: ${state.bestObservationWindow}\n\n")

            bestText.append("ACTIVE MISSIONS (XP: ${state.currentXp} | Level ${state.userLevel})\n")
            state.activeMissions.take(3).forEach { mission ->
                val status = if (mission.isCompleted) "[COMPLETED]" else "[${mission.currentProgress}/${mission.targetCount}]"
                bestText.append("• ${mission.title} $status +${mission.xpReward}XP\n")
            }

            tvTonightList.text = bestText.toString()

            val statusColor = if (state.integrityWarning || state.nightMode != NightMode.DAY) ContextCompat.getColor(this, R.color.astro_red) else ContextCompat.getColor(this, R.color.white)
            
            val locationText = when {
                state.activeWaypoint.isNotEmpty() -> {
                    getString(
                        R.string.waypoint_format,
                        state.activeWaypoint,
                        state.waypointDistance,
                        state.waypointBearing
                    )
                }
                state.gpsStatus == GpsStatus.SEARCHING && state.latitude == 0.0 -> {
                    "LOCATION SEARCHING..."
                }
                else -> {
                    getString(
                        R.string.location_format,
                        state.latitude,
                        state.longitude,
                        state.skyFingerprint
                    )
                }
            }
            
            tvLocation.text = locationText
            tvLocation.setTextColor(statusColor)
                
            val moonInfo = getString(
                R.string.moon_info_format,
                state.moonPhaseName,
                state.moonIlluminationPercent
            )
            tvSensorStatus.text = getString(R.string.sensor_status_format, state.sensorConfidenceScore, moonInfo)
            
            skyRadar.updateOrientation(state.trueHeading, state.pitch)
            skyRadar.updateMoon(state.moonAzimuth, state.moonAltitude)
            skyRadar.updateTarget(state.targetAzimuth, state.targetAltitude, state.isLocked)
            skyRadar.updateStars(state.visibleStars)
            
            // Earth Intelligence & Overhead Aircraft
            val earthText = StringBuilder("EARTH-SKY & OVERHEAD INTELLIGENCE\n\n")
            earthText.append("SURFACE TEMP: ${state.surfaceTemp}°C\n")
            earthText.append("CLOUD COVER: ${state.cloudCover}%\n")
            earthText.append("BORTLE SCALE: Class ${state.bortleScaleCategory}\n")
            earthText.append("OVERHEAD AIRCRAFT: ${state.overheadAircraftCount} (AeroScope Feed)\n")
            state.overheadAircraftList.forEach { ac ->
                val tag = if (ac.isSimulated) "[SIMULATED]" else "[LIVE]"
                earthText.append("  • ${ac.callsign} (${ac.airline}) ${ac.altitudeFt}ft $tag\n")
            }
            earthText.append("\nTERRAIN ELEVATION: ${state.terrainElevation.toInt()}m\n")
            if (state.isTargetBlocked) {
                earthText.append("STATUS: TARGET BLOCKED BY TERRAIN")
            } else {
                earthText.append("STATUS: HORIZON CLEAR")
            }
            tvEarthStats.text = earthText.toString()

            // Satellite Intelligence
            val satText = StringBuilder("SATELLITE DETECTOR & HUNTER\n\n")
            satText.append("PRIMARY TARGET: ISS (ZARYA)\n")
            satText.append("STATUS: ${state.issStatus}\n")
            satText.append("POSITION: Alt ${state.issPosition.first.toInt()}° / Az ${state.issPosition.second.toInt()}°\n\n")
            satText.append("UPCOMING PASSES:\n")
            state.satellitePasses.forEach { pass ->
                val visTag = if (pass.isVisibleNow) "VISIBLE NOW" else "PASS AT ${pass.riseTime}"
                satText.append("  • ${pass.name} — $visTag (Peak ${pass.peakAltitudeDeg}°)\n")
            }
            tvSatelliteInfo.text = satText.toString()
        }
    }

    private fun updateNightModeUI(mode: NightMode) {
        btnNightMode.text = mode.name
        val accentColor = if (mode == NightMode.DAY) {
            ContextCompat.getColor(this, R.color.astro_cyan)
        } else {
            ContextCompat.getColor(this, R.color.astro_red)
        }

        tvTime.setTextColor(accentColor)
        tvHeadingCenter.setTextColor(accentColor)
        tvNavHdg.setTextColor(accentColor)
        
        tvTonightList.setTextColor(if (mode == NightMode.DAY) Color.WHITE else accentColor)
        tvSatelliteInfo.setTextColor(if (mode == NightMode.DAY) Color.WHITE else accentColor)
        tvEarthStats.setTextColor(if (mode == NightMode.DAY) ContextCompat.getColor(this, R.color.astro_cyan) else accentColor)
        
        if (mode != NightMode.DAY) {
            tvTargetAz.setTextColor(accentColor)
            tvTargetAlt.setTextColor(accentColor)
            tvLocation.setTextColor(accentColor)
        } else {
            tvTargetAz.setTextColor(Color.WHITE)
            tvTargetAlt.setTextColor(Color.WHITE)
            tvLocation.setTextColor(Color.WHITE)
        }
        
        if (mode == NightMode.ULTRA_DIM_RED) {
            findViewById<View>(R.id.sky_radar_view).alpha = 0.3f
        } else {
            findViewById<View>(R.id.sky_radar_view).alpha = 1.0f
        }
    }

    private fun startTimeUpdates() {
        val handler = Handler(Looper.getMainLooper())
        handler.post(object : Runnable {
            override fun run() {
                tvTime.text = timeFormat.format(Date())
                handler.postDelayed(this, 1000)
            }
        })
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> viewModel.updateAccelerometer(event.values)
            Sensor.TYPE_MAGNETIC_FIELD -> viewModel.updateMagnetometer(event.values)
        }
    }

    override fun onLocationChanged(location: Location) {
        viewModel.updateLocation(
            location.latitude, 
            location.longitude, 
            location.altitude, 
            location.accuracy
        )
    }

    override fun onResume() {
        super.onResume()
        registerSensors()
        registerLocation()
    }

    private fun registerSensors() {
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.also {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
        sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)?.also {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    private fun registerLocation() {
        try {
            if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 2000L, 1f, this)
            }
            if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 2000L, 1f, this)
            }
        } catch (_: SecurityException) {
            // Permission catch
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
        locationManager.removeUpdates(this)
    }

    private fun checkPermissions() {
        val permissions = arrayOf(Manifest.permission.CAMERA, Manifest.permission.ACCESS_FINE_LOCATION)
        val missing = permissions.filter { ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED }
        if (missing.isNotEmpty()) ActivityCompat.requestPermissions(this, missing.toTypedArray(), permissionRequestCode)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        if (sensor?.type == Sensor.TYPE_MAGNETIC_FIELD) {
            viewModel.updateMagneticAccuracy(accuracy)
        }
    }

    override fun onProviderEnabled(provider: String) {}
    override fun onProviderDisabled(provider: String) {}
    @Deprecated("Deprecated in Java")
    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
}
