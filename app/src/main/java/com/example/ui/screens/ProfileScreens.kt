package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.SentimentSatisfied
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import com.example.data.AvatarPresets
import com.example.data.PlacedSticker
import com.example.data.SamvadaData
import com.example.data.StickerCategory
import com.example.data.StickerGlyph
import com.example.data.UserProfile
import com.example.data.toDevanagari
import com.example.ui.components.SquircleAvatar
import com.example.ui.theme.EditorDrawerDark
import com.example.ui.theme.EditorToolbarDark
import com.example.ui.theme.SamvadaPureWhite
import com.example.ui.theme.SamvadaYellow
import kotlin.math.roundToInt

@Composable
fun ProfileDetailScreen(
    profile: UserProfile,
    placedStickers: List<PlacedSticker>,
    motto: String,
    onClose: () -> Unit,
    onEditProfile: () -> Unit,
    onEditHandle: () -> Unit,
    onOpenQrCard: () -> Unit,
    onOpenSelfChat: () -> Unit,
    onNewPost: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onClose() }
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF4F6B85))
    ) {
        // Upper sky hero area matching Screenshot 10
        Box(
            modifier = Modifier
                .weight(1.35f)
                .fillMaxWidth()
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_sky_clouds),
                contentDescription = "आकाशपृष्ठभूमिः",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0x33000000), Color.Transparent, Color(0x55000000))
                        )
                    )
            )

            // Placed decorative stickers
            placedStickers.forEach { sticker ->
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset { IntOffset(sticker.offsetX.roundToInt(), sticker.offsetY.roundToInt()) }
                ) {
                    Text(
                        text = sticker.glyph.symbol,
                        fontSize = (54 * sticker.scale).sp
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                // Top bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0x44000000),
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onClose)
                            .testTag("profile_close_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = stringResource(R.string.cd_close),
                                tint = SamvadaPureWhite,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color(0x44000000),
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .clickable(onClick = onEditProfile)
                            .testTag("profile_edit_btn")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            Text(
                                text = "रूपरेखासंपादनम्",
                                color = SamvadaPureWhite,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = CircleShape,
                        color = Color(0x55000000),
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onOpenQrCard()
                            }
                            .testTag("profile_qr_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.QrCode2,
                                contentDescription = "मम QR संकेतचिह्नम्",
                                tint = SamvadaYellow,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = CircleShape,
                        color = Color(0x44000000),
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onEditHandle)
                            .testTag("profile_edit_handle_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.MoreHoriz,
                                contentDescription = "परिचय-संशोधनम्",
                                tint = SamvadaPureWhite
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Heart counter pill matching Screenshot 10
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = null,
                            tint = SamvadaPureWhite,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "+${profile.heartCount.toInt().coerceAtLeast(1).toDevanagari()}",
                            color = SamvadaPureWhite,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "सखी",
                        color = Color(0xEEFFFFFF),
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                // Squircle avatar with cute hearts above
                Text(text = "♡ ♡ ♡", color = SamvadaPureWhite, fontSize = 18.sp, modifier = Modifier.padding(start = 8.dp))
                Spacer(modifier = Modifier.height(2.dp))
                SquircleAvatar(
                    source = AvatarPresets.resolve(profile.avatarPreset),
                    size = 76.dp,
                    borderWidth = 2.dp,
                    borderColor = SamvadaPureWhite
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = profile.displayName.ifBlank { SamvadaData.meName },
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = SamvadaPureWhite
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "@${profile.handle}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = SamvadaYellow
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0x44000000),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("Samvada UID", profile.id))
                                onShowMessage("UID अनुलिखितः!")
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "UID: ${profile.id.take(8)}…",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = SamvadaPureWhite
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Filled.ContentCopy, "UID अनुलिख", tint = SamvadaYellow, modifier = Modifier.size(12.dp))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = profile.motto.ifBlank { motto },
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xEEFFFFFF)
                )
                Spacer(modifier = Modifier.height(14.dp))

                // Translucent outlined dual-action bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0x28FFFFFF))
                        .border(1.dp, Color(0x88FFFFFF), RoundedCornerShape(10.dp)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clickable(onClick = onOpenSelfChat)
                            .testTag("profile_self_chat_btn"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ChatBubbleOutline,
                            contentDescription = null,
                            tint = SamvadaPureWhite,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "मत्संलापः",
                            color = SamvadaPureWhite,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(26.dp)
                            .background(Color(0x88FFFFFF))
                    )
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clickable(onClick = onNewPost)
                            .testTag("profile_new_post_btn"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddBox,
                            contentDescription = null,
                            tint = SamvadaPureWhite,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "नूतनलेखः",
                            color = SamvadaPureWhite,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        // Bottom 3-column edge-to-edge photo grid matching Screenshot 10
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier
                .weight(0.75f)
                .fillMaxWidth()
                .background(SamvadaPureWhite),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            items(SamvadaData.profileGridImages.withIndex().toList(), key = { it.index }) { indexed ->
                val (resId, isPinned) = indexed.value
                Box(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .clickable(onClick = onNewPost)
                ) {
                    Image(
                        painter = painterResource(id = resId),
                        contentDescription = stringResource(R.string.cd_post_image),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (isPinned) {
                        Icon(
                            imageVector = Icons.Filled.PushPin,
                            contentDescription = "स्थिरितम्",
                            tint = SamvadaPureWhite,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                                .size(18.dp)
                        )
                    } else if (indexed.index == 2) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(Color(0xAA000000)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                tint = SamvadaPureWhite,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileEditorScreen(
    placedStickers: List<PlacedSticker>,
    onAddSticker: (StickerGlyph) -> Unit,
    onMoveSticker: (String, Float, Float) -> Unit,
    onScaleSticker: (String, Float) -> Unit,
    onRemoveSticker: (String) -> Unit,
    onClearStickers: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onDone() }

    var selectedCategory by remember { mutableStateOf(StickerCategory.TREND) }
    var selectedStickerId by remember(placedStickers.size) { mutableStateOf(placedStickers.lastOrNull()?.id) }
    var showStickersMode by remember { mutableStateOf(true) }

    val catalogForTab = remember(selectedCategory) {
        if (selectedCategory == StickerCategory.TREND) SamvadaData.stickersCatalog
        else SamvadaData.stickersCatalog.filter { it.category == selectedCategory }.ifEmpty { SamvadaData.stickersCatalog }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF4F6B85))
    ) {
        // Upper editable sky canvas matching Screenshot 9
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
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
                    .background(Color(0x28000000))
            )

            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onDone,
                    modifier = Modifier.testTag("editor_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = SamvadaPureWhite
                    )
                }
                Text(
                    text = "रूपरेखासंपादनम्",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    ),
                    color = SamvadaPureWhite,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onClearStickers,
                    modifier = Modifier.testTag("editor_clear_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete),
                        tint = Color(0xCCFFFFFF)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .height(48.dp)
                        .clickable(onClick = onDone)
                        .padding(horizontal = 12.dp)
                        .testTag("editor_done_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "पूर्णम्",
                            color = SamvadaPureWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }

            // Heart counter overlay
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 24.dp, top = 110.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "❤️ +${SamvadaData.meHeartCount.toDevanagari()}",
                    color = SamvadaPureWhite,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                Text("सखी", color = SamvadaPureWhite, fontSize = 13.sp)
            }

            // Draggable & selectable stickers with crisp white bounding frame!
            placedStickers.forEach { sticker ->
                val isSelected = sticker.id == selectedStickerId
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset { IntOffset(sticker.offsetX.roundToInt(), sticker.offsetY.roundToInt()) }
                        .pointerInput(sticker.id) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                selectedStickerId = sticker.id
                                onMoveSticker(sticker.id, dragAmount.x, dragAmount.y)
                            }
                        }
                        .clickable { selectedStickerId = sticker.id }
                ) {
                    Box(
                        modifier = Modifier
                            .then(
                                if (isSelected) Modifier.border(1.5.dp, SamvadaPureWhite, RoundedCornerShape(4.dp))
                                else Modifier
                            )
                            .padding(18.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = sticker.glyph.symbol,
                            fontSize = (56 * sticker.scale).sp
                        )
                    }
                    if (isSelected) {
                        // Top-right close handle
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF222224),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 12.dp, y = (-12).dp)
                                .size(28.dp)
                                .clickable { onRemoveSticker(sticker.id) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = stringResource(R.string.cd_delete),
                                    tint = SamvadaPureWhite,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        // Bottom-right resize handle
                        Surface(
                            shape = CircleShape,
                            color = SamvadaPureWhite,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .offset(x = 12.dp, y = 12.dp)
                                .size(28.dp)
                                .clickable {
                                    val nextFactor = if (sticker.scale > 1.45f) 0.72f else 1.22f
                                    onScaleSticker(sticker.id, nextFactor)
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.OpenInFull,
                                    contentDescription = "परिमाणम्",
                                    tint = Color(0xFF222224),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Dark translucent bottom sticker drawer matching Screenshot 9
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                .background(EditorDrawerDark)
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            // Grab handle
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color(0xFF9999A0))
                )
            }

            // Category Tabs
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                items(StickerCategory.entries) { cat ->
                    val selected = cat == selectedCategory
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { selectedCategory = cat }
                            .padding(vertical = 8.dp)
                    ) {
                        Text(
                            text = cat.label,
                            color = if (selected) SamvadaPureWhite else Color(0xFFAAAAAF),
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 14.5.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .width(44.dp)
                                .height(2.dp)
                                .background(if (selected) SamvadaPureWhite else Color.Transparent)
                        )
                    }
                }
            }

            HorizontalDivider(color = Color(0xFF3E3E42))

            // 4-column sticker grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(catalogForTab, key = { it.id }) { glyph ->
                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(glyph.bgTint.copy(alpha = 0.16f))
                            .clickable { onAddSticker(glyph) }
                            .testTag("sticker_${glyph.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = glyph.symbol, fontSize = 36.sp)
                            Text(
                                text = glyph.label,
                                color = Color(0xFFDDDDDF),
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }

            // Mode switch pills: Stickers | Background FX
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (showStickersMode) Color(0xFF454549) else Color.Transparent,
                    modifier = Modifier.clickable { showStickersMode = true }
                ) {
                    Text(
                        text = "मुद्रिकाः",
                        color = if (showStickersMode) SamvadaPureWhite else Color(0xFFAAAAAF),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (!showStickersMode) Color(0xFF454549) else Color.Transparent,
                    modifier = Modifier.clickable { showStickersMode = false }
                ) {
                    Text(
                        text = "पृष्ठभूमिप्रभावः",
                        color = if (!showStickersMode) SamvadaPureWhite else Color(0xFFAAAAAF),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                    )
                }
            }

            // Bottom icon toolbar matching Screenshot 9
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(EditorToolbarDark)
                    .padding(vertical = 8.dp, horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                EditorToolIcon(Icons.Filled.CameraAlt, false, "छायाचित्रम्")
                EditorToolIcon(Icons.Filled.Star, true, "मुद्रिका")
                EditorToolIcon(Icons.Filled.TouchApp, false, "स्पर्शः")
                EditorToolIcon(Icons.Filled.TextFields, false, "अक्षरम्")
                EditorToolIcon(Icons.Filled.CalendarToday, false, "दिनम्")
                EditorToolIcon(Icons.Filled.MusicNote, false, "संगीतम्")
                EditorToolIcon(Icons.Filled.SentimentSatisfied, false, "भावः")
            }
        }
    }
}

@Composable
private fun EditorToolIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    active: Boolean,
    desc: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = icon,
            contentDescription = desc,
            tint = if (active) SamvadaYellow else Color(0xFFA0A0A5),
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .width(22.dp)
                .height(2.dp)
                .background(if (active) SamvadaYellow else Color.Transparent)
        )
    }
}
