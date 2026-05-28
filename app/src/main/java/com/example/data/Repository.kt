package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

// Unified Model representing a short vertical video
data class ShortVideo(
    val id: String,
    val title: String,
    val description: String,
    val videoUrl: String,
    val creatorName: String,
    val creatorAvatar: String,
    val musicTitle: String,
    val likesCount: Int,
    val commentsCount: Int,
    val isLiked: Boolean = false,
    val isSaved: Boolean = false,
    val isLocal: Boolean = false
)

class VideoRepository(private val videoDao: VideoDao) {

    // Pre-seeded high quality videos
    private val preSeededVideos = listOf(
        ShortVideo(
            id = "seed_forest",
            title = "Chasing morning light in deep redwood woods 🌲💫",
            description = "Spent 4 hours waiting for these light rays. Nature is the ultimate painter. What's your favourite outdoor escape?",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoyrides.mp4",
            creatorName = "forest_wanderer",
            creatorAvatar = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=100&auto=format&fit=crop",
            musicTitle = "Original Audio - Wanderer Acoustic",
            likesCount = 12431,
            commentsCount = 89
        ),
        ShortVideo(
            id = "seed_ocean",
            title = "Unwinding with the rhythm of the ocean tides 🌊💙",
            description = "Let this therapeutic sound wash away your stress. Slow, steady coastal retreat loops. Filmed on an early bird walk.",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
            creatorName = "ocean_solitude",
            creatorAvatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=100&auto=format&fit=crop",
            musicTitle = "Healing Waters (Ambient Cafe Mix)",
            likesCount = 8740,
            commentsCount = 112
        ),
        ShortVideo(
            id = "seed_skate",
            title = "First try at the new downtown skate park! Let's go! 🛹🔥",
            description = "Stoked with how clean this line came out. Respect to everyone who was out there today hyping up the sessions!",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
            creatorName = "skater_flow",
            creatorAvatar = "https://images.unsplash.com/photo-1570295999919-56ceb5ecca61?w=100&auto=format&fit=crop",
            musicTitle = "Cyber Thrash - Electro Rock Beats",
            likesCount = 23150,
            commentsCount = 642
        ),
        ShortVideo(
            id = "seed_cyberpunk",
            title = "Neon rain reflections. Tokyo midnight glow. ☔🌆",
            description = "Finding beauty in midnight showers. Running through cyber alleys under towering tech holographic screens.",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerMeltdowns.mp4",
            creatorName = "tokyo_glow",
            creatorAvatar = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=100&auto=format&fit=crop",
            musicTitle = "Retro Synthwave - Lofi Rain Chill",
            likesCount = 48938,
            commentsCount = 954
        ),
        ShortVideo(
            id = "seed_coffee",
            title = "Barista morning routine. Fresh pour over happiness ☕✨",
            description = "Nothing beats the first bloom of fresh Ethiopian single-origin beans. Smells like inspiration and quiet beginnings.",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
            creatorName = "barista_chronicles",
            creatorAvatar = "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?w=100&auto=format&fit=crop",
            musicTitle = "Cozy Morning Jazz - Lofi Coffee Beats",
            likesCount = 19800,
            commentsCount = 247
        )
    )

    // Observe unified feed streams
    val videoFeed: Flow<List<ShortVideo>> = combine(
        videoDao.getCustomVideos(),
        videoDao.getAllEngagements()
    ) { customs, engagements ->
        val engagementMap = engagements.associateBy { it.videoId }
        
        // 1. Map custom videos
        val customMapped = customs.map { entity ->
            val engage = engagementMap[entity.id]
            ShortVideo(
                id = entity.id,
                title = entity.title,
                description = entity.description,
                videoUrl = entity.videoUrl,
                creatorName = entity.creatorName,
                creatorAvatar = entity.creatorAvatar,
                musicTitle = entity.musicTitle,
                likesCount = entity.likesCount + if (engage?.isLiked == true) 1 else 0,
                commentsCount = entity.commentsCount,
                isLiked = engage?.isLiked ?: false,
                isSaved = engage?.isSaved ?: false,
                isLocal = true
            )
        }

        // 2. Map pre-seeded videos
        val seededMapped = preSeededVideos.map { video ->
            val engage = engagementMap[video.id]
            video.copy(
                isLiked = engage?.isLiked ?: false,
                isSaved = engage?.isSaved ?: false,
                likesCount = video.likesCount + if (engage?.isLiked == true) 1 else 0
            )
        }

        // Combined: display custom videos first, then the curated pre-seeded feeds
        customMapped + seededMapped
    }

    // Toggle video Like status
    suspend fun toggleLike(videoId: String) {
        val existing = videoDao.getEngagement(videoId)
        val isLikedNew = !(existing?.isLiked ?: false)
        val updated = (existing ?: EngagementEntity(videoId = videoId)).copy(isLiked = isLikedNew)
        videoDao.insertEngagement(updated)
    }

    // Toggle video Bookmark status
    suspend fun toggleSave(videoId: String) {
        val existing = videoDao.getEngagement(videoId)
        val isSavedNew = !(existing?.isSaved ?: false)
        val updated = (existing ?: EngagementEntity(videoId = videoId)).copy(isSaved = isSavedNew)
        videoDao.insertEngagement(updated)
    }

    // Insert user customized mock video
    suspend fun addCustomVideo(id: String, title: String, desc: String, url: String, creator: String) {
        val custom = CustomVideoEntity(
            id = id,
            title = title,
            description = desc,
            videoUrl = url,
            creatorName = creator,
            creatorAvatar = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=100&auto=format&fit=crop", // default pretty avatar
            musicTitle = "Original Audio - $creator",
            likesCount = 0,
            commentsCount = 0
        )
        videoDao.insertCustomVideo(custom)
    }

    // Comments observer
    fun getComments(videoId: String): Flow<List<CommentEntity>> = videoDao.getComments(videoId)

    // Insert a comment
    suspend fun addComment(videoId: String, author: String, text: String, avatarUrl: String = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=100&auto=format&fit=crop") {
        val comment = CommentEntity(
            videoId = videoId,
            author = author,
            avatarUrl = avatarUrl,
            commentText = text
        )
        videoDao.insertComment(comment)
    }

    // --- User Authentication ---
    suspend fun registerUser(
        username: String,
        fullName: String,
        avatarUrl: String,
        bio: String,
        passwordSecret: String
    ): Boolean {
        val usernameNormalized = username.trim().lowercase().replace(" ", "")
        if (usernameNormalized.isBlank() || passwordSecret.isBlank()) return false
        val existing = videoDao.getUser(usernameNormalized)
        if (existing != null) return false

        val newUser = UserEntity(
            username = usernameNormalized,
            fullName = fullName.trim().ifBlank { usernameNormalized },
            avatarUrl = avatarUrl.trim().ifBlank { "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=200&auto=format&fit=crop" },
            bio = bio.trim().ifBlank { "Hey there! I am using this amazing Reels app." },
            passwordSecret = passwordSecret
        )
        videoDao.insertUser(newUser)
        return true
    }

    suspend fun authenticateUser(username: String, passwordSecret: String): UserEntity? {
        val usernameNormalized = username.trim().lowercase().replace(" ", "")
        val user = videoDao.getUser(usernameNormalized)
        if (user != null && user.passwordSecret == passwordSecret) {
            return user
        }
        return null
    }

    suspend fun getUserProfile(username: String): UserEntity? {
        return videoDao.getUser(username.trim().lowercase())
    }
}
