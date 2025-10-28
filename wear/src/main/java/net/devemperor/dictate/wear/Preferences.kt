package net.devemperor.dictate.wear

import android.content.Context
import android.content.SharedPreferences

object Preferences {
    private const val PREFS_NAME = "dictate_wear_prefs"
    private const val API_KEY = "api_key"
    private const val HAPTIC_FEEDBACK = "haptic_feedback"

    fun getApiKey(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(API_KEY, null)
    }

    fun setApiKey(context: Context, apiKey: String) {
        val editor = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
        editor.putString(API_KEY, apiKey)
        editor.apply()
    }

    fun getHapticFeedback(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(HAPTIC_FEEDBACK, true)
    }

    fun setHapticFeedback(context: Context, hapticFeedback: Boolean) {
        val editor = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
        editor.putBoolean(HAPTIC_FEEDBACK, hapticFeedback)
        editor.apply()
    }
}
