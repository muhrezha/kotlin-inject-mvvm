package co.id.rezha.professional

import android.content.Context
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import co.id.rezha.professional.helpers.Constant
import co.id.rezha.professional.helpers.LanguageHelper
import co.id.rezha.professional.helpers.SharedPreferencesHelper

open class BaseActivity : AppCompatActivity() {
    private lateinit var pref: SharedPreferencesHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        pref = SharedPreferencesHelper(this)
        val isBlue = pref.getBoolean(Constant.KEY_THEME_IS_BLUE, false)
        setTheme(
            if (isBlue) R.style.Theme_MyApp_Blue
            else R.style.Theme_MyApp_Yellow
        )

        super.onCreate(savedInstanceState)
    }

    override fun attachBaseContext(newBase: Context?) {
        if (newBase == null) {
            super.attachBaseContext(newBase)
            return
        }
        val context = LanguageHelper.applyLocale(newBase)
        super.attachBaseContext(context)
    }

}
