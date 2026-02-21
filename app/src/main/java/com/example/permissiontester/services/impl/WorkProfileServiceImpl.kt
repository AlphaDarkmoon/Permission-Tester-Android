package com.example.permissiontester.services.impl

import android.content.Context
import android.os.Build
import android.os.UserManager
import com.example.permissiontester.services.WorkProfileService

/**
 * Implementation of WorkProfileService
 */
class WorkProfileServiceImpl : WorkProfileService {

    override fun isRunningInWorkProfile(context: Context): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) { // API 30
                val userManager = context.getSystemService(UserManager::class.java)
                userManager.isManagedProfile
            } else {
                // For older versions, try to detect work profile through other means
                // This is a fallback that may not be 100% accurate
                false
            }
        } catch (e: SecurityException) {
            // Permission not granted (QUERY_USERS is protected)
            false
        } catch (e: Exception) {
            false
        }
    }
}