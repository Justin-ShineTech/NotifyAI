package com.notifybrain.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.notifybrain.NotifyBrainUiState
import com.notifybrain.data.AppPackages
import com.notifybrain.data.NotificationHistoryEntity
import com.notifybrain.data.RuleEntity
import com.notifybrain.news.NewsArticle
import com.notifybrain.data.WeChatPackages
import com.notifybrain.settings.NotificationColorOption
import com.notifybrain.settings.NotificationIconOption
import com.notifybrain.settings.UserSettings
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotifyBrainScreen(
    state: NotifyBrainUiState,
    onOpenNotificationAccessSettings: () -> Unit,
    onRequestPostNotifications: () -> Unit,
    onListeningEnabledChange: (Boolean) -> Unit,
    onWeChatEnabledChange: (Boolean) -> Unit,
    onDouyinEnabledChange: (Boolean) -> Unit,
    onWeChatSenderFilterChange: (String) -> Unit,
    onDouyinSenderFilterChange: (String) -> Unit,
    onReplaceWithNewsChange: (Boolean) -> Unit,
    onRefreshNews: () -> Unit,
    onSourceNameChange: (String) -> Unit,
    onIconChange: (NotificationIconOption) -> Unit,
    onColorChange: (NotificationColorOption) -> Unit,
    onUpsertRule: (RuleEntity) -> Unit,
    onDeleteRule: (RuleEntity) -> Unit,
    onClearHistory: () -> Unit,
) {
    var selectedTab by rememberSaveable { mutableStateOf(MainTab.SETTINGS) }
    var managementVisible by rememberSaveable { mutableStateOf(false) }

    if (!managementVisible) {
        NewsHomeScreen(
            state = state,
            onRefreshNews = onRefreshNews,
            onOpenManagement = { managementVisible = true },
        )
        return
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                navigationIcon = {
                    IconButton(onClick = { managementVisible = false }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "返回新闻")
                    }
                },
                title = {
                    Text(
                        text = "通知助手管理",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
            )
        },
        bottomBar = {
            NavigationBar {
                MainTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) },
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (selectedTab) {
                MainTab.SETTINGS -> SettingsScreen(
                    state = state,
                    onOpenNotificationAccessSettings = onOpenNotificationAccessSettings,
                    onRequestPostNotifications = onRequestPostNotifications,
                    onListeningEnabledChange = onListeningEnabledChange,
                    onWeChatEnabledChange = onWeChatEnabledChange,
                    onDouyinEnabledChange = onDouyinEnabledChange,
                    onWeChatSenderFilterChange = onWeChatSenderFilterChange,
                    onDouyinSenderFilterChange = onDouyinSenderFilterChange,
                    onReplaceWithNewsChange = onReplaceWithNewsChange,
                    onSourceNameChange = onSourceNameChange,
                    onIconChange = onIconChange,
                    onColorChange = onColorChange,
                )

                MainTab.HISTORY -> HistoryScreen(
                    history = state.history,
                    onClearHistory = onClearHistory,
                )

                MainTab.RULES -> RulesScreen(
                    rules = state.rules,
                    onUpsertRule = onUpsertRule,
                    onDeleteRule = onDeleteRule,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NewsHomeScreen(
    state: NotifyBrainUiState,
    onRefreshNews: () -> Unit,
    onOpenManagement: () -> Unit,
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "今日动态",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                actions = {
                    IconButton(onClick = onRefreshNews) {
                        Icon(Icons.Filled.Refresh, contentDescription = "刷新新闻")
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                ElevatedCard(shape = RoundedCornerShape(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "实时新闻",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "通知助手管理入口保持可见，便于你随时查看和调整拦截设置",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = false,
                            onCheckedChange = { enabled ->
                                if (enabled) {
                                    onOpenManagement()
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                checkedTrackColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                checkedBorderColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                uncheckedThumbColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                uncheckedBorderColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            ),
                        )
                    }
                }
            }

            if (state.newsFeed.isLoading && state.newsFeed.articles.isEmpty()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }

            state.newsFeed.errorMessage?.let { errorMessage ->
                item {
                    ElevatedCard(shape = RoundedCornerShape(8.dp)) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "新闻刷新失败",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = errorMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            TextButton(onClick = onRefreshNews) {
                                Text("重新刷新")
                            }
                        }
                    }
                }
            }

            items(state.newsFeed.articles, key = { it.link.ifBlank { it.title } }) { article ->
                NewsArticleCard(article)
            }
        }
    }
}

