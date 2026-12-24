package com.saberauto.bridge

import android.content.Context
import android.content.Intent
import org.json.JSONObject

object BridgeRouter {
    private val allowedActions = setOf(
        "open_app",
        "navigate",
        "play_media",
        "set_drive_dnd",
        "show_dark_speed_hud",
        "set_screen_standby",
        "oem_voice"
    )

    fun routeFromJson(context: Context, rawJson: String, oemVoicePkg: String = "com.lilmovv.voice"): String {
        return try {
            val obj = JSONObject(rawJson.trim())
            val action = obj.optString("action", "")
            val target = obj.optString("target", "")
            val confidence = obj.optDouble("confidence", 0.0)

            if (action !in allowedActions || confidence < 0.7) {
                launchPackage(context, oemVoicePkg)
                return "FALLBACK_OEM:invalid_or_low_conf"
            }

            when (action) {
                "open_app", "navigate", "play_media" -> {
                    val pkg = target.ifBlank { oemVoicePkg }
                    if (!launchPackage(context, pkg)) {
                        launchPackage(context, oemVoicePkg)
                        "FALLBACK_OEM:pkg_missing:$pkg"
                    } else {
                        "OK:$action:$pkg"
                    }
                }
                "set_drive_dnd" -> "UI_STATE:drive_dnd"
                "show_dark_speed_hud" -> "UI_STATE:dark_speed_hud"
                "set_screen_standby" -> "UI_STATE:screen_standby_overlay"
                "oem_voice" -> {
                    launchPackage(context, oemVoicePkg)
                    "OK:oem_voice"
                }
                else -> {
                    launchPackage(context, oemVoicePkg)
                    "FALLBACK_OEM:unknown"
                }
            }
        } catch (_: Exception) {
            launchPackage(context, oemVoicePkg)
            "FALLBACK_OEM:bad_json"
        }
    }

    private fun launchPackage(context: Context, pkg: String): Boolean {
        val intent = context.packageManager.getLaunchIntentForPackage(pkg) ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        return true
    }
}
