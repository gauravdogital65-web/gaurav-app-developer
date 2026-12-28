package com.example.ui.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.AvailableCities
import com.example.data.model.AvailableInterests
import com.example.data.model.ProfileEntity
import com.example.data.model.SafetyReportEntity
import com.example.data.model.UserIntent
import com.example.data.model.UserProfileState
import com.example.ui.components.IntentBadge
import com.example.ui.components.ModePillToggle
import com.example.ui.components.ProfilePhotoImage
import com.example.ui.components.SelectableInterestChip
import com.example.ui.components.SelfieVerificationDialog
import com.example.ui.components.VerifiedBlueTick
import com.example.ui.theme.VerifiedBlue
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    userState: UserProfileState,
    blockedProfiles: List<ProfileEntity>,
    safetyReports: List<SafetyReportEntity>,
    onUpdateProfile: (
        name: String,
        age: Int,
        gender: String,
        city: String,
        bio: String,
        interests: Set<String>,
        intent: UserIntent,
        photoUris: List<String>,
    ) -> Unit,
    onIntentChange: (UserIntent) -> Unit,
    onSetVerified: (Boolean) -> Unit,
    onUpdatePrivacy: (
        hideProfile: Boolean?,
        hideOnlineStatus: Boolean?,
        showDistance: Boolean?,
        verifiedOnlyMessages: Boolean?,
    ) -> Unit,
    onUnblock: (ProfileEntity) -> Unit,
    onSignOut: () -> Unit,
) {
    var showVerifyDialog by remember { mutableStateOf(false) }
    var showEditSheet by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri: Uri? ->
        if (uri != null) {
            onUpdateProfile(
                userState.name,
                userState.age,
                userState.gender,
                userState.city,
                userState.bio,
                userState.interests,
                userState.intent,
                (listOf(uri.toString()) + userState.photoUris).distinct().take(4),
            )
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Profile Header Card
        item {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 2.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(contentAlignment = Alignment.BottomEnd) {
                        val mainPhoto = userState.photoUris.firstOrNull()
                        Box(
                            modifier = Modifier
                                .size(104.dp)
                                .border(
                                    3.dp,
                                    if (userState.isVerified) VerifiedBlue else MaterialTheme.colorScheme.primary,
                                    CircleShape,
                                )
                                .padding(4.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .clickable {
                                    photoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (mainPhoto != null) {
                                AsyncImage(
                                    model = mainPhoto,
                                    contentDescription = "Your profile photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                Icon(
                                    Icons.Filled.Person,
                                    contentDescription = "Add profile photo",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(46.dp),
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .clickable {
                                    photoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Filled.AddAPhoto,
                                    contentDescription = "Change photo",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${userState.name.ifBlank { "Explorer" }}, ${userState.age}",
                            style = MaterialTheme.typography.headlineMedium,
                        )
                        if (userState.isVerified) {
                            Spacer(modifier = Modifier.width(6.dp))
                            VerifiedBlueTick(size = 22.dp)
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "${userState.city} • ${userState.authMethod.ifBlank { "Local Account" }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    if (userState.bio.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            userState.bio,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        IntentBadge(intent = userState.intent)
                        userState.interests.take(4).forEach { hobby ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                            ) {
                                Text(
                                    hobby,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    ModePillToggle(
                        selectedIntent = userState.intent,
                        onSelect = onIntentChange,
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedButton(
                        onClick = { showEditSheet = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("edit_profile_button"),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Edit Profile & Interests")
                    }
                }
            }
        }

        // Photo Verification (Blue Tick) Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .clickable { showVerifyDialog = true }
                    .testTag("selfie_verification_card"),
                shape = RoundedCornerShape(22.dp),
                color = if (userState.isVerified) {
                    VerifiedBlue.copy(alpha = 0.10f)
                } else {
                    MaterialTheme.colorScheme.surface
                },
                border = BorderStroke(
                    1.dp,
                    if (userState.isVerified) VerifiedBlue.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant,
                ),
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(VerifiedBlue.copy(alpha = 0.16f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            if (userState.isVerified) Icons.Filled.CheckCircle else Icons.Filled.Verified,
                            contentDescription = null,
                            tint = VerifiedBlue,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (userState.isVerified) "Photo Verified (Blue Tick Active)" else "Get Selfie Verified (Blue Tick)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            if (userState.isVerified) {
                                "Others can trust your profile photos are real."
                            } else {
                                "Take a quick selfie to stop fake accounts & boost trust."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    TextButton(onClick = { showVerifyDialog = true }) {
                        Text(if (userState.isVerified) "View" else "Verify", color = VerifiedBlue)
                    }
                }
            }
        }

        // Privacy Controls Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Privacy & Visibility Controls", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    PrivacySwitchRow(
                        icon = Icons.Filled.VisibilityOff,
                        title = "Hide My Profile (Incognito)",
                        subtitle = "Pause appearing in discovery feed",
                        checked = userState.hideProfile,
                        onCheckedChange = { onUpdatePrivacy(it, null, null, null) },
                        testTag = "privacy_hide_profile_switch",
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    PrivacySwitchRow(
                        icon = Icons.Filled.Shield,
                        title = "Hide Online Status",
                        subtitle = "Don't show active green dot in chats",
                        checked = userState.hideOnlineStatus,
                        onCheckedChange = { onUpdatePrivacy(null, it, null, null) },
                        testTag = "privacy_hide_online_switch",
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    PrivacySwitchRow(
                        icon = Icons.Filled.LocationOn,
                        title = "Show Distance",
                        subtitle = "Display approximate km range on profile",
                        checked = userState.showDistance,
                        onCheckedChange = { onUpdatePrivacy(null, null, it, null) },
                        testTag = "privacy_show_distance_switch",
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    PrivacySwitchRow(
                        icon = Icons.Filled.Verified,
                        title = "Verified-Only Requests",
                        subtitle = "Accept messages only from Blue Tick accounts",
                        checked = userState.verifiedOnlyMessages,
                        onCheckedChange = { onUpdatePrivacy(null, null, null, it) },
                        testTag = "privacy_verified_only_switch",
                    )
                }
            }
        }

        // Blocked Users Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Block, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Blocked Users (${blockedProfiles.size})", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    if (blockedProfiles.isEmpty()) {
                        Text(
                            "No one is blocked. You can block or report anytime from a profile or chat.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        blockedProfiles.forEach { profile ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                ProfilePhotoImage(
                                    drawableResId = profile.drawableResId,
                                    contentDescription = profile.name,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape),
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    "${profile.name}, ${profile.city}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f),
                                )
                                TextButton(onClick = { onUnblock(profile) }) {
                                    Text("Unblock")
                                }
                            }
                        }
                    }
                    if (safetyReports.isNotEmpty()) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Report, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "${safetyReports.size} safety report(s) saved locally",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        // Sign Out
        item {
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_out_button"),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sign Out", color = MaterialTheme.colorScheme.error)
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showVerifyDialog) {
        SelfieVerificationDialog(
            isAlreadyVerified = userState.isVerified,
            onVerified = { onSetVerified(true) },
            onDismiss = { showVerifyDialog = false },
        )
    }

    if (showEditSheet) {
        EditProfileSheet(
            userState = userState,
            onSave = { name, age, gender, city, bio, interests ->
                onUpdateProfile(name, age, gender, city, bio, interests, userState.intent, userState.photoUris)
                showEditSheet = false
            },
            onDismiss = { showEditSheet = false },
        )
    }
}

@Composable
private fun PrivacySwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun EditProfileSheet(
    userState: UserProfileState,
    onSave: (String, Int, String, String, String, Set<String>) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(userState.name) }
    var age by remember { mutableFloatStateOf(userState.age.toFloat()) }
    var gender by remember { mutableStateOf(userState.gender) }
    var city by remember { mutableStateOf(userState.city) }
    var bio by remember { mutableStateOf(userState.bio) }
    var interests by remember { mutableStateOf(userState.interests) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text("Edit Profile", style = MaterialTheme.typography.headlineMedium)
            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 30) name = it },
                label = { Text("Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Age", style = MaterialTheme.typography.titleSmall)
                    Text("${age.roundToInt()} yrs", color = MaterialTheme.colorScheme.primary)
                }
                Slider(value = age, onValueChange = { age = it }, valueRange = 18f..60f)
            }
            Text("City", style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AvailableCities.forEach { option ->
                    SelectableInterestChip(
                        label = option,
                        selected = city == option,
                        onClick = { city = option },
                    )
                }
            }
            OutlinedTextField(
                value = bio,
                onValueChange = { if (it.length <= 220) bio = it },
                label = { Text("Bio") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth(),
            )
            Text("Interests", style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AvailableInterests.forEach { hobby ->
                    SelectableInterestChip(
                        label = hobby,
                        selected = hobby in interests,
                        onClick = {
                            interests = if (hobby in interests) interests - hobby else interests + hobby
                        },
                        accentColor = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
            Button(
                onClick = { onSave(name, age.roundToInt(), gender, city, bio, interests) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_profile_button"),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text("Save Changes")
            }
        }
    }
}
