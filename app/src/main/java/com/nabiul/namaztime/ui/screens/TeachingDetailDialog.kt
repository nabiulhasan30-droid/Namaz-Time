package com.nabiul.namaztime.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.nabiul.namaztime.data.model.DailyTeachingPost
import com.nabiul.namaztime.data.model.TeachingCategory
import com.nabiul.namaztime.ui.components.RichTextFormatter
import com.nabiul.namaztime.ui.theme.CardBackground
import com.nabiul.namaztime.ui.theme.DarkBackground
import com.nabiul.namaztime.ui.theme.ThemeManager

@Composable
fun TeachingDetailDialog(
    post: DailyTeachingPost,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val currentTheme = ThemeManager.currentTheme
    val category = TeachingCategory.fromId(post.categoryId)
    val categoryColor = Color(category.badgeColorHex)

    var isLargeText by remember { mutableStateOf(false) }
    var showFullScreenReader by remember { mutableStateOf(false) }

    if (showFullScreenReader) {
        FullScreenReaderDialog(
            post = post,
            isFavorite = isFavorite,
            onToggleFavorite = onToggleFavorite,
            onDismiss = { showFullScreenReader = false }
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.88f)
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(24.dp)),
            color = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
            ) {
                // Top Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Category Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(categoryColor.copy(alpha = 0.10f))
                            .border(1.dp, categoryColor.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = category.titleEn,
                            color = categoryColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Full Screen Reading Button (Adobe Reader style)
                        IconButton(onClick = { showFullScreenReader = true }) {
                            Icon(
                                imageVector = Icons.Default.Fullscreen,
                                contentDescription = "Full Screen Reader",
                                tint = Color(0xFF2563EB)
                            )
                        }

                        // Text Size Toggle
                        IconButton(onClick = { isLargeText = !isLargeText }) {
                            Icon(
                                imageVector = Icons.Default.FormatSize,
                                contentDescription = "Font Size",
                                tint = if (isLargeText) Color(0xFF2563EB) else Color(0xFF64748B)
                            )
                        }

                        // Favorite Bookmark Button
                        IconButton(onClick = onToggleFavorite) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = "Bookmark",
                                tint = if (isFavorite) Color(0xFFD97706) else Color(0xFF64748B)
                            )
                        }

                        // Close Dialog Button
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = Color(0xFF1E293B)
                            )
                        }
                    }
                }

                HorizontalDivider(
                    color = Color(0xFFE2E8F0),
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                // Scrollable Article Body
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Post Title (Crisp Black)
                    Text(
                        text = post.title,
                        color = Color(0xFF0F172A),
                        fontSize = if (isLargeText) 22.sp else 19.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = if (isLargeText) 30.sp else 26.sp
                    )

                    // Author & Date Info
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = null,
                            tint = Color(0xFF2563EB),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Posted by: Admin",
                            color = Color(0xFF475569),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "•",
                            color = Color(0xFFCBD5E1),
                            fontSize = 12.sp
                        )
                        Text(
                            text = post.dateBn,
                            color = Color(0xFF475569),
                            fontSize = 12.sp
                        )
                    }

                    // Arabic Quote Box (Crisp Black on Soft Paper Card)
                    if (post.arabicText.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFF8FAFC))
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
                                .padding(16.dp)
                        ) {
                            Text(
                                text = post.arabicText,
                                color = Color(0xFF000000),
                                fontSize = if (isLargeText) 24.sp else 20.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                lineHeight = if (isLargeText) 38.sp else 32.sp,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // Bengali Translation / Meaning (Crisp Black on Paper Card)
                    if (post.bengaliText.isNotBlank()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFF8FAFC))
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Translate,
                                    contentDescription = null,
                                    tint = Color(0xFF059669),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Translation & Meaning:",
                                    color = Color(0xFF0F172A),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            val annotatedBengali = RichTextFormatter.parseRichText(
                                text = post.bengaliText,
                                defaultColor = Color(0xFF111827),
                                defaultFontSize = if (isLargeText) 16.5.sp else 14.5.sp
                            )
                            Text(
                                text = annotatedBengali,
                                lineHeight = if (isLargeText) 26.sp else 22.sp
                            )
                        }
                    }

                    // Detailed Explanation / Lesson (Crisp Charcoal)
                    if (post.explanation.isNotBlank()) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Explanation & Key Lessons:",
                                color = Color(0xFF0F172A),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            val annotatedExplanation = RichTextFormatter.parseRichText(
                                text = post.explanation,
                                defaultColor = Color(0xFF1F2937),
                                defaultFontSize = if (isLargeText) 16.sp else 14.sp
                            )
                            Text(
                                text = annotatedExplanation,
                                lineHeight = if (isLargeText) 25.sp else 22.sp
                            )
                        }
                    }

                    // Reference / Source Box (Soft Amber Note)
                    if (post.reference.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFFEF3C7))
                                .border(1.dp, Color(0xFFFDE68A), RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Book,
                                    contentDescription = null,
                                    tint = Color(0xFFD97706),
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Source / Reference: ${post.reference}",
                                    color = Color(0xFF92400E),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(
                    color = Color(0xFFE2E8F0),
                    modifier = Modifier.padding(vertical = 10.dp)
                )

                // Bottom Action Buttons (Share & Copy)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Copy Button
                    OutlinedButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val shareContent = buildPostShareText(post)
                            val clip = ClipData.newPlainText("Islamic Teaching", shareContent)
                            clipboard.setPrimaryClip(clip)
                            Toast.makeText(context, "Copied to clipboard!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFF1E293B)
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1))
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy Text", fontSize = 13.sp)
                    }

                    // Share Button
                    Button(
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, post.title)
                                putExtra(Intent.EXTRA_TEXT, buildPostShareText(post))
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share Post"))
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2563EB),
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private fun buildPostShareText(post: DailyTeachingPost): String {
    val sb = StringBuilder()
    sb.append("✨ ${post.title} ✨\n\n")
    if (post.arabicText.isNotBlank()) {
        sb.append("${post.arabicText}\n\n")
    }
    if (post.bengaliText.isNotBlank()) {
        sb.append("Translation: ${RichTextFormatter.stripTags(post.bengaliText)}\n\n")
    }
    if (post.explanation.isNotBlank()) {
        sb.append("Lessons: ${RichTextFormatter.stripTags(post.explanation)}\n\n")
    }
    if (post.reference.isNotBlank()) {
        sb.append("Reference: ${post.reference}\n")
    }
    sb.append("— Posted by: Admin\n")
    sb.append("\n(Namaz Time - Daily Islamic Learning)")
    return sb.toString()
}
