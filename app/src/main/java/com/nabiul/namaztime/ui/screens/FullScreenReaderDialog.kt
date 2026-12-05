package com.nabiul.namaztime.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.nabiul.namaztime.data.model.DailyTeachingPost
import com.nabiul.namaztime.data.model.TeachingCategory
import com.nabiul.namaztime.ui.components.RichTextFormatter
import com.nabiul.namaztime.ui.theme.BengaliDisplayFont
import com.nabiul.namaztime.ui.theme.BengaliReaderFont

enum class ReaderTheme(
    val title: String,
    val backgroundColor: Color,
    val cardBackgroundColor: Color,
    val primaryTextColor: Color,
    val secondaryTextColor: Color,
    val borderColor: Color,
    val arabicTextColor: Color,
    val accentColor: Color
) {
    WHITE(
        title = "White",
        backgroundColor = Color(0xFFF9FAFB),
        cardBackgroundColor = Color(0xFFFFFFFF),
        primaryTextColor = Color(0xFF111827),
        secondaryTextColor = Color(0xFF4B5563),
        borderColor = Color(0xFFE5E7EB),
        arabicTextColor = Color(0xFF000000),
        accentColor = Color(0xFF2563EB)
    ),
    SEPIA(
        title = "Sepia",
        backgroundColor = Color(0xFFFBF0D9),
        cardBackgroundColor = Color(0xFFF4E6C3),
        primaryTextColor = Color(0xFF2C1E14),
        secondaryTextColor = Color(0xFF5C4033),
        borderColor = Color(0xFFE6D2A8),
        arabicTextColor = Color(0xFF1A110B),
        accentColor = Color(0xFF8D6E63)
    ),
    DARK(
        title = "Dark",
        backgroundColor = Color(0xFF121212),
        cardBackgroundColor = Color(0xFF1E1E1E),
        primaryTextColor = Color(0xFFE5E7EB),
        secondaryTextColor = Color(0xFF9CA3AF),
        borderColor = Color(0xFF2E2E2E),
        arabicTextColor = Color(0xFFF3F4F6),
        accentColor = Color(0xFF60A5FA)
    ),
    MINT(
        title = "Mint",
        backgroundColor = Color(0xFFF0FDF4),
        cardBackgroundColor = Color(0xFFDCFCE7),
        primaryTextColor = Color(0xFF14532D),
        secondaryTextColor = Color(0xFF166534),
        borderColor = Color(0xFFBBF7D0),
        arabicTextColor = Color(0xFF052E16),
        accentColor = Color(0xFF059669)
    )
}

