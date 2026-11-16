package com.nabiul.namaztime.ui.components

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.nabiul.namaztime.data.updater.AppUpdateManager
import com.nabiul.namaztime.data.updater.UpdateInfo
import com.nabiul.namaztime.ui.theme.ThemeManager
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun AppUpdateDialog(
    updateInfo: UpdateInfo,
    updateManager: AppUpdateManager,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val currentTheme = ThemeManager.currentTheme
    val scope = rememberCoroutineScope()

    var isDownloading by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableStateOf(0f) }
    var downloadedFile by remember { mutableStateOf<File?>(null) }
    var downloadError by remember { mutableStateOf<String?>(null) }

    fun startDownloadAndInstall() {
        if (downloadedFile != null && downloadedFile!!.exists()) {
            updateManager.installApk(downloadedFile!!)
            return
        }

        isDownloading = true
        downloadProgress = 0f
        downloadError = null

        scope.launch {
            val result = updateManager.downloadApk(updateInfo.downloadUrl) { progress ->
                downloadProgress = progress
            }

            isDownloading = false
            result.onSuccess { file ->
                downloadedFile = file
                Toast.makeText(context, "✅ ডাউনলোড সম্পন্ন! ইনস্টলেশন শুরু হচ্ছে...", Toast.LENGTH_SHORT).show()
                updateManager.installApk(file)
            }.onFailure { err ->
                downloadError = err.localizedMessage ?: "ডাউনলোড ব্যর্থ হয়েছে"
                Toast.makeText(context, "❌ ত্রুটি: ${err.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    Dialog(onDismissRequest = {
        if (!isDownloading) onDismiss()
    }) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF161922))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Header Banner
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(currentTheme.primary, currentTheme.secondary)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.RocketLaunch,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            "নতুন আপডেট উপলব্ধ! 🎉",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = Color.White
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "${updateInfo.currentVersion} ➔ ",
                                fontSize = 12.sp,
                                color = Color(0xFF9CA3AF)
                            )
                            Text(
                                updateInfo.latestVersion,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                color = currentTheme.primary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // File Size & APK Name Pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SuggestionChip(
                        onClick = {},
                        label = { Text("সাইজ: ${AppUpdateManager.formatFileSize(updateInfo.fileSize)}", fontSize = 11.sp, color = Color(0xFFE5E7EB)) },
                        icon = { Icon(Icons.Default.SdCard, null, tint = currentTheme.primary, modifier = Modifier.size(14.dp)) },
                        shape = RoundedCornerShape(8.dp),
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = Color(0xFF232736)
                        )
                    )
                    SuggestionChip(
                        onClick = {},
                        label = { Text("NamazTime.apk", fontSize = 11.sp, color = Color(0xFFE5E7EB)) },
                        icon = { Icon(Icons.Default.Android, null, tint = currentTheme.secondary, modifier = Modifier.size(14.dp)) },
                        shape = RoundedCornerShape(8.dp),
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = Color(0xFF232736)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Release Notes Header
                Text(
                    "নতুন সংস্করণের পরিবর্তন (${updateInfo.latestVersion}):",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = currentTheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))

                // Release Notes Body
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 84.dp, max = 220.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF0F1118)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val rawNotes = updateInfo.releaseNotes.ifBlank {
                            "• নামাজের সময়সূচি অপ্টিমাইজেশন ও বাগ ফিক্সিং।"
                        }
                        val lines = rawNotes.lines()
                        lines.forEach { rawLine ->
                            val trimmed = rawLine.trim()
                            if (trimmed.isEmpty()) return@forEach

                            val cleanMarkdown = { text: String ->
                                text.replace("**", "").replace("__", "").replace("`", "")
                            }

                            when {
                                trimmed.startsWith("#") -> {
                                    val headingText = cleanMarkdown(trimmed.trimStart('#', ' '))
                                    if (headingText.isNotBlank()) {
                                        Text(
                                            text = headingText,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = currentTheme.primary
                                        )
                                    }
                                }
                                trimmed.startsWith("- ") || trimmed.startsWith("* ") || trimmed.startsWith("• ") -> {
                                    val body = cleanMarkdown(trimmed.drop(2).trim())
                                    val colonIdx = body.indexOf(':')
                                    val formatted = buildAnnotatedString {
                                        if (colonIdx in 2..36) {
                                            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = Color.White)) {
                                                append(body.substring(0, colonIdx + 1))
                                            }
                                            append(body.substring(colonIdx + 1))
                                        } else {
                                            append(body)
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Text(
                                            text = "•",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = currentTheme.primary,
                                            modifier = Modifier.padding(end = 6.dp)
                                        )
                                        Text(
                                            text = formatted,
                                            fontSize = 12.sp,
                                            lineHeight = 17.sp,
                                            color = Color(0xFFE5E7EB)
                                        )
                                    }
                                }
                                else -> {
                                    Text(
                                        text = cleanMarkdown(trimmed),
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp,
                                        color = Color(0xFF9CA3AF)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Progress Bar if downloading
                if (isDownloading) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        val pct = (downloadProgress * 100).toInt()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("আপডেট ডাউনলোড হচ্ছে...", fontSize = 11.5.sp, color = currentTheme.primary)
                            Text("$pct%", fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = currentTheme.primary)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { downloadProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape),
                            color = currentTheme.primary,
                            trackColor = Color(0xFF232736)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }

                if (downloadError != null) {
                    Text(
                        "ত্রুটি: $downloadError",
                        fontSize = 11.sp,
                        color = Color(0xFFEF4444),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!isDownloading) {
                        TextButton(onClick = onDismiss) {
                            Text("পরে", color = Color(0xFF9CA3AF))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    Button(
                        onClick = { startDownloadAndInstall() },
                        enabled = !isDownloading,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = currentTheme.primary)
                    ) {
                        Icon(
                            if (downloadedFile != null) Icons.Default.InstallMobile else Icons.Default.Download,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            when {
                                isDownloading -> "ডাউনলোড হচ্ছে..."
                                downloadedFile != null -> "এখনই ইনস্টল করুন"
                                else -> "আপডেট দিন"
                            },
                            color = Color.Black,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
