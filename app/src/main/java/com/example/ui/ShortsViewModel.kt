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
            // Persist the user's custom comment
            repository.addComment(
                videoId = videoId,
                author = "You_The_Viewer",
                text = commentText.trim()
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
}
