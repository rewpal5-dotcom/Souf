package com.example.data

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color

fun Int.toDevanagari(): String {
    val digits = charArrayOf('०', '१', '२', '३', '४', '५', '६', '७', '८', '९')
    return this.toString().map { ch ->
        if (ch in '0'..'9') digits[ch - '0'] else ch
    }.joinToString("")
}

fun formatDevanagariTime(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    val mm = m.toString().padStart(2, '0').map { if (it in '0'..'9') "०१२३४५६७८९"[it - '0'] else it }.joinToString("")
    val ss = s.toString().padStart(2, '0').map { if (it in '0'..'9') "०१२३४५६७८९"[it - '0'] else it }.joinToString("")
    return "$mm:$ss"
}

sealed interface AvatarSource {
    data class Photo(@param:DrawableRes val resId: Int) : AvatarSource
    data class Monogram(val glyph: String, val bgColor: Color, val fgColor: Color) : AvatarSource
}

enum class MainTab { FRIENDS, CHATS, NOW, GIFTS, MORE }

enum class FriendsSubTab { FRIENDS, NEWS }

enum class NowSubTab { SHORTFORM, OPEN_CHAT }

enum class ChatFilter { ALL, UNREAD, FRIENDS, WORK }

enum class StickerCategory(val label: String) {
    TREND("प्रचलितम्"),
    SEASONAL("ऋतुः"),
    ANIMALS("जीवाः"),
    LOVE("प्रेम"),
    DECO("अलङ्कारः"),
    ACTIVITY("क्रिया")
}

sealed interface AppScreen {
    data object MainTabs : AppScreen
    data class ChatRoom(val roomId: String) : AppScreen
    data class CallActive(val roomId: String, val contactName: String, val avatar: AvatarSource) : AppScreen
    data class CallTranscript(val roomId: String, val contactName: String, val avatar: AvatarSource) : AppScreen
    data class CommunityDetail(val threadId: String) : AppScreen
    data object ProfileDetail : AppScreen
    data object ProfileEditor : AppScreen
    data object Search : AppScreen
    data object QrScanner : AppScreen
    data class UserProfilePreview(val targetUid: String, val fallbackHandle: String? = null) : AppScreen
    data object HandleEdit : AppScreen
}

data class FriendContact(
    val id: String,
    val name: String,
    val statusShloka: String,
    val avatar: AvatarSource,
    val hasUpdate: Boolean = false,
    val isBirthday: Boolean = false,
    val isAd: Boolean = false
)

data class NewsPost(
    val id: String,
    val authorName: String,
    val authorAvatar: AvatarSource,
    val timeAgo: String,
    val updateLabel: String,
    @param:DrawableRes val imageRes: Int,
    val caption: String,
    val likeCount: Int,
    val isLiked: Boolean = false
)

data class ChatMessage(
    val id: String,
    val senderName: String,
    val senderAvatar: AvatarSource?,
    val isMe: Boolean,
    val text: String,
    val timestamp: String,
    val isEdited: Boolean = false,
    val isBookmarked: Boolean = false,
    val reaction: String? = null,
    @param:DrawableRes val sharedVideoThumbRes: Int? = null,
    val sharedCreator: String? = null,
    val sharedTitle: String? = null,
    val replyToText: String? = null
)

data class ChatRoomItem(
    val id: String,
    val title: String,
    val memberCount: Int? = null,
    val preview: String,
    val timeLabel: String,
    val unreadCount: Int = 0,
    val isMuted: Boolean = false,
    val isOpenChat: Boolean = false,
    val isWork: Boolean = false,
    val avatars: List<AvatarSource>,
    val messages: List<ChatMessage>
)

data class CallTranscriptLine(
    val id: String,
    val isMe: Boolean,
    val text: String,
    val timeSeconds: Int
)

data class CommunityComment(
    val id: String,
    val authorName: String,
    val avatar: AvatarSource,
    val text: String,
    val timestamp: String,
    val followUpText: String? = null
)

data class CommunityThread(
    val id: String,
    val roomTitle: String,
    val authorName: String,
    val authorAvatar: AvatarSource,
    val timeAgo: String,
    val dateLabel: String,
    val categoryTag: String,
    val isTravelTag: Boolean,
    val postText: String?,
    @param:DrawableRes val imageRes: Int?,
    val reactionEmojis: List<String>,
    val reactionCount: Int,
    val commentCount: Int,
    val replyPreviewAuthor: String,
    val replyPreviewAvatar: AvatarSource,
    val replyPreviewText: String,
    val comments: List<CommunityComment>,
    val isJoined: Boolean = false
)

data class StickerGlyph(
    val id: String,
    val symbol: String,
    val label: String,
    val bgTint: Color,
    val accentTint: Color,
    val category: StickerCategory
)

data class PlacedSticker(
    val id: String,
    val glyph: StickerGlyph,
    val offsetX: Float,
    val offsetY: Float,
    val scale: Float = 1f
)

data class ShortformVideo(
    val id: String,
    val creatorName: String,
    val creatorAvatar: AvatarSource,
    val caption: String,
    val viewsLabel: String,
    val likesLabel: String,
    val isLiked: Boolean = false,
    val commentCount: Int,
    val shareCount: Int,
    val bookmarkCount: Int,
    val isBookmarked: Boolean = false,
    val isFollowing: Boolean = false,
    @param:DrawableRes val imageRes: Int
)

data class GiftItem(
    val id: String,
    val title: String,
    val sanskritVerse: String,
    val priceTokens: Int,
    val emoji: String,
    val bgTint: Color
)
