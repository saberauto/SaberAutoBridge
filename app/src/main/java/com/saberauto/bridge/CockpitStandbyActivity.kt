package com.saberauto.bridge

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CockpitStandbyActivity : Activity() {

    private val handler = Handler(Looper.getMainLooper())
    private val clockRunnable = object : Runnable {
        override fun run() {
            updateClock()
            handler.postDelayed(this, 1000L)
        }
    }

    private lateinit var tvClock: TextView
    private lateinit var tvDate: TextView
    private lateinit var tvVin: TextView
    private lateinit var tvMcu: TextView
    private lateinit var tvPowerMode: TextView
    private lateinit var tvSpeed: TextView
    private lateinit var tvGear: TextView
    private lateinit var tvFuel: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cockpit_standby)
        enableImmersiveMode()

        tvClock = findViewById(R.id.tvClock)
        tvDate = findViewById(R.id.tvDate)
        tvVin = findViewById(R.id.tvVin)
        tvMcu = findViewById(R.id.tvMcu)
        tvPowerMode = findViewById(R.id.tvPowerMode)
        tvSpeed = findViewById(R.id.tvSpeed)
        tvGear = findViewById(R.id.tvGear)
        tvFuel = findViewById(R.id.tvFuel)

        loadSystemProperties()
        loadProtectedCarPlaceholders()

        findViewById<Button>(R.id.btnSwitchLauncher).setOnClickListener {
            openFlymeLauncher()
        }
    }

    override fun onResume() {
        super.onResume()
        enableImmersiveMode()
        handler.removeCallbacks(clockRunnable)
        handler.post(clockRunnable)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(clockRunnable)
    }

    private fun updateClock() {
        val now = Date()
        tvClock.text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
        tvDate.text = SimpleDateFormat("EEE, dd MMM", Locale.getDefault()).format(now)
    }

    private fun loadSystemProperties() {
        val vin = firstProp("ro.vin", "persist.sys.vin", "sys.ecarx.vin")
        val mcu = firstProp("ro.mcu.version", "persist.sys.mcu.version", "sys.mcu.version")
        val pwr = firstProp("sys.powermode", "persist.sys.powermode", "vendor.powermode")

        tvVin.text = "VIN: ${vin.ifBlank { "--" }}"
        tvMcu.text = "MCU: ${mcu.ifBlank { "--" }}"
        tvPowerMode.text = "PWR: ${pwr.ifBlank { "--" }}"
    }

    private fun loadProtectedCarPlaceholders() {
        tvSpeed.text = "SPD: --"
        tvGear.text = "GEAR: --"
        tvFuel.text = "FUEL: --"
    }

    private fun firstProp(vararg keys: String): String {
        for (key in keys) {
            val value = readProp(key)
            if (value.isNotBlank()) return value
        }
        return ""
    }

    private fun readProp(key: String): String {
        return try {
            val process = Runtime.getRuntime().exec(arrayOf("getprop", key))
            process.inputStream.bufferedReader().use { it.readLine()?.trim() ?: "" }
        } catch (_: Exception) {
            ""
        }
    }

    private fun openFlymeLauncher() {
        val launchIntent = packageManager.getLaunchIntentForPackage("com.flyme.auto.launcher")
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(launchIntent)
        } else {
            val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            try {
                startActivity(homeIntent)
            } catch (_: Exception) {
                Toast.makeText(this, "Launcher unavailable", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun enableImmersiveMode() {
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        )
    }
}
