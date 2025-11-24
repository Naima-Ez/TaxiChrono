package com.example.taxichrono.taxichrono.model
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Driver(
    val id: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val taxiNumber: String = "",
    val email: String = "",
    val password: String = ""
) : Parcelable {
    fun getFullName() = "$firstName $lastName"

    fun toQRCodeString(): String {
        return "Driver: ${getFullName()}\nTaxi: $taxiNumber\nEmail: $email"
    }
}

data class Ride(
    val id: String = "",
    val driverId: String = "",
    val startTime: Long = 0L,
    val endTime: Long = 0L,
    val distance: Double = 0.0,
    val duration: Long = 0L,
    val fare: Double = 0.0,
    val isActive: Boolean = false
)

data class RideMetrics(
    val distance: Double = 0.0,      // en km
    val duration: Long = 0L,         // en secondes
    val speed: Double = 0.0,         // en km/h
    val fare: Double = 0.0           // en DH
) {
    companion object {
        const val BASE_FARE = 2.5       // DH
        const val FARE_PER_KM = 1.5     // DH/km
        const val FARE_PER_MIN = 0.5    // DH/min

        fun calculateFare(distanceKm: Double, durationMin: Double): Double {
            return BASE_FARE + (distanceKm * FARE_PER_KM) + (durationMin * FARE_PER_MIN)
        }
    }

    fun getDurationMinutes(): Double = duration / 60.0

    fun getFormattedDistance(): String = String.format("%.2f", distance)
    fun getFormattedDuration(): String = String.format("%.1f", getDurationMinutes())
    fun getFormattedSpeed(): String = String.format("%.1f", speed)
    fun getFormattedFare(): String = String.format("%.2f", fare)
}

data class LocationData(
    val latitude: Double,
    val longitude: Double,
    val speed: Float = 0f,
    val timestamp: Long = System.currentTimeMillis()
)