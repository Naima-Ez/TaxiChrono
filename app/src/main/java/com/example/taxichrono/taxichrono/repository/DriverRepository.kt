package com.example.taxichrono.taxichrono.repository

import android.content.Context
import com.example.taxichrono.taxichrono.model.Driver
import com.example.taxichrono.taxichrono.preferences.PreferencesManager
import java.util.UUID


class DriverRepository(context: Context) {

    private val prefsManager = PreferencesManager(context)
    private val drivers = mutableListOf<Driver>()

    init {
        loadDrivers()
    }

    private fun loadDrivers() {
        // Dans une vraie app, on chargerait depuis une base de données
    }

    fun register(
        firstName: String,
        lastName: String,
        taxiNumber: String,
        email: String,
        password: String
    ): Result<Driver> {
        // Vérifier si l'email existe déjà
        if (drivers.any { it.email == email }) {
            return Result.failure(Exception("Email already exists"))
        }

        val driver = Driver(
            id = UUID.randomUUID().toString(),
            firstName = firstName,
            lastName = lastName,
            taxiNumber = taxiNumber,
            email = email,
            password = password
        )

        drivers.add(driver)
        prefsManager.saveDriver(driver)

        return Result.success(driver)
    }

    fun login(email: String, password: String): Result<Driver> {
        val driver = drivers.find { it.email == email && it.password == password }
            ?: return Result.failure(Exception("Invalid credentials"))

        prefsManager.saveDriver(driver)
        return Result.success(driver)
    }

    fun getCurrentDriver(): Driver? {
        return prefsManager.currentDriver
    }

    fun logout() {
        prefsManager.logout()
    }

    fun isLoggedIn(): Boolean {
        return prefsManager.isLoggedIn
    }

    fun updateDriver(driver: Driver): Result<Driver> {
        val index = drivers.indexOfFirst { it.id == driver.id }
        return if (index != -1) {
            drivers[index] = driver
            prefsManager.saveDriver(driver)
            Result.success(driver)
        } else {
            Result.failure(Exception("Driver not found"))
        }
    }
}