package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.chat.ChatScreen
import com.example.ui.chat.MatchesListScreen
import com.example.ui.discover.DiscoverScreen
import com.example.ui.onboarding.OnboardingScreen
import com.example.ui.profile.ProfileScreen
import com.example.ui.state.MilapViewModel

private enum class MainTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    DISCOVER("Discover", Icons.Filled.Explore, Icons.Outlined.Explore, "nav_discover"),
    CHATS("Chats", Icons.Filled.ChatBubble, Icons.Outlined.ChatBubbleOutline, "nav_chats"),
    PROFILE("Profile", Icons.Filled.Person, Icons.Outlined.PersonOutline, "nav_profile"),
}

@Composable
fun MilapApp(
    viewModel: MilapViewModel = viewModel(),
) {
    val userState by viewModel.userState.collectAsStateWithLifecycle()
    val discoveryProfiles by viewModel.discoveryProfiles.collectAsStateWithLifecycle()
    val filterState by viewModel.filterState.collectAsStateWithLifecycle()
    val discoverMode by viewModel.discoverMode.collectAsStateWithLifecycle()
    val lastSwipedId by viewModel.lastSwipedProfileId.collectAsStateWithLifecycle()
    val justMatched by viewModel.justMatchedProfile.collectAsStateWithLifecycle()
    val matches by viewModel.matches.collectAsStateWithLifecycle()
    val incomingRequests by viewModel.incomingRequests.collectAsStateWithLifecycle()
    val latestMessages by viewModel.latestMessagesByProfile.collectAsStateWithLifecycle()
    val blockedProfiles by viewModel.blockedProfiles.collectAsStateWithLifecycle()
    val safetyReports by viewModel.safetyReports.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableStateOf(MainTab.DISCOVER) }
    var activeChatProfileId by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    // Onboarding Gate
    if (!userState.onboardingCompleted) {
        OnboardingScreen(
            userState = userState,
            onLoginComplete = viewModel::completeLogin,
            onProfileComplete = viewModel::completeOnboardingProfile,
        )
        return
    }

    // Full-screen Chat Thread when opened
    val chatId = activeChatProfileId
    if (chatId != null) {
        val profile by viewModel.observeProfile(chatId).collectAsStateWithLifecycle(initialValue = null)
        val messages by viewModel.observeMessages(chatId).collectAsStateWithLifecycle(initialValue = emptyList())
        val loadedProfile = profile
        if (loadedProfile != null) {
            ChatScreen(
                profile = loadedProfile,
                messages = messages,
                hideOnlineStatus = userState.hideOnlineStatus,
                onBack = { activeChatProfileId = null },
                onSendText = { viewModel.sendText(loadedProfile.id, it) },
                onSendPhoto = { viewModel.sendPhoto(loadedProfile.id, it) },
                onSendVoice = { path, sec -> viewModel.sendVoice(loadedProfile.id, path, sec) },
                onSendGif = { tag, label -> viewModel.sendGif(loadedProfile.id, tag, label) },
                onBlock = { viewModel.blockProfile(loadedProfile) },
                onReport = { reason, details, alsoBlock ->
                    viewModel.reportProfile(loadedProfile, reason, details, alsoBlock)
                },
            )
            return
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.statusBars,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { selectedTab = tab },
                                icon = {
                                    if (tab == MainTab.CHATS && incomingRequests.isNotEmpty()) {
                                        BadgedBox(
                                            badge = { Badge { Text("${incomingRequests.size}") } }
                                        ) {
                                            Icon(
                                                if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label,
                                            )
                                        }
                                    } else {
                                        Icon(
                                            if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
                                        )
                                    }
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { selectedTab = tab },
                                icon = {
                                    Icon(
                                        if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (selectedTab) {
                        MainTab.DISCOVER -> DiscoverScreen(
                            profiles = discoveryProfiles,
                            filterState = filterState,
                            userIntent = userState.intent,
                            discoverMode = discoverMode,
                            canRewind = lastSwipedId != null,
                            justMatchedProfile = justMatched,
                            onIntentChange = viewModel::updateIntentQuick,
                            onModeChange = viewModel::setDiscoverMode,
                            onSwipe = viewModel::swipe,
                            onRewind = viewModel::rewindLastSwipe,
                            onResetDeck = viewModel::resetDeck,
                            onApplyFilters = viewModel::updateFilters,
                            onResetFilters = viewModel::resetFilters,
                            onBlockProfile = viewModel::blockProfile,
                            onReportProfile = viewModel::reportProfile,
                            onDismissMatch = viewModel::dismissMatchCelebration,
                            onOpenChat = { id ->
                                selectedTab = MainTab.CHATS
                                activeChatProfileId = id
                            },
                        )

                        MainTab.CHATS -> MatchesListScreen(
                            matches = matches,
                            incomingRequests = incomingRequests,
                            latestMessages = latestMessages,
                            hideOnlineStatus = userState.hideOnlineStatus,
                            onOpenChat = { activeChatProfileId = it },
                            onAcceptRequest = viewModel::acceptRequest,
                            onDeclineRequest = viewModel::declineRequest,
                        )

                        MainTab.PROFILE -> ProfileScreen(
                            userState = userState,
                            blockedProfiles = blockedProfiles,
                            safetyReports = safetyReports,
                            onUpdateProfile = viewModel::updateProfile,
                            onIntentChange = viewModel::updateIntentQuick,
                            onSetVerified = viewModel::setVerified,
                            onUpdatePrivacy = viewModel::updatePrivacy,
                            onUnblock = viewModel::unblockProfile,
                            onSignOut = {
                                activeChatProfileId = null
                                selectedTab = MainTab.DISCOVER
                                viewModel.signOut()
                            },
                        )
                    }
                }
            }
        }
    }
}
