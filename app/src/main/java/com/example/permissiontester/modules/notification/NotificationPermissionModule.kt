package com.example.permissiontester.modules.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.example.permissiontester.R
import com.example.permissiontester.modules.base.BasePermissionModule
import com.example.permissiontester.services.NotificationService
import com.example.permissiontester.services.PermissionService
import com.example.permissiontester.services.impl.NotificationServiceImpl
import com.example.permissiontester.services.impl.PermissionServiceImpl

/**
 * Permission module for notification-related permissions
 * Handles both notification posting and notification listener service
 */
class NotificationPermissionModule(
    context: Context,
    activity: FragmentActivity
) : BasePermissionModule(context, activity) {

    private val permissionService: PermissionService = PermissionServiceImpl()
    private val notificationService: NotificationService = NotificationServiceImpl()

    override val id: String = "notification"
    override val displayName: String = "Notifications"
    override val description: String = "Post notifications and listen to system notifications"
    override val iconResId: Int = android.R.drawable.ic_dialog_info

    override fun isPermissionGranted(): Boolean {
        val canPostNotifications = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionService.isPermissionGranted(context, Manifest.permission.POST_NOTIFICATIONS)
        } else {
            true // No permission needed for older versions
        }

        val hasNotificationAccess = notificationService.isNotificationListenerEnabled(context)

        return canPostNotifications && hasNotificationAccess
    }

    override fun requestPermission() {
        // For notification posting permission (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            activity.requestPermissions(
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                NOTIFICATION_PERMISSION_REQUEST_CODE
            )
        }

        // For notification listener access, open settings
        openNotificationListenerSettings()
    }

    override fun getStatusText(): String {
        val canPost = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionService.isPermissionGranted(context, Manifest.permission.POST_NOTIFICATIONS)
        } else {
            true
        }

        val hasListenerAccess = notificationService.isNotificationListenerEnabled(context)

        return when {
            canPost && hasListenerAccess -> "Notification permissions granted"
            canPost && !hasListenerAccess -> "Can post notifications, listener access denied"
            !canPost && hasListenerAccess -> "Cannot post notifications, listener access granted"
            else -> "Notification permissions denied"
        }
    }

    override fun getStatusColor(): Int {
        val canPost = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

        val hasListenerAccess = NotificationManagerCompat.getEnabledListenerPackages(context)
            .contains(context.packageName)

        return when {
            canPost && hasListenerAccess -> android.graphics.Color.GREEN
            canPost || hasListenerAccess -> android.graphics.Color.YELLOW // Partial access
            else -> android.graphics.Color.RED
        }
    }

    override fun hasTestActivity(): Boolean = false

    override fun getTestActivityIntent(): Intent? = null

    override fun onPermissionResult(granted: Boolean) {
        if (granted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Permission granted, create notification channel
            createNotificationChannel()
        }
    }

    override fun getHelpText(): String {
        return "Notification permissions allow the app to show notifications and monitor system notifications. " +
               "Notification posting requires Android 13+ permission. Notification listener access must be enabled in system settings."
    }

    private fun openNotificationListenerSettings() {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
        activity.startActivity(intent)
    }

    private fun createNotificationChannel() {
        notificationService.createNotificationChannel(context, "permission_tester_channel", "Permission Tester Notifications")
    }

    companion object {
        private const val NOTIFICATION_PERMISSION_REQUEST_CODE = 1002
    }
}