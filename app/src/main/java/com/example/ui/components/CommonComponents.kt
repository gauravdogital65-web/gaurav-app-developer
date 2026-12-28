package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.UserIntent
import com.example.ui.theme.OnlineGreen
import com.example.ui.theme.VerifiedBlue

@Composable
fun ProfilePhotoImage(
    @DrawableRes drawableResId: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    modelOverride: Any? = null,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(drawableResId)
    } else {
        null
    }
    AsyncImage(
        model = modelOverride ?: drawableResId,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = modifier,
    )
}

@Composable
fun VerifiedBlueTick(
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
    tint: Color = VerifiedBlue,
) {
    Icon(
        imageVector = Icons.Filled.Verified,
        contentDescription = "Photo verified",
        tint = tint,
        modifier = modifier.size(size),
    )
}

@Composable
fun IntentBadge(
    intent: UserIntent,
    modifier: Modifier = Modifier,
    onDarkScrim: Boolean = false,
) {
    val bgColor = when {
        onDarkScrim && intent == UserIntent.FRIENDS -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.90f)
        onDarkScrim && intent == UserIntent.DATING -> MaterialTheme.colorScheme.primary.copy(alpha = 0.90f)
        onDarkScrim -> Color.White.copy(alpha = 0.22f)
        intent == UserIntent.FRIENDS -> MaterialTheme.colorScheme.secondaryContainer
        intent == UserIntent.DATING -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val fgColor = when {
        onDarkScrim -> Color.White
        intent == UserIntent.FRIENDS -> MaterialTheme.colorScheme.onSecondaryContainer
        intent == UserIntent.DATING -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val icon = when (intent) {
        UserIntent.FRIENDS -> Icons.Filled.Group
        else -> Icons.Filled.Favorite
    }

    Surface(
        modifier = modifier,
        color = bgColor,
        shape = RoundedCornerShape(50),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fgColor,
                modifier = Modifier.size(13.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = intent.label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = fgColor,
            )
        }
    }
}

@Composable
fun AvatarWithStatus(
    @DrawableRes drawableResId: Int,
    name: String,
    size: Dp,
    isOnline: Boolean,
    isVerified: Boolean = false,
    modifier: Modifier = Modifier,
    ringColor: Color? = null,
) {
    Box(modifier = modifier.size(size)) {
        val ringModifier = if (ringColor != null) {
            Modifier
                .fillMaxSize()
                .border(2.5.dp, ringColor, CircleShape)
                .padding(3.dp)
                .clip(CircleShape)
        } else {
            Modifier
                .fillMaxSize()
                .clip(CircleShape)
        }
        ProfilePhotoImage(
            drawableResId = drawableResId,
            contentDescription = "$name photo",
            modifier = ringModifier,
        )
        if (isOnline) {
            Box(
                modifier = Modifier
                    .size((size * 0.24f).coerceIn(10.dp, 16.dp))
                    .align(Alignment.BottomEnd)
                    .background(OnlineGreen, CircleShape)
                    .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape),
            )
        } else if (isVerified) {
            Box(
                modifier = Modifier
                    .size((size * 0.30f).coerceIn(16.dp, 20.dp))
                    .align(Alignment.BottomEnd)
                    .background(MaterialTheme.colorScheme.surface, CircleShape)
                    .padding(1.dp),
                contentAlignment = Alignment.Center,
            ) {
                VerifiedBlueTick(size = (size * 0.24f).coerceIn(12.dp, 16.dp))
            }
        }
    }
}

@Composable
fun SelectableInterestChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = if (selected) accentColor else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) accentColor else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            )
        }
    }
}

@Composable
fun ModePillToggle(
    selectedIntent: UserIntent,
    onSelect: (UserIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            listOf(UserIntent.DATING, UserIntent.FRIENDS, UserIntent.BOTH).forEach { mode ->
                val isSelected = selectedIntent == mode
                val activeColor = when (mode) {
                    UserIntent.FRIENDS -> MaterialTheme.colorScheme.secondary
                    else -> MaterialTheme.colorScheme.primary
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isSelected) activeColor else Color.Transparent,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onSelect(mode) },
                ) {
                    Text(
                        text = mode.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }
        }
    }
}