@Composable
fun FullScreenReaderDialog(
    post: DailyTeachingPost,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val category = TeachingCategory.fromId(post.categoryId)
    val scrollState = rememberScrollState()

    var activeTheme by remember { mutableStateOf(ReaderTheme.SEPIA) }
    var fontScale by remember { mutableStateOf(1.05f) }
    var showToolbar by remember { mutableStateOf(true) }
    var showThemeMenu by remember { mutableStateOf(false) }

    val scrollProgress = if (scrollState.maxValue > 0) {
        (scrollState.value.toFloat() / scrollState.maxValue.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(activeTheme.backgroundColor)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    showToolbar = !showToolbar
                }
        ) {
            // Main Scrollable Article Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(
                        top = if (showToolbar) 68.dp else 24.dp,
                        bottom = if (showToolbar) 76.dp else 32.dp,
                        start = 20.dp,
                        end = 20.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Category & Date Badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = activeTheme.accentColor.copy(alpha = 0.15f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, activeTheme.accentColor.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = category.titleEn,
                            color = activeTheme.accentColor,
                            fontSize = (11.5f * fontScale).sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Text(
                        text = post.dateBn,
                        color = activeTheme.secondaryTextColor,
                        fontSize = (11.5f * fontScale).sp
                    )
                }

                // Article Title
                Text(
                    text = post.title,
                    color = activeTheme.primaryTextColor,
                    fontSize = (21f * fontScale).sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = (28f * fontScale).sp
                )

                // Author Info: Generic Admin (as instructed by user)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = null,
                        tint = activeTheme.accentColor,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = "Posted by: Admin",
                        color = activeTheme.secondaryTextColor,
                        fontSize = (12f * fontScale).sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                HorizontalDivider(color = activeTheme.borderColor)

                // 1. Arabic Calligraphy Card (Adobe Reader Paper Calligraphy)
                if (post.arabicText.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(activeTheme.cardBackgroundColor)
                            .border(1.2.dp, activeTheme.borderColor, RoundedCornerShape(16.dp))
                            .padding(20.dp)
                    ) {
                        Text(
                            text = post.arabicText,
                            color = activeTheme.arabicTextColor,
                            fontSize = (22f * fontScale).sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            lineHeight = (36f * fontScale).sp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // 2. Bengali Translation Card
                if (post.bengaliText.isNotBlank()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = activeTheme.cardBackgroundColor),
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.2.dp, activeTheme.borderColor)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Translate,
                                    contentDescription = null,
                                    tint = activeTheme.accentColor,
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = "অনুবাদ ও মর্মার্থ (Meaning):",
                                    color = activeTheme.primaryTextColor,
                                    fontSize = (13f * fontScale).sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            val annotatedBengali = RichTextFormatter.parseRichText(
                                text = post.bengaliText,
                                defaultColor = activeTheme.primaryTextColor,
                                defaultFontSize = (16f * fontScale).sp
                            )
                            Text(
                                text = annotatedBengali,
                                fontFamily = BengaliReaderFont,
                                lineHeight = (26f * fontScale).sp
                            )
                        }
                    }
                }

                // 3. Explanation & Teachings
                if (post.explanation.isNotBlank()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = activeTheme.cardBackgroundColor),
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.2.dp, activeTheme.borderColor)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MenuBook,
                                    contentDescription = null,
                                    tint = activeTheme.accentColor,
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = "ব্যাখ্যা ও শিক্ষা (Explanation):",
                                    color = activeTheme.primaryTextColor,
                                    fontSize = (13f * fontScale).sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            val annotatedExplanation = RichTextFormatter.parseRichText(
                                text = post.explanation,
                                defaultColor = activeTheme.primaryTextColor,
                                defaultFontSize = (15f * fontScale).sp
                            )
                            Text(
                                text = annotatedExplanation,
                                fontFamily = BengaliReaderFont,
                                lineHeight = (25f * fontScale).sp
                            )
                        }
                    }
                }

                // 4. Scholarly Reference
                if (post.reference.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(activeTheme.cardBackgroundColor)
                            .border(1.dp, activeTheme.borderColor, RoundedCornerShape(12.dp))
                            .padding(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bookmark,
                                contentDescription = null,
                                tint = activeTheme.accentColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "উৎস / রেফারেন্স: ${post.reference}",
                                color = activeTheme.secondaryTextColor,
                                fontSize = (12.5f * fontScale).sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }

            // Top Reader Toolbar (Adobe Reader style overlay)
            AnimatedVisibility(
                visible = showToolbar,
                enter = fadeIn() + slideInVertically(initialOffsetY = { -it }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { -it }),
                modifier = Modifier.align(Alignment.TopCenter)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(activeTheme.cardBackgroundColor.copy(alpha = 0.95f))
                        .statusBarsPadding()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Exit Full Screen
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Exit Full Screen",
                                tint = activeTheme.primaryTextColor
                            )
                        }

                        Text(
                            text = post.title,
                            color = activeTheme.primaryTextColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp)
                        )

                        // Reader Theme Switcher
                        Box {
                            IconButton(onClick = { showThemeMenu = true }) {
                                Icon(
                                    imageVector = Icons.Default.Palette,
                                    contentDescription = "Themes",
                                    tint = activeTheme.accentColor
                                )
                            }
                            DropdownMenu(
                                expanded = showThemeMenu,
                                onDismissRequest = { showThemeMenu = false }
                            ) {
                                ReaderTheme.values().forEach { theme ->
                                    DropdownMenuItem(
                                        text = { Text(theme.title, fontWeight = if (theme == activeTheme) FontWeight.Bold else FontWeight.Normal) },
                                        leadingIcon = {
                                            Box(
                                                modifier = Modifier
                                                    .size(18.dp)
                                                    .clip(CircleShape)
                                                    .background(theme.backgroundColor)
                                                    .border(1.dp, Color.Gray, CircleShape)
                                            )
                                        },
                                        onClick = {
                                            activeTheme = theme
                                            showThemeMenu = false
                                        }
                                    )
                                }
                            }
                        }

                        // Bookmark
                        IconButton(onClick = onToggleFavorite) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = "Bookmark",
                                tint = if (isFavorite) Color(0xFFD97706) else activeTheme.primaryTextColor
                            )
                        }

                        // Share
                        IconButton(
                            onClick = {
                                val cleanBengali = RichTextFormatter.stripTags(post.bengaliText)
                                val cleanExplanation = RichTextFormatter.stripTags(post.explanation)
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, post.title)
                                    val text = "✨ ${post.title} ✨\n\n${post.arabicText}\n\n$cleanBengali\n\n$cleanExplanation\n\nরেফারেন্স: ${post.reference}\n— Posted by: Admin"
                                    putExtra(Intent.EXTRA_TEXT, text)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share Post"))
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share",
                                tint = activeTheme.primaryTextColor
                            )
                        }
                    }

                    // Reading Progress Indicator (Adobe Reader Thin Progress Line)
                    LinearProgressIndicator(
                        progress = { scrollProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp),
                        color = activeTheme.accentColor,
                        trackColor = activeTheme.borderColor
                    )
                }
            }

            // Bottom Floating Controls (Zoom Controls & Quick Actions)
            AnimatedVisibility(
                visible = showToolbar,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { it }),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = activeTheme.cardBackgroundColor.copy(alpha = 0.95f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, activeTheme.borderColor),
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Zoom Out (A-)
                        IconButton(
                            onClick = {
                                if (fontScale > 0.85f) fontScale -= 0.1f
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Text(
                                text = "A-",
                                color = activeTheme.primaryTextColor,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Percentage Indicator
                        Text(
                            text = "${(fontScale * 100).toInt()}%",
                            color = activeTheme.accentColor,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )

                        // Zoom In (A+)
                        IconButton(
                            onClick = {
                                if (fontScale < 1.70f) fontScale += 0.1f
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Text(
                                text = "A+",
                                color = activeTheme.primaryTextColor,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        VerticalDivider(
                            modifier = Modifier.height(20.dp),
                            color = activeTheme.borderColor
                        )

                        // Copy Full Post
                        IconButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val cleanBengali = RichTextFormatter.stripTags(post.bengaliText)
                                val cleanExplanation = RichTextFormatter.stripTags(post.explanation)
                                val clip = ClipData.newPlainText("Teaching", "${post.title}\n\n${post.arabicText}\n\n$cleanBengali\n\n$cleanExplanation\n\n— Posted by: Admin")
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "Full article copied to clipboard!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy",
                                tint = activeTheme.primaryTextColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
