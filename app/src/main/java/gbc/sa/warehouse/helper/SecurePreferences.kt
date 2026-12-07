package gbc.sa.warehouse.helper

import android.content.Context

object SecurePreferences {
    fun saveLanguagePreferences(context: Context?, key: String?, value: String?) {
        if (context != null) {
            val preferences = context.getSharedPreferences("LANGUAGE_SETTING", Context.MODE_PRIVATE)
            val editor = preferences.edit()
            editor.putString(key, value)
            editor.apply()
        }
    }

    fun savePreferences(context: Context?, key: String?, value: String?) {
        if (context != null) {
            val preferences = context.getSharedPreferences("appdata", Context.MODE_PRIVATE)
            val editor = preferences.edit()
            editor.putString(key, value)
            editor.apply()
        }
    }

    fun savePreferences(context: Context?, key: String?, value: Int) {
        if (context != null) {
            val preferences = context.getSharedPreferences("appdata", Context.MODE_PRIVATE)
            val editor = preferences.edit()
            editor.putInt(key, value)
            editor.apply()
        }
    }

    fun savePreferences(context: Context?, key: String?, value: Float) {
        if (context != null) {
            val preferences = context.getSharedPreferences("appdata", Context.MODE_PRIVATE)
            val editor = preferences.edit()
            editor.putFloat(key, value)
            editor.apply()
        }
    }

    fun savePreferences(context: Context?, key: String?, value: Long) {
        if (context != null) {
            val preferences = context.getSharedPreferences("appdata", Context.MODE_PRIVATE)
            val editor = preferences.edit()
            editor.putLong(key, value)
            editor.apply()
        }
    }

    fun savePreferences(context: Context?, key: String?, value: Boolean?) {
        if (context != null) {
            val preferences = context.getSharedPreferences("appdata", Context.MODE_PRIVATE)
            val editor = preferences.edit()
            editor.putBoolean(key, value!!)
            editor.apply()
        }
    }

    fun getStringPreference(context: Context?, key: String?): String {
        var value = ""
        if (context != null) {
            val preferences = context.getSharedPreferences("appdata", Context.MODE_PRIVATE)
            value = preferences.getString(key, "").toString()
        }
        return value
    }

//    fun getLanguage(context: Context): String? {
//        val sharedPreferences =
//            context.getSharedPreferences("LANGUAGE_SETTING", Context.MODE_PRIVATE)
//        return sharedPreferences.getString(AppConstant.LANGUAGE, "en")
//    }

    fun getIntegerPreference(context: Context, key: String?): Int {
        val preferences = context.getSharedPreferences("appdata", Context.MODE_PRIVATE)
        return preferences.getInt(key, 0)
    }

    fun getLongPreference(context: Context, key: String?): Long {
        val preferences = context.getSharedPreferences("appdata", Context.MODE_PRIVATE)
        return preferences.getLong(key, 0)
    }

    fun getFloatPreference(context: Context, key: String?): Float {
        val preferences = context.getSharedPreferences("appdata", Context.MODE_PRIVATE)
        return preferences.getFloat(key, 0f)
    }

    fun getBooleanPreference(context: Context, key: String?): Boolean {
        val preferences = context.getSharedPreferences("appdata", Context.MODE_PRIVATE)
        return preferences.getBoolean(key, false)
    }

    fun clearSecurepreference(context: Context?) {
        if (context != null) {
            val preferences = context.getSharedPreferences("appdata", Context.MODE_PRIVATE)
            preferences.edit().clear().apply()
        }
    }
}