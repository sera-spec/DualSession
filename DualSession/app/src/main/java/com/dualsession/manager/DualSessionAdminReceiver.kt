package com.dualsession.manager

import android.app.admin.DeviceAdminReceiver
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * Profile-owner receiver. Android calls this in the newly created managed profile
 * when provisioning finishes. The app then enables that profile and asks Android
 * to install the already-present Roblox package into it, if the system permits.
 */
class DualSessionAdminReceiver : DeviceAdminReceiver() {
    override fun onProfileProvisioningComplete(context: Context, intent: Intent) {
        super.onProfileProvisioningComplete(context, intent)

        val dpm = context.getSystemService(DevicePolicyManager::class.java)
        val admin = ComponentName(context, DualSessionAdminReceiver::class.java)

        try {
            dpm.setProfileName(admin, "DualSession")
            dpm.setProfileEnabled(admin)
            // Allow DualSession itself to request user-approved cross-profile launches.
            dpm.setCrossProfilePackages(admin, setOf(context.packageName))

            val installed = dpm.installExistingPackage(admin, Roblox.PACKAGE_NAME)
            Log.i(TAG, "Roblox installExistingPackage result=$installed")
        } catch (error: Exception) {
            Log.e(TAG, "Managed-profile setup completed, but Roblox could not be installed automatically", error)
        }
    }

    companion object {
        private const val TAG = "DualSessionAdmin"
    }
}
