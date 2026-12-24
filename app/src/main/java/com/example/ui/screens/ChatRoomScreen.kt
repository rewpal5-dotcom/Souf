package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SentimentSatisfied
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ChatMessage
import com.example.data.ChatRoomItem
import com.example.data.SamvadaData
import com.example.data.toDevanagari
import com.example.ui.components.SquircleAvatar
import com.example.ui.theme.ChatRoomSkyBg
import com.example.ui.theme.DevanagariSansFamily
import com.example.ui.theme.SamvadaBadgeOrange
import com.example.ui.theme.SamvadaDangerRed
import com.example.ui.theme.SamvadaDivider
import com.example.ui.theme.SamvadaInk
import com.example.ui.theme.SamvadaMutedText
import com.example.ui.theme.SamvadaPureWhite
import com.example.ui.theme.SamvadaSecondaryText
import com.example.ui.theme.SamvadaYellow

@Composable
fun ChatRoomScreen(
    room: ChatRoomItem,
    onBack: () -> Unit,
    onStartCall: () -> Unit,
    onSendMessage: (String, String?) -> Unit,
    onReact: (String, String) -> Unit,
    onEditMessage: (String, String) -> Unit,
    onBookmarkMessage: (String) -> Unit,
    onDeleteMessage: (String) -> Unit,
    onOpenShortform: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var inputText by remember { mutableStateOf("") }
    var selectedMenuMessage by remember { mutableStateOf<ChatMessage?>(null) }
    var editingMessage by remember { mutableStateOf<ChatMessage?>(null) }
    var editBuffer by remember { mutableStateOf("") }
    var replyQuote by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()
    val clipboard = LocalClipboardManager.current

    BackHandler {
        when {
            selectedMenuMessage != null -> selectedMenuMessage = null
            editingMessage != null -> editingMessage = null
            else -> onBack()
        }
    }

    LaunchedEffect(room.messages.size) {
        if (room.messages.isNotEmpty()) {
            listState.animateScrollToItem(room.messages.lastIndex)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ChatRoomSkyBg)
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            // Floating frosted top header bar matching screenshot
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0x88FFFFFF),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x99FFFFFF)),
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("chat_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = SamvadaInk,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = room.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            ),
                            color = SamvadaInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (room.memberCount != null) {
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = room.memberCount.toDevanagari(),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 17.sp
                                ),
                                color = Color(0xFF4F5D6B)
                            )
                        }
                    }
                }

                // Right pill with Search, Call, Menu
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0x88FFFFFF),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x99FFFFFF))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.height(48.dp)
                    ) {
                        IconButton(
                            onClick = { onShowMessage("सन्देशान्वेषणम्।") },
                            modifier = Modifier.testTag("chat_search_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = stringResource(R.string.cd_search),
                                tint = SamvadaInk,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        IconButton(
                            onClick = onStartCall,
                            modifier = Modifier.testTag("chat_call_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Call,
                                contentDescription = stringResource(R.string.cd_call),
                                tint = SamvadaInk,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        IconButton(
                            onClick = { onShowMessage("संलापसूची।") },
                            modifier = Modifier.testTag("chat_menu_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Menu,
                                contentDescription = stringResource(R.string.cd_menu),
                                tint = SamvadaInk,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            // Messages List
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(room.messages, key = { it.id }) { msg ->
                    ChatMessageItem(
                        message = msg,
                        onLongPress = { selectedMenuMessage = msg },
                        onTapVideo = onOpenShortform,
                        onShareVideo = { onShowMessage("लघुचलच्चित्रं साझेदारीकृतम्।") }
                    )
                }
            }

            // Reply preview chip
            if (replyQuote != null) {
                Surface(
                    color = Color(0xDDFFFFFF),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Reply,
                            contentDescription = null,
                            tint = SamvadaMutedText,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "प्रत्युत्तरम्: ${replyQuote}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SamvadaInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { replyQuote = null }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = stringResource(R.string.cd_close),
                                tint = SamvadaMutedText,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Floating bottom input bar matching screenshot
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = Color(0xCCEEF3F7),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x99FFFFFF)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Circular white '+' button
                        Surface(
                            shape = CircleShape,
                            color = SamvadaPureWhite,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { onShowMessage("चित्रं वा सञ्चिका संयोक्तुं शक्यते।") }
                                .testTag("chat_attach_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = stringResource(R.string.cd_attach),
                                    tint = SamvadaInk,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (inputText.isEmpty()) {
                                Text(
                                    text = "सन्देशं लिखतु...",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color(0xFF7D8C9A)
                                )
                            }
                            BasicTextField(
                                value = inputText,
                                onValueChange = { inputText = it },
                                textStyle = TextStyle(
                                    fontFamily = DevanagariSansFamily,
                                    fontSize = 15.sp,
                                    color = SamvadaInk
                                ),
                                cursorBrush = SolidColor(SamvadaInk),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                                    .testTag("chat_message_input")
                            )
                        }

                        IconButton(onClick = { inputText += " 😊" }) {
                            Icon(
                                imageVector = Icons.Outlined.SentimentSatisfied,
                                contentDescription = stringResource(R.string.cd_emoji),
                                tint = Color(0xFF4F5D6B),
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        if (inputText.isNotBlank()) {
                            Surface(
                                shape = CircleShape,
                                color = SamvadaYellow,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        onSendMessage(inputText, replyQuote)
                                        inputText = ""
                                        replyQuote = null
                                    }
                                    .testTag("chat_send_btn")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Send,
                                        contentDescription = stringResource(R.string.cd_send),
                                        tint = SamvadaInk,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        } else {
                            Surface(
                                shape = CircleShape,
                                color = SamvadaPureWhite,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable { onShowMessage("श्लोकान्वेषणम् #") }
                                    .testTag("chat_hashtag_btn")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Tag,
                                        contentDescription = "श्लोकचिह्नम्",
                                        tint = SamvadaInk,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Long-press Message Context Menu Overlay (matching Screenshot 6!)
        selectedMenuMessage?.let { msg ->
            MessageContextMenuOverlay(
                message = msg,
                onDismiss = { selectedMenuMessage = null },
                onReact = { emoji ->
                    onReact(msg.id, emoji)
                    selectedMenuMessage = null
                },
                onCopy = {
                    clipboard.setText(AnnotatedString(msg.text))
                    onShowMessage("सन्देशः अनुकृतः।")
                    selectedMenuMessage = null
                },
                onReply = {
                    replyQuote = msg.text.ifEmpty { msg.sharedTitle }
                    selectedMenuMessage = null
                },
                onShare = {
                    onShowMessage("सन्देशः साझेदारीकृतः।")
                    selectedMenuMessage = null
                },
                onBookmark = {
                    onBookmarkMessage(msg.id)
                    selectedMenuMessage = null
                },
                onAnnounce = {
                    onShowMessage("सभायां उद्घोषणा स्थापिता।")
                    selectedMenuMessage = null
                },
                onEdit = {
                    editingMessage = msg
                    editBuffer = msg.text
                    selectedMenuMessage = null
                },
                onDelete = {
                    onDeleteMessage(msg.id)
                    selectedMenuMessage = null
                }
            )
        }

        // Edit Dialog
        editingMessage?.let { target ->
            AlertDialog(
                onDismissRequest = { editingMessage = null },
                containerColor = SamvadaPureWhite,
                title = {
                    Text(
                        text = "सन्देशसंशोधनम्",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                },
                text = {
                    OutlinedTextField(
                        value = editBuffer,
                        onValueChange = { editBuffer = it },
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            onEditMessage(target.id, editBuffer)
                            editingMessage = null
                        }
                    ) {
                        Text("सुरक्षितं कुरु", color = SamvadaInk, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { editingMessage = null }) {
                        Text("त्यज", color = SamvadaMutedText)
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatMessageItem(
    message: ChatMessage,
    onLongPress: () -> Unit,
    onTapVideo: () -> Unit,
    onShareVideo: () -> Unit
) {
    if (message.sharedVideoThumbRes != null) {
        // Shared vertical video card bubble matching Screenshot 11
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = Color(0x55FFFFFF),
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onShareVideo)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.IosShare,
                        contentDescription = stringResource(R.string.cd_share),
                        tint = SamvadaInk,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .width(228.dp)
                    .height(310.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .combinedClickable(onClick = onTapVideo, onLongClick = onLongPress)
                    .testTag("shared_video_bubble")
            ) {
                Image(
                    painter = painterResource(id = message.sharedVideoThumbRes),
                    contentDescription = message.sharedTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xAA000000), Color.Transparent)
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFFCDD2)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🪷", fontSize = 11.sp)
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = message.sharedCreator.orEmpty(),
                            color = SamvadaPureWhite,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = null,
                            tint = SamvadaPureWhite,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = message.sharedTitle.orEmpty(),
                        color = SamvadaPureWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(SamvadaPureWhite),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = SamvadaInk,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
        return
    }

    if (message.isMe) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = message.timestamp,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                color = Color(0xFF566675),
                modifier = Modifier.padding(end = 6.dp, bottom = 2.dp)
            )
            Column(horizontalAlignment = Alignment.End) {
                Box {
                    Surface(
                        color = SamvadaYellow,
                        shape = RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 4.dp,
                            bottomStart = 18.dp,
                            bottomEnd = 18.dp
                        ),
                        modifier = Modifier
                            .widthIn(max = 260.dp)
                            .combinedClickable(
                                onClick = {},
                                onLongClick = onLongPress
                            )
                            .testTag("message_bubble_${message.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            if (message.replyToText != null) {
                                Text(
                                    text = "↩ ${message.replyToText}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF6B5C00),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }
                            Text(
                                text = message.text,
                                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                                color = SamvadaInk
                            )
                            if (message.isEdited) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "संशोधितम्",
                                    fontSize = 10.sp,
                                    color = Color(0xFF6B5C00)
                                )
                            }
                        }
                    }
                    if (message.reaction != null) {
                        ReactionPill(
                            emoji = message.reaction,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .offset(x = (-8).dp, y = 10.dp)
                        )
                    }
                }
            }
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            if (message.senderAvatar != null) {
                SquircleAvatar(source = message.senderAvatar, size = 40.dp)
                Spacer(modifier = Modifier.width(8.dp))
            }
            Column {
                Text(
                    text = message.senderName,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = Color(0xFF3E4C59),
                    modifier = Modifier.padding(start = 2.dp, bottom = 3.dp)
                )
                Row(verticalAlignment = Alignment.Bottom) {
                    Box {
                        Surface(
                            color = SamvadaPureWhite,
                            shape = RoundedCornerShape(
                                topStart = 4.dp,
                                topEnd = 18.dp,
                                bottomStart = 18.dp,
                                bottomEnd = 18.dp
                            ),
                            modifier = Modifier
                                .widthIn(max = 230.dp)
                                .combinedClickable(
                                    onClick = {},
                                    onLongClick = onLongPress
                                )
                                .testTag("message_bubble_${message.id}")
                        ) {
                            Text(
                                text = message.text,
                                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                                color = SamvadaInk,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                        if (message.reaction != null) {
                            ReactionPill(
                                emoji = message.reaction,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .offset(x = 8.dp, y = 10.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = message.timestamp,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        color = Color(0xFF566675),
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ReactionPill(emoji: String, modifier: Modifier = Modifier) {
    Surface(
        shape = CircleShape,
        color = SamvadaPureWhite,
        shadowElevation = 2.dp,
        modifier = modifier
    ) {
        Text(
            text = emoji,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun MessageContextMenuOverlay(
    message: ChatMessage,
    onDismiss: () -> Unit,
    onReact: (String) -> Unit,
    onCopy: () -> Unit,
    onReply: () -> Unit,
    onShare: () -> Unit,
    onBookmark: () -> Unit,
    onAnnounce: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x552C3E50))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .testTag("message_context_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.End
        ) {
            // Selected message preview bubble
            if (message.text.isNotEmpty()) {
                Surface(
                    color = if (message.isMe) SamvadaYellow else SamvadaPureWhite,
                    shape = RoundedCornerShape(18.dp),
                    shadowElevation = 4.dp,
                    modifier = Modifier.padding(bottom = 10.dp)
                ) {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = SamvadaInk,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
            }

            // Reaction emojis pill bar
            Surface(
                color = SamvadaPureWhite,
                shape = RoundedCornerShape(30.dp),
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SamvadaData.reactionEmojis.forEach { emoji ->
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { onReact(emoji) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = emoji, fontSize = 23.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Vertical action menu card matching Screenshot 6
            Surface(
                color = SamvadaPureWhite,
                shape = RoundedCornerShape(18.dp),
                shadowElevation = 10.dp,
                modifier = Modifier.fillMaxWidth(0.86f)
            ) {
                Column {
                    ContextMenuItem("अनुकरणम्", Icons.Filled.ContentCopy, onClick = onCopy)
                    HorizontalDivider(color = SamvadaDivider)
                    ContextMenuItem("वरणानुकरणम्", Icons.Filled.SelectAll, onClick = onCopy)
                    HorizontalDivider(color = SamvadaDivider)
                    ContextMenuItem("प्रत्युत्तरम्", Icons.AutoMirrored.Filled.Reply, onClick = onReply)
                    HorizontalDivider(color = SamvadaDivider)
                    ContextMenuItem("साझेदारी", Icons.Filled.IosShare, onClick = onShare)
                    HorizontalDivider(color = SamvadaDivider)
                    ContextMenuItem("स्वसन्देशः", Icons.Filled.PersonOutline, onClick = onBookmark)
                    HorizontalDivider(color = SamvadaDivider)
                    ContextMenuItem("उद्घोषणा", Icons.Filled.Campaign, onClick = onAnnounce)
                    HorizontalDivider(color = SamvadaDivider)
                    ContextMenuItem("चिह्नस्थापनम्", Icons.Filled.BookmarkBorder, onClick = onBookmark)
                    HorizontalDivider(color = SamvadaDivider)
                    ContextMenuItem("चित्रग्रहणम्", Icons.Filled.Crop, onClick = onShare)
                    if (message.isMe) {
                        HorizontalDivider(color = SamvadaDivider)
                        ContextMenuItem("संशोधनम्", Icons.Filled.Edit, onClick = onEdit, highlight = true)
                    }
                    HorizontalDivider(color = SamvadaDivider)
                    ContextMenuItem(
                        label = "विलोपः",
                        icon = Icons.Filled.DeleteOutline,
                        onClick = onDelete,
                        isDanger = true
                    )
                }
            }
        }
    }
}

@Composable
private fun ContextMenuItem(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    highlight: Boolean = false,
    isDanger: Boolean = false
) {
    val tint = if (isDanger) SamvadaBadgeOrange else SamvadaInk
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(if (highlight) Color(0xFFF3F3F5) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = if (isDanger) FontWeight.SemiBold else FontWeight.Normal,
                fontSize = 15.sp
            ),
            color = tint
        )
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
    }
}
