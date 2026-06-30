package com.notifybrain.news

data class NewsArticle(
    val title: String,
    val summary: String,
    val link: String,
    val source: String,
    val publishedAt: String,
)

data class NewsFeedState(
    val articles: List<NewsArticle> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)
