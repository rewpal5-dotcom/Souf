package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FollowingEntry
import com.example.data.HandleAvailability
import com.example.data.ScannedQrTarget
import com.example.data.UserProfile
import com.example.data.UserRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ProfileLoadState {
    data object Loading : ProfileLoadState
    data class Ready(val profile: UserProfile?) : ProfileLoadState
    data class Error(val message: String) : ProfileLoadState
}

sealed interface SearchUiState {
    data object Idle : SearchUiState
    data object Loading : SearchUiState
    data class Success(val users: List<UserProfile>) : SearchUiState
    data class Error(val message: String) : SearchUiState
}

@OptIn(FlowPreview::class)
class UserSessionViewModel(
    val uid: String,
    private val repository: UserRepository
) : ViewModel() {

    val myProfileState: StateFlow<ProfileLoadState> = repository.observeMyProfile()
        .map<UserProfile?, ProfileLoadState> { ProfileLoadState.Ready(it) }
        .catch { e ->
            val fsError = generateSequence(e) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && e is CancellationException) throw e
            emit(ProfileLoadState.Error(fsError?.message ?: e.localizedMessage ?: "परिचयः न प्राप्तः।"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ProfileLoadState.Loading
        )

    val followingList: StateFlow<List<FollowingEntry>> = repository.observeFollowing()
        .catch { e ->
            val fsError = generateSequence(e) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && e is CancellationException) throw e
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val followingUids: StateFlow<Set<String>> = followingList
        .map { list -> list.mapTo(mutableSetOf()) { it.targetUid } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptySet()
        )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val searchState: StateFlow<SearchUiState> = _searchState.asStateFlow()

    init {
        viewModelScope.launch {
            _searchQuery
                .map { it.trim() }
                .distinctUntilChanged()
                .debounce(260)
                .collect { query ->
                    runSearch(query)
                }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun refreshSearch() {
        viewModelScope.launch {
            runSearch(_searchQuery.value.trim())
        }
    }

    private suspend fun runSearch(query: String) {
        _searchState.value = SearchUiState.Loading
        val result = repository.searchUsers(query)
        result.fold(
            onSuccess = { users ->
                _searchState.value = SearchUiState.Success(users)
            },
            onFailure = { err ->
                _searchState.value = SearchUiState.Error(
                    err.localizedMessage ?: "अन्वेषणं विफलम् अभवत्।"
                )
            }
        )
    }

    suspend fun checkHandle(rawHandle: String): HandleAvailability {
        return repository.checkHandleAvailability(rawHandle, uid)
    }

    suspend fun saveProfile(
        handle: String,
        displayName: String,
        motto: String,
        avatarPreset: String
    ): Result<Unit> {
        return repository.createOrUpdateProfile(handle, displayName, motto, avatarPreset)
            .map { Unit }
    }

    suspend fun loadProfileByUid(targetUid: String): Result<UserProfile?> {
        return repository.getProfileByUid(targetUid)
    }

    suspend fun resolveQrTarget(target: ScannedQrTarget): Result<UserProfile?> {
        return when (target) {
            is ScannedQrTarget.ByUid -> repository.getProfileByUid(target.uid)
            is ScannedQrTarget.ByHandle -> repository.getProfileByHandle(target.handle)
        }
    }

    suspend fun toggleFollow(target: UserProfile): Result<Boolean> {
        val currentlyFollowing = followingUids.value.contains(target.id)
        return repository.toggleFollow(target, currentlyFollowing)
    }
}
