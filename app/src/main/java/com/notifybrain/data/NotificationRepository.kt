package com.notifybrain.data

import com.notifybrain.rules.DefaultRules
import com.notifybrain.rules.ProcessedNotification
import com.notifybrain.rules.RawNotification
import com.notifybrain.rules.RuleEngine
import kotlinx.coroutines.flow.Flow

class NotificationRepository(
    private val historyDao: NotificationHistoryDao,
    private val ruleDao: RuleDao,
    private val ruleEngine: RuleEngine = RuleEngine(),
) {
    val history: Flow<List<NotificationHistoryEntity>> = historyDao.observeAll()
    val rules: Flow<List<RuleEntity>> = ruleDao.observeAll()

    suspend fun requiresDynamicNews(raw: RawNotification): Boolean {
        ensureDefaultRules()
        return ruleEngine.requiresDynamicNotification(raw, ruleDao.enabledRules())
    }

    suspend fun processIncomingNotification(
        raw: RawNotification,
        overrideNotification: ProcessedNotification? = null,
        dynamicNewsNotification: ProcessedNotification? = null,
    ): NotificationHistoryEntity {
        ensureDefaultRules()
        val processed = overrideNotification
            ?: ruleEngine.process(
                raw = raw,
                rules = ruleDao.enabledRules(),
                dynamicNotification = dynamicNewsNotification,
            )
        val history = NotificationHistoryEntity(
            packageName = raw.packageName,
            originalTitle = raw.title,
            originalContent = raw.content,
            replacedTitle = processed.title,
            replacedContent = processed.content,
            timestamp = raw.timestamp,
        )
        val id = historyDao.insert(history)
        return history.copy(id = id)
    }

    suspend fun ensureDefaultRules() {
        if (ruleDao.count() == 0) {
            ruleDao.insertAll(DefaultRules.weChatRules())
        }
    }

    suspend fun upsertRule(rule: RuleEntity) {
        val normalized = rule.copy(
            name = rule.name.ifBlank { "未命名规则" },
            packageName = rule.packageName.ifBlank { WeChatPackages.WECHAT },
            createdAt = if (rule.id == 0L) System.currentTimeMillis() else rule.createdAt,
        )
        ruleDao.upsert(normalized)
    }

    suspend fun deleteRule(rule: RuleEntity) {
        ruleDao.delete(rule)
    }

    suspend fun clearHistory() {
        historyDao.clear()
    }
}
