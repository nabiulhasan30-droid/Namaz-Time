package com.nabiul.namaztime.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.nabiul.namaztime.data.model.DailyTeachingPost
import com.nabiul.namaztime.data.model.TeachingCategory
import com.nabiul.namaztime.data.repository.DailyLearningRepository
import com.nabiul.namaztime.ui.theme.DarkBackground
import com.nabiul.namaztime.ui.theme.ThemeManager
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPostEditorDialog(
    initialPost: DailyTeachingPost? = null,
    defaultAuthorName: String = "নবীউল হাসান",
    onDismiss: () -> Unit,
    onSavePost: (DailyTeachingPost) -> Unit
) {
    val context = LocalContext.current
    val currentTheme = ThemeManager.currentTheme
    val isEditMode = initialPost != null

    var title by remember { mutableStateOf(initialPost?.title ?: "") }
    var selectedCategoryId by remember { mutableStateOf(initialPost?.categoryId ?: "hadith") }
    var arabicText by remember { mutableStateOf(initialPost?.arabicText ?: "") }
    var bengaliText by remember { mutableStateOf(initialPost?.bengaliText ?: "") }
    var explanation by remember { mutableStateOf(initialPost?.explanation ?: "") }
    var reference by remember { mutableStateOf(initialPost?.reference ?: "") }
    var authorName by remember { mutableStateOf(initialPost?.authorName ?: defaultAuthorName) }
    var isFeatured by remember { mutableStateOf(initialPost?.isFeatured ?: false) }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    val categories = remember {
        TeachingCategory.entries.filter { it != TeachingCategory.ALL }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.92f)
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, currentTheme.primary.copy(alpha = 0.5f), RoundedCornerShape(24.dp)),
            color = DarkBackground
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (isEditMode) Icons.Default.EditNote else Icons.Default.PostAdd,
                            contentDescription = null,
                            tint = currentTheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = if (isEditMode) "পোস্ট এডিট করুন" else "নতুন ইসলামিক শিক্ষা পোস্ট",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "বন্ধ করুন",
                            tint = Color.White
                        )
                    }
                }

                HorizontalDivider(
                    color = Color.White.copy(alpha = 0.12f),
                    modifier = Modifier.padding(vertical = 8.dp)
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

                // Scrollable Form Fields
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Category Selector Chips
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "ক্যাটাগরি নির্বাচন করুন:",
                            color = currentTheme.primary,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        androidx.compose.foundation.lazy.LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(vertical = 2.dp)
                        ) {
                            items(categories) { cat ->
                                val isSelected = selectedCategoryId.equals(cat.id, ignoreCase = true)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            if (isSelected) currentTheme.primary
                                            else Color(0xFF1E2330)
                                        )
                                        .border(
                                            1.dp,
                                            if (isSelected) currentTheme.primary else Color.White.copy(alpha = 0.15f),
                                            RoundedCornerShape(16.dp)
                                        )
                                        .clickable { selectedCategoryId = cat.id }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = cat.titleBn,
                                        color = if (isSelected) Color.Black else Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }

                    // Title
                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            errorMessage = null
                        },
                        label = { Text("পোস্টের শিরোনাম *") },
                        placeholder = { Text("যেমন: পাঁচ ওয়াক্ত নামাজের ফজিলত") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = currentTheme.primary,
                            unfocusedBorderColor = Color(0xFF374151),
                            focusedLabelColor = currentTheme.primary,
                            unfocusedLabelColor = Color(0xFF9CA3AF),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Arabic Text
                    OutlinedTextField(
                        value = arabicText,
                        onValueChange = { arabicText = it },
                        label = { Text("আরবি পাঠ / আয়াত / হাদিস (ঐচ্ছিক)") },
                        placeholder = { Text("মূল আরবি পাঠ এখানে লিখুন...") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 4,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = currentTheme.primary,
                            unfocusedBorderColor = Color(0xFF374151),
                            focusedLabelColor = currentTheme.primary,
                            unfocusedLabelColor = Color(0xFF9CA3AF),
                            focusedTextColor = currentTheme.primary,
                            unfocusedTextColor = currentTheme.primary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Bengali Meaning / Translation
                    OutlinedTextField(
                        value = bengaliText,
                        onValueChange = {
                            bengaliText = it
                            errorMessage = null
                        },
                        label = { Text("বাংলা অনুবাদ ও মূল বাণী *") },
                        placeholder = { Text("সহজ বাংলায় অনুবাদ লিখুন...") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 5,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = currentTheme.primary,
                            unfocusedBorderColor = Color(0xFF374151),
                            focusedLabelColor = currentTheme.primary,
                            unfocusedLabelColor = Color(0xFF9CA3AF),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Detailed Explanation
                    OutlinedTextField(
                        value = explanation,
                        onValueChange = { explanation = it },
                        label = { Text("শিক্ষা ও বিস্তারিত ব্যাখ্যা (ঐচ্ছিক)") },
                        placeholder = { Text("বাস্তব জীবনের শিক্ষা ও তাৎপর্য...") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 7,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = currentTheme.primary,
                            unfocusedBorderColor = Color(0xFF374151),
                            focusedLabelColor = currentTheme.primary,
                            unfocusedLabelColor = Color(0xFF9CA3AF),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Reference
                    OutlinedTextField(
                        value = reference,
                        onValueChange = { reference = it },
                        label = { Text("রেফারেন্স / উৎস (যেমন: বুখারী: ৫০২৭)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = currentTheme.primary,
                            unfocusedBorderColor = Color(0xFF374151),
                            focusedLabelColor = currentTheme.primary,
                            unfocusedLabelColor = Color(0xFF9CA3AF),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Author Name
                    OutlinedTextField(
                        value = authorName,
                        onValueChange = { authorName = it },
                        label = { Text("লেখকের নাম") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = currentTheme.primary,
                            unfocusedBorderColor = Color(0xFF374151),
                            focusedLabelColor = currentTheme.primary,
                            unfocusedLabelColor = Color(0xFF9CA3AF),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Featured Post Checkbox
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF1E2330))
                            .clickable { isFeatured = !isFeatured }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isFeatured,
                            onCheckedChange = { isFeatured = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = currentTheme.primary,
                                checkmarkColor = Color.Black
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "আজকের বিশেষ শিক্ষা (Featured)",
                                color = Color.White,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "স্ক্রিনের সবার উপরে বড় করে প্রদর্শিত হবে",
                                color = Color(0xFF9CA3AF),
                                fontSize = 11.5.sp
                            )
                        }
                    }
                }

                HorizontalDivider(
                    color = Color.White.copy(alpha = 0.12f),
                    modifier = Modifier.padding(vertical = 10.dp)
                )

                // Save / Publish Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color.White
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
                    ) {
                        Text("বাতিল")
                    }

                    Button(
                        onClick = {
                            if (title.isBlank()) {
                                errorMessage = "শিরোনাম দেওয়া আবশ্যক!"
                                return@Button
                            }
                            if (bengaliText.isBlank() && explanation.isBlank()) {
                                errorMessage = "বাংলা অনুবাদ বা বিস্তারিত ব্যাখ্যা অন্তত একটি দেওয়া আবশ্যক!"
                                return@Button
                            }

                            val now = System.currentTimeMillis()
                            val postToSave = DailyTeachingPost(
                                id = initialPost?.id ?: "post_${UUID.randomUUID().toString().take(8)}",
                                title = title.trim(),
                                categoryId = selectedCategoryId,
                                arabicText = arabicText.trim(),
                                bengaliText = bengaliText.trim(),
                                explanation = explanation.trim(),
                                reference = reference.trim(),
                                authorName = if (authorName.isBlank()) defaultAuthorName else authorName.trim(),
                                authorRole = "অ্যাডমিন",
                                timestamp = initialPost?.timestamp ?: now,
                                dateBn = initialPost?.dateBn ?: DailyLearningRepository.formatTimestampToBn(now),
                                isFeatured = isFeatured,
                                isPublished = true
                            )

                            onSavePost(postToSave)
                            Toast.makeText(
                                context,
                                if (isEditMode) "পোস্ট আপডেট হয়েছে!" else "পোস্ট সফলভাবে প্রকাশিত হয়েছে!",
                                Toast.LENGTH_SHORT
                            ).show()
                            onDismiss()
                        },
                        modifier = Modifier.weight(1.5f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = currentTheme.primary,
                            contentColor = Color.Black
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isEditMode) "আপডেট করুন" else "প্রকাশ করুন",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
