package com.nabiul.namaztime.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nabiul.namaztime.ui.theme.BengaliDisplayFont
import com.nabiul.namaztime.ui.theme.BengaliReaderFont
import com.nabiul.namaztime.ui.theme.ThemeManager
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PosterDomeHeader(
    onMenuClick: () -> Unit,
    onCalendarClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onShareClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val currentTheme = ThemeManager.currentTheme

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(currentTheme.backgroundBase)
    ) {
        // Theme-aware dome arch + luminous border drawn cleanly below status bar
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .matchParentSize()
        ) {
            val w = size.width
            val h = size.height
            val apexY = h * 0.16f
            val shoulderY = h * 0.54f

            val archPath = Path().apply {
                moveTo(0f, h)
                lineTo(0f, shoulderY)
                cubicTo(
                    w * 0.25f, shoulderY * 0.90f,
                    w * 0.42f, apexY + h * 0.16f,
                    w * 0.50f, apexY
                )
                cubicTo(
                    w * 0.58f, apexY + h * 0.16f,
                    w * 0.75f, shoulderY * 0.90f,
                    w, shoulderY
                )
                lineTo(w, h)
                close()
            }

            // Fill with rich theme dome gradient
            drawPath(
                path = archPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        currentTheme.posterDomeTop,
                        currentTheme.posterDomeBottom,
                        currentTheme.posterDomeTop
                    ),
                    startY = apexY,
                    endY = h
                )
            )

            // Outer & inner luminous arch border
            val borderPath = Path().apply {
                moveTo(0f, shoulderY)
                cubicTo(
                    w * 0.25f, shoulderY * 0.90f,
                    w * 0.42f, apexY + h * 0.16f,
                    w * 0.50f, apexY
                )
                cubicTo(
                    w * 0.58f, apexY + h * 0.16f,
                    w * 0.75f, shoulderY * 0.90f,
                    w, shoulderY
                )
            }

            drawPath(
                path = borderPath,
                color = currentTheme.archOuterBorder,
                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
            )
            drawPath(
                path = borderPath,
                color = currentTheme.archInnerBorder,
                style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top-corner navigation buttons cleanly below status bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeaderCornerIconButton(
                    icon = Icons.Default.Menu,
                    contentDescription = "Menu",
                    accentColor = currentTheme.primary,
                    onClick = onMenuClick
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HeaderCornerIconButton(
                        icon = Icons.Default.Share,
                        contentDescription = "Share App",
                        accentColor = currentTheme.primary,
                        onClick = onShareClick
                    )
                    HeaderCornerIconButton(
                        icon = Icons.Default.CalendarMonth,
                        contentDescription = "Annual Calendar",
                        accentColor = currentTheme.primary,
                        onClick = onCalendarClick
                    )
                    HeaderCornerIconButton(
                        icon = Icons.Default.Settings,
                        contentDescription = "Settings",
                        accentColor = currentTheme.primary,
                        onClick = onSettingsClick
                    )
                }
            }

            // Bismillah calligraphy medallion centered at dome apex
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(currentTheme.posterDomeBottom, currentTheme.posterDomeTop)
                        )
                    )
                    .border(1.3.dp, currentTheme.primary.copy(alpha = 0.8f), RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                    color = currentTheme.textSecondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Middle row: Masjid al-Nabawi (left), Quran Verse (center), Kaaba (right)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MasjidAlNabawiCanvas(
                    modifier = Modifier
                        .width(74.dp)
                        .height(72.dp)
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَّوْقُوتًا",
                        color = currentTheme.textSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        lineHeight = 19.sp
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "“নিশ্চয়ই সালাত নির্ধারিত সময়ে আদায় করা মু’মিনদের উপর ফার্য (ফরয)।” (সূরাহ্ আন-নিসা ৪/১০৩)",
                        color = currentTheme.textPrimary,
                        fontFamily = BengaliReaderFont,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        lineHeight = 14.sp
                    )
                }

                KaabaCanvas(
                    modifier = Modifier
                        .width(74.dp)
                        .height(72.dp)
                )
            }
        }
    }
}

