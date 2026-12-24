package com.saberauto.bridge

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var statusText: TextView
    private var standbyOverlay: View? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#10141A"))
            setPadding(32, 32, 32, 32)
        }

        statusText = TextView(this).apply {
            text = "Saber Auto Bridge — Ready (IHU624G)"
            setTextColor(Color.WHITE)
            textSize = 18f
        }
        root.addView(statusText)

        fun addBtn(label: String, onClick: () -> Unit) {
            root.addView(Button(this).apply {
                text = label
                setOnClickListener { onClick() }
            })
        }

        addBtn("Test Maps (Mock JSON)") {
            val res = BridgeRouter.routeFromJson(
                this,
                """{"action":"open_app","target":"app.organicmaps","confidence":0.96,"fallback_oem":true}"""
            )
            statusText.text = res
        }

        addBtn("OEM Voice (com.lilmovv.voice)") {
            val res = BridgeRouter.routeFromJson(
                this,
                """{"action":"oem_voice","target":"com.lilmovv.voice","confidence":1.0,"fallback_oem":true}"""
            )
            statusText.text = res
        }

        addBtn("Drive DND (UI)") {
            statusText.text = BridgeRouter.routeFromJson(
                this,
                """{"action":"set_drive_dnd","target":"ui","confidence":0.95,"fallback_oem":true}"""
            )
        }

        addBtn("Dark Speed HUD (Aux)") {
            statusText.text = BridgeRouter.routeFromJson(
                this,
                """{"action":"show_dark_speed_hud","target":"aux","confidence":0.95,"fallback_oem":true}"""
            )
        }

        addBtn("Dim Standby (Touch to Wake)") {
            showDimOverlay()
        }

        setContentView(root)
    }

    private fun showDimOverlay() {
        if (standbyOverlay != null) return
        val overlay = View(this).apply {
            setBackgroundColor(Color.parseColor("#CC000000"))
            setOnClickListener {
                (parent as? LinearLayout)?.removeView(this)
                standbyOverlay = null
                statusText.text = "Woke from Dim Standby"
            }
        }
        standbyOverlay = overlay
        (statusText.parent as? LinearLayout)?.addView(overlay, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.MATCH_PARENT
        ))
    }
}
