package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AppScreen
import com.example.data.AvatarPresets
import com.example.data.MainTab
import com.example.data.NowSubTab
import com.example.data.UserProfile
import com.example.data.UserRepository
import com.example.ui.ProfileLoadState
import com.example.ui.SamvadaViewModel
import com.example.ui.UserSessionViewModel
import com.example.ui.auth.AuthWelcomeScreen
import com.example.ui.auth.HandleSetupScreen
import com.example.ui.auth.signOutFromGoogle
import com.example.ui.components.SamvadaBottomBar
import com.example.ui.screens.CallActiveScreen
import com.example.ui.screens.CallTranscriptScreen
import com.example.ui.screens.ChatRoomScreen
import com.example.ui.screens.ChatsListScreen
import com.example.ui.screens.CommunityDetailScreen
import com.example.ui.screens.FriendsScreen
import com.example.ui.screens.GiftsScreen
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.NowScreen
import com.example.ui.screens.ProfileDetailScreen
import com.example.ui.screens.ProfileEditorScreen
import com.example.ui.screens.QrCardOverlay
import com.example.ui.screens.QrScannerScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.UserProfilePreviewScreen
import com.example.ui.theme.SamvadaInk
import com.example.ui.theme.SamvadaMutedText
import com.example.ui.theme.SamvadaPureWhite
import com.example.ui.theme.SamvadaTheme
import com.example.ui.theme.SamvadaYellow
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SamvadaTheme {
                SamvadaRoot(
                    onUpdateSystemBars = { useDarkIcons ->
                        val transparent = Color.Transparent.toArgb()
                        enableEdgeToEdge(
                            statusBarStyle = if (useDarkIcons) {
                                SystemBarStyle.light(transparent, transparent)
                            } else {
                                SystemBarStyle.dark(transparent)
                            },
                            navigationBarStyle = if (useDarkIcons) {
                                SystemBarStyle.light(transparent, transparent)
                            } else {
                                SystemBarStyle.dark(transparent)
                            }
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun SamvadaRoot(
    onUpdateSystemBars: (Boolean) -> Unit
) {
    val auth = remember { Firebase.auth }
    var currentUser by remember { mutableStateOf<FirebaseUser?>(auth.currentUser) }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        DisposableEffect(Unit) {
            onUpdateSystemBars(true)
            onDispose {}
        }
        AuthWelcomeScreen(
            onAuthSuccess = {
                currentUser = Firebase.auth.currentUser
            }
        )
    } else {
        key(user.uid) {
            AuthenticatedSamvadaApp(
                firebaseUser = user,
                onUpdateSystemBars = onUpdateSystemBars,
                onSignedOut = { currentUser = null }
            )
        }
    }
}

@Composable
private fun AuthenticatedSamvadaApp(
    firebaseUser: FirebaseUser,
    onUpdateSystemBars: (Boolean) -> Unit,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val sessionVm: UserSessionViewModel = viewModel(
        key = firebaseUser.uid,
        factory = viewModelFactory {
            initializer {
                UserSessionViewModel(
                    uid = firebaseUser.uid,
                    repository = UserRepository(context.applicationContext)
                )
            }
        }
    )

    val profileState by sessionVm.myProfileState.collectAsStateWithLifecycle()

    when (val state = profileState) {
        ProfileLoadState.Loading -> {
            DisposableEffect(Unit) {
                onUpdateSystemBars(true)
                onDispose {}
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SamvadaPureWhite),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = SamvadaInk, strokeWidth = 3.dp)
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "संवादः सज्जीक्रियते...",
                        style = MaterialTheme.typography.titleMedium,
                        color = SamvadaMutedText
                    )
                }
            }
        }

        is ProfileLoadState.Error -> {
            DisposableEffect(Unit) {
                onUpdateSystemBars(true)
                onDispose {}
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SamvadaPureWhite)
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "परिचय-भारणं विफलम्",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = SamvadaInk
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = state.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SamvadaMutedText,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = {
                        signOutFromGoogle(credentialManager, scope, onSignedOut)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SamvadaYellow,
                        contentColor = SamvadaInk
                    ),
                    modifier = Modifier.height(50.dp)
                ) {
                    Text("पुनः प्रवेशं कुरु", fontWeight = FontWeight.Bold)
                }
            }
        }

        is ProfileLoadState.Ready -> {
            val profile = state.profile
            if (profile == null) {
                DisposableEffect(Unit) {
                    onUpdateSystemBars(true)
                    onDispose {}
                }
                HandleSetupScreen(
                    uid = firebaseUser.uid,
                    initialDisplayName = firebaseUser.displayName ?: "संवाद-मित्रम्",
                    isEditingExisting = false,
                    onCheckHandle = sessionVm::checkHandle,
                    onSubmit = sessionVm::saveProfile
                )
            } else {
                SamvadaMainShell(
                    myProfile = profile,
                    sessionVm = sessionVm,
                    onUpdateSystemBars = onUpdateSystemBars,
                    onSignOut = {
                        signOutFromGoogle(credentialManager, scope, onSignedOut)
                    }
                )
            }
        }
    }
}

