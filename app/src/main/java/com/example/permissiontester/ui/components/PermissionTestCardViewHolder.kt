package com.example.permissiontester.ui.components

import android.content.Intent
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.FragmentActivity
import androidx.recyclerview.widget.RecyclerView
import com.example.permissiontester.R
import com.example.permissiontester.modules.base.BasePermissionModule

/**
 * ViewHolder for individual permission test cards
 */
class PermissionTestCardViewHolder(
    itemView: View,
    private val activity: FragmentActivity
) : RecyclerView.ViewHolder(itemView) {

    private val ivPermissionIcon: ImageView = itemView.findViewById(R.id.ivPermissionIcon)
    private val tvPermissionTitle: TextView = itemView.findViewById(R.id.tvPermissionTitle)
    private val tvPermissionDescription: TextView = itemView.findViewById(R.id.tvPermissionDescription)
    private val tvPermissionStatus: TextView = itemView.findViewById(R.id.tvPermissionStatus)
    private val viewStatusIndicator: View = itemView.findViewById(R.id.viewStatusIndicator)
    private val btnRequestPermission: Button = itemView.findViewById(R.id.btnRequestPermission)
    private val btnTestPermission: Button = itemView.findViewById(R.id.btnTestPermission)

    private var permissionModule: BasePermissionModule? = null

    init {
        // Set up click listeners
        btnRequestPermission.setOnClickListener {
            permissionModule?.requestPermission()
        }

        btnTestPermission.setOnClickListener {
            permissionModule?.getTestActivityIntent()?.let { intent ->
                activity.startActivity(intent)
            }
        }

        // Make the entire card clickable
        itemView.setOnClickListener {
            permissionModule?.requestPermission()
        }
    }

    /**
     * Bind a permission module to this view holder
     */
    fun bind(permissionModule: BasePermissionModule) {
        this.permissionModule = permissionModule

        // Set basic information
        tvPermissionTitle.text = permissionModule.displayName
        tvPermissionDescription.text = permissionModule.description
        ivPermissionIcon.setImageResource(permissionModule.iconResId)

        // Update status
        updateStatus()

        // Configure test button
        if (permissionModule.hasTestActivity()) {
            btnTestPermission.visibility = View.VISIBLE
        } else {
            btnTestPermission.visibility = View.GONE
        }
    }

    /**
     * Update the permission status display
     */
    fun updateStatus() {
        permissionModule?.let { module ->
            tvPermissionStatus.text = getStatusText(module)
            viewStatusIndicator.setBackgroundColor(module.getStatusColor())

            // Update button text based on current state
            btnRequestPermission.text = if (module.isPermissionGranted()) {
                "Granted"
            } else {
                "Request"
            }
        }
    }

    /**
     * Get appropriate status text based on permission state
     */
    private fun getStatusText(module: BasePermissionModule): String {
        return when {
            module.isPermissionGranted() -> "Granted"
            else -> "Denied"
        }
    }
}