package co.id.rezha.professional.helpers

import android.content.Context

class SharedPreferencesHelper constructor(context: Context) {

    private val mPreferences = context.getSharedPreferences(Constant.GLOBAL_PREFERENCES, Context.MODE_PRIVATE)

    fun setString(key: String, value: String) {
        mPreferences.edit().putString(key, value).apply()
    }

    fun getString(key: String, default: String = ""): String {
        return mPreferences.getString(key, default) ?: default
    }

    fun setInt(key: String, value: Int) {
        mPreferences.edit().putInt(key, value).apply()
    }

    fun getInt(key: String, default: Int = 0): Int {
        return mPreferences.getInt(key, default)
    }

    fun getBoolean(key: String, defaultValue: Boolean = false): Boolean {
        return mPreferences.getBoolean(key, defaultValue)
    }

    fun putBoolean(key: String, value: Boolean) {
        mPreferences.edit().putBoolean(key, value).apply()
    }

}