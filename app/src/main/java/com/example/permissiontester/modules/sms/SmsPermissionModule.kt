package com.example.permissiontester.modules.sms

import android.Manifest
import android.content.Context
import android.content.Intent
import androidx.fragment.app.FragmentActivity
import com.example.permissiontester.R
import com.example.permissiontester.SmsReadingTestActivity
import com.example.permissiontester.modules.base.BasePermissionModule
import com.example.permissiontester.services.PermissionService
import com.example.permissiontester.services.impl.PermissionServiceImpl

/**
 * Permission module for SMS reading and receiving permissions
 */
class SmsPermissionModule(
    context: Context,
    activity: FragmentActivity
) : BasePermissionModule(context, activity) {

    private val permissionService: PermissionService = PermissionServiceImpl()

    override val id: String = "sms"
    override val displayName: String = "SMS Access"
    override val description: String = "Read and receive SMS messages"
    override val iconResId: Int = android.R.drawable.ic_dialog_email

    private val requiredPermissions = arrayOf(
        Manifest.permission.READ_SMS,
        Manifest.permission.RECEIVE_SMS
    )

    override fun isPermissionGranted(): Boolean {
        return permissionService.arePermissionsGranted(context, requiredPermissions.toList())
    }

    override fun requestPermission() {
        activity.requestPermissions(requiredPermissions, SMS_PERMISSION_REQUEST_CODE)
    }

    override fun getStatusText(): String {
        return when {
            isPermissionGranted() -> "SMS permissions granted"
            else -> "SMS permissions denied"
        }
    }

    override fun getStatusColor(): Int {
        return if (isPermissionGranted()) {
            android.graphics.Color.GREEN
        } else {
            android.graphics.Color.RED
        }
    }

    override fun hasTestActivity(): Boolean = true

    override fun getTestActivityIntent(): Intent? {
        return Intent(context, SmsReadingTestActivity::class.java)
    }

    override fun onPermissionsResult(results: Map<String, Boolean>) {
        // Handle permission results if needed
        val allGranted = results.values.all { it }
        if (allGranted) {
            // Permissions granted - could trigger UI updates
        }
    }

    override fun getHelpText(): String {
        return "SMS permissions allow the app to read your text messages and be notified when new messages arrive. " +
               "This is required for SMS-based verification and messaging features."
    }

    companion object {
        private const val SMS_PERMISSION_REQUEST_CODE = 1001
    }
}