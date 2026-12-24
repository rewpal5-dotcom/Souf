package com.example.ui.screens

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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AvatarPresets
import com.example.data.FollowingEntry
import com.example.data.FriendContact
import com.example.data.FriendsSubTab
import com.example.data.NewsPost
import com.example.data.SamvadaData
import com.example.data.UserProfile
import com.example.data.toDevanagari
import com.example.ui.SamvadaUiState
import com.example.ui.components.AnnouncementBanner
import com.example.ui.components.PillSubTab
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.SquircleAvatar
import com.example.ui.theme.BirthdaySoftPink
import com.example.ui.theme.ChannelSoftAmber
import com.example.ui.theme.RecommendSoftGold
import com.example.ui.theme.SamvadaBadgeOrange
import com.example.ui.theme.SamvadaChipBorder
import com.example.ui.theme.SamvadaDivider
import com.example.ui.theme.SamvadaInk
import com.example.ui.theme.SamvadaMutedText
import com.example.ui.theme.SamvadaPureWhite
import com.example.ui.theme.SamvadaSecondaryText

@Composable
fun FriendsScreen(
    uiState: SamvadaUiState,
    myProfile: UserProfile,
    followingList: List<FollowingEntry>,
    onSelectSubTab: (FriendsSubTab) -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenUserPreview: (String, String) -> Unit,
    onToggleSort: () -> Unit,
    onToggleNewsLike: (String) -> Unit,
    onOpenGifts: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SamvadaPureWhite)
    ) {
        // Top header matching screenshot: Avatar + Name on left, 4 icons on right
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenProfile)
                    .padding(vertical = 4.dp)
                    .testTag("my_profile_header_button"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SquircleAvatar(
                    source = AvatarPresets.resolve(myProfile.avatarPreset),
                    size = 40.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = myProfile.displayName.ifBlank { SamvadaData.meName },
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = SamvadaInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "@${myProfile.handle}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Color(0xFF7A6100),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(
                onClick = onOpenSearch,
                modifier = Modifier.testTag("friends_search_btn")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = stringResource(R.string.cd_search),
                    tint = SamvadaInk,
                    modifier = Modifier.size(24.dp)
                )
            }
            IconButton(
                onClick = onOpenSearch,
                modifier = Modifier.testTag("friends_add_btn")
            ) {
                Icon(
                    imageVector = Icons.Outlined.PersonAdd,
                    contentDescription = stringResource(R.string.cd_add_friend),
                    tint = SamvadaInk,
                    modifier = Modifier.size(23.dp)
                )
            }
            IconButton(
                onClick = onOpenGifts,
                modifier = Modifier.testTag("friends_gift_btn")
            ) {
                Icon(
                    imageVector = Icons.Filled.CardGiftcard,
                    contentDescription = stringResource(R.string.cd_gift),
                    tint = SamvadaInk,
                    modifier = Modifier.size(22.dp)
                )
            }
            IconButton(
                onClick = onOpenProfile,
                modifier = Modifier.testTag("friends_settings_btn")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = stringResource(R.string.cd_settings),
                    tint = SamvadaInk,
                    modifier = Modifier.size(23.dp)
                )
            }
        }

        // Pill Sub-tabs: Friends | News
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PillSubTab(
                label = "मित्राणि",
                selected = uiState.friendsSubTab == FriendsSubTab.FRIENDS,
                onClick = { onSelectSubTab(FriendsSubTab.FRIENDS) },
                testTag = "subtab_friends"
            )
            PillSubTab(
                label = "वृत्तान्तः",
                selected = uiState.friendsSubTab == FriendsSubTab.NEWS,
                onClick = { onSelectSubTab(FriendsSubTab.NEWS) },
                testTag = "subtab_news"
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        if (uiState.friendsSubTab == FriendsSubTab.FRIENDS) {
            FriendsDirectoryContent(
                followingList = followingList,
                sortAlpha = uiState.friendSortAlpha,
                onToggleSort = onToggleSort,
                onOpenGifts = onOpenGifts,
                onOpenProfile = onOpenProfile,
                onOpenUserPreview = onOpenUserPreview,
                onShowMessage = onShowMessage
            )
        } else {
            FriendsNewsFeedContent(
                posts = uiState.newsPosts,
                onToggleLike = onToggleNewsLike,
                onShowMessage = onShowMessage
            )
        }
    }
}

