package com.example.data.repository

import com.example.data.local.MilapDao
import com.example.data.local.MilapDatabase
import com.example.data.local.SessionPreferences
import com.example.data.model.MessageEntity
import com.example.data.model.MessageType
import com.example.data.model.ProfileEntity
import com.example.data.model.ReportReason
import com.example.data.model.SafetyReportEntity
import com.example.data.model.SwipeAction
import com.example.data.model.UserIntent
import com.example.data.model.UserProfileState
import kotlinx.coroutines.flow.Flow

class MilapRepository(
    private val dao: MilapDao,
    private val prefs: SessionPreferences,
) {
    val userState: Flow<UserProfileState> = prefs.userState
    val activeProfiles: Flow<List<ProfileEntity>> = dao.observeActiveProfiles()
    val matches: Flow<List<ProfileEntity>> = dao.observeMatches()
    val incomingRequests: Flow<List<ProfileEntity>> = dao.observeIncomingRequests()
    val blockedProfiles: Flow<List<ProfileEntity>> = dao.observeBlockedProfiles()
    val allMessages: Flow<List<MessageEntity>> = dao.observeAllMessages()
    val reports: Flow<List<SafetyReportEntity>> = dao.observeReports()

    suspend fun ensureSeeded() {
        if (dao.getProfileCount() == 0) {
            dao.insertProfiles(MilapDatabase.initialProfiles)
            MilapDatabase.initialMessages.forEach { dao.insertMessage(it) }
        }
    }

    fun observeProfile(profileId: String): Flow<ProfileEntity?> = dao.observeProfileById(profileId)

    fun observeMessages(profileId: String): Flow<List<MessageEntity>> =
        dao.observeMessagesForProfile(profileId)

    suspend fun saveLogin(method: String, contactLabel: String) =
        prefs.saveLogin(method, contactLabel)

    suspend fun saveProfile(
        name: String,
        age: Int,
        gender: String,
        city: String,
        bio: String,
        interests: Set<String>,
        intent: UserIntent,
        photoUris: List<String>,
        markOnboardingComplete: Boolean = false,
    ) = prefs.saveProfile(
        name = name,
        age = age,
        gender = gender,
        city = city,
        bio = bio,
        interests = interests,
        intent = intent,
        photoUris = photoUris,
        markOnboardingComplete = markOnboardingComplete,
    )

    suspend fun setVerified(verified: Boolean) = prefs.setVerified(verified)

    suspend fun updatePrivacy(
        hideProfile: Boolean? = null,
        hideOnlineStatus: Boolean? = null,
        showDistance: Boolean? = null,
        verifiedOnlyMessages: Boolean? = null,
    ) = prefs.updatePrivacy(hideProfile, hideOnlineStatus, showDistance, verifiedOnlyMessages)

    suspend fun updateIntent(intent: UserIntent) = prefs.updateIntent(intent)

    suspend fun signOut() = prefs.signOut()

    suspend fun swipeProfile(profile: ProfileEntity, action: SwipeAction): Boolean {
        val becomesMatch = (action == SwipeAction.LIKED || action == SwipeAction.REQUESTED) &&
            (profile.isIncomingRequest || profile.id == "p_rohan")
        val now = if (becomesMatch) System.currentTimeMillis() else 0L
        dao.updateSwipe(profile.id, action.name, becomesMatch, now)
        if (becomesMatch) {
            dao.insertMessage(
                MessageEntity(
                    profileId = profile.id,
                    isFromMe = false,
                    type = MessageType.TEXT.name,
                    text = if (profile.intentEnum == UserIntent.FRIENDS) {
                        "Hey! Glad we connected as friends. What's your favorite hangout spot?"
                    } else {
                        "Yay, it's a match! Great to connect with you."
                    },
                    timestamp = System.currentTimeMillis(),
                )
            )
        }
        return becomesMatch
    }

    suspend fun rewindProfile(profileId: String) {
        dao.updateSwipe(profileId, SwipeAction.NONE.name, false, 0L)
    }

    suspend fun resetDiscoveryDeck() = dao.resetDiscoveryDeck()

    suspend fun acceptRequest(profileId: String) {
        dao.acceptRequest(profileId, System.currentTimeMillis())
        dao.insertMessage(
            MessageEntity(
                profileId = profileId,
                isFromMe = false,
                type = MessageType.TEXT.name,
                text = "Thanks for accepting! Say hi whenever you're free.",
                timestamp = System.currentTimeMillis(),
            )
        )
    }

    suspend fun declineRequest(profileId: String) = dao.declineRequest(profileId)

    suspend fun sendTextMessage(profileId: String, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        dao.insertMessage(
            MessageEntity(
                profileId = profileId,
                isFromMe = true,
                type = MessageType.TEXT.name,
                text = clean,
                timestamp = System.currentTimeMillis(),
            )
        )
    }

    suspend fun sendPhotoMessage(profileId: String, uriString: String, caption: String = "") {
        dao.insertMessage(
            MessageEntity(
                profileId = profileId,
                isFromMe = true,
                type = MessageType.PHOTO.name,
                mediaUri = uriString,
                text = caption.trim(),
                timestamp = System.currentTimeMillis(),
            )
        )
    }

    suspend fun sendVoiceMessage(profileId: String, filePath: String, durationSec: Int) {
        dao.insertMessage(
            MessageEntity(
                profileId = profileId,
                isFromMe = true,
                type = MessageType.VOICE.name,
                mediaUri = filePath,
                voiceDurationSec = durationSec.coerceAtLeast(1),
                text = "Voice note",
                timestamp = System.currentTimeMillis(),
            )
        )
    }

    suspend fun sendGifMessage(profileId: String, gifTag: String, label: String) {
        dao.insertMessage(
            MessageEntity(
                profileId = profileId,
                isFromMe = true,
                type = MessageType.GIF.name,
                gifTag = gifTag,
                text = label,
                timestamp = System.currentTimeMillis(),
            )
        )
    }

    suspend fun blockProfile(profileId: String) = dao.setBlocked(profileId, true)

    suspend fun unblockProfile(profileId: String) = dao.setBlocked(profileId, false)

    suspend fun reportProfile(
        profile: ProfileEntity,
        reason: ReportReason,
        details: String,
        alsoBlock: Boolean,
    ) {
        dao.insertReport(
            SafetyReportEntity(
                profileId = profile.id,
                profileName = profile.name,
                reason = reason.label,
                details = details.trim(),
            )
        )
        if (alsoBlock) {
            dao.setBlocked(profile.id, true)
        }
    }
}
