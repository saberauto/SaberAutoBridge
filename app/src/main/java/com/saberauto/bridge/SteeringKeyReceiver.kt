package com.saberauto.bridge

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import android.util.Log

class SteeringKeyReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (
            action != "ecarx.intent.action.ECARX_KEY_RVOICEASSIST_EVENT" &&
            action != "action_steering_wheel_controller_event"
        ) return

        val now = SystemClock.elapsedRealtime()
        if (now - lastTriggerMs < 800L) return
        lastTriggerMs = now

        Log.d("SaberBridgeRx", "Captured steering action=$action")

        val openBridge = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            putExtra("from_steering_key", true)
            putExtra("steering_action", action)
        }
        context.startActivity(openBridge)
    }

    companion object {
        private var lastTriggerMs = 0L
    }
}
