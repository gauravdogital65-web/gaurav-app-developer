package com.example.ui.onboarding

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AuthMethod
import com.example.data.model.AvailableCities
import com.example.data.model.AvailableInterests
import com.example.data.model.UserIntent
import com.example.data.model.UserProfileState
import com.example.ui.components.ProfilePhotoImage
import com.example.ui.components.SelectableInterestChip
import kotlin.math.roundToInt

private enum class OnboardingStep { LOGIN, PROFILE_DETAILS, INTENT_SELECT }

@Composable
fun OnboardingScreen(
    userState: UserProfileState,
    onLoginComplete: (AuthMethod, String) -> Unit,
    onProfileComplete: (
        name: String,
        age: Int,
        gender: String,
        city: String,
        bio: String,
        interests: Set<String>,
        intent: UserIntent,
        photoUris: List<String>,
    ) -> Unit,
) {
    var step by remember(userState.isLoggedIn) {
        mutableStateOf(
            if (userState.isLoggedIn) OnboardingStep.PROFILE_DETAILS else OnboardingStep.LOGIN
        )
    }

    var name by remember { mutableStateOf(userState.name) }
    var age by remember { mutableFloatStateOf(userState.age.toFloat().coerceIn(18f, 60f)) }
    var gender by remember { mutableStateOf(userState.gender) }
    var city by remember { mutableStateOf(userState.city) }
    var bio by remember { mutableStateOf(userState.bio) }
    var selectedInterests by remember { mutableStateOf(userState.interests) }
    var selectedIntent by remember { mutableStateOf(userState.intent) }
    var photoUris by remember { mutableStateOf(userState.photoUris) }

    BackHandler(enabled = step != OnboardingStep.LOGIN) {
        step = when (step) {
            OnboardingStep.INTENT_SELECT -> OnboardingStep.PROFILE_DETAILS
            OnboardingStep.PROFILE_DETAILS -> OnboardingStep.LOGIN
            OnboardingStep.LOGIN -> OnboardingStep.LOGIN
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f),
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.25f),
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp),
        ) {
            AnimatedContent(
                targetState = step,
                label = "onboarding_step",
            ) { currentStep ->
                when (currentStep) {
                    OnboardingStep.LOGIN -> LoginStep(
                        onAuthenticated = { method, contact ->
                            onLoginComplete(method, contact)
                            step = OnboardingStep.PROFILE_DETAILS
                        }
                    )

                    OnboardingStep.PROFILE_DETAILS -> ProfileSetupStep(
                        name = name,
                        onNameChange = { name = it },
                        age = age,
                        onAgeChange = { age = it },
                        gender = gender,
                        onGenderChange = { gender = it },
                        city = city,
                        onCityChange = { city = it },
                        bio = bio,
                        onBioChange = { bio = it },
                        selectedInterests = selectedInterests,
                        onToggleInterest = { hobby ->
                            selectedInterests = if (hobby in selectedInterests) {
                                selectedInterests - hobby
                            } else if (selectedInterests.size < 8) {
                                selectedInterests + hobby
                            } else selectedInterests
                        },
                        photoUris = photoUris,
                        onAddPhoto = { uri -> photoUris = (photoUris + uri).take(4) },
                        onBack = { step = OnboardingStep.LOGIN },
                        onNext = { step = OnboardingStep.INTENT_SELECT },
                    )

                    OnboardingStep.INTENT_SELECT -> IntentStep(
                        selectedIntent = selectedIntent,
                        onSelectIntent = { selectedIntent = it },
                        onBack = { step = OnboardingStep.PROFILE_DETAILS },
                        onFinish = {
                            onProfileComplete(
                                name,
                                age.roundToInt(),
                                gender,
                                city,
                                bio,
                                selectedInterests,
                                selectedIntent,
                                photoUris,
                            )
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun LoginStep(
    onAuthenticated: (AuthMethod, String) -> Unit,
) {
    var activeInputMode by remember { mutableStateOf<AuthMethod?>(null) }
    var phoneNumber by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }
    var otpSent by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Spacer(modifier = Modifier.height(6.dp))

        // Overlapping editorial photo collage hero
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier
                    .size(width = 132.dp, height = 172.dp)
                    .align(Alignment.CenterStart)
                    .padding(start = 16.dp, top = 16.dp),
                shape = RoundedCornerShape(24.dp),
                shadowElevation = 6.dp,
            ) {
                ProfilePhotoImage(
                    drawableResId = R.drawable.img_profile_rohan,
                    contentDescription = "Community member",
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Surface(
                modifier = Modifier
                    .size(width = 132.dp, height = 172.dp)
                    .align(Alignment.CenterEnd)
                    .padding(end = 16.dp, top = 16.dp),
                shape = RoundedCornerShape(24.dp),
                shadowElevation = 6.dp,
            ) {
                ProfilePhotoImage(
                    drawableResId = R.drawable.img_profile_kabir,
                    contentDescription = "Community member",
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Surface(
                modifier = Modifier
                    .size(width = 148.dp, height = 196.dp)
                    .align(Alignment.Center)
                    .border(3.dp, MaterialTheme.colorScheme.background, RoundedCornerShape(28.dp)),
                shape = RoundedCornerShape(28.dp),
                shadowElevation = 12.dp,
            ) {
                ProfilePhotoImage(
                    drawableResId = R.drawable.img_profile_ananya,
                    contentDescription = "Featured verified profile",
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    shadowElevation = 4.dp,
                    modifier = Modifier.size(44.dp),
                ) {
                    ProfilePhotoImage(
                        drawableResId = R.drawable.img_icon_chatmate,
                        contentDescription = "ChatMate logo",
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Text(
                    text = "ChatMate",
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Text(
                text = "Meet verified people for friendship or dating",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }

        // Honest local preview pill
        Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Filled.Shield,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Local preview • Data stays private on this device",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        when (activeInputMode) {
            AuthMethod.MOBILE_OTP -> {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = {
                                activeInputMode = null
                                otpSent = false
                                errorText = null
                            }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                            }
                            Text("Mobile OTP Login", style = MaterialTheme.typography.titleMedium)
                        }
                        OutlinedTextField(
                            value = phoneNumber,
                            onValueChange = {
                                phoneNumber = it.filter { ch -> ch.isDigit() }.take(10)
                                errorText = null
                            },
                            label = { Text("10-digit mobile number") },
                            prefix = { Text("+91 ") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("phone_input"),
                        )
                        if (otpSent) {
                            OutlinedTextField(
                                value = otpCode,
                                onValueChange = {
                                    otpCode = it.filter { ch -> ch.isDigit() }.take(6)
                                    errorText = null
                                },
                                label = { Text("Enter 6-digit OTP") },
                                supportingText = { Text("Preview code: 123456") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("otp_input"),
                            )
                        }
                        errorText?.let {
                            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        }
                        Button(
                            onClick = {
                                if (!otpSent) {
                                    if (phoneNumber.length < 10) {
                                        errorText = "Please enter a valid 10-digit number"
                                    } else {
                                        otpSent = true
                                        otpCode = "123456"
                                    }
                                } else {
                                    if (otpCode.length < 4) {
                                        errorText = "Enter the verification code"
                                    } else {
                                        onAuthenticated(AuthMethod.MOBILE_OTP, "+91 $phoneNumber")
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("verify_otp_button"),
                            shape = RoundedCornerShape(16.dp),
                        ) {
                            Text(if (!otpSent) "Send OTP" else "Verify & Continue")
                        }
                    }
                }
            }

            AuthMethod.EMAIL -> {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = {
                                activeInputMode = null
                                errorText = null
                            }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                            }
                            Text("Email Login", style = MaterialTheme.typography.titleMedium)
                        }
                        OutlinedTextField(
                            value = email,
                            onValueChange = {
                                email = it
                                errorText = null
                            },
                            label = { Text("Email address") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("email_input"),
                        )
                        errorText?.let {
                            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        }
                        Button(
                            onClick = {
                                if (!email.contains("@") || email.length < 5) {
                                    errorText = "Please enter a valid email address"
                                } else {
                                    onAuthenticated(AuthMethod.EMAIL, email.trim())
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("email_continue_button"),
                            shape = RoundedCornerShape(16.dp),
                        ) {
                            Text("Continue with Email")
                        }
                    }
                }
            }

            else -> {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Button(
                        onClick = { activeInputMode = AuthMethod.MOBILE_OTP },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("login_mobile_button"),
                        shape = RoundedCornerShape(18.dp),
                    ) {
                        Icon(Icons.Filled.PhoneAndroid, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Continue with Mobile OTP", style = MaterialTheme.typography.titleSmall)
                    }

                    OutlinedButton(
                        onClick = { activeInputMode = AuthMethod.EMAIL },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("login_email_button"),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    ) {
                        Icon(Icons.Filled.Email, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Continue with Email", style = MaterialTheme.typography.titleSmall)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        HorizontalDivider(modifier = Modifier.weight(1f))
                        Text(
                            "OR",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        HorizontalDivider(modifier = Modifier.weight(1f))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onAuthenticated(AuthMethod.GOOGLE, "Google Account") }
                                .testTag("login_google_button"),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    Icons.Filled.Public,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Google", style = MaterialTheme.typography.titleSmall)
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onAuthenticated(AuthMethod.APPLE, "Apple ID") }
                                .testTag("login_apple_button"),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.onBackground,
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    "Apple",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.background,
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "By continuing, you agree to keep ChatMate respectful and safe. Zero phone numbers are shared in chats.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfileSetupStep(
    name: String,
    onNameChange: (String) -> Unit,
    age: Float,
    onAgeChange: (Float) -> Unit,
    gender: String,
    onGenderChange: (String) -> Unit,
    city: String,
    onCityChange: (String) -> Unit,
    bio: String,
    onBioChange: (String) -> Unit,
    selectedInterests: Set<String>,
    onToggleInterest: (String) -> Unit,
    photoUris: List<String>,
    onAddPhoto: (String) -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit,
) {
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri: Uri? ->
        uri?.let { onAddPhoto(it.toString()) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Step 1 of 2", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                Text("Build your profile", style = MaterialTheme.typography.headlineMedium)
            }
        }

        // Photo Upload Row (Zero-permission Android Photo Picker)
        Text("Your Photos", style = MaterialTheme.typography.titleMedium)
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            for (index in 0..2) {
                val uri = photoUris.getOrNull(index)
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(110.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .testTag("add_photo_slot_$index"),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    if (uri != null) {
                        AsyncImage(
                            model = uri,
                            contentDescription = "Selected photo ${index + 1}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                Icons.Filled.AddAPhoto,
                                contentDescription = "Add photo",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp),
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                if (index == 0) "Main" else "Add",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        OutlinedTextField(
            value = name,
            onValueChange = { if (it.length <= 30) onNameChange(it) },
            label = { Text("First name") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("profile_name_input"),
        )

        // Age slider
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Age", style = MaterialTheme.typography.titleMedium)
                Text(
                    "${age.roundToInt()} years",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Slider(
                value = age,
                onValueChange = onAgeChange,
                valueRange = 18f..60f,
            )
        }

        // Gender
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Gender", style = MaterialTheme.typography.titleMedium)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf("Woman", "Man", "Non-binary", "Prefer not to say").forEach { option ->
                    SelectableInterestChip(
                        label = option,
                        selected = gender == option,
                        onClick = { onGenderChange(option) },
                    )
                }
            }
        }

        // City selector
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("City", style = MaterialTheme.typography.titleMedium)
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AvailableCities.forEach { option ->
                    SelectableInterestChip(
                        label = option,
                        selected = city == option,
                        onClick = { onCityChange(option) },
                    )
                }
            }
        }

        OutlinedTextField(
            value = bio,
            onValueChange = { if (it.length <= 220) onBioChange(it) },
            label = { Text("Short bio") },
            placeholder = { Text("Share what makes your weekends fun...") },
            minLines = 2,
            maxLines = 4,
            supportingText = { Text("${bio.length}/220") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("profile_bio_input"),
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Interests & Hobbies (pick up to 8)", style = MaterialTheme.typography.titleMedium)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AvailableInterests.forEach { hobby ->
                    SelectableInterestChip(
                        label = hobby,
                        selected = hobby in selectedInterests,
                        onClick = { onToggleInterest(hobby) },
                        accentColor = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
        }

        Button(
            onClick = onNext,
            enabled = name.trim().length >= 2,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("profile_next_button"),
            shape = RoundedCornerShape(18.dp),
        ) {
            Text("Next: Choose Your Vibe", style = MaterialTheme.typography.titleSmall)
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun IntentStep(
    selectedIntent: UserIntent,
    onSelectIntent: (UserIntent) -> Unit,
    onBack: () -> Unit,
    onFinish: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Column {
                Text("Step 2 of 2", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                Text("What brings you to ChatMate?", style = MaterialTheme.typography.headlineMedium)
            }
        }

        Text(
            "You can switch this anytime from Discover or your Profile.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        val options = listOf(
            Triple(UserIntent.DATING, Icons.Filled.Favorite, MaterialTheme.colorScheme.primary),
            Triple(UserIntent.FRIENDS, Icons.Filled.Group, MaterialTheme.colorScheme.secondary),
            Triple(UserIntent.BOTH, Icons.Filled.AutoAwesome, MaterialTheme.colorScheme.tertiary),
        )

        options.forEach { (intent, icon, accent) ->
            val isSelected = selectedIntent == intent
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .clickable { onSelectIntent(intent) }
                    .testTag("intent_card_${intent.name.lowercase()}"),
                shape = RoundedCornerShape(24.dp),
                color = if (isSelected) accent.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) accent else MaterialTheme.colorScheme.outlineVariant,
                ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .background(accent.copy(alpha = if (isSelected) 0.22f else 0.12f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(26.dp))
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(intent.label, style = MaterialTheme.typography.titleLarge)
                        Text(
                            intent.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(accent, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.Check, contentDescription = "Selected", tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = onFinish,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (selectedIntent == UserIntent.FRIENDS) {
                    MaterialTheme.colorScheme.secondary
                } else {
                    MaterialTheme.colorScheme.primary
                }
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("start_exploring_button"),
            shape = RoundedCornerShape(18.dp),
        ) {
            Text("Start Exploring", style = MaterialTheme.typography.titleMedium)
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}
