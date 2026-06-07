package dev.cranoo.sleepclock.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.cranoo.sleepclock.BuildConfig
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import kotlin.random.Random

class SleepClockViewModel : ViewModel() {

    var currentTime by mutableStateOf(LocalDateTime.now())
        private set

    var offsetX by mutableIntStateOf(0)
        private set

    var offsetY by mutableIntStateOf(0)
        private set

    var isVisible by mutableStateOf(true)
        private set

    var alpha by mutableFloatStateOf(0.8f)
        private set

    var batteryLevel by mutableIntStateOf(100)
        private set

    private var hideJob: Job? = null

    init {
        startTimeUpdates()
        startPixelShiftUpdates()
        
        // fordebug ビルドの場合、起動時にタイマーを開始
        checkAndScheduleHide()
    }

    private fun startTimeUpdates() {
        viewModelScope.launch {
            while (isActive) {
                currentTime = LocalDateTime.now()
                delay(1000)
            }
        }
    }

    private fun startPixelShiftUpdates() {
        viewModelScope.launch {
            while (isActive) {
                delay(120000)
                offsetX = Random.nextInt(-40, 41)
                offsetY = Random.nextInt(-40, 41)
            }
        }
    }

    fun updateLightSensor(lux: Float) {
        // 照度に応じて透明度（輝度）を調整
        alpha = when {
            lux > 100f -> 1.0f
            lux > 10f -> 0.7f
            else -> 0.4f
        }

        // 【照度センサーによるスリープ解除】
        // 画面が非表示の状態で、部屋が明るくなった（10 lux以上）ことを検知したら表示する
        if (!isVisible && lux > 10f) {
            showAndScheduleHide()
        }
    }

    fun updateProximitySensor(distance: Float, maxRange: Float) {
        val isNear = distance < maxRange
        if (isNear) {
            // 近接検知時は強制的に非表示
            isVisible = false
            hideJob?.cancel()
        } else if (!isVisible && BuildConfig.CLOCK_VISIBLE_DURATION_MS == 0L) {
            // 通常ビルドにおいて、近接状態でなくなった場合は再表示
            isVisible = true
        }
    }

    fun updateBatteryLevel(level: Int) {
        batteryLevel = level
    }

    fun onMotionDetected() {
        showAndScheduleHide()
    }

    fun onScreenTapped() {
        showAndScheduleHide()
    }

    private fun showAndScheduleHide() {
        if (!isVisible) {
            isVisible = true
        }
        checkAndScheduleHide()
    }

    private fun checkAndScheduleHide() {
        val duration = BuildConfig.CLOCK_VISIBLE_DURATION_MS
        if (duration > 0) {
            hideJob?.cancel()
            hideJob = viewModelScope.launch {
                delay(duration)
                isVisible = false
            }
        }
    }
}
