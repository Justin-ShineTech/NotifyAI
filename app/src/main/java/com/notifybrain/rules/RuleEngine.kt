package com.notifybrain.rules

import com.notifybrain.data.AppPackages
import com.notifybrain.data.RuleEntity

class RuleEngine {
    fun process(
        raw: RawNotification,
        rules: List<RuleEntity>,
        dynamicNotification: ProcessedNotification? = null,
    ): ProcessedNotification {
        val firstMatch = rules.firstOrNull { it.matches(raw) }
        if (firstMatch != null) {
            if (firstMatch.useNewsReplacement && dynamicNotification != null) {
                return dynamicNotification
            }
            return firstMatch.render(raw)
        }

        return buildDefaultRewrite(raw)
    }

    fun requiresDynamicNotification(raw: RawNotification, rules: List<RuleEntity>): Boolean {
        return rules.firstOrNull { it.matches(raw) }?.useNewsReplacement == true
    }

    private fun RuleEntity.matches(raw: RawNotification): Boolean {
        if (packageName.isNotBlank() && packageName != raw.packageName) {
            return false
        }

        val searchable = "${raw.title}\n${raw.content}"
        val keywordMatches = keyword.isBlank() || searchable.contains(keyword, ignoreCase = true)
        val regexMatches = regex.isBlank() || runCatching {
            Regex(regex).containsMatchIn(searchable)
        }.getOrDefault(false)

        return keywordMatches && regexMatches
    }

    private fun RuleEntity.render(raw: RawNotification): ProcessedNotification {
        val taskId = taskIdPattern.find("${raw.title}\n${raw.content}")?.value.orEmpty()
        val deadline = detectDeadline(raw.content) ?: "未识别"
        val title = replacementTitle
            .ifBlank { raw.title.ifBlank { "NotifyBrain" } }
            .renderTemplate(raw, taskId, deadline)
        val content = replacementContent
            .ifBlank { raw.content.ifBlank { "有新消息" } }
            .renderTemplate(raw, taskId, deadline)
            .lineSequence()
            .filter { it.isNotBlank() }
            .joinToString("\n")

        return ProcessedNotification(title = title, content = content)
    }

    private fun buildDefaultRewrite(raw: RawNotification): ProcessedNotification {
        val searchable = "${raw.title}\n${raw.content}"
        val taskId = taskIdPattern.find(searchable)?.value
        val source = raw.title.ifBlank { defaultSourceName(raw.packageName) }

        if (taskId != null) {
            val priority = if (urgentPattern.containsMatchIn(searchable)) "高" else "普通"
            val deadline = detectDeadline(raw.content)
            val content = buildList {
                add("任务：$taskId")
                add("优先级：$priority")
                if (deadline != null) {
                    add("截止时间：$deadline")
                }
                add("来源：$source")
            }.joinToString("\n")

            return ProcessedNotification(
                title = if (priority == "高") "【高优先级任务】" else "任务提醒",
                content = content,
            )
        }

        return ProcessedNotification(
            title = raw.title.ifBlank { "${defaultSourceName(raw.packageName)}通知" },
            content = raw.content.ifBlank { "有新消息" },
        )
    }

    private fun String.renderTemplate(raw: RawNotification, taskId: String, deadline: String): String {
        return replace("{source}", raw.title.ifBlank { defaultSourceName(raw.packageName) })
            .replace("{title}", raw.title)
            .replace("{content}", raw.content)
            .replace("{package}", raw.packageName)
            .replace("{taskId}", taskId)
            .replace("{deadline}", deadline)
    }

    private fun defaultSourceName(packageName: String): String {
        return when (packageName) {
            AppPackages.DOUYIN -> "抖音"
            AppPackages.WECHAT -> "微信"
            else -> "应用"
        }
    }

    private fun detectDeadline(content: String): String? {
        return when {
            "今晚" in content -> "今晚"
            "今天" in content -> "今天"
            "明天" in content -> "明天"
            "本周" in content -> "本周"
            else -> null
        }
    }

    companion object {
        private val taskIdPattern = Regex("""F10-\d+""")
        private val urgentPattern = Regex("""(?i)\b(urgent|jira|ticket|review)\b|紧急|今晚|尽快|高优先级""")
    }
}