@Composable
private fun NewsArticleCard(article: NewsArticle) {
    ElevatedCard(shape = RoundedCornerShape(8.dp)) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = article.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            if (article.summary.isNotBlank()) {
                Text(
                    text = article.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = {},
                    label = { Text(article.source.ifBlank { "新闻" }) },
                )
                if (article.publishedAt.isNotBlank()) {
                    AssistChip(
                        onClick = {},
                        label = { Text(article.publishedAt) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    state: NotifyBrainUiState,
    onOpenNotificationAccessSettings: () -> Unit,
    onRequestPostNotifications: () -> Unit,
    onListeningEnabledChange: (Boolean) -> Unit,
    onWeChatEnabledChange: (Boolean) -> Unit,
    onDouyinEnabledChange: (Boolean) -> Unit,
    onWeChatSenderFilterChange: (String) -> Unit,
    onDouyinSenderFilterChange: (String) -> Unit,
    onReplaceWithNewsChange: (Boolean) -> Unit,
    onSourceNameChange: (String) -> Unit,
    onIconChange: (NotificationIconOption) -> Unit,
    onColorChange: (NotificationColorOption) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            PermissionCard(
                notificationAccessEnabled = state.notificationAccessEnabled,
                onOpenNotificationAccessSettings = onOpenNotificationAccessSettings,
                onRequestPostNotifications = onRequestPostNotifications,
            )
        }

        item {
            SettingsSwitchRow(
                title = "通知监听开关",
                supportingText = "控制 NotifyBrain 是否处理收到的通知",
                checked = state.settings.listeningEnabled,
                onCheckedChange = onListeningEnabledChange,
            )
        }

        item {
            SettingsSwitchRow(
                title = "微信监听开关",
                supportingText = "第一阶段仅处理 com.tencent.mm",
                checked = state.settings.weChatEnabled,
                onCheckedChange = onWeChatEnabledChange,
            )
        }

        item {
            SenderFilterField(
                value = state.settings.weChatSenderFilter,
                onValueChange = onWeChatSenderFilterChange,
                label = "微信指定发件人",
                placeholder = "项目群 / 张三",
            )
        }

        item {
            SettingsSwitchRow(
                title = "抖音监听开关",
                supportingText = "处理 com.ss.android.ugc.aweme",
                checked = state.settings.douyinEnabled,
                onCheckedChange = onDouyinEnabledChange,
            )
        }

        item {
            SenderFilterField(
                value = state.settings.douyinSenderFilter,
                onValueChange = onDouyinSenderFilterChange,
                label = "抖音指定发件人",
                placeholder = "账号名 / 抖音",
            )
        }

        item {
            SettingsSwitchRow(
                title = "用动态新闻替换通知",
                supportingText = "开启后，命中的微信/抖音通知会改写为首页抓取到的最新新闻",
                checked = state.settings.replaceNotificationsWithNews,
                onCheckedChange = onReplaceWithNewsChange,
            )
        }

        item {
            NotificationAppearanceSettings(
                settings = state.settings,
                onSourceNameChange = onSourceNameChange,
                onIconChange = onIconChange,
                onColorChange = onColorChange,
            )
        }
    }
}

@Composable
private fun SenderFilterField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            placeholder = { Text(placeholder) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = "留空表示拦截该应用所有通知；填写后只拦截标题或内容匹配的通知",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun PermissionCard(
    notificationAccessEnabled: Boolean,
    onOpenNotificationAccessSettings: () -> Unit,
    onRequestPostNotifications: () -> Unit,
) {
    val containerColor = if (notificationAccessEnabled) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.errorContainer
    }
    val statusText = if (notificationAccessEnabled) "已授权" else "未授权"
    val statusIcon = if (notificationAccessEnabled) Icons.Filled.CheckCircle else Icons.Filled.Warning

    ElevatedCard(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = containerColor),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(statusIcon, contentDescription = null)
                Text(
                    text = "通知访问权限",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.weight(1f))
                AssistChip(
                    onClick = onOpenNotificationAccessSettings,
                    label = { Text(statusText) },
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState()),
            ) {
                TextButton(onClick = onOpenNotificationAccessSettings) {
                    Text("系统通知访问")
                }
                TextButton(onClick = onRequestPostNotifications) {
                    Text("发布通知权限")
                }
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    supportingText: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = supportingText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun NotificationAppearanceSettings(
    settings: UserSettings,
    onSourceNameChange: (String) -> Unit,
    onIconChange: (NotificationIconOption) -> Unit,
    onColorChange: (NotificationColorOption) -> Unit,
) {
    var sourceName by remember { mutableStateOf(settings.sourceName) }
    LaunchedEffect(settings.sourceName) {
        sourceName = settings.sourceName
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = "替换通知外观",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        OutlinedTextField(
            value = sourceName,
            onValueChange = {
                sourceName = it
                onSourceNameChange(it)
            },
            label = { Text("自定义来源名称") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OptionRow(title = "图标") {
            NotificationIconOption.entries.forEach { option ->
                FilterChip(
                    selected = settings.icon == option,
                    onClick = { onIconChange(option) },
                    label = { Text(option.label) },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(option.drawableRes),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                )
            }
        }
        OptionRow(title = "颜色") {
            NotificationColorOption.entries.forEach { option ->
                FilterChip(
                    selected = settings.color == option,
                    onClick = { onColorChange(option) },
                    label = { Text(option.label) },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(Color(option.argb)),
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun OptionRow(
    title: String,
    content: @Composable RowScope.() -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            content = content,
        )
    }
}

@Composable
private fun HistoryScreen(
    history: List<NotificationHistoryEntity>,
    onClearHistory: () -> Unit,
) {
    var selectedFilter by rememberSaveable { mutableStateOf(HistoryFilter.ALL) }
    var selectedHistory by remember { mutableStateOf<NotificationHistoryEntity?>(null) }

    if (history.isEmpty()) {
        EmptyState(
            icon = Icons.Filled.History,
            title = "暂无历史记录",
            body = "收到并替换微信或抖音通知后会出现在这里",
        )
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "通知历史",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.weight(1f))
                TextButton(onClick = onClearHistory) {
                    Text("清空")
                }
            }
        }
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                HistoryFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text("${filter.label} ${history.count(filter::matches)}") },
                    )
                }
            }
        }

        val filteredHistory = history.filter(selectedFilter::matches)
        if (filteredHistory.isEmpty()) {
            item {
                EmptyHistoryFilterState(selectedFilter)
            }
        } else {
            items(filteredHistory, key = { it.id }) { item ->
                HistoryCard(
                    history = item,
                    onClick = { selectedHistory = item },
                )
            }
        }
    }

    selectedHistory?.let { historyItem ->
        HistoryDetailDialog(
            history = historyItem,
            onDismiss = { selectedHistory = null },
        )
    }
}

