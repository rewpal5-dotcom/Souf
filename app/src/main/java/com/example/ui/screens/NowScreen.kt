package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.AddComment
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CommunityThread
import com.example.data.NowSubTab
import com.example.data.ShortformVideo
import com.example.data.toDevanagari
import com.example.ui.SamvadaUiState
import com.example.ui.components.PillSubTab
import com.example.ui.components.SquircleAvatar
import com.example.ui.theme.LightThreadLine
import com.example.ui.theme.SamvadaBadgeOrange
import com.example.ui.theme.SamvadaInk
import com.example.ui.theme.SamvadaMutedText
import com.example.ui.theme.SamvadaPureWhite
import com.example.ui.theme.SamvadaSecondaryText
import com.example.ui.theme.TagDailyBg
import com.example.ui.theme.TagDailyText
import com.example.ui.theme.TagTravelBg
import com.example.ui.theme.TagTravelText

@Composable
fun NowScreen(
    uiState: SamvadaUiState,
    onSelectSubTab: (NowSubTab) -> Unit,
    onToggleShortformLike: (String) -> Unit,
    onToggleShortformBookmark: (String) -> Unit,
    onToggleShortformFollow: (String) -> Unit,
    onToggleShortformMute: () -> Unit,
    onNextShortform: () -> Unit,
    onOpenThread: (String) -> Unit,
    onOpenSearch: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (uiState.nowSubTab == NowSubTab.SHORTFORM) {
        val video = uiState.shortformVideos.getOrElse(uiState.activeShortformIndex) { uiState.shortformVideos.first() }
        ShortformImmersiveView(
            video = video,
            isMuted = uiState.shortformMuted,
            onSelectSubTab = onSelectSubTab,
            onToggleLike = { onToggleShortformLike(video.id) },
            onToggleBookmark = { onToggleShortformBookmark(video.id) },
            onToggleFollow = { onToggleShortformFollow(video.id) },
            onToggleMute = onToggleShortformMute,
            onNext = onNextShortform,
            onOpenSearch = onOpenSearch,
            onShowMessage = onShowMessage,
            modifier = modifier
        )
    } else {
        OpenChatCommunityFeed(
            threads = uiState.communityThreads,
            onSelectSubTab = onSelectSubTab,
            onOpenThread = onOpenThread,
            onOpenSearch = onOpenSearch,
            onShowMessage = onShowMessage,
            modifier = modifier
        )
    }
}

@Composable
private fun ShortformImmersiveView(
    video: ShortformVideo,
    isMuted: Boolean,
    onSelectSubTab: (NowSubTab) -> Unit,
    onToggleLike: () -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleFollow: () -> Unit,
    onToggleMute: () -> Unit,
    onNext: () -> Unit,
    onOpenSearch: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(onClick = onNext)
    ) {
        Image(
            painter = painterResource(id = video.imageRes),
            contentDescription = video.caption,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Subtle top & bottom dark scrims for crisp legibility
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .background(Brush.verticalGradient(listOf(Color(0x99000000), Color.Transparent)))
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .align(Alignment.BottomCenter)
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xBB000000))))
        )

        // Top Header Overlay
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 6.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "इदानीम्",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = SamvadaPureWhite,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onOpenSearch) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = stringResource(R.string.cd_search),
                        tint = SamvadaPureWhite,
                        modifier = Modifier.size(25.dp)
                    )
                }
                IconButton(onClick = onToggleMute) {
                    Icon(
                        imageVector = if (isMuted) Icons.Outlined.VolumeOff else Icons.Outlined.VolumeUp,
                        contentDescription = stringResource(R.string.cd_sound),
                        tint = SamvadaPureWhite,
                        modifier = Modifier.size(24.dp)
                    )
                }
                IconButton(onClick = { onShowMessage("व्यवस्था।") }) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = stringResource(R.string.cd_settings),
                        tint = SamvadaPureWhite,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PillSubTab(
                    label = "लघुचलच्चित्रम्",
                    selected = true,
                    darkSurface = true,
                    onClick = { onSelectSubTab(NowSubTab.SHORTFORM) },
                    testTag = "subtab_shortform"
                )
                PillSubTab(
                    label = "मुक्तसंलापः",
                    selected = false,
                    darkSurface = true,
                    onClick = { onSelectSubTab(NowSubTab.OPEN_CHAT) },
                    testTag = "subtab_openchat"
                )
            }
        }

        // Right vertical action icons column matching Screenshot 12
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 10.dp, bottom = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ShortformActionIcon(
                icon = if (video.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                label = video.likesLabel,
                tint = if (video.isLiked) SamvadaBadgeOrange else SamvadaPureWhite,
                onClick = onToggleLike,
                testTag = "shortform_like_btn"
            )
            ShortformActionIcon(
                icon = Icons.Outlined.ChatBubbleOutline,
                label = video.commentCount.toDevanagari(),
                onClick = { onShowMessage("टिप्पण्यः उद्घाटिताः।") },
                testTag = "shortform_comment_btn"
            )
            ShortformActionIcon(
                icon = Icons.Filled.IosShare,
                label = video.shareCount.toDevanagari(),
                onClick = { onShowMessage("चलच्चित्रं साझेदारीकृतम्।") },
                testTag = "shortform_share_btn"
            )
            ShortformActionIcon(
                icon = if (video.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                label = video.bookmarkCount.toDevanagari(),
                onClick = onToggleBookmark,
                testTag = "shortform_bookmark_btn"
            )
            IconButton(onClick = onNext) {
                Icon(
                    imageVector = Icons.Filled.MoreHoriz,
                    contentDescription = stringResource(R.string.cd_more_options),
                    tint = SamvadaPureWhite
                )
            }
        }

        // Bottom left creator info & caption
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, end = 86.dp, bottom = 22.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SquircleAvatar(source = video.creatorAvatar, size = 34.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = video.creatorName,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    ),
                    color = SamvadaPureWhite
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Filled.Verified,
                    contentDescription = null,
                    tint = SamvadaPureWhite,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (video.isFollowing) Color(0x88FFFFFF) else Color.Transparent,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xAAFFFFFF)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onToggleFollow)
                        .testTag("shortform_follow_btn")
                ) {
                    Text(
                        text = if (video.isFollowing) "मित्रम्" else "मैत्रीं कुरु",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                        color = if (video.isFollowing) SamvadaInk else SamvadaPureWhite,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = video.caption,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                ),
                color = SamvadaPureWhite,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(5.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = Color(0xFFDDDDDF),
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = video.viewsLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFDDDDDF)
                )
            }
        }

        // Progress hairline along the very bottom
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(0.32f)
                .height(2.dp)
                .background(SamvadaPureWhite)
        )
    }
}

