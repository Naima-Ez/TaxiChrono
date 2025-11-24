package com.example.taxichrono.taxichrono.preferences
import android.content.Context
import android.content.SharedPreferences
import com.example.taxichrono.taxichrono.model.Driver
import com.google.gson.Gson


class PreferencesManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    companion object {
        private const val PREFS_NAME = "TaxiChronoPrefs"
        private const val KEY_LOGGED_IN = "logged_in"
        private const val KEY_DRIVER = "driver"
        private const val KEY_FIRST_LAUNCH = "first_launch"
    }

    var isLoggedIn: Boolean
        get() = prefs.getBoolean(KEY_LOGGED_IN, false)
        set(value) = prefs.edit().putBoolean(KEY_LOGGED_IN, value).apply()

    var currentDriver: Driver?
        get() {
            val json = prefs.getString(KEY_DRIVER, null)
            return if (json != null) gson.fromJson(json, Driver::class.java) else null
        }
        set(value) {
            val json = if (value != null) gson.toJson(value) else null
            prefs.edit().putString(KEY_DRIVER, json).apply()
        }

    var isFirstLaunch: Boolean
        get() = prefs.getBoolean(KEY_FIRST_LAUNCH, true)
        set(value) = prefs.edit().putBoolean(KEY_FIRST_LAUNCH, value).apply()

    fun saveDriver(driver: Driver) {
        currentDriver = driver
        isLoggedIn = true
    }

    fun logout() {
        isLoggedIn = false
        currentDriver = null
    }

    fun clear() {
        prefs.edit().clear().apply()
    }
}