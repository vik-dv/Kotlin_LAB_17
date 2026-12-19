package com.example.sunmap

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.motion.widget.MotionLayout
import com.example.sunmap.databinding.ActivitySplashBinding

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    private var isMainActivityOpened = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivitySplashBinding.inflate(
            layoutInflater
        )

        setContentView(binding.root)

        initializeAnimation()
    }

    // Настройка анимации MotionLayout
    private fun initializeAnimation() {

        binding.motionLayout.setTransitionListener(

            object : MotionLayout.TransitionListener {

                // Начало анимации
                override fun onTransitionStarted(
                    motionLayout: MotionLayout?,
                    startId: Int,
                    endId: Int
                ) {

                    binding.progressSplash.progress = 0
                }

                // Изменение состояния анимации
                override fun onTransitionChange(
                    motionLayout: MotionLayout?,
                    startId: Int,
                    endId: Int,
                    progress: Float
                ) {

                    binding.progressSplash.progress =
                        (progress * 100).toInt()
                }

                // Завершение анимации
                override fun onTransitionCompleted(
                    motionLayout: MotionLayout?,
                    currentId: Int
                ) {

                    if (currentId == R.id.end) {

                        openMainActivity()
                    }
                }

                // Срабатывание триггера
                override fun onTransitionTrigger(
                    motionLayout: MotionLayout?,
                    triggerId: Int,
                    positive: Boolean,
                    progress: Float
                ) {
                    // Не используется
                }
            }
        )

        // Запуск анимации
        binding.motionLayout.post {

            binding.motionLayout.progress = 0f

            binding.motionLayout.transitionToEnd()
        }
    }

    // Переход на главный экран
    private fun openMainActivity() {

        if (isMainActivityOpened || isFinishing || isDestroyed) {
            return
        }

        isMainActivityOpened = true

        val intent = Intent(
            this,
            MainActivity::class.java
        )

        startActivity(intent)

        finish()
    }
}