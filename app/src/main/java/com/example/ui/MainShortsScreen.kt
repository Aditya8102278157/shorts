package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MainShortsScreen(
    viewModel: ShortsViewModel,
    modifier: Modifier = Modifier
) {
    // Collect reactive state flows
    val videoFeed by viewModel.videoFeed.collectAsStateWithLifecycle()
    val activeComments by viewModel.activeVideoComments.collectAsStateWithLifecycle()

    var isMuted by remember { mutableStateOf(false) }

    // Sliding/dialog overlays state indicators
    var showCommentsSheet by remember { mutableStateOf(false) }
    var showShareSheet by remember { mutableStateOf(false) }
    var showUploadModal by remember { mutableStateOf(false) }

    // Bottom Tab state (0: Home, 1: Explore, 3: Subs, 4: You)
    var activeBottomTab by remember { mutableIntStateOf(0) }

    // Active Category Tabs ("Following" vs "For You") inside Feed View
    var selectedFeedTab by remember { mutableIntStateOf(1) } // Default to "For You"

    val coroutineScope = rememberCoroutineScope()

    if (videoFeed.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0F0F0F)),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Color(0xFF6366F1))
        }
    } else {
        // Initialize Vertical Pager State
        val pagerState = rememberPagerState(
            initialPage = 0,
            pageCount = { videoFeed.size }
        )

        // Capture current video reference
        val currentVideo = videoFeed.getOrNull(pagerState.currentPage)

        // Sync active video details with ViewModel
        LaunchedEffect(pagerState.currentPage, videoFeed) {
            currentVideo?.let {
                viewModel.setActiveVideo(it.id)
            }
        }

        Scaffold(
            bottomBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF121212))
                        .border(width = 0.5.dp, color = Color.White.copy(alpha = 0.08f))
                        .navigationBarsPadding()
                        .padding(top = 8.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BottomNavItem(
                        label = "Home",
                        icon = Icons.Filled.Home,
                        active = activeBottomTab == 0,
                        onClick = { activeBottomTab = 0 }
                    )

                    BottomNavItem(
                        label = "Explore",
                        icon = Icons.Filled.Explore,
                        active = activeBottomTab == 1,
                        onClick = { activeBottomTab = 1 }
                    )

                    // Add (+)
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .clickable { showUploadModal = true }
                            .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                            .background(Color.White.copy(alpha = 0.10f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Upload Short Video",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    BottomNavItem(
                        label = "Subs",
                        icon = Icons.Filled.Subscriptions,
                        active = activeBottomTab == 3,
                        onClick = { activeBottomTab = 3 }
                    )

                    BottomNavItem(
                        label = "You",
                        icon = Icons.Filled.AccountCircle,
                        active = activeBottomTab == 4,
                        onClick = { activeBottomTab = 4 }
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(Color(0xFF0F0F0F))
                    .padding(innerPadding)
            ) {
                when (activeBottomTab) {
                    0 -> {
                        // TAB 0: Vertical Reel Feed View
                        Box(modifier = Modifier.fillMaxSize()) {
                            // 1. Primary vertical swipe container
                            VerticalPager(
                                state = pagerState,
                                modifier = Modifier.fillMaxSize()
                            ) { pageIndex ->
                                val video = videoFeed[pageIndex]
                                ShortVideoItem(
                                    video = video,
                                    isActive = pageIndex == pagerState.currentPage,
                                    isMuted = isMuted,
                                    onLikeToggle = { viewModel.toggleLike(video.id) },
                                    onSaveToggle = { viewModel.toggleSave(video.id) },
                                    onCommentClick = { showCommentsSheet = true },
                                    onShareClick = { showShareSheet = true }
                                )
                            }

                            // 2. Translucent top controller header (Mute, Category Selector, Creation Trigger)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(90.dp)
                                    .background(
                                        brush = Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Black.copy(alpha = 0.5f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                                    .statusBarsPadding()
                                    .padding(horizontal = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                // Left - Mute/Unmute Indicator
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.CenterStart)
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.4f))
                                        .clickable { isMuted = !isMuted },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isMuted) Icons.Filled.VolumeMute else Icons.Filled.VolumeUp,
                                        contentDescription = "Mute/Unmute audio player feed",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                // Center - Feed Category slider
                                Row(
                                    modifier = Modifier.align(Alignment.Center),
                                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CategoryTab(
                                        title = "Following",
                                        active = selectedFeedTab == 0,
                                        onClick = { selectedFeedTab = 0 }
                                    )
                                    Text(
                                        text = "|",
                                        color = Color.White.copy(alpha = 0.3f),
                                        fontSize = 14.sp
                                    )
                                    CategoryTab(
                                        title = "For You",
                                        active = selectedFeedTab == 1,
                                        onClick = { selectedFeedTab = 1 }
                                    )
                                }
                            }

                            // 3. Simple animated Swipe Up helper/instruction cue
                            if (pagerState.currentPage == 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 80.dp)
                                        .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.ArrowUpward,
                                            contentDescription = "Swipe up arrow",
                                            tint = Color(0xFF6366F1),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Swipe up to Scroll/Watch More",
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                    1 -> {
                        // TAB 1: Explore/Discovery Grid Layout
                        ExploreGridView(
                            videoFeed = videoFeed,
                            onVideoClick = { index ->
                                activeBottomTab = 0
                                coroutineScope.launch {
                                    pagerState.scrollToPage(index)
                                }
                            }
                        )
                    }
                    3 -> {
                        // TAB 3: Curated suggestions hub
                        SubscriptionsHubView()
                    }
                    4 -> {
                        // TAB 4: Creator Profile "You"
                        CreatorProfileView(
                            videoFeed = videoFeed,
                            onVideoClick = { index ->
                                activeBottomTab = 0
                                coroutineScope.launch {
                                    pagerState.scrollToPage(index)
                                }
                            },
                            onAddVideoClick = {
                                showUploadModal = true
                            }
                        )
                    }
                }

                // Comment section sheet overlay
                if (currentVideo != null) {
                    CommentSection(
                        visible = showCommentsSheet,
                        comments = activeComments,
                        onClose = { showCommentsSheet = false },
                        onPostComment = { text ->
                            viewModel.postComment(currentVideo.id, text)
                        }
                    )
                }

                // Sharing sheet overlay
                ShareSheet(
                    visible = showShareSheet,
                    onClose = { showShareSheet = false }
                )

                // Video Upload form modal
                UploadModal(
                    visible = showUploadModal,
                    onDismiss = { showUploadModal = false },
                    onSubmit = { title, desc, url, creator ->
                        viewModel.createCustomVideo(title, desc, url, creator)
                        // Auto jump to profile tab to see their newly uploaded video
                        activeBottomTab = 4
                    }
                )
            }
        }
    }
}

