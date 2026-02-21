package com.example.permissiontester

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import android.content.pm.PackageManager
import androidx.core.app.NotificationManagerCompat
import android.content.Intent
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import android.accessibilityservice.AccessibilityServiceInfo
import android.Manifest
import android.graphics.Color
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.common.ConnectionResult
import com.example.permissiontester.databinding.ActivityMainBinding
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.core.app.NotificationCompat
import android.widget.Toast
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.permissiontester.modules.PermissionModuleRegistry
import com.example.permissiontester.ui.components.PermissionTestAdapter

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var permissionManager: PermissionManager
    private lateinit var permissionAdapter: PermissionTestAdapter

    private val smsPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        updateSmsButtonState()
        updatePermissionStatuses()
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            postTestNotification()
        } else {
            Toast.makeText(this, "Notification permission denied", Toast.LENGTH_SHORT).show()
        }
        updatePermissionStatuses()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        permissionManager = PermissionManager(this)

        // Initialize the modular permission system
        initializePermissionModules()

        // Keep legacy permission launchers for backward compatibility
        // These will be removed once all modules handle their own permissions

        updateSmsButtonState()
        updateSmsRetrieverButtonState()
        updateWorkProfileBadge()
    }

    override fun onResume() {
        super.onResume()
        updateSmsButtonState()
        updateSmsRetrieverButtonState()
        updateWorkProfileBadge()
        updatePermissionStatuses()
    }

    private fun checkSmsPermission(): Boolean {
        return permissionManager.checkSmsPermission()
    }

    private fun requestSmsPermission() {
        smsPermissionLauncher.launch(arrayOf(
            Manifest.permission.READ_SMS,
            Manifest.permission.RECEIVE_SMS
        ))
    }

    private fun updateSmsButtonState() {
        // Note: SMS Reading now uses LinearLayout with TextView, so we update the container background
        // The actual permission request is handled by the arrow button
        if (checkSmsPermission()) {
            // Keep default background, permission is enabled
        } else {
            // Keep default background, permission is not enabled
        }
    }

    private fun checkNotificationListenerEnabled(): Boolean {
        return permissionManager.checkNotificationListenerEnabled()
    }

    private fun openNotificationListenerSettings() {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
        startActivity(intent)
    }

    private fun checkAccessibilityServiceEnabled(): Boolean {
        return permissionManager.checkAccessibilityServiceEnabled()
    }

    private fun openAccessibilitySettings() {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
        startActivity(intent)
    }

    private fun testNotificationPosting() {
        // Create notification channel first (required for Android 8.0+)
        permissionManager.createNotificationChannel()

        if (checkPostNotificationsPermission()) {
            postTestNotification()
        } else {
            // Check what specifically is blocking notifications
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val hasPermission = ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED

                if (!hasPermission) {
                    // Request permission for Android 13+
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else if (!NotificationManagerCompat.from(this).areNotificationsEnabled()) {
                    // Permission granted but notifications disabled at app level
                    Toast.makeText(
                        this,
                        "POST_NOTIFICATIONS granted but notifications blocked! Enable in app settings.",
                        Toast.LENGTH_LONG
                    ).show()
                    // Open app notification settings
                    openAppNotificationSettings()
                }
            } else if (!NotificationManagerCompat.from(this).areNotificationsEnabled()) {
                // Notifications disabled at app level (older Android)
                Toast.makeText(
                    this,
                    "Notifications blocked for this app! Enable in app settings.",
                    Toast.LENGTH_LONG
                ).show()
                openAppNotificationSettings()
            }
        }
    }

    private fun postTestNotification() {
        val channelId = "permission_tester_channel"

        // Check if channel exists and is properly configured
        if (!permissionManager.isNotificationChannelEnabled()) {
            val errorMsg = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                "Notification channel blocked or disabled! Check channel settings in system notification settings."
            } else {
                "Notification channel not created properly!"
            }
            Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show()
            return
        }

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Permission Test Notification")
            .setContentText("This tests notification posting with proper channels!")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(1, notification)

        Toast.makeText(this, "Test notification posted!", Toast.LENGTH_SHORT).show()
    }

    private fun openAppNotificationSettings() {
        val intent = Intent().apply {
            action = "android.settings.APP_NOTIFICATION_SETTINGS"
            putExtra("android.provider.extra.APP_PACKAGE", packageName)
        }
        startActivity(intent)
    }

    private fun checkPostNotificationsPermission(): Boolean {
        return permissionManager.checkPostNotificationsPermission()
    }

    private fun updateWorkProfileBadge() {
        val isWorkProfile = permissionManager.isRunningInWorkProfile()
        val badgeLayout = binding.layoutWorkProfileBadge
        val dotView = binding.viewWorkProfileDot
        val textView = binding.tvWorkProfileText

        if (isWorkProfile) {
            badgeLayout.visibility = View.VISIBLE
            dotView.setBackgroundResource(R.drawable.work_profile_dot_green)
            textView.text = "Work Profile Active"
        } else {
            badgeLayout.visibility = View.VISIBLE
            dotView.setBackgroundResource(R.drawable.work_profile_dot_red)
            textView.text = "Personal Profile"
        }
    }

    private fun checkGooglePlayServicesAvailable(): Boolean {
        return permissionManager.checkGooglePlayServicesAvailable()
    }

    private fun updateSmsRetrieverButtonState() {
        // Note: SMS Retriever API now uses LinearLayout with TextView, so we don't change appearance
        // The arrow button leads to the test activity which checks availability
        if (checkGooglePlayServicesAvailable()) {
            // Google Play Services available
        } else {
            // Google Play Services not available
        }
    }

    /**
     * Initialize the modular permission system
     */
    private fun initializePermissionModules() {
        // Initialize the permission module registry
        PermissionModuleRegistry.initialize(this, this)

        // Set up the RecyclerView for permission modules
        setupPermissionRecyclerView()

        // Load available permission modules
        loadPermissionModules()
    }

    /**
     * Set up the RecyclerView for displaying permission modules
     */
    private fun setupPermissionRecyclerView() {
        permissionAdapter = PermissionTestAdapter(this)
        binding.recyclerViewPermissions.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = permissionAdapter
        }
    }

    /**
     * Load and display available permission modules
     */
    private fun loadPermissionModules() {
        val availableModules = PermissionModuleRegistry.getAvailableModules()
        permissionAdapter.setPermissionModules(availableModules)
    }

    /**
     * Update the status of all permission modules in the UI
     */
    private fun updatePermissionStatuses() {
        permissionAdapter.updateAllStatuses()
    }
}