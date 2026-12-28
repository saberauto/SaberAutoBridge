package com.saberauto.bridge

import android.app.Activity
import android.content.Intent
import android.graphics.Color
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
    private var standbyOverlay: View? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#12151C"))
            setPadding(32, 28, 32, 28)
        }

        statusText = TextView(this).apply {
            text = "Saber Auto Bridge — Ready (IHU624G)"
            setTextColor(Color.WHITE)
            textSize = 18f
            setPadding(0, 0, 0, 20)
        }
        root.addView(statusText)

        val scroll = ScrollView(this)
        val list = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        list.addView(makeActionButton("TEST MAPS (MOCK JSON)") {
            statusText.text = "Test Maps: mock JSON ready"
            Toast.makeText(this, "Test Maps (Mock JSON)", Toast.LENGTH_SHORT).show()
        })

        list.addView(makeActionButton("OEM VOICE (COM.LILMOVV.VOICE)") {
            openOemVoiceSafe()
        })

        list.addView(makeActionButton("DRIVE DND (UI)") {
            statusText.text = "Drive DND active"
            Toast.makeText(this, "Drive DND (UI)", Toast.LENGTH_SHORT).show()
        })

        list.addView(makeActionButton("DARK SPEED HUD (AUX)") {
            statusText.text = "Dark Speed HUD (AUX)"
            Toast.makeText(this, "Dark Speed HUD (AUX)", Toast.LENGTH_SHORT).show()
        })

        list.addView(makeActionButton("DIM STANDBY (TOUCH TO WAKE)") {
            openCockpitStandby()
        })

        scroll.addView(list)
        root.addView(scroll)
        setContentView(root)
    }

    private fun makeActionButton(label: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = label
            isAllCaps = true
            setBackgroundColor(Color.parseColor("#D6CFC7"))
            setTextColor(Color.parseColor("#14171F"))
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 14
            }
            layoutParams = params
            gravity = Gravity.CENTER
            setOnClickListener { onClick() }
        }
    }

    private fun openCockpitStandby() {
        try {
            val intent = Intent(this, CockpitStandbyActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Standby fallback: ${e.message}", Toast.LENGTH_SHORT).show()
            showFallbackStandbyOverlay()
        }
    }

    private fun showFallbackStandbyOverlay() {
        if (standbyOverlay != null) return
        val overlay = LinearLayout(this).apply {
            setBackgroundColor(Color.BLACK)
            gravity = Gravity.CENTER
            setOnClickListener {
                (parent as? LinearLayout)?.removeView(this)
                standbyOverlay = null
            }
        }
        val tv = TextView(this).apply {
            text = "STANDBY — TOUCH TO WAKE"
            setTextColor(Color.WHITE)
            textSize = 22f
        }
        overlay.addView(tv)
        standbyOverlay = overlay
        (window.decorView as? LinearLayout)?.addView(overlay)
    }

    private fun openOemVoiceSafe() {
        val intent = packageManager.getLaunchIntentForPackage("com.lilmovv.voice")
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        } else {
            Toast.makeText(this, "OEM Voice launch intent not exposed", Toast.LENGTH_SHORT).show()
        }
    }
}