@Composable
fun ExploreGridView(
    videoFeed: List<com.example.data.ShortVideo>,
    onVideoClick: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F0F0F))
            .padding(16.dp)
    ) {
        Text(
            text = "Explore Trending",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = "Catch up on what the world is watching",
            color = Color.White.copy(alpha = 0.6f),
            fontSize = 12.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            itemsIndexed(videoFeed) { index, video ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onVideoClick(index) },
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Visual placeholder simulation block with a styled gradient background
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(Color(0xFF1e293b), Color(0xFF334155), Color(0xFF0f172a))
                                    )
                                )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(8.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                Color.Black.copy(alpha = 0.6f),
                                                RoundedCornerShape(4.dp)
                                            )
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "LIVE",
                                            color = Color(0xFFEF4444),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = "plays icon",
                                        tint = Color.White.copy(alpha = 0.7f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                Column {
                                    Text(
                                        text = video.title,
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "@${video.creatorName}",
                                        color = Color(0xFF6366F1),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SubscriptionsHubView() {
    val creators = remember {
        listOf(
            CreatorSuggestion("tokyo_glow", "Tokyo, JP", "982k subs", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=100&auto=format&fit=crop"),
            CreatorSuggestion("skater_flow", "Los Angeles, CA", "4.2m subs", "https://images.unsplash.com/photo-1570295999919-56ceb5ecca61?w=100&auto=format&fit=crop"),
            CreatorSuggestion("forest_wanderer", "Redwood Pines", "125k subs", "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=100&auto=format&fit=crop"),
            CreatorSuggestion("ocean_solitude", "Malibu, Beach", "320k subs", "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=100&auto=format&fit=crop"),
            CreatorSuggestion("barista_chronicles", "Ethiopia Brew", "1.1m subs", "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?w=100&auto=format&fit=crop")
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F0F0F))
            .padding(16.dp)
    ) {
        Text(
            text = "Channels / Subs",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = "Stay updated with creators you follow",
            color = Color.White.copy(alpha = 0.6f),
            fontSize = 12.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(creators) { creator ->
                var isFollowing by remember { mutableStateOf(true) }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF121212), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AsyncImage(
                            model = creator.avatarUrl,
                            contentDescription = creator.name,
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(Color.DarkGray),
                            contentScale = ContentScale.Crop
                        )

                        Column {
                            Text(
                                text = "@${creator.name}",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${creator.location} • ${creator.subs}",
                                color = Color.White.copy(alpha = 0.5f),
                                fontSize = 11.sp
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isFollowing) Color.White.copy(alpha = 0.15f) else Color.White)
                            .clickable { isFollowing = !isFollowing }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (isFollowing) "Subscribed" else "Subscribe",
                            color = if (isFollowing) Color.White else Color.Black,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

data class CreatorSuggestion(
    val name: String,
    val location: String,
    val subs: String,
    val avatarUrl: String
)

@Composable
fun CreatorProfileView(
    videoFeed: List<com.example.data.ShortVideo>,
    onVideoClick: (Int) -> Unit,
    onAddVideoClick: () -> Unit
) {
    val myVideos = videoFeed.filter { it.isLocal }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F0F0F))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Upper Profile section
        Box(
            modifier = Modifier
                .size(90.dp)
                .clip(CircleShape)
                .border(
                    width = 2.5.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF6366F1), Color(0xFF9333EA))
                    ),
                    shape = CircleShape
                )
                .background(Color.DarkGray)
        ) {
            AsyncImage(
                model = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=200&auto=format&fit=crop",
                contentDescription = "My profile image",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "You (Original Creator)",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "@creator_you",
            color = Color(0xFF6366F1),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Professional Creator statistics strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProfileStatItem("Uploads", "${myVideos.size}")
            ProfileStatItem("Subscribers", "1.4k")
            ProfileStatItem("Likes Recieved", "24.5k")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Divider(color = Color.White.copy(alpha = 0.08f), thickness = 0.8.dp)

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "MY REELS & WORKSPACE",
            color = Color.White.copy(alpha = 0.5f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Start
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (myVideos.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color(0xFF121212), RoundedCornerShape(16.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.VideoCall,
                        contentDescription = "No uploads instruction",
                        tint = Color(0xFF6366F1),
                        modifier = Modifier
                            .size(56.dp)
                            .padding(bottom = 8.dp)
                    )
                    Text(
                        text = "Build Your Interactive Creator Feed",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Any video you upload will be stored locally in the persistent SQLite Room database.",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onAddVideoClick,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1))
                    ) {
                        Text("Create Video", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                itemsIndexed(myVideos) { localIndex, video ->
                    // Find global index in overall video feed to make pager sync on click
                    val globalIndex = videoFeed.indexOfFirst { it.id == video.id }.coerceAtLeast(0)

                    Card(
                        modifier = Modifier
                            .aspectRatio(0.7f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onVideoClick(globalIndex) },
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(Color(0xFF334155), Color(0xFF0F172A))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(6.dp),
                                verticalArrangement = Arrangement.SpaceBetween,
                                horizontalAlignment = Alignment.Start
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayCircle,
                                    contentDescription = "Playback preview icon cue",
                                    tint = Color.White.copy(alpha = 0.5f),
                                    modifier = Modifier.size(20.dp)
                                )

                                Text(
                                    text = video.title,
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileStatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.5f),
            fontSize = 11.sp
        )
    }
}

@Composable
fun BottomNavItem(
    label: String,
    icon: ImageVector,
    active: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clickable { onClick() }
            .padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(if (active) Color(0xFFD1E1FF) else Color.Transparent)
                .padding(horizontal = 16.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) Color(0xFF001D35) else Color.White.copy(alpha = 0.7f),
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = if (active) Color.White else Color.White.copy(alpha = 0.6f),
            fontSize = 10.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
fun CategoryTab(
    title: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(
            text = title,
            color = if (active) Color.White else Color.White.copy(alpha = 0.7f),
            fontSize = 16.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(4.dp))
        if (active) {
            Box(
                modifier = Modifier
                    .size(width = 16.dp, height = 3.dp)
                    .clip(CircleShape)
                    .background(Color.White)
            )
        } else {
            Box(modifier = Modifier.height(3.dp))
        }
    }
}
