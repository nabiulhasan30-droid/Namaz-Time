package com.nabiul.namaztime.ui.screens

import android.widget.Toast
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nabiul.namaztime.data.model.DayPrayerSchedule
import com.nabiul.namaztime.data.model.PrayerTimeItem
import com.nabiul.namaztime.ui.components.*
import com.nabiul.namaztime.ui.viewmodel.DailyLearningViewModel
import com.nabiul.namaztime.ui.viewmodel.PrayerViewModel
import com.nabiul.namaztime.util.BengaliFormatter
import kotlinx.coroutines.launch

private data class PosterWaqtRow(
    val nameBn: String,
    val startTimeBn: String,
    val endTimeBn: String,
    val isActive: Boolean = false,
    val prayerId: String? = null
)

@Composable
fun MainPrayerScreen(
    viewModel: PrayerViewModel,
    dailyLearningViewModel: DailyLearningViewModel = viewModel(),
    onNavigateToDailyLearning: () -> Unit = {},
    onNavigateToAdminDashboard: () -> Unit = {},
    onNavigateToQibla: () -> Unit = {},
    onNavigateToTasbeeh: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    onCheckForUpdates: () -> Unit = {},
    versionName: String = "v56",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val schedule by viewModel.scheduleState.collectAsState()
    val isAdminLoggedIn by dailyLearningViewModel.isAdminLoggedIn.collectAsState()

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    var showAboutAdmins by remember { mutableStateOf(false) }
    var showAboutDeveloper by remember { mutableStateOf(false) }
    var showAboutApp by remember { mutableStateOf(false) }
    var showThemeChooser by remember { mutableStateOf(false) }
    var showAnnualCalendar by remember { mutableStateOf(false) }
    var showAdminLoginDialog by remember { mutableStateOf(false) }

    val openAdminMode = {
        if (isAdminLoggedIn) {
            onNavigateToAdminDashboard()
        } else {
            showAdminLoginDialog = true
        }
    }

    if (showAdminLoginDialog) {
        AdminLoginDialog(
            initialEmail = "",
            onDismiss = { showAdminLoginDialog = false },
            onLogin = { email, pass -> dailyLearningViewModel.loginAdminSuspend(email, pass) },
            onLoginSuccess = {
                showAdminLoginDialog = false
                Toast.makeText(context, "অ্যাডমিন লগইন সফল হয়েছে!", Toast.LENGTH_SHORT).show()
                onNavigateToAdminDashboard()
            }
        )
    }
    if (showAboutAdmins) {
        AboutAdminsDialog(onDismiss = { showAboutAdmins = false })
    }
    if (showAboutDeveloper) {
        AboutDeveloperDialog(onDismiss = { showAboutDeveloper = false })
    }
    if (showAboutApp) {
        AboutAppDialog(onDismiss = { showAboutApp = false })
    }
    if (showThemeChooser) {
        ThemeChooserDialog(onDismiss = { showThemeChooser = false })
    }
    if (showAnnualCalendar) {
        AnnualCalendarDialog(onDismiss = { showAnnualCalendar = false })
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            AppDrawerContent(
                onNavigateToHome = {
                    coroutineScope.launch { drawerState.close() }
                },
                onNavigateToDailyLearning = onNavigateToDailyLearning,
                onOpenAnnualCalendar = { showAnnualCalendar = true },
                onNavigateToQibla = onNavigateToQibla,
                onNavigateToTasbeeh = onNavigateToTasbeeh,
                onOpenThemes = { showThemeChooser = true },
                onNavigateToSettings = onNavigateToSettings,
                onOpenAboutAdmins = { showAboutAdmins = true },
                onOpenAboutDeveloper = { showAboutDeveloper = true },
                onOpenAboutApp = { showAboutApp = true },
                onCheckForUpdates = onCheckForUpdates,
                versionName = versionName,
                onCloseDrawer = {
                    coroutineScope.launch { drawerState.close() }
                }
            )
        }
    ) {
        val scrollState = rememberScrollState()
        val curSchedule = schedule

        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = Color.Black,
            bottomBar = {
                PosterQuickDock(
                    isAdminLoggedIn = isAdminLoggedIn,
                    onScrollToTop = {
                        coroutineScope.launch { scrollState.animateScrollTo(0) }
                    },
                    onOpenDailyLearning = {
                        dailyLearningViewModel.selectCategory("all")
                        onNavigateToDailyLearning()
                    },
                    onNavigateToQibla = onNavigateToQibla,
                    onNavigateToTasbeeh = onNavigateToTasbeeh,
                    onOpenAdminMode = openAdminMode
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .padding(bottom = innerPadding.calculateBottomPadding())
                    .verticalScroll(scrollState)
            ) {
            // 1. Top dark-green Islamic dome/arch header with Bismillah, Masjid al-Nabawi, Kaaba, & Quran verse
            PosterDomeHeader(
                onMenuClick = { coroutineScope.launch { drawerState.open() } },
                onCalendarClick = { showAnnualCalendar = true },
                onSettingsClick = onNavigateToSettings
            )

            // Gold divider
            HorizontalDivider(thickness = 1.5.dp, color = Color(0xFFFFD600))

            // 2. "আজকের ক্যালেন্ডার" pill banner with Indian flags on left and right
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF000428))
                    .padding(horizontal = 6.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IndianFlagCanvas(
                    modifier = Modifier
                        .width(56.dp)
                        .height(34.dp)
                )

                GradientBannerPill(
                    text = "আজকের ক্যালেন্ডার",
                    fontSize = 16.sp
                )

                IndianFlagCanvas(
                    modifier = Modifier
                        .width(56.dp)
                        .height(34.dp)
                )
            }

            // Gold divider
            HorizontalDivider(thickness = 1.5.dp, color = Color(0xFFFFD600))

            // 3. Deep royal-blue live date section
            PosterDateBanner(schedule = curSchedule)

            // Cyan-blue & gold divider
            HorizontalDivider(thickness = 2.dp, color = Color(0xFF00B0FF))

            // 4. Main two-column deep-blue table
            PosterMainTable(
                schedule = curSchedule,
                onRowClick = { prayerId ->
                    if (prayerId != null) {
                        viewModel.toggleAlarmMode(prayerId)
                    }
                },
                onBlogClick = {
                    dailyLearningViewModel.selectCategory("all")
                    onNavigateToDailyLearning()
                }
            )

            // Gold divider
            HorizontalDivider(thickness = 1.5.dp, color = Color(0xFFFFD600))

            // 5. Bottom blue/yellow bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0014D6))
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "“কিয়ামতের দিন পয়লা হিসাব নেওয়া হবে সালাতের।”",
                    color = Color(0xFFFFEA00),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
            }
            }
        }
    }
}

