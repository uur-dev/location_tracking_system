package com.uur.usecase.locationtracker.presentation.ui

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.uur.usecase.locationtracker.databinding.ActivitySplashBinding
import com.uur.usecase.locationtracker.utils.PermissionHelper

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val locationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        if (locationGranted) {
            checkBackgroundPermission()
        } else {
            showSettingsButton()
        }
    }

    private val backgroundPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        if (PermissionHelper.hasBackgroundPermission(this)) {
            checkNotificationPermission()
        } else {
            showSettingsButton()
        }
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ ->
        navigateToMain()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupButtons()
    }

    override fun onResume() {
        super.onResume()
        checkAndNavigate()
    }

    private fun setupButtons() {
        binding.btnAllow.setOnClickListener {
            requestPermissions()
        }

        binding.btnSettings.setOnClickListener {
            openAppSettings()
        }
    }

    private fun checkAndNavigate() {
        if (PermissionHelper.hasAllPermissions(this)) {
            checkNotificationPermission()
        }
    }

    private fun requestPermissions() {
        if (!PermissionHelper.hasLocationPermission(this)) {
            permissionLauncher.launch(PermissionHelper.LOCATION_PERMISSIONS)
        } else if (!PermissionHelper.hasBackgroundPermission(this)) {
            checkBackgroundPermission()
        } else {
            checkNotificationPermission()
        }
    }

    private fun checkBackgroundPermission() {
        if (!PermissionHelper.hasBackgroundPermission(this)) {
            val bgPermission = PermissionHelper.BACKGROUND_PERMISSION_STR
            if (bgPermission != null) {
                backgroundPermissionLauncher.launch(arrayOf(bgPermission))
            } else {
                checkNotificationPermission()
            }
        } else {
            checkNotificationPermission()
        }
    }

    private fun checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(
                    Manifest.permission.POST_NOTIFICATIONS
                )
            } else {
                navigateToMain()
            }
        } else {
            navigateToMain()
        }
    }

    private fun showSettingsButton() {
        binding.btnSettings.visibility = View.VISIBLE
    }

    private fun openAppSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
        }
        startActivity(intent)
    }

    private fun navigateToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}