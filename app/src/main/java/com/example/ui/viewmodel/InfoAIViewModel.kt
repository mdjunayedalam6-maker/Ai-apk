package com.example.ui.viewmodel

import android.app.Application
import android.speech.tts.TextToSpeech
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.ArticleEntity
import com.example.data.model.AISearchResult
import com.example.data.model.AISummaryResponse
import com.example.data.model.Language
import com.example.data.model.NewsItem
import com.example.data.model.YouTubeTrend
import com.example.data.model.getLocalizedStrings
import com.example.data.repository.NewsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale

data class UserProfile(
    val name: String = "Md. Junayed Alam",
    val email: String = "mdjunayedalam6@gmail.com",
    val avatarUrl: String = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=300&q=80",
    val tier: String = "Info AI Pro Member",
    val summariesGeneratedCount: Int = 28,
    val voiceSearchesCount: Int = 14,
    val preferredPersona: String = "Concise Takeaways & Grounded Analysis"
)

sealed interface AISearchUiState {
    object Idle : AISearchUiState
    object Loading : AISearchUiState
    data class Success(val result: AISearchResult) : AISearchUiState
    data class Error(val message: String) : AISearchUiState
}

data class SummarizerSheetState(
    val isOpen: Boolean = false,
    val isLoading: Boolean = false,
    val itemTitle: String = "",
    val itemUrl: String = "",
    val category: String = "",
    val source: String = "",
    val publishTime: String = "",
    val imageUrl: String = "",
    val summaryResponse: AISummaryResponse? = null,
    val isSaved: Boolean = false
)

class InfoAIViewModel(application: Application) : AndroidViewModel(application), TextToSpeech.OnInitListener {

    private val repository: NewsRepository
    private var tts: TextToSpeech? = null
    private var isTtsInitialized = false

    val bookmarkedArticles: StateFlow<List<ArticleEntity>>

    private val _selectedLanguage = MutableStateFlow(Language.ENGLISH)
    val selectedLanguage: StateFlow<Language> = _selectedLanguage.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchUiState = MutableStateFlow<AISearchUiState>(AISearchUiState.Idle)
    val searchUiState: StateFlow<AISearchUiState> = _searchUiState.asStateFlow()

    private val _summarizerSheetState = MutableStateFlow(SummarizerSheetState())
    val summarizerSheetState: StateFlow<SummarizerSheetState> = _summarizerSheetState.asStateFlow()

    private val _userProfile = MutableStateFlow(UserProfile())
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    private val _isVoiceAssistantOpen = MutableStateFlow(false)
    val isVoiceAssistantOpen: StateFlow<Boolean> = _isVoiceAssistantOpen.asStateFlow()

    private val _isListeningVoice = MutableStateFlow(false)
    val isListeningVoice: StateFlow<Boolean> = _isListeningVoice.asStateFlow()

    private val _isSpeakingTTS = MutableStateFlow(false)
    val isSpeakingTTS: StateFlow<Boolean> = _isSpeakingTTS.asStateFlow()

    private val _newsList = MutableStateFlow<List<NewsItem>>(emptyList())
    val newsList: StateFlow<List<NewsItem>> = _newsList.asStateFlow()

    private val _youTubeTrends = MutableStateFlow<List<YouTubeTrend>>(emptyList())
    val youTubeTrends: StateFlow<List<YouTubeTrend>> = _youTubeTrends.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = NewsRepository(database.articleDao())

        bookmarkedArticles = repository.bookmarkedArticles.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        tts = TextToSpeech(application, this)