@Composable
private fun PosterDateBanner(schedule: DayPrayerSchedule?) {
    val line1: String
    val line2: String

    if (schedule != null) {
        val gregParts = schedule.gregorianDateBn.split(",")
        val weekdayBn = gregParts.getOrNull(0)?.trim().orEmpty()
        val gregRest = gregParts.getOrNull(1)?.trim().orEmpty()

        val hijriFormatted = schedule.hijriDateBn
            .replace(",", "")
            .replace("হিজরি", "হিজরী")
            .trim()

        val bengaliFormatted = schedule.bengaliDateBn
            .replace(",", "")
            .trim()

        line1 = if (weekdayBn.isNotEmpty()) {
            "আজ $weekdayBn। $hijriFormatted।"
        } else {
            "$hijriFormatted।"
        }
        line2 = "$gregRest খ্রিষ্টাব্দ। $bengaliFormatted।"
    } else {
        line1 = "আজকের তারিখ লোড হচ্ছে..."
        line2 = ""
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF00085C))
            .padding(horizontal = 8.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = line1,
            color = Color.White,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        if (line2.isNotEmpty()) {
            Text(
                text = line2,
                color = Color.White,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun PosterMainTable(
    schedule: DayPrayerSchedule?,
    onRowClick: (String?) -> Unit,
    onBlogClick: () -> Unit
) {
    val rows = remember(schedule) { buildPosterRows(schedule) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .background(Color(0xFF000A6E))
    ) {
        // Left column: Prayer Timetable
        Column(
            modifier = Modifier
                .weight(0.60f)
                .padding(top = 6.dp, bottom = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GradientBannerPill(
                text = "নামাজের সময়সূচী",
                fontSize = 14.5.sp,
                modifier = Modifier.padding(horizontal = 6.dp)
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Column headers: ওয়াক্ত | আরম্ভ | শেষ
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ওয়াক্ত",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1.1f),
                    textAlign = TextAlign.Start
                )
                Text(
                    text = "আরম্ভ",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "শেষ",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
            }

            HorizontalDivider(
                thickness = 1.2.dp,
                color = Color(0xFF29B6F6),
                modifier = Modifier.padding(vertical = 3.dp)
            )

            // 8 Waqt rows
            rows.forEach { row ->
                val rowBg = if (row.isActive) Color(0x3300E5FF) else Color.Transparent
                val nameColor = if (row.isActive) Color(0xFFFFEA00) else Color(0xFFE3F2FD)
                val timeColor = if (row.isActive) Color(0xFFFFEA00) else Color.White

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(rowBg)
                        .clickable { onRowClick(row.prayerId) }
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = row.nameBn,
                        color = nameColor,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1.1f),
                        textAlign = TextAlign.Start
                    )
                    Text(
                        text = row.startTimeBn,
                        color = timeColor,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = row.endTimeBn,
                        color = timeColor,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Vertical cyan border between columns
        Box(
            modifier = Modifier
                .width(1.5.dp)
                .fillMaxHeight()
                .background(Color(0xFF29B6F6))
        )

        // Right column: Publication box + Note box
        Column(
            modifier = Modifier
                .weight(0.40f)
                .padding(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Top maroon/red rounded box: প্রকাশনায় :
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF6B0000))
                    .border(1.5.dp, Color(0xFFFFD600), RoundedCornerShape(12.dp))
                    .padding(horizontal = 6.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "প্রকাশনায় :",
                        color = Color(0xFFFFE082),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "মাও: নাবিউল হাসান",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "হা: মনোয়ার রহমান",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            HorizontalDivider(thickness = 1.dp, color = Color(0xFF29B6F6))

            // Bottom Note box
            Text(
                text = buildAnnotatedString {
                    withStyle(
                        SpanStyle(
                            color = Color(0xFFFFE082),
                            fontWeight = FontWeight.Bold
                        )
                    ) {
                        append("নোটঃ - ")
                    }
                    withStyle(
                        SpanStyle(
                            color = Color.White,
                            fontWeight = FontWeight.Medium
                        )
                    ) {
                        append(
                            "এটি কলকাতা ও পার্শ্ববর্তী অঞ্চলের সময়সূচী , কলকাতা থেকে প্রতি ১৭ মাইল বা ২৮ কি.মি. পূর্বের স্থানগুলিতে ১ মিনিট বিয়োগ এবং প্রতি ১৭ মাইল বা ২৮ কি.মি. পশ্চিমে অবস্থিত স্থানগুলিতে ১ মিনিট যোগ করলে উক্ত স্থানের ওয়াক্ত জানা যাবে ।"
                        )
                    }
                },
                fontSize = 11.5.sp,
                lineHeight = 15.5.sp,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Stylish Glowing "আমাদের ব্লগ" + "Click Here" Card
            OurBlogSpotlightCard(onClick = onBlogClick)
        }
    }
}

@Composable
private fun OurBlogSpotlightCard(
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "blogGlow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    val borderColor by infiniteTransition.animateColor(
        initialValue = Color(0xFFFFD600),
        targetValue = Color(0xFF00E676),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "borderColor"
    )

    val shape = RoundedCornerShape(14.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                drawRoundRect(
                    color = borderColor.copy(alpha = glowAlpha * 0.45f),
                    cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx())
                )
            }
            .shadow(
                elevation = (8f + 8f * glowAlpha).dp,
                shape = shape,
                ambientColor = borderColor,
                spotColor = borderColor
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0B3B2B),
                        Color(0xFF061B3A)
                    )
                )
            )
            .border(
                width = 1.8.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        borderColor.copy(alpha = glowAlpha),
                        Color(0xFFFFEA00),
                        Color(0xFF38BDF8).copy(alpha = glowAlpha)
                    )
                ),
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AutoStories,
                    contentDescription = null,
                    tint = Color(0xFFFFEA00),
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "আমাদের ব্লগ",
                    color = Color.White,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
            }

            Box(
                modifier = Modifier
                    .scale(pulseScale)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFFFFD600),
                                Color(0xFF00E676)
                            )
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = glowAlpha),
                        shape = RoundedCornerShape(50)
                    )
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "✨ Click Here ✨",
                    color = Color(0xFF04120B),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}