@Composable
private fun EmptyHistoryFilterState(filter: HistoryFilter) {
    ElevatedCard(shape = RoundedCornerShape(8.dp)) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = "${filter.label}暂无记录",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "切换筛选或等待新的匹配通知进入历史",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun HistoryCard(
    history: NotificationHistoryEntity,
    onClick: () -> Unit,
) {
    ElevatedCard(
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AssistChip(
                    onClick = onClick,
                    label = { Text(history.appDisplayName()) },
                )
                Text(
                    text = history.timestamp.formatTimestamp(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = history.senderDisplayName(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            HistoryBlock(
                label = "原始通知",
                title = history.originalTitle,
                content = history.originalContent,
            )
            HistoryBlock(
                label = "替换通知",
                title = history.replacedTitle,
                content = history.replacedContent,
            )
        }
    }
}

@Composable
private fun HistoryDetailDialog(
    history: NotificationHistoryEntity,
    onDismiss: () -> Unit,
) {
    val clipboardManager = LocalClipboardManager.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${history.appDisplayName()}通知详情") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CopyableDetailField(
                    label = "历史ID",
                    value = history.id.toString(),
                    onCopy = { clipboardManager.setText(AnnotatedString(it)) },
                )
                CopyableDetailField(
                    label = "应用",
                    value = history.appDisplayName(),
                    onCopy = { clipboardManager.setText(AnnotatedString(it)) },
                )
                CopyableDetailField(
                    label = "包名",
                    value = history.packageName,
                    onCopy = { clipboardManager.setText(AnnotatedString(it)) },
                )
                CopyableDetailField(
                    label = "发件人 / 标题",
                    value = history.originalTitle.ifBlank { "无标题" },
                    onCopy = { clipboardManager.setText(AnnotatedString(it)) },
                )
                CopyableDetailField(
                    label = "原始内容",
                    value = history.originalContent.ifBlank { "无内容" },
                    onCopy = { clipboardManager.setText(AnnotatedString(it)) },
                )
                CopyableDetailField(
                    label = "替换标题",
                    value = history.replacedTitle.ifBlank { "无标题" },
                    onCopy = { clipboardManager.setText(AnnotatedString(it)) },
                )
                CopyableDetailField(
                    label = "替换内容",
                    value = history.replacedContent.ifBlank { "无内容" },
                    onCopy = { clipboardManager.setText(AnnotatedString(it)) },
                )
                CopyableDetailField(
                    label = "时间",
                    value = history.timestamp.formatTimestamp(),
                    onCopy = { clipboardManager.setText(AnnotatedString(it)) },
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("关闭")
            }
        },
    )
}

