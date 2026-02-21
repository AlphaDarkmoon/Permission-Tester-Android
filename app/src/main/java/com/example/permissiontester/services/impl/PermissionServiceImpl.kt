package com.example.permissiontester.services.impl

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.example.permissiontester.config.PermissionResult
import com.example.permissiontester.services.PermissionService

/**
 * Implementation of PermissionService
 */
class PermissionServiceImpl : PermissionService {

    override fun isPermissionGranted(context: Context, permission: String): Boolean {
        return ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    }

    override fun arePermissionsGranted(context: Context, permissions: List<String>): Boolean {
        return permissions.all { permission ->
            isPermissionGranted(context, permission)
        }
    }

    override fun requestPermissions(
        permissions: Array<String>,
        onResult: (Map<String, Boolean>) -> Unit
    ) {
        // This would typically be handled by Activity Result APIs
        // For now, we'll just return empty results as this is handled by the modules
        onResult(emptyMap())
    }

    override fun shouldShowRationale(context: Context, permission: String): Boolean {
        // This would need access to the Activity to check shouldShowRequestPermissionRationale
        // For now, return false as this is handled by the modules
        return false
    }

    override fun getPermissionResults(context: Context, permissions: List<String>): List<PermissionResult> {
        return permissions.map { permission ->
            val granted = isPermissionGranted(context, permission)
            PermissionResult(permission, granted)
        }
    }
}