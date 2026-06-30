package com.notifybrain.rules

import com.notifybrain.data.AppPackages
import com.notifybrain.data.RuleEntity
import com.notifybrain.data.WeChatPackages
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RuleEngineTest {
    private val engine = RuleEngine()

    @Test
    fun usesDynamicNewsWhenMatchedRuleRequestsIt() {
        val raw = RawNotification(
            key = "key",
            packageName = WeChatPackages.WECHAT,
            title = "sender",
            content = "please replace with news",
            timestamp = 1L,
        )
        val dynamicNotification = ProcessedNotification(
            title = "Baidu hot topic",
            content = "Latest hot-search summary",
        )

        val processed = engine.process(
            raw = raw,
            rules = listOf(
                RuleEntity(
                    name = "News replacement",
                    packageName = WeChatPackages.WECHAT,
                    keyword = "news",
                    replacementTitle = "Fallback title",
                    replacementContent = "Fallback content",
                    useNewsReplacement = true,
                ),
            ),
            dynamicNotification = dynamicNotification,
        )

        assertEquals(dynamicNotification, processed)
    }

    @Test
    fun rewritesF10TaskWithDeadline() {
        val raw = RawNotification(
            key = "key",
            packageName = WeChatPackages.WECHAT,
            title = "项目群",
            content = "请今晚完成 F10-2135",
            timestamp = 1L,
        )

        val processed = engine.process(raw, DefaultRules.weChatRules())

        assertEquals("【高优先级任务】", processed.title)
        assertTrue(processed.content.contains("任务：F10-2135"))
        assertTrue(processed.content.contains("截止时间：今晚"))
        assertTrue(processed.content.contains("来源：项目群"))
    }

    @Test
    fun appliesKeywordReplacementRule() {
        val raw = RawNotification(
            key = "key",
            packageName = WeChatPackages.WECHAT,
            title = "研发群",
            content = "Code Review 已经发起",
            timestamp = 1L,
        )

        val processed = engine.process(raw, DefaultRules.weChatRules())

        assertEquals("代码评审任务", processed.title)
        assertTrue(processed.content.contains("来源：研发群"))
        assertTrue(processed.content.contains("Code Review 已经发起"))
    }

    @Test
    fun usesDouyinFallbackNameForDouyinNotifications() {
        val raw = RawNotification(
            key = "key",
            packageName = AppPackages.DOUYIN,
            title = "",
            content = "有人点赞了你的作品",
            timestamp = 1L,
        )

        val processed = engine.process(raw, DefaultRules.weChatRules())

        assertEquals("抖音通知", processed.title)
        assertEquals("有人点赞了你的作品", processed.content)
    }
}
