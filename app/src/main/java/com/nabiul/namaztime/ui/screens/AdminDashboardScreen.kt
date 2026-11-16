package com.nabiul.namaztime.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nabiul.namaztime.data.model.DailyTeachingPost
import com.nabiul.namaztime.data.model.TeachingCategory
import com.nabiul.namaztime.ui.theme.CardBackground
import com.nabiul.namaztime.ui.theme.DarkBackground
import com.nabiul.namaztime.ui.theme.ThemeManager
import com.nabiul.namaztime.ui.viewmodel.DailyLearningViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    viewModel: DailyLearningViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val currentTheme = ThemeManager.currentTheme

    val posts by viewModel.posts.collectAsState()
    val isSyncing by viewModel.isSyncing.collectAsState()

    var showPostEditor by remember { mutableStateOf(false) }
    var editingPost by remember { mutableStateOf<DailyTeachingPost?>(null) }
    var postToDelete by remember { mutableStateOf<DailyTeachingPost?>(null) }
    var showFirebaseConfigDialog by remember { mutableStateOf(false) }
    var showPasswordChangeDialog by remember { mutableStateOf(false) }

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
            title = { Text("পোস্টটি মুছে ফেলতে চান?", color = Color.White) },
            text = {
                Text(
                    "\"${postToDelete?.title}\" পোস্টটি স্থায়ীভাবে মুছে ফেলা হবে।",
                    color = Color(0xFFD1D5DB)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val id = postToDelete?.id ?: return@Button
                        viewModel.deletePost(id) {
                            Toast.makeText(context, "পোস্টটি মুছে ফেলা হয়েছে", Toast.LENGTH_SHORT).show()
                        }
                        postToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                ) {
                    Text("মুছে ফেলুন", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { postToDelete = null }) {
                    Text("বাতিল", color = Color(0xFF9CA3AF))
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
            title = { Text("Firebase ক্লাউড সেটিংস", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Firebase Project ID দিন (যেখানে Firestore ডাটাবেজ তৈরি করা আছে):",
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
                        Toast.makeText(context, "Firebase Project ID সংরক্ষিত হয়েছে", Toast.LENGTH_SHORT).show()
                        showFirebaseConfigDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = currentTheme.primary)
                ) {
                    Text("সংরক্ষণ", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showFirebaseConfigDialog = false }) {
                    Text("বাতিল", color = Color(0xFF9CA3AF))
                }
            },
            containerColor = DarkBackground
        )
    }

    // Change Password Dialog
    if (showPasswordChangeDialog) {
        var newPass by remember { mutableStateOf("") }
        var confirmPass by remember { mutableStateOf("") }
        var error by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showPasswordChangeDialog = false },
            title = { Text("অ্যাডমিন পাসওয়ার্ড পরিবর্তন", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (error != null) {
                        Text(error ?: "", color = Color(0xFFEF4444), fontSize = 12.sp)
                    }
                    OutlinedTextField(
                        value = newPass,
                        onValueChange = { newPass = it },
                        label = { Text("নতুন পাসওয়ার্ড") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = currentTheme.primary,
                            unfocusedBorderColor = Color(0xFF374151),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = confirmPass,
                        onValueChange = { confirmPass = it },
                        label = { Text("পাসওয়ার্ড নিশ্চিত করুন") },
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
                        if (newPass.length < 4) {
                            error = "পাসওয়ার্ড অন্তত ৪ অক্ষরের হতে হবে!"
                            return@Button
                        }
                        if (newPass != confirmPass) {
                            error = "উভয় পাসওয়ার্ড মিলছে না!"
                            return@Button
                        }
                        viewModel.changeAdminPassword(newPass)
                        Toast.makeText(context, "পাসওয়ার্ড সফলভাবে পরিবর্তিত হয়েছে!", Toast.LENGTH_SHORT).show()
                        showPasswordChangeDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = currentTheme.primary)
                ) {
                    Text("পরিবর্তন করুন", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPasswordChangeDialog = false }) {
                    Text("বাতিল", color = Color(0xFF9CA3AF))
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
                            text = "অ্যাডমিন প্যানেল",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${viewModel.getAdminName()} (${viewModel.getAdminEmail()})",
                            color = currentTheme.primary,
                            fontSize = 11.5.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "ফিরে যান",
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
                                contentDescription = "ক্লাউড সিঙ্ক",
                                tint = currentTheme.primary
                            )
                        }
                    }

                    // Settings / Password
                    IconButton(onClick = { showPasswordChangeDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.LockReset,
                            contentDescription = "পাসওয়ার্ড পরিবর্তন",
                            tint = Color.White
                        )
                    }

                    // Logout
                    IconButton(
                        onClick = {
                            viewModel.logoutAdmin()
                            Toast.makeText(context, "অ্যাডমিন লগআউট সম্পন্ন", Toast.LENGTH_SHORT).show()
                            onBack()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "লগআউট",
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
                text = { Text("নতুন পোস্ট লিখুন", fontWeight = FontWeight.Bold) }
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
                                text = "মোট প্রকাশিত পোস্ট",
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
                                    text = "কনফিগার করুন →",
                                    color = currentTheme.primary,
                                    fontSize = 11.sp
                                )
                            }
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
                        text = "প্রকাশিত পোস্টসমূহ (${posts.size}টি)",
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
                                        text = category.titleBn,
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
                        val preview = post.bengaliText.ifBlank { post.explanation }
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
                                    contentDescription = "এডিট",
                                    tint = currentTheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            // Delete Button
                            IconButton(onClick = { postToDelete = post }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "মুছে ফেলুন",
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
