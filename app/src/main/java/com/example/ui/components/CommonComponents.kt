package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AvatarSource
import com.example.data.MainTab
import com.example.data.toDevanagari
import com.example.ui.theme.NowBottomBarDark
import com.example.ui.theme.SamvadaBadgeOrange
import com.example.ui.theme.SamvadaCardGray
import com.example.ui.theme.SamvadaDivider
import com.example.ui.theme.SamvadaInk
import com.example.ui.theme.SamvadaMutedText
import com.example.ui.theme.SamvadaPureWhite
import com.example.ui.theme.SamvadaSecondaryText

// Smooth squircle shape mirroring the KakaoTalk avatar silhouette
val SquircleShape = RoundedCornerShape(36)

@Composable
fun SquircleAvatar(
    source: AvatarSource,
    size: Dp,
    modifier: Modifier = Modifier,
    borderWidth: Dp = 0.dp,
    borderColor: Color = Color.Transparent,
    contentDescription: String = stringResource(R.string.cd_profile_avatar)
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(SquircleShape)
            .then(
                if (borderWidth > 0.dp) Modifier.border(borderWidth, borderColor, SquircleShape)
                else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        when (source) {
            is AvatarSource.Photo -> {
                Image(
                    painter = painterResource(id = source.resId),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            is AvatarSource.Monogram -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(source.bgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = source.glyph,
                        color = source.fgColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = (size.value * 0.36f).sp
                    )
                }
            }
        }
    }
}

@Composable
fun GroupAvatarCluster(
    avatars: List<AvatarSource>,
    totalSize: Dp = 52.dp,
    modifier: Modifier = Modifier
) {
    if (avatars.size <= 1) {
        SquircleAvatar(
            source = avatars.firstOrNull() ?: AvatarSource.Monogram("स", SamvadaCardGray, SamvadaInk),
            size = totalSize,
            modifier = modifier
        )
        return
    }
    val subSize = totalSize * 0.56f
    Box(modifier = modifier.size(totalSize)) {
        // Top center avatar
        SquircleAvatar(
            source = avatars[0],
            size = subSize,
            borderWidth = 1.5.dp,
            borderColor = SamvadaPureWhite,
            modifier = Modifier.align(Alignment.TopCenter)
        )
        // Bottom left avatar
        SquircleAvatar(
            source = avatars.getOrElse(1) { avatars[0] },
            size = subSize,
            borderWidth = 1.5.dp,
            borderColor = SamvadaPureWhite,
            modifier = Modifier.align(Alignment.BottomStart)
        )
        // Bottom right avatar
        SquircleAvatar(
            source = avatars.getOrElse(2) { avatars[0] },
            size = subSize,
            borderWidth = 1.5.dp,
            borderColor = SamvadaPureWhite,
            modifier = Modifier.align(Alignment.BottomEnd)
        )
    }
}

@Composable
fun OrangeBadge(
    count: Int,
    modifier: Modifier = Modifier
) {
    if (count <= 0) return
    Box(
        modifier = modifier
            .height(20.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(SamvadaBadgeOrange)
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = count.toDevanagari(),
            color = SamvadaPureWhite,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 12.sp
        )
    }
}

@Composable
fun AnnouncementBanner(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("announcement_banner"),
        color = SamvadaCardGray,
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    ),
                    color = SamvadaInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                    color = SamvadaMutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            // Trio of playful emblem circles matching the reference banner
            Row(
                horizontalArrangement = Arrangement.spacedBy((-4).dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EmblemDot("🪷", Color(0xFFD5F5E3))
                EmblemDot("📣", Color(0xFFFFF3C4))
                EmblemDot("📜", Color(0xFFFFE0E6))
            }
        }
    }
}

@Composable
private fun EmblemDot(emoji: String, bg: Color) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(1.dp, SamvadaPureWhite, RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(text = emoji, fontSize = 15.sp)
    }
}

