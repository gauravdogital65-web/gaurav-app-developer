package com.example.ui.chat

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.GifBox
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.data.model.AvailableGifs
import com.example.data.model.GifOption
import com.example.data.model.MessageEntity
import com.example.data.model.MessageType
import com.example.data.model.ProfileEntity
import com.example.data.model.ReportReason
import com.example.ui.components.AvatarWithStatus
import com.example.ui.components.BlockReportDialog
import com.example.ui.components.VerifiedBlueTick
import kotlinx.coroutines.delay
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChatScreen(
    profile: ProfileEntity,
    messages: List<MessageEntity>,
    hideOnlineStatus: Boolean,
    onBack: () -> Unit,
    onSendText: (String) -> Unit,
    onSendPhoto: (String) -> Unit,
    onSendVoice: (String, Int) -> Unit,
    onSendGif: (String, String) -> Unit,
    onBlock: () -> Unit,
    onReport: (ReportReason, String, Boolean) -> Unit,
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    var messageText by remember { mutableStateOf("") }
    var showGifTray by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var showSafetyDialog by remember { mutableStateOf(false) }
    var isRecording by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableIntStateOf(0) }
    var currentVoicePath by remember { mutableStateOf<String?>(null) }
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var playingMsgId by remember { mutableStateOf<Long?>(null) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    var audioPermissionNote by remember { mutableStateOf<String?>(null) }

    BackHandler(onBack = onBack)

    DisposableEffect(Unit) {
        onDispose {
            try {
                recorder?.release()
                player?.release()
            } catch (_: Exception) {
            }
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    LaunchedEffect(isRecording) {
        if (isRecording) {
            recordingSeconds = 0
            while (isRecording) {
                delay(1000L)
                recordingSeconds++
            }
        }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri: Uri? ->
        uri?.let { onSendPhoto(it.toString()) }
    }

    fun startVoiceRecording() {
        try {
            val file = File(context.cacheDir, "milap_voice_${System.currentTimeMillis()}.m4a")
            val mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mediaRecorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            recorder = mediaRecorder
            currentVoicePath = file.absolutePath
            isRecording = true
            audioPermissionNote = null
        } catch (_: Exception) {
            audioPermissionNote = "Could not access microphone on this device."
            isRecording = false
        }
    }

    fun stopVoiceRecording() {
        val duration = recordingSeconds.coerceAtLeast(1)
        val path = currentVoicePath
        try {
            recorder?.stop()
        } catch (_: Exception) {
        } finally {
            try {
                recorder?.release()
            } catch (_: Exception) {
            }
            recorder = null
            isRecording = false
        }
        if (path != null && File(path).exists()) {
            onSendVoice(path, duration)
        }
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            startVoiceRecording()
        } else {
            audioPermissionNote = "Allow microphone permission to send voice notes."
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
    ) {
        // Chat Top Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            shadowElevation = 2.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("chat_back_button"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                AvatarWithStatus(
                    drawableResId = profile.drawableResId,
                    name = profile.name,
                    size = 42.dp,
                    isOnline = !hideOnlineStatus && profile.isOnline,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(profile.name, style = MaterialTheme.typography.titleMedium)
                        if (profile.isVerified) {
                            Spacer(modifier = Modifier.width(4.dp))
                            VerifiedBlueTick(size = 15.dp)
                        }
                    }
                    Text(
                        text = when {
                            hideOnlineStatus -> "Private mode"
                            profile.isOnline -> "Online • Number hidden"
                            else -> "Recently active"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Box {
                    IconButton(
                        onClick = { showMenu = true },
                        modifier = Modifier.testTag("chat_more_menu_button"),
                    ) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "Safety options")
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text("Block or Report ${profile.name}") },
                            leadingIcon = {
                                Icon(Icons.Filled.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            },
                            onClick = {
                                showMenu = false
                                showSafetyDialog = true
                            },
                        )
                    }
                }
            }
        }

        // Safe calling privacy banner
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(
                    Icons.Filled.Shield,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    "Safe ChatMate chat • Your phone number stays private",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
        }

        // Message List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(messages, key = { it.id }) { message ->
                MessageBubble(
                    message = message,
                    isPlaying = playingMsgId == message.id,
                    onPlayVoice = {
                        if (playingMsgId == message.id) {
                            try {
                                player?.stop()
                                player?.release()
                            } catch (_: Exception) {
                            }
                            player = null
                            playingMsgId = null
                        } else if (message.mediaUri.isNotBlank()) {
                            try {
                                player?.release()
                                player = MediaPlayer().apply {
                                    setDataSource(message.mediaUri)
                                    prepare()
                                    start()
                                    setOnCompletionListener {
                                        playingMsgId = null
                                        release()
                                    }
                                }
                                playingMsgId = message.id
                            } catch (_: Exception) {
                                playingMsgId = null
                            }
                        }
                    },
                )
            }
        }

        // Optional audio permission message
        audioPermissionNote?.let { note ->
            Text(
                note,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
        }

        // GIF / Sticker Tray
        AnimatedVisibility(visible = showGifTray) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Expressive GIFs", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Tap to send",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AvailableGifs.forEach { gif ->
                            GifCardButton(
                                gif = gif,
                                onClick = {
                                    onSendGif(gif.id, gif.label)
                                    showGifTray = false
                                },
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // Input Composer
        Surface(color = MaterialTheme.colorScheme.surface) {
            if (isRecording) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.GraphicEq,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Recording voice note... 0:${recordingSeconds.toString().padStart(2, '0')}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { stopVoiceRecording() }
                            .testTag("stop_voice_button"),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.error,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Stop, contentDescription = "Stop & send voice note", tint = Color.White)
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.testTag("chat_photo_button"),
                    ) {
                        Icon(
                            Icons.Filled.PhotoLibrary,
                            contentDescription = "Share photo",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                    IconButton(
                        onClick = { showGifTray = !showGifTray },
                        modifier = Modifier.testTag("chat_gif_button"),
                    ) {
                        Icon(
                            Icons.Filled.GifBox,
                            contentDescription = "Send GIF",
                            tint = if (showGifTray) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        placeholder = { Text("Write a message...") },
                        singleLine = false,
                        maxLines = 3,
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_message_input"),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    if (messageText.isBlank()) {
                        Surface(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable {
                                    val hasMic = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO,
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (hasMic) {
                                        startVoiceRecording()
                                    } else {
                                        audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                                .testTag("chat_voice_button"),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondary,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Mic, contentDescription = "Record voice note", tint = Color.White)
                            }
                        }
                    } else {
                        Surface(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable {
                                    onSendText(messageText)
                                    messageText = ""
                                }
                                .testTag("chat_send_button"),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Send message",
                                    tint = Color.White,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSafetyDialog) {
        BlockReportDialog(
            profile = profile,
            onBlockOnly = {
                onBlock()
                onBack()
            },
            onReport = { reason, details, alsoBlock ->
                onReport(reason, details, alsoBlock)
                if (alsoBlock) onBack()
            },
            onDismiss = { showSafetyDialog = false },
        )
    }
}

@Composable
private fun MessageBubble(
    message: MessageEntity,
    isPlaying: Boolean,
    onPlayVoice: () -> Unit,
) {
    val isMe = message.isFromMe
    val alignment = if (isMe) Alignment.End else Alignment.Start
    val bubbleColor = if (isMe) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surface
    }
    val textColor = if (isMe) Color.White else MaterialTheme.colorScheme.onSurface
    val bubbleShape = RoundedCornerShape(
        topStart = 20.dp,
        topEnd = 20.dp,
        bottomStart = if (isMe) 20.dp else 6.dp,
        bottomEnd = if (isMe) 6.dp else 20.dp,
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment,
    ) {
        when (message.messageType) {
            MessageType.PHOTO -> {
                Surface(
                    shape = bubbleShape,
                    color = bubbleColor,
                    border = if (!isMe) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null,
                    modifier = Modifier.widthIn(max = 240.dp),
                ) {
                    AsyncImage(
                        model = message.mediaUri,
                        contentDescription = "Shared photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 140.dp, max = 240.dp)
                            .clip(bubbleShape),
                    )
                }
            }

            MessageType.VOICE -> {
                Surface(
                    shape = bubbleShape,
                    color = bubbleColor,
                    border = if (!isMe) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null,
                    modifier = Modifier
                        .widthIn(min = 160.dp, max = 250.dp)
                        .clip(bubbleShape)
                        .clickable(onClick = onPlayVoice),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .background(
                                    if (isMe) Color.White.copy(alpha = 0.24f)
                                    else MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f),
                                    CircleShape,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                contentDescription = if (isPlaying) "Stop voice note" else "Play voice note",
                                tint = if (isMe) Color.White else MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Icon(
                            Icons.Filled.GraphicEq,
                            contentDescription = null,
                            tint = textColor.copy(alpha = 0.85f),
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "0:${message.voiceDurationSec.toString().padStart(2, '0')}",
                            style = MaterialTheme.typography.labelLarge,
                            color = textColor,
                        )
                    }
                }
            }

            MessageType.GIF -> {
                val gif = AvailableGifs.firstOrNull { it.id == message.gifTag }
                val palette = when (gif?.colorIndex ?: 0) {
                    1 -> listOf(Color(0xFF9C4221), Color(0xFFED8936))
                    2 -> listOf(Color(0xFF0E9B87), Color(0xFF38B2AC))
                    3 -> listOf(Color(0xFFD69E2E), Color(0xFFF6AD55))
                    4 -> listOf(Color(0xFF553C9A), Color(0xFF9F7AEA))
                    5 -> listOf(Color(0xFF9B2C2C), Color(0xFFE53E4E))
                    else -> listOf(Color(0xFFE53E4E), Color(0xFFFF7A59))
                }
                Box(
                    modifier = Modifier
                        .width(180.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.linearGradient(palette))
                        .padding(16.dp),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text(gif?.emoji ?: "✨", style = MaterialTheme.typography.displayLarge)
                        Text(
                            gif?.label ?: message.text,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            "GIF • ${gif?.subtitle ?: "ChatMate"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f),
                        )
                    }
                }
            }

            MessageType.TEXT -> {
                Surface(
                    shape = bubbleShape,
                    color = bubbleColor,
                    border = if (!isMe) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null,
                    modifier = Modifier.widthIn(max = 280.dp),
                ) {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = textColor,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 3.dp, start = 4.dp, end = 4.dp),
        ) {
            Text(
                SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(message.timestamp)),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (isMe) {
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    Icons.Filled.DoneAll,
                    contentDescription = "Delivered",
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

@Composable
private fun GifCardButton(
    gif: GifOption,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("gif_option_${gif.id}"),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(gif.emoji)
            Spacer(modifier = Modifier.width(6.dp))
            Text(gif.label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}
