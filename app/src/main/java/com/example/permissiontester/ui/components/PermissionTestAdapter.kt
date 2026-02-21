package com.example.permissiontester.ui.components

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.app.FragmentActivity
import androidx.recyclerview.widget.RecyclerView
import com.example.permissiontester.R
import com.example.permissiontester.modules.base.BasePermissionModule

/**
 * RecyclerView adapter for displaying permission test cards
 */
class PermissionTestAdapter(
    private val activity: FragmentActivity
) : RecyclerView.Adapter<PermissionTestCardViewHolder>() {

    private val permissionModules = mutableListOf<BasePermissionModule>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PermissionTestCardViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.permission_test_card, parent, false)
        return PermissionTestCardViewHolder(view, activity)
    }

    override fun onBindViewHolder(holder: PermissionTestCardViewHolder, position: Int) {
        val permissionModule = permissionModules[position]
        holder.bind(permissionModule)
    }

    override fun getItemCount(): Int = permissionModules.size

    /**
     * Set the list of permission modules to display
     */
    fun setPermissionModules(modules: List<BasePermissionModule>) {
        permissionModules.clear()
        permissionModules.addAll(modules)
        notifyDataSetChanged()
    }

    /**
     * Add a single permission module
     */
    fun addPermissionModule(module: BasePermissionModule) {
        permissionModules.add(module)
        notifyItemInserted(permissionModules.size - 1)
    }

    /**
     * Remove a permission module by ID
     */
    fun removePermissionModule(moduleId: String) {
        val index = permissionModules.indexOfFirst { it.id == moduleId }
        if (index != -1) {
            permissionModules.removeAt(index)
            notifyItemRemoved(index)
        }
    }

    /**
     * Update the status of a specific permission module
     */
    fun updatePermissionStatus(moduleId: String) {
        val index = permissionModules.indexOfFirst { it.id == moduleId }
        if (index != -1) {
            notifyItemChanged(index)
        }
    }

    /**
     * Update all permission statuses
     */
    fun updateAllStatuses() {
        notifyDataSetChanged()
    }

    /**
     * Get a permission module by ID
     */
    fun getPermissionModule(moduleId: String): BasePermissionModule? {
        return permissionModules.find { it.id == moduleId }
    }

    /**
     * Get all permission modules
     */
    fun getAllModules(): List<BasePermissionModule> {
        return permissionModules.toList()
    }

    /**
     * Clear all permission modules
     */
    fun clear() {
        val size = permissionModules.size
        permissionModules.clear()
        notifyItemRangeRemoved(0, size)
    }
}