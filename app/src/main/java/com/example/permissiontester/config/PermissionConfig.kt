package com.example.permissiontester.config

/**
 * Configuration data class for permission modules
 */
data class PermissionConfig(
    val id: String,
    val displayName: String,
    val description: String,
    val iconResId: Int,
    val requiredPermissions: List<String> = emptyList(),
    val minApiLevel: Int = 1,
    val testActivityClass: String? = null,
    val helpText: String? = null,
    val category: PermissionCategory = PermissionCategory.GENERAL
)

/**
 * Categories for organizing permissions
 */
enum class PermissionCategory {
    GENERAL,
    COMMUNICATION,
    SYSTEM,
    LOCATION,
    STORAGE,
    CAMERA,
    MICROPHONE,
    CONTACTS,
    CALENDAR,
    SENSORS
}

/**
 * Status of a permission check
 */
enum class PermissionStatus {
    GRANTED,
    DENIED,
    PARTIAL,
    UNAVAILABLE
}

/**
 * Result of a permission request
 */
data class PermissionResult(
    val permission: String,
    val granted: Boolean,
    val shouldShowRationale: Boolean = false
)