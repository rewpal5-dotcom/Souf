package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AvatarPresets
import com.example.data.UserProfile
import com.example.ui.SearchUiState
import com.example.ui.components.SquircleAvatar
import com.example.ui.theme.RecommendSoftGold
import com.example.ui.theme.SamvadaCardGray
import com.example.ui.theme.SamvadaChipBorder
import com.example.ui.theme.SamvadaDivider
import com.example.ui.theme.SamvadaInk
import com.example.ui.theme.SamvadaMutedText
import com.example.ui.theme.SamvadaPureWhite
import com.example.ui.theme.SamvadaSecondaryText
import com.example.ui.theme.SamvadaYellow
import kotlinx.coroutines.launch

@Composable
fun SearchScreen(
    myUid: String,
    query: String,
    searchState: SearchUiState,
    followingUids: Set<String>,
    onQueryChange: (String) -> Unit,
    onRetry: () -> Unit,
    onOpenScanner: () -> Unit,
    onOpenUserProfile: (UserProfile) -> Unit,
    onToggleFollow: suspend (UserProfile) -> Result<Boolean>,
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val focusRequester = remember { FocusRequester() }
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SamvadaPureWhite)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        // Frosted top search bar with trailing compact QR Scanner button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("search_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = SamvadaInk
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(SamvadaCardGray)
                    .border(1.dp, if (query.isNotEmpty()) SamvadaInk.copy(alpha = 0.25f) else Color.Transparent, RoundedCornerShape(24.dp))
                    .padding(start = 14.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    tint = SamvadaMutedText,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) {
                        Text(
                            text = "नाम, @soutv, वा UID अन्वेषय...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SamvadaSecondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = SamvadaInk,
                            fontWeight = FontWeight.Medium
                        ),
                        cursorBrush = SolidColor(SamvadaInk),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { onRetry() }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                            .testTag("search_input_field")
                    )
                }

                if (query.isNotEmpty()) {
                    IconButton(
                        onClick = { onQueryChange("") },
                        modifier = Modifier.testTag("search_clear_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "मार्जय",
                            tint = SamvadaMutedText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Compact QR Scanner camera button inside the search bar
                Surface(
                    shape = CircleShape,
                    color = SamvadaYellow,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onOpenScanner()
                        }
                        .testTag("search_qr_scan_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.QrCodeScanner,
                            contentDescription = "QR स्कैनर उद्घाटय",
                            tint = SamvadaInk,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
        }

        // Quick tip strip for @handle & QR scanner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = RecommendSoftGold,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onQueryChange("@")
                    }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.AlternateEmail, null, tint = SamvadaInk, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("@उपनाम", style = MaterialTheme.typography.labelMedium, color = SamvadaInk)
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SamvadaCardGray,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onOpenScanner()
                    }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.QrCodeScanner, null, tint = SamvadaInk, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("QR स्कैन", style = MaterialTheme.typography.labelMedium, color = SamvadaInk)
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        HorizontalDivider(color = SamvadaDivider)

        AnimatedContent(
            targetState = searchState,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "search_content"
        ) { state ->
            when (state) {
                SearchUiState.Idle, SearchUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = SamvadaInk, strokeWidth = 2.5.dp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "अन्वेषणं प्रचलति...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SamvadaMutedText
                            )
                        }
                    }
                }

                is SearchUiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodyLarge,
                                color = SamvadaMutedText
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = onRetry,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SamvadaYellow,
                                    contentColor = SamvadaInk
                                )
                            ) {
                                Text("पुनः प्रयतस्व", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                is SearchUiState.Success -> {
                    val users = state.users
                    if (users.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(28.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Surface(
                                    shape = CircleShape,
                                    color = RecommendSoftGold,
                                    modifier = Modifier.size(64.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.Search,
                                            contentDescription = null,
                                            tint = SamvadaInk,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "कोऽपि जनः न प्राप्तः।",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = SamvadaInk
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "उपनाम (@handle) सम्यक् लिखतु अथवा QR स्कैनर प्रयुञ्ज्यताम्।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SamvadaMutedText
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            item {
                                Text(
                                    text = if (query.isBlank()) "सूचितानि मित्राणि" else "अन्वेषण-फलानि",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SamvadaSecondaryText,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                                )
                            }
                            items(users, key = { it.id }) { user ->
                                val isMe = user.id == myUid
                                val isFollowing = followingUids.contains(user.id)
                                SearchUserRow(
                                    user = user,
                                    isMe = isMe,
                                    isFollowing = isFollowing,
                                    onClick = { onOpenUserProfile(user) },
                                    onToggleFollow = {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        scope.launch {
                                            val res = onToggleFollow(user)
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
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchUserRow(
    user: UserProfile,
    isMe: Boolean,
    isFollowing: Boolean,
    onClick: () -> Unit,
    onToggleFollow: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("search_user_${user.handle}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SquircleAvatar(
            source = AvatarPresets.resolve(user.avatarPreset),
            size = 48.dp
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = user.displayName.ifBlank { user.handle },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = SamvadaInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (isMe) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = RecommendSoftGold
                    ) {
                        Text(
                            text = "अहम्",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF6B5600),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Text(
                text = "@${user.handle}",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = Color(0xFF7A6100)
            )
            if (user.motto.isNotBlank()) {
                Text(
                    text = user.motto,
                    style = MaterialTheme.typography.bodySmall,
                    color = SamvadaMutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (!isMe) {
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (isFollowing) SamvadaCardGray else SamvadaYellow,
                border = if (isFollowing) androidx.compose.foundation.BorderStroke(1.dp, SamvadaChipBorder) else null,
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(onClick = onToggleFollow)
                    .testTag("search_follow_${user.handle}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isFollowing) Icons.Filled.Check else Icons.Filled.PersonAdd,
                        contentDescription = null,
                        tint = SamvadaInk,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isFollowing) "मित्रम्" else "मित्रं कुरु",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = SamvadaInk
                    )
                }
            }
        }
    }
}
