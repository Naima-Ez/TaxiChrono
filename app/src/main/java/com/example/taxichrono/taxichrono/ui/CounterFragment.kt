//package com.example.taxichrono.taxichrono.ui
//
//import android.os.Bundle
//import android.view.LayoutInflater
//import android.view.View
//import android.view.ViewGroup
//import androidx.fragment.app.Fragment
//import androidx.fragment.app.viewModels
//import androidx.lifecycle.LiveData
//import androidx.lifecycle.MutableLiveData
//import androidx.lifecycle.ViewModel
//import com.example.taxichrono.taxichrono.model.LocationData
//class RideMetrics(
//    var distance: Float = 0f,
//    var duration: Long = 0L,
//    var speed: Float = 0f,
//    var fare: Float = 0f
//) {
//    fun getFormattedDistance() = "%.2f".format(distance)
//    fun getFormattedDuration() = "%.0f".format(duration / 60f) // دقيقة
//    fun getFormattedSpeed() = "%.2f".format(speed)
//    fun getFormattedFare() = "%.2f".format(fare)
//}
//
//class CounterViewModel : ViewModel() {
//
//    private val _rideMetrics = MutableLiveData(RideMetrics())
//    val rideMetrics: LiveData<RideMetrics> get() = _rideMetrics
//
//    private val _isRunning = MutableLiveData(false)
//    val isRunning: LiveData<Boolean> get() = _isRunning
//
//    private val _isPaused = MutableLiveData(false)
//    val isPaused: LiveData<Boolean> get() = _isPaused
//
//    fun startRide() {
//        _isRunning.value = true
//        _isPaused.value = false
//    }
//
//    fun pauseRide() {
//        _isPaused.value = true
//    }
//
//    fun resumeRide() {
//        _isPaused.value = false
//    }
//
//    fun stopRide() {
//        _isRunning.value = false
//    }
//
//    fun resetRide() {
//        _rideMetrics.value = RideMetrics()
//        _isPaused.value = false
//    }
//
//    fun updateLocation(locationData: LocationData) {
//        val metrics = _rideMetrics.value ?: RideMetrics()
//        // مثال: زيادة distance بمقدار speed * 1 ثانية
//        metrics.distance += locationData.speed * 1f / 3.6f // km/h -> km/sec تقريبياً
//        metrics.speed = locationData.speed
//        _rideMetrics.value = metrics
//    }
//}
//
//class CounterFragment : Fragment() {
//
//    private val counterViewModel: CounterViewModel by viewModels()
//
//    override fun onCreateView(
//        inflater: LayoutInflater,
//        container: ViewGroup?,
//        savedInstanceState: Bundle?
//    ): View? {
//        return super.onCreateView(inflater, container, savedInstanceState)
//    }
//
//    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
//        super.onViewCreated(view, savedInstanceState)
//        // TODO: Implement counter UI
//    }
//}package com.example.taxichrono.taxichrono.ui
//
//import android.Manifest
//import android.content.pm.PackageManager
//import android.os.Bundle
//import android.os.Handler
//import android.os.Looper
//import android.view.LayoutInflater
//import android.view.View
//import android.view.ViewGroup
//import android.widget.TextView
//import androidx.core.app.ActivityCompat
//import androidx.fragment.app.Fragment
//import androidx.fragment.app.activityViewModels
//import com.example.taxichrono.R
//import com.example.taxichrono.taxichrono.model.LocationData
//import com.google.android.gms.location.*
//import com.google.android.material.button.MaterialButton
//
//class CounterFragment : Fragment() {
//
//    private val counterViewModel: CounterViewModel by activityViewModels()
//
//    private lateinit var tvDistance: TextView
//    private lateinit var tvTime: TextView
//    private lateinit var tvSpeed: TextView
//    private lateinit var tvFare: TextView
//    private lateinit var btnStartStop: MaterialButton
//    private lateinit var btnFinish: MaterialButton
//
//    private var isRunning = false
//
//    private lateinit var fusedLocationClient: FusedLocationProviderClient
//    private lateinit var locationCallback: LocationCallback
//
//    private val handler = Handler(Looper.getMainLooper())
//
//    private val timerRunnable = object : Runnable {
//        override fun run() {
//            if (counterViewModel.isRunning.value == true &&
//                counterViewModel.isPaused.value == false) {
//                counterViewModel.incrementDuration()
//            }
//            handler.postDelayed(this, 1000)
//        }
//    }
//
//    override fun onCreateView(
//        inflater: LayoutInflater, container: ViewGroup?,
//        savedInstanceState: Bundle?
//    ): View {
//        val view = inflater.inflate(R.layout.fragment_counter, container, false)
//
//        // ربط TextViews مع XML
//        tvDistance = view.findViewById(R.id.tvDistance)
//        tvTime = view.findViewById(R.id.tvTime)
//        tvSpeed = view.findViewById(R.id.tvSpeed)
//        tvFare = view.findViewById(R.id.tvFare)
//        btnStartStop = view.findViewById(R.id.btnStartStop)
//        btnFinish = view.findViewById(R.id.btnFinish)
//
//        return view
//    }
//
//    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
//        super.onViewCreated(view, savedInstanceState)
//
//        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())
//
//        // مراقبة RideMetrics
//        counterViewModel.rideMetrics.observe(viewLifecycleOwner) { metrics ->
//            tvDistance.text = metrics.getFormattedDistance()
//            tvTime.text = metrics.getFormattedDuration()
//            tvSpeed.text = metrics.getFormattedSpeed()
//            tvFare.text = metrics.getFormattedFare()
//        }
//
//        // Location callback
//        locationCallback = object : LocationCallback() {
//            override fun onLocationResult(locationResult: LocationResult) {
//                for (location in locationResult.locations) {
//                    val speedKmh = location.speed * 3.6f
//                    val locationData = LocationData(location.latitude, location.longitude, speedKmh)
//                    counterViewModel.updateLocation(locationData)
//                }
//            }
//        }
//
//        // **باش يبدأ compteur مباشرة**
//        if (counterViewModel.isRunning.value != true) {
//            counterViewModel.startRide()
//            startLocationUpdates()
//            handler.post(timerRunnable)
//            btnStartStop.text = getString(R.string.counter_stop)
//            isRunning = true
//        }
//
//        // Start / Stop button
//        btnStartStop.setOnClickListener {
//            if (!isRunning) {
//                counterViewModel.startRide()
//                startLocationUpdates()
//                handler.post(timerRunnable)
//                btnStartStop.text = getString(R.string.counter_stop)
//                isRunning = true
//            } else {
//                counterViewModel.pauseRide()
//                btnStartStop.text = getString(R.string.counter_resume)
//                isRunning = false
//            }
//        }
//
//        // Finish button
//        btnFinish.setOnClickListener {
//            counterViewModel.stopRide()
//            counterViewModel.resetRide()
//            stopLocationUpdates()
//            handler.removeCallbacks(timerRunnable)
//            btnStartStop.text = getString(R.string.counter_start)
//            isRunning = false
//        }
//    }
//
//    private fun startLocationUpdates() {
//        if (ActivityCompat.checkSelfPermission(
//                requireContext(),
//                Manifest.permission.ACCESS_FINE_LOCATION
//            ) != PackageManager.PERMISSION_GRANTED &&
//            ActivityCompat.checkSelfPermission(
//                requireContext(),
//                Manifest.permission.ACCESS_COARSE_LOCATION
//            ) != PackageManager.PERMISSION_GRANTED
//        ) {
//            ActivityCompat.requestPermissions(
//                requireActivity(),
//                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
//                100
//            )
//            return
//        }
//
//        val locationRequest = LocationRequest.Builder(
//            Priority.PRIORITY_HIGH_ACCURACY, 1000L
//        )
//            .setMinUpdateDistanceMeters(1f)
//            .build()
//
//        try {
//            fusedLocationClient.requestLocationUpdates(
//                locationRequest,
//                locationCallback,
//                Looper.getMainLooper()
//            )
//        } catch (e: SecurityException) {
//            e.printStackTrace()
//        }
//    }
//
//    private fun stopLocationUpdates() {
//        fusedLocationClient.removeLocationUpdates(locationCallback)
//    }
//
//    override fun onDestroyView() {
//        super.onDestroyView()
//        stopLocationUpdates()
//        handler.removeCallbacks(timerRunnable)
//    }
package com.example.taxichrono.taxichrono.ui

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.taxichrono.R
import com.example.taxichrono.taxichrono.model.LocationData
import com.google.android.gms.location.*
import com.google.android.material.button.MaterialButton
import kotlin.math.round

