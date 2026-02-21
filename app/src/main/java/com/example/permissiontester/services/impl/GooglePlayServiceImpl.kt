package com.example.permissiontester.services.impl

import android.content.Context
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.common.ConnectionResult
import com.example.permissiontester.services.GooglePlayService

/**
 * Implementation of GooglePlayService
 */
class GooglePlayServiceImpl : GooglePlayService {

    override fun isGooglePlayServicesAvailable(context: Context): Boolean {
        return try {
            GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(context) == ConnectionResult.SUCCESS
        } catch (e: Exception) {
            false
        }
    }

    override fun getGooglePlayServicesVersion(context: Context): Int? {
        return try {
            GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(context)
        } catch (e: Exception) {
            null
        }
    }
}