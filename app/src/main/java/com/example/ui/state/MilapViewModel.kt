package com.example.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.MilapDatabase
import com.example.data.local.SessionPreferences
import com.example.data.model.AuthMethod
import com.example.data.model.FilterState
import com.example.data.model.MessageEntity
import com.example.data.model.ProfileEntity
import com.example.data.model.ReportReason
import com.example.data.model.SafetyReportEntity
import com.example.data.model.SwipeAction
import com.example.data.model.UserIntent
import com.example.data.model.UserProfileState
import com.example.data.repository.MilapRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class DiscoverViewMode { SWIPE, EXPLORE }

class MilapViewModel @JvmOverloads constructor(
    application: Application,
) : AndroidViewModel(application) {

    private val repository: MilapRepository = MilapRepository(
        dao = MilapDatabase.getDatabase(application).milapDao(),
        prefs = SessionPreferences(application),
    )

    private val _filterState = MutableStateFlow(FilterState())
    val filterState: StateFlow<FilterState> = _filterState.asStateFlow()

    private val _discoverMode = MutableStateFlow(DiscoverViewMode.SWIPE)
    val discoverMode: StateFlow<DiscoverViewMode> = _discoverMode.asStateFlow()

    private val _justMatchedProfile = MutableStateFlow<ProfileEntity?>(null)
    val justMatchedProfile: StateFlow<ProfileEntity?> = _justMatchedProfile.asStateFlow()

    private val _lastSwipedProfileId = MutableStateFlow<String?>(null)
    val lastSwipedProfileId: StateFlow<String?> = _lastSwipedProfileId.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    val userState: StateFlow<UserProfileState> = repository.userState
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UserProfileState())

    private val allActiveProfiles: StateFlow<List<ProfileEntity>> = repository.activeProfiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val discoveryProfiles: StateFlow<List<ProfileEntity>> = combine(
        allActiveProfiles,
        _filterState,
    ) { profiles, filters ->
        profiles.filter { profile ->
            val notSwiped = profile.swipeActionEnum == SwipeAction.NONE && !profile.isMatch
            val ageOk = profile.age in filters.minAge..filters.maxAge
            val distOk = profile.distanceKm <= filters.maxDistanceKm
            val genderOk = filters.genderFilter == "Everyone" ||
                profile.gender.equals(filters.genderFilter, ignoreCase = true)
            val intentOk = filters.intentFilter == "All" ||
                profile.intent == UserIntent.BOTH.name ||
                profile.intent.equals(filters.intentFilter, ignoreCase = true)
            val verifiedOk = !filters.verifiedOnly || profile.isVerified
            val interestOk = filters.selectedInterests.isEmpty() ||
                profile.interests.any { it in filters.selectedInterests }
            notSwiped && ageOk && distOk && genderOk && intentOk && verifiedOk && interestOk
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val matches: StateFlow<List<ProfileEntity>> = repository.matches
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val incomingRequests: StateFlow<List<ProfileEntity>> = repository.incomingRequests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val blockedProfiles: StateFlow<List<ProfileEntity>> = repository.blockedProfiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val latestMessagesByProfile: StateFlow<Map<String, MessageEntity>> = repository.allMessages
        .combine(repository.matches) { messages, _ ->
            messages.groupBy { it.profileId }.mapValues { (_, list) ->
                list.maxByOrNull { it.timestamp }!!
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyMap())

    val safetyReports: StateFlow<List<SafetyReportEntity>> = repository.reports
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun observeProfile(profileId: String): Flow<ProfileEntity?> = repository.observeProfile(profileId)

    fun observeMessages(profileId: String): Flow<List<MessageEntity>> =
        repository.observeMessages(profileId)

    fun completeLogin(method: AuthMethod, contactLabel: String) {
        viewModelScope.launch {
            repository.saveLogin(method.label, contactLabel)
        }
    }

    fun completeOnboardingProfile(
        name: String,
        age: Int,
        gender: String,
        city: String,
        bio: String,
        interests: Set<String>,
        intent: UserIntent,
        photoUris: List<String>,
    ) {
        viewModelScope.launch {
            repository.saveProfile(
                name = name.trim().ifBlank { "Explorer" },
                age = age.coerceIn(18, 70),
                gender = gender,
                city = city,
                bio = bio.trim(),
                interests = interests,
                intent = intent,
                photoUris = photoUris,
                markOnboardingComplete = true,
            )
            // Keep initial intent filter aligned softly with user's choice
            _filterState.value = _filterState.value.copy(
                intentFilter = if (intent == UserIntent.BOTH) "All" else intent.name
            )
        }
    }

    fun updateProfile(
        name: String,
        age: Int,
        gender: String,
        city: String,
        bio: String,
        interests: Set<String>,
        intent: UserIntent,
        photoUris: List<String>,
    ) {
        viewModelScope.launch {
            repository.saveProfile(
                name = name.trim().ifBlank { "Explorer" },
                age = age.coerceIn(18, 70),
                gender = gender,
                city = city,
                bio = bio.trim(),
                interests = interests,
                intent = intent,
                photoUris = photoUris,
                markOnboardingComplete = true,
            )
            showMessage("Profile saved")
        }
    }

    fun updateIntentQuick(intent: UserIntent) {
        viewModelScope.launch {
            repository.updateIntent(intent)
            _filterState.value = _filterState.value.copy(
                intentFilter = if (intent == UserIntent.BOTH) "All" else intent.name
            )
        }
    }

    fun setVerified(verified: Boolean) {
        viewModelScope.launch {
            repository.setVerified(verified)
            if (verified) showMessage("Blue Tick selfie verification complete!")
        }
    }

    fun updatePrivacy(
        hideProfile: Boolean? = null,
        hideOnlineStatus: Boolean? = null,
        showDistance: Boolean? = null,
        verifiedOnlyMessages: Boolean? = null,
    ) {
        viewModelScope.launch {
            repository.updatePrivacy(hideProfile, hideOnlineStatus, showDistance, verifiedOnlyMessages)
        }
    }

    fun updateFilters(newFilters: FilterState) {
        _filterState.value = newFilters
        showMessage("Filters updated")
    }

    fun resetFilters() {
        _filterState.value = FilterState()
    }

    fun setDiscoverMode(mode: DiscoverViewMode) {
        _discoverMode.value = mode
    }

    fun swipe(profile: ProfileEntity, action: SwipeAction) {
        viewModelScope.launch {
            _lastSwipedProfileId.value = profile.id
            val matched = repository.swipeProfile(profile, action)
            if (matched) {
                _justMatchedProfile.value = profile
            } else if (action == SwipeAction.REQUESTED) {
                showMessage("Friend request sent to ${profile.name}")
            } else if (action == SwipeAction.LIKED) {
                showMessage("Liked ${profile.name}")
            }
        }
    }

    fun rewindLastSwipe() {
        val lastId = _lastSwipedProfileId.value ?: return
        viewModelScope.launch {
            repository.rewindProfile(lastId)
            _lastSwipedProfileId.value = null
            showMessage("Brought back previous profile")
        }
    }

    fun resetDeck() {
        viewModelScope.launch {
            repository.resetDiscoveryDeck()
            showMessage("Discovery deck refreshed")
        }
    }

    fun dismissMatchCelebration() {
        _justMatchedProfile.value = null
    }

    fun acceptRequest(profile: ProfileEntity) {
        viewModelScope.launch {
            repository.acceptRequest(profile.id)
            _justMatchedProfile.value = profile
        }
    }

    fun declineRequest(profile: ProfileEntity) {
        viewModelScope.launch {
            repository.declineRequest(profile.id)
            showMessage("Request removed")
        }
    }

    fun sendText(profileId: String, text: String) {
        viewModelScope.launch {
            repository.sendTextMessage(profileId, text)
        }
    }

    fun sendPhoto(profileId: String, uriString: String, caption: String = "") {
        viewModelScope.launch {
            repository.sendPhotoMessage(profileId, uriString, caption)
        }
    }

    fun sendVoice(profileId: String, filePath: String, durationSec: Int) {
        viewModelScope.launch {
            repository.sendVoiceMessage(profileId, filePath, durationSec)
        }
    }

    fun sendGif(profileId: String, gifTag: String, label: String) {
        viewModelScope.launch {
            repository.sendGifMessage(profileId, gifTag, label)
        }
    }

    fun blockProfile(profile: ProfileEntity) {
        viewModelScope.launch {
            repository.blockProfile(profile.id)
            showMessage("${profile.name} has been blocked")
        }
    }

    fun unblockProfile(profile: ProfileEntity) {
        viewModelScope.launch {
            repository.unblockProfile(profile.id)
            showMessage("${profile.name} unblocked")
        }
    }

    fun reportProfile(profile: ProfileEntity, reason: ReportReason, details: String, alsoBlock: Boolean) {
        viewModelScope.launch {
            repository.reportProfile(profile, reason, details, alsoBlock)
            showMessage(
                if (alsoBlock) "Reported & blocked ${profile.name}"
                else "Report submitted for ${profile.name}"
            )
        }
    }

    fun signOut() {
        viewModelScope.launch {
            repository.signOut()
        }
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun clearMessage() {
        _snackbarMessage.value = null
    }
}