class CounterFragment : Fragment() {

    private val counterViewModel: CounterViewModel by activityViewModels()

    private lateinit var tvDistance: TextView
    private lateinit var tvTime: TextView
    private lateinit var tvSpeed: TextView
    private lateinit var tvFare: TextView
    private lateinit var btnStartStop: MaterialButton
    private lateinit var btnFinish: MaterialButton

    private var isRunning = false

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback

    private val handler = Handler(Looper.getMainLooper())

    private val baseFare = 2.50 // Tarif de départ
    private val pricePerKm = 1.5 // درهم لكل كم إضافي
    private val pricePerMin = 0.5 // درهم لكل دقيقة إضافية

    private val timerRunnable = object : Runnable {
        override fun run() {
            if (counterViewModel.isRunning.value == true &&
                counterViewModel.isPaused.value == false) {
                counterViewModel.incrementDuration()
                updateFare()
            }
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_counter, container, false)

        tvDistance = view.findViewById(R.id.tvDistance)
        tvTime = view.findViewById(R.id.tvTime)
        tvSpeed = view.findViewById(R.id.tvSpeed)
        tvFare = view.findViewById(R.id.tvFare)
        btnStartStop = view.findViewById(R.id.btnStartStop)
        btnFinish = view.findViewById(R.id.btnFinish)

        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())

