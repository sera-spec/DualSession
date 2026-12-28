package com.dualsession.manager

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Intent
import android.content.pm.CrossProfileApps
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var statusText: TextView
    private lateinit var setupButton: Button
    private lateinit var launchSecondButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildUi()
        refreshStatus()
    }

    override fun onResume() {
        super.onResume()
        if (::statusText.isInitialized) refreshStatus()
    }

    private fun buildUi() {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 28)
        }

        content.addView(TextView(this).apply {
            text = "DualSession"
            textSize = 30f
            setTypeface(typeface, Typeface.BOLD)
        })
        content.addView(TextView(this).apply {
            text = "Roblox dual-account launcher · Prototype 0.1"
            textSize = 14f
            setPadding(0, 4, 0, 20)
        })

        statusText = TextView(this).apply {
            textSize = 15f
            setPadding(16, 16, 16, 16)
            setBackgroundColor(0xFFECEFF1.toInt())
        }
        content.addView(statusText)

        setupButton = button("1. Create the second Android profile") {
            provisionManagedProfile()
        }
        content.addView(setupButton)

        content.addView(button("2. Open Roblox in this (personal) profile") {
            openRobloxHere()
        })

        launchSecondButton = button("3. Launch the second Roblox account") {
            launchRobloxInManagedProfile()
        }
        content.addView(launchSecondButton)

        content.addView(button("Request cross-profile launch permission") {
            requestCrossProfilePermission()
        })

        content.addView(button("Open Android split-screen instructions") {
            showSplitInstructions()
        })

        content.addView(TextView(this).apply {
            text = "Important: DualSession does not virtualize Roblox or bypass Roblox security. It uses Android's managed-profile feature. If Samsung or Android refuses to create a second profile, this app cannot force one."
            textSize = 13f
            setPadding(0, 20, 0, 8)
        })

        val scroll = ScrollView(this).apply { addView(content) }
        setContentView(scroll)
    }

    private fun button(label: String, action: () -> Unit): Button = Button(this).apply {
        text = label
        isAllCaps = false
        setOnClickListener { action() }
        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        params.topMargin = dp(10)
        layoutParams = params
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun refreshStatus() {
        val crossProfile = getSystemService(CrossProfileApps::class.java)
        val profiles = runCatching { crossProfile.targetUserProfiles }.getOrDefault(emptyList())
        val hasManagedProfile = profiles.isNotEmpty()
        val canInteract = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            runCatching { crossProfile.canInteractAcrossProfiles() }.getOrDefault(false)
        } else {
            hasManagedProfile
        }

        statusText.text = buildString {
            append("Profile status: ")
            append(if (hasManagedProfile) "managed profile detected" else "no managed profile detected")
            append("\nCross-profile launch: ")
            append(if (canInteract) "allowed" else "permission not granted")
            append("\nRoblox in this profile: ")
            append(if (packageManager.getLaunchIntentForPackage(Roblox.PACKAGE_NAME) != null) "detected" else "not detected")
            append("\n\nIf setup succeeds, Android should show a second DualSession icon with a work-profile badge. The second Roblox copy uses data stored in that profile.")
        }
        launchSecondButton.isEnabled = hasManagedProfile
        if (!hasManagedProfile) {
            launchSecondButton.alpha = 0.55f
        } else {
            launchSecondButton.alpha = 1f
        }
    }

    private fun provisionManagedProfile() {
        val dpm = getSystemService(DevicePolicyManager::class.java)
        if (dpm.isProfileOwnerApp(packageName)) {
            Toast.makeText(this, "This app is already running as the profile owner.", Toast.LENGTH_LONG).show()
            return
        }

        val admin = ComponentName(this, DualSessionAdminReceiver::class.java)
        val intent = Intent(DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE).apply {
            putExtra(DevicePolicyManager.EXTRA_PROVISIONING_DEVICE_ADMIN_COMPONENT_NAME, admin)
        }

        if (intent.resolveActivity(packageManager) == null) {
            Toast.makeText(this, "This device does not expose Android managed-profile provisioning.", Toast.LENGTH_LONG).show()
            return
        }

        runCatching { startActivityForResult(intent, REQUEST_PROVISION) }
            .onFailure {
                Toast.makeText(this, "Profile setup could not start: ${it.message}", Toast.LENGTH_LONG).show()
            }
    }

    private fun openRobloxHere() {
        val intent = packageManager.getLaunchIntentForPackage(Roblox.PACKAGE_NAME)
        if (intent == null) {
            Toast.makeText(this, "Roblox is not installed in this profile.", Toast.LENGTH_LONG).show()
            return
        }
        startActivity(intent)
    }

    private fun launchRobloxInManagedProfile() {
        val crossProfile = getSystemService(CrossProfileApps::class.java)
        val profiles = runCatching { crossProfile.targetUserProfiles }.getOrDefault(emptyList())
        if (profiles.isEmpty()) {
            Toast.makeText(this, "No managed profile is available. Create the second profile first.", Toast.LENGTH_LONG).show()
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && !crossProfile.canInteractAcrossProfiles()) {
            requestCrossProfilePermission()
            return
        }

        val component = ComponentName(this, ProfileSideActivity::class.java)
        runCatching {
            crossProfile.startMainActivity(component, profiles.first())
        }.onFailure {
            Toast.makeText(this, "Android blocked the cross-profile launch: ${it.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun requestCrossProfilePermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            Toast.makeText(this, "Cross-profile launch requires Android 11 or newer.", Toast.LENGTH_LONG).show()
            return
        }
        val crossProfile = getSystemService(CrossProfileApps::class.java)
        if (crossProfile.canInteractAcrossProfiles()) {
            Toast.makeText(this, "Cross-profile launch permission is already allowed.", Toast.LENGTH_LONG).show()
            return
        }
        if (!crossProfile.canRequestInteractAcrossProfiles()) {
            Toast.makeText(this, "Android has not made cross-profile consent available. Check that the managed profile is active and DualSession is installed in both profiles.", Toast.LENGTH_LONG).show()
            return
        }
        runCatching {
            startActivity(crossProfile.createRequestInteractAcrossProfilesIntent())
        }.onFailure {
            Toast.makeText(this, "Android could not open the permission request: ${it.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun showSplitInstructions() {
        val text = "To put both Roblox clients on screen:\n\n1. Open Roblox in your personal profile.\n2. Open Recent Apps.\n3. Tap the Roblox icon and choose Open in split screen view.\n4. Choose DualSession as the second app.\n5. Tap 'Launch the second Roblox account'.\n\nIf the game refuses split-screen or pauses in the background, DualSession cannot override that app-level or system-level behavior."
        android.app.AlertDialog.Builder(this)
            .setTitle("Split-screen setup")
            .setMessage(text)
            .setPositiveButton("OK", null)
            .show()
    }

    companion object {
        private const val REQUEST_PROVISION = 5001
    }
}
