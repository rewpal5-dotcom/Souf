package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Wallet
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material3.OutlinedButton
import com.example.R
import com.example.data.AvatarPresets
import com.example.data.GiftItem
import com.example.data.SamvadaData
import com.example.data.UserProfile
import com.example.data.toDevanagari
import com.example.ui.components.SquircleAvatar
import com.example.ui.theme.SamvadaBadgeOrange
import com.example.ui.theme.SamvadaCardGray
import com.example.ui.theme.SamvadaInk
import com.example.ui.theme.SamvadaMutedText
import com.example.ui.theme.SamvadaPureWhite
import com.example.ui.theme.SamvadaYellow

@Composable
fun GiftsScreen(
    tokenBalance: Int,
    onSendGift: (Int, String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SamvadaPureWhite)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "उपहारमण्डपः",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = SamvadaInk,
                modifier = Modifier.weight(1f)
            )
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SamvadaYellow
            ) {
                Text(
                    text = "मुद्राः ${tokenBalance.toDevanagari()}",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = SamvadaInk,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SamvadaCardGray,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "प्रीतिलक्षणम् उपहारदानम्",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = SamvadaInk
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "ददाति प्रतिगृह्णाति गुह्यमाख्याति पृच्छति।\nभुङ्क्ते भोजयते चैव षड्विधं प्रीतिलक्षणम्॥",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SamvadaMutedText
                        )
                    }
                }
            }

            items(SamvadaData.giftItems, key = { it.id }) { gift ->
                GiftCard(
                    gift = gift,
                    onSend = { onSendGift(gift.priceTokens, gift.title) }
                )
            }
        }
    }
}

@Composable
private fun GiftCard(gift: GiftItem, onSend: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SamvadaPureWhite,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEEEEE)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(gift.bgTint),
                contentAlignment = Alignment.Center
            ) {
                Text(text = gift.emoji, fontSize = 30.sp)
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = gift.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = SamvadaInk
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = gift.sanskritVerse,
                    style = MaterialTheme.typography.bodySmall,
                    color = SamvadaMutedText
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${gift.priceTokens.toDevanagari()} मुद्राः",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = SamvadaInk
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onSend,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SamvadaYellow,
                    contentColor = SamvadaInk
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("send_gift_${gift.id}")
            ) {
                Text("समर्पय", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun MoreScreen(
    myProfile: UserProfile,
    onOpenProfile: () -> Unit,
    onOpenProfileEditor: () -> Unit,
    onOpenEditHandle: () -> Unit,
    onOpenQrCard: () -> Unit,
    onOpenQrScanner: () -> Unit,
    onSignOut: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tools = listOf(
        Triple("पञ्चाङ्गम्", Icons.Outlined.CalendarMonth, "पञ्चाङ्गं दृष्टम्।"),
        Triple("श्लोककोशः", Icons.Outlined.AutoStories, "सुभाषितकोशः उद्घाटितः।"),
        Triple("QR स्कैन", Icons.Outlined.QrCodeScanner, "QR स्कैनर उद्घाटितः।"),
        Triple("चित्रकोशः", Icons.Outlined.Collections, "चित्रसंग्रहः।"),
        Triple("रूपरेखा", Icons.Outlined.Palette, "रूपरेखासंपादनम्।"),
        Triple("धनकोशः", Icons.Outlined.Wallet, "मुद्राकोशः सुरक्षितः।"),
        Triple("सङ्केतचिह्नम्", Icons.Outlined.QrCode2, "व्यक्तिगतसङ्केतचिह्नम्।"),
        Triple("उपनाम", Icons.Outlined.Settings, "परिचय-संशोधनम्।")
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SamvadaPureWhite),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "अधिकम्",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = SamvadaInk,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { onShowMessage("अनुप्रयोगव्यवस्था।") }) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = stringResource(R.string.cd_settings),
                        tint = SamvadaInk
                    )
                }
            }
        }

        // User Profile Summary Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SamvadaCardGray,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenProfile)
                    .testTag("more_profile_card")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SquircleAvatar(source = AvatarPresets.resolve(myProfile.avatarPreset), size = 56.dp)
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = myProfile.displayName.ifBlank { SamvadaData.meName },
                            style = MaterialTheme.typography.titleLarge,
                            color = SamvadaInk
                        )
                        Text(
                            text = "@${myProfile.handle}",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF7A6100)
                        )
                        Text(
                            text = myProfile.motto.ifBlank { SamvadaData.meMotto },
                            style = MaterialTheme.typography.bodySmall,
                            color = SamvadaMutedText
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = SamvadaMutedText
                    )
                }
            }
        }

        // Daily Subhashitam Shloka Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFFFFF8D6),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "✦ अद्यतनं सुभाषितम् ✦",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF7A6100)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = SamvadaData.dailySubhashitam,
                        style = MaterialTheme.typography.titleMedium.copy(
                            lineHeight = 26.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = SamvadaInk,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = SamvadaData.dailySubhashitamSource,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF7A6100)
                    )
                }
            }
        }

        // 4x2 Tools grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                tools.chunked(4).forEach { rowTools ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        rowTools.forEach { (label, icon, msg) ->
                            MoreToolTile(
                                label = label,
                                icon = icon,
                                onClick = {
                                    when (label) {
                                        "रूपरेखा" -> onOpenProfileEditor()
                                        "सङ्केतचिह्नम्" -> onOpenQrCard()
                                        "QR स्कैन" -> onOpenQrScanner()
                                        "उपनाम" -> onOpenEditHandle()
                                        else -> onShowMessage(msg)
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Google Sign-Out action
        item {
            OutlinedButton(
                onClick = onSignOut,
                shape = RoundedCornerShape(18.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, SamvadaBadgeOrange.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("more_sign_out_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    tint = SamvadaBadgeOrange,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Google निर्गमनम् (Sign Out)",
                    color = SamvadaBadgeOrange,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun MoreToolTile(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = SamvadaInk,
            modifier = Modifier.size(26.dp)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
            color = SamvadaInk,
            maxLines = 1
        )
    }
}
