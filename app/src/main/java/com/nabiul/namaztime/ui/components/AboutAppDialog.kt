package com.nabiul.namaztime.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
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
fun AboutAppDialog(
    onDismiss: () -> Unit
) {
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
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = currentTheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "About This App",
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
                    // 1. Hero Banner
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        currentTheme.primary.copy(alpha = 0.22f),
                                        CardBackground
                                    )
                                )
                            )
                            .border(1.dp, currentTheme.primary.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                            .padding(18.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(currentTheme.primary.copy(alpha = 0.18f))
                                    .border(1.5.dp, currentTheme.primary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Mosque,
                                    contentDescription = null,
                                    tint = currentTheme.primary,
                                    modifier = Modifier.size(30.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            Text(
                                text = "Namaz Time • এই অ্যাপ সম্পর্কে",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = "নাখোদা মসজিদ ও পশ্চিমবঙ্গের প্রামাণ্য ওয়াক্তভিত্তিক অফলাইন সময়সূচী",
                                color = currentTheme.primary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                lineHeight = 17.sp
                            )
                        }
                    }

                    // 2. Purpose & Authenticity Card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardBackground),
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(0.8.dp, Color(0x28FFFFFF))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = currentTheme.primary,
                                    modifier = Modifier.size(19.dp)
                                )
                                Text(
                                    text = "কেন এই বিশেষ অ্যাপ?",
                                    color = currentTheme.primary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            HorizontalDivider(color = Color(0x1FFFFFFF))

                            Text(
                                text = "প্লে স্টোর এবং অ্যাপ স্টোরে লোকেশনভিত্তিক স্বয়ংক্রিয় নামাজের সময়সূচী প্রদর্শনের যতগুলো অ্যাপ পাওয়া যায়, আমরা তার প্রায় সবগুলোই পরীক্ষা করে দেখেছি। কিন্তু দুঃখের বিষয় হলো—কলকাতার ঐতিহ্যবাহী নাখোদা মসজিদের নির্ধারিত সময়সূচী কিংবা বিভিন্ন শহর ও গ্রামের মসজিদের প্রচলিত ক্যালেন্ডার ও বইয়ে প্রদত্ত সময়ের সাথে লোকেশনভিত্তিক ওই অ্যাপগুলোর কোনোটিরই নিখুঁত মিল পাওয়া যায় না।",
                                color = Color(0xFFE5E7EB),
                                fontSize = 13.5.sp,
                                lineHeight = 22.sp
                            )

                            Text(
                                text = "এই সমস্যার স্থায়ী সমাধানের লক্ষ্যে আমরা বিভিন্ন প্রামাণ্য ওয়াক্তভিত্তিক গ্রন্থ এবং কলকাতা তথা পশ্চিমবঙ্গের সমস্ত মসজিদের সংরক্ষিত সময়সূচী ও ক্যালেন্ডারের সাথে পূর্ণ সামঞ্জস্য বজায় রেখে এই বিশেষ অ্যাপটি তৈরি করেছি, ইনশাআল্লাহ।",
                                color = Color(0xFFE5E7EB),
                                fontSize = 13.5.sp,
                                lineHeight = 22.sp
                            )
                        }
                    }

                    // 3. Quranic Guidance & Appeal Card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0A1D16)),
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, currentTheme.primary.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MenuBook,
                                    contentDescription = null,
                                    tint = Color(0xFF34D399),
                                    modifier = Modifier.size(19.dp)
                                )
                                Text(
                                    text = "কুরআনের নির্দেশনা ও আমাদের আহ্বান",
                                    color = Color(0xFF34D399),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0x1A34D399))
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "সূরা আন-নিসা • আয়াত ১০৩",
                                        color = Color(0xFF6EE7B7),
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "“নিশ্চয়ই মুমিনদের ওপর নির্ধারিত সময়ে সালাত আদায় করা ফরজ করা হয়েছে।”",
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        fontStyle = FontStyle.Italic,
                                        lineHeight = 20.sp
                                    )
                                }
                            }

                            Text(
                                text = "পবিত্র কুরআনের সূরা আন-নিসার ১০৩ নম্বর আয়াতে আল্লাহ তাআলা নির্দিষ্ট সময়ে নামাজ আদায় করার যে নির্দেশ প্রদান করেছেন, বর্তমান যুগে আল্লাহ পাক রব্বুল আলামীনের সেই হুকুম সহজ ও সঠিকভাবে পালনের সুবিধার্থে আমরা এই অ্যাপ্লিকেশনটি তৈরি করেছি।",
                                color = Color(0xFFE5E7EB),
                                fontSize = 13.5.sp,
                                lineHeight = 22.sp
                            )

                            Text(
                                text = "তাই আপনাদের সকলের কাছে আন্তরিক অনুরোধ—এই অ্যাপের নির্ধারিত সময়সূচী অনুযায়ী নিয়মিত নামাজ আদায় করুন। ইনশাআল্লাহ, এর মাধ্যমে আপনাদের নামাজ সঠিক ও নির্ভুল সময়ে আদায় করা নিশ্চিত হবে।",
                                color = Color(0xFFFDE68A),
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 22.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = currentTheme.primary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "বন্ধ করুন",
                        color = Color.Black,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
