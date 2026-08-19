package com.notifybrain.news

import kotlin.random.Random

internal class NewsArticlePicker(
    private val random: Random = Random.Default,
) {
    private var remainingArticles = emptyList<NewsArticle>()
    private var articleTitles = emptyList<String>()
    private var lastTitle: String? = null

    fun next(articles: List<NewsArticle>): NewsArticle? {
        val candidates = articles.distinctBy { it.title }
        if (candidates.isEmpty()) {
            return null
        }

        val titles = candidates.map { it.title }
        if (remainingArticles.isEmpty() || titles != articleTitles) {
            refill(candidates)
        }

        val selected = remainingArticles.first()
        remainingArticles = remainingArticles.drop(1)
        lastTitle = selected.title
        return selected
    }

    private fun refill(articles: List<NewsArticle>) {
        articleTitles = articles.map { it.title }
        remainingArticles = articles.shuffled(random).avoidLeadingRepeat()
    }

    private fun List<NewsArticle>.avoidLeadingRepeat(): List<NewsArticle> {
        if (size < 2 || first().title != lastTitle) {
            return this
        }

        val nextIndex = indexOfFirst { it.title != lastTitle }
        if (nextIndex <= 0) {
            return this
        }

        return toMutableList().apply {
            val replacement = this[nextIndex]
            this[nextIndex] = this[0]
            this[0] = replacement
        }
    }
}
