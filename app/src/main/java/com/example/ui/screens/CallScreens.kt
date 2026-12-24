package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Forward5
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Replay5
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AvatarSource
import com.example.data.CallTranscriptLine
import com.example.data.SamvadaData
import com.example.data.formatDevanagariTime
import com.example.ui.components.SquircleAvatar
import com.example.ui.theme.CallBackdropDark
import com.example.ui.theme.CallCardDark
import com.example.ui.theme.CallControlDark
import com.example.ui.theme.CallControlDisabled
import com.example.ui.theme.GradientRingEnd
import com.example.ui.theme.GradientRingMid
import com.example.ui.theme.GradientRingStart
import com.example.ui.theme.SamvadaBadgeOrange
import com.example.ui.theme.SamvadaDivider
import com.example.ui.theme.SamvadaInk
import com.example.ui.theme.SamvadaMutedText
import com.example.ui.theme.SamvadaPureWhite
import com.example.ui.theme.SamvadaSecondaryText
import com.example.ui.theme.SamvadaSoftGray
import com.example.ui.theme.SamvadaYellow
import kotlinx.coroutines.delay

@Composable
fun CallActiveScreen(
    contactName: String,
    avatar: AvatarSource,
    isRecording: Boolean,
    isMuted: Boolean,
    isSpeaker: Boolean,
    onToggleRecording: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onOpenTranscript: () -> Unit,
    onHangUp: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onHangUp() }

    val transition = rememberInfiniteTransition(label = "call_dots")
    val dot1 by transition.animateFloat(
        initialValue = 0.3f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse), label = "d1"
    )
    val dot2 by transition.animateFloat(
        initialValue = 0.5f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(650, delayMillis = 180), RepeatMode.Reverse), label = "d2"
    )
    val dot3 by transition.animateFloat(
        initialValue = 0.7f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(650, delayMillis = 360), RepeatMode.Reverse), label = "d3"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CallBackdropDark)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        // Top right controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.End
        ) {
            IconButton(onClick = onOpenTranscript) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = stringResource(R.string.cd_settings),
                    tint = SamvadaPureWhite,
                    modifier = Modifier.size(24.dp)
                )
            }
            IconButton(onClick = onHangUp) {
                Icon(
                    imageVector = Icons.Filled.PictureInPictureAlt,
                    contentDescription = "लघुदृश्यम्",
                    tint = SamvadaPureWhite,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // Main rounded dark card container matching Screenshot 1
        Surface(
            color = CallCardDark,
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 10.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(52.dp))
                Text(
                    text = contactName,
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = SamvadaPureWhite
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isRecording) "संभाषणलेखनं प्रचलति" else "संयोगाय उद्यतम्",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFFD0D0D5)
                )
                Spacer(modifier = Modifier.height(18.dp))

                // Animated connecting dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .alpha(dot1)
                            .clip(CircleShape)
                            .background(SamvadaYellow)
                    )
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .alpha(dot2)
                            .clip(CircleShape)
                            .background(SamvadaYellow)
                    )
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .alpha(dot3)
                            .clip(CircleShape)
                            .background(SamvadaYellow)
                    )
                }

                Spacer(modifier = Modifier.height(34.dp))

                SquircleAvatar(
                    source = avatar,
                    size = 118.dp
                )

                Spacer(modifier = Modifier.height(36.dp))

                // Start Call Recording pill button
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = if (isRecording) SamvadaBadgeOrange else Color.Transparent,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isRecording) SamvadaBadgeOrange else Color(0xFF5C5C60)
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .clickable(onClick = onToggleRecording)
                        .testTag("call_record_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.RadioButtonChecked,
                            contentDescription = null,
                            tint = SamvadaPureWhite,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isRecording) "लेखनं स्थगयताम्" else "संभाषणलेखनम् आरभताम्",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp),
                            color = SamvadaPureWhite
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Tooltip card below recording button
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF28282A),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF424246))
                ) {
                    Text(
                        text = "संवादवार्ताः संवादपत्रवत् अभिलेखिताः भवन्तु,\nसारसङ्ग्रहश्च एकदा एव लभ्यते!",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 13.sp,
                            lineHeight = 19.sp
                        ),
                        color = Color(0xFFE0E0E5),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)
                    )
                }
            }
        }

        // Bottom 5 circular controls bar matching Screenshot 1
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CallRoundButton(
                icon = Icons.Filled.AutoAwesome,
                contentDesc = stringResource(R.string.cd_ai_summary),
                bgColor = CallControlDark,
                iconTint = SamvadaPureWhite,
                onClick = onOpenTranscript,
                testTag = "call_open_transcript_btn"
            )
            CallRoundButton(
                icon = if (isMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                contentDesc = stringResource(R.string.cd_mute),
                bgColor = if (isMuted) SamvadaPureWhite else CallControlDark,
                iconTint = if (isMuted) SamvadaInk else SamvadaPureWhite,
                onClick = onToggleMute,
                testTag = "call_mute_btn"
            )
            CallRoundButton(
                icon = Icons.Filled.CallEnd,
                contentDesc = stringResource(R.string.cd_hangup),
                bgColor = SamvadaBadgeOrange,
                iconTint = SamvadaPureWhite,
                size = 62.dp,
                onClick = onHangUp,
                testTag = "call_hangup_btn"
            )
            CallRoundButton(
                icon = if (isSpeaker) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                contentDesc = stringResource(R.string.cd_speaker),
                bgColor = if (isSpeaker) CallControlDark else Color(0xFF45454A),
                iconTint = SamvadaPureWhite,
                onClick = onToggleSpeaker,
                testTag = "call_speaker_btn"
            )
            CallRoundButton(
                icon = Icons.Filled.VideocamOff,
                contentDesc = stringResource(R.string.cd_video),
                bgColor = CallControlDisabled,
                iconTint = Color(0xFF5D5D62),
                onClick = {},
                testTag = "call_video_disabled_btn"
            )
        }
    }
}

