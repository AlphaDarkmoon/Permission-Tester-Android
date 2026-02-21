package com.example.permissiontester.modules.base

import android.content.Context
import android.content.Intent
import androidx.fragment.app.FragmentActivity

/**
 * Base abstract class for all permission testing modules.
 * Each permission type should extend this class and implement its specific logic.
 */
abstract class BasePermissionModule(
    protected val context: Context,
    protected val activity: FragmentActivity
) {

    /**
     * Unique identifier for this permission module
     */
    abstract val id: String

    /**
     * Display name for the permission
     */
    abstract val displayName: String

    /**
     * Description of what this permission does
     */
    abstract val description: String

    /**
     * Icon resource ID for the permission
     */
    abstract val iconResId: Int

    /**
     * Check if the permission is currently granted/enabled
     */
    abstract fun isPermissionGranted(): Boolean

    /**
     * Request the permission from the user
     */
    abstract fun requestPermission()

    /**
     * Get the current status text to display
     */
    abstract fun getStatusText(): String

    /**
     * Get the status color (granted = green, denied = red, partial = orange)
     */
    abstract fun getStatusColor(): Int

    /**
     * Check if this permission has a detailed test activity
     */
    abstract fun hasTestActivity(): Boolean

    /**
     * Get the Intent to launch the test activity (if available)
     */
    abstract fun getTestActivityIntent(): Intent?

    /**
     * Handle permission result from activity result launcher
     */
    open fun onPermissionResult(granted: Boolean) {
        // Default implementation - override if needed
    }

    /**
     * Handle multiple permission results
     */
    open fun onPermissionsResult(results: Map<String, Boolean>) {
        // Default implementation - override if needed
    }

    /**
     * Clean up resources when module is no longer needed
     */
    open fun cleanup() {
        // Default implementation - override if needed
    }

    /**
     * Get additional information or help text
     */
    open fun getHelpText(): String? = null

    /**
     * Check if this permission is available on current device/API level
     */
    open fun isAvailable(): Boolean = true
}