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

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var permissionManager: PermissionManager

    private val smsPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        updateSmsButtonState()
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            postTestNotification()
        } else {
            Toast.makeText(this, "Notification permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        permissionManager = PermissionManager(this)

        binding.btnNotificationListener.setOnClickListener {
            openNotificationListenerSettings()
        }

        binding.btnAccessibilityService.setOnClickListener {
            openAccessibilitySettings()
        }

        binding.btnNotificationPosting.setOnClickListener {
            testNotificationPosting()
        }

        // Arrow button click listeners for testing screens
        binding.btnSmsReadingArrow.setOnClickListener {
            val intent = Intent(this, SmsReadingTestActivity::class.java)
            startActivity(intent)
        }

        binding.btnSmsRetrieverArrow.setOnClickListener {
            val intent = Intent(this, SmsRetrieverTestActivity::class.java)
            startActivity(intent)
        }

        updateSmsButtonState()
        updateNotificationButtonState()
        updateAccessibilityButtonState()
        updateSmsRetrieverButtonState()
        updateWorkProfileBadge()
    }

    override fun onResume() {
        super.onResume()
        updateSmsButtonState()
        updateNotificationButtonState()
        updateAccessibilityButtonState()
        updateSmsRetrieverButtonState()
        updateWorkProfileBadge()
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

    private fun updateNotificationButtonState() {
        if (checkNotificationListenerEnabled()) {
            binding.btnNotificationListener.setBackgroundColor(Color.parseColor("#FF4CAF50")) // green
            binding.btnNotificationListener.text = "Enabled"
        } else {
            binding.btnNotificationListener.setBackgroundColor(Color.parseColor("#FF9E9E9E")) // gray
            binding.btnNotificationListener.text = "Notification Listener"
        }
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

    private fun updateAccessibilityButtonState() {
        if (checkAccessibilityServiceEnabled()) {
            binding.btnAccessibilityService.setBackgroundColor(Color.parseColor("#FF4CAF50")) // green
            binding.btnAccessibilityService.text = "Enabled"
        } else {
            binding.btnAccessibilityService.setBackgroundColor(Color.parseColor("#FF9E9E9E")) // gray
            binding.btnAccessibilityService.text = "Accessibility Service"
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
}