package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class ShortsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ServiceLocator.getRepository(application)
    private val sharedPrefs = application.getSharedPreferences("user_session", android.content.Context.MODE_PRIVATE)

    // Current focused video ID to stream reactive comments
    private val _activeVideoId = MutableStateFlow<String?>(null)
    val activeVideoId: StateFlow<String?> = _activeVideoId.asStateFlow()

    // Observable flows for modern M3 Compose views
    val videoFeed: StateFlow<List<ShortVideo>> = repository.videoFeed
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Dynamically updates of comments when active video changes
    val activeVideoComments: StateFlow<List<CommentEntity>> = _activeVideoId
        .flatMapLatest { videoId ->
            if (videoId == null) flowOf(emptyList())
            else repository.getComments(videoId)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Current logged in user profile session
    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    // Authentication error display stream
    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    init {
        // Hydrate session if user was recently logged in
        val savedUsername = sharedPrefs.getString("logged_in_username", null)
        if (savedUsername != null) {
            viewModelScope.launch {
                val profile = repository.getUserProfile(savedUsername)
                if (profile != null) {
                    _currentUser.value = profile
                }
            }
        }
    }

    fun setActiveVideo(videoId: String) {
        _activeVideoId.value = videoId
    }

    fun toggleLike(videoId: String) {
        viewModelScope.launch {
            repository.toggleLike(videoId)
        }
    }

    fun toggleSave(videoId: String) {
        viewModelScope.launch {
            repository.toggleSave(videoId)
        }
    }

    fun postComment(videoId: String, commentText: String) {
        if (commentText.isBlank()) return
        viewModelScope.launch {
            val user = _currentUser.value
            val author = user?.fullName ?: "You_The_Viewer"
            val handleLabel = user?.let { " (@${it.username})" } ?: ""
            val avatar = user?.avatarUrl ?: "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=100&auto=format&fit=crop"

            repository.addComment(
                videoId = videoId,
                author = "$author$handleLabel",
                text = commentText.trim(),
                avatarUrl = avatar
            )
        }
    }

    fun createCustomVideo(title: String, description: String, url: String, username: String) {
        if (title.isBlank() || url.isBlank() || username.isBlank()) return
        viewModelScope.launch {
            val uniqueId = "custom_${UUID.randomUUID()}"
            repository.addCustomVideo(
                id = uniqueId,
                title = title.trim(),
                desc = description.trim(),
                url = url.trim(),
                creator = username.trim().replace(" ", "_").lowercase()
            )
        }
    }

    fun login(username: String, passwordSecret: String, onSuccess: () -> Unit = {}) {
        val trimmedUser = username.trim().lowercase().replace(" ", "")
        val trimmedPass = passwordSecret.trim()
        if (trimmedUser.isBlank() || trimmedPass.isBlank()) {
            _authError.value = "Username & password required"
            return
        }
        viewModelScope.launch {
            val user = repository.authenticateUser(trimmedUser, trimmedPass)
            if (user != null) {
                _currentUser.value = user
                _authError.value = null
                sharedPrefs.edit().putString("logged_in_username", user.username).apply()
                onSuccess()
            } else {
                _authError.value = "Incorrect password or username unknown!"
            }
        }
    }

    fun register(
        username: String,
        fullName: String,
        avatarUrl: String,
        bio: String,
        passwordSecret: String,
        onSuccess: () -> Unit = {}
    ) {
        val trimmedUser = username.trim().lowercase().replace(" ", "")
        val trimmedPass = passwordSecret.trim()
        if (trimmedUser.isBlank() || trimmedPass.isBlank()) {
            _authError.value = "Username and password are required!"
            return
        }
        viewModelScope.launch {
            val success = repository.registerUser(
                username = trimmedUser,
                fullName = fullName,
                avatarUrl = avatarUrl,
                bio = bio,
                passwordSecret = trimmedPass
            )
            if (success) {
                val user = repository.authenticateUser(trimmedUser, trimmedPass)
                if (user != null) {
                    _currentUser.value = user
                    _authError.value = null
                    sharedPrefs.edit().putString("logged_in_username", user.username).apply()
                    onSuccess()
                }
            } else {
                _authError.value = "Username '@$trimmedUser' already exists!"
            }
        }
    }

    fun logout() {
        _currentUser.value = null
        sharedPrefs.edit().remove("logged_in_username").apply()
    }

    fun clearAuthError() {
        _authError.value = null
    }
}
