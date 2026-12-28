package com.dualsession.manager

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

/**
 * This activity is installed in both profiles. DualSession in the personal
 * profile can ask CrossProfileApps to open this activity in the managed profile.
 * This instance then launches Roblox using the managed profile's own package/data
 * context, keeping the two Roblox logins separate.
 */
class ProfileSideActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val launchIntent = packageManager.getLaunchIntentForPackage(Roblox.PACKAGE_NAME)
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(launchIntent)
            finish()
            return
        }

        showRobloxMissingScreen()
    }

    private fun showRobloxMissingScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(36, 36, 36, 36)
        }
        root.addView(TextView(this).apply {
            text = "Roblox is not installed in this profile yet."
            textSize = 18f
            gravity = Gravity.CENTER
        })
        root.addView(Button(this).apply {
            text = "Try installing the existing Roblox app"
            setOnClickListener { installExistingRoblox() }
        })
        root.addView(Button(this).apply {
            text = "Open Roblox on Google Play"
            setOnClickListener {
                runCatching {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=${Roblox.PACKAGE_NAME}")))
                }.onFailure {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=${Roblox.PACKAGE_NAME}")))
                }
            }
        })
        setContentView(root)
    }

    private fun installExistingRoblox() {
        val dpm = getSystemService(DevicePolicyManager::class.java)
        val admin = android.content.ComponentName(this, DualSessionAdminReceiver::class.java)
        val installed = runCatching {
            dpm.installExistingPackage(admin, Roblox.PACKAGE_NAME)
        }.getOrElse {
            Toast.makeText(this, "Android did not allow automatic installation: ${it.message}", Toast.LENGTH_LONG).show()
            false
        }

        if (installed) {
            Toast.makeText(this, "Roblox installed in this profile. Reopen this screen.", Toast.LENGTH_LONG).show()
        } else {
            Toast.makeText(this, "Automatic install was unavailable. Install Roblox from Google Play in this profile.", Toast.LENGTH_LONG).show()
        }
    }
}
