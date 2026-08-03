package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.getLocalizedStrings
import com.example.ui.components.AISummaryBottomSheet
import com.example.ui.components.InfoAITopBar
import com.example.ui.components.ProfileSheet
import com.example.ui.components.VoiceAssistantDialog
import com.example.ui.screens.AISearchScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SavedSummariesScreen
import com.example.ui.screens.YouTubeTrendsScreen
import com.example.ui.theme.GeminiPurple
import com.example.ui.theme.GoogleBlue
import com.example.ui.theme.InfoAIWorldTheme
import com.example.ui.viewmodel.InfoAIViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            InfoAIWorldTheme {
                InfoAIWorldApp()
            }
        }
    }
}

enum class NavigationTab {
    HOME, AI_SEARCH, YOUTUBE_TRENDS, SAVED
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoAIWorldApp(viewModel: InfoAIViewModel = viewModel()) {
    var currentTab by remember { mutableStateOf(NavigationTab.HOME) }
    var isProfileOpen by remember { mutableStateOf(false) }

    val currentLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchUiState by viewModel.searchUiState.collectAsStateWithLifecycle()
    val summarizerSheetState by viewModel.summarizerSheetState.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val isVoiceAssistantOpen by viewModel.isVoiceAssistantOpen.collectAsStateWithLifecycle()
    val isListeningVoice by viewModel.isListeningVoice.collectAsStateWithLifecycle()
    val isSpeakingTTS by viewModel.isSpeakingTTS.collectAsStateWithLifecycle()
    val newsList by viewModel.newsList.collectAsStateWithLifecycle()
    val youTubeTrends by viewModel.youTubeTrends.collectAsStateWithLifecycle()
    val bookmarkedArticles by viewModel.bookmarkedArticles.collectAsStateWithLifecycle()

    val localized = getLocalizedStrings(currentLanguage)

    val summarySheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val profileSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            InfoAITopBar(
                currentLanguage = currentLanguage,
                searchQuery = searchQuery,
                onQueryChange = { viewModel.updateSearchQuery(it) },
                onSearchSubmit = {
                    currentTab = NavigationTab.AI_SEARCH
                    viewModel.executeAISearch(it)
                },
                onLanguageSelect = { viewModel.selectLanguage(it) },
                onVoiceClick = { viewModel.openVoiceAssistant() },
                onProfileClick = { isProfileOpen = true },
                userAvatarUrl = userProfile.avatarUrl
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp
            ) {
                NavigationBarItem(
                    selected = currentTab == NavigationTab.HOME,
                    onClick = { currentTab = NavigationTab.HOME },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Home"
                        )
                    },
                    label = { Text("Feed", fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = GoogleBlue,
                        selectedTextColor = GoogleBlue
                    ),
                    modifier = Modifier.testTag("nav_feed_tab")
                )

                NavigationBarItem(
                    selected = currentTab == NavigationTab.AI_SEARCH,
                    onClick = { currentTab = NavigationTab.AI_SEARCH },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "AI Search"
                        )
                    },
                    label = { Text("AI Search", fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = GeminiPurple,
                        selectedTextColor = GeminiPurple
                    ),
                    modifier = Modifier.testTag("nav_search_tab")
                )

