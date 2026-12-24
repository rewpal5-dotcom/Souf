package com.example.ui

import androidx.lifecycle.ViewModel
import com.example.data.AppScreen
import com.example.data.AvatarSource
import com.example.data.ChatFilter
import com.example.data.ChatMessage
import com.example.data.ChatRoomItem
import com.example.data.CommunityComment
import com.example.data.CommunityThread
import com.example.data.FriendsSubTab
import com.example.data.MainTab
import com.example.data.NewsPost
import com.example.data.NowSubTab
import com.example.data.PlacedSticker
import com.example.data.SamvadaData
import com.example.data.ShortformVideo
import com.example.data.StickerGlyph
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

data class SamvadaUiState(
    val currentTab: MainTab = MainTab.CHATS,
    val friendsSubTab: FriendsSubTab = FriendsSubTab.FRIENDS,
    val nowSubTab: NowSubTab = NowSubTab.OPEN_CHAT,
    val chatFilter: ChatFilter = ChatFilter.UNREAD,
    val backStack: List<AppScreen> = listOf(AppScreen.MainTabs),
    val chatRooms: List<ChatRoomItem> = SamvadaData.initialChatRooms,
    val newsPosts: List<NewsPost> = SamvadaData.newsPosts,
    val shortformVideos: List<ShortformVideo> = SamvadaData.initialShortform,
    val activeShortformIndex: Int = 0,
    val shortformMuted: Boolean = false,
    val communityThreads: List<CommunityThread> = SamvadaData.initialCommunityThreads,
    val placedStickers: List<PlacedSticker> = SamvadaData.defaultPlacedStickers,
    val userMotto: String = SamvadaData.meMotto,
    val friendSortAlpha: Boolean = true,
    val snackbarMessage: String? = null,
    val callRecording: Boolean = false,
    val callMuted: Boolean = false,
    val callSpeaker: Boolean = true,
    val transcriptPlaying: Boolean = true,
    val transcriptSeconds: Int = 5,
    val tokenBalance: Int = 1080
) {
    val currentScreen: AppScreen get() = backStack.lastOrNull() ?: AppScreen.MainTabs
    val totalUnread: Int get() = chatRooms.sumOf { it.unreadCount }
}

class SamvadaViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(SamvadaUiState())
    val uiState: StateFlow<SamvadaUiState> = _uiState.asStateFlow()

    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(currentTab = tab, backStack = listOf(AppScreen.MainTabs)) }
    }

    fun selectFriendsSubTab(subTab: FriendsSubTab) {
        _uiState.update { it.copy(friendsSubTab = subTab) }
    }

    fun selectNowSubTab(subTab: NowSubTab) {
        _uiState.update { it.copy(nowSubTab = subTab) }
    }

    fun selectChatFilter(filter: ChatFilter) {
        _uiState.update { it.copy(chatFilter = filter) }
    }

    fun toggleFriendSort() {
        _uiState.update { it.copy(friendSortAlpha = !it.friendSortAlpha) }
    }

    fun navigateTo(screen: AppScreen) {
        _uiState.update { it.copy(backStack = it.backStack + screen) }
    }

    fun navigateBack() {
        _uiState.update {
            if (it.backStack.size > 1) it.copy(backStack = it.backStack.dropLast(1)) else it
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
    }

    fun openChatRoom(roomId: String) {
        _uiState.update { state ->
            val updated = state.chatRooms.map { room ->
                if (room.id == roomId) room.copy(unreadCount = 0) else room
            }
            state.copy(
                chatRooms = updated,
                backStack = state.backStack + AppScreen.ChatRoom(roomId)
            )
        }
    }

    fun openOrCreateDirectChat(targetUid: String, displayName: String, avatar: AvatarSource) {
        val roomId = "dm_$targetUid"
        _uiState.update { state ->
            val existing = state.chatRooms.any { it.id == roomId }
            val updatedRooms = if (existing) {
                state.chatRooms.map { if (it.id == roomId) it.copy(unreadCount = 0) else it }
            } else {
                val newRoom = ChatRoomItem(
                    id = roomId,
                    title = displayName,
                    memberCount = null,
                    preview = "नूतनः संलापः आरब्धः। नमस्कारः!",
                    timeLabel = "अधुना",
                    unreadCount = 0,
                    isMuted = false,
                    isOpenChat = false,
                    isWork = false,
                    avatars = listOf(avatar),
                    messages = listOf(
                        ChatMessage(
                            id = "msg_welcome_$targetUid",
                            senderName = displayName,
                            senderAvatar = avatar,
                            isMe = false,
                            text = "नमो नमः! संवाद-मञ्चे स्वागतम्।",
                            timestamp = "अधुना"
                        )
                    )
                )
                listOf(newRoom) + state.chatRooms
            }
            state.copy(
                chatRooms = updatedRooms,
                backStack = state.backStack + AppScreen.ChatRoom(roomId)
            )
        }
    }

    fun updateUserMotto(motto: String) {
        _uiState.update { it.copy(userMotto = motto.ifBlank { SamvadaData.meMotto }) }
    }

    fun sendMessage(roomId: String, text: String, replyToText: String? = null) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val newMsg = ChatMessage(
            id = "msg_${UUID.randomUUID()}",
            senderName = SamvadaData.meName,
            senderAvatar = null,
            isMe = true,
            text = trimmed,
            timestamp = "अधुना",
            replyToText = replyToText
        )
        _uiState.update { state ->
            val rooms = state.chatRooms.map { room ->
                if (room.id == roomId) {
                    room.copy(
                        messages = room.messages + newMsg,
                        preview = trimmed,
                        timeLabel = "अधुना"
                    )
                } else room
            }
            state.copy(chatRooms = rooms)
        }
    }

    fun reactToMessage(roomId: String, messageId: String, emoji: String) {
        _uiState.update { state ->
            val rooms = state.chatRooms.map { room ->
                if (room.id == roomId) {
                    room.copy(
                        messages = room.messages.map { msg ->
                            if (msg.id == messageId) {
                                msg.copy(reaction = if (msg.reaction == emoji) null else emoji)
                            } else msg
                        }
                    )
                } else room
            }
            state.copy(chatRooms = rooms)
        }
    }

    fun editMessage(roomId: String, messageId: String, newText: String) {
        val trimmed = newText.trim()
        if (trimmed.isEmpty()) return
        _uiState.update { state ->
            val rooms = state.chatRooms.map { room ->
                if (room.id == roomId) {
                    room.copy(
                        messages = room.messages.map { msg ->
                            if (msg.id == messageId) msg.copy(text = trimmed, isEdited = true) else msg
                        }
                    )
                } else room
            }
            state.copy(chatRooms = rooms, snackbarMessage = "सन्देशः संशोधितः।")
        }
    }

    fun toggleBookmarkMessage(roomId: String, messageId: String) {
        _uiState.update { state ->
            val rooms = state.chatRooms.map { room ->
                if (room.id == roomId) {
                    room.copy(
                        messages = room.messages.map { msg ->
                            if (msg.id == messageId) msg.copy(isBookmarked = !msg.isBookmarked) else msg
                        }
                    )
                } else room
            }
            state.copy(chatRooms = rooms, snackbarMessage = "चिह्नं स्थापितम्।")
        }
    }

    fun deleteMessage(roomId: String, messageId: String) {
        _uiState.update { state ->
            val rooms = state.chatRooms.map { room ->
                if (room.id == roomId) {
                    val remaining = room.messages.filterNot { it.id == messageId }
                    room.copy(
                        messages = remaining,
                        preview = remaining.lastOrNull()?.text?.ifEmpty { "चित्रसन्देशः" } ?: "संलापः रिक्तः"
                    )
                } else room
            }
            state.copy(chatRooms = rooms, snackbarMessage = "सन्देशः विलोपितः।")
        }
    }

    fun toggleNewsLike(postId: String) {
        _uiState.update { state ->
            val posts = state.newsPosts.map { post ->
                if (post.id == postId) {
                    val liked = !post.isLiked
                    post.copy(isLiked = liked, likeCount = if (liked) post.likeCount + 1 else post.likeCount - 1)
                } else post
            }
            state.copy(newsPosts = posts)
        }
    }

    fun toggleShortformLike(videoId: String) {
        _uiState.update { state ->
            state.copy(
                shortformVideos = state.shortformVideos.map { v ->
                    if (v.id == videoId) v.copy(isLiked = !v.isLiked) else v
                }
            )
        }
    }

    fun toggleShortformBookmark(videoId: String) {
        _uiState.update { state ->
            state.copy(
                shortformVideos = state.shortformVideos.map { v ->
                    if (v.id == videoId) {
                        val b = !v.isBookmarked
                        v.copy(isBookmarked = b, bookmarkCount = if (b) v.bookmarkCount + 1 else v.bookmarkCount - 1)
                    } else v
                }
            )
        }
    }

    fun toggleShortformFollow(videoId: String) {
        _uiState.update { state ->
            state.copy(
                shortformVideos = state.shortformVideos.map { v ->
                    if (v.id == videoId) v.copy(isFollowing = !v.isFollowing) else v
                },
                snackbarMessage = "मित्रताप्रार्थना प्रेषिता।"
            )
        }
    }

    fun toggleShortformMute() {
        _uiState.update { it.copy(shortformMuted = !it.shortformMuted) }
    }

    fun nextShortform() {
        _uiState.update { state ->
            val next = (state.activeShortformIndex + 1) % state.shortformVideos.size
            state.copy(activeShortformIndex = next)
        }
    }

    fun joinCommunity(threadId: String) {
        _uiState.update { state ->
            state.copy(
                communityThreads = state.communityThreads.map { th ->
                    if (th.id == threadId) th.copy(isJoined = true) else th
                },
                snackbarMessage = "सभायां प्रवेशः सम्पन्नः।"
            )
        }
    }

    fun addCommunityComment(threadId: String, text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val newComment = CommunityComment(
            id = "cc_${UUID.randomUUID()}",
            authorName = SamvadaData.meName,
            avatar = SamvadaData.meAvatar,
            text = trimmed,
            timestamp = "अधुना"
        )
        _uiState.update { state ->
            state.copy(
                communityThreads = state.communityThreads.map { th ->
                    if (th.id == threadId) {
                        th.copy(comments = th.comments + newComment, commentCount = th.commentCount + 1)
                    } else th
                }
            )
        }
    }

    fun toggleCallRecording() {
        _uiState.update { state ->
            val next = !state.callRecording
            state.copy(
                callRecording = next,
                snackbarMessage = if (next) "संभाषणलेखनम् आरब्धम्।" else "संभाषणलेखनं स्थगितम्।"
            )
        }
    }

    fun toggleCallMute() {
        _uiState.update { it.copy(callMuted = !it.callMuted) }
    }

    fun toggleCallSpeaker() {
        _uiState.update { it.copy(callSpeaker = !it.callSpeaker) }
    }

    fun toggleTranscriptPlaying() {
        _uiState.update { it.copy(transcriptPlaying = !it.transcriptPlaying) }
    }

    fun setTranscriptSeconds(seconds: Int) {
        _uiState.update { it.copy(transcriptSeconds = seconds.coerceIn(0, 300)) }
    }

    fun addSticker(glyph: StickerGlyph) {
        val newSticker = PlacedSticker(
            id = "ps_${UUID.randomUUID()}",
            glyph = glyph,
            offsetX = 0f,
            offsetY = -80f,
            scale = 1.1f
        )
        _uiState.update { it.copy(placedStickers = it.placedStickers + newSticker) }
    }

    fun moveSticker(id: String, dx: Float, dy: Float) {
        _uiState.update { state ->
            state.copy(
                placedStickers = state.placedStickers.map { s ->
                    if (s.id == id) s.copy(offsetX = s.offsetX + dx, offsetY = s.offsetY + dy) else s
                }
            )
        }
    }

    fun scaleSticker(id: String, factor: Float) {
        _uiState.update { state ->
            state.copy(
                placedStickers = state.placedStickers.map { s ->
                    if (s.id == id) s.copy(scale = (s.scale * factor).coerceIn(0.6f, 2.2f)) else s
                }
            )
        }
    }

    fun removeSticker(id: String) {
        _uiState.update { state ->
            state.copy(placedStickers = state.placedStickers.filterNot { it.id == id })
        }
    }

    fun clearStickers() {
        _uiState.update { it.copy(placedStickers = emptyList()) }
    }

    fun sendGift(cost: Int, title: String) {
        _uiState.update { state ->
            if (state.tokenBalance >= cost) {
                state.copy(
                    tokenBalance = state.tokenBalance - cost,
                    snackbarMessage = "‘$title’ उपहारः सस्नेहं प्रेषितः!"
                )
            } else {
                state.copy(snackbarMessage = "पर्याप्ताः मुद्राः न सन्ति।")
            }
        }
    }

    fun startCallFromRoom(room: ChatRoomItem) {
        val avatar = room.avatars.firstOrNull() ?: SamvadaData.meAvatar
        navigateTo(AppScreen.CallActive(room.id, room.title, avatar))
    }

    fun startCallTranscript(roomId: String, contactName: String, avatar: AvatarSource) {
        _uiState.update { state ->
            val trimmedStack = state.backStack.dropLast(1)
            state.copy(
                transcriptPlaying = true,
                transcriptSeconds = 5,
                backStack = trimmedStack + AppScreen.CallTranscript(roomId, contactName, avatar)
            )
        }
    }
}
