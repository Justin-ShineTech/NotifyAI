package com.notifybrain.news

import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject

class NewsRepository(
    private val feedUrl: String = DEFAULT_FEED_URL,
) {
    private val refreshMutex = Mutex()
    private val articlePicker = NewsArticlePicker()
    private val mutableNewsState = MutableStateFlow(NewsFeedState())
    val newsState: StateFlow<NewsFeedState> = mutableNewsState.asStateFlow()

    suspend fun refresh(): List<NewsArticle> {
        return refreshMutex.withLock {
            mutableNewsState.value = mutableNewsState.value.copy(isLoading = true, errorMessage = null)
            runCatching {
                withContext(Dispatchers.IO) {
                    fetchArticles()
                }
            }.onSuccess { articles ->
                mutableNewsState.value = NewsFeedState(articles = articles, isLoading = false)
            }.onFailure { error ->
                mutableNewsState.value = mutableNewsState.value.copy(
                    isLoading = false,
                    errorMessage = error.message ?: "新闻刷新失败",
                )
            }
            mutableNewsState.value.articles
        }
    }

    suspend fun randomOrRefresh(): NewsArticle? {
        return refreshMutex.withLock {
            val current = mutableNewsState.value.articles
            if (current.isNotEmpty()) {
                return@withLock articlePicker.next(current)
            }

            mutableNewsState.value = mutableNewsState.value.copy(isLoading = true, errorMessage = null)
            runCatching {
                withContext(Dispatchers.IO) {
                    fetchArticles()
                }
            }.onSuccess { articles ->
                mutableNewsState.value = NewsFeedState(articles = articles, isLoading = false)
            }.onFailure { error ->
                mutableNewsState.value = mutableNewsState.value.copy(
                    isLoading = false,
                    errorMessage = error.message ?: "新闻刷新失败",
                )
            }
            articlePicker.next(mutableNewsState.value.articles)
        }
    }

    private fun fetchArticles(): List<NewsArticle> {
        val connection = (URL(feedUrl).openConnection() as HttpURLConnection).apply {
            connectTimeout = 8_000
            readTimeout = 8_000
            requestMethod = "GET"
            setRequestProperty("User-Agent", "NotifyBrain/0.1")
            setRequestProperty("Referer", "https://top.baidu.com/board?tab=realtime")
        }

        return connection.use {
            if (responseCode !in 200..299) {
                error("百度新闻源响应异常：$responseCode")
            }
            val json = inputStream.bufferedReader(Charsets.UTF_8).use { reader -> reader.readText() }
            parseBaiduHotBoard(json)
        }
    }

    private fun parseBaiduHotBoard(json: String): List<NewsArticle> {
        val root = JSONObject(json)
        val data = root.optJSONObject("data") ?: error("百度新闻源缺少 data")
        val cards = data.optJSONArray("cards") ?: error("百度新闻源缺少 cards")
        val articles = mutableListOf<NewsArticle>()

        for (cardIndex in 0 until cards.length()) {
            val card = cards.optJSONObject(cardIndex) ?: continue
            val content = card.optJSONArray("content") ?: continue
            for (itemIndex in 0 until content.length()) {
                val item = content.optJSONObject(itemIndex) ?: continue
                val title = item.optString("word").ifBlank {
                    item.optString("query")
                }.cleanText()
                if (title.isBlank()) {
                    continue
                }

                val hotScore = item.optString("hotScore").cleanText()
                articles += NewsArticle(
                    title = title,
                    summary = item.optString("desc").cleanText(),
                    link = item.optString("rawUrl").ifBlank { item.optString("url") },
                    source = "百度热搜",
                    publishedAt = if (hotScore.isBlank()) "" else "热度：$hotScore",
                )
            }
        }

        return articles.distinctBy { it.title }.take(30)
    }

    private fun String.cleanText(): String {
        return replace(Regex("<[^>]+>"), " ")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private inline fun <T> HttpURLConnection.use(block: HttpURLConnection.() -> T): T {
        return try {
            block()
        } finally {
            disconnect()
        }
    }

    companion object {
        private const val DEFAULT_FEED_URL = "https://top.baidu.com/api/board?platform=pc&tab=realtime"
    }
}
