package gbc.sa.warehouse

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import gbc.sa.warehouse.restAPI.App
import gbc.sa.warehouse.utils.Settings

class AppController : Application() {
    override fun onCreate() {
        super.onCreate()
        instance = this
        println("On Create")
        Settings.initialize(getApplicationContext())

        val savedLang = Settings.getString(App.LANGUAGE)
        if (!savedLang.isNullOrEmpty()) {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(savedLang))
        }

        FirebaseApp.initializeApp(this)

        FirebaseAnalytics.getInstance(this)

        // Initialize Firebase
        FirebaseApp.initializeApp(this)

        // Enable Crashlytics reporting
        FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(true)
    }

    companion object {
        val TAG: String = AppController::class.java.getSimpleName()

        @get:Synchronized
        var instance: AppController? = null
            private set
    }
}