@Composable
private fun SamvadaMainShell(
    myProfile: UserProfile,
    sessionVm: UserSessionViewModel,
    onUpdateSystemBars: (Boolean) -> Unit,
    onSignOut: () -> Unit,
    vm: SamvadaViewModel = viewModel()
) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val followingList by sessionVm.followingList.collectAsStateWithLifecycle()
    val followingUids by sessionVm.followingUids.collectAsStateWithLifecycle()
    val searchQuery by sessionVm.searchQuery.collectAsStateWithLifecycle()
    val searchState by sessionVm.searchState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var qrModalProfile by remember { mutableStateOf<UserProfile?>(null) }

    val isDarkBar = when (uiState.currentScreen) {
        is AppScreen.CallActive,
        AppScreen.ProfileDetail,
        AppScreen.ProfileEditor,
        AppScreen.QrScanner,
        is AppScreen.UserProfilePreview -> true
        AppScreen.MainTabs -> uiState.currentTab == MainTab.NOW && uiState.nowSubTab == NowSubTab.SHORTFORM
        else -> false
    }

    DisposableEffect(isDarkBar) {
        onUpdateSystemBars(!isDarkBar)
        onDispose {}
    }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            vm.clearSnackbar()
        }
    }

    Scaffold(
        containerColor = if (isDarkBar) Color.Black else SamvadaPureWhite,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = SamvadaInk,
                    contentColor = SamvadaPureWhite
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Crossfade(
                targetState = uiState.currentScreen,
                animationSpec = tween(220),
                label = "screen_crossfade"
            ) { screen ->
                when (screen) {
                    AppScreen.MainTabs -> {
                        val isNowShortform = uiState.currentTab == MainTab.NOW && uiState.nowSubTab == NowSubTab.SHORTFORM
                        Column(modifier = Modifier.fillMaxSize()) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .then(
                                        if (uiState.currentTab != MainTab.NOW) {
                                            Modifier.windowInsetsPadding(WindowInsets.statusBars)
                                        } else Modifier
                                    )
                            ) {
                                when (uiState.currentTab) {
                                    MainTab.FRIENDS -> FriendsScreen(
                                        uiState = uiState,
                                        myProfile = myProfile,
                                        followingList = followingList,
                                        onSelectSubTab = vm::selectFriendsSubTab,
                                        onOpenProfile = { vm.navigateTo(AppScreen.ProfileDetail) },
                                        onOpenSearch = { vm.navigateTo(AppScreen.Search) },
                                        onOpenUserPreview = { targetUid, handle ->
                                            vm.navigateTo(AppScreen.UserProfilePreview(targetUid, handle))
                                        },
                                        onToggleSort = vm::toggleFriendSort,
                                        onToggleNewsLike = vm::toggleNewsLike,
                                        onOpenGifts = { vm.selectTab(MainTab.GIFTS) },
                                        onShowMessage = vm::showToast
                                    )
                                    MainTab.CHATS -> ChatsListScreen(
                                        uiState = uiState,
                                        onSelectFilter = vm::selectChatFilter,
                                        onOpenRoom = vm::openChatRoom,
                                        onOpenSearch = { vm.navigateTo(AppScreen.Search) },
                                        onShowMessage = vm::showToast
                                    )
                                    MainTab.NOW -> NowScreen(
                                        uiState = uiState,
                                        onSelectSubTab = vm::selectNowSubTab,
                                        onToggleShortformLike = vm::toggleShortformLike,
                                        onToggleShortformBookmark = vm::toggleShortformBookmark,
                                        onToggleShortformFollow = vm::toggleShortformFollow,
                                        onToggleShortformMute = vm::toggleShortformMute,
                                        onNextShortform = vm::nextShortform,
                                        onOpenThread = { threadId -> vm.navigateTo(AppScreen.CommunityDetail(threadId)) },
                                        onOpenSearch = { vm.navigateTo(AppScreen.Search) },
                                        onShowMessage = vm::showToast
                                    )
                                    MainTab.GIFTS -> GiftsScreen(
                                        tokenBalance = uiState.tokenBalance,
                                        onSendGift = vm::sendGift
                                    )
                                    MainTab.MORE -> MoreScreen(
                                        myProfile = myProfile,
                                        onOpenProfile = { vm.navigateTo(AppScreen.ProfileDetail) },
                                        onOpenProfileEditor = { vm.navigateTo(AppScreen.ProfileEditor) },
                                        onOpenEditHandle = { vm.navigateTo(AppScreen.HandleEdit) },
                                        onOpenQrCard = { qrModalProfile = myProfile },
                                        onOpenQrScanner = { vm.navigateTo(AppScreen.QrScanner) },
                                        onSignOut = onSignOut,
                                        onShowMessage = vm::showToast
                                    )
                                }
                            }
                            SamvadaBottomBar(
                                currentTab = uiState.currentTab,
                                unreadTotal = uiState.totalUnread,
                                darkTheme = isNowShortform,
                                onSelectTab = vm::selectTab
                            )
                        }
                    }

                    AppScreen.Search -> {
                        SearchScreen(
                            myUid = myProfile.id,
                            query = searchQuery,
                            searchState = searchState,
                            followingUids = followingUids,
                            onQueryChange = sessionVm::updateSearchQuery,
                            onRetry = sessionVm::refreshSearch,
                            onOpenScanner = { vm.navigateTo(AppScreen.QrScanner) },
                            onOpenUserProfile = { user ->
                                vm.navigateTo(AppScreen.UserProfilePreview(user.id, user.handle))
                            },
                            onToggleFollow = sessionVm::toggleFollow,
                            onBack = vm::navigateBack,
                            onShowMessage = vm::showToast
                        )
                    }

                    AppScreen.QrScanner -> {
                        QrScannerScreen(
                            onScannedTarget = { target ->
                                scope.launch {
                                    val result = sessionVm.resolveQrTarget(target)
                                    result.fold(
                                        onSuccess = { resolved ->
                                            vm.navigateBack()
                                            if (resolved != null) {
                                                vm.navigateTo(AppScreen.UserProfilePreview(resolved.id, resolved.handle))
                                            } else {
                                                vm.showToast("अयं QR कोडः संवादमञ्चे न प्राप्तः।")
                                            }
                                        },
                                        onFailure = { e ->
                                            vm.navigateBack()
                                            vm.showToast(e.localizedMessage ?: "QR अन्वेषणं विफलम्।")
                                        }
                                    )
                                }
                            },
                            onOpenMyQrCard = {
                                qrModalProfile = myProfile
                            },
                            onClose = vm::navigateBack,
                            onShowMessage = vm::showToast
                        )
                    }

                    is AppScreen.UserProfilePreview -> {
                        UserProfilePreviewScreen(
                            myUid = myProfile.id,
                            targetUid = screen.targetUid,
                            fallbackHandle = screen.fallbackHandle,
                            followingUids = followingUids,
                            onLoadProfile = sessionVm::loadProfileByUid,
                            onToggleFollow = sessionVm::toggleFollow,
                            onStartChat = { user ->
                                vm.openOrCreateDirectChat(
                                    targetUid = user.id,
                                    displayName = user.displayName.ifBlank { user.handle },
                                    avatar = AvatarPresets.resolve(user.avatarPreset)
                                )
                            },
                            onOpenQrCard = { user -> qrModalProfile = user },
                            onBack = vm::navigateBack,
                            onShowMessage = vm::showToast
                        )
                    }

                    AppScreen.HandleEdit -> {
                        HandleSetupScreen(
                            uid = myProfile.id,
                            initialDisplayName = myProfile.displayName,
                            initialHandle = myProfile.handle,
                            initialMotto = myProfile.motto,
                            initialAvatarPreset = myProfile.avatarPreset,
                            isEditingExisting = true,
                            onCheckHandle = sessionVm::checkHandle,
                            onSubmit = { h, n, m, p ->
                                val res = sessionVm.saveProfile(h, n, m, p)
                                if (res.isSuccess) {
                                    vm.updateUserMotto(m)
                                    vm.showToast("परिचयः (@$h) सुरक्षितः!")
                                    vm.navigateBack()
                                }
                                res
                            },
                            onCancel = vm::navigateBack
                        )
                    }

                    is AppScreen.ChatRoom -> {
                        val room = uiState.chatRooms.find { it.id == screen.roomId }
                            ?: uiState.chatRooms.first()
                        ChatRoomScreen(
                            room = room,
                            onBack = vm::navigateBack,
                            onStartCall = { vm.startCallFromRoom(room) },
                            onSendMessage = { text, reply -> vm.sendMessage(room.id, text, reply) },
                            onReact = { msgId, emoji -> vm.reactToMessage(room.id, msgId, emoji) },
                            onEditMessage = { msgId, text -> vm.editMessage(room.id, msgId, text) },
                            onBookmarkMessage = { msgId -> vm.toggleBookmarkMessage(room.id, msgId) },
                            onDeleteMessage = { msgId -> vm.deleteMessage(room.id, msgId) },
                            onOpenShortform = {
                                vm.selectNowSubTab(NowSubTab.SHORTFORM)
                                vm.selectTab(MainTab.NOW)
                            },
                            onShowMessage = vm::showToast
                        )
                    }

                    is AppScreen.CallActive -> {
                        CallActiveScreen(
                            contactName = screen.contactName,
                            avatar = screen.avatar,
                            isRecording = uiState.callRecording,
                            isMuted = uiState.callMuted,
                            isSpeaker = uiState.callSpeaker,
                            onToggleRecording = vm::toggleCallRecording,
                            onToggleMute = vm::toggleCallMute,
                            onToggleSpeaker = vm::toggleCallSpeaker,
                            onOpenTranscript = {
                                vm.startCallTranscript(screen.roomId, screen.contactName, screen.avatar)
                            },
                            onHangUp = vm::navigateBack
                        )
                    }

                    is AppScreen.CallTranscript -> {
                        CallTranscriptScreen(
                            contactName = screen.contactName,
                            avatar = screen.avatar,
                            isPlaying = uiState.transcriptPlaying,
                            currentSeconds = uiState.transcriptSeconds,
                            onTogglePlay = vm::toggleTranscriptPlaying,
                            onSeek = vm::setTranscriptSeconds,
                            onBack = vm::navigateBack
                        )
                    }

                    is AppScreen.CommunityDetail -> {
                        val thread = uiState.communityThreads.find { it.id == screen.threadId }
                            ?: uiState.communityThreads.first()
                        CommunityDetailScreen(
                            thread = thread,
                            onBack = vm::navigateBack,
                            onJoin = { vm.joinCommunity(thread.id) },
                            onAddComment = { text -> vm.addCommunityComment(thread.id, text) }
                        )
                    }

                    AppScreen.ProfileDetail -> {
                        ProfileDetailScreen(
                            profile = myProfile,
                            placedStickers = uiState.placedStickers,
                            motto = uiState.userMotto,
                            onClose = vm::navigateBack,
                            onEditProfile = { vm.navigateTo(AppScreen.ProfileEditor) },
                            onEditHandle = { vm.navigateTo(AppScreen.HandleEdit) },
                            onOpenQrCard = { qrModalProfile = myProfile },
                            onOpenSelfChat = {
                                vm.openChatRoom("room_kavya")
                            },
                            onNewPost = { vm.showToast("नूतनलेख-सृजनम् उद्घाटितम्।") },
                            onShowMessage = vm::showToast
                        )
                    }

                    AppScreen.ProfileEditor -> {
                        ProfileEditorScreen(
                            placedStickers = uiState.placedStickers,
                            onAddSticker = vm::addSticker,
                            onMoveSticker = vm::moveSticker,
                            onScaleSticker = vm::scaleSticker,
                            onRemoveSticker = vm::removeSticker,
                            onClearStickers = vm::clearStickers,
                            onDone = vm::navigateBack
                        )
                    }
                }
            }

            // Stylized Shareable QR Card Modal Overlay
            val modalUser = qrModalProfile
            if (modalUser != null) {
                QrCardOverlay(
                    visible = true,
                    profile = modalUser,
                    onDismiss = { qrModalProfile = null },
                    onOpenScanner = if (uiState.currentScreen != AppScreen.QrScanner) {
                        { vm.navigateTo(AppScreen.QrScanner) }
                    } else null,
                    onCopied = vm::showToast
                )
            }
        }
    }
}
