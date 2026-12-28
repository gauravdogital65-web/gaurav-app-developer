package com.example.ui.chat

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.MessageEntity
import com.example.data.model.MessageType
import com.example.data.model.ProfileEntity
import com.example.data.model.UserIntent
import com.example.ui.components.AvatarWithStatus
import com.example.ui.components.IntentBadge
import com.example.ui.components.VerifiedBlueTick
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MatchesListScreen(
    matches: List<ProfileEntity>,
    incomingRequests: List<ProfileEntity>,
    latestMessages: Map<String, MessageEntity>,
    hideOnlineStatus: Boolean,
    onOpenChat: (String) -> Unit,
    onAcceptRequest: (ProfileEntity) -> Unit,
    onDeclineRequest: (ProfileEntity) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text("Connections", style = MaterialTheme.typography.headlineLarge)
                Text(
                    "Real-time chat with photos, voice notes & GIFs",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Incoming Friend / Match Requests
        if (incomingRequests.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "Requests (${incomingRequests.size})",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            "Wants to connect",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(incomingRequests, key = { it.id }) { profile ->
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                shadowElevation = 2.dp,
                                modifier = Modifier.width(240.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    AvatarWithStatus(
                                        drawableResId = profile.drawableResId,
                                        name = profile.name,
                                        size = 54.dp,
                                        isOnline = !hideOnlineStatus && profile.isOnline,
                                        isVerified = profile.isVerified,
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                "${profile.name}, ${profile.age}",
                                                style = MaterialTheme.typography.titleSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            if (profile.isVerified) {
                                                Spacer(modifier = Modifier.width(4.dp))
                                                VerifiedBlueTick(size = 14.dp)
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        IntentBadge(intent = profile.intentEnum)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Surface(
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .clip(CircleShape)
                                                    .clickable { onDeclineRequest(profile) }
                                                    .testTag("decline_request_${profile.id}"),
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.surfaceVariant,
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        Icons.Filled.Close,
                                                        contentDescription = "Decline ${profile.name}",
                                                        modifier = Modifier.size(18.dp),
                                                    )
                                                }
                                            }
                                            Button(
                                                onClick = { onAcceptRequest(profile) },
                                                shape = CircleShape,
                                                contentPadding = PaddingValues(0.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = MaterialTheme.colorScheme.secondary,
                                                ),
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .testTag("accept_request_${profile.id}"),
                                            ) {
                                                Icon(
                                                    Icons.Filled.Check,
                                                    contentDescription = "Accept ${profile.name}",
                                                    modifier = Modifier.size(18.dp),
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
        }

        // Matches Carousel
        if (matches.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Your Matches",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        items(matches, key = { it.id }) { profile ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onOpenChat(profile.id) }
                                    .padding(4.dp)
                                    .testTag("match_avatar_${profile.id}"),
                            ) {
                                AvatarWithStatus(
                                    drawableResId = profile.drawableResId,
                                    name = profile.name,
                                    size = 68.dp,
                                    isOnline = !hideOnlineStatus && profile.isOnline,
                                    isVerified = profile.isVerified,
                                    ringColor = if (profile.intentEnum == UserIntent.FRIENDS) {
                                        MaterialTheme.colorScheme.secondary
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    },
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = profile.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Active Conversations
        item {
            Text(
                "Messages",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        if (matches.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Filled.Forum,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(34.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text("No active chats yet", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Accept a request above or like someone on Discover to start chatting.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            items(matches, key = { "chat_${it.id}" }) { profile ->
                val lastMsg = latestMessages[profile.id]
                val preview = when (lastMsg?.messageType) {
                    MessageType.PHOTO -> "Sent a photo"
                    MessageType.VOICE -> "Voice note (${lastMsg.voiceDurationSec}s)"
                    MessageType.GIF -> "GIF: ${lastMsg.text}"
                    else -> lastMsg?.text ?: "Say hi to start the conversation!"
                }
                val timeText = lastMsg?.let { formatTimeShort(it.timestamp) }.orEmpty()

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onOpenChat(profile.id) }
                        .testTag("conversation_row_${profile.id}"),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AvatarWithStatus(
                            drawableResId = profile.drawableResId,
                            name = profile.name,
                            size = 58.dp,
                            isOnline = !hideOnlineStatus && profile.isOnline,
                            isVerified = profile.isVerified,
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(profile.name, style = MaterialTheme.typography.titleMedium)
                                    if (profile.isVerified) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        VerifiedBlueTick(size = 16.dp)
                                    }
                                }
                                Text(
                                    timeText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                when (lastMsg?.messageType) {
                                    MessageType.PHOTO -> {
                                        Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                                        Spacer(modifier = Modifier.width(4.dp))
                                    }
                                    MessageType.VOICE -> {
                                        Icon(Icons.Filled.GraphicEq, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.secondary)
                                        Spacer(modifier = Modifier.width(4.dp))
                                    }
                                    else -> Unit
                                }
                                Text(
                                    text = preview,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatTimeShort(timestamp: Long): String {
    return SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(timestamp))
}
