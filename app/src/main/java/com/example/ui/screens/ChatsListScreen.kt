package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.outlined.AddComment
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ChatFilter
import com.example.data.ChatRoomItem
import com.example.data.toDevanagari
import com.example.ui.SamvadaUiState
import com.example.ui.components.AnnouncementBanner
import com.example.ui.components.GroupAvatarCluster
import com.example.ui.components.OrangeBadge
import com.example.ui.components.PillSubTab
import com.example.ui.theme.SamvadaChipBorder
import com.example.ui.theme.SamvadaInk
import com.example.ui.theme.SamvadaMutedText
import com.example.ui.theme.SamvadaPureWhite
import com.example.ui.theme.SamvadaSecondaryText

@Composable
fun ChatsListScreen(
    uiState: SamvadaUiState,
    onSelectFilter: (ChatFilter) -> Unit,
    onOpenRoom: (String) -> Unit,
    onOpenSearch: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredRooms = when (uiState.chatFilter) {
        ChatFilter.ALL -> uiState.chatRooms
        ChatFilter.UNREAD -> uiState.chatRooms.filter { it.unreadCount > 0 }.ifEmpty { uiState.chatRooms }
        ChatFilter.FRIENDS -> uiState.chatRooms.filter { !it.isOpenChat && !it.isWork }
        ChatFilter.WORK -> uiState.chatRooms.filter { it.isWork }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SamvadaPureWhite)
    ) {
        // Header row matching screenshot: "संलापाः" + Search, New Chat, Settings
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "संलापाः",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = SamvadaInk,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onOpenSearch,
                modifier = Modifier.testTag("chats_search_btn")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = stringResource(R.string.cd_search),
                    tint = SamvadaInk,
                    modifier = Modifier.size(25.dp)
                )
            }
            IconButton(
                onClick = { onOpenRoom(uiState.chatRooms.first().id) },
                modifier = Modifier.testTag("chats_new_btn")
            ) {
                Icon(
                    imageVector = Icons.Outlined.AddComment,
                    contentDescription = stringResource(R.string.cd_new_chat),
                    tint = SamvadaInk,
                    modifier = Modifier.size(23.dp)
                )
            }
            IconButton(
                onClick = { onShowMessage("संलापव्यवस्था।") },
                modifier = Modifier.testTag("chats_settings_btn")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = stringResource(R.string.cd_settings),
                    tint = SamvadaInk,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // Horizontal filter chips matching screenshot
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            item {
                PillSubTab(
                    label = "सर्वे",
                    selected = uiState.chatFilter == ChatFilter.ALL,
                    onClick = { onSelectFilter(ChatFilter.ALL) },
                    testTag = "filter_all"
                )
            }
            item {
                PillSubTab(
                    label = "अपठिताः",
                    selected = uiState.chatFilter == ChatFilter.UNREAD,
                    badgeCount = uiState.totalUnread.coerceAtLeast(0),
                    onClick = { onSelectFilter(ChatFilter.UNREAD) },
                    testTag = "filter_unread"
                )
            }
            item {
                PillSubTab(
                    label = "मित्राणि",
                    selected = uiState.chatFilter == ChatFilter.FRIENDS,
                    badgeCount = 20,
                    onClick = { onSelectFilter(ChatFilter.FRIENDS) },
                    testTag = "filter_friends"
                )
            }
            item {
                PillSubTab(
                    label = "कार्यशाला",
                    selected = uiState.chatFilter == ChatFilter.WORK,
                    onClick = { onSelectFilter(ChatFilter.WORK) },
                    testTag = "filter_work"
                )
            }
            item {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clickable { onShowMessage("नूतनसञ्चिका निर्माणम्।") },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .border(1.dp, SamvadaChipBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.PlaylistAdd,
                            contentDescription = "सञ्चिका",
                            tint = SamvadaInk,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                AnnouncementBanner(
                    title = "अद्यतनं संवादकौतुकं जिज्ञास्यते किम्?",
                    subtitle = "संवादसन्देशाः दृश्यन्ताम्",
                    onClick = { onShowMessage("संवादसन्देशाः दर्शिताः।") }
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            items(filteredRooms, key = { it.id }) { room ->
                ChatRoomRow(
                    room = room,
                    onClick = { onOpenRoom(room.id) }
                )
            }
        }
    }
}

@Composable
private fun ChatRoomRow(
    room: ChatRoomItem,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 11.dp)
            .testTag("chat_room_${room.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GroupAvatarCluster(
            avatars = room.avatars,
            totalSize = 54.dp
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (room.isOpenChat) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(SamvadaMutedText),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Flag,
                            contentDescription = null,
                            tint = SamvadaPureWhite,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(5.dp))
                }
                Text(
                    text = room.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp
                    ),
                    color = SamvadaInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (room.memberCount != null) {
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = room.memberCount.toDevanagari(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SamvadaSecondaryText
                    )
                }
                if (room.isMuted) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Filled.NotificationsOff,
                        contentDescription = stringResource(R.string.cd_mute),
                        tint = SamvadaSecondaryText,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = room.preview,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
                color = SamvadaMutedText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = room.timeLabel,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                color = SamvadaSecondaryText
            )
            if (room.unreadCount > 0) {
                Spacer(modifier = Modifier.height(6.dp))
                OrangeBadge(count = room.unreadCount)
            }
        }
    }
}