@Composable
private fun HeaderCornerIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    accentColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(Color(0xB310141E))
            .border(1.2.dp, accentColor.copy(alpha = 0.65f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = accentColor,
            modifier = Modifier.size(17.dp)
        )
    }
}

@Composable
fun MasjidAlNabawiCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Left Minaret
        val minX = w * 0.10f
        val minW = w * 0.14f
        drawRect(
            color = Color(0xFFF5F0E1),
            topLeft = Offset(minX, h * 0.18f),
            size = Size(minW, h * 0.80f)
        )
        // Minaret balconies
        drawRect(
            color = Color(0xFFD7CCC8),
            topLeft = Offset(minX - 2.dp.toPx(), h * 0.34f),
            size = Size(minW + 4.dp.toPx(), 3.dp.toPx())
        )
        drawRect(
            color = Color(0xFFD7CCC8),
            topLeft = Offset(minX - 2.dp.toPx(), h * 0.56f),
            size = Size(minW + 4.dp.toPx(), 3.dp.toPx())
        )
        // Minaret pointed cap + gold finial
        val capPath = Path().apply {
            moveTo(minX, h * 0.18f)
            lineTo(minX + minW * 0.5f, h * 0.06f)
            lineTo(minX + minW, h * 0.18f)
            close()
        }
        drawPath(capPath, color = Color(0xFFE0D6C3))
        drawLine(
            color = Color(0xFFFFD600),
            start = Offset(minX + minW * 0.5f, h * 0.06f),
            end = Offset(minX + minW * 0.5f, h * 0.01f),
            strokeWidth = 1.5.dp.toPx()
        )

        // Green Dome (Gumbad-e-Khazra)
        val domeLeft = w * 0.24f
        val domeRight = w * 0.86f
        val domeCenter = (domeLeft + domeRight) * 0.5f
        val domeBaseY = h * 0.72f
        val domePath = Path().apply {
            moveTo(domeLeft, domeBaseY)
            cubicTo(
                domeLeft, h * 0.36f,
                domeCenter - w * 0.08f, h * 0.32f,
                domeCenter, h * 0.28f
            )
            cubicTo(
                domeCenter + w * 0.08f, h * 0.32f,
                domeRight, h * 0.36f,
                domeRight, domeBaseY
            )
            close()
        }
        drawPath(
            path = domePath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF00C853), Color(0xFF006024)),
                startY = h * 0.28f,
                endY = domeBaseY
            )
        )
        // Gold finial on Green Dome
        drawLine(
            color = Color(0xFFFFD600),
            start = Offset(domeCenter, h * 0.28f),
            end = Offset(domeCenter, h * 0.18f),
            strokeWidth = 1.8.dp.toPx()
        )
        drawCircle(
            color = Color(0xFFFFD600),
            radius = 2.dp.toPx(),
            center = Offset(domeCenter, h * 0.22f)
        )

        // Mosque base building & arches
        drawRect(
            color = Color(0xFFF3EFE6),
            topLeft = Offset(w * 0.06f, domeBaseY),
            size = Size(w * 0.88f, h * 0.28f)
        )
        drawRect(
            color = Color(0xFFC8E6C9),
            topLeft = Offset(w * 0.06f, domeBaseY),
            size = Size(w * 0.88f, 2.5.dp.toPx())
        )
        // Arched windows
        val archCount = 4
        val archSpacing = (w * 0.76f) / archCount
        for (i in 0 until archCount) {
            val ax = w * 0.15f + i * archSpacing
            drawRoundRect(
                color = Color(0xFF2E3B32),
                topLeft = Offset(ax, h * 0.78f),
                size = Size(archSpacing * 0.55f, h * 0.18f),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )
        }
    }
}

