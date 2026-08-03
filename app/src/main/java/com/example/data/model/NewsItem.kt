package com.example.data.model

data class NewsItem(
    val id: String,
    val title: String,
    val category: String,
    val source: String,
    val publishTime: String,
    val imageUrl: String,
    val contentUrl: String,
    val snippet: String,
    val fullArticleText: String
)

data class YouTubeTrend(
    val id: String,
    val title: String,
    val channelTitle: String,
    val viewCount: String,
    val publishTime: String,
    val videoUrl: String,
    val thumbnailUrl: String,
    val duration: String,
    val transcriptSnippet: String
)

data class AISearchResult(
    val query: String,
    val headlineAnswer: String,
    val keyBulletPoints: List<String>,
    val analysisText: String,
    val sources: List<SourceReference>,
    val timestamp: Long = System.currentTimeMillis()
)

data class SourceReference(
    val title: String,
    val url: String,
    val publisher: String
)

data class AISummaryResponse(
    val title: String,
    val summary: String,
    val keyTakeaways: List<String>,
    val sentiment: String = "Neutral",
    val readTimeMinutes: Int = 2
)
