package com.example.taxichrono.taxichrono.splash
import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.taxichrono.databinding.ActivitySplashBinding
import com.example.taxichrono.taxichrono.ui.MainActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch



class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        animateLogo()

        // Delay 2.5s before navigating to MainActivity
        lifecycleScope.launch {
            delay(2500)
            navigateToMain()
        }
    }

    private fun animateLogo() {
        binding.logoImage.alpha = 0f
        binding.appName.alpha = 0f

        // Fade in logo
        ObjectAnimator.ofFloat(binding.logoImage, "alpha", 0f, 1f).apply {
            duration = 1000
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }

        // Fade in app name with delay
        ObjectAnimator.ofFloat(binding.appName, "alpha", 0f, 1f).apply {
            duration = 1000
            startDelay = 300
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }

        // Scale X animation
        ObjectAnimator.ofFloat(binding.logoImage, "scaleX", 0.5f, 1f).apply {
            duration = 800
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }

        // Scale Y animation
        ObjectAnimator.ofFloat(binding.logoImage, "scaleY", 0.5f, 1f).apply {
            duration = 800
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }
    }

    private fun navigateToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
