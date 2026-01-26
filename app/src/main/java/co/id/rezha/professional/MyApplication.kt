package co.id.rezha.professional

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class MyApplication : Application(){

    override fun onCreate() {
        super.onCreate()

        val prefs = getSharedPreferences("theme_prefs", MODE_PRIVATE)
        val isBlue = prefs.getBoolean("isBlueTheme", false)
        if (isBlue) {
            setTheme(R.style.Theme_MyApp_Blue)
        } else {
            setTheme(R.style.Theme_MyApp_Yellow)
        }
    }
}