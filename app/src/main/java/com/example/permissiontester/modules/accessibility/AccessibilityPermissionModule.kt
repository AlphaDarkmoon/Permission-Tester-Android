package com.example.permissiontester.modules.accessibility

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import android.accessibilityservice.AccessibilityServiceInfo
import androidx.fragment.app.FragmentActivity
import com.example.permissiontester.R
import com.example.permissiontester.modules.base.BasePermissionModule
import com.example.permissiontester.services.AccessibilityService
import com.example.permissiontester.services.impl.AccessibilityServiceImpl

/**
 * Permission module for accessibility service
 */
class AccessibilityPermissionModule(
    context: Context,
    activity: FragmentActivity
) : BasePermissionModule(context, activity) {

    private val accessibilityService: AccessibilityService = AccessibilityServiceImpl()

    override val id: String = "accessibility"
    override val displayName: String = "Accessibility Service"
    override val description: String = "Access accessibility features and services"
    override val iconResId: Int = android.R.drawable.ic_menu_view

    override fun isPermissionGranted(): Boolean {
        return accessibilityService.isAccessibilityServiceEnabled(context)
    }

    override fun requestPermission() {
        openAccessibilitySettings()
    }

    override fun getStatusText(): String {
        return if (isPermissionGranted()) {
            "Accessibility service enabled"
        } else {
            "Accessibility service disabled"
        }
    }

    override fun getStatusColor(): Int {
        return if (isPermissionGranted()) {
            android.graphics.Color.GREEN
        } else {
            android.graphics.Color.RED
        }
    }

    override fun hasTestActivity(): Boolean = false

    override fun getTestActivityIntent(): Intent? = null

    override fun getHelpText(): String {
        return "Accessibility service permissions allow the app to interact with system accessibility features. " +
               "This service must be enabled in system accessibility settings for the app to function properly."
    }

    private fun openAccessibilitySettings() {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
        activity.startActivity(intent)
    }
}