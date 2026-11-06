package com.nabiul.namaztime.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.nabiul.namaztime.ui.theme.CardBackground
import com.nabiul.namaztime.ui.theme.DarkBackground
import com.nabiul.namaztime.ui.theme.ThemeManager

@Composable
fun AboutDeveloperDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val currentTheme = ThemeManager.currentTheme
    val scrollState = rememberScrollState()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.88f)
                .clip(RoundedCornerShape(24.dp)),
            colors = CardDefaults.cardColors(containerColor = DarkBackground),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, currentTheme.primary.copy(alpha = 0.6f))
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = null,
                            tint = currentTheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "About Developer",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0x33FFFFFF))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Scrollable Content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(scrollState),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Profile Header Card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        currentTheme.primary.copy(alpha = 0.25f),
                                        CardBackground
                                    )
                                )
                            )
                            .border(1.dp, currentTheme.primary.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(currentTheme.primary, currentTheme.secondary)
                                        )
                                    )
                                    .border(2.dp, Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "NH",
                                    color = Color.Black,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            Text(
                                text = "Nabiul Hasan",
                                color = Color.White,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Developer & Islamic Scholar",
                                color = currentTheme.primary,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    // Contact Row
                    Button(
                        onClick = {
                            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:nabiulwap@gmail.com"))
                            context.startActivity(intent)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x331565C0)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF42A5F5)),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(vertical = 10.dp)
                    ) {
                        Icon(Icons.Default.Email, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Contact: nabiulwap@gmail.com", color = Color(0xFFBBDEFB), fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                    }

                    // 1. Academic Qualification
                    QualificationSectionCard(
                        title = "Academic Qualification",
                        icon = Icons.Default.School,
                        themeColor = currentTheme.primary,
                        items = listOf(
                            "B.A in English",
                            "M.A in English",
                            "B.A in Arabic",
                            "M.A in Arabic",
                            "B.Ed"
                        )
                    )

                    // 2. Other Qualification
                    QualificationSectionCard(
                        title = "Other Qualification",
                        icon = Icons.Default.Verified,
                        themeColor = Color(0xFF4CAF50),
                        items = listOf(
                            "Diploma in Pharmacy"
                        )
                    )

                    // 3. Islamic Qualification
                    QualificationSectionCard(
                        title = "Islamic Qualification",
                        icon = Icons.Default.Verified,
                        themeColor = Color(0xFFF1C40F),
                        items = listOf(
                            "Hafiz E Quran",
                            "Maulana (Alim)"
                        )
                    )

                    // 4. Additional Qualification (1 to 10)
                    QualificationSectionCard(
                        title = "Additional Qualification",
                        icon = Icons.Default.Verified,
                        themeColor = currentTheme.secondary,
                        items = listOf(
                            "1. Certificate in Desktop Publishing",
                            "2. Diploma In Information & Communication Technology",
                            "3. Certificate in Client Server Technology (CCST)",
                            "4. Diploma in Financial Accounting System (DFAS)",
                            "5. Certificate in Web Designing (CWD)",
                            "6. Diploma in Multimedia, Animation & Video Editing (DMAVE)",
                            "7. Diploma in TALLY. ERP9",
                            "8. ADVANCE DIPLOMA IN AUTOCAD",
                            "9. ADVANCE DIPLOMA IN SOFTWARE APPLICATION",
                            "10. ADVANCE DIPLOMA IN PRIMARY COMPUTER TEACHERS TRAINING"
                        ),
                        numbered = true
                    )
                }
            }
        }
    }
}

@Composable
private fun QualificationSectionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    themeColor: Color,
    items: List<String>,
    numbered: Boolean = false
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(0.6.dp, Color(0x33FFFFFF))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = themeColor, modifier = Modifier.size(18.dp))
                Text(
                    text = title,
                    color = themeColor,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            HorizontalDivider(color = Color(0x22FFFFFF))

            items.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(themeColor.copy(alpha = 0.08f))
                        .border(0.5.dp, themeColor.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!numbered) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(themeColor)
                        )
                    }
                    Text(
                        text = item,
                        color = Color(0xFFF3F4F6),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
