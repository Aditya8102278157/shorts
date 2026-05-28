package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Preset vertical video templates
data class VideoPreset(
    val name: String,
    val icon: String,
    val url: String,
    val defaultTitle: String,
    val description: String
)

val VideoPresets = listOf(
    VideoPreset(
        name = "Highway Ride",
        icon = "🚗",
        url = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/SubaruOutbackOnStreetAndDirt.mp4",
        defaultTitle = "Midnight highway rides with some retro synthwave vibe 🌌📻",
        description = "Chasing the empty road reflections under street light shadows."
    ),
    VideoPreset(
        name = "Big Buck Bunny",
        icon = "🐰",
        url = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
        defaultTitle = "Classic Big Buck Bunny landscape test stream! 🍿🌟",
        description = "Re-watching this masterpiece cropped to vertical format."
    ),
    VideoPreset(
        name = "Robot dreams",
        icon = "🤖",
        url = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
        defaultTitle = "Inside the surrealist dream of mechanical nodes ⚙️💫",
        description = "Exploring abstract classic cinema renders in full crop."
    ),
    VideoPreset(
        name = "Tears of Steel",
        icon = "💥",
        url = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
        defaultTitle = "Sci-fi cyborg projections in neon Tokyo 🛰️⚔️",
        description = "Visual layout renders of giant robotic arms and cyber gears."
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadModal(
    visible: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (title: String, desc: String, url: String, creator: String) -> Unit,
    defaultCreator: String? = null
) {
    if (!visible) return

    var username by remember { mutableStateOf(defaultCreator ?: "") }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var videoUrl by remember { mutableStateOf("") }

    var selectedPresetIndex by remember { mutableIntStateOf(-1) }

    LaunchedEffect(defaultCreator) {
        if (defaultCreator != null) {
            username = defaultCreator
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth(0.95f)
            .fillMaxHeight(0.85f)
            .clip(RoundedCornerShape(24.dp)),
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Header row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.VideoCall,
                            contentDescription = "Upload Video",
                            tint = Color(0xFF6366F1),
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Create Custom Reel",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Dismiss Creator dialog"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Scrollable Form content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "1-CLICK PRESETS (RECOMMENDED)",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF6366F1),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // Presets Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        VideoPresets.forEachIndexed { index, preset ->
                            val isSelected = selectedPresetIndex == index
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(72.dp)
                                    .clickable {
                                        selectedPresetIndex = index
                                        videoUrl = preset.url
                                        title = preset.defaultTitle
                                        description = preset.description
                                        if (username.isBlank()) {
                                            username = "reel_studio"
                                        }
                                    },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) Color(0xFF6366F1).copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant,
                                ),
                                border = if (isSelected) BorderStroke(1.5.dp, Color(0xFF6366F1)) else null
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(text = preset.icon, fontSize = 20.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = preset.name,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color(0xFF6366F1) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "REEL DETAILS",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Username Input
                    OutlinedTextField(
                        value = username,
                        onValueChange = {
                            username = it
                            selectedPresetIndex = -1 // Override preset selections
                        },
                        readOnly = defaultCreator != null,
                        label = { Text(if (defaultCreator != null) "Creator Username (Locked to Account)" else "Creator Username") },
                        placeholder = { Text("e.g. wanderlust_drone") },
                        leadingIcon = { Text("@", modifier = Modifier.padding(start = 12.dp), color = MaterialTheme.colorScheme.onSurfaceVariant) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF6366F1),
                            focusedLabelColor = Color(0xFF6366F1)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Title Input
                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            selectedPresetIndex = -1
                        },
                        label = { Text("Short Video Title (with Emojis/hashtags)") },
                        placeholder = { Text("e.g. Sunset views at the peaks! 🌄🏔️ #hiking #foryou") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF6366F1),
                            focusedLabelColor = Color(0xFF6366F1)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Description Input
                    OutlinedTextField(
                        value = description,
                        onValueChange = {
                            description = it
                            selectedPresetIndex = -1
                        },
                        label = { Text("Description") },
                        placeholder = { Text("Tell your viewers about your reel...") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF6366F1),
                            focusedLabelColor = Color(0xFF6366F1)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Video URL input
                    OutlinedTextField(
                        value = videoUrl,
                        onValueChange = {
                            videoUrl = it
                            selectedPresetIndex = -1
                        },
                        label = { Text("Video Stream Url (MP4)") },
                        placeholder = { Text("https://example.com/stream.mp4") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF6366F1),
                            focusedLabelColor = Color(0xFF6366F1)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Footer Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = {
                            onSubmit(title, description, videoUrl, username)
                            onDismiss()
                        },
                        enabled = title.isNotBlank() && videoUrl.isNotBlank() && username.isNotBlank(),
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF6366F1),
                            disabledContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Publish", color = Color.White)
                    }
                }
            }
        }
    }
}
