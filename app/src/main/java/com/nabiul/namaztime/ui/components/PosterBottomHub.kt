package com.nabiul.namaztime.ui.components

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nabiul.namaztime.data.model.DailyTeachingPost
import com.nabiul.namaztime.data.model.TeachingCategory
import com.nabiul.namaztime.ui.theme.ThemeManager
import com.nabiul.namaztime.util.BengaliFormatter
import com.nabiul.namaztime.util.ShareAppHelper

private data class QuickToolOption(
    val titleBn: String,
    val subtitleBn: String,
    val icon: ImageVector,
    val accentColor: Color,
    val onClick: () -> Unit
)

@Composable
fun PosterQuickDock(
    isAdminLoggedIn: Boolean,
    onScrollToTop: () -> Unit,
    onOpenDailyLearning: () -> Unit,
    onNavigateToQibla: () -> Unit,
    onNavigateToTasbeeh: () -> Unit,
    onOpenAdminMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentTheme = ThemeManager.currentTheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = currentTheme.backgroundBase.copy(alpha = 0.97f),
        shadowElevation = 10.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            HorizontalDivider(thickness = 1.2.dp, color = currentTheme.primary.copy(alpha = 0.55f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DockTabItem(
                    label = "নামাজ",
                    icon = Icons.Default.Mosque,
                    accent = currentTheme.primary,
                    highlighted = true,
                    onClick = onScrollToTop,
                    modifier = Modifier.weight(1f)
                )
                DockTabItem(
                    label = "শিক্ষা",
                    icon = Icons.Default.AutoStories,
                    accent = Color(0xFF10B981),
                    highlighted = false,
                    onClick = onOpenDailyLearning,
                    modifier = Modifier.weight(1f)
                )
                DockTabItem(
                    label = "কিবলা",
                    icon = Icons.Default.CompassCalibration,
                    accent = Color(0xFF38BDF8),
                    highlighted = false,
                    onClick = onNavigateToQibla,
                    modifier = Modifier.weight(1f)
                )
                DockTabItem(
                    label = "তসবিহ",
                    icon = Icons.Default.Schedule,
                    accent = Color(0xFFF59E0B),
                    highlighted = false,
                    onClick = onNavigateToTasbeeh,
                    modifier = Modifier.weight(1f)
                )
                DockTabItem(
                    label = "অ্যাডমিন",
                    icon = if (isAdminLoggedIn) Icons.Default.Shield else Icons.Default.AdminPanelSettings,
                    accent = Color(0xFFA78BFA),
                    highlighted = false,
                    onClick = onOpenAdminMode,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun DockTabItem(
    label: String,
    icon: ImageVector,
    accent: Color,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (highlighted) accent.copy(alpha = 0.14f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (highlighted) accent else Color(0xFFD1D5DB),
            modifier = Modifier.size(19.dp)
        )
        Text(
            text = label,
            color = if (highlighted) accent else Color(0xFFD1D5DB),
            fontSize = 10.5.sp,
            fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
fun PosterBottomHub(
    posts: List<DailyTeachingPost>,
    isAdminLoggedIn: Boolean,
    versionName: String,
    onSelectCategory: (String) -> Unit,
    onOpenAdminMode: () -> Unit,
    onOpenAnnualCalendar: () -> Unit,
    onNavigateToQibla: () -> Unit,
    onNavigateToTasbeeh: () -> Unit,
    onOpenThemes: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onCheckForUpdates: () -> Unit,
    onOpenAboutAdmins: () -> Unit,
    onOpenAboutDeveloper: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val publishedPosts = posts.filter { it.isPublished }
    val displayVersion = if (versionName.startsWith("v", ignoreCase = true)) versionName else "v$versionName"

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF04091A),
                        Color(0xFF071326),
                        Color(0xFF040A14)
                    )
                )
            )
            .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ======================================================
        // 1. "আজকের শিক্ষা" Category Hub
        // ======================================================
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF10B981), Color(0xFF059669))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoStories,
                            contentDescription = "আজকের শিক্ষা",
                            tint = Color.White,
                            modifier = Modifier.size(17.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "আজকের শিক্ষা",
                            color = Color.White,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "বিষয়ভিত্তিক কুরআন, হাদিস ও দ্বীনি জ্ঞান",
                            color = Color(0xFF34D399),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF10B981).copy(alpha = 0.16f))
                        .border(1.dp, Color(0xFF10B981).copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                        .clickable { onSelectCategory(TeachingCategory.ALL.id) }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "সব দেখুন",
                        color = Color(0xFF34D399),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = Color(0xFF34D399),
                        modifier = Modifier.size(13.dp)
                    )
                }
            }

            // 2-Column Category Grid (8 Categories)
            val categoryRows = TeachingCategory.entries.chunked(2)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                categoryRows.forEach { rowCats ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowCats.forEach { category ->
                            val count = if (category == TeachingCategory.ALL) {
                                publishedPosts.size
                            } else {
                                publishedPosts.count {
                                    it.categoryId.equals(category.id, ignoreCase = true)
                                }
                            }
                            CategoryHubCard(
                                category = category,
                                postCount = count,
                                onClick = { onSelectCategory(category.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(thickness = 1.dp, color = Color(0x22FFD600))

        // ======================================================
        // 2. Quick Access & All Previous Options (Starting with Admin Mode)
        // ======================================================
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Column {
                Text(
                    text = "অ্যাপ মেনু ও দ্রুত অ্যাক্সেস",
                    color = Color(0xFFFFD600),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "অ্যাডমিন মোড, ক্যালেন্ডার, কিবলা, তসবিহ ও সেটিংস",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp
                )
            }

            // Featured #1 Card: Admin Mode (অ্যাডমিন মোড)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color(0xFF2E1065),
                                Color(0xFF1E1B4B),
                                Color(0xFF172554)
                            )
                        )
                    )
                    .border(
                        width = 1.2.dp,
                        brush = Brush.horizontalGradient(
                            listOf(Color(0xFFA78BFA), Color(0xFFFFD600))
                        ),
                        shape = RoundedCornerShape(14.dp)
                    )
                    .clickable(onClick = onOpenAdminMode)
                    .padding(horizontal = 12.dp, vertical = 11.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFA78BFA).copy(alpha = 0.22f))
                                .border(1.dp, Color(0xFFA78BFA), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isAdminLoggedIn) Icons.Default.Shield else Icons.Default.Lock,
                                contentDescription = "অ্যাডমিন মোড",
                                tint = Color(0xFFE9D5FF),
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "অ্যাডমিন মোড",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            if (isAdminLoggedIn) Color(0xFF10B981).copy(alpha = 0.25f)
                                            else Color(0xFFF59E0B).copy(alpha = 0.22f)
                                        )
                                        .padding(horizontal = 6.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = if (isAdminLoggedIn) "সক্রিয়" else "লগইন",
                                        color = if (isAdminLoggedIn) Color(0xFF34D399) else Color(0xFFFBBF24),
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Text(
                                text = "পোস্ট, হিজরি তারিখ ও নামাজের সময়সূচী পরিচালনা",
                                color = Color(0xFFCBD5E1),
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color(0xFFFFD600),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            // 2-Column Grid of All Other App Options
            val toolOptions = listOf(
                QuickToolOption(
                    titleBn = "বাৎসরিক ক্যালেন্ডার",
                    subtitleBn = "৩৬৫ দিনের সূচী",
                    icon = Icons.Default.CalendarMonth,
                    accentColor = Color(0xFF10B981),
                    onClick = onOpenAnnualCalendar
                ),
                QuickToolOption(
                    titleBn = "কিবলা কম্পাস",
                    subtitleBn = "কাবার দিক নির্ণয়",
                    icon = Icons.Default.CompassCalibration,
                    accentColor = Color(0xFF38BDF8),
                    onClick = onNavigateToQibla
                ),
                QuickToolOption(
                    titleBn = "ডিজিটাল তসবিহ",
                    subtitleBn = "যিকির গণনা",
                    icon = Icons.Default.Schedule,
                    accentColor = Color(0xFFF59E0B),
                    onClick = onNavigateToTasbeeh
                ),
                QuickToolOption(
                    titleBn = "থিম কাস্টমাইজ",
                    subtitleBn = "রঙ পরিবর্তন করুন",
                    icon = Icons.Default.Palette,
                    accentColor = Color(0xFFEC4899),
                    onClick = onOpenThemes
                ),
                QuickToolOption(
                    titleBn = "সেটিংস",
                    subtitleBn = "অ্যালার্ম ও পছন্দ",
                    icon = Icons.Default.Settings,
                    accentColor = Color(0xFF60A5FA),
                    onClick = onNavigateToSettings
                ),
                QuickToolOption(
                    titleBn = "আপডেট চেক",
                    subtitleBn = "নতুন ভার্সন দেখুন",
                    icon = Icons.Default.RocketLaunch,
                    accentColor = Color(0xFFFB923C),
                    onClick = onCheckForUpdates
                ),
                QuickToolOption(
                    titleBn = "অ্যাডমিন পরিচিতি",
                    subtitleBn = "নাবিউল ও মনোয়ার",
                    icon = Icons.Default.SupervisorAccount,
                    accentColor = Color(0xFF818CF8),
                    onClick = onOpenAboutAdmins
                ),
                QuickToolOption(
                    titleBn = "ডেভেলপার পরিচিতি",
                    subtitleBn = "নাবিউল হাসান",
                    icon = Icons.Default.Verified,
                    accentColor = Color(0xFF2DD4BF),
                    onClick = onOpenAboutDeveloper
                )
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                toolOptions.chunked(2).forEach { rowTools ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowTools.forEach { tool ->
                            QuickToolCard(
                                tool = tool,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Share App + Version Footer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0F172A))
                    .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                    .clickable { ShareAppHelper.shareApp(context) }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share App",
                        tint = Color(0xFF38BDF8),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "অ্যাপ শেয়ার করুন (সদকায়ে জারিয়া)",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = displayVersion,
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun CategoryHubCard(
    category: TeachingCategory,
    postCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(category.badgeColorHex)
    val icon = categoryIconFor(category)

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF0F172A))
            .border(1.dp, accent.copy(alpha = 0.42f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = category.titleBn,
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = category.titleBn,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = category.titleEn,
                color = Color(0xFF94A3B8),
                fontSize = 9.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (postCount > 0) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(accent.copy(alpha = 0.18f))
                    .padding(horizontal = 5.dp, vertical = 2.dp)
            ) {
                Text(
                    text = BengaliFormatter.toBn(postCount.toString()),
                    color = accent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun QuickToolCard(
    tool: QuickToolOption,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF0F172A))
            .border(1.dp, tool.accentColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .clickable(onClick = tool.onClick)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(tool.accentColor.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = tool.icon,
                contentDescription = tool.titleBn,
                tint = tool.accentColor,
                modifier = Modifier.size(17.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = tool.titleBn,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = tool.subtitleBn,
                color = Color(0xFF94A3B8),
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun categoryIconFor(category: TeachingCategory): ImageVector {
    return when (category) {
        TeachingCategory.ALL -> Icons.Default.Apps
        TeachingCategory.HADITH -> Icons.Default.AutoStories
        TeachingCategory.QURAN -> Icons.Default.MenuBook
        TeachingCategory.NAMAZ -> Icons.Default.Mosque
        TeachingCategory.MASALA -> Icons.Default.Balance
        TeachingCategory.DUA -> Icons.Default.Favorite
        TeachingCategory.CHARACTER -> Icons.Default.Lightbulb
        TeachingCategory.GENERAL -> Icons.Default.School
    }
}

private fun shareAppIntent(context: Context) {
    try {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "নামাজের সময় - নির্ভুল ইসলামিক অ্যাপ")
            putExtra(
                Intent.EXTRA_TEXT,
                "নামাজের সময় অ্যাপটি ডাউনলোড করুন। ৩৬৫ দিনের সম্পূর্ণ অফলাইন বাৎসরিক সময়সূচী, কিবলা কম্পাস ও ডিজিটাল তসবিহ সহ চমৎকার ইসলামিক অ্যাপ!\nডাউনলোড লিংক: https://github.com/nabiulhasan30-droid/Namaz-Time/releases"
            )
        }
        context.startActivity(Intent.createChooser(intent, "শেয়ার করুন"))
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