        loadNewsAndTrends()
    }

    private fun loadNewsAndTrends() {
        _newsList.value = repository.getSampleNewsList(_selectedCategory.value)
        _youTubeTrends.value = repository.getSampleYouTubeTrends()
    }

    fun selectLanguage(lang: Language) {
        _selectedLanguage.value = lang
        // Update category list based on localized language
        val localizedCategories = getLocalizedStrings(lang).newsCategories
        _selectedCategory.value = localizedCategories.firstOrNull() ?: "All"
        loadNewsAndTrends()
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
        _newsList.value = repository.getSampleNewsList(category)
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun executeAISearch(query: String = _searchQuery.value) {
        if (query.isBlank()) return
        viewModelScope.launch {
            _searchUiState.value = AISearchUiState.Loading
            try {
                val result = repository.performAISearch(query, _selectedLanguage.value)
                _searchUiState.value = AISearchUiState.Success(result)
                _userProfile.value = _userProfile.value.copy(
                    voiceSearchesCount = _userProfile.value.voiceSearchesCount + 1
                )
            } catch (e: Exception) {
                _searchUiState.value = AISearchUiState.Error(e.message ?: "Search failed")
            }
        }
    }

    fun triggerNewsSummary(item: NewsItem) {
        _summarizerSheetState.value = SummarizerSheetState(
            isOpen = true,
            isLoading = true,
            itemTitle = item.title,
            itemUrl = item.contentUrl,
            category = item.category,
            source = item.source,
            publishTime = item.publishTime,
            imageUrl = item.imageUrl
        )

        viewModelScope.launch {
            val response = repository.summarizeNews(item, _selectedLanguage.value)
            _summarizerSheetState.value = _summarizerSheetState.value.copy(
                isLoading = false,
                summaryResponse = response
            )
            _userProfile.value = _userProfile.value.copy(
                summariesGeneratedCount = _userProfile.value.summariesGeneratedCount + 1
            )
        }
    }

    fun triggerYouTubeSummary(trend: YouTubeTrend) {
        _summarizerSheetState.value = SummarizerSheetState(
            isOpen = true,
            isLoading = true,
            itemTitle = trend.title,
            itemUrl = trend.videoUrl,
            category = "YouTube Trends",
            source = trend.channelTitle,
            publishTime = trend.publishTime,
            imageUrl = trend.thumbnailUrl
        )

        viewModelScope.launch {
            val response = repository.summarizeYouTubeTrend(trend, _selectedLanguage.value)
            _summarizerSheetState.value = _summarizerSheetState.value.copy(
                isLoading = false,
                summaryResponse = response
            )
            _userProfile.value = _userProfile.value.copy(
                summariesGeneratedCount = _userProfile.value.summariesGeneratedCount + 1
            )
        }
    }

    fun triggerCustomUrlSummary(urlOrQuery: String) {
        if (urlOrQuery.isBlank()) return
        val title = if (urlOrQuery.startsWith("http")) "URL Content: $urlOrQuery" else urlOrQuery
        _summarizerSheetState.value = SummarizerSheetState(
            isOpen = true,
            isLoading = true,
            itemTitle = title,
            itemUrl = urlOrQuery,
            category = "Custom Link Analysis",
            source = "Web Grounding",
            publishTime = "Just now",
            imageUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?auto=format&fit=crop&w=800&q=80"
        )

        viewModelScope.launch {
            val mockItem = NewsItem(
                id = "custom_${System.currentTimeMillis()}",
                title = title,
                category = "Web",
                source = "Web Grounding",
                publishTime = "Just now",
                imageUrl = "",
                contentUrl = urlOrQuery,
                snippet = urlOrQuery,
                fullArticleText = urlOrQuery
            )
            val response = repository.summarizeNews(mockItem, _selectedLanguage.value)
            _summarizerSheetState.value = _summarizerSheetState.value.copy(
                isLoading = false,
                summaryResponse = response
            )
        }
    }

    fun closeSummarizerSheet() {
        stopTTS()
        _summarizerSheetState.value = _summarizerSheetState.value.copy(isOpen = false)
    }

    fun bookmarkCurrentSummary() {
        val state = _summarizerSheetState.value
        val resp = state.summaryResponse ?: return
        viewModelScope.launch {
            repository.bookmarkArticle(
                title = state.itemTitle,
                category = state.category,
                source = state.source,
                publishTime = state.publishTime,
                imageUrl = state.imageUrl,
                contentUrl = state.itemUrl,
                fullText = resp.summary,
                summaryText = resp.summary,
                keyTakeaways = resp.keyTakeaways
            )
            _summarizerSheetState.value = state.copy(isSaved = true)
        }
    }

    fun deleteBookmark(id: Long) {
        viewModelScope.launch {
            repository.removeBookmark(id)
        }
    }

    // --- Voice Assistant & Text To Speech (TTS) ---

    fun openVoiceAssistant() {
        _isVoiceAssistantOpen.value = true
        _isListeningVoice.value = true
    }

    fun closeVoiceAssistant() {
        _isVoiceAssistantOpen.value = false
        _isListeningVoice.value = false
        stopTTS()
    }

    fun processVoiceInput(spokenText: String) {
        _isListeningVoice.value = false
        _searchQuery.value = spokenText
        executeAISearch(spokenText)
    }

    fun speakText(text: String) {
        if (!isTtsInitialized || tts == null) return
        stopTTS()
        val loc = when (_selectedLanguage.value) {
            Language.BENGALI -> Locale("bn", "BD")
            Language.ARABIC -> Locale("ar", "SA")
            Language.ENGLISH -> Locale.US
        }
        tts?.language = loc
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "InfoAITTS")
        _isSpeakingTTS.value = true
    }

    fun stopTTS() {
        if (tts?.isSpeaking == true) {
            tts?.stop()
        }
        _isSpeakingTTS.value = false
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isTtsInitialized = true
            tts?.language = Locale.US
        }
    }

    override fun onCleared() {
        super.onCleared()
        tts?.stop()
        tts?.shutdown()
    }
}
