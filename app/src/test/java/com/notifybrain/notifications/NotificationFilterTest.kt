package com.notifybrain.notifications

import com.notifybrain.data.AppPackages
import com.notifybrain.rules.RawNotification
import com.notifybrain.settings.UserSettings
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationFilterTest {
    @Test
    fun skipsWechatWhenSenderDoesNotMatch() {
        val raw = rawNotification(
            packageName = AppPackages.WECHAT,
            title = "项目群",
            content = "请今晚完成 F10-2135",
        )
        val settings = UserSettings(
            weChatEnabled = true,
            weChatSenderFilter = "老板",
        )

        assertFalse(NotificationFilter.shouldIntercept(raw, settings))
    }

    @Test
    fun interceptsWechatWhenSenderMatchesTitle() {
        val raw = rawNotification(
            packageName = AppPackages.WECHAT,
            title = "老板",
            content = "请今晚完成 F10-2135",
        )
        val settings = UserSettings(
            weChatEnabled = true,
            weChatSenderFilter = "老板",
        )

        assertTrue(NotificationFilter.shouldIntercept(raw, settings))
    }

    @Test
    fun interceptsDouyinWhenSenderFilterIsBlankAndDouyinEnabled() {
        val raw = rawNotification(
            packageName = AppPackages.DOUYIN,
            title = "抖音",
            content = "有人评论了你的作品",
        )
        val settings = UserSettings(douyinEnabled = true)

        assertTrue(NotificationFilter.shouldIntercept(raw, settings))
    }

    private fun rawNotification(
        packageName: String,
        title: String,
        content: String,
    ): RawNotification {
        return RawNotification(
            key = "key",
            packageName = packageName,
            title = title,
            content = content,
            timestamp = 1L,
        )
    }
}
