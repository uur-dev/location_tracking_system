package com.uur.usecase.locationtracker.presentation.ui

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.uur.usecase.locationtracker.R
import com.uur.usecase.locationtracker.databinding.LayoutActivityMainBinding
import com.uur.usecase.locationtracker.presentation.viewmodel.LocationUIState
import com.uur.usecase.locationtracker.presentation.viewmodel.LocationViewModel
import com.uur.usecase.locationtracker.utils.GpsHelper
import com.uur.usecase.locationtracker.utils.PermissionHelper
import com.uur.usecase.locationtracker.utils.ServiceHelper
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.Marker
import timber.log.Timber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: LayoutActivityMainBinding

    private val viewModel: LocationViewModel by viewModels()

    private var locationMarker: Marker? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!PermissionHelper.hasAllPermissions(this)) {
            startActivity(Intent(this, SplashActivity::class.java))
            finish()
            return
        }

        binding = LayoutActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupMap()
        setupButtons()
        observeState()

        if (ServiceHelper.isServiceRunning(this)) {
            viewModel.startTracking()
        }
    }

    private fun setupMap() {
        Configuration.getInstance().userAgentValue = packageName

        binding.mapView.apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(MAP_ZOOM_LEVEL)
            controller.setCenter(GeoPoint(DEFAULT_LATITUDE, DEFAULT_LONGITUDE))
        }
    }

    private fun setupButtons() {
        binding.btnStart.setOnClickListener {
            if (!GpsHelper.isGpsEnabled(this)) {
                viewModel.onGpsStateChanged(false)
                Toast.makeText(
                    this,
                    getString(R.string.gps_turn_on_message),
                    Toast.LENGTH_LONG
                ).show()
            } else {
                ServiceHelper.startLocationService(this)
                viewModel.startTracking()
                Toast.makeText(this, getString(R.string.service_started), Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnStop.setOnClickListener {
            ServiceHelper.stopLocationService(this)
            viewModel.stopTracking()
            Toast.makeText(this, getString(R.string.service_stopped), Toast.LENGTH_SHORT).show()
        }
    }

    private fun observeState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    updateUI(state)
                }
            }
        }
    }

    private fun updateUI(state: LocationUIState) {
        state.currentLocation?.let { location ->
            binding.tvLatitude.text = getString(R.string.latitude_format, location.latitude)
            binding.tvLongitude.text = getString(R.string.longitude_format, location.longitude)
            binding.tvAccuracy.text = getString(R.string.accuracy_format, location.accuracy.toInt())
            binding.tvLastUpdated.text = getString(R.string.updated_format, formatTime(location.timestamp))

            updateMapMarker(location.latitude, location.longitude)
        }

        binding.btnStart.isEnabled = !state.isTracking
        binding.btnStop.isEnabled = state.isTracking
        binding.tvLiveBadge.visibility = if (state.isTracking) View.VISIBLE else View.GONE

        state.errorMessage?.let { error ->
            Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
            viewModel.clearError()
        }

        if (state.isLoadingCache) {
            binding.tvLatitude.text = getString(R.string.label_latitude_loading)
            binding.tvLongitude.text = getString(R.string.label_longitude_loading)
        }
    }

    private fun updateMapMarker(lat: Double, lng: Double) {
        val geoPoint = GeoPoint(lat, lng)

        if (locationMarker == null) {
            locationMarker = Marker(binding.mapView).apply {
                title = getString(R.string.current_location_marker)
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            }
            binding.mapView.overlays.add(locationMarker)
            // Zoom in closer when we get the first location
            binding.mapView.controller.setZoom(MAP_ZOOM_LEVEL)
        }

        locationMarker?.position = geoPoint
        binding.mapView.controller.animateTo(geoPoint)
        binding.mapView.invalidate()
    }

    private fun formatTime(timestamp: Long): String {
        val sdf = SimpleDateFormat(TIME_FORMAT, Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    override fun onResume() {
        super.onResume()
        if (!PermissionHelper.hasAllPermissions(this)) {
            startActivity(Intent(this, SplashActivity::class.java))
            finish()
            return
        }
        binding.mapView.onResume()
        if (ServiceHelper.isServiceRunning(this)) {
            viewModel.startTracking()
        }
    }

    override fun onPause() {
        super.onPause()
        binding.mapView.onPause()
    }

    override fun onDestroy() {
        super.onDestroy()
        binding.mapView.onDetach()
    }

    companion object {
        private const val DEFAULT_LATITUDE = 24.8607
        private const val DEFAULT_LONGITUDE = 67.0011
        private const val MAP_ZOOM_LEVEL = 18.5
        private const val TIME_FORMAT = "HH:mm:ss"
    }
}