@Composable
private fun CopyableDetailField(
    label: String,
    value: String,
    onCopy: (String) -> Unit,
) {
    ElevatedCard(shape = RoundedCornerShape(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            IconButton(onClick = { onCopy(value) }) {
                Icon(Icons.Filled.ContentCopy, contentDescription = "复制$label")
            }
        }
    }
}

@Composable
private fun HistoryBlock(label: String, title: String, content: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = title.ifBlank { "无标题" },
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = content.ifBlank { "无内容" },
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun RulesScreen(
    rules: List<RuleEntity>,
    onUpsertRule: (RuleEntity) -> Unit,
    onDeleteRule: (RuleEntity) -> Unit,
) {
    var editingRule by remember { mutableStateOf<RuleEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        if (rules.isEmpty()) {
            EmptyState(
                icon = Icons.Filled.Tune,
                title = "暂无规则",
                body = "新增规则后可按应用、关键词或正则重写通知",
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Text(
                        text = "规则管理",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
                items(rules, key = { it.id }) { rule ->
                    RuleCard(
                        rule = rule,
                        onEdit = {
                            editingRule = rule
                            showEditor = true
                        },
                        onToggle = { enabled ->
                            onUpsertRule(rule.copy(enabled = enabled))
                        },
                        onDelete = { onDeleteRule(rule) },
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = {
                editingRule = null
                showEditor = true
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(24.dp),
        ) {
            Icon(Icons.Filled.Add, contentDescription = "新增规则")
        }
    }

    if (showEditor) {
        RuleEditorDialog(
            initialRule = editingRule,
            onDismiss = { showEditor = false },
            onSave = {
                onUpsertRule(it)
                showEditor = false
            },
        )
    }
}

@Composable
private fun RuleCard(
    rule: RuleEntity,
    onEdit: () -> Unit,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit,
) {
    ElevatedCard(shape = RoundedCornerShape(8.dp)) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = rule.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = rule.packageName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(checked = rule.enabled, onCheckedChange = onToggle)
                IconButton(onClick = onEdit) {
                    Icon(Icons.Filled.Edit, contentDescription = "修改规则")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "删除规则")
                }
            }
            RuleMeta(label = "关键词", value = rule.keyword)
            RuleMeta(label = "正则", value = rule.regex)
            RuleMeta(label = "替换标题", value = rule.replacementTitle)
            RuleMeta(label = "替换内容", value = rule.replacementContent)
            if (rule.useNewsReplacement) {
                RuleMeta(label = "动态新闻", value = "开启，命中后使用百度热搜替换通知")
            }
        }
    }
}

@Composable
private fun RuleMeta(label: String, value: String) {
    if (value.isBlank()) return

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.width(64.dp),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun RuleEditorDialog(
    initialRule: RuleEntity?,
    onDismiss: () -> Unit,
    onSave: (RuleEntity) -> Unit,
) {
    val seed = remember(initialRule) {
        initialRule ?: RuleEntity(
            name = "",
            packageName = WeChatPackages.WECHAT,
        )
    }
    var name by remember(seed.id) { mutableStateOf(seed.name) }
    var packageName by remember(seed.id) { mutableStateOf(seed.packageName) }
    var keyword by remember(seed.id) { mutableStateOf(seed.keyword) }
    var regex by remember(seed.id) { mutableStateOf(seed.regex) }
    var replacementTitle by remember(seed.id) { mutableStateOf(seed.replacementTitle) }
    var replacementContent by remember(seed.id) { mutableStateOf(seed.replacementContent) }
    var useNewsReplacement by remember(seed.id) { mutableStateOf(seed.useNewsReplacement) }
    var enabled by remember(seed.id) { mutableStateOf(seed.enabled) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialRule == null) "新增规则" else "修改规则") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("规则名称") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = packageName,
                    onValueChange = { packageName = it },
                    label = { Text("应用包名") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = keyword,
                    onValueChange = { keyword = it },
                    label = { Text("关键词") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = regex,
                    onValueChange = { regex = it },
                    label = { Text("正则") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = replacementTitle,
                    onValueChange = { replacementTitle = it },
                    label = { Text("替换标题") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = replacementContent,
                    onValueChange = { replacementContent = it },
                    label = { Text("替换内容") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
                SettingsSwitchRow(
                    title = "使用动态新闻替换",
                    supportingText = "开启后，规则命中时使用首页抓取到的百度热搜；标题/内容作为备用",
                    checked = useNewsReplacement,
                    onCheckedChange = { useNewsReplacement = it },
                )
                SettingsSwitchRow(
                    title = "启用规则",
                    supportingText = "关闭后保留配置但不参与匹配",
                    checked = enabled,
                    onCheckedChange = { enabled = it },
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        seed.copy(
                            name = name,
                            packageName = packageName,
                            keyword = keyword,
                            regex = regex,
                            replacementTitle = replacementTitle,
                            replacementContent = replacementContent,
                            useNewsReplacement = useNewsReplacement,
                            enabled = enabled,
                        ),
                    )
                },
            ) {
                Text("保存")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        },
    )
}

@Composable
private fun EmptyState(
    icon: ImageVector,
    title: String,
    body: String,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}

private enum class MainTab(
    val label: String,
    val icon: ImageVector,
) {
    SETTINGS("设置", Icons.Filled.Settings),
    HISTORY("历史", Icons.Filled.History),
    RULES("规则", Icons.Filled.Tune),
}

private enum class HistoryFilter(val label: String) {
    ALL("全部"),
    WECHAT("微信"),
    DOUYIN("抖音");

    fun matches(history: NotificationHistoryEntity): Boolean {
        return when (this) {
            ALL -> true
            WECHAT -> history.packageName == AppPackages.WECHAT
            DOUYIN -> history.packageName == AppPackages.DOUYIN
        }
    }
}

private fun NotificationHistoryEntity.appDisplayName(): String {
    return when (packageName) {
        AppPackages.WECHAT -> "微信"
        AppPackages.DOUYIN -> "抖音"
        else -> packageName
    }
}

private fun NotificationHistoryEntity.senderDisplayName(): String {
    return originalTitle.ifBlank {
        when (packageName) {
            AppPackages.WECHAT -> "微信通知"
            AppPackages.DOUYIN -> "抖音通知"
            else -> "未知发件人"
        }
    }
}

private fun Long.formatTimestamp(): String {
    return Instant.ofEpochMilli(this)
        .atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
}