@Composable
fun KaabaCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Two background white minarets
        val minaretPositions = listOf(w * 0.20f, w * 0.72f)
        minaretPositions.forEach { mx ->
            val mw = w * 0.11f
            drawRect(
                color = Color(0xFFEEEEEE),
                topLeft = Offset(mx, h * 0.16f),
                size = Size(mw, h * 0.55f)
            )
            drawRect(
                color = Color(0xFFBDBDBD),
                topLeft = Offset(mx - 1.5.dp.toPx(), h * 0.30f),
                size = Size(mw + 3.dp.toPx(), 2.5.dp.toPx())
            )
            val cap = Path().apply {
                moveTo(mx, h * 0.16f)
                lineTo(mx + mw * 0.5f, h * 0.06f)
                lineTo(mx + mw, h * 0.16f)
                close()
            }
            drawPath(cap, color = Color(0xFFE0E0E0))
            drawLine(
                color = Color(0xFFFFD600),
                start = Offset(mx + mw * 0.5f, h * 0.06f),
                end = Offset(mx + mw * 0.5f, h * 0.02f),
                strokeWidth = 1.4.dp.toPx()
            )
        }

        // Kaaba black cube
        val kLeft = w * 0.24f
        val kTop = h * 0.42f
        val kW = w * 0.56f
        val kH = h * 0.56f
        drawRect(
            color = Color(0xFF111111),
            topLeft = Offset(kLeft, kTop),
            size = Size(kW, kH)
        )
        drawRect(
            color = Color(0xFF333333),
            topLeft = Offset(kLeft, kTop),
            size = Size(kW, kH),
            style = Stroke(width = 1.dp.toPx())
        )

        // Golden Kiswah calligraphy band
        drawRect(
            color = Color(0xFFFFD54F),
            topLeft = Offset(kLeft, kTop + kH * 0.20f),
            size = Size(kW, kH * 0.13f)
        )
        drawRect(
            color = Color(0xFFB28704),
            topLeft = Offset(kLeft, kTop + kH * 0.23f),
            size = Size(kW, kH * 0.07f)
        )

        // Golden Kaaba door
        drawRect(
            color = Color(0xFFFFCA28),
            topLeft = Offset(kLeft + kW * 0.62f, kTop + kH * 0.48f),
            size = Size(kW * 0.18f, kH * 0.34f)
        )

        // White marble Mataf floor
        drawRect(
            color = Color(0xFFE0E0E0),
            topLeft = Offset(w * 0.08f, h * 0.95f),
            size = Size(w * 0.84f, h * 0.05f)
        )
    }
}

@Composable
fun IndianFlagCanvas(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .border(0.8.dp, Color(0x99FFFFFF))
    ) {
        val w = size.width
        val h = size.height
        val stripeH = h / 3f

        // Saffron
        drawRect(
            color = Color(0xFFFF9933),
            topLeft = Offset(0f, 0f),
            size = Size(w, stripeH)
        )
        // White
        drawRect(
            color = Color.White,
            topLeft = Offset(0f, stripeH),
            size = Size(w, stripeH)
        )
        // Green
        drawRect(
            color = Color(0xFF138808),
            topLeft = Offset(0f, stripeH * 2f),
            size = Size(w, stripeH)
        )

        // Ashoka Chakra
        val center = Offset(w / 2f, h / 2f)
        val radius = stripeH * 0.38f
        val navy = Color(0xFF000080)
        drawCircle(
            color = navy,
            radius = radius,
            center = center,
            style = Stroke(width = 1.2.dp.toPx())
        )
        for (i in 0 until 24) {
            val angle = (i * 15.0) * PI / 180.0
            val endX = center.x + (radius * cos(angle)).toFloat()
            val endY = center.y + (radius * sin(angle)).toFloat()
            drawLine(
                color = navy,
                start = center,
                end = Offset(endX, endY),
                strokeWidth = 0.6.dp.toPx()
            )
        }
    }
}

@Composable
fun GradientBannerPill(
    text: String,
    fontSize: TextUnit = 17.sp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFF1E3C98),
                        Color(0xFFD81B60),
                        Color(0xFFFF7043),
                        Color(0xFFFFCA28),
                        Color(0xFFFF7043),
                        Color(0xFFD81B60),
                        Color(0xFF1E3C98)
                    )
                )
            )
            .border(1.2.dp, Color(0x99FFFFFF), RoundedCornerShape(50))
            .padding(horizontal = 20.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.White,
            fontFamily = BengaliDisplayFont,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}
