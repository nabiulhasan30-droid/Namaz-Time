package com.nabiul.namaztime.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nabiul.namaztime.calculation.HijriCalendarHelper
import com.nabiul.namaztime.data.model.DailyTeachingPost
import com.nabiul.namaztime.data.model.TeachingCategory
import com.nabiul.namaztime.data.remote.UserAnalyticsReport
import com.nabiul.namaztime.ui.components.RichTextFormatter
import com.nabiul.namaztime.ui.components.ThemeChooserDialog
import com.nabiul.namaztime.ui.theme.CardBackground
import com.nabiul.namaztime.ui.theme.DarkBackground
import com.nabiul.namaztime.ui.theme.ThemeManager
import com.nabiul.namaztime.ui.viewmodel.DailyLearningViewModel
import com.nabiul.namaztime.util.BengaliFormatter
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    viewModel: DailyLearningViewModel,
    onBack: () -> Unit,
    onNavigateToTimetableEditor: () -> Unit = {}
) {
    val context = LocalContext.current
    val currentTheme = ThemeManager.currentTheme
    val coroutineScope = rememberCoroutineScope()

    val posts by viewModel.posts.collectAsState()
    val isSyncing by viewModel.isSyncing.collectAsState()
    val calendarConfig by viewModel.calendarConfig.collectAsState()

    var showPostEditor by remember { mutableStateOf(false) }
    var editingPost by remember { mutableStateOf<DailyTeachingPost?>(null) }
    var postToDelete by remember { mutableStateOf<DailyTeachingPost?>(null) }
    var showFirebaseConfigDialog by remember { mutableStateOf(false) }
    var showPasswordChangeDialog by remember { mutableStateOf(false) }
    var showHijriCustomizerDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }

    var analyticsReport by remember { mutableStateOf<UserAnalyticsReport?>(null) }
    var isAnalyticsLoading by remember { mutableStateOf(true) }

    fun refreshAnalytics() {
        isAnalyticsLoading = true
        viewModel.fetchUserAnalytics { res ->
            isAnalyticsLoading = false
            res.onSuccess { analyticsReport = it }
        }
    }

    LaunchedEffect(Unit) {
        while (isActive) {
            refreshAnalytics()
            delay(10_000L) // Real-time refresh every 10 seconds
        }
    }

    if (showThemeDialog) {
        ThemeChooserDialog(
            onDismiss = { showThemeDialog = false },
            onThemeSelected = { selectedTheme ->
                viewModel.updateGlobalTheme(selectedTheme) { success ->
                    val msg = if (success) {
                        "${selectedTheme.nameBn} সব ইউজারের জন্য আপডেট হয়েছে!"
                    } else {
                        "থিম লোকালি সেভ হয়েছে (ক্লাউড সিঙ্ক ব্যর্থ)"
                    }
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    // Dialog for Hijri Date Customizer
    if (showHijriCustomizerDialog) {
        HijriDateCustomizerDialog(
            initialAdjustmentDays = calendarConfig.adjustmentDays,
            onDismiss = { showHijriCustomizerDialog = false },
            onSaveAdjustment = { adjDays, dateBn ->
                viewModel.updateHijriAdjustment(adjDays, dateBn) { success ->
                    if (success) {
                        Toast.makeText(context, "Hijri date adjustment synced to cloud!", Toast.LENGTH_SHORT).show()
                    }
                }
                showHijriCustomizerDialog = false
            }
        )
    }

    // Dialog for creating or editing post
    if (showPostEditor) {
        AdminPostEditorDialog(
            initialPost = editingPost,
            defaultAuthorName = viewModel.getAdminName(),
            onDismiss = {
                showPostEditor = false
                editingPost = null
            },
            onSavePost = { post ->
                viewModel.savePost(post)
                showPostEditor = false
                editingPost = null
            }
        )
    }

    // Delete confirmation dialog
    if (postToDelete != null) {
        AlertDialog(
            onDismissRequest = { postToDelete = null },
            title = { Text("Delete this post?", color = Color.White) },
            text = {
                Text(
                    "\"${postToDelete?.title}\" will be permanently deleted.",
                    color = Color(0xFFD1D5DB)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val id = postToDelete?.id ?: return@Button
                        viewModel.deletePost(id) {
                            Toast.makeText(context, "Post deleted successfully", Toast.LENGTH_SHORT).show()
                        }
                        postToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                ) {
                    Text("Delete", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { postToDelete = null }) {
                    Text("Cancel", color = Color(0xFF9CA3AF))
                }
            },
            containerColor = DarkBackground
        )
    }

    // Firebase Settings Dialog
    if (showFirebaseConfigDialog) {
        var projectIdInput by remember { mutableStateOf(viewModel.getFirebaseProjectId()) }
        AlertDialog(
            onDismissRequest = { showFirebaseConfigDialog = false },
            title = { Text("Firebase Cloud Settings", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Enter Firebase Project ID (where Firestore database is configured):",
                        color = Color(0xFFD1D5DB),
                        fontSize = 13.sp
                    )
                    OutlinedTextField(
                        value = projectIdInput,
                        onValueChange = { projectIdInput = it },
                        label = { Text("Firebase Project ID") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = currentTheme.primary,
                            unfocusedBorderColor = Color(0xFF374151),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateFirebaseProjectId(projectIdInput.trim())
                        Toast.makeText(context, "Firebase Project ID saved", Toast.LENGTH_SHORT).show()
                        showFirebaseConfigDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = currentTheme.primary)
                ) {
                    Text("Save", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showFirebaseConfigDialog = false }) {
                    Text("Cancel", color = Color(0xFF9CA3AF))
                }
            },
            containerColor = DarkBackground
        )
    }

    // Change Password Dialog with Master Password Verification
    if (showPasswordChangeDialog) {
        var masterPass by remember { mutableStateOf("") }
        var masterPassVisible by remember { mutableStateOf(false) }
        var newPass by remember { mutableStateOf("") }
        var confirmPass by remember { mutableStateOf("") }
        var newPassVisible by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showPasswordChangeDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = currentTheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Change Admin Password", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Provide secret master password to update admin credentials.",
                        color = Color(0xFF9CA3AF),
                        fontSize = 12.5.sp
                    )

                    if (error != null) {
                        Text(
                            text = error ?: "",
                            color = Color(0xFFEF4444),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // Master Password Field
                    OutlinedTextField(
                        value = masterPass,
                        onValueChange = {
                            masterPass = it
                            error = null
                        },
                        label = { Text("Master Password") },
                        placeholder = { Text("Enter master password...") },
                        singleLine = true,
                        visualTransformation = if (masterPassVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = { masterPassVisible = !masterPassVisible }) {
                                Icon(
                                    imageVector = if (masterPassVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = "Toggle visibility",
                                    tint = Color.Gray
                                )
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = currentTheme.primary,
                            unfocusedBorderColor = Color(0xFF374151),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedLabelColor = currentTheme.primary,
                            unfocusedLabelColor = Color.Gray
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // New Password Field
                    OutlinedTextField(
                        value = newPass,
                        onValueChange = {
                            newPass = it
                            error = null
                        },
                        label = { Text("New Password") },
                        placeholder = { Text("Enter new password...") },
                        singleLine = true,
                        visualTransformation = if (newPassVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = { newPassVisible = !newPassVisible }) {
                                Icon(
                                    imageVector = if (newPassVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = "Toggle visibility",
                                    tint = Color.Gray
                                )
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = currentTheme.primary,
                            unfocusedBorderColor = Color(0xFF374151),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedLabelColor = currentTheme.primary,
                            unfocusedLabelColor = Color.Gray
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Confirm New Password Field
                    OutlinedTextField(
                        value = confirmPass,
                        onValueChange = {
                            confirmPass = it
                            error = null
                        },
                        label = { Text("Confirm New Password") },
                        placeholder = { Text("Re-enter new password...") },
                        singleLine = true,
                        visualTransformation = if (newPassVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = currentTheme.primary,
                            unfocusedBorderColor = Color(0xFF374151),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedLabelColor = currentTheme.primary,
                            unfocusedLabelColor = Color.Gray
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmedMaster = masterPass.trim()
                        if (trimmedMaster.isEmpty()) {
                            error = "Please enter master password!"
                            return@Button
                        }
                        if (trimmedMaster != "9734322338") {
                            error = "Master password is incorrect! Permission denied."
                            return@Button
                        }
                        if (newPass.length < 4) {
                            error = "New password must be at least 4 characters!"
                            return@Button
                        }
                        if (newPass != confirmPass) {
                            error = "Passwords do not match!"
                            return@Button
                        }
                        coroutineScope.launch {
                            val success = viewModel.changeAdminPasswordWithMaster(trimmedMaster, newPass)
                            if (success) {
                                Toast.makeText(context, "Admin password updated & synced to cloud!", Toast.LENGTH_SHORT).show()
                                showPasswordChangeDialog = false
                            } else {
                                error = "Master password incorrect or change failed!"
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = currentTheme.primary)
                ) {
                    Text("Change Password", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPasswordChangeDialog = false }) {
                    Text("Cancel", color = Color(0xFF9CA3AF))
                }
            },
            containerColor = DarkBackground
        )
    }

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Admin Dashboard",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Super Admin Control Center",
                            color = currentTheme.primary,
                            fontSize = 11.5.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    // Firebase Cloud Sync
                    IconButton(
                        onClick = {
                            viewModel.syncWithCloud { success, msg ->
                                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                            }
                        }
                    ) {
                        if (isSyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = currentTheme.primary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.CloudSync,
                                contentDescription = "Cloud Sync",
                                tint = currentTheme.primary
                            )
                        }
                    }

                    // Settings / Password
                    IconButton(onClick = { showPasswordChangeDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.LockReset,
                            contentDescription = "Change Password",
                            tint = Color.White
                        )
                    }

                    // Logout
                    IconButton(
                        onClick = {
                            viewModel.logoutAdmin()
                            Toast.makeText(context, "Admin logged out successfully", Toast.LENGTH_SHORT).show()
                            onBack()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Logout",
                            tint = Color(0xFFEF4444)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xDD0D0E12)
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    editingPost = null
                    showPostEditor = true
                },
                containerColor = currentTheme.primary,
                contentColor = Color.Black,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Create New Post", fontWeight = FontWeight.Bold) }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Real-Time User Analytics Card (লাইভ ব্যবহারকারী রিপোর্ট)
            item {
                val report = analyticsReport
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CardBackground)
                        .border(1.2.dp, Color(0xFF10B981).copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF10B981))
                                )
                                Text(
                                    text = "রিয়েল-টাইম ব্যবহারকারী রিপোর্ট",
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            IconButton(
                                onClick = { refreshAnalytics() },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Refresh Analytics",
                                    tint = Color(0xFF34D399),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AnalyticsStatTile(
                                label = "এখন অনলাইনে",
                                value = if (report != null) BengaliFormatter.toBn(report.liveNowUsers.toString()) else "...",
                                accent = Color(0xFF10B981),
                                modifier = Modifier.weight(1f)
                            )
                            AnalyticsStatTile(
                                label = "আজকের ইউজার",
                                value = if (report != null) BengaliFormatter.toBn(report.todayActiveUsers.toString()) else "...",
                                accent = Color(0xFF38BDF8),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AnalyticsStatTile(
                                label = "গত ৭ দিনে সক্রিয়",
                                value = if (report != null) BengaliFormatter.toBn(report.last7DaysUsers.toString()) else "...",
                                accent = Color(0xFFF59E0B),
                                modifier = Modifier.weight(1f)
                            )
                            AnalyticsStatTile(
                                label = "মোট ব্যবহারকারী",
                                value = if (report != null) BengaliFormatter.toBn(report.totalUsers.toString()) else "...",
                                accent = currentTheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (isAnalyticsLoading && report == null) {
                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth(),
                                color = Color(0xFF10B981),
                                trackColor = Color(0x22FFFFFF)
                            )
                        }
                    }
                }
            }

            // Global Theme Manager Card (সব ইউজারের জন্য থিম পরিবর্তন)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CardBackground)
                        .border(1.2.dp, currentTheme.primary.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                        .clickable { showThemeDialog = true }
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(currentTheme.primary.copy(alpha = 0.18f))
                                    .border(1.2.dp, currentTheme.primary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = currentTheme.icon,
                                    contentDescription = null,
                                    tint = currentTheme.primary,
                                    modifier = Modifier.size(21.dp)
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "অ্যাপ থিম কন্ট্রোল (গ্লোবাল)",
                                    color = Color.White,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "বর্তমান: ${currentTheme.nameBn}",
                                    color = currentTheme.primary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Button(
                            onClick = { showThemeDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = currentTheme.primary),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("পরিবর্তন", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Stats Overview Card
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Total Posts Card
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(CardBackground)
                            .border(1.dp, currentTheme.primary.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                            .padding(14.dp)
                    ) {
                        Column {
                            Text(
                                text = "Total Published Posts",
                                color = Color(0xFF9CA3AF),
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${posts.size}",
                                color = currentTheme.primary,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Firebase Status Card
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(CardBackground)
                            .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(14.dp))
                            .padding(14.dp)
                    ) {
                        Column {
                            Text(
                                text = "Firebase Project",
                                color = Color(0xFF9CA3AF),
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = viewModel.getFirebaseProjectId(),
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            TextButton(
                                onClick = { showFirebaseConfigDialog = true },
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier.height(24.dp)
                            ) {
                                Text(
                                    text = "Configure →",
                                    color = currentTheme.primary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }

            // Hijri Date Management Card (হিজরি তারিখ নিয়ন্ত্রণ ও ক্লাউড সিঙ্ক)
            item {
                val currentCal = remember { Calendar.getInstance() }
                val currentHijri = remember(calendarConfig.adjustmentDays) {
                    HijriCalendarHelper.getHijriDate(currentCal, adjustmentDays = calendarConfig.adjustmentDays)
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CardBackground)
                        .border(1.dp, currentTheme.primary.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(currentTheme.primary.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CalendarMonth,
                                        contentDescription = null,
                                        tint = currentTheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Hijri Calendar Adjustment",
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Offset: ${if (calendarConfig.adjustmentDays > 0) "+${calendarConfig.adjustmentDays}" else if (calendarConfig.adjustmentDays < 0) "${calendarConfig.adjustmentDays}" else "Default (0)"} days",
                                        color = currentTheme.primary,
                                        fontSize = 11.5.sp
                                    )
                                }
                            }

                            // Button to open full date picker dialog
                            OutlinedButton(
                                onClick = { showHijriCustomizerDialog = true },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, currentTheme.primary.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = "Adjust Date ✎",
                                    color = currentTheme.primary,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Active Hijri Date Display
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF131A26))
                                .padding(vertical = 10.dp, horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "Currently Active Hijri Date (Displayed in App):",
                                    color = Color(0xFF9CA3AF),
                                    fontSize = 11.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${BengaliFormatter.toBn(currentHijri.day)} ${currentHijri.monthNameBn}, ${BengaliFormatter.toBn(currentHijri.year)} হিজরি",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Quick 1-tap offset buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val quickOffsets = listOf(-1, 0, 1, 2)
                            quickOffsets.forEach { offset ->
                                val isSelected = calendarConfig.adjustmentDays == offset
                                val label = when (offset) {
                                    -1 -> "-1 Day"
                                    0 -> "Default"
                                    1 -> "+1 Day"
                                    2 -> "+2 Days"
                                    else -> "$offset"
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (isSelected) currentTheme.primary
                                             else Color(0xFF1E2330)
                                        )
                                        .border(
                                            1.dp,
                                            if (isSelected) currentTheme.primary else Color.White.copy(alpha = 0.12f),
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable {
                                            viewModel.updateHijriAdjustment(offset) {
                                                Toast.makeText(context, "Adjustment saved and synced to cloud!", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                        .padding(vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        color = if (isSelected) Color.Black else Color.White,
                                        fontSize = 11.5.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }

                        // Info text
                        Text(
                            text = "💡 Once adjusted, the date advances automatically every day after Maghrib and syncs to all users' devices.",
                            color = Color(0xFF9CA3AF),
                            fontSize = 10.5.sp,
                            lineHeight = 14.sp
                        )
                    }
                }
            }

            // 365-Day Perpetual Timetable Card (চিরস্থায়ী নামাজ পঞ্জিকা)
            item {
                val timetableManager = remember {
                    com.nabiul.namaztime.data.local.PrayerTimetableOverrideManager.getInstance(context)
                }
                val timetableVersion by timetableManager.version.collectAsState()
                val modifiedDaysCount = remember(timetableVersion) {
                    timetableManager.getModifiedDaysCount()
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CardBackground)
                        .border(1.dp, currentTheme.primary.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                        .clickable { onNavigateToTimetableEditor() }
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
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
                                    .background(currentTheme.primary.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = currentTheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "365-Day Perpetual Timetable",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (modifiedDaysCount > 0) {
                                        "চিরস্থায়ী নামাজ পঞ্জিকা • $modifiedDaysCount day(s) edited"
                                    } else {
                                        "চিরস্থায়ী নামাজ পঞ্জিকা • Edit single day or bulk shift"
                                    },
                                    color = if (modifiedDaysCount > 0) currentTheme.primary else Color(0xFF9CA3AF),
                                    fontSize = 11.5.sp
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = onNavigateToTimetableEditor,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, currentTheme.primary.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = "Edit ✎",
                                color = currentTheme.primary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Section Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Published Posts (${posts.size})",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Posts List
            items(posts, key = { it.id }) { post ->
                val category = TeachingCategory.fromId(post.categoryId)
                val categoryColor = Color(category.badgeColorHex)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(CardBackground)
                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Category Tag & Featured Badge
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(categoryColor.copy(alpha = 0.2f))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = category.titleEn,
                                        color = categoryColor,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                if (post.isFeatured) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0x33F59E0B))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "Featured",
                                            color = Color(0xFFFBBF24),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            // Date
                            Text(
                                text = post.dateBn,
                                color = Color(0xFF6B7280),
                                fontSize = 11.sp
                            )
                        }

                        // Post Title
                        Text(
                            text = post.title,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )

                        // Preview
                        val preview = RichTextFormatter.stripTags(post.bengaliText.ifBlank { post.explanation })
                        if (preview.isNotBlank()) {
                            Text(
                                text = preview,
                                color = Color(0xFF9CA3AF),
                                fontSize = 12.5.sp,
                                maxLines = 2
                            )
                        }

                        // Action Buttons: Edit, Delete, Toggle Featured
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Toggle Featured
                            IconButton(
                                onClick = {
                                    val updated = post.copy(isFeatured = !post.isFeatured)
                                    viewModel.savePost(updated)
                                }
                            ) {
                                Icon(
                                    imageVector = if (post.isFeatured) Icons.Default.Star else Icons.Default.StarBorder,
                                    contentDescription = "Featured",
                                    tint = if (post.isFeatured) Color(0xFFFBBF24) else Color.Gray,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            // Edit Button
                            IconButton(
                                onClick = {
                                    editingPost = post
                                    showPostEditor = true
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit",
                                    tint = currentTheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            // Delete Button
                            IconButton(onClick = { postToDelete = post }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete",
                                    tint = Color(0xFFEF4444),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(60.dp))
            }
        }
    }
}

@Composable
private fun AnalyticsStatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF0F172A))
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = label,
            color = Color(0xFF94A3B8),
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = value,
            color = accent,
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}