@Composable
fun PillSubTab(
    label: String,
    selected: Boolean,
    badgeCount: Int? = null,
    onClick: () -> Unit,
    testTag: String,
    darkSurface: Boolean = false
) {
    val haptics = LocalHapticFeedback.current
    val targetBgColor = when {
        darkSurface && selected -> SamvadaPureWhite
        darkSurface && !selected -> Color(0x55222222)
        selected -> SamvadaInk
        else -> SamvadaPureWhite
    }
    val bgColor by animateColorAsState(targetValue = targetBgColor, label = "pill_bg")
    val targetContentColor = when {
        darkSurface && selected -> SamvadaInk
        darkSurface && !selected -> SamvadaPureWhite
        selected -> SamvadaPureWhite
        else -> SamvadaInk
    }
    val contentColor by animateColorAsState(targetValue = targetContentColor, label = "pill_fg")
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.03f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "pill_scale"
    )
    val borderColor = when {
        darkSurface && !selected -> Color(0x55FFFFFF)
        !selected -> MaterialTheme.colorScheme.outline
        else -> Color.Transparent
    }

    Box(
        modifier = Modifier
            .height(48.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .scale(scale)
                .clip(RoundedCornerShape(20.dp))
                .background(bgColor)
                .then(
                    if (borderColor != Color.Transparent) Modifier.border(1.dp, borderColor, RoundedCornerShape(20.dp))
                    else Modifier
                )
                .padding(horizontal = 15.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = contentColor,
                maxLines = 1
            )
            if (badgeCount != null && badgeCount > 0) {
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = badgeCount.toDevanagari(),
                    color = SamvadaBadgeOrange,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun SamvadaBottomBar(
    currentTab: MainTab,
    unreadTotal: Int,
    darkTheme: Boolean,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val barBg = if (darkTheme) NowBottomBarDark else SamvadaPureWhite
    val activeColor = if (darkTheme) SamvadaPureWhite else SamvadaInk
    val inactiveColor = if (darkTheme) Color(0xFF7D7D82) else Color(0xFFB3B3B8)
    val dividerColor = if (darkTheme) Color(0xFF232325) else SamvadaDivider

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(barBg)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        HorizontalDivider(thickness = 0.8.dp, color = dividerColor)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            BottomNavItem(
                selected = currentTab == MainTab.FRIENDS,
                icon = if (currentTab == MainTab.FRIENDS) Icons.Filled.Person else Icons.Outlined.PersonOutline,
                contentDesc = stringResource(R.string.tab_friends),
                activeColor = activeColor,
                inactiveColor = inactiveColor,
                testTag = "nav_friends",
                onClick = { onSelectTab(MainTab.FRIENDS) }
            )
            Box(contentAlignment = Alignment.Center) {
                BottomNavItem(
                    selected = currentTab == MainTab.CHATS,
                    icon = if (currentTab == MainTab.CHATS) Icons.Filled.ChatBubble else Icons.Outlined.ChatBubbleOutline,
                    contentDesc = stringResource(R.string.tab_chats),
                    activeColor = activeColor,
                    inactiveColor = inactiveColor,
                    testTag = "nav_chats",
                    onClick = { onSelectTab(MainTab.CHATS) }
                )
                if (unreadTotal > 0) {
                    OrangeBadge(
                        count = unreadTotal.coerceAtMost(99),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = (-2).dp, y = 4.dp)
                    )
                }
            }
            BottomNavItem(
                selected = currentTab == MainTab.NOW,
                icon = if (currentTab == MainTab.NOW) Icons.Filled.PlayCircle else Icons.Outlined.PlayCircleOutline,
                contentDesc = stringResource(R.string.tab_now),
                activeColor = activeColor,
                inactiveColor = inactiveColor,
                testTag = "nav_now",
                onClick = { onSelectTab(MainTab.NOW) }
            )
            BottomNavItem(
                selected = currentTab == MainTab.GIFTS,
                icon = if (currentTab == MainTab.GIFTS) Icons.Filled.ShoppingBag else Icons.Outlined.ShoppingBag,
                contentDesc = stringResource(R.string.tab_gifts),
                activeColor = activeColor,
                inactiveColor = inactiveColor,
                testTag = "nav_gifts",
                onClick = { onSelectTab(MainTab.GIFTS) }
            )
            BottomNavItem(
                selected = currentTab == MainTab.MORE,
                icon = Icons.Filled.MoreHoriz,
                contentDesc = stringResource(R.string.tab_more),
                activeColor = activeColor,
                inactiveColor = inactiveColor,
                testTag = "nav_more",
                onClick = { onSelectTab(MainTab.MORE) }
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDesc: String,
    activeColor: Color,
    inactiveColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.12f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "nav_icon_scale"
    )
    Box(
        modifier = Modifier
            .size(width = 64.dp, height = 56.dp)
            .clickable(onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            })
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDesc,
            tint = if (selected) activeColor else inactiveColor,
            modifier = Modifier
                .size(27.dp)
                .scale(iconScale)
        )
    }
}

@Composable
fun SectionHeaderRow(
    title: String,
    trailing: @Composable (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            ),
            color = SamvadaSecondaryText
        )
        trailing?.invoke()
    }
}
