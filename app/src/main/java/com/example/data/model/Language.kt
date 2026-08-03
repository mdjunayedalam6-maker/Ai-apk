package com.example.data.model

enum class Language(
    val code: String,
    val displayName: String,
    val nativeName: String,
    val flag: String,
    val systemPromptLang: String
) {
    ENGLISH("en", "English", "English", "🇺🇸", "English"),
    BENGALI("bn", "Bengali", "বাংলা", "🇧🇩", "Bengali"),
    ARABIC("ar", "Arabic", "العربية", "🇸🇦", "Arabic");

    companion object {
        fun fromCode(code: String): Language {
            return values().firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
        }
    }
}

data class LocalizedStrings(
    val appTitle: String,
    val searchPlaceholder: String,
    val trendingYouTube: String,
    val latestNews: String,
    val aiSummary: String,
    val summarizeWithAI: String,
    val keyTakeaways: String,
    val aiSearchTitle: String,
    val voiceAssistantPrompt: String,
    val savedBookmarks: String,
    val profile: String,
    val newsCategories: List<String>,
    val userRole: String
)

fun getLocalizedStrings(lang: Language): LocalizedStrings {
    return when (lang) {
        Language.BENGALI -> LocalizedStrings(
            appTitle = "ইনফো এআই ওয়ার্ল্ড",
            searchPlaceholder = "নিউজ, বিষয় বা লিঙ্ক অনুসন্ধান করুন...",
            trendingYouTube = "ট্রেন্ডিং ইউটিউব",
            latestNews = "সর্বশেষ খবর",
            aiSummary = "এআই সারসংক্ষেপ",
            summarizeWithAI = "এআই দিয়ে সারসংক্ষেপ করুন",
            keyTakeaways = "মূল পয়েন্টসমূহ (Key Takeaways)",
            aiSearchTitle = "এআই স্মার্ট সার্চ ও বিশ্লেষণ",
            voiceAssistantPrompt = "ভয়েসে কথা বলুন...",
            savedBookmarks = "সংরক্ষিত সামারি",
            profile = "ইউজার প্রোফাইল",
            newsCategories = listOf("সব", "টেকনোলজি", "বিশ্ব সংবাদ", "ব্যবসা", "বিজ্ঞান ও এআই", "বিনোদন"),
            userRole = "ইনফো এআই প্রো মেম্বার"
        )
        Language.ARABIC -> LocalizedStrings(
            appTitle = "إينفو إي آي وورلد",
            searchPlaceholder = "ابحث عن الأخبار أو المواضيع أو الروابط...",
            trendingYouTube = "المؤشرات على يوتيوب",
            latestNews = "أحدث الأخبار",
            aiSummary = "ملخص الذكاء الاصطناعي",
            summarizeWithAI = "تلخيص بالذكاء الاصطناعي",
            keyTakeaways = "النقاط الرئيسية (Key Takeaways)",
            aiSearchTitle = "البحث والتحليل الذكي",
            voiceAssistantPrompt = "تحدث بصوتك...",
            savedBookmarks = "الملخصات المحفوظة",
            profile = "الملف الشخصي",
            newsCategories = listOf("الكل", "التكنولوجيا", "أخبار العالم", "الأعمال", "العلوم والذكاء الاصطناعي", "الترفيه"),
            userRole = "عضو إنفو إي آي بريميوم"
        )
        Language.ENGLISH -> LocalizedStrings(
            appTitle = "Info AI World",
            searchPlaceholder = "Search news, topics, or paste URLs...",
            trendingYouTube = "YouTube Trends",
            latestNews = "Latest News",
            aiSummary = "AI Summary",
            summarizeWithAI = "Summarize with AI",
            keyTakeaways = "Key Takeaways",
            aiSearchTitle = "AI Grounded Smart Search",
            voiceAssistantPrompt = "Speak your request...",
            savedBookmarks = "Saved Summaries",
            profile = "User Profile",
            newsCategories = listOf("All", "Technology", "World News", "Business", "Science & AI", "Entertainment"),
            userRole = "Info AI Pro Member"
        )
    }
}