@Composable
private fun CallRoundButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDesc: String,
    bgColor: Color,
    iconTint: Color,
    size: androidx.compose.ui.unit.Dp = 54.dp,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = CircleShape,
        color = bgColor,
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDesc,
                tint = iconTint,
                modifier = Modifier.size(if (size > 56.dp) 28.dp else 24.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CallTranscriptScreen(
    contactName: String,
    avatar: AvatarSource,
    isPlaying: Boolean,
    currentSeconds: Int,
    onTogglePlay: () -> Unit,
    onSeek: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    var showSummarySheet by remember { mutableStateOf(false) }

    LaunchedEffect(isPlaying, currentSeconds) {
        if (isPlaying && currentSeconds < 300) {
            delay(1000)
            onSeek(currentSeconds + 1)
        }
    }

    val activeLineId = remember(currentSeconds) {
        SamvadaData.callTranscript.lastOrNull { it.timeSeconds <= currentSeconds }?.id
            ?: SamvadaData.callTranscript.first().id
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SamvadaPureWhite)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        // Header row matching Screenshot 2
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("transcript_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = SamvadaInk,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = { showSummarySheet = true }) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = stringResource(R.string.cd_search),
                    tint = SamvadaInk,
                    modifier = Modifier.size(24.dp)
                )
            }
            IconButton(onClick = { showSummarySheet = true }) {
                Icon(
                    imageVector = Icons.Filled.MoreHoriz,
                    contentDescription = stringResource(R.string.cd_more_options),
                    tint = SamvadaInk,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // Scrollable header + transcript bubbles
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        SquircleAvatar(source = avatar, size = 84.dp)
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .align(Alignment.BottomEnd)
                                .offset(x = 2.dp, y = 2.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF3E464F))
                                .border(2.dp, SamvadaPureWhite, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.GraphicEq,
                                contentDescription = null,
                                tint = SamvadaPureWhite,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = contactName,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = SamvadaInk
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    // Radiant gradient-ring "संवादसारः" (AI Call Summary) pill button
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = SamvadaPureWhite,
                        shadowElevation = 2.dp,
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEEEEE)),
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .clickable { showSummarySheet = true }
                            .testTag("transcript_summary_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .border(
                                        width = 3.dp,
                                        brush = Brush.sweepGradient(
                                            listOf(GradientRingStart, GradientRingMid, GradientRingEnd, GradientRingStart)
                                        ),
                                        shape = CircleShape
                                    )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "संवादसारः",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                ),
                                color = SamvadaInk
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "२०२५ संवत्सरः श्रावणमासः २० दिनाङ्कः सायं ६:३०",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                        color = SamvadaMutedText
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            items(SamvadaData.callTranscript, key = { it.id }) { line ->
                TranscriptBubbleRow(
                    line = line,
                    isActive = line.id == activeLineId,
                    onClick = { onSeek(line.timeSeconds) }
                )
            }
        }

        // Bottom Audio Scrubber & Playback Controls matching Screenshot 2
        HorizontalDivider(color = SamvadaDivider)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SamvadaPureWhite)
                .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Slider(
                value = currentSeconds.toFloat(),
                onValueChange = { onSeek(it.toInt()) },
                valueRange = 0f..300f,
                colors = SliderDefaults.colors(
                    thumbColor = SamvadaInk,
                    activeTrackColor = SamvadaInk,
                    inactiveTrackColor = Color(0xFFDADADF)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("transcript_slider")
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatDevanagariTime(currentSeconds),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = SamvadaInk
                )
                Text(
                    text = formatDevanagariTime(300),
                    style = MaterialTheme.typography.labelSmall,
                    color = SamvadaSecondaryText
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(26.dp)
            ) {
                IconButton(
                    onClick = { onSeek((currentSeconds - 5).coerceAtLeast(0)) },
                    modifier = Modifier.testTag("transcript_rewind_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Replay5,
                        contentDescription = stringResource(R.string.cd_rewind),
                        tint = SamvadaInk,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = SamvadaInk,
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onTogglePlay)
                        .testTag("transcript_play_pause_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = stringResource(R.string.cd_play_pause),
                            tint = SamvadaPureWhite,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
                IconButton(
                    onClick = { onSeek((currentSeconds + 5).coerceAtMost(300)) },
                    modifier = Modifier.testTag("transcript_forward_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Forward5,
                        contentDescription = stringResource(R.string.cd_forward),
                        tint = SamvadaInk,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
        }
    }

    if (showSummarySheet) {
        ModalBottomSheet(
            onDismissRequest = { showSummarySheet = false },
            containerColor = SamvadaPureWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "संवादसारः — श्लोकरूपेण",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = SamvadaInk
                )
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    color = Color(0xFFFFF8D6),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = SamvadaData.callSummaryVerse,
                        style = MaterialTheme.typography.titleMedium.copy(lineHeight = 26.sp),
                        color = SamvadaInk,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(18.dp)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                SamvadaData.callSummaryPoints.forEach { pt ->
                    Text(
                        text = pt,
                        style = MaterialTheme.typography.bodyLarge,
                        color = SamvadaInk,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun TranscriptBubbleRow(
    line: CallTranscriptLine,
    isActive: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        horizontalArrangement = if (line.isMe) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (line.isMe) {
            Text(
                text = formatDevanagariTime(line.timeSeconds),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = SamvadaSecondaryText,
                modifier = Modifier.padding(end = 6.dp, bottom = 2.dp)
            )
        }
        Surface(
            color = when {
                line.isMe -> SamvadaYellow
                isActive -> SamvadaPureWhite
                else -> SamvadaSoftGray
            },
            shape = RoundedCornerShape(22.dp),
            border = if (isActive && !line.isMe) {
                androidx.compose.foundation.BorderStroke(1.5.dp, SamvadaInk)
            } else null
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isActive && !line.isMe) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(SamvadaInk),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GraphicEq,
                            contentDescription = null,
                            tint = SamvadaYellow,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                } else {
                    Icon(
                        imageVector = Icons.Filled.GraphicEq,
                        contentDescription = null,
                        tint = if (line.isMe) Color(0xFFD1B300) else Color(0xFFB5B5BA),
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = line.text,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                        fontSize = 15.sp
                    ),
                    color = SamvadaInk
                )
            }
        }
        if (!line.isMe) {
            Text(
                text = formatDevanagariTime(line.timeSeconds),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = SamvadaSecondaryText,
                modifier = Modifier.padding(start = 6.dp, bottom = 2.dp)
            )
        }
    }
}