@Composable
private fun FriendsDirectoryContent(
    followingList: List<FollowingEntry>,
    sortAlpha: Boolean,
    onToggleSort: () -> Unit,
    onOpenGifts: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenUserPreview: (String, String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val sortedFriends = if (sortAlpha) {
        SamvadaData.allFriends.sortedBy { it.name }
    } else {
        SamvadaData.allFriends.reversed()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            AnnouncementBanner(
                title = "अद्यतनं संवादकौतुकं जिज्ञास्यते किम्?",
                subtitle = "संवादसन्देशाः दृश्यन्ताम्",
                onClick = { onShowMessage("संवाद-उद्घोषणा उद्घाटिता।") }
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        if (followingList.isNotEmpty()) {
            item {
                SectionHeaderRow(title = "संयोजितानि मित्राणि ${followingList.size.toDevanagari()}")
            }
            items(followingList, key = { "live_${it.targetUid}" }) { entry ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenUserPreview(entry.targetUid, entry.targetHandle) }
                        .padding(horizontal = 16.dp, vertical = 9.dp)
                        .testTag("live_friend_${entry.targetHandle}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SquircleAvatar(source = AvatarPresets.resolve(entry.targetAvatarPreset), size = 48.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = entry.targetDisplayName.ifBlank { entry.targetHandle },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = SamvadaInk
                        )
                        Text(
                            text = "@${entry.targetHandle}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Color(0xFF7A6100)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = RecommendSoftGold
                    ) {
                        Text(
                            text = "सजीवम्",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF6B5600),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
            item {
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = SamvadaDivider, modifier = Modifier.padding(horizontal = 16.dp))
            }
        }

        // Updated friends horizontal carousel
        item {
            SectionHeaderRow(title = "नूतनपरिचयः १२")
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(SamvadaData.updatedFriends, key = { it.id }) { friend ->
                    UpdatedFriendItem(
                        friend = friend,
                        onClick = {
                            if (friend.id == "f1") onOpenProfile()
                            else onShowMessage("${friend.name} : ${friend.statusShloka}")
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = SamvadaDivider, modifier = Modifier.padding(horizontal = 16.dp))
        }

        // Birthday friend section
        item {
            SectionHeaderRow(title = "जन्मदिनमित्रम् १")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onShowMessage("चारुदत्ताय जन्मदिनशुभाशयाः!") }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SquircleAvatar(source = SamvadaData.birthdayFriend.avatar, size = 48.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = SamvadaData.birthdayFriend.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = SamvadaInk
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "🎂", fontSize = 15.sp)
                    }
                    Text(
                        text = SamvadaData.birthdayFriend.statusShloka,
                        style = MaterialTheme.typography.bodySmall,
                        color = SamvadaMutedText
                    )
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SamvadaPureWhite,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SamvadaChipBorder),
                    modifier = Modifier
                        .clickable(onClick = onOpenGifts)
                        .testTag("birthday_gift_button")
                ) {
                    Text(
                        text = "उपहारदानम्",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = SamvadaInk,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }

            // Upcoming birthdays row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onShowMessage("आगामिनः ६ जन्मदिवसाः।") }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(BirthdaySoftPink),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "🥳", fontSize = 24.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "मित्राणां जन्मदिनं विलोकयन्तु",
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = SamvadaInk,
                    modifier = Modifier.weight(1f)
                )
                Text(text = "६", style = MaterialTheme.typography.bodyMedium, color = SamvadaMutedText)
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = SamvadaSecondaryText,
                    modifier = Modifier.size(18.dp)
                )
            }
            HorizontalDivider(color = SamvadaDivider, modifier = Modifier.padding(horizontal = 16.dp))
        }

        // Friends count + Sort toggle
        item {
            SectionHeaderRow(
                title = "मित्राणि ४२०",
                trailing = {
                    Row(
                        modifier = Modifier
                            .clickable(onClick = onToggleSort)
                            .padding(vertical = 4.dp)
                            .testTag("friends_sort_toggle"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "अकारादिक्रमः",
                            fontSize = 12.5.sp,
                            fontWeight = if (sortAlpha) FontWeight.Bold else FontWeight.Normal,
                            color = if (sortAlpha) SamvadaInk else SamvadaSecondaryText
                        )
                        Text(text = " · ", fontSize = 12.5.sp, color = SamvadaSecondaryText)
                        Text(
                            text = "नूतनक्रमः",
                            fontSize = 12.5.sp,
                            fontWeight = if (!sortAlpha) FontWeight.Bold else FontWeight.Normal,
                            color = if (!sortAlpha) SamvadaInk else SamvadaSecondaryText
                        )
                    }
                }
            )
            SpecialDirectoryRow(
                emoji = "🥰",
                bg = RecommendSoftGold,
                title = "प्रस्तावितमित्राणि",
                count = 28,
                onClick = { onShowMessage("२८ प्रस्तावितमित्राणि सन्ति।") }
            )
            SpecialDirectoryRow(
                emoji = "📢",
                bg = ChannelSoftAmber,
                title = "वाहिनीसमूहाः",
                count = 46,
                onClick = { onShowMessage("४६ संवादवाहिन्यः उपलभ्यन्ते।") }
            )
        }

        items(sortedFriends, key = { it.id }) { friend ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onShowMessage("${friend.name} : ${friend.statusShloka}") }
                    .padding(horizontal = 16.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SquircleAvatar(source = friend.avatar, size = 48.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = friend.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = SamvadaInk
                    )
                    Text(
                        text = friend.statusShloka,
                        style = MaterialTheme.typography.bodySmall,
                        color = SamvadaMutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun UpdatedFriendItem(
    friend: FriendContact,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(62.dp)
            .clickable(onClick = onClick)
    ) {
        Box {
            SquircleAvatar(source = friend.avatar, size = 56.dp)
            if (friend.hasUpdate) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .align(Alignment.TopStart)
                        .offset(x = 0.dp, y = (-2).dp)
                        .clip(CircleShape)
                        .background(SamvadaBadgeOrange)
                )
            }
            if (friend.isAd) {
                Surface(
                    color = SamvadaPureWhite,
                    shape = RoundedCornerShape(8.dp),
                    shadowElevation = 1.dp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 4.dp, y = (-4).dp)
                ) {
                    Text(
                        text = "विज्ञा",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = SamvadaMutedText,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = friend.name,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
            color = SamvadaInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SpecialDirectoryRow(
    emoji: String,
    bg: Color,
    title: String,
    count: Int,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(bg),
            contentAlignment = Alignment.Center
        ) {
            Text(text = emoji, fontSize = 22.sp)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = SamvadaInk,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = count.toDevanagari(),
            style = MaterialTheme.typography.bodyMedium,
            color = SamvadaMutedText
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = SamvadaSecondaryText,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun FriendsNewsFeedContent(
    posts: List<NewsPost>,
    onToggleLike: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            AnnouncementBanner(
                title = "अद्यतनं संवादकौतुकं जिज्ञास्यते किम्?",
                subtitle = "संवादसन्देशाः दृश्यन्ताम्",
                onClick = { onShowMessage("नवीनतमवार्ताः दर्शिताः।") }
            )
            Spacer(modifier = Modifier.height(14.dp))
        }

        items(posts, key = { it.id }) { post ->
            NewsPostCard(
                post = post,
                onToggleLike = { onToggleLike(post.id) },
                onComment = { onShowMessage("टिप्पणीलेखनम् उद्घाटितम्।") }
            )
            Spacer(modifier = Modifier.height(22.dp))
        }
    }
}

@Composable
private fun NewsPostCard(
    post: NewsPost,
    onToggleLike: () -> Unit,
    onComment: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SquircleAvatar(source = post.authorAvatar, size = 40.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = post.authorName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = SamvadaInk
                )
                Text(
                    text = "${post.timeAgo} · ${post.updateLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = SamvadaSecondaryText
                )
            }
            IconButton(onClick = onComment) {
                Icon(
                    imageVector = Icons.Filled.MoreHoriz,
                    contentDescription = stringResource(R.string.cd_more_options),
                    tint = SamvadaSecondaryText
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Image(
            painter = painterResource(id = post.imageRes),
            contentDescription = stringResource(R.string.cd_post_image),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(18.dp))
                .border(0.5.dp, SamvadaDivider, RoundedCornerShape(18.dp))
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onToggleLike,
                modifier = Modifier.testTag("news_like_${post.id}")
            ) {
                Icon(
                    imageVector = if (post.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = stringResource(R.string.cd_like),
                    tint = if (post.isLiked) SamvadaBadgeOrange else SamvadaInk,
                    modifier = Modifier.size(24.dp)
                )
            }
            Text(
                text = post.likeCount.toDevanagari(),
                style = MaterialTheme.typography.bodySmall,
                color = SamvadaMutedText
            )
            Spacer(modifier = Modifier.width(10.dp))
            IconButton(onClick = onComment) {
                Icon(
                    imageVector = Icons.Outlined.ChatBubbleOutline,
                    contentDescription = stringResource(R.string.cd_comment),
                    tint = SamvadaInk,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Text(
            text = post.caption,
            style = MaterialTheme.typography.bodyMedium,
            color = SamvadaInk,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
    }
}