private fun buildPosterRows(schedule: DayPrayerSchedule?): List<PosterWaqtRow> {
    val byId = schedule?.prayers?.associateBy { it.id }.orEmpty()

    fun formatSlot(item: PrayerTimeItem?): String {
        if (item == null) return "--"
        return BengaliFormatter.toBn(item.timeFormattedEn.replace(":", "-"))
    }

    fun isSlotActive(vararg ids: String): Boolean {
        val activeId = schedule?.activePrayer?.id ?: return false
        return ids.any { it == activeId }
    }

    return listOf(
        PosterWaqtRow(
            nameBn = "ফজর",
            startTimeBn = "${formatSlot(byId["fajr_start"])},",
            endTimeBn = formatSlot(byId["fajr_end"]),
            isActive = isSlotActive("fajr_start"),
            prayerId = "fajr_start"
        ),
        PosterWaqtRow(
            nameBn = "ইশরাক",
            startTimeBn = "${formatSlot(byId["ishraq_start"])},",
            endTimeBn = formatSlot(byId["chasht_start"]),
            isActive = isSlotActive("ishraq_start", "chasht_start"),
            prayerId = "ishraq_start"
        ),
        PosterWaqtRow(
            nameBn = "জোয়াল",
            startTimeBn = "${formatSlot(byId["zawal_start"])},",
            endTimeBn = formatSlot(byId["zuhr_start"]),
            isActive = isSlotActive("zawal_start"),
            prayerId = "zawal_start"
        ),
        PosterWaqtRow(
            nameBn = "যোহর",
            startTimeBn = "${formatSlot(byId["zuhr_start"])},",
            endTimeBn = formatSlot(byId["asr_start"]),
            isActive = isSlotActive("zuhr_start"),
            prayerId = "zuhr_start"
        ),
        PosterWaqtRow(
            nameBn = "আসর",
            startTimeBn = "${formatSlot(byId["asr_start"])},",
            endTimeBn = formatSlot(byId["asr_end"] ?: byId["maghrib_start"]),
            isActive = isSlotActive("asr_start"),
            prayerId = "asr_start"
        ),
        PosterWaqtRow(
            nameBn = "মাগরিব",
            startTimeBn = "${formatSlot(byId["maghrib_start"])},",
            endTimeBn = formatSlot(byId["isha_start"]),
            isActive = isSlotActive("maghrib_start"),
            prayerId = "maghrib_start"
        ),
        PosterWaqtRow(
            nameBn = "ঈশা",
            startTimeBn = "${formatSlot(byId["isha_start"])},",
            endTimeBn = "=  =",
            isActive = isSlotActive("isha_start"),
            prayerId = "isha_start"
        ),
        PosterWaqtRow(
            nameBn = "তাহাজ্জুদ",
            startTimeBn = "${formatSlot(byId["tahajjud_start"])},",
            endTimeBn = formatSlot(byId["fajr_start"]),
            isActive = isSlotActive("tahajjud_start"),
            prayerId = "tahajjud_start"
        )
    )
}
