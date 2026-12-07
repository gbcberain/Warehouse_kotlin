package gbc.sa.warehouse.utils

import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.content.DialogInterface
import android.content.res.Configuration
import android.net.ConnectivityManager
import android.os.Build
import android.os.LocaleList
import android.util.Log
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import gbc.sa.warehouse.R
import gbc.sa.warehouse.restAPI.App
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.util.Locale

object UtilApp {

    fun hideSoftKeyboard(me: Activity) {
        me.currentFocus?.let { view ->
            val inputMethodManager = me.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            inputMethodManager.hideSoftInputFromWindow(view.windowToken, 0)
        }
    }

    fun getString(`in`: InputStream): String {
        return try {
            `in`.bufferedReader().useLines { lines ->
                lines.joinToString("\n")
            }
        } catch (e: Exception) {
            Log.e("", "ERROR WHILE PARSING RESPONSE TO STRING :: ${e.message}")
            ""
        }
    }


    fun isNetworkAvailable(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val activeNetworkInfo = connectivityManager.activeNetworkInfo
        return activeNetworkInfo != null && activeNetworkInfo.isConnected
    }

    fun displayAlert(mContext: Context, message: String) {
        androidx.appcompat.app.AlertDialog.Builder(mContext)
            .setTitle(R.string.alert)
            .setMessage(message)
            .setCancelable(false)
            .setPositiveButton(R.string.ok) { dialog, _ -> dialog.dismiss() }
            .show()
    }

    fun showLanguageDialog(activity: Activity, onLanguageSelected: (() -> Unit)? = null) {
        val dialog = Dialog(activity)
        dialog.setContentView(R.layout.dialog_choose_language)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.setCancelable(false)

        val cardEnglish = dialog.findViewById<LinearLayout>(R.id.card_english)
        val cardArabic = dialog.findViewById<LinearLayout>(R.id.card_arabic)
        val ivRadioEnglish = dialog.findViewById<ImageView>(R.id.iv_radio_english)
        val ivRadioArabic = dialog.findViewById<ImageView>(R.id.iv_radio_arabic)
        val btnCancel = dialog.findViewById<Button>(R.id.btnCancel)
        val btnApply = dialog.findViewById<Button>(R.id.btnApply)

        var currentSelected = Settings.getString(App.LANGUAGE) ?: App.LANGUAGE_EN

        fun updateUI() {
            if (currentSelected == App.LANGUAGE_AR) {
                cardArabic.setBackgroundResource(R.drawable.bg_role_card_selected)
                ivRadioArabic.setImageResource(R.drawable.ic_radio_checked)
                cardEnglish.setBackgroundResource(R.drawable.bg_role_card_unselected)
                ivRadioEnglish.setImageResource(R.drawable.ic_radio_unchecked)
            } else {
                cardEnglish.setBackgroundResource(R.drawable.bg_role_card_selected)
                ivRadioEnglish.setImageResource(R.drawable.ic_radio_checked)
                cardArabic.setBackgroundResource(R.drawable.bg_role_card_unselected)
                ivRadioArabic.setImageResource(R.drawable.ic_radio_unchecked)
            }
        }

        updateUI()

        cardEnglish.setOnClickListener {
            currentSelected = App.LANGUAGE_EN
            updateUI()
        }

        cardArabic.setOnClickListener {
            currentSelected = App.LANGUAGE_AR
            updateUI()
        }

        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        btnApply.setOnClickListener {
            dialog.dismiss()
            val prevLang = Settings.getString(App.LANGUAGE) ?: App.LANGUAGE_EN
            if (prevLang != currentSelected) {
                Settings.setString(App.LANGUAGE, currentSelected)
                val appLocale = LocaleListCompat.forLanguageTags(currentSelected)
                AppCompatDelegate.setApplicationLocales(appLocale)

                val locale = Locale(currentSelected)
                Locale.setDefault(locale)
                val config = Configuration(activity.resources.configuration)
                config.setLocale(locale)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    config.setLocales(LocaleList(locale))
                }
                activity.resources.updateConfiguration(config, activity.resources.displayMetrics)

                Toast.makeText(activity, activity.getString(R.string.language_changed_toast), Toast.LENGTH_SHORT).show()
                onLanguageSelected?.invoke()
                activity.recreate()
            }
        }

        dialog.show()
    }
}