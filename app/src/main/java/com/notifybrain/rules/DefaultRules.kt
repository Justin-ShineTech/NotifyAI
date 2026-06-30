package com.notifybrain.rules

import com.notifybrain.data.RuleEntity
import com.notifybrain.data.WeChatPackages

object DefaultRules {
    fun weChatRules(): List<RuleEntity> {
        return listOf(
            RuleEntity(
                name = "F10 任务识别",
                packageName = WeChatPackages.WECHAT,
                regex = """F10-\d+""",
                replacementTitle = "【高优先级任务】",
                replacementContent = "任务：{taskId}\n截止时间：{deadline}\n来源：{source}",
                enabled = true,
            ),
            RuleEntity(
                name = "Code Review 替换",
                packageName = WeChatPackages.WECHAT,
                keyword = "Code Review",
                replacementTitle = "代码评审任务",
                replacementContent = "来源：{source}\n内容：{content}",
                enabled = true,
            ),
        )
    }
}