@Composable
private fun ShortformActionIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color = SamvadaPureWhite,
    onClick: () -> Unit,
    testTag: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.testTag(testTag)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(28.dp)
            )
        }
        Text(
            text = label,
            color = SamvadaPureWhite,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.offset(y = (-6).dp)
        )
    }
}

@Composable
private fun OpenChatCommunityFeed(
    threads: List<CommunityThread>,
    onSelectSubTab: (NowSubTab) -> Unit,
    onOpenThread: (String) -> Unit,
    onOpenSearch: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SamvadaPureWhite)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        // Header matching Screenshot 13
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "इदानीम्",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = SamvadaInk,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onOpenSearch) {
                Icon(Icons.Outlined.Search, stringResource(R.string.cd_search), tint = SamvadaInk, modifier = Modifier.size(25.dp))
            }
            IconButton(onClick = { onShowMessage("नूतनसभा-सृजनम्।") }) {
                Icon(Icons.Outlined.AddComment, stringResource(R.string.cd_new_chat), tint = SamvadaInk, modifier = Modifier.size(23.dp))
            }
            IconButton(onClick = { onShowMessage("व्यवस्था।") }) {
                Icon(Icons.Outlined.Settings, stringResource(R.string.cd_settings), tint = SamvadaInk, modifier = Modifier.size(24.dp))
            }
        }

        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PillSubTab(
                label = "लघुचलच्चित्रम्",
                selected = false,
                onClick = { onSelectSubTab(NowSubTab.SHORTFORM) },
                testTag = "subtab_shortform"
            )
            PillSubTab(
                label = "मुक्तसंलापः",
                selected = true,
                onClick = { onSelectSubTab(NowSubTab.OPEN_CHAT) },
                testTag = "subtab_openchat"
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp)
        ) {
            item {
                Text(
                    text = "प्रचलिताः सभाः",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = SamvadaInk,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            items(threads, key = { it.id }) { thread ->
                CommunityThreadCard(
                    thread = thread,
                    onClick = { onOpenThread(thread.id) }
                )
                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun CommunityThreadCard(
    thread: CommunityThread,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp)
            .testTag("community_thread_${thread.id}")
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            // Left rail with avatar & curved connector line
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(42.dp)
            ) {
                SquircleAvatar(source = thread.authorAvatar, size = 38.dp)
                Spacer(modifier = Modifier.height(4.dp))
                Canvas(
                    modifier = Modifier
                        .width(24.dp)
                        .height(if (thread.imageRes != null) 225.dp else 130.dp)
                ) {
                    val startX = size.width / 2f
                    val path = Path().apply {
                        moveTo(startX, 0f)
                        lineTo(startX, size.height - 20f)
                        quadraticTo(startX, size.height, startX + 22f, size.height)
                    }
                    drawPath(
                        path = path,
                        color = LightThreadLine,
                        style = Stroke(width = 3f)
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Main post column
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = thread.roomTitle,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp
                    ),
                    color = SamvadaInk
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${thread.authorName} · ${thread.timeAgo}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SamvadaSecondaryText
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        color = if (thread.isTravelTag) TagTravelBg else TagDailyBg,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = thread.categoryTag,
                            color = if (thread.isTravelTag) TagTravelText else TagDailyText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))

                if (thread.imageRes != null) {
                    Image(
                        painter = painterResource(id = thread.imageRes),
                        contentDescription = thread.roomTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                if (!thread.postText.isNullOrEmpty()) {
                    Text(
                        text = thread.postText,
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                        color = SamvadaInk
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Reaction badges row
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(horizontalArrangement = Arrangement.spacedBy((-4).dp)) {
                        thread.reactionEmojis.forEach { emoji ->
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(SamvadaPureWhite)
                                    .border(1.dp, Color(0xFFEEEEEE), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(emoji, fontSize = 11.sp)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${thread.reactionCount.toDevanagari()}  ·  टिप्पण्यः ${thread.commentCount.toDevanagari()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SamvadaMutedText
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Indented reply snippet
                Row(verticalAlignment = Alignment.Top) {
                    SquircleAvatar(source = thread.replyPreviewAvatar, size = 28.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = thread.replyPreviewAuthor,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = SamvadaInk
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "· ${thread.timeAgo}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SamvadaSecondaryText
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = thread.replyPreviewText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SamvadaInk
                        )
                    }
                }
            }
        }
    }
}
