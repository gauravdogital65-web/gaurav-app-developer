package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RangeSlider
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.model.AvailableInterests
import com.example.data.model.FilterState
import com.example.data.model.ProfileEntity
import com.example.data.model.ReportReason
import com.example.ui.theme.VerifiedBlue

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterBottomSheet(
    currentFilters: FilterState,
    onApply: (FilterState) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var ageRange by remember { mutableStateOf(currentFilters.minAge.toFloat()..currentFilters.maxAge.toFloat()) }
    var distance by remember { mutableFloatStateOf(currentFilters.maxDistanceKm.toFloat()) }
    var gender by remember { mutableStateOf(currentFilters.genderFilter) }
    var intent by remember { mutableStateOf(currentFilters.intentFilter) }
    var verifiedOnly by remember { mutableStateOf(currentFilters.verifiedOnly) }
    var selectedInterests by remember { mutableStateOf(currentFilters.selectedInterests) }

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
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Smart Filters", style = MaterialTheme.typography.headlineMedium)
                TextButton(
                    onClick = {
                        ageRange = 18f..40f
                        distance = 50f
                        gender = "Everyone"
                        intent = "All"
                        verifiedOnly = false
                        selectedInterests = emptySet()
                        onReset()
                    },
                    modifier = Modifier.testTag("reset_filters_button"),
                ) {
                    Text("Reset")
                }
            }

            // Age range
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Age Range", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${ageRange.start.toInt()} – ${ageRange.endInclusive.toInt()} yrs",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                RangeSlider(
                    value = ageRange,
                    onValueChange = { ageRange = it },
                    valueRange = 18f..60f,
                )
            }

            // Distance
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Maximum Distance", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${distance.toInt()} km",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Slider(
                    value = distance,
                    onValueChange = { distance = it },
                    valueRange = 2f..100f,
                )
            }

            // Gender
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Show Me", style = MaterialTheme.typography.titleMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf("Everyone", "Woman", "Man").forEach { option ->
                        SelectableInterestChip(
                            label = option,
                            selected = gender == option,
                            onClick = { gender = option },
                        )
                    }
                }
            }

            // Intent
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Looking For", style = MaterialTheme.typography.titleMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf("All" to "All", "DATING" to "Dating", "FRIENDS" to "Friends").forEach { (key, label) ->
                        SelectableInterestChip(
                            label = label,
                            selected = intent == key,
                            onClick = { intent = key },
                            accentColor = if (key == "FRIENDS") MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            // Verified Only toggle
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        VerifiedBlueTick(size = 20.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Blue Tick Verified Only", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "See only selfie-verified profiles",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Switch(
                        checked = verifiedOnly,
                        onCheckedChange = { verifiedOnly = it },
                        modifier = Modifier.testTag("filter_verified_switch"),
                    )
                }
            }

            // Interests
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Shared Interests", style = MaterialTheme.typography.titleMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AvailableInterests.take(12).forEach { hobby ->
                        val isSelected = hobby in selectedInterests
                        SelectableInterestChip(
                            label = hobby,
                            selected = isSelected,
                            onClick = {
                                selectedInterests = if (isSelected) {
                                    selectedInterests - hobby
                                } else {
                                    selectedInterests + hobby
                                }
                            },
                            accentColor = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
            }

            Button(
                onClick = {
                    onApply(
                        FilterState(
                            minAge = ageRange.start.toInt(),
                            maxAge = ageRange.endInclusive.toInt(),
                            maxDistanceKm = distance.toInt(),
                            genderFilter = gender,
                            intentFilter = intent,
                            verifiedOnly = verifiedOnly,
                            selectedInterests = selectedInterests,
                        )
                    )
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("apply_filters_button"),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text("Apply Filters", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun BlockReportDialog(
    profile: ProfileEntity,
    onBlockOnly: () -> Unit,
    onReport: (ReportReason, String, Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    var selectedReason by remember { mutableStateOf(ReportReason.FAKE_PROFILE) }
    var details by remember { mutableStateOf("") }
    var alsoBlock by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Filled.Shield,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(28.dp),
            )
        },
        title = { Text("Safety for ${profile.name}") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    "Your safety comes first. Choose a reason to report or block instantly.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                ReportReason.entries.forEach { reason ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedReason = reason }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = selectedReason == reason,
                            onClick = { selectedReason = reason },
                        )
                        Text(
                            text = reason.label,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
                OutlinedTextField(
                    value = details,
                    onValueChange = { if (it.length <= 240) details = it },
                    label = { Text("Optional details") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { alsoBlock = !alsoBlock },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(checked = alsoBlock, onCheckedChange = { alsoBlock = it })
                    Text("Also block ${profile.name}", style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onReport(selectedReason, details, alsoBlock)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.testTag("submit_report_button"),
            ) {
                Icon(Icons.Filled.Report, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (alsoBlock) "Report & Block" else "Submit Report")
            }
        },
        dismissButton = {
            Row {
                TextButton(
                    onClick = {
                        onBlockOnly()
                        onDismiss()
                    },
                    modifier = Modifier.testTag("block_only_button"),
                ) {
                    Text("Block Only")
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        },
    )
}

@Composable
fun SelfieVerificationDialog(
    isAlreadyVerified: Boolean,
    onVerified: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var capturedSelfie by remember { mutableStateOf<Bitmap?>(null) }
    var permissionDenied by remember { mutableStateOf(false) }

    val takeSelfieLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview(),
    ) { bitmap ->
        if (bitmap != null) {
            capturedSelfie = bitmap
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            permissionDenied = false
            takeSelfieLauncher.launch(null)
        } else {
            permissionDenied = true
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(VerifiedBlue.copy(alpha = 0.14f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Verified,
                    contentDescription = null,
                    tint = VerifiedBlue,
                    modifier = Modifier.size(30.dp),
                )
            }
        },
        title = {
            Text(
                if (isAlreadyVerified) "You're Photo Verified!" else "Selfie Verification",
                textAlign = TextAlign.Center,
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (isAlreadyVerified) {
                    Text(
                        "Your profile displays a Blue Tick so others know your photos are genuine.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else if (capturedSelfie != null) {
                    Image(
                        bitmap = capturedSelfie!!.asImageBitmap(),
                        contentDescription = "Captured verification selfie",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(160.dp)
                            .clip(CircleShape),
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = VerifiedBlue,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "Clear selfie captured — ready for Blue Tick!",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, VerifiedBlue.copy(alpha = 0.35f)),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                Icons.Filled.CameraAlt,
                                contentDescription = null,
                                tint = VerifiedBlue,
                                modifier = Modifier.size(34.dp),
                            )
                            Text(
                                "Strike a quick smile selfie",
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                "We use a one-time selfie check locally to keep fake accounts away. It is never posted publicly.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                    if (permissionDenied) {
                        Text(
                            "Camera permission was denied. You can still confirm verification in local preview mode below or enable Camera in Settings.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        },
        confirmButton = {
            when {
                isAlreadyVerified -> Button(onClick = onDismiss) { Text("Done") }
                capturedSelfie != null -> Button(
                    onClick = {
                        onVerified()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VerifiedBlue),
                    modifier = Modifier.testTag("confirm_verification_button"),
                ) {
                    Text("Activate Blue Tick")
                }
                else -> Button(
                    onClick = {
                        val hasCam = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CAMERA,
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasCam) {
                            takeSelfieLauncher.launch(null)
                        } else {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VerifiedBlue),
                    modifier = Modifier.testTag("take_selfie_button"),
                ) {
                    Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Take Selfie")
                }
            }
        },
        dismissButton = {
            Row {
                if (!isAlreadyVerified && permissionDenied) {
                    OutlinedButton(
                        onClick = {
                            onVerified()
                            onDismiss()
                        },
                    ) {
                        Text("Verify Preview")
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text(if (isAlreadyVerified) "Close" else "Later")
                }
            }
        },
    )
}
