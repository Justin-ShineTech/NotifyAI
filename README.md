# NotifyBrain

NotifyBrain 是一个 Android/Kotlin 通知助手原型，用于监听微信、抖音通知并发布完全自定义的替换通知。

## MVP 已实现

- `NotificationListenerService` 监听 `com.tencent.mm`、`com.ss.android.ugc.aweme`
- 提取通知 `packageName`、标题、内容、时间
- Room 保存 `NotificationHistory`
- 取消原始微信/抖音通知
- 通过 NotifyBrain 通知频道发布替换通知
- 本地规则引擎支持包名、关键词、正则和模板替换
- Material 3 Compose UI：设置、历史记录、规则管理
- 微信/抖音支持指定发件人过滤；不匹配时不取消原始通知
- 默认首页显示实时新闻，管理入口可进入通知助手设置/历史/规则
- 可选开启“用动态新闻替换通知”，命中通知会显示最新新闻标题和摘要
- 规则可单独开启动态新闻替换，命中该规则时优先使用百度热搜内容
- 可选配置服务器 API 上报，命中的原始通知会异步 POST 到远端服务

## 技术栈

- Kotlin
- MVVM
- Room Database
- Jetpack Compose Material 3
- Coroutines / Flow
- `minSdk = 29`，`targetSdk = 37`

## 运行前设置

1. 在 Android 系统设置中给 NotifyBrain 开启“通知使用权/通知访问”。
2. Android 13 及以上还需要允许 NotifyBrain 发布通知。
3. 保持“通知监听开关”开启，并按需打开“微信监听开关”或“抖音监听开关”。
4. “指定发件人”留空时不过滤；填写后仅拦截标题或内容包含该名称的通知。
5. 如需把命中通知替换为新闻内容，打开“用动态新闻替换通知”。
6. 如需上报拦截通知，编辑 `app/src/main/assets/notification_forwarding.json`：

```json
{
  "enabled": true,
  "apiUrl": "https://example.com/api/notifications",
  "bearerToken": "",
  "connectTimeoutMs": 8000,
  "readTimeoutMs": 8000
}
```

开启后，NotifyBrain 会把命中的原始通知异步发送为 `POST application/json`，请求体包含 `key`、`packageName`、`title`、`content`、`timestamp` 和 `forwardedAt`。`bearerToken` 留空时不会发送 `Authorization` 请求头。

## 默认规则示例

微信收到：

```text
项目群
请今晚完成 F10-2135
```

NotifyBrain 会替换为：

```text
【高优先级任务】
任务：F10-2135
截止时间：今晚
来源：项目群
```

## 后续扩展点

AI 模块可以接入 `POST /api/notification/process`，在 `NotificationRepository.processIncomingNotification` 中把本地 `RuleEngine` 的输出替换为远端摘要结果即可。
