package com.example.taxichrono.taxichrono.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.taxichrono.taxichrono.model.LocationData

class RideMetrics(
    var distance: Float = 0f,
    var duration: Long = 0L,
    var speed: Float = 0f,
    var fare: Float = 0f
) {
    fun getFormattedDistance() = "%.2f".format(distance)
    fun getFormattedDuration() = "%.0f".format(duration / 60f) // دقيقة
    fun getFormattedSpeed() = "%.2f".format(speed)
    fun getFormattedFare() = "%.2f".format(fare)
}

class CounterViewModel : ViewModel() {

    private val _rideMetrics = MutableLiveData(RideMetrics())
    val rideMetrics: LiveData<RideMetrics> get() = _rideMetrics

    private val _isRunning = MutableLiveData(false)
    val isRunning: LiveData<Boolean> get() = _isRunning

    private val _isPaused = MutableLiveData(false)
    val isPaused: LiveData<Boolean> get() = _isPaused

    fun startRide() {
        _isRunning.value = true
        _isPaused.value = false
    }

    fun pauseRide() {
        _isPaused.value = true
    }

    fun resumeRide() {
        _isPaused.value = false
    }

    fun stopRide() {
        _isRunning.value = false
    }

    fun resetRide() {
        _rideMetrics.value = RideMetrics()
        _isPaused.value = false
    }

    fun updateLocation(locationData: LocationData) {
        val metrics = _rideMetrics.value ?: RideMetrics()
        // مثال: زيادة distance بمقدار speed * 1 ثانية
        metrics.distance += locationData.speed * 1f / 3.6f // km/h -> km/sec تقريبياً
        metrics.speed = locationData.speed
        _rideMetrics.value = metrics
    }
}

class CounterFragment : Fragment() {

    private val counterViewModel: CounterViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return super.onCreateView(inflater, container, savedInstanceState)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // TODO: Implement counter UI
    }
}
