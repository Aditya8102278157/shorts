package com.example.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.ShortVideo
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.sin

data class FloatingHeart(
    val id: Long,
    val x: Float,
    val y: Float
)

@Composable
fun ShortVideoItem(
    video: ShortVideo,
    isActive: Boolean,
    isMuted: Boolean,
    onLikeToggle: () -> Unit,
    onSaveToggle: () -> Unit,
    onCommentClick: () -> Unit,
    onShareClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    var isVideoPlaying by remember { mutableStateOf(true) }
    var followClicked by remember { mutableStateOf(false) }

    // Floating heart state list (for double clicks)
    var floatingHearts by remember { mutableStateOf(emptyList<FloatingHeart>()) }
    var heartIdCounter by remember { mutableLongStateOf(0L) }

    // Vinyl infinite rotation animation
    val infiniteTransition = rememberInfiniteTransition(label = "VinylDisc")
    val vinylRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(5000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "VinylRotation"
    )

    // Center play/pause overlay visual indicator
    var showPauseOverlay by remember { mutableStateOf(false) }
    var showPlayOverlay by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0F0F0F))
    ) {
        // 1. Core ExoPlayer component underlaid with tap listeners
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = {
                            isVideoPlaying = !isVideoPlaying
                            if (isVideoPlaying) {
                                showPlayOverlay = true
                                coroutineScope.launch {
                                    delay(500)
                                    showPlayOverlay = false
                                }
                            } else {
                                showPauseOverlay = true
                                coroutineScope.launch {
                                    delay(500)
                                    showPauseOverlay = false
                                }
                            }
                        },
                        onDoubleTap = { offset ->
                            // 1. Trigger heart burst
                            heartIdCounter++
                            val newHeart = FloatingHeart(
                                id = heartIdCounter,
                                x = offset.x,
                                y = offset.y
                            )
                            floatingHearts = floatingHearts + newHeart

                            // Remove heart from view memory after fadeout
                            coroutineScope.launch {
                                delay(1000)
                                floatingHearts = floatingHearts.filter { it.id != newHeart.id }
                            }

                            // 2. Perform Like
                            if (!video.isLiked) {
                                onLikeToggle()
                            }
                        }
                    )
                }
        ) {
            VideoPlayer(
                videoUrl = video.videoUrl,
                isActive = isActive && isVideoPlaying,
                isMuted = isMuted,
                onSingleTap = {},
                onDoubleTap = {}
            )
        }

        // 2. Linear Gradient vignette scrim overlaid above video feed for clear reading contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.4f),
                            Color.Transparent,
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.85f)
                        )
                    )
                )
        )

        // 3. Central Play/Pause feedback overlays
        if (showPlayOverlay) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(80.dp)
                    .graphicsLayer(alpha = 0.8f)
                    .background(Color.Black.copy(alpha = 0.5f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = "Playing Feed",
                    tint = Color.White,
                    modifier = Modifier.size(45.dp)
                )
            }
        }

        if (showPauseOverlay) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(80.dp)
                    .graphicsLayer(alpha = 0.8f)
                    .background(Color.Black.copy(alpha = 0.5f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Pause,
                    contentDescription = "Paused Feed",
                    tint = Color.White,
                    modifier = Modifier.size(45.dp)
                )
            }
        }

        // 4. Floating Double-Tap Hearts
        floatingHearts.forEach { heart ->
            key(heart.id) {
                DoubleTapHeartEffect(
                    x = heart.x,
                    y = heart.y
                )
            }
        }

        // 5. Left overlay details (Creator Profile and Video details)
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(0.78f)
                .padding(start = 16.dp, bottom = 28.dp)
        ) {
            // Profile Name row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                AsyncImage(
                    model = video.creatorAvatar,
                    contentDescription = "Creator Profile Icon",
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .border(
                            width = 1.5.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF6366F1), Color(0xFF9333EA))
                            ),
                            shape = CircleShape
                        )
                        .background(Color.DarkGray),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "@${video.creatorName}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(4.dp))
                // Beautiful Verification Badge
                Icon(
                    imageVector = Icons.Filled.Verified,
                    contentDescription = "Verified Account",
                    tint = Color(0xFF3897F0),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))

                var detailsFollowed by remember { mutableStateOf(false) }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (detailsFollowed) Color.White.copy(alpha = 0.2f) else Color.White)
                        .clickable { detailsFollowed = !detailsFollowed }
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (detailsFollowed) "Following" else "Follow",
                        color = if (detailsFollowed) Color.White else Color.Black,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Description block with expandable reading state
            Text(
                text = video.title,
                color = Color.White,
                fontSize = 14.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 18.sp,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            Text(
                text = video.description,
                color = Color.LightGray,
                fontSize = 13.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Music track banner loop
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.MusicNote,
                    contentDescription = "Music Track Icon",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = video.musicTitle,
                    color = Color.White,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // 6. Right overlay vertical toolbar (Hearts, Comments, Shares, Saves, Music vinyl)
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 12.dp, bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Profile entry image with absolute overlay follower plus item
            Box(
                modifier = Modifier
                    .size(54.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                AsyncImage(
                    model = video.creatorAvatar,
                    contentDescription = "Creator Handle Avatar",
                    modifier = Modifier
                        .size(46.dp)
                        .align(Alignment.TopCenter)
                        .clip(CircleShape)
                        .border(
                            width = 2.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF6366F1), Color(0xFF9333EA))
                            ),
                            shape = CircleShape
                        )
                        .background(Color.DarkGray),
                    contentScale = ContentScale.Crop
                )

                // Follow button
                val scale by animateFloatAsState(
                    targetValue = if (followClicked) 0f else 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    ),
                    label = "FollowButtonScale"
                )

                if (scale > 0.01f) {
                    Box(
                        modifier = Modifier
                            .graphicsLayer(scaleX = scale, scaleY = scale)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE9435A))
                            .clickable { followClicked = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Follow Creator",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            // Like interaction button
            EngagementButton(
                icon = if (video.isLiked) Icons.Filled.Favorite else Icons.Filled.Favorite,
                tint = if (video.isLiked) Color(0xFFE9435A) else Color.White,
                metricLabel = String.format("%,d", video.likesCount),
                onClick = onLikeToggle,
                activeScale = video.isLiked
            )

            // Comment Sheet button
            EngagementButton(
                icon = Icons.Outlined.ModeComment,
                tint = Color.White,
                metricLabel = String.format("%,d", video.commentsCount),
                onClick = onCommentClick,
                activeScale = false
            )

            // Bookmark/Save button
            EngagementButton(
                icon = if (video.isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                tint = if (video.isSaved) Color(0xFFFFC107) else Color.White,
                metricLabel = if (video.isSaved) "Saved" else "Save",
                onClick = onSaveToggle,
                activeScale = video.isSaved
            )

            // Share button
            EngagementButton(
                icon = Icons.Filled.Share,
                tint = Color.White,
                metricLabel = "Share",
                onClick = onShareClick,
                activeScale = false
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Vinyl spinning rotating media item loader
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .graphicsLayer(rotationZ = if (isActive && isVideoPlaying) vinylRotation else 0f)
                    .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                    .padding(3.dp),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = video.creatorAvatar,
                    contentDescription = "Currently Playing Sound cover",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            }
        }
    }
}

