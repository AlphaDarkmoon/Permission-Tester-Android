package com.example.permissiontester.modules

import android.content.Context
import androidx.fragment.app.FragmentActivity
import com.example.permissiontester.modules.accessibility.AccessibilityPermissionModule
import com.example.permissiontester.modules.base.BasePermissionModule
import com.example.permissiontester.modules.notification.NotificationPermissionModule
import com.example.permissiontester.modules.sms.SmsPermissionModule

/**
 * Registry for managing all permission modules
 */
object PermissionModuleRegistry {

    private val modules = mutableMapOf<String, BasePermissionModule>()

    /**
     * Initialize all permission modules for the given context and activity
     */
    fun initialize(context: Context, activity: FragmentActivity) {
        modules.clear()

        // Register all permission modules
        registerModule(SmsPermissionModule(context, activity))
        registerModule(NotificationPermissionModule(context, activity))
        registerModule(AccessibilityPermissionModule(context, activity))

        // Future modules can be added here:
        // registerModule(SmsRetrieverPermissionModule(context, activity))
        // registerModule(WorkProfilePermissionModule(context, activity))
        // registerModule(CameraPermissionModule(context, activity))
        // registerModule(LocationPermissionModule(context, activity))
    }

    /**
     * Register a permission module
     */
    private fun registerModule(module: BasePermissionModule) {
        modules[module.id] = module
    }

    /**
     * Get a permission module by ID
     */
    fun getModule(moduleId: String): BasePermissionModule? {
        return modules[moduleId]
    }

    /**
     * Get all registered permission modules
     */
    fun getAllModules(): List<BasePermissionModule> {
        return modules.values.toList()
    }

    /**
     * Get modules filtered by availability
     */
    fun getAvailableModules(): List<BasePermissionModule> {
        return modules.values.filter { it.isAvailable() }
    }

    /**
     * Check if a module exists
     */
    fun hasModule(moduleId: String): Boolean {
        return modules.containsKey(moduleId)
    }

    /**
     * Get the count of registered modules
     */
    fun getModuleCount(): Int {
        return modules.size
    }

    /**
     * Clean up all modules
     */
    fun cleanup() {
        modules.values.forEach { it.cleanup() }
        modules.clear()
    }
}