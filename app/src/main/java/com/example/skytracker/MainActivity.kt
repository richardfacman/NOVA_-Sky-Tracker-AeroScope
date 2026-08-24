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
    
    private val PERMISSION_REQUEST_CODE = 100
    private val viewModel: SkyViewModel by viewModels()
    
    private lateinit var sensorManager: SensorManager
    private lateinit var locationManager: LocationManager
    
    // UI References
    private lateinit var tvTime: TextView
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
    private lateinit var tonightContainer: android.view.View
    private lateinit var navContainer: android.view.View
    private lateinit var tvTonightList: TextView
    private lateinit var tvNavHdg: TextView
    private lateinit var btnNightMode: Button
    private lateinit var targetPanel: LinearLayout
    private lateinit var bottomNav: BottomNavigationView

    private var currentStarIndex = 0
    private var isNightMode = false
    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.US)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        locationManager = getSystemService(LOCATION_SERVICE) as LocationManager
        
        initUI()
        setupListeners()
        observeViewModel()
        checkPermissions()
        startTimeUpdates()
    }

    private fun initUI() {
        tvTime = findViewById<TextView>(R.id.tv_time)
        tvGpsStatus = findViewById<TextView>(R.id.tv_gps_status)
        tvSensorStatus = findViewById<TextView>(R.id.tv_sensor_status)
        btnNightMode = findViewById<Button>(R.id.btn_night_mode)
        tvHeadingCenter = findViewById<TextView>(R.id.tv_heading_center)
        tvTargetLabel = findViewById<TextView>(R.id.tv_target_label)
        tvTargetAz = findViewById<TextView>(R.id.tv_target_az)
        tvTargetAlt = findViewById<TextView>(R.id.tv_target_alt)
        tvLocation = findViewById<TextView>(R.id.tv_location)
        tvTrueHeadingLabel = findViewById<TextView>(R.id.tv_true_heading_label)
        tvMagneticLabel = findViewById<TextView>(R.id.tv_magnetic_label)
        skyRadar = findViewById<SkyRadarView>(R.id.sky_radar_view)
        tonightContainer = findViewById(R.id.tonight_container)
        navContainer = findViewById(R.id.nav_container)
        tvTonightList = findViewById(R.id.tv_tonight_list)
        tvNavHdg = findViewById(R.id.tv_nav_hdg)
        targetPanel = findViewById<LinearLayout>(R.id.target_panel)
        bottomNav = findViewById<BottomNavigationView>(R.id.bottom_nav)
    }

    private fun setupListeners() {
        btnNightMode.setOnClickListener {
            toggleNightMode()
        }
        
        targetPanel.setOnClickListener {
            currentStarIndex = (currentStarIndex + 1) % CelestialCatalog.STARS.size
            viewModel.selectTarget(CelestialCatalog.STARS[currentStarIndex].id)
        }

        targetPanel.setOnLongClickListener {
            viewModel.saveCurrentWaypoint("MARKER-${System.currentTimeMillis() % 1000}")
            true
        }

        bottomNav.setOnItemSelectedListener { item ->
            hideAllScreens()
            when (item.itemId) {
                R.id.nav_sky -> switchToSky()
                R.id.nav_targets -> showTargetsDialog()
                R.id.nav_tonight -> tonightContainer.visibility = android.view.View.VISIBLE
                R.id.nav_nav -> navContainer.visibility = android.view.View.VISIBLE
                R.id.nav_field -> toggleNightMode() 
            }
            true
        }
    }

    private fun hideAllScreens() {
        skyRadar.visibility = android.view.View.GONE
        tvHeadingCenter.visibility = android.view.View.GONE
        tonightContainer.visibility = android.view.View.GONE
        navContainer.visibility = android.view.View.GONE
    }

    private fun switchToSky() {
        skyRadar.visibility = android.view.View.VISIBLE
        tvHeadingCenter.visibility = android.view.View.VISIBLE
    }

    private fun showTargetsDialog() {
        // Star search dialog
    }

    private fun toggleNightMode() {
        isNightMode = !isNightMode
        val color = if (isNightMode) ContextCompat.getColor(this, R.color.astro_red) 
                    else ContextCompat.getColor(this, R.color.astro_cyan)
        
        val greenColor = if (isNightMode) ContextCompat.getColor(this, R.color.astro_red) 
                         else ContextCompat.getColor(this, R.color.astro_green)

        tvTime.setTextColor(color)
        tvHeadingCenter.setTextColor(color)
        tvTargetLabel.setTextColor(greenColor)
        tvGpsStatus.setTextColor(greenColor)
        tvTrueHeadingLabel.setTextColor(if (isNightMode) color else Color.GRAY)
        tvMagneticLabel.setTextColor(if (isNightMode) color else Color.GRAY)
        tvNavHdg.setTextColor(color)
        tvTonightList.setTextColor(if (isNightMode) color else Color.WHITE)
        
        // Target text always red in night mode for dark adaptation
        if (isNightMode) {
            tvTargetAz.setTextColor(color)
            tvTargetAlt.setTextColor(color)
            tvLocation.setTextColor(color)
        } else {
            tvTargetAz.setTextColor(Color.WHITE)
            tvTargetAlt.setTextColor(Color.WHITE)
            tvLocation.setTextColor(Color.WHITE)
        }
    }

    private fun observeViewModel() {
        viewModel.state.observe(this) { state ->
            tvGpsStatus.text = getString(R.string.gps_status_format, state.gpsStatus.name)
            tvGpsStatus.setTextColor(if (state.gpsStatus == GpsStatus.READY) 
                ContextCompat.getColor(this, R.color.astro_green) 
                else ContextCompat.getColor(this, R.color.astro_red))
                
            tvHeadingCenter.text = String.format(Locale.US, "%s %.1f°", state.cardinalDirection, state.trueHeading)
            tvNavHdg.text = String.format(Locale.US, "%.1f°", state.trueHeading)
            tvTrueHeadingLabel.text = String.format(Locale.US, "TRUE HDG: %.1f°", state.trueHeading)
            tvMagneticLabel.text = String.format(Locale.US, "MAG: %.1f°", state.magneticHeading)

            tvTargetLabel.text = "TARGET: ${state.selectedTarget}"
            if (state.isLocked) {
                tvTargetLabel.text = "TARGET LOCKED: ${state.selectedTarget}"
                tvTargetLabel.setTextColor(ContextCompat.getColor(this, R.color.astro_cyan))
            } else {
                tvTargetLabel.setTextColor(if (isNightMode) ContextCompat.getColor(this, R.color.astro_red) else ContextCompat.getColor(this, R.color.astro_green))
            }

            tvTargetAz.text = String.format(Locale.US, "AZ: %.1f° (ERR: %.1f°)", state.targetAzimuth, state.headingError)
            tvTargetAlt.text = String.format(Locale.US, "ALT: %.1f° (ERR: %.1f°)", state.targetAltitude, state.altitudeError)
            
            // Build Tonight's Best list
            val bestText = StringBuilder("TONIGHT'S BEST OBSERVATIONS\n\n")
            state.tonightBest.forEachIndexed { index, pair ->
                val star = pair.first
                val score = pair.second
                val desc = AstronomyEngine.getVisibilityDescriptor(score)
                bestText.append("${index + 1}. ${star.name} — $desc ($score/100)\n")
            }
            tvTonightList.text = bestText.toString()

            val statusColor = if (state.integrityWarning) ContextCompat.getColor(this, R.color.astro_red) else ContextCompat.getColor(this, R.color.white)
            
            val locationText = if (state.activeWaypoint.isNotEmpty()) {
                String.format(Locale.US, "WP: %s | DIST: %.0fm | BRG: %.0f°", 
                    state.activeWaypoint, state.waypointDistance, state.waypointBearing)
            } else {
                String.format(Locale.US, "LAT: %.4f  LON: %.4f  ID: %s", 
                    state.latitude, state.longitude, state.skyFingerprint)
            }
            
            tvLocation.text = locationText
            tvLocation.setTextColor(statusColor)
                
            val moonInfo = "MOON: ${state.moonPhaseName} (${(state.moonPhase * 100).toInt()}%)"
            tvSensorStatus.text = "CONF: ${state.sensorConfidence}% | $moonInfo"
            
            skyRadar.updateOrientation(state.trueHeading, state.pitch)
            skyRadar.updateMoon(state.moonAzimuth, state.moonAltitude)
            skyRadar.updateTarget(state.targetAzimuth, state.targetAltitude, state.isLocked)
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
        } catch (e: SecurityException) {
            // Handle appropriately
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
        if (missing.isNotEmpty()) ActivityCompat.requestPermissions(this, missing.toTypedArray(), PERMISSION_REQUEST_CODE)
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
