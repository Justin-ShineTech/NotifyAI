package com.notifybrain

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.notifybrain.ui.NotifyBrainScreen
import com.notifybrain.ui.theme.NotifyBrainTheme

class MainActivity : ComponentActivity() {
    private val viewModel: NotifyBrainViewModel by viewModels()
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) {
        viewModel.refreshNotificationAccess()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val state = viewModel.uiState.collectAsStateWithLifecycle()
            NotifyBrainTheme {
                NotifyBrainScreen(
                    state = state.value,
                    onOpenNotificationAccessSettings = ::openNotificationAccessSettings,
                    onRequestPostNotifications = ::requestPostNotifications,
                    onListeningEnabledChange = viewModel::setListeningEnabled,
                    onWeChatEnabledChange = viewModel::setWeChatEnabled,
                    onDouyinEnabledChange = viewModel::setDouyinEnabled,
                    onWeChatSenderFilterChange = viewModel::setWeChatSenderFilter,
                    onDouyinSenderFilterChange = viewModel::setDouyinSenderFilter,
                    onReplaceWithNewsChange = viewModel::setReplaceNotificationsWithNews,
                    onRefreshNews = viewModel::refreshNews,
                    onSourceNameChange = viewModel::setSourceName,
                    onIconChange = viewModel::setIcon,
                    onColorChange = viewModel::setColor,
                    onUpsertRule = viewModel::upsertRule,
                    onDeleteRule = viewModel::deleteRule,
                    onClearHistory = viewModel::clearHistory,
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshNotificationAccess()
    }

    private fun openNotificationAccessSettings() {
        startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
    }

    private fun requestPostNotifications() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
