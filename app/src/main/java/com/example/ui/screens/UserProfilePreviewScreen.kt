package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AvatarPresets
import com.example.data.UserProfile
import com.example.ui.components.SquircleAvatar
import com.example.ui.theme.SamvadaInk
import com.example.ui.theme.SamvadaPureWhite
import com.example.ui.theme.SamvadaYellow
import kotlinx.coroutines.launch

@Composable
fun UserProfilePreviewScreen(
    myUid: String,
    targetUid: String,
    fallbackHandle: String?,
    followingUids: Set<String>,
    onLoadProfile: suspend (String) -> Result<UserProfile?>,
    onToggleFollow: suspend (UserProfile) -> Result<Boolean>,
    onStartChat: (UserProfile) -> Unit,
    onOpenQrCard: (UserProfile) -> Unit,
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var isLoading by remember { mutableStateOf(true) }
    var profile by remember { mutableStateOf<UserProfile?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var isTogglingFollow by remember { mutableStateOf(false) }

    LaunchedEffect(targetUid) {
        isLoading = true
        errorMsg = null
        val res = onLoadProfile(targetUid)
        isLoading = false
        res.fold(
            onSuccess = { loaded -> profile = loaded },
            onFailure = { e -> errorMsg = e.localizedMessage ?: "परिचयः न प्राप्तः।" }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF3E566E))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_sky_clouds),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0x55000000), Color(0x33000000), Color(0xCC0F141A))
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Top bar with Back and compact QR Code button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0x4D000000),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onBack)
                        .testTag("preview_back_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = SamvadaPureWhite
                        )
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                val loadedProfile = profile
                if (loadedProfile != null) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0x4D000000),
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onOpenQrCard(loadedProfile)
                            }
                            .testTag("preview_qr_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.QrCode2,
                                contentDescription = "QR कोडः दृश्यताम्",
                                tint = SamvadaPureWhite
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            when {
                isLoading -> {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = SamvadaYellow, strokeWidth = 3.dp)
                    }
                }

                errorMsg != null || profile == null -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "परिचयः न प्राप्तः",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = SamvadaPureWhite
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = errorMsg ?: fallbackHandle?.let { "@$it उपलभ्यते न।" } ?: "एषः UID संवादमञ्चे न विद्यते।",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xDDFFFFFF),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = onBack,
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SamvadaYellow, contentColor = SamvadaInk),
                            modifier = Modifier.height(50.dp)
                        ) {
                            Text("प्रतिगच्छ", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                else -> {
                    val user = profile!!
                    val isMe = user.id == myUid
                    val isFollowing = followingUids.contains(user.id)
                    val followScale by animateFloatAsState(
                        targetValue = if (isFollowing) 0.98f else 1f,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "follow_scale"
                    )
                    val followBg by animateColorAsState(
                        targetValue = if (isFollowing) Color(0x33FFFFFF) else SamvadaYellow,
                        label = "follow_bg"
                    )
                    val followFg = if (isFollowing) SamvadaPureWhite else SamvadaInk

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        SquircleAvatar(
                            source = AvatarPresets.resolve(user.avatarPreset),
                            size = 96.dp,
                            borderWidth = 3.dp,
                            borderColor = SamvadaPureWhite
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = user.displayName.ifBlank { user.handle },
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = SamvadaPureWhite,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "@${user.handle}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = SamvadaYellow
                        )
                        if (user.motto.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = user.motto,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xEEFFFFFF),
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Copyable UID Pill
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0x44000000),
                            modifier = Modifier
                                .border(1.dp, Color(0x44FFFFFF), RoundedCornerShape(16.dp))
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("Samvada UID", user.id))
                                    onShowMessage("UID अनुलिखितः!")
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "UID: ${user.id.take(18)}${if (user.id.length > 18) "…" else ""}",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.5.sp,
                                    color = SamvadaPureWhite
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(Icons.Filled.ContentCopy, "UID अनुलिख", tint = SamvadaYellow, modifier = Modifier.size(14.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(28.dp))

                        if (!isMe) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Button(
                                    onClick = {
                                        if (isTogglingFollow) return@Button
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        isTogglingFollow = true
                                        scope.launch {
                                            val res = onToggleFollow(user)
                                            isTogglingFollow = false
                                            res.fold(
                                                onSuccess = { nowFollowing ->
                                                    onShowMessage(
                                                        if (nowFollowing) "@${user.handle} मित्रत्वेन योजितः!"
                                                        else "@${user.handle} मित्रसूच्याः निष्कासितः।"
                                                    )
                                                },
                                                onFailure = { e ->
                                                    onShowMessage(e.localizedMessage ?: "कार्यं विफलम्।")
                                                }
                                            )
                                        }
                                    },
                                    shape = RoundedCornerShape(26.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = followBg,
                                        contentColor = followFg
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp)
                                        .scale(followScale)
                                        .testTag("preview_follow_btn")
                                ) {
                                    Icon(
                                        imageVector = if (isFollowing) Icons.Filled.Check else Icons.Filled.PersonAdd,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isFollowing) "मित्रम्" else "मित्रं कुरु",
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Button(
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onStartChat(user)
                                    },
                                    shape = RoundedCornerShape(26.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = SamvadaPureWhite,
                                        contentColor = SamvadaInk
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp)
                                        .testTag("preview_start_chat_btn")
                                ) {
                                    Icon(Icons.Outlined.ChatBubbleOutline, null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("संलापः", fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            Button(
                                onClick = { onOpenQrCard(user) },
                                shape = RoundedCornerShape(26.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SamvadaYellow, contentColor = SamvadaInk),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                            ) {
                                Icon(Icons.Filled.QrCode2, null, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("मम संकेतचिह्नम् पश्यतु", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
