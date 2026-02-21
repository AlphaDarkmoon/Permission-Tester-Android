package com.example.permissiontester.services

import android.content.Context
import com.example.permissiontester.config.PermissionResult

/**
 * Service interface for permission-related operations
 */
interface PermissionService {

    /**
     * Check if a single permission is granted
     */
    fun isPermissionGranted(context: Context, permission: String): Boolean

    /**
     * Check if multiple permissions are granted
     */
    fun arePermissionsGranted(context: Context, permissions: List<String>): Boolean

    /**
     * Request permissions from the user
     */
    fun requestPermissions(
        permissions: Array<String>,
        onResult: (Map<String, Boolean>) -> Unit
    )

    /**
     * Check if should show rationale for permission
     */
    fun shouldShowRationale(context: Context, permission: String): Boolean

    /**
     * Get detailed permission results
     */
    fun getPermissionResults(context: Context, permissions: List<String>): List<PermissionResult>
}

/**
 * Service for notification-related operations
 */
interface NotificationService {

    /**
     * Check if notification listener is enabled
     */
    fun isNotificationListenerEnabled(context: Context): Boolean

    /**
     * Check if notification posting is allowed
     */
    fun isNotificationPostingEnabled(context: Context): Boolean

    /**
     * Create notification channel (Android 8.0+)
     */
    fun createNotificationChannel(context: Context, channelId: String, channelName: String)

    /**
     * Check if notification channel is enabled
     */
    fun isNotificationChannelEnabled(context: Context, channelId: String): Boolean
}

/**
 * Service for accessibility-related operations
 */
interface AccessibilityService {

    /**
     * Check if accessibility service is enabled
     */
    fun isAccessibilityServiceEnabled(context: Context): Boolean

    /**
     * Get list of enabled accessibility services
     */
    fun getEnabledAccessibilityServices(context: Context): List<String>
}

/**
 * Service for Google Play Services operations
 */
interface GooglePlayService {

    /**
     * Check if Google Play Services is available
     */
    fun isGooglePlayServicesAvailable(context: Context): Boolean

    /**
     * Get Google Play Services version
     */
    fun getGooglePlayServicesVersion(context: Context): Int?
}

/**
 * Service for work profile detection
 */
interface WorkProfileService {

    /**
     * Check if app is running in work profile
     */
    fun isRunningInWorkProfile(context: Context): Boolean
}