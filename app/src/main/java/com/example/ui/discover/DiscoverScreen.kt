package com.example.ui.discover

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.model.FilterState
import com.example.data.model.ProfileEntity
import com.example.data.model.ReportReason
import com.example.data.model.SwipeAction
import com.example.data.model.UserIntent
import com.example.ui.components.BlockReportDialog
import com.example.ui.components.FilterBottomSheet
import com.example.ui.components.IntentBadge
import com.example.ui.components.ModePillToggle
import com.example.ui.components.ProfilePhotoImage
import com.example.ui.components.VerifiedBlueTick
import com.example.ui.state.DiscoverViewMode
import com.example.ui.theme.OnlineGreen
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun DiscoverScreen(
    profiles: List<ProfileEntity>,
    filterState: FilterState,
    userIntent: UserIntent,
    discoverMode: DiscoverViewMode,
    canRewind: Boolean,
    justMatchedProfile: ProfileEntity?,
    onIntentChange: (UserIntent) -> Unit,
    onModeChange: (DiscoverViewMode) -> Unit,
    onSwipe: (ProfileEntity, SwipeAction) -> Unit,
    onRewind: () -> Unit,
    onResetDeck: () -> Unit,
    onApplyFilters: (FilterState) -> Unit,
    onResetFilters: () -> Unit,
    onBlockProfile: (ProfileEntity) -> Unit,
    onReportProfile: (ProfileEntity, ReportReason, String, Boolean) -> Unit,
    onDismissMatch: () -> Unit,
    onOpenChat: (String) -> Unit,
) {
    var showFilterSheet by remember { mutableStateOf(false) }
    var detailProfile by remember { mutableStateOf<ProfileEntity?>(null) }
    var safetyTarget by remember { mutableStateOf<ProfileEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Top header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(32.dp),
                ) {
                    ProfilePhotoImage(
                        drawableResId = com.example.R.drawable.img_icon_chatmate,
                        contentDescription = "ChatMate logo",
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Text(
                    text = "ChatMate",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                IconButton(
                    onClick = {
                        onModeChange(
                            if (discoverMode == DiscoverViewMode.SWIPE) DiscoverViewMode.EXPLORE
                            else DiscoverViewMode.SWIPE
                        )
                    },
                    modifier = Modifier.testTag("toggle_discover_mode_button"),
                ) {
                    Icon(
                        imageVector = if (discoverMode == DiscoverViewMode.SWIPE) {
                            Icons.Filled.GridView
                        } else {
                            Icons.Filled.Style
                        },
                        contentDescription = if (discoverMode == DiscoverViewMode.SWIPE) {
                            "Switch to explore grid"
                        } else {
                            "Switch to swipe cards"
                        },
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }

                IconButton(
                    onClick = { showFilterSheet = true },
                    modifier = Modifier.testTag("open_filters_button"),
                ) {
                    BadgedBox(
                        badge = {
                            if (filterState.activeFilterCount > 0) {
                                Badge {
                                    Text("${filterState.activeFilterCount}")
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = "Smart filters",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }

        // Intent switcher row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ModePillToggle(
                selectedIntent = userIntent,
                onSelect = onIntentChange,
            )
            Text(
                text = "${profiles.size} nearby",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // Main content area
        if (profiles.isEmpty()) {
            EmptyDiscoveryState(
                hasFilters = filterState.activeFilterCount > 0,
                onResetFilters = {
                    onResetFilters()
                    onResetDeck()
                },
                onRefreshDeck = onResetDeck,
                modifier = Modifier.weight(1f),
            )
        } else if (discoverMode == DiscoverViewMode.SWIPE) {
            SwipeDeckSection(
                profiles = profiles,
                canRewind = canRewind,
                onSwipe = onSwipe,
                onRewind = onRewind,
                onOpenDetails = { detailProfile = it },
                onOpenSafety = { safetyTarget = it },
                modifier = Modifier.weight(1f),
            )
        } else {
            ExploreGridSection(
                profiles = profiles,
                onLike = { onSwipe(it, SwipeAction.LIKED) },
                onRequest = { onSwipe(it, SwipeAction.REQUESTED) },
                onOpenDetails = { detailProfile = it },
                modifier = Modifier.weight(1f),
            )
        }
    }

    if (showFilterSheet) {
        FilterBottomSheet(
            currentFilters = filterState,
            onApply = onApplyFilters,
            onReset = onResetFilters,
            onDismiss = { showFilterSheet = false },
        )
    }

    detailProfile?.let { profile ->
        ProfileDetailSheet(
            profile = profile,
            onLike = {
                detailProfile = null
                onSwipe(profile, SwipeAction.LIKED)
            },
            onRequest = {
                detailProfile = null
                onSwipe(profile, SwipeAction.REQUESTED)
            },
            onPass = {
                detailProfile = null
                onSwipe(profile, SwipeAction.PASSED)
            },
            onSafety = {
                detailProfile = null
                safetyTarget = profile
            },
            onDismiss = { detailProfile = null },
        )
    }

    safetyTarget?.let { profile ->
        BlockReportDialog(
            profile = profile,
            onBlockOnly = { onBlockProfile(profile) },
            onReport = { reason, details, alsoBlock ->
                onReportProfile(profile, reason, details, alsoBlock)
            },
            onDismiss = { safetyTarget = null },
        )
    }

    justMatchedProfile?.let { matched ->
        MatchCelebrationDialog(
            profile = matched,
            onSendMessage = {
                onDismissMatch()
                onOpenChat(matched.id)
            },
            onKeepExploring = onDismissMatch,
        )
    }
}

@Composable
private fun SwipeDeckSection(
    profiles: List<ProfileEntity>,
    canRewind: Boolean,
    onSwipe: (ProfileEntity, SwipeAction) -> Unit,
    onRewind: () -> Unit,
    onOpenDetails: (ProfileEntity) -> Unit,
    onOpenSafety: (ProfileEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val topProfile = profiles.first()
    val nextProfile = profiles.getOrNull(1)
    val offsetX = remember(topProfile.id) { Animatable(0f) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            // Next card subtle preview behind top card
            if (nextProfile != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                        .alpha(0.65f),
                    shape = RoundedCornerShape(28.dp),
                    shadowElevation = 2.dp,
                ) {
                    ProfilePhotoImage(
                        drawableResId = nextProfile.drawableResId,
                        contentDescription = "Next profile",
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            // Active draggable top card
            val rotation = (offsetX.value / 28f).coerceIn(-16f, 16f)
            val likeAlpha = ((offsetX.value - 30f) / 140f).coerceIn(0f, 1f)
            val passAlpha = ((-offsetX.value - 30f) / 140f).coerceIn(0f, 1f)

            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 8.dp)
                    .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                    .rotate(rotation)
                    .pointerInput(topProfile.id) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                scope.launch {
                                    when {
                                        offsetX.value > 220f -> {
                                            offsetX.animateTo(900f, spring())
                                            onSwipe(topProfile, SwipeAction.LIKED)
                                        }
                                        offsetX.value < -220f -> {
                                            offsetX.animateTo(-900f, spring())
                                            onSwipe(topProfile, SwipeAction.PASSED)
                                        }
                                        else -> {
                                            offsetX.animateTo(0f, spring())
                                        }
                                    }
                                }
                            },
                            onHorizontalDrag = { _, dragAmount ->
                                scope.launch {
                                    offsetX.snapTo(offsetX.value + dragAmount)
                                }
                            },
                        )
                    }
                    .clickable { onOpenDetails(topProfile) }
                    .testTag("swipe_card_${topProfile.id}"),
                shape = RoundedCornerShape(28.dp),
                shadowElevation = 10.dp,
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    ProfilePhotoImage(
                        drawableResId = topProfile.drawableResId,
                        contentDescription = "${topProfile.name}, ${topProfile.age}",
                        modifier = Modifier.fillMaxSize(),
                    )

                    // Top gradient & badges
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Black.copy(alpha = 0.45f), Color.Transparent)
                                )
                            ),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IntentBadge(intent = topProfile.intentEnum, onDarkScrim = true)
                            if (topProfile.isOnline) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.Black.copy(alpha = 0.48f),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .background(OnlineGreen, CircleShape),
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            "Active",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                        )
                                    }
                                }
                            }
                        }

                        IconButton(
                            onClick = { onOpenSafety(topProfile) },
                            modifier = Modifier
                                .background(Color.Black.copy(alpha = 0.40f), CircleShape)
                                .testTag("card_safety_button"),
                        ) {
                            Icon(
                                Icons.Filled.Shield,
                                contentDescription = "Block or report ${topProfile.name}",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }

                    // Swipe feedback stamps
                    androidx.compose.animation.AnimatedVisibility(
                        visible = likeAlpha > 0.1f,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(top = 74.dp, start = 24.dp),
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(3.dp, MaterialTheme.colorScheme.secondary),
                            modifier = Modifier.rotate(-12f),
                        ) {
                            Text(
                                "LIKE",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            )
                        }
                    }

                    androidx.compose.animation.AnimatedVisibility(
                        visible = passAlpha > 0.1f,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 74.dp, end = 24.dp),
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(3.dp, MaterialTheme.colorScheme.error),
                            modifier = Modifier.rotate(12f),
                        ) {
                            Text(
                                "PASS",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            )
                        }
                    }

                    // Bottom dark scrim & profile info
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.55f),
                                        Color.Black.copy(alpha = 0.88f),
                                    )
                                )
                            )
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${topProfile.name}, ${topProfile.age}",
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White,
                            )
                            if (topProfile.isVerified) {
                                Spacer(modifier = Modifier.width(8.dp))
                                VerifiedBlueTick(size = 22.dp)
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.86f),
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${topProfile.city} • ${topProfile.distanceKm} km away",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.90f),
                            )
                        }
                        Text(
                            text = topProfile.bio,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.88f),
                            maxLines = 2,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(top = 4.dp),
                        ) {
                            topProfile.interests.take(3).forEach { tag ->
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.White.copy(alpha = 0.20f),
                                ) {
                                    Text(
                                        tag,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Action Buttons Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DeckActionButton(
                icon = Icons.Filled.Replay,
                contentDescription = "Rewind last swipe",
                tint = Color(0xFFE8A317),
                size = 48.dp,
                enabled = canRewind,
                onClick = onRewind,
                testTag = "action_rewind_button",
            )
            DeckActionButton(
                icon = Icons.Filled.Close,
                contentDescription = "Pass",
                tint = MaterialTheme.colorScheme.error,
                size = 60.dp,
                onClick = {
                    scope.launch {
                        offsetX.animateTo(-900f, spring())
                        onSwipe(topProfile, SwipeAction.PASSED)
                    }
                },
                testTag = "action_pass_button",
            )
            DeckActionButton(
                icon = Icons.Filled.PersonAdd,
                contentDescription = "Send friend request",
                tint = MaterialTheme.colorScheme.secondary,
                size = 54.dp,
                onClick = {
                    scope.launch {
                        offsetX.animateTo(900f, spring())
                        onSwipe(topProfile, SwipeAction.REQUESTED)
                    }
                },
                testTag = "action_request_button",
            )
            DeckActionButton(
                icon = Icons.Filled.Favorite,
                contentDescription = "Like profile",
                tint = Color.White,
                containerColor = MaterialTheme.colorScheme.primary,
                size = 64.dp,
                onClick = {
                    scope.launch {
                        offsetX.animateTo(900f, spring())
                        onSwipe(topProfile, SwipeAction.LIKED)
                    }
                },
                testTag = "action_like_button",
            )
        }
    }
}

@Composable
private fun DeckActionButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    size: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
    testTag: String,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    enabled: Boolean = true,
) {
    Surface(
        modifier = Modifier
            .size(size.coerceAtLeast(48.dp))
            .clip(CircleShape)
            .alpha(if (enabled) 1f else 0.42f)
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag),
        shape = CircleShape,
        color = containerColor,
        shadowElevation = if (enabled) 6.dp else 1.dp,
        border = if (containerColor == MaterialTheme.colorScheme.surface) {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        } else null,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size((size * 0.46f).coerceIn(20.dp, 28.dp)),
            )
        }
    }
}

@Composable
private fun ExploreGridSection(
    profiles: List<ProfileEntity>,
    onLike: (ProfileEntity) -> Unit,
    onRequest: (ProfileEntity) -> Unit,
    onOpenDetails: (ProfileEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 165.dp),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(profiles, key = { it.id }) { profile ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .clickable { onOpenDetails(profile) }
                    .testTag("explore_card_${profile.id}"),
                shape = RoundedCornerShape(22.dp),
                shadowElevation = 4.dp,
                color = MaterialTheme.colorScheme.surface,
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(0.86f),
                    ) {
                        ProfilePhotoImage(
                            drawableResId = profile.drawableResId,
                            contentDescription = "${profile.name}, ${profile.age}",
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(8.dp),
                        ) {
                            IntentBadge(intent = profile.intentEnum, onDarkScrim = true)
                        }
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.80f))
                                    )
                                )
                                .padding(10.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "${profile.name}, ${profile.age}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                )
                                if (profile.isVerified) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    VerifiedBlueTick(size = 15.dp)
                                }
                            }
                            Text(
                                "${profile.city} • ${profile.distanceKm} km",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f),
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        IconButton(onClick = { onRequest(profile) }) {
                            Icon(
                                Icons.Filled.PersonAdd,
                                contentDescription = "Send friend request to ${profile.name}",
                                tint = MaterialTheme.colorScheme.secondary,
                            )
                        }
                        IconButton(onClick = { onLike(profile) }) {
                            Icon(
                                Icons.Filled.Favorite,
                                contentDescription = "Like ${profile.name}",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ProfileDetailSheet(
    profile: ProfileEntity,
    onLike: () -> Unit,
    onRequest: () -> Unit,
    onPass: () -> Unit,
    onSafety: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.95f)
                    .clip(RoundedCornerShape(24.dp)),
            ) {
                ProfilePhotoImage(
                    drawableResId = profile.drawableResId,
                    contentDescription = profile.name,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                ) {
                    IntentBadge(intent = profile.intentEnum, onDarkScrim = true)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "${profile.name}, ${profile.age}",
                            style = MaterialTheme.typography.headlineMedium,
                        )
                        if (profile.isVerified) {
                            Spacer(modifier = Modifier.width(6.dp))
                            VerifiedBlueTick(size = 20.dp)
                        }
                    }
                    Text(
                        "${profile.gender} • ${profile.city} (${profile.distanceKm} km away)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                TextButton(
                    onClick = onSafety,
                    modifier = Modifier.testTag("detail_block_report_button"),
                ) {
                    Icon(Icons.Filled.Shield, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Report", color = MaterialTheme.colorScheme.error)
                }
            }

            Text(profile.bio, style = MaterialTheme.typography.bodyLarge)

            if (profile.promptQuestion.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            profile.promptQuestion,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(profile.promptAnswer, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }

            Text("Interests", style = MaterialTheme.typography.titleMedium)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                profile.interests.forEach { hobby ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                    ) {
                        Text(
                            hobby,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onPass,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text("Pass")
                }
                Button(
                    onClick = onRequest,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text("Add Friend")
                }
                Button(
                    onClick = onLike,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text("Like")
                }
            }
        }
    }
}

