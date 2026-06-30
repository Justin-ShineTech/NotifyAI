package com.notifybrain.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "NotificationRule")
data class RuleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val packageName: String = AppPackages.WECHAT,
    val keyword: String = "",
    val regex: String = "",
    val replacementTitle: String = "",
    val replacementContent: String = "",
    val useNewsReplacement: Boolean = false,
    val enabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
)

object AppPackages {
    const val WECHAT = "com.tencent.mm"
    const val DOUYIN = "com.ss.android.ugc.aweme"
}

object WeChatPackages {
    const val WECHAT = "com.tencent.mm"
}
