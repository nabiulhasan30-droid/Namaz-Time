package com.nabiul.namaztime.ui.screens

import android.content.Intent
import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
fun DailyLearningScreen(
    viewModel: DailyLearningViewModel,
    onBack: () -> Unit,
    onNavigateToAdminDashboard: () -> Unit
) {
    val context = LocalContext.current
    val currentTheme = ThemeManager.currentTheme

    val filteredPosts by viewModel.filteredPosts.collectAsState()
    val featuredPost by viewModel.featuredPost.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isFavoritesOnly by viewModel.isFavoritesOnly.collectAsState()
    val favoriteIds by viewModel.favoriteIds.collectAsState()
    val isAdminLoggedIn by viewModel.isAdminLoggedIn.collectAsState()

    var showSearchField by remember { mutableStateOf(false) }
    var selectedPostForDetail by remember { mutableStateOf<DailyTeachingPost?>(null) }
    var fullScreenPost by remember { mutableStateOf<DailyTeachingPost?>(null) }
    var showAdminLoginDialog by remember { mutableStateOf(false) }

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
                onNavigateToAdminDashboard()
            }
        )
    }

    Scaffold(
        containerColor = Color(0xFFF8FAFC),
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "Daily Learning",
                                color = Color(0xFF0F172A),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Quran, Hadith & Islamic Knowledge Base",
                                color = Color(0xFF059669),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color(0xFF1E293B)
                            )
                        }
                    },
                    actions = {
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
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.White
                    )
                )
                HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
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
                        placeholder = { Text("Search Hadith, Ayah or topic...", fontSize = 13.sp, color = Color(0xFF94A3B8)) },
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

            // Horizontal Categories Scroll Bar with vibrant category colors
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(TeachingCategory.entries) { category ->
                    val isSelected = selectedCategory.equals(category.id, ignoreCase = true)
                    val catColor = Color(category.badgeColorHex)

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (isSelected) catColor
                                else catColor.copy(alpha = 0.08f)
                            )
                            .border(
                                width = 1.2.dp,
                                color = if (isSelected) catColor else catColor.copy(alpha = 0.35f),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable { viewModel.selectCategory(category.id) }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = category.titleEn,
                            color = if (isSelected) Color.White else catColor,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Posts Feed List
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 24.dp, top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Today's Featured Card (Only show on "all" categories and no search query)
                if (selectedCategory == "all" && searchQuery.isBlank() && !isFavoritesOnly && featuredPost != null) {
                    item {
                        FeaturedPostCard(
                            post = featuredPost!!,
                            onClick = { selectedPostForDetail = featuredPost },
                            onOpenFullScreen = { fullScreenPost = featuredPost }
                        )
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
                                    text = if (isFavoritesOnly) "No bookmarked posts found" else "No posts found",
                                    color = Color(0xFF64748B),
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                } else {
                    // Posts Cards
                    items(filteredPosts, key = { it.id }) { post ->
                        BlogPostCard(
                            post = post,
                            isFavorite = favoriteIds.contains(post.id),
                            onToggleFavorite = { viewModel.toggleFavorite(post.id) },
                            onClick = { selectedPostForDetail = post },
                            onOpenFullScreen = { fullScreenPost = post }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FeaturedPostCard(
    post: DailyTeachingPost,
    onClick: () -> Unit,
    onOpenFullScreen: () -> Unit = {}
) {
    val category = TeachingCategory.fromId(post.categoryId)
    val categoryColor = Color(category.badgeColorHex)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .border(
                width = 1.2.dp,
                color = Color(0xFFE2E8F0),
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Header Row: Featured Badge & Category
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFFEF3C7))
                            .border(1.dp, Color(0xFFF59E0B), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "⭐ Featured Teaching",
                            color = Color(0xFFB45309),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(categoryColor.copy(alpha = 0.10f))
                            .border(1.dp, categoryColor.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = category.titleEn,
                            color = categoryColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    text = post.dateBn,
                    color = Color(0xFF64748B),
                    fontSize = 11.sp
                )
            }

            // Arabic text snippet if present (crisp black typography)
            if (post.arabicText.isNotBlank()) {
                Text(
                    text = post.arabicText,
                    color = Color(0xFF000000),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    lineHeight = 28.sp,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Post Title (Crisp Black)
            Text(
                text = post.title,
                color = Color(0xFF0F172A),
                fontSize = 16.5.sp,
                fontWeight = FontWeight.Bold
            )

            // Meaning Preview (Crisp Charcoal)
            val preview = post.bengaliText.ifBlank { post.explanation }
            Text(
                text = preview,
                color = Color(0xFF334155),
                fontSize = 13.5.sp,
                lineHeight = 20.sp,
                maxLines = 3
            )

            // Bottom CTA
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Posted by: Admin",
                    color = Color(0xFF64748B),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = onOpenFullScreen,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fullscreen,
                            contentDescription = "Full Screen Reader",
                            tint = Color(0xFF2563EB),
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    Text(
                        text = "Read More →",
                        color = Color(0xFF0F172A),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun BlogPostCard(
    post: DailyTeachingPost,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
    onOpenFullScreen: () -> Unit = {}
) {
    val context = LocalContext.current
    val category = TeachingCategory.fromId(post.categoryId)
    val categoryColor = Color(category.badgeColorHex)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Category & Date Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(categoryColor.copy(alpha = 0.10f))
                        .border(1.dp, categoryColor.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = category.titleEn,
                        color = categoryColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = post.dateBn,
                    color = Color(0xFF64748B),
                    fontSize = 11.sp
                )
            }

            // Arabic text preview (Crisp Black)
            if (post.arabicText.isNotBlank()) {
                Text(
                    text = post.arabicText,
                    color = Color(0xFF000000),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }

            // Title (Crisp Bold Black)
            Text(
                text = post.title,
                color = Color(0xFF0F172A),
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Bold
            )

            // Meaning / Preview (Crisp Charcoal)
            val preview = post.bengaliText.ifBlank { post.explanation }
            if (preview.isNotBlank()) {
                Text(
                    text = preview,
                    color = Color(0xFF334155),
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    maxLines = 2
                )
            }

            // Card Footer: Author, Bookmark, Share, Read More
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Posted by: Admin",
                    color = Color(0xFF64748B),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    // Full Screen Reader Button (Adobe Reader style)
                    IconButton(
                        onClick = onOpenFullScreen,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fullscreen,
                            contentDescription = "Full Screen Reader",
                            tint = Color(0xFF2563EB),
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    // Bookmark
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (isFavorite) Color(0xFFD97706) else Color(0xFF94A3B8),
                            modifier = Modifier.size(17.dp)
                        )
                    }

                    // Share
                    IconButton(
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, post.title)
                                val text = "✨ ${post.title} ✨\n\n${post.bengaliText}\n\n— Posted by: Admin"
                                putExtra(Intent.EXTRA_TEXT, text)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share Post"))
                        },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share",
                            tint = Color(0xFF2563EB),
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    Text(
                        text = "Read More →",
                        color = Color(0xFF0F172A),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable(onClick = onClick)
                    )
                }
            }
        }
    }
}
