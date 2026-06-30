package com.notifybrain.settings

import androidx.annotation.ColorInt
import androidx.annotation.DrawableRes
import com.notifybrain.R

data class UserSettings(
    val listeningEnabled: Boolean = true,
    val weChatEnabled: Boolean = true,
    val douyinEnabled: Boolean = false,
    val weChatSenderFilter: String = "",
    val douyinSenderFilter: String = "",
    val replaceNotificationsWithNews: Boolean = false,
    val sourceName: String = "NotifyBrain",
    val icon: NotificationIconOption = NotificationIconOption.AI,
    val color: NotificationColorOption = NotificationColorOption.BLUE,
)

enum class NotificationIconOption(
    val label: String,
    @param:DrawableRes val drawableRes: Int,
) {
    AI("ic_ai", R.drawable.ic_ai),
    ROBOT("ic_robot", R.drawable.ic_robot),
    PROJECT("ic_project", R.drawable.ic_project);

    companion object {
        fun fromName(name: String?): NotificationIconOption {
            return entries.firstOrNull { it.name == name } ?: AI
        }
    }
}

enum class NotificationColorOption(
    val label: String,
    @param:ColorInt val argb: Int,
) {
    BLUE("蓝色", 0xFF2F6FED.toInt()),
    GREEN("绿色", 0xFF209668.toInt()),
    RED("红色", 0xFFD32F2F.toInt());

    companion object {
        fun fromName(name: String?): NotificationColorOption {
            return entries.firstOrNull { it.name == name } ?: BLUE
        }
    }
}