@Composable
private fun EmptyDiscoveryState(
    hasFilters: Boolean,
    onResetFilters: () -> Unit,
    onRefreshDeck: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Filled.Refresh,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp),
            )
        }
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = if (hasFilters) "No matches for these filters" else "You've seen everyone nearby!",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (hasFilters) {
                "Try expanding your distance, age range, or clearing interest filters."
            } else {
                "Check back soon or refresh the deck to revisit profiles."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = if (hasFilters) onResetFilters else onRefreshDeck,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .height(50.dp)
                .testTag("empty_reset_deck_button"),
        ) {
            Text(if (hasFilters) "Reset Filters & Refresh" else "Refresh Profiles")
        }
    }
}

@Composable
private fun MatchCelebrationDialog(
    profile: ProfileEntity,
    onSendMessage: () -> Unit,
    onKeepExploring: () -> Unit,
) {
    Dialog(onDismissRequest = onKeepExploring) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .border(4.dp, MaterialTheme.colorScheme.primary, CircleShape)
                        .padding(4.dp)
                        .clip(CircleShape),
                ) {
                    ProfilePhotoImage(
                        drawableResId = profile.drawableResId,
                        contentDescription = profile.name,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Text(
                    text = if (profile.intentEnum == UserIntent.FRIENDS) {
                        "New Friend Connected!"
                    } else {
                        "It's a ChatMate Match!"
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "You and ${profile.name} both connected. Say hello and start a safe conversation.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Button(
                    onClick = onSendMessage,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("match_send_message_button"),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text("Say Hello")
                }
                TextButton(
                    onClick = onKeepExploring,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Keep Exploring")
                }
            }
        }
    }
}