        // مراقبة RideMetrics
        counterViewModel.rideMetrics.observe(viewLifecycleOwner) { metrics ->
            tvDistance.text = metrics.getFormattedDistance()
            tvTime.text = metrics.getFormattedDuration()
            tvSpeed.text = metrics.getFormattedSpeed()
        }

        updateFare()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                for (location in locationResult.locations) {
                    val speedKmh = location.speed * 3.6f
                    val locationData = LocationData(location.latitude, location.longitude, speedKmh)
                    counterViewModel.updateLocation(locationData)
                    updateFare()
                }
            }
        }

        // يبدأ compteur مباشرة
        if (counterViewModel.isRunning.value != true) {
            startRide()
        }

        btnStartStop.setOnClickListener {
            if (!isRunning) {
                startRide()
            } else {
                pauseRide()
            }
        }

        btnFinish.setOnClickListener {
            stopRide()
        }
    }

    private fun startRide() {
        counterViewModel.startRide()
        startLocationUpdates()
        handler.post(timerRunnable)
        btnStartStop.text = getString(R.string.counter_stop)
        isRunning = true
    }

    private fun pauseRide() {
        counterViewModel.pauseRide()
        btnStartStop.text = getString(R.string.counter_resume)
        isRunning = false
    }

    private fun stopRide() {
        counterViewModel.stopRide()
        counterViewModel.resetRide()
        stopLocationUpdates()
        handler.removeCallbacks(timerRunnable)
        btnStartStop.text = getString(R.string.counter_start)
        isRunning = false
        updateFare()
    }

    private fun updateFare() {
        val distanceKm = counterViewModel.totalDistance / 1000.0
        val durationMin = counterViewModel.totalDuration / 60.0
        val fare = baseFare + (distanceKm * pricePerKm) + (durationMin * pricePerMin)
        tvFare.text = String.format("%.2f", fare)
    }

    private fun startLocationUpdates() {
        if (ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                requireActivity(),
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                100
            )
            return
        }

        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY, 1000L
        )
            .setMinUpdateDistanceMeters(1f)
            .build()

        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            locationCallback,
            Looper.getMainLooper()
        )
    }

    private fun stopLocationUpdates() {
        fusedLocationClient.removeLocationUpdates(locationCallback)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        stopLocationUpdates()
        handler.removeCallbacks(timerRunnable)
    }
}
