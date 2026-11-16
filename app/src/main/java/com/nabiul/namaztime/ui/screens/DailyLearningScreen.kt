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
    var showAdminLoginDialog by remember { mutableStateOf(false) }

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
            initialEmail = viewModel.getAdminEmail(),
            onDismiss = { showAdminLoginDialog = false },
            onLogin = { email, pass -> viewModel.loginAdmin(email, pass) },
            onLoginSuccess = {
                showAdminLoginDialog = false
                onNavigateToAdminDashboard()
            }
        )
    }

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "প্রতিদিনের শিক্ষা",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "কুরআন, হাদিস ও ইসলামী জ্ঞান ভাণ্ডার",
                            color = currentTheme.primary,
                            fontSize = 11.sp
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
                    // Search Toggle
                    IconButton(onClick = {
                        showSearchField = !showSearchField
                        if (!showSearchField) viewModel.setSearchQuery("")
                    }) {
                        Icon(
                            imageVector = if (showSearchField) Icons.Default.Close else Icons.Default.Search,
                            contentDescription = "অনুসন্ধান",
                            tint = if (showSearchField) currentTheme.primary else Color.White
                        )
                    }

                    // Bookmark Filter
                    IconButton(onClick = { viewModel.toggleFavoritesOnly() }) {
                        Icon(
                            imageVector = if (isFavoritesOnly) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "পছন্দের তালিকা",
                            tint = if (isFavoritesOnly) currentTheme.primary else Color.White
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
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isAdminLoggedIn) currentTheme.primary.copy(alpha = 0.25f)
                                    else Color.White.copy(alpha = 0.08f)
                                )
                                .border(
                                    1.dp,
                                    if (isAdminLoggedIn) currentTheme.primary else Color.Transparent,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isAdminLoggedIn) Icons.Default.Shield else Icons.Default.Lock,
                                contentDescription = "অ্যাডমিন প্যানেল",
                                tint = if (isAdminLoggedIn) currentTheme.primary else Color.White,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xDD0D0E12)
                )
            )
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
                        placeholder = { Text("হাদিস, আয়াত বা বিষয় লিখে খুঁজুন...", fontSize = 13.sp) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = currentTheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "মুছুন",
                                        tint = Color.Gray,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = currentTheme.primary,
                            unfocusedBorderColor = Color(0xFF374151),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            // Horizontal Categories Scroll Bar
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
                                if (isSelected) currentTheme.primary
                                else Color(0xFF171B26)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isSelected) currentTheme.primary else Color(0x33FFFFFF),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable { viewModel.selectCategory(category.id) }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = category.titleBn,
                            color = if (isSelected) Color.Black else Color(0xFFE5E7EB),
                            fontSize = 12.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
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
                            onClick = { selectedPostForDetail = featuredPost }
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
                                    tint = Color.Gray,
                                    modifier = Modifier.size(48.dp)
                                )
                                Text(
                                    text = if (isFavoritesOnly) "কোনো সংরক্ষিত পোস্ট নেই" else "কোনো পোস্ট খুঁজে পাওয়া যায়নি",
                                    color = Color(0xFF9CA3AF),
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
                            onClick = { selectedPostForDetail = post }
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
    onClick: () -> Unit
) {
    val currentTheme = ThemeManager.currentTheme
    val category = TeachingCategory.fromId(post.categoryId)
    val categoryColor = Color(category.badgeColorHex)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        currentTheme.primary.copy(alpha = 0.25f),
                        CardBackground
                    )
                )
            )
            .border(
                1.2.dp,
                Brush.linearGradient(listOf(currentTheme.primary, currentTheme.secondary)),
                RoundedCornerShape(18.dp)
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
                            .background(currentTheme.primary)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "⭐ আজকের বিশেষ শিক্ষা",
                            color = Color.Black,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(categoryColor.copy(alpha = 0.2f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = category.titleBn,
                            color = categoryColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    text = post.dateBn,
                    color = Color(0xFF9CA3AF),
                    fontSize = 11.sp
                )
            }

            // Arabic text snippet if present
            if (post.arabicText.isNotBlank()) {
                Text(
                    text = post.arabicText,
                    color = currentTheme.primary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    lineHeight = 28.sp,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Post Title
            Text(
                text = post.title,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            // Meaning Preview
            val preview = post.bengaliText.ifBlank { post.explanation }
            Text(
                text = preview,
                color = Color(0xFFD1D5DB),
                fontSize = 13.sp,
                lineHeight = 19.sp,
                maxLines = 3
            )

            // Bottom CTA
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "লিখেছেন: ${post.authorName}",
                    color = Color(0xFF9CA3AF),
                    fontSize = 11.5.sp
                )

                Text(
                    text = "সম্পূর্ণ পড়ুন →",
                    color = currentTheme.primary,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun BlogPostCard(
    post: DailyTeachingPost,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val currentTheme = ThemeManager.currentTheme
    val category = TeachingCategory.fromId(post.categoryId)
    val categoryColor = Color(category.badgeColorHex)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardBackground)
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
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
                        .background(categoryColor.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = category.titleBn,
                        color = categoryColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = post.dateBn,
                    color = Color(0xFF6B7280),
                    fontSize = 11.sp
                )
            }

            // Arabic text preview
            if (post.arabicText.isNotBlank()) {
                Text(
                    text = post.arabicText,
                    color = currentTheme.primary.copy(alpha = 0.95f),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
            }

            // Title
            Text(
                text = post.title,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            // Meaning / Preview
            val preview = post.bengaliText.ifBlank { post.explanation }
            if (preview.isNotBlank()) {
                Text(
                    text = preview,
                    color = Color(0xFF9CA3AF),
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp,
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
                    text = "লেখক: ${post.authorName}",
                    color = Color(0xFF6B7280),
                    fontSize = 11.sp
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    // Bookmark
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "বুকমার্ক",
                            tint = if (isFavorite) currentTheme.primary else Color.Gray,
                            modifier = Modifier.size(17.dp)
                        )
                    }

                    // Share
                    IconButton(
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, post.title)
                                val text = "✨ ${post.title} ✨\n\n${post.bengaliText}\n\n— ${post.authorName}"
                                putExtra(Intent.EXTRA_TEXT, text)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "শেয়ার করুন"))
                        },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "শেয়ার",
                            tint = Color.Gray,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    Text(
                        text = "পড়ুন →",
                        color = currentTheme.primary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable(onClick = onClick)
                    )
                }
            }
        }
    }
}