                NavigationBarItem(
                    selected = currentTab == NavigationTab.YOUTUBE_TRENDS,
                    onClick = { currentTab = NavigationTab.YOUTUBE_TRENDS },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "YouTube"
                        )
                    },
                    label = { Text("YouTube", fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = GoogleBlue,
                        selectedTextColor = GoogleBlue
                    ),
                    modifier = Modifier.testTag("nav_youtube_tab")
                )

                NavigationBarItem(
                    selected = currentTab == NavigationTab.SAVED,
                    onClick = { currentTab = NavigationTab.SAVED },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Bookmark,
                            contentDescription = "Saved"
                        )
                    },
                    label = { Text("Bookmarks", fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = GoogleBlue,
                        selectedTextColor = GoogleBlue
                    ),
                    modifier = Modifier.testTag("nav_saved_tab")
                )
            }
        }
    ) { innerPadding ->
        Modifier.padding(innerPadding).let { paddingModifier ->
            androidx.compose.foundation.layout.Box(modifier = Modifier.padding(innerPadding)) {
                when (currentTab) {
                    NavigationTab.HOME -> {
                        HomeScreen(
                            currentLanguage = currentLanguage,
                            selectedCategory = selectedCategory,
                            newsList = newsList,
                            youTubeTrends = youTubeTrends,
                            onCategorySelect = { viewModel.selectCategory(it) },
                            onSummarizeNews = { viewModel.triggerNewsSummary(it) },
                            onSummarizeYouTube = { viewModel.triggerYouTubeSummary(it) },
                            onSeeAllYouTube = { currentTab = NavigationTab.YOUTUBE_TRENDS }
                        )
                    }
                    NavigationTab.AI_SEARCH -> {
                        AISearchScreen(
                            currentLanguage = currentLanguage,
                            searchQuery = searchQuery,
                            searchUiState = searchUiState,
                            isSpeaking = isSpeakingTTS,
                            onQueryChange = { viewModel.updateSearchQuery(it) },
                            onSearchExecute = { viewModel.executeAISearch(it) },
                            onSpeakClick = { viewModel.speakText(it) },
                            onStopSpeakClick = { viewModel.stopTTS() },
                            onQuickSearchChip = {
                                viewModel.updateSearchQuery(it)
                                viewModel.executeAISearch(it)
                            }
                        )
                    }
                    NavigationTab.YOUTUBE_TRENDS -> {
                        YouTubeTrendsScreen(
                            currentLanguage = currentLanguage,
                            youTubeTrends = youTubeTrends,
                            onSummarizeYouTube = { viewModel.triggerYouTubeSummary(it) }
                        )
                    }
                    NavigationTab.SAVED -> {
                        SavedSummariesScreen(
                            currentLanguage = currentLanguage,
                            bookmarkedArticles = bookmarkedArticles,
                            onDeleteBookmark = { viewModel.deleteBookmark(it) },
                            onSpeakClick = { viewModel.speakText(it) }
                        )
                    }
                }
            }
        }
    }

    // AI Summarizer Bottom Sheet Modal
    AISummaryBottomSheet(
        sheetState = summarySheetState,
        isOpen = summarizerSheetState.isOpen,
        isLoading = summarizerSheetState.isLoading,
        title = summarizerSheetState.itemTitle,
        category = summarizerSheetState.category,
        source = summarizerSheetState.source,
        summaryText = summarizerSheetState.summaryResponse?.summary ?: "",
        keyTakeaways = summarizerSheetState.summaryResponse?.keyTakeaways ?: emptyList(),
        isSaved = summarizerSheetState.isSaved,
        isSpeaking = isSpeakingTTS,
        currentLanguage = currentLanguage,
        onDismiss = { viewModel.closeSummarizerSheet() },
        onSaveClick = { viewModel.bookmarkCurrentSummary() },
        onSpeakClick = { viewModel.speakText(it) },
        onStopSpeakClick = { viewModel.stopTTS() }
    )

    // Voice Assistant Dialog Modal
    VoiceAssistantDialog(
        isOpen = isVoiceAssistantOpen,
        isListening = isListeningVoice,
        currentLanguage = currentLanguage,
        onDismiss = { viewModel.closeVoiceAssistant() },
        onSpokenPrompt = { prompt ->
            viewModel.closeVoiceAssistant()
            currentTab = NavigationTab.AI_SEARCH
            viewModel.processVoiceInput(prompt)
        }
    )

    // User Profile Bottom Sheet Modal
    ProfileSheet(
        sheetState = profileSheetState,
        isOpen = isProfileOpen,
        profile = userProfile,
        currentLanguage = currentLanguage,
        bookmarksCount = bookmarkedArticles.size,
        onLanguageSelect = { viewModel.selectLanguage(it) },
        onDismiss = { isProfileOpen = false }
    )
}