@Composable
fun EngagementButton(
    imageVector: androidx.compose.ui.graphics.vector.ImageVector? = null,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    metricLabel: String,
    onClick: () -> Unit,
    activeScale: Boolean
) {
    val scale by animateFloatAsState(
        targetValue = if (activeScale) 1.25f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioHighBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "MetricButtonScale"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(
                onClick = onClick,
                interactionSource = remember { MutableInteractionSource() },
                indication = null // Silent responsive tap
            )
    ) {
        Box(
            modifier = Modifier
                .graphicsLayer(scaleX = scale, scaleY = scale)
                .size(48.dp)
                .background(Color.White.copy(alpha = 0.15f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = metricLabel,
                tint = tint,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = metricLabel,
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun DoubleTapHeartEffect(x: Float, y: Float) {
    val scale = remember { Animatable(0f) }
    val alpha = remember { Animatable(1f) }
    val rotation = remember { (-15..15).random().toFloat() }

    // Start coordinate-based spring flying heart animation
    LaunchedEffect(Unit) {
        launch {
            scale.animateTo(
                targetValue = 1.6f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
            // Pulse back down slightly
            scale.animateTo(
                targetValue = 1.3f,
                animationSpec = tween(150)
            )
        }
        launch {
            // Wait slightly then fade out and translate up
            delay(500)
            alpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(300, easing = LinearEasing)
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Icon(
            imageVector = Icons.Filled.Favorite,
            contentDescription = "Double Click Liked Animation",
            tint = Color(0xFFE9435A),
            modifier = Modifier
                .offset(
                    x = (x / LocalContext.current.resources.displayMetrics.density - 40).dp,
                    y = (y / LocalContext.current.resources.displayMetrics.density - 40).dp
                )
                .graphicsLayer(
                    scaleX = scale.value,
                    scaleY = scale.value,
                    alpha = alpha.value,
                    rotationZ = rotation
                )
                .size(80.dp)
        )
    }
}
