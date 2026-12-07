package gbc.sa.warehouse.utils

import android.content.Context
import android.content.SharedPreferences
import gbc.sa.warehouse.restAPI.App

object Settings {

    private const val PREFS_NAME = "WAHPrefs"

    private lateinit var sharedPreferences: SharedPreferences

    fun initialize(context: Context) {
        sharedPreferences =
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    val instance: SharedPreferences
        get() = sharedPreferences

    val editor: SharedPreferences.Editor
        get() = sharedPreferences.edit()

    fun getString(key: String): String? {
        return sharedPreferences.getString(key, null)
    }

    fun getInt(key: String): Int {
        return sharedPreferences.getInt(key, 0)
    }

    fun getBoolean(key: String): Boolean {
        return sharedPreferences.getBoolean(key, false)
    }

    fun setString(key: String, value: String?) {
        sharedPreferences.edit()
            .putString(key, value)
            .apply()
    }

    fun setInt(key: String, value: Int) {
        sharedPreferences.edit()
            .putInt(key, value)
            .apply()
    }

    fun setBoolean(key: String, value: Boolean) {
        sharedPreferences.edit()
            .putBoolean(key, value)
            .apply()
    }

    fun clearPreferenceStore() {
        sharedPreferences.edit()
            .clear()
            .apply()
    }

    fun getUserRole(): String {
        return getString(App.USER_ROLE) ?: App.ROLE_SHOPKEEPER
    }
}
