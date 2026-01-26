package co.id.rezha.professional.helpers

import android.content.Context
import java.util.Locale

object LanguageHelper {

    fun setLocale(context: Context, language: String): Context {
        val locale = Locale(language)
        Locale.setDefault(locale)

        val config = context.resources.configuration
        config.setLocale(locale)
        config.setLayoutDirection(locale)

        return context.createConfigurationContext(config)
    }

    fun applyLocale(base: Context): Context {
        val prefs = SharedPreferencesHelper(base)
        val lang = prefs.getString("app_lang", "id")
        return setLocale(base, lang)
    }
}
