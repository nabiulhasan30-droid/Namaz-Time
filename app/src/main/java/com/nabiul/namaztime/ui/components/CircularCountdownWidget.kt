package com.nabiul.namaztime.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nabiul.namaztime.ui.theme.ThemeManager
import com.nabiul.namaztime.util.BengaliFormatter
import java.util.Locale

@Composable
fun CircularCountdownWidget(
    activePrayerName: String,
    nextPrayerName: String,
    remainingMillis: Long,
    progressFraction: Float,
    modifier: Modifier = Modifier
) {
    val currentTheme = ThemeManager.currentTheme
    val animatedProgress by animateFloatAsState(targetValue = progressFraction, label = "progress")

    val totalSeconds = (remainingMillis / 1000).coerceAtLeast(0)
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    val countdownFormattedEn = String.format(Locale.ENGLISH, "%02d:%02d:%02d", hours, minutes, seconds)
    val countdownFormattedBn = BengaliFormatter.toBn(countdownFormattedEn)

    Box(
        modifier = modifier
            .size(88.dp)
            .clip(CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 3.5.dp.toPx()
            val diameter = size.minDimension - strokeWidth

            // Background circle track
            drawCircle(
                color = Color(0x334A4D57),
                radius = diameter / 2f,
                style = Stroke(width = strokeWidth)
            )

            // Progress arc using theme primary
            val sweepAngle = animatedProgress * 360f
            drawArc(
                color = currentTheme.primary,
                startAngle = -90f,
                sweepAngle = sweepAngle,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Decorative wave at the bottom base using theme secondary
            val wavePath = Path().apply {
                val waveY = size.height * 0.82f
                moveTo(size.width * 0.18f, waveY)
                cubicTo(
                    size.width * 0.35f, waveY - 5.dp.toPx(),
                    size.width * 0.65f, waveY + 5.dp.toPx(),
                    size.width * 0.82f, waveY
                )
                lineTo(size.width * 0.82f, size.height)
                lineTo(size.width * 0.18f, size.height)
                close()
            }
            drawPath(
                path = wavePath,
                color = currentTheme.secondary.copy(alpha = 0.85f)
            )
        }

        // Inner Text Content
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(horizontal = 4.dp)
                .padding(bottom = 3.dp)
        ) {
            Text(
                text = activePrayerName,
                color = currentTheme.primary,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = countdownFormattedBn,
                color = Color.White,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 0.2.sp
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = "পরবর্তী: $nextPrayerName",
                color = Color(0xFFD1D5DB),
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}
