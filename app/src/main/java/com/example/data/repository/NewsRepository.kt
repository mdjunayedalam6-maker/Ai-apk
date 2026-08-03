package com.example.data.repository

import com.example.data.local.ArticleDao
import com.example.data.local.ArticleEntity
import com.example.data.local.SearchHistoryEntity
import com.example.data.model.AISearchResult
import com.example.data.model.AISummaryResponse
import com.example.data.model.Language
import com.example.data.model.NewsItem
import com.example.data.model.YouTubeTrend
import com.example.data.remote.GeminiClient
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NewsRepository(private val articleDao: ArticleDao) {

    val bookmarkedArticles: Flow<List<ArticleEntity>> = articleDao.getBookmarkedArticles()
    val recentSearches: Flow<List<SearchHistoryEntity>> = articleDao.getRecentSearchHistory()

    suspend fun bookmarkArticle(
        title: String,
        category: String,
        source: String,
        publishTime: String,
        imageUrl: String,
        contentUrl: String,
        fullText: String,
        summaryText: String,
        keyTakeaways: List<String>
    ): Long {
        val entity = ArticleEntity(
            title = title,
            category = category,
            source = source,
            publishTime = publishTime,
            imageUrl = imageUrl,
            contentUrl = contentUrl,
            fullText = fullText,
            summaryText = summaryText,
            keyTakeaways = keyTakeaways.joinToString("\n"),
            isBookmarked = true
        )
        return articleDao.insertArticle(entity)
    }

    suspend fun removeBookmark(id: Long) {
        articleDao.deleteArticleById(id)
    }

    suspend fun recordSearchQuery(query: String) {
        if (query.isNotBlank()) {
            articleDao.insertSearchQuery(SearchHistoryEntity(query = query.trim()))
        }
    }

    suspend fun clearHistory() {
        articleDao.clearSearchHistory()
    }

    suspend fun summarizeNews(item: NewsItem, lang: Language): AISummaryResponse {
        return GeminiClient.generateSummary(item.title, item.fullArticleText, lang)
    }

    suspend fun summarizeYouTubeTrend(trend: YouTubeTrend, lang: Language): AISummaryResponse {
        val combinedContent = "YouTube Video: ${trend.title} by Channel: ${trend.channelTitle}.\nTranscript / Description: ${trend.transcriptSnippet}"
        return GeminiClient.generateSummary(trend.title, combinedContent, lang)
    }

    suspend fun performAISearch(query: String, lang: Language): AISearchResult {
        recordSearchQuery(query)
        return GeminiClient.performSmartSearch(query, lang)
    }

    fun getSampleNewsList(category: String = "All"): List<NewsItem> {
        val allNews = listOf(
            NewsItem(
                id = "n1",
                title = "Google Gemini 3.5 Released: Pushing Boundaries in Multimodal Reasoning and On-Device Speed",
                category = "Technology",
                source = "Google AI Research Wire",
                publishTime = "10 mins ago",
                imageUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?auto=format&fit=crop&w=800&q=80",
                contentUrl = "https://blog.google/technology/ai/gemini-3-5-model-announcement",
                snippet = "Google introduces Gemini 3.5, featuring 4x faster execution speeds, enhanced agentic reasoning, and advanced vision-audio multimodal synthesis.",
                fullArticleText = "Google AI today announced the official rollout of Gemini 3.5 across Android ecosystems and Cloud AI Studio. Built with advanced architecture optimizations, Gemini 3.5 delivers real-time web grounding, 10M token context handling, and instant voice-to-code capabilities. Developers worldwide can now build agentic workflows with low latency and enterprise-grade security."
            ),
            NewsItem(
                id = "n2",
                title = "Global Climate Tech Summit 2026: Renewable Hydrogen & AI Energy Grids Take Center Stage",
                category = "World News",
                source = "Reuters World Wire",
                publishTime = "35 mins ago",
                imageUrl = "https://images.unsplash.com/photo-1497435334941-8c899ee9e8e9?auto=format&fit=crop&w=800&q=80",
                contentUrl = "https://reuters.com/business/environment/climate-tech-summit-2026",
                snippet = "World leaders and AI researchers gather in Tokyo to deploy smart power grids capable of slashing urban carbon emissions by 42%.",
                fullArticleText = "At the Tokyo Climate Tech Summit, international delegations unveiled the Global AI Energy Grid Initiative. Using predictive neural models, urban power stations can balance microgrid solar and wind distribution in real-time, eliminating blackouts and lowering energy overhead for millions."
            ),
            NewsItem(
                id = "n3",
                title = "Tech Markets Surge as AI Productivity Tools Drive Record Quarterly Corporate Earnings",
                category = "Business",
                source = "Bloomberg Markets",
                publishTime = "1 hour ago",
                imageUrl = "https://images.unsplash.com/photo-1590283603385-17ffb3a7f29f?auto=format&fit=crop&w=800&q=80",
                contentUrl = "https://bloomberg.com/news/articles/tech-earnings-surge-ai",
                snippet = "Global tech equities hit all-time highs following widespread enterprise adoption of generative AI assistants and automated coding platforms.",
                fullArticleText = "Wall Street benchmarks registered historic gains today as major technology corporations reported exponential revenue growth. Enterprise adoption of automated developer agents, customer service generative intelligence, and automated supply chain optimization exceeded financial analysts' forecasts."
            ),
            NewsItem(
                id = "n4",
                title = "James Webb Space Telescope Discovers Atmospheric Water Vapor on Nearby Exoplanet",
                category = "Science & AI",
                source = "NASA Science Journal",
                publishTime = "2 hours ago",
                imageUrl = "https://images.unsplash.com/photo-1451187580459-43490279c0fa?auto=format&fit=crop&w=800&q=80",
                contentUrl = "https://nasa.gov/missions/webb-exoplanet-discovery-2026",
                snippet = "Spectroscopic analysis of exoplanet K2-18b confirms thick atmospheric vapor, oxygen traces, and habitable temperature zone.",
                fullArticleText = "Deep space observations from NASA's Webb Space Telescope confirmed water vapor signatures and carbon compound isotopes in the atmosphere of exoplanet K2-18b. Astronomers utilize AI spectral models to parse light signals, accelerating planetary habitability assessments."
            ),
            NewsItem(
                id = "n5",
                title = "Next-Gen Android Jetpack Compose 2026: Instant Rendering & Zero-Overhead Layouts",
                category = "Technology",
                source = "Android Developers Blog",
                publishTime = "3 hours ago",
                imageUrl = "https://images.unsplash.com/photo-1607252650355-f7fd0460ccdb?auto=format&fit=crop&w=800&q=80",
                contentUrl = "https://developer.android.com/jetpack/compose/whats-new",
                snippet = "Android ecosystem updates bring hardware-accelerated Compose shaders, adaptive window size classes, and native AI UI components.",
                fullArticleText = "Android engineers unveiled the new Compose UI toolkit updates. Key highlights include zero-cost recomposition guarantees, seamless foldable and tablet canonical layouts, and built-in support for fluid glassmorphic Material 3 Expressive design components."
            ),
            NewsItem(
                id = "n6",
                title = "AI Cinema Revolution: Independently Generated Film Wins Festival Honors",
                category = "Entertainment",
                source = "Variety Entertainment",
                publishTime = "5 hours ago",
                imageUrl = "https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?auto=format&fit=crop&w=800&q=80",
                contentUrl = "https://variety.com/film/news/ai-cinema-festival-winner",
                snippet = "A groundbreaking indie science-fiction film produced with generative visual effects and synthetic orchestral scoring takes top honors.",
                fullArticleText = "In a historic premiere, the International Independent Film Festival awarded its Grand Jury prize to 'ECHOES OF TOMORROW', a feature film crafted by a 3-person team leveraging generative AI rendering engines for visual world-building."
            )
        )

        return if (category == "All" || category == "সব" || category == "الكل") {
            allNews
        } else {
            allNews.filter {
                it.category.contains(category, ignoreCase = true) ||
                (category == "টেকনোলজি" && it.category == "Technology") ||
                (category == "বিশ্ব সংবাদ" && it.category == "World News") ||
                (category == "ব্যবসা" && it.category == "Business") ||
                (category == "বিজ্ঞান ও এআই" && it.category == "Science & AI") ||
                (category == "বিনোদন" && it.category == "Entertainment") ||
                (category == "التكنولوجيا" && it.category == "Technology") ||
                (category == "أخبار العالم" && it.category == "World News") ||
                (category == "الأعمال" && it.category == "Business") ||
                (category == "العلوم والذكاء الاصطناعي" && it.category == "Science & AI") ||
                (category == "الترفيه" && it.category == "Entertainment")
            }
        }
    }

    fun getSampleYouTubeTrends(): List<YouTubeTrend> {
        return listOf(
            YouTubeTrend(
                id = "yt1",
                title = "Building Agentic AI Apps in 10 Minutes with Android Kotlin & Gemini",
                channelTitle = "Android Developers Pro",
                viewCount = "1.2M views",
                publishTime = "1 day ago",
                videoUrl = "https://youtube.com/watch?v=android_gemini_demo",
                thumbnailUrl = "https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?auto=format&fit=crop&w=800&q=80",
                duration = "14:20",
                transcriptSnippet = "In this tutorial we walk through creating a full-stack Jetpack Compose Android app with Gemini API integration, voice search, and Room persistence. Learn how to structure ViewModel and StateFlow state safely."
            ),
            YouTubeTrend(
                id = "yt2",
                title = "Future of Humanoid Robotics & AI: Live Demo inside Tesla & Boston Dynamics Labs",
                channelTitle = "Tech Visionaries",
                viewCount = "2.8M views",
                publishTime = "2 days ago",
                videoUrl = "https://youtube.com/watch?v=robotics_future_2026",
                thumbnailUrl = "https://images.unsplash.com/photo-1485827404703-89b55fcc595e?auto=format&fit=crop&w=800&q=80",
                duration = "22:15",
                transcriptSnippet = "Examine the latest humanoid bipedal robots equipped with visual reasoning chips. See live tests of autonomous warehouse sorting, tool handling, and natural language voice interactions."
            ),
            YouTubeTrend(
                id = "yt3",
                title = "Quantum Computing Breakthrough 2026: Room Temperature Qubits Explained",
                channelTitle = "Science Explained",
                viewCount = "950K views",
                publishTime = "3 days ago",
                videoUrl = "https://youtube.com/watch?v=quantum_computing_2026",
                thumbnailUrl = "https://images.unsplash.com/photo-1635070041078-e363dbe005cb?auto=format&fit=crop&w=800&q=80",
                duration = "18:40",
                transcriptSnippet = "Researchers demonstrate fault-tolerant quantum processors operating at ambient room temperatures. We discuss implications for cryptography, molecular drug discovery, and climate modeling."
            ),
            YouTubeTrend(
                id = "yt4",
                title = "Top 10 Android Jetpack Compose Tips for Clean M3 UI Architecture",
                channelTitle = "Mobile Craft Studio",
                viewCount = "620K views",
                publishTime = "4 days ago",
                videoUrl = "https://youtube.com/watch?v=compose_architecture_tips",
                thumbnailUrl = "https://images.unsplash.com/photo-1555066931-4365d14bab8c?auto=format&fit=crop&w=800&q=80",
                duration = "11:50",
                transcriptSnippet = "Master Material 3 design guidelines in Jetpack Compose. Learn how to handle WindowInsets, adaptive tablet layouts, dark theme dynamic colors, and custom ripple interactions."
            )
        )
    }
}
