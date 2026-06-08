package dev.cranoo.sleepclock.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun SleepClockScreen(viewModel: SleepClockViewModel) {
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null // 波紋エフェクトを無効化（寝室用なので）
            ) {
                viewModel.onScreenTapped()
            },
        color = Color.Black // OLED向けに真の黒
    ) {
        Crossfade(
            targetState = viewModel.isVisible,
            animationSpec = tween(1000),
            label = "VisibilityTransition"
        ) { visible ->
            if (visible) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // バッテリー残量表示（左上）- 条件付き表示
                    AnimatedVisibility(
                        visible = viewModel.isBatteryVisible,
                        enter = fadeIn(animationSpec = tween(1000)),
                        exit = fadeOut(animationSpec = tween(1000)),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(24.dp)
                    ) {
                        BatteryIndicator(
                            level = viewModel.batteryLevel,
                            alpha = viewModel.alpha
                        )
                    }

                    // 時計コンテンツ（中央）
                    ClockContent(
                        time = viewModel.currentTime,
                        alpha = viewModel.alpha,
                        offsetX = viewModel.offsetX,
                        offsetY = viewModel.offsetY
                    )
                }
            }
        }
    }
}

@Composable
private fun ClockContent(
    time: LocalDateTime,
    alpha: Float,
    offsetX: Int,
    offsetY: Int
) {
    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    val dateFormatter = DateTimeFormatter.ofPattern("M月d日(E)")

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.offset { IntOffset(offsetX, offsetY) },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(48.dp)
        ) {
            // デジタル時計
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = time.format(timeFormatter),
                    fontSize = 120.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = alpha)
                )
                Text(
                    text = time.format(dateFormatter),
                    fontSize = 32.sp,
                    color = Color.Gray.copy(alpha = alpha)
                )
            }

            // アナログ時計（AnalogClock.kt で定義）
            AnalogClock(
                time = time,
                alpha = alpha,
                modifier = Modifier.size(200.dp)
            )
        }
    }
}
