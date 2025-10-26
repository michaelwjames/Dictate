package net.devemperor.dictate.wear

import android.content.Context
import android.content.SharedPreferences

object Preferences {
    private const val PREFS_NAME = "dictate_wear_prefs"
    private const val API_KEY = "api_key"

    fun getApiKey(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(API_KEY, null)
    }

    fun setApiKey(context: Context, apiKey: String) {
        val editor = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
        editor.putString(API_KEY, apiKey)
        editor.apply()
    }
}
