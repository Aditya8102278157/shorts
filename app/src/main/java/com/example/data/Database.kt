package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// Table for customized user-created/uploaded videos
@Entity(tableName = "custom_videos")
data class CustomVideoEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val videoUrl: String,
    val creatorName: String,
    val creatorAvatar: String,
    val musicTitle: String,
    val likesCount: Int,
    val commentsCount: Int,
    val timestamp: Long = System.currentTimeMillis()
)

// Table for storing like and bookmark states for all videos (pre-seeded + custom)
@Entity(tableName = "video_engagement")
data class EngagementEntity(
    @PrimaryKey val videoId: String,
    val isLiked: Boolean = false,
    val isSaved: Boolean = false
)

// Table for written comments
@Entity(tableName = "video_comments")
data class CommentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val videoId: String,
    val author: String,
    val avatarUrl: String,
    val commentText: String,
    val timestamp: Long = System.currentTimeMillis()
)

// Table for user accounts
@Entity(tableName = "app_users")
data class UserEntity(
    @PrimaryKey val username: String,
    val fullName: String,
    val avatarUrl: String,
    val bio: String,
    val passwordSecret: String
)

@Dao
interface VideoDao {
    // Custom videos
    @Query("SELECT * FROM custom_videos ORDER BY timestamp DESC")
    fun getCustomVideos(): Flow<List<CustomVideoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomVideo(video: CustomVideoEntity)

    @Query("DELETE FROM custom_videos WHERE id = :id")
    suspend fun deleteCustomVideo(id: String)

    // Engagement
    @Query("SELECT * FROM video_engagement WHERE videoId = :videoId")
    suspend fun getEngagement(videoId: String): EngagementEntity?

    @Query("SELECT * FROM video_engagement")
    fun getAllEngagements(): Flow<List<EngagementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEngagement(engagement: EngagementEntity)

    // Comments
    @Query("SELECT * FROM video_comments WHERE videoId = :videoId ORDER BY timestamp DESC")
    fun getComments(videoId: String): Flow<List<CommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: CommentEntity)

    @Query("DELETE FROM video_comments WHERE id = :id")
    suspend fun deleteComment(id: Long)

    // User authentication queries
    @Query("SELECT * FROM app_users WHERE username = :username LIMIT 1")
    suspend fun getUser(username: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)
}

@Database(
    entities = [CustomVideoEntity::class, EngagementEntity::class, CommentEntity::class, UserEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun videoDao(): VideoDao
}
