package com.saberauto.bridge

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.widget.TextView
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

    private lateinit var clockText: TextView
    private lateinit var dateText: TextView
    private lateinit var wakeHint: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        )

        setContentView(R.layout.activity_cockpit_standby)

        val bgView = findViewById<ImageView>(R.id.standbyBg)
        val rootView = findViewById<View>(R.id.standbyRoot)
        clockText = findViewById(R.id.standbyClock)
        dateText = findViewById(R.id.standbyDate)
        wakeHint = findViewById(R.id.standbyWakeHint)

        bgView.setImageResource(R.drawable.bg_cockpit_standby)

        rootView.setOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        handler.post(clockRunnable)
        startWakeHintPulse()
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(clockRunnable)
        wakeHint.animate().cancel()
    }

    private fun startWakeHintPulse() {
        wakeHint.animate()
            .translationY(-10f)
            .alpha(0.65f)
            .setDuration(900L)
            .withEndAction {
                if (!isFinishing) {
                    wakeHint.animate()
                        .translationY(0f)
                        .alpha(1f)
                        .setDuration(900L)
                        .withEndAction {
                            if (!isFinishing) startWakeHintPulse()
                        }
                        .start()
                }
            }
            .start()
    }

    private fun updateClock() {
        val now = Date()
        clockText.text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
        dateText.text = SimpleDateFormat("EEEE dd MMMM yyyy", Locale.getDefault())
            .format(now)
            .uppercase(Locale.getDefault())
    }
}
