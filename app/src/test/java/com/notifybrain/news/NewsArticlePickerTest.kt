package com.notifybrain.news

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import kotlin.random.Random

class NewsArticlePickerTest {
    @Test
    fun returnsDifferentArticlesBeforeRepeatingWhenMultipleArticlesExist() {
        val picker = NewsArticlePicker(Random(1))
        val articles = listOf(
            article("News A"),
            article("News B"),
            article("News C"),
        )

        val selected = List(3) {
            picker.next(articles)?.title
        }

        assertEquals(3, selected.toSet().size)
    }

    @Test
    fun avoidsRepeatingLastArticleWhenQueueRefills() {
        val picker = NewsArticlePicker(Random(4))
        val articles = listOf(
            article("News A"),
            article("News B"),
        )

        val first = picker.next(articles)
        val second = picker.next(articles)
        val third = picker.next(articles)

        assertNotEquals(second?.title, third?.title)
        assertEquals(setOf("News A", "News B"), setOf(first?.title, second?.title))
    }

    private fun article(title: String): NewsArticle {
        return NewsArticle(
            title = title,
            summary = "",
            link = "",
            source = "Test",
            publishedAt = "",
        )
    }
}
