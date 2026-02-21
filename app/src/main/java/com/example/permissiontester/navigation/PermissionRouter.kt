package com.example.permissiontester.navigation

import android.content.Context
import android.content.Intent
import androidx.fragment.app.FragmentActivity
import com.example.permissiontester.SmsReadingTestActivity
import com.example.permissiontester.SmsRetrieverTestActivity
import com.example.permissiontester.modules.base.BasePermissionModule

/**
 * Router for handling navigation to permission test activities
 */
object PermissionRouter {

    /**
     * Navigate to the test activity for a given permission module
     */
    fun navigateToTestActivity(context: Context, permissionModule: BasePermissionModule) {
        val intent = permissionModule.getTestActivityIntent()
        intent?.let {
            context.startActivity(it)
        }
    }

    /**
     * Navigate to a specific test activity by permission ID
     */
    fun navigateToTestActivity(context: Context, permissionId: String) {
        val intent = when (permissionId) {
            "sms" -> Intent(context, SmsReadingTestActivity::class.java)
            "smsretriever" -> Intent(context, SmsRetrieverTestActivity::class.java)
            // Add more test activities here as they are implemented
            else -> null
        }

        intent?.let {
            context.startActivity(it)
        }
    }

    /**
     * Get the test activity class name for a permission ID
     */
    fun getTestActivityClassName(permissionId: String): String? {
        return when (permissionId) {
            "sms" -> SmsReadingTestActivity::class.java.name
            "smsretriever" -> SmsRetrieverTestActivity::class.java.name
            else -> null
        }
    }

    /**
     * Check if a permission has a test activity available
     */
    fun hasTestActivity(permissionId: String): Boolean {
        return getTestActivityClassName(permissionId) != null
    }

    /**
     * Get all available test activities
     */
    fun getAvailableTestActivities(): Map<String, String> {
        return mapOf(
            "sms" to SmsReadingTestActivity::class.java.name,
            "smsretriever" to SmsRetrieverTestActivity::class.java.name
        )
    }
}