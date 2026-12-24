package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CommunityComment
import com.example.data.CommunityThread
import com.example.data.toDevanagari
import com.example.ui.components.SquircleAvatar
import com.example.ui.theme.CommunityThreadBlueBg
import com.example.ui.theme.CommunityThreadLine
import com.example.ui.theme.DevanagariSansFamily
import com.example.ui.theme.SamvadaInk
import com.example.ui.theme.SamvadaPureWhite
import com.example.ui.theme.SamvadaYellow

@Composable
fun CommunityDetailScreen(
    thread: CommunityThread,
    onBack: () -> Unit,
    onJoin: () -> Unit,
    onAddComment: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    var commentText by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CommunityThreadBlueBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .imePadding()
    ) {
        // Header bar matching Screenshot 5
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("community_close_btn")
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = stringResource(R.string.cd_close),
                    tint = SamvadaInk,
                    modifier = Modifier.size(26.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "प्रचलितसभा",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.5.sp
                    ),
                    color = SamvadaInk
                )
                Text(
                    text = thread.roomTitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF1F2D3A),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = {}) {
                Icon(
                    imageVector = Icons.Filled.MoreHoriz,
                    contentDescription = stringResource(R.string.cd_more_options),
                    tint = SamvadaInk
                )
            }
        }

        // Scrollable Thread Content
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Date Capsule
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0x33000000)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CalendarToday,
                                contentDescription = null,
                                tint = SamvadaPureWhite,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = thread.dateLabel,
                                color = SamvadaPureWhite,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // Root post item
            item {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        SquircleAvatar(source = thread.authorAvatar, size = 38.dp)
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .height(if (thread.imageRes != null) 180.dp else 64.dp)
                                .background(CommunityThreadLine)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = thread.authorName,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = SamvadaInk
                        )
                        Spacer(modifier = Modifier.height(6.dp))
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
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                        if (!thread.postText.isNullOrEmpty()) {
                            Surface(
                                color = SamvadaPureWhite,
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text(
                                    text = thread.postText,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = SamvadaInk,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0x33000000)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("❤️ ७", fontSize = 11.5.sp, color = SamvadaPureWhite)
                                    Text("😄 ५", fontSize = 11.5.sp, color = SamvadaPureWhite)
                                }
                            }
                            Text(
                                text = "प्रातः १०:०३",
                                fontSize = 11.sp,
                                color = Color(0xFF283A4B)
                            )
                        }
                    }
                }
            }

            // Comments divider row
            item {
                Row(
                    modifier = Modifier.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Color(0x44000000)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Reply,
                            contentDescription = null,
                            tint = SamvadaPureWhite,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "टिप्पण्यः ${thread.commentCount.toDevanagari()}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF213140)
                    )
                }
            }

            items(thread.comments, key = { it.id }) { comment ->
                CommunityCommentBubble(comment = comment)
            }
        }

        // Bottom CTA card matching Screenshot 5 (or Comment input once joined!)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            if (!thread.isJoined) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SamvadaPureWhite,
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "सभा सम्प्रत्यपि सक्रियं संवदति",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF666666)
                            )
                            Text(
                                text = "अधिकवार्ताः द्रष्टुम् इच्छसि किम्?",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                ),
                                color = SamvadaInk
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Button(
                            onClick = onJoin,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SamvadaYellow,
                                contentColor = SamvadaInk
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("community_join_btn")
                        ) {
                            Text(
                                text = "प्रविशतु",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = SamvadaPureWhite,
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            if (commentText.isEmpty()) {
                                Text(
                                    text = "स्वकीयां टिप्पणीं लिखतु...",
                                    color = Color(0xFF888888),
                                    fontSize = 14.5.sp
                                )
                            }
                            BasicTextField(
                                value = commentText,
                                onValueChange = { commentText = it },
                                textStyle = TextStyle(
                                    fontFamily = DevanagariSansFamily,
                                    fontSize = 15.sp,
                                    color = SamvadaInk
                                ),
                                cursorBrush = SolidColor(SamvadaInk),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                                    .testTag("community_comment_input")
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = SamvadaYellow,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable {
                                    onAddComment(commentText)
                                    commentText = ""
                                }
                                .testTag("community_comment_send")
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
                    }
                }
            }
        }
    }
}

@Composable
private fun CommunityCommentBubble(comment: CommunityComment) {
    Row(verticalAlignment = Alignment.Top) {
        SquircleAvatar(source = comment.avatar, size = 38.dp)
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = comment.authorName,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = Color(0xFF1F2D3A),
                modifier = Modifier.padding(bottom = 3.dp)
            )
            Row(verticalAlignment = Alignment.Bottom) {
                Surface(
                    color = SamvadaPureWhite,
                    shape = RoundedCornerShape(
                        topStart = 4.dp,
                        topEnd = 16.dp,
                        bottomStart = 16.dp,
                        bottomEnd = 16.dp
                    ),
                    modifier = Modifier.widthIn(max = 260.dp)
                ) {
                    Text(
                        text = comment.text,
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.5.sp),
                        color = SamvadaInk,
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp)
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = comment.timestamp,
                    fontSize = 10.5.sp,
                    color = Color(0xFF283A4B),
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
            if (comment.followUpText != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Surface(
                        color = SamvadaPureWhite,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.widthIn(max = 250.dp)
                    ) {
                        Text(
                            text = comment.followUpText,
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.5.sp),
                            color = SamvadaInk,
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = comment.timestamp,
                        fontSize = 10.5.sp,
                        color = Color(0xFF283A4B),
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }
            }
        }
    }
}
