package com.example.teleprompter

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // Harus dipanggil SEBELUM super.onCreate
        installSplashScreen()

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)

        if (savedInstanceState == null) {
            loadFragment(ScriptFragment())
        }

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_script -> loadFragment(ScriptFragment())
                R.id.nav_saved -> loadFragment(SavedFragment())
                R.id.nav_settings -> loadFragment(SettingsFragment())
            }
            true
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    fun checkOverlayAndStart(script: String, speed: Int, fontSize: Int, alpha: Int, textColor: String, countdown: Int, highlight: Boolean) {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivityForResult(intent, 100)
        } else {
            startTeleprompterService(script, speed, fontSize, alpha, textColor, countdown, highlight)
        }
    }

    fun startTeleprompterService(script: String, speed: Int, fontSize: Int, alpha: Int, textColor: String, countdown: Int, highlight: Boolean) {
        val intent = Intent(this, TeleprompterService::class.java).apply {
            putExtra("script", script)
            putExtra("speed", speed)
            putExtra("fontSize", fontSize)
            putExtra("alpha", alpha)
            putExtra("textColor", textColor)
            putExtra("countdown", countdown)
            putExtra("highlight", highlight)
        }
        startForegroundService(intent)
        moveTaskToBack(true)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && Settings.canDrawOverlays(this)) {
            // Fragment akan handle start
        }
    }
}