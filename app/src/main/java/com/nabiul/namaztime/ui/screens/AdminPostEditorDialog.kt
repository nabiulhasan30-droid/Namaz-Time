package com.nabiul.namaztime.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.nabiul.namaztime.R
import com.nabiul.namaztime.data.model.DailyTeachingPost
import com.nabiul.namaztime.data.repository.DailyLearningRepository
import com.nabiul.namaztime.ui.components.FacebookBackgroundTheme
import com.nabiul.namaztime.ui.components.PRESET_FORMATTER_COLORS
import com.nabiul.namaztime.ui.components.RichTextFormatter
import com.nabiul.namaztime.ui.theme.DarkBackground
import com.nabiul.namaztime.ui.theme.ThemeManager
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPostEditorDialog(
    initialPost: DailyTeachingPost? = null,
    defaultAuthorName: String = "Admin",
    onDismiss: () -> Unit,
    onSavePost: (DailyTeachingPost) -> Unit
) {
    val context = LocalContext.current
    val currentTheme = ThemeManager.currentTheme
    val isEditMode = initialPost != null

    // Post content states
    var title by remember { mutableStateOf(initialPost?.title ?: "") }
    var contentValue by remember {
        mutableStateOf(
            TextFieldValue(
                text = initialPost?.bengaliText?.ifBlank { initialPost.explanation } ?: ""
            )
        )
    }
    var arabicText by remember { mutableStateOf(initialPost?.arabicText ?: "") }
    var reference by remember { mutableStateOf(initialPost?.reference ?: "") }
    var isFeatured by remember { mutableStateOf(initialPost?.isFeatured ?: false) }
    var selectedTheme by remember {
        mutableStateOf(FacebookBackgroundTheme.fromId(initialPost?.backgroundStyle))
    }

    // UI state
    var isPreviewMode by remember { mutableStateOf(false) }
    var showColorPalette by remember { mutableStateOf(false) }
    var showAdditionalFields by remember {
        mutableStateOf(arabicText.isNotBlank() || reference.isNotBlank())
    }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .fillMaxHeight(0.94f)
                .clip(RoundedCornerShape(24.dp))
                .border(1.2.dp, Color(0xFF3B82F6).copy(alpha = 0.5f), RoundedCornerShape(24.dp)),
            color = Color(0xFF0F172A)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // ==========================================
                // 1. Facebook Dialog Header
                // ==========================================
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
                                .background(Color(0xFF1E293B)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isEditMode) Icons.Default.EditNote else Icons.Default.PostAdd,
                                contentDescription = null,
                                tint = Color(0xFF60A5FA),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = if (isEditMode) "Edit Post" else "Create Post",
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Facebook Style Post Creator",
                                color = Color(0xFF94A3B8),
                                fontSize = 11.sp
                            )
                        }
                    }

                    // Mode Switcher (Compose vs Preview) & Close Button
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Live Preview Toggle Pill
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isPreviewMode) Color(0xFF2563EB) else Color(0xFF1E293B),
                            modifier = Modifier.clickable { isPreviewMode = !isPreviewMode }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (isPreviewMode) Icons.Default.Edit else Icons.Default.Visibility,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (isPreviewMode) "Edit" else "Preview",
                                    color = Color.White,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = Color(0xFF94A3B8)
                            )
                        }
                    }
                }

                HorizontalDivider(
                    color = Color.White.copy(alpha = 0.12f),
                    modifier = Modifier.padding(vertical = 10.dp)
                )

                if (errorMessage != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0x33EF4444))
                            .border(1.dp, Color(0xFFEF4444), RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = errorMessage ?: "",
                            color = Color(0xFFFCA5A5),
                            fontSize = 12.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }

                // ==========================================
                // 2. Author Profile Header (Facebook Style)
                // ==========================================
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.admin_nabiul),
                        contentDescription = "Admin Avatar",
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .border(2.dp, Color(0xFF3B82F6), CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Admin",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = null,
                                tint = Color(0xFF60A5FA),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFF1E293B)
                            ) {
                                Text(
                                    text = "🌐 Public",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 10.5.sp,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            if (selectedTheme != FacebookBackgroundTheme.NONE) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFF2563EB).copy(alpha = 0.25f)
                                ) {
                                    Text(
                                        text = selectedTheme.title,
                                        color = Color(0xFF93C5FD),
                                        fontSize = 10.5.sp,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // ==========================================
                // 3. Main Body: Compose or Live Preview
                // ==========================================
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    if (isPreviewMode) {
                        // LIVE FACEBOOK CARD PREVIEW
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Live Facebook Feed Preview:",
                                color = Color(0xFF94A3B8),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )

                            // Preview Card
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (selectedTheme == FacebookBackgroundTheme.NONE) Color(0xFF1E293B)
                                    else Color.Transparent
                                )
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .then(
                                            if (selectedTheme != FacebookBackgroundTheme.NONE) {
                                                Modifier.background(Brush.linearGradient(selectedTheme.gradientColors))
                                            } else Modifier
                                        )
                                        .padding(16.dp)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        // Header
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Image(
                                                painter = painterResource(id = R.drawable.admin_nabiul),
                                                contentDescription = null,
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(CircleShape),
                                                contentScale = ContentScale.Crop
                                            )
                                            Column {
                                                Text(
                                                    text = "Admin",
                                                    color = Color.White,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "Just now • 🌐",
                                                    color = Color.White.copy(alpha = 0.7f),
                                                    fontSize = 11.sp
                                                )
                                            }
                                        }

                                        // Title
                                        if (title.isNotBlank()) {
                                            Text(
                                                text = title,
                                                color = Color.White,
                                                fontSize = 17.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        // Arabic text (if any)
                                        if (arabicText.isNotBlank()) {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = Color.Black.copy(alpha = 0.25f),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = arabicText,
                                                    color = Color.White,
                                                    fontSize = 18.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier.padding(12.dp)
                                                )
                                            }
                                        }

                                        // Formatted Rich Bengali Body
                                        val annotatedBody = RichTextFormatter.parseRichText(
                                            text = contentValue.text.ifBlank { "আপনার পোস্টের প্রিভিউ এখানে দেখা যাবে..." },
                                            defaultColor = Color.White,
                                            defaultFontSize = if (selectedTheme != FacebookBackgroundTheme.NONE) 17.sp else 15.sp
                                        )
                                        Text(
                                            text = annotatedBody,
                                            lineHeight = 24.sp,
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        // Reference (if any)
                                        if (reference.isNotBlank()) {
                                            Text(
                                                text = "উৎস: $reference",
                                                color = Color.White.copy(alpha = 0.8f),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // COMPOSE MODE
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // 1. Post Title (Optional)
                            OutlinedTextField(
                                value = title,
                                onValueChange = {
                                    title = it
                                    errorMessage = null
                                },
                                label = { Text("Post Title (Optional) / শিরোনাম (ঐচ্ছিক)") },
                                placeholder = { Text("যেমন: পাঁচ ওয়াক্ত নামাজের ফজিলত") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF3B82F6),
                                    unfocusedBorderColor = Color(0xFF334155),
                                    focusedLabelColor = Color(0xFF60A5FA),
                                    unfocusedLabelColor = Color(0xFF94A3B8),
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedContainerColor = Color(0xFF1E293B),
                                    unfocusedContainerColor = Color(0xFF1E293B)
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )

                            // 2. Facebook Status Background Theme Selector
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "থিম / BG:",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    contentPadding = PaddingValues(horizontal = 2.dp)
                                ) {
                                    items(FacebookBackgroundTheme.entries) { theme ->
                                        val isSelected = selectedTheme == theme
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .then(
                                                    if (theme == FacebookBackgroundTheme.NONE) {
                                                        Modifier.background(Color(0xFF334155))
                                                    } else {
                                                        Modifier.background(Brush.linearGradient(theme.gradientColors))
                                                    }
                                                )
                                                .border(
                                                    width = if (isSelected) 2.5.dp else 1.dp,
                                                    color = if (isSelected) Color.White else Color.Transparent,
                                                    shape = CircleShape
                                                )
                                                .clickable { selectedTheme = theme },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (theme == FacebookBackgroundTheme.NONE) {
                                                Text("Aa", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }

                            // 3. Rich Text Editing Area (Facebook post style)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .then(
                                        if (selectedTheme != FacebookBackgroundTheme.NONE) {
                                            Modifier.background(Brush.linearGradient(selectedTheme.gradientColors))
                                        } else {
                                            Modifier.background(Color(0xFF1E293B))
                                        }
                                    )
                                    .border(1.dp, Color(0xFF334155), RoundedCornerShape(14.dp))
                                    .padding(8.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = contentValue,
                                        onValueChange = {
                                            contentValue = it
                                            errorMessage = null
                                        },
                                        placeholder = {
                                            Text(
                                                "কী চিন্তা করছেন? / একটি সুন্দর দ্বীনি পোস্ট লিখুন...",
                                                color = if (selectedTheme != FacebookBackgroundTheme.NONE) Color.White.copy(alpha = 0.7f)
                                                else Color(0xFF94A3B8),
                                                fontSize = 14.sp
                                            )
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 140.dp, max = 260.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = Color.Transparent,
                                            unfocusedBorderColor = Color.Transparent,
                                            focusedTextColor = if (selectedTheme != FacebookBackgroundTheme.NONE) Color.White else Color.White,
                                            unfocusedTextColor = if (selectedTheme != FacebookBackgroundTheme.NONE) Color.White else Color.White,
                                            focusedContainerColor = Color.Transparent,
                                            unfocusedContainerColor = Color.Transparent
                                        ),
                                        keyboardOptions = KeyboardOptions(
                                            capitalization = KeyboardCapitalization.Sentences
                                        )
                                    )

                                    // Selection Hint or Help
                                    if (!contentValue.selection.collapsed) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color.Black.copy(alpha = 0.35f),
                                            modifier = Modifier.padding(horizontal = 6.dp)
                                        ) {
                                            Text(
                                                text = "✨ টেক্সট সিলেক্ট করা আছে! নিচের টুলবার থেকে বোল্ড, কালার বা সাইজ দিন।",
                                                color = Color(0xFFFDE047),
                                                fontSize = 11.sp,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // 4. Color Palette (shown when Color button is active)
                            AnimatedVisibility(
                                visible = showColorPalette,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0xFF1E293B),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "সিলেক্ট করা লেখার কালার পছন্দ করুন:",
                                            color = Color(0xFFCBD5E1),
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            items(PRESET_FORMATTER_COLORS) { item ->
                                                Box(
                                                    modifier = Modifier
                                                        .size(28.dp)
                                                        .clip(CircleShape)
                                                        .background(item.color)
                                                        .border(1.5.dp, Color.White.copy(alpha = 0.4f), CircleShape)
                                                        .clickable {
                                                            contentValue = RichTextFormatter.applyFormattingTag(
                                                                currentValue = contentValue,
                                                                openTag = "<color=${item.hex}>",
                                                                closeTag = "</color>"
                                                            )
                                                            showColorPalette = false
                                                        }
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // 5. Expandable Additional Fields Toggle (Arabic / Source)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { showAdditionalFields = !showAdditionalFields }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (showAdditionalFields) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = null,
                                    tint = Color(0xFF60A5FA),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (showAdditionalFields) "আরবি আয়াত ও রেফারেন্স লুকান" else "+ আরবি আয়াত / রেফারেন্স যোগ করুন (ঐচ্ছিক)",
                                    color = Color(0xFF60A5FA),
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            // Expandable Additional Fields
                            if (showAdditionalFields) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = arabicText,
                                        onValueChange = { arabicText = it },
                                        label = { Text("Arabic Text / মূল আরবি (ঐচ্ছিক)") },
                                        placeholder = { Text("এখানে আরবি টেক্সট লিখুন...") },
                                        modifier = Modifier.fillMaxWidth(),
                                        minLines = 2,
                                        maxLines = 4,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = Color(0xFF3B82F6),
                                            unfocusedBorderColor = Color(0xFF334155),
                                            focusedLabelColor = Color(0xFF60A5FA),
                                            unfocusedLabelColor = Color(0xFF94A3B8),
                                            focusedTextColor = Color(0xFF38BDF8),
                                            unfocusedTextColor = Color(0xFF38BDF8),
                                            focusedContainerColor = Color(0xFF1E293B),
                                            unfocusedContainerColor = Color(0xFF1E293B)
                                        ),
                                        shape = RoundedCornerShape(12.dp)
                                    )

                                    OutlinedTextField(
                                        value = reference,
                                        onValueChange = { reference = it },
                                        label = { Text("Reference / উৎস (যেমন: বুখারী: ৫০২৭)") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = Color(0xFF3B82F6),
                                            unfocusedBorderColor = Color(0xFF334155),
                                            focusedLabelColor = Color(0xFF60A5FA),
                                            unfocusedLabelColor = Color(0xFF94A3B8),
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White,
                                            focusedContainerColor = Color(0xFF1E293B),
                                            unfocusedContainerColor = Color(0xFF1E293B)
                                        ),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                }
                            }

                            // 6. Featured Post Checkbox
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF1E293B))
                                    .clickable { isFeatured = !isFeatured }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isFeatured,
                                    onCheckedChange = { isFeatured = it },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = Color(0xFF2563EB),
                                        checkmarkColor = Color.White
                                    )
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text(
                                        text = "📌 Pin to Top (ফিচার্ড পোস্ট)",
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "পোস্টটি ফিডের সবার উপরে পিন থাকবে",
                                        color = Color(0xFF94A3B8),
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // ==========================================
                // 4. Rich Text Formatting Toolbar
                // ==========================================
                if (!isPreviewMode) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1E293B),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Bold Button
                            IconButton(
                                onClick = {
                                    contentValue = RichTextFormatter.applyFormattingTag(
                                        currentValue = contentValue,
                                        openTag = "<b>",
                                        closeTag = "</b>"
                                    )
                                },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Text("B", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                            }

                            // Italic Button
                            IconButton(
                                onClick = {
                                    contentValue = RichTextFormatter.applyFormattingTag(
                                        currentValue = contentValue,
                                        openTag = "<i>",
                                        closeTag = "</i>"
                                    )
                                },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Text("I", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                            }

                            // Underline Button
                            IconButton(
                                onClick = {
                                    contentValue = RichTextFormatter.applyFormattingTag(
                                        currentValue = contentValue,
                                        openTag = "<u>",
                                        closeTag = "</u>"
                                    )
                                },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Text("U", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline)
                            }

                            // Font Size Large (A+)
                            IconButton(
                                onClick = {
                                    contentValue = RichTextFormatter.applyFormattingTag(
                                        currentValue = contentValue,
                                        openTag = "<size=22>",
                                        closeTag = "</size>"
                                    )
                                },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Text("A+", color = Color(0xFF60A5FA), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            }

                            // Font Size Small (A-)
                            IconButton(
                                onClick = {
                                    contentValue = RichTextFormatter.applyFormattingTag(
                                        currentValue = contentValue,
                                        openTag = "<size=12>",
                                        closeTag = "</size>"
                                    )
                                },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Text("A-", color = Color(0xFF94A3B8), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }

                            // Color Palette Toggle
                            IconButton(
                                onClick = { showColorPalette = !showColorPalette },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Palette,
                                    contentDescription = "Color Palette",
                                    tint = if (showColorPalette) Color(0xFF38BDF8) else Color.White,
                                    modifier = Modifier.size(19.dp)
                                )
                            }

                            // Ayah Quotes « »
                            IconButton(
                                onClick = {
                                    contentValue = RichTextFormatter.applyFormattingTag(
                                        currentValue = contentValue,
                                        openTag = "« ",
                                        closeTag = " »"
                                    )
                                },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Text("« »", color = Color(0xFF34D399), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }

                            // Bullet Point
                            IconButton(
                                onClick = {
                                    contentValue = RichTextFormatter.applyFormattingTag(
                                        currentValue = contentValue,
                                        openTag = "\n• ",
                                        closeTag = ""
                                    )
                                },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Text("•", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            }

                            // Clear Formatting
                            IconButton(
                                onClick = {
                                    contentValue = RichTextFormatter.clearFormattingOnSelection(contentValue)
                                },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FormatClear,
                                    contentDescription = "Clear Format",
                                    tint = Color(0xFF94A3B8),
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                }

                // ==========================================
                // 5. Post / Publish Button (Facebook Style)
                // ==========================================
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155))
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = {
                            val content = contentValue.text.trim()
                            if (content.isBlank() && title.isBlank() && arabicText.isBlank()) {
                                errorMessage = "পোস্টের কোনো বিষয়বস্তু লিখুন!"
                                return@Button
                            }

                            val autoTitle = if (title.isBlank()) {
                                val clean = RichTextFormatter.stripTags(content)
                                if (clean.length > 40) clean.take(40) + "..." else clean.ifBlank { "দ্বীনি পোস্ট" }
                            } else title.trim()

                            val now = System.currentTimeMillis()
                            val postToSave = DailyTeachingPost(
                                id = initialPost?.id ?: "post_${UUID.randomUUID().toString().take(8)}",
                                title = autoTitle,
                                categoryId = initialPost?.categoryId ?: "general",
                                arabicText = arabicText.trim(),
                                bengaliText = content,
                                explanation = "",
                                reference = reference.trim(),
                                authorName = defaultAuthorName,
                                authorRole = "Admin",
                                timestamp = initialPost?.timestamp ?: now,
                                dateBn = initialPost?.dateBn ?: DailyLearningRepository.formatTimestampToBn(now),
                                isFeatured = isFeatured,
                                isPublished = true,
                                backgroundStyle = selectedTheme.id
                            )

                            onSavePost(postToSave)
                            Toast.makeText(
                                context,
                                if (isEditMode) "পোস্ট সফলভাবে আপডেট হয়েছে!" else "পোস্ট সফলভাবে প্রকাশ করা হয়েছে!",
                                Toast.LENGTH_SHORT
                            ).show()
                            onDismiss()
                        },
                        modifier = Modifier.weight(2f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2563EB),
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isEditMode) "Update Post" else "Post / প্রকাশ করুন",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
}
