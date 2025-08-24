package com.ultimate.screenlock

import android.app.Activity
import android.app.ActivityManager
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var devicePolicyManager: DevicePolicyManager
    private lateinit var adminComponent: ComponentName
    private lateinit var passwordInput: EditText
    private lateinit var unlockButton: Button
    private lateinit var statusText: TextView
    
    private val correctPassword = "0000" // Parol
    private var isLocked = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        // Initialize components
        initializeComponents()
        
        // Setup UI
        setupUI()
        
        // Enable ultimate lock
        enableUltimateLock()
        
        // Start services
        startLockServices()
    }

    private fun initializeComponents() {
        devicePolicyManager = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        adminComponent = ComponentName(this, DeviceAdminReceiver::class.java)
        
        passwordInput = findViewById(R.id.passwordInput)
        unlockButton = findViewById(R.id.unlockButton)
        statusText = findViewById(R.id.statusText)
    }

    private fun setupUI() {
        // Full screen setup
        setupFullScreen()
        
        // Button click listener
        unlockButton.setOnClickListener {
            checkPassword()
        }
        
        // Update status
        updateStatus()
    }

    private fun setupFullScreen() {
        // Hide system UI
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        )
        
        // Window flags
        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN or
            WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD or
            WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
            WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON,
            WindowManager.LayoutParams.FLAG_FULLSCREEN or
            WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD or
            WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
            WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
        )
        
        // Keep screen on
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    private fun enableUltimateLock() {
        // Check and request device admin
        if (!devicePolicyManager.isAdminActive(adminComponent)) {
            requestDeviceAdmin()
        } else {
            enableKioskMode()
        }
        
        // Request overlay permission
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!Settings.canDrawOverlays(this)) {
                requestOverlayPermission()
            }
        }
    }

    private fun requestDeviceAdmin() {
        val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
        intent.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent)
        intent.putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, 
            "Bu ilova telefon xavfsizligi uchun admin huquqlariga muhtoj")
        startActivityForResult(intent, REQUEST_CODE_ENABLE_ADMIN)
    }

    private fun requestOverlayPermission() {
        val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION)
        intent.data = Uri.parse("package:$packageName")
        startActivityForResult(intent, REQUEST_CODE_OVERLAY_PERMISSION)
    }

    private fun enableKioskMode() {
        try {
            if (devicePolicyManager.isDeviceOwnerApp(packageName)) {
                // Device Owner mode - eng kuchli
                enableDeviceOwnerMode()
            } else {
                // Regular admin mode
                enableRegularLockMode()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun enableDeviceOwnerMode() {
        try {
            // Lock task packages
            devicePolicyManager.setLockTaskPackages(adminComponent, arrayOf(packageName))
            
            // Start lock task
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                startLockTask()
            }
            
            // Hide system apps
            hideSystemApps()
            
            // Add user restrictions
            addUserRestrictions()
            
            statusText.text = "DEVICE OWNER MODE ACTIVE - 99% NAZORAT"
            
        } catch (e: Exception) {
            e.printStackTrace()
            statusText.text = "Device Owner mode xatosi: ${e.message}"
        }
    }

    private fun enableRegularLockMode() {
        // Regular lock mode
        statusText.text = "ADMIN MODE ACTIVE - 80% NAZORAT"
    }

    private fun hideSystemApps() {
        try {
            val appsToHide = arrayOf(
                "com.android.settings",           // Settings
                "com.android.launcher3",         // Launcher
                "com.google.android.apps.nexuslauncher", // Pixel Launcher
                "com.android.vending",           // Play Store
                "com.android.chrome",            // Chrome
                "com.android.systemui"           // System UI (dangerous!)
            )
            
            for (app in appsToHide) {
                try {
                    devicePolicyManager.setApplicationHidden(adminComponent, app, true)
                } catch (e: Exception) {
                    // Some apps might not be hideable
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun addUserRestrictions() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                // Factory reset bloklash
                devicePolicyManager.addUserRestriction(adminComponent, "no_factory_reset")
                
                // Safe mode bloklash
                devicePolicyManager.addUserRestriction(adminComponent, "no_safe_boot")
                
                // USB file transfer bloklash
                devicePolicyManager.addUserRestriction(adminComponent, "no_usb_file_transfer")
                
                // App installation bloklash
                devicePolicyManager.addUserRestriction(adminComponent, "no_install_apps")
                
                // Debugging bloklash
                devicePolicyManager.addUserRestriction(adminComponent, "no_debugging_features")
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun startLockServices() {
        // Start lock service
        val lockServiceIntent = Intent(this, LockService::class.java)
        startForegroundService(lockServiceIntent)
        
        // Start overlay service
        val overlayServiceIntent = Intent(this, OverlayService::class.java)
        startService(overlayServiceIntent)
    }

    private fun checkPassword() {
        val enteredPassword = passwordInput.text.toString()
        
        if (enteredPassword == correctPassword) {
            // Correct password
            unlockDevice()
        } else {
            // Wrong password
            passwordInput.text.clear()
            Toast.makeText(this, "Noto'g'ri parol!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun unlockDevice() {
        isLocked = false
        
        try {
            // Stop lock task
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                stopLockTask()
            }
            
            // Show system apps
            showSystemApps()
            
            // Stop services
            stopService(Intent(this, LockService::class.java))
            stopService(Intent(this, OverlayService::class.java))
            
            Toast.makeText(this, "Telefon qulfi ochildi!", Toast.LENGTH_SHORT).show()
            
            // Close app
            finishAffinity()
            
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun showSystemApps() {
        try {
            val appsToShow = arrayOf(
                "com.android.settings",
                "com.android.launcher3",
                "com.google.android.apps.nexuslauncher",
                "com.android.vending",
                "com.android.chrome"
            )
            
            for (app in appsToShow) {
                try {
                    devicePolicyManager.setApplicationHidden(adminComponent, app, false)
                } catch (e: Exception) {
                    // Ignore
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun updateStatus() {
        val isAdmin = devicePolicyManager.isAdminActive(adminComponent)
        val isDeviceOwner = devicePolicyManager.isDeviceOwnerApp(packageName)
        
        when {
            isDeviceOwner -> statusText.text = "STATUS: DEVICE OWNER - 99% NAZORAT"
            isAdmin -> statusText.text = "STATUS: ADMIN - 80% NAZORAT"
            else -> statusText.text = "STATUS: ODDIY ILOVA - 50% NAZORAT"
        }
    }

    // HARDWARE BUTTONS BLOKLASH
    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        return when (keyCode) {
            KeyEvent.KEYCODE_HOME,
            KeyEvent.KEYCODE_BACK,
            KeyEvent.KEYCODE_MENU,
            KeyEvent.KEYCODE_APP_SWITCH,
            KeyEvent.KEYCODE_RECENT_APPS -> {
                if (isLocked) {
                    true // Block the key
                } else {
                    super.onKeyDown(keyCode, event)
                }
            }
            else -> super.onKeyDown(keyCode, event)
        }
    }

    override fun onBackPressed() {
        if (isLocked) {
            // Do nothing - back button blocked
        } else {
            super.onBackPressed()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        
        when (requestCode) {
            REQUEST_CODE_ENABLE_ADMIN -> {
                if (resultCode == Activity.RESULT_OK) {
                    enableKioskMode()
                    updateStatus()
                }
            }
            REQUEST_CODE_OVERLAY_PERMISSION -> {
                updateStatus()
            }
        }
    }

    companion object {
        private const val REQUEST_CODE_ENABLE_ADMIN = 1
        private const val REQUEST_CODE_OVERLAY_PERMISSION = 2
    }
}
