package com.naeemakram.greenagropakistan

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.naeemakram.greenagropakistan.ui.screens.CalculatorScreen
import com.naeemakram.greenagropakistan.ui.theme.BgDeep
import com.naeemakram.greenagropakistan.ui.theme.GreenAgroPakistanTheme
import com.naeemakram.greenagropakistan.viewmodel.CalculatorViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: CalculatorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        // Install Splash Screen BEFORE super.onCreate() and setContent
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        // Hold splash screen until initial ViewModel state is ready
        splashScreen.setKeepOnScreenCondition {
            !viewModel.isReady.value
        }

        // Smooth exit animation from splash icon to main calculator screen
        splashScreen.setOnExitAnimationListener { splashScreenViewProvider ->
            val splashView = splashScreenViewProvider.view
            val iconView = runCatching { splashScreenViewProvider.iconView }.getOrNull()

            val animators = mutableListOf<Animator>(
                ObjectAnimator.ofFloat(splashView, View.ALPHA, 1f, 0f).apply {
                    duration = 280L
                    interpolator = DecelerateInterpolator()
                }
            )

            if (iconView != null) {
                animators += ObjectAnimator.ofFloat(iconView, View.SCALE_X, 1f, 1.15f).apply {
                    duration = 280L
                    interpolator = DecelerateInterpolator()
                }
                animators += ObjectAnimator.ofFloat(iconView, View.SCALE_Y, 1f, 1.15f).apply {
                    duration = 280L
                    interpolator = DecelerateInterpolator()
                }
                animators += ObjectAnimator.ofFloat(iconView, View.ALPHA, 1f, 0f).apply {
                    duration = 240L
                    interpolator = DecelerateInterpolator()
                }
            }

            AnimatorSet().apply {
                playTogether(animators)
                addListener(object : AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: Animator) {
                        splashScreenViewProvider.remove()
                    }

                    override fun onAnimationCancel(animation: Animator) {
                        splashScreenViewProvider.remove()
                    }
                })
                start()
            }
        }

        // Enable Edge to Edge with light bar styling matching the white background
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )

        setContent {
            GreenAgroPakistanTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = BgDeep
                ) {
                    CalculatorScreen(viewModel = viewModel)
                }
            }
        }
    }
}
