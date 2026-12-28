package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.R

enum class UserIntent(val label: String, val subtitle: String) {
    DATING("Dating", "Find meaningful romance nearby"),
    FRIENDS("Friends", "Meet hangout buddies & hobby partners"),
    BOTH("Both", "Open to great vibes, friends or more"),
}

enum class AuthMethod(val label: String) {
    MOBILE_OTP("Mobile OTP"),
    EMAIL("Email"),
    GOOGLE("Google"),
    APPLE("Apple"),
}

enum class SwipeAction {
    NONE,
    LIKED,
    PASSED,
    REQUESTED,
}

enum class MessageType {
    TEXT,
    PHOTO,
    VOICE,
    GIF,
}

enum class ReportReason(val label: String) {
    FAKE_PROFILE("Fake profile or impersonation"),
    HARASSMENT("Harassment or abusive behavior"),
    SPAM("Spam or scam attempt"),
    INAPPROPRIATE("Inappropriate photos or bio"),
    UNDERAGE("Safety concern"),
}

@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val age: Int,
    val gender: String,
    val city: String,
    val distanceKm: Int,
    val bio: String,
    val interestsCsv: String,
    val intent: String,
    val photoResKey: String,
    val isVerified: Boolean = false,
    val isOnline: Boolean = false,
    val swipeAction: String = SwipeAction.NONE.name,
    val isMatch: Boolean = false,
    val isIncomingRequest: Boolean = false,
    val isBlocked: Boolean = false,
    val matchedAt: Long = 0L,
    val promptQuestion: String = "",
    val promptAnswer: String = "",
) {
    val interests: List<String>
        get() = interestsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    val intentEnum: UserIntent
        get() = UserIntent.entries.firstOrNull { it.name == intent } ?: UserIntent.BOTH

    val swipeActionEnum: SwipeAction
        get() = SwipeAction.entries.firstOrNull { it.name == swipeAction } ?: SwipeAction.NONE

    val drawableResId: Int
        get() = when (photoResKey) {
            "ananya" -> R.drawable.img_profile_ananya
            "rohan" -> R.drawable.img_profile_rohan
            "meera" -> R.drawable.img_profile_meera
            "kabir" -> R.drawable.img_profile_kabir
            else -> R.drawable.img_profile_ananya
        }
}

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val profileId: String,
    val isFromMe: Boolean,
    val type: String = MessageType.TEXT.name,
    val text: String = "",
    val mediaUri: String = "",
    val voiceDurationSec: Int = 0,
    val gifTag: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isSeen: Boolean = true,
) {
    val messageType: MessageType
        get() = MessageType.entries.firstOrNull { it.name == type } ?: MessageType.TEXT
}

@Entity(tableName = "safety_reports")
data class SafetyReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val profileId: String,
    val profileName: String,
    val reason: String,
    val details: String,
    val createdAt: Long = System.currentTimeMillis(),
)

data class FilterState(
    val minAge: Int = 18,
    val maxAge: Int = 40,
    val maxDistanceKm: Int = 50,
    val genderFilter: String = "Everyone",
    val intentFilter: String = "All",
    val verifiedOnly: Boolean = false,
    val selectedInterests: Set<String> = emptySet(),
) {
    val activeFilterCount: Int
        get() {
            var count = 0
            if (minAge != 18 || maxAge != 40) count++
            if (maxDistanceKm != 50) count++
            if (genderFilter != "Everyone") count++
            if (intentFilter != "All") count++
            if (verifiedOnly) count++
            if (selectedInterests.isNotEmpty()) count++
            return count
        }
}

data class UserProfileState(
    val isLoggedIn: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val authMethod: String = "",
    val contactLabel: String = "",
    val name: String = "",
    val age: Int = 24,
    val gender: String = "Prefer not to say",
    val city: String = "Mumbai",
    val bio: String = "",
    val interests: Set<String> = setOf("Coffee", "Music", "Travel"),
    val intent: UserIntent = UserIntent.BOTH,
    val photoUris: List<String> = emptyList(),
    val isVerified: Boolean = false,
    val hideProfile: Boolean = false,
    val hideOnlineStatus: Boolean = false,
    val showDistance: Boolean = true,
    val verifiedOnlyMessages: Boolean = false,
)

data class GifOption(
    val id: String,
    val label: String,
    val emoji: String,
    val subtitle: String,
    val colorIndex: Int,
)

val AvailableInterests = listOf(
    "Coffee", "Music", "Travel", "Art", "Fitness", "Chai",
    "Movies", "Books", "Photography", "Cooking", "Trekking",
    "Gaming", "Dance", "Pets", "Startups", "Road Trips",
)

val AvailableCities = listOf(
    "Mumbai", "Bengaluru", "Delhi NCR", "Pune", "Hyderabad",
    "Jaipur", "Chandigarh", "Kolkata", "Chennai", "Goa",
)

val AvailableGifs = listOf(
    GifOption("wave", "Hey there!", "👋", "Warm hello", 0),
    GifOption("coffee", "Coffee soon?", "☕", "Let's catch up", 1),
    GifOption("spark", "Awesome vibe!", "✨", "Good energy", 2),
    GifOption("laugh", "Haha too good!", "😄", "Made my day", 3),
    GifOption("music", "Love that song!", "🎧", "Great taste", 4),
    GifOption("chai", "Chai pe charcha", "🫖", "Classic invite", 5),
)
