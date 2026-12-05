package com.nabiul.namaztime.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nabiul.namaztime.R
import com.nabiul.namaztime.data.model.DailyTeachingPost
import com.nabiul.namaztime.data.model.TeachingCategory
import com.nabiul.namaztime.ui.components.DefaultAdminAvatar
import com.nabiul.namaztime.ui.components.FacebookBackgroundTheme
import com.nabiul.namaztime.ui.components.RichTextFormatter
import com.nabiul.namaztime.ui.theme.BengaliDisplayFont
import com.nabiul.namaztime.ui.theme.BengaliReaderFont
import com.nabiul.namaztime.ui.theme.ThemeManager
import com.nabiul.namaztime.ui.viewmodel.DailyLearningViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyLearningScreen(
    viewModel: DailyLearningViewModel,
    onBack: () -> Unit,
    onNavigateToAdminDashboard: () -> Unit
) {
    val context = LocalContext.current
    val currentTheme = ThemeManager.currentTheme

    val filteredPosts by viewModel.filteredPosts.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isFavoritesOnly by viewModel.isFavoritesOnly.collectAsState()
    val favoriteIds by viewModel.favoriteIds.collectAsState()
    val isAdminLoggedIn by viewModel.isAdminLoggedIn.collectAsState()

    var showSearchField by remember { mutableStateOf(false) }
    var selectedPostForDetail by remember { mutableStateOf<DailyTeachingPost?>(null) }
    var fullScreenPost by remember { mutableStateOf<DailyTeachingPost?>(null) }
    var showAdminLoginDialog by remember { mutableStateOf(false) }
    var showPostEditorDialog by remember { mutableStateOf(false) }
    var editingPost by remember { mutableStateOf<DailyTeachingPost?>(null) }
    var postToDelete by remember { mutableStateOf<DailyTeachingPost?>(null) }

    // Full Screen Adobe Reader Dialog
    if (fullScreenPost != null) {
        val activePost = fullScreenPost!!
        FullScreenReaderDialog(
            post = activePost,
            isFavorite = favoriteIds.contains(activePost.id),
            onToggleFavorite = { viewModel.toggleFavorite(activePost.id) },
            onDismiss = { fullScreenPost = null }
        )
    }

    // Detail Dialog
    if (selectedPostForDetail != null) {
        val activePost = selectedPostForDetail!!
        TeachingDetailDialog(
            post = activePost,
            isFavorite = favoriteIds.contains(activePost.id),
            onToggleFavorite = { viewModel.toggleFavorite(activePost.id) },
            onDismiss = { selectedPostForDetail = null }
        )
    }

    // Admin Login Dialog
    if (showAdminLoginDialog) {
        AdminLoginDialog(
            initialEmail = "",
            onDismiss = { showAdminLoginDialog = false },
            onLogin = { email, pass -> viewModel.loginAdminSuspend(email, pass) },
            onLoginSuccess = {
                showAdminLoginDialog = false
                Toast.makeText(context, "অ্যাডমিন লগইন সফল হয়েছে!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Post Editor Dialog (Facebook Style)
    if (showPostEditorDialog) {
        AdminPostEditorDialog(
            initialPost = editingPost,
            defaultAuthorName = "Admin",
            onDismiss = {
                showPostEditorDialog = false
                editingPost = null
            },
            onSavePost = { post ->
                viewModel.savePost(post)
                showPostEditorDialog = false
                editingPost = null
            }
        )
    }

    // Delete confirmation dialog
    if (postToDelete != null) {
        AlertDialog(
            onDismissRequest = { postToDelete = null },
            title = { Text("পোস্ট মুছে ফেলতে চান?", fontWeight = FontWeight.Bold) },
            text = { Text("\"${postToDelete?.title}\" স্থায়ীভাবে মুছে যাবে।") },
            confirmButton = {
                Button(
                    onClick = {
                        val id = postToDelete?.id ?: return@Button
                        viewModel.deletePost(id) {
                            Toast.makeText(context, "পোস্ট মুছে ফেলা হয়েছে", Toast.LENGTH_SHORT).show()
                        }
                        postToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                ) {
                    Text("Delete", color = Color.White)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { postToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        containerColor = Color(0xFFF1F5F9),
        topBar = {
            Surface(
                color = Color.White,
                shadowElevation = 0.5.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color(0xFF1E293B)
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 2.dp),
                            verticalArrangement = Arrangement.spacedBy((-1).dp)
                        ) {
                            Text(
                                text = "প্রতিদিনের দ্বীনি শিক্ষা",
                                color = Color(0xFF0F172A),
                                fontFamily = BengaliDisplayFont,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 20.sp
                            )
                            Text(
                                text = "কুরআন, হাদিস ও ইসলামী জ্ঞান",
                                color = Color(0xFF059669),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 13.sp
                            )
                        }

                        // Search Toggle
                        IconButton(onClick = {
                            showSearchField = !showSearchField
                            if (!showSearchField) viewModel.setSearchQuery("")
                        }) {
                            Icon(
                                imageVector = if (showSearchField) Icons.Default.Close else Icons.Default.Search,
                                contentDescription = "Search",
                                tint = if (showSearchField) Color(0xFF2563EB) else Color(0xFF475569)
                            )
                        }

                        // Bookmark Filter
                        IconButton(onClick = { viewModel.toggleFavoritesOnly() }) {
                            Icon(
                                imageVector = if (isFavoritesOnly) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = "Favorites",
                                tint = if (isFavoritesOnly) Color(0xFFD97706) else Color(0xFF475569)
                            )
                        }

                        // Admin Panel Entry
                        IconButton(
                            onClick = {
                                if (isAdminLoggedIn) {
                                    onNavigateToAdminDashboard()
                                } else {
                                    showAdminLoginDialog = true
                                }
                            }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isAdminLoggedIn) Color(0xFFEDE9FE)
                                        else Color(0xFFF1F5F9)
                                    )
                                    .border(
                                        1.dp,
                                        if (isAdminLoggedIn) Color(0xFF7C3AED) else Color(0xFFCBD5E1),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isAdminLoggedIn) Icons.Default.Shield else Icons.Default.Lock,
                                    contentDescription = "Admin Panel",
                                    tint = if (isAdminLoggedIn) Color(0xFF7C3AED) else Color(0xFF475569),
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)
                }
            }
        },
        floatingActionButton = {
            if (isAdminLoggedIn) {
                FloatingActionButton(
                    onClick = {
                        editingPost = null
                        showPostEditorDialog = true
                    },
                    containerColor = Color(0xFF2563EB),
                    contentColor = Color.White,
                    shape = CircleShape
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Create Post",
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Category Filter Bar
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(vertical = 8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(TeachingCategory.entries) { category ->
                    val isSelected = selectedCategory.equals(category.id, ignoreCase = true)
                    val accent = Color(category.badgeColorHex)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSelected) accent else Color(0xFFF1F5F9))
                            .border(
                                width = 1.dp,
                                color = if (isSelected) accent else Color(0xFFE2E8F0),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable { viewModel.selectCategory(category.id) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = category.titleBn,
                            color = if (isSelected) Color.White else Color(0xFF334155),
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
            HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)

            // Search Field (if visible)
            if (showSearchField) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.setSearchQuery(it) },
                        placeholder = { Text("হাদিস, আয়াত বা বিষয় অনুসন্ধান করুন...", fontSize = 13.sp, color = Color(0xFF94A3B8)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = Color(0xFF2563EB),
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Clear",
                                        tint = Color(0xFF64748B),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = Color(0xFF2563EB),
                            unfocusedBorderColor = Color(0xFFCBD5E1),
                            focusedTextColor = Color(0xFF0F172A),
                            unfocusedTextColor = Color(0xFF0F172A)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            // Continuous Facebook-style Feed (No category division as requested)
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 80.dp, top = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // ==========================================
                // 1. Facebook "What's on your mind?" Composer Card
                // ==========================================
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                if (isAdminLoggedIn) {
                                    editingPost = null
                                    showPostEditorDialog = true
                                } else {
                                    showAdminLoginDialog = true
                                }
                            },
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            DefaultAdminAvatar(size = 42.dp)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(Color(0xFFF1F5F9))
                                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(22.dp))
                                    .padding(horizontal = 14.dp, vertical = 9.dp)
                            ) {
                                Text(
                                    text = "কী চিন্তা করছেন? একটি দ্বীনি পোস্ট লিখুন...",
                                    color = Color(0xFF64748B),
                                    fontSize = 13.sp
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF2563EB).copy(alpha = 0.1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PostAdd,
                                        contentDescription = null,
                                        tint = Color(0xFF2563EB),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Post",
                                        color = Color(0xFF2563EB),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // If empty state
                if (filteredPosts.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MenuBook,
                                    contentDescription = null,
                                    tint = Color(0xFF94A3B8),
                                    modifier = Modifier.size(48.dp)
                                )
                                Text(
                                    text = if (isFavoritesOnly) "কোনো সংরক্ষিত পোস্ট পাওয়া যায়নি" else "কোনো পোস্ট পাওয়া যায়নি",
                                    color = Color(0xFF64748B),
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                } else {
                    // All Posts rendered as Facebook-style cards
                    items(filteredPosts, key = { it.id }) { post ->
                        FacebookFeedPostCard(
                            post = post,
                            isFavorite = favoriteIds.contains(post.id),
                            isAdminLoggedIn = isAdminLoggedIn,
                            onToggleFavorite = { viewModel.toggleFavorite(post.id) },
                            onClick = { fullScreenPost = post },
                            onOpenFullScreen = { fullScreenPost = post },
                            onEdit = {
                                editingPost = post
                                showPostEditorDialog = true
                            },
                            onDelete = {
                                postToDelete = post
                            }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Facebook-style Post Card for feed display.
 * Supports:
 * - Admin profile header with date & public globe icon
 * - Facebook status gradient background (if enabled)
 * - Rich text parsing (bold, italic, colors, font sizes)
 * - Arabic Ayah / Hadith quote card
 * - Facebook interaction footer (Favorite, Read Full Screen, Share)
 */
@Composable
private fun FacebookFeedPostCard(
    post: DailyTeachingPost,
    isFavorite: Boolean,
    isAdminLoggedIn: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
    onOpenFullScreen: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    val bgTheme = FacebookBackgroundTheme.fromId(post.backgroundStyle)
    val hasCustomBg = bgTheme != FacebookBackgroundTheme.NONE

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp)),
        colors = CardDefaults.cardColors(
            containerColor = if (hasCustomBg) Color.Transparent else Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (hasCustomBg) {
                        Modifier.background(Brush.linearGradient(bgTheme.gradientColors))
                    } else Modifier
                )
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // ==========================================
                // 1. Post Header (Facebook Style)
                // ==========================================
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DefaultAdminAvatar(size = 42.dp, hasCustomBg = hasCustomBg)
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Admin",
                                    color = if (hasCustomBg) Color.White else Color(0xFF0F172A),
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = null,
                                    tint = if (hasCustomBg) Color(0xFF93C5FD) else Color(0xFF2563EB),
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            val catTitle = TeachingCategory.entries.find { it.id == post.categoryId }?.titleBn ?: "সাধারণ"
                            Text(
                                text = "${post.dateBn} • $catTitle",
                                color = if (hasCustomBg) Color.White.copy(alpha = 0.8f) else Color(0xFF059669),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // Pinned Badge & Admin Action Buttons
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (post.isFeatured) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (hasCustomBg) Color.Black.copy(alpha = 0.35f) else Color(0xFFFEF3C7)
                            ) {
                                Text(
                                    text = "⭐ Pinned",
                                    color = if (hasCustomBg) Color(0xFFFDE047) else Color(0xFFB45309),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        if (isAdminLoggedIn) {
                            IconButton(onClick = onEdit, modifier = Modifier.size(30.dp)) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit Post",
                                    tint = if (hasCustomBg) Color.White else Color(0xFF2563EB),
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            IconButton(onClick = onDelete, modifier = Modifier.size(30.dp)) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "Delete Post",
                                    tint = if (hasCustomBg) Color(0xFFFCA5A5) else Color(0xFFEF4444),
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                }

                // ==========================================
                // 2. Stylish Topic-Only Preview (Tap to open full post)
                // ==========================================
                val fallbackTopic = post.bengaliText
                    .ifBlank { post.explanation }
                    .replace(Regex("<[^>]*>"), " ")
                    .replace(Regex("[*_#`]+"), "")
                    .replace(Regex("\\s+"), " ")
                    .trim()
                    .take(100)
                val displayTopic = post.title.ifBlank {
                    if (fallbackTopic.isNotBlank()) fallbackTopic else "দ্বীনি পোস্ট"
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (hasCustomBg) Color.Black.copy(alpha = 0.22f)
                            else Color(0xFFF8FAFC)
                        )
                        .border(
                            width = 1.dp,
                            color = if (hasCustomBg) Color.White.copy(alpha = 0.2f) else Color(0xFFE2E8F0),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable(onClick = onClick)
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(36.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                if (hasCustomBg) Color(0xFFFDE047)
                                else Color(0xFF059669)
                            )
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = displayTopic,
                            color = if (hasCustomBg) Color.White else Color(0xFF0F172A),
                            fontFamily = BengaliReaderFont,
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 24.sp
                        )
                        if (post.reference.isNotBlank()) {
                            Text(
                                text = "সূত্র: ${post.reference}",
                                color = if (hasCustomBg) Color.White.copy(alpha = 0.8f) else Color(0xFF64748B),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                HorizontalDivider(
                    color = if (hasCustomBg) Color.White.copy(alpha = 0.2f) else Color(0xFFE2E8F0),
                    modifier = Modifier.padding(top = 4.dp)
                )

                // ==========================================
                // 5. Facebook Action Bar (Like, Read, Share)
                // ==========================================
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Like / Favorite
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onToggleFavorite)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Like",
                            tint = if (isFavorite) Color(0xFFEF4444)
                            else if (hasCustomBg) Color.White
                            else Color(0xFF64748B),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isFavorite) "পছন্দ" else "পছন্দ",
                            color = if (isFavorite) Color(0xFFEF4444)
                            else if (hasCustomBg) Color.White
                            else Color(0xFF64748B),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // Full Screen Reader (Adobe Reader style)
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenFullScreen)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fullscreen,
                            contentDescription = "Full Screen Reader",
                            tint = if (hasCustomBg) Color.White else Color(0xFF2563EB),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "সম্পূর্ণ পড়ুন",
                            color = if (hasCustomBg) Color.White else Color(0xFF2563EB),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Share
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                val bodyText = post.bengaliText.ifBlank { post.explanation }
                                val cleanBody = RichTextFormatter.stripTags(bodyText)
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, post.title)
                                    val text = buildString {
                                        if (post.title.isNotBlank()) append("✨ ${post.title} ✨\n\n")
                                        if (post.arabicText.isNotBlank()) append("${post.arabicText}\n\n")
                                        append("$cleanBody\n\n")
                                        if (post.reference.isNotBlank()) append("রেফারেন্স: ${post.reference}\n")
                                        append("— Posted by: Admin\n(Namaz Time App)")
                                    }
                                    putExtra(Intent.EXTRA_TEXT, text)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share Post"))
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share",
                            tint = if (hasCustomBg) Color.White else Color(0xFF64748B),
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = "শেয়ার",
                            color = if (hasCustomBg) Color.White else Color(0xFF64748B),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}
