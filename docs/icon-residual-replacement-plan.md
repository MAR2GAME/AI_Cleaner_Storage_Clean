# 已替换图标全场景接管方案

> 执行状态：已按本口径完成（2026-12-18）。旧引用已迁到新版图标，被替换的旧资源已清理；未提供新版的图标保持原样。

## 1. 口径

只处理已经提供过新版的图标，把它们原来承担的角色在**所有使用位置**接完：

- 文件管理新版图标：Screenshots、Videos、Audios、Large Files、Duplicate Files、Documents。
- 工具箱新版图标：App Usage、Notification Cleaner、WhatsApp Cleaner、Network Usage、Network Scan、Network Speed。
- 结果页新版 3D 图标：垃圾清理、设备信息、电池信息、通知清理、WhatsApp 清理、网络用量、网络扫描。

不在本次范围内：Photos、Similar Photos、Photo Privacy、病毒查杀、应用锁、WhatsApp 的 Images/Databases/Other 分类、常驻通知图标、SDK 默认内容图标等没有提供新版的旧图，保持原样。

本次不新增设计稿；全部映射使用已经提供的新图，以及从现有 3D 原始素材重新导出高分辨率版本。

## 2. 统一映射规则

- 工具功能：优先用新版 3D 图标；没有 3D 的 App Usage、Video 使用新版平面图标。
- 文件类型：用新版文件管理平面图标。
- 结果页已经完成的 3D 推荐卡片不回退。
- 推送内容仍然只改 `ic_push_custom_N` 的别名目标，不改 `notification_content.json` 里的 `custom_N` 编号。
- 旧资源在引用全部迁走后再删除，不覆盖仍在其他范围使用的原资源名。

## 3. SDK 推送图标

修改 `app/src/main/res/values/notification_custom_icons.xml`：

| Push ID | 对应功能 | 当前 | 替换为 |
|---|---|---|---|
| custom_1 | 垃圾清理 | `junk_cleaning_trash_figma` | `ic_tool_feature_junk_clean` |
| custom_2 | 病毒查杀 | `home_virus_figma_cropped` | 不改，没有新版 |
| custom_3 | 应用锁 | `home_app_lock_figma` | 不改，没有新版 |
| custom_4 | 照片/相似照片 | `ic_similar_photos` | 不改，没有新版 |
| custom_5 | 视频 | `ic_videos` | `ic_file_manager_videos` |
| custom_6 | 应用使用 | `ic_scan_app_usage` | `ic_toolbox_app_usage` |
| custom_7 | 电池信息 | `ic_battery` | `ic_tool_feature_battery_info` |
| custom_8 | 通知清理 | `ic_notification_cleaner` | `ic_tool_feature_notification_cleaner` |
| custom_9 | WhatsApp 清理 | `ic_whats_app_cleaner` | `ic_tool_feature_whatsapp_cleaner` |
| custom_10 | 网络用量/扫描/测速 | `ic_network_scan` | `ic_tool_feature_network_scan` |

`custom_10` 同时覆盖三个网络功能，默认沿用现在的网络扫描（Wi-Fi）语义。7 个 3D 资源已从原始素材重新导出为 320×320 WebP，同时覆盖结果页 44dp、推送 55dp 和扫描中心 74dp，避免在更高密度设备上放大。

## 4. 功能内部

### 4.1 Toolbox 顶部快捷入口

`app/src/main/java/com/aicleanerstorage/spaceclean/app/view/home/ui/part/ToolBoxTabContent.kt`：

- 设备信息：`ic_device_phone` → `ic_tool_feature_device_info`
- 电池使用情况：`ic_battery` → `ic_tool_feature_battery_info`

### 4.2 首页退出提示

`app/src/main/java/com/aicleanerstorage/spaceclean/app/view/home/interaction/ToolNotificationSpec.kt`：

- 设备信息 → `ic_tool_feature_device_info`
- 垃圾清理 → `ic_tool_feature_junk_clean`
- 电池信息 → `ic_tool_feature_battery_info`
- 网络扫描 → `ic_tool_feature_network_scan`
- 网络用量 → `ic_tool_feature_network_usage`
- 通知清理 → `ic_tool_feature_notification_cleaner`

通知清理走专用弹窗时不绘制这个图标，但配置引用仍需要换掉，避免留下无效旧引用。

### 4.3 WhatsApp 清理页

`app/src/main/java/com/aicleanerstorage/spaceclean/app/view/whatsappcleaner/ui/part/WhatsAppScanResultContent.kt`：

- 顶部 Logo：`ic_whats_app_cleaner` → `ic_tool_feature_whatsapp_cleaner`
- Videos 分类：`ic_videos` → `ic_file_manager_videos`
- Audios 分类：`ic_audios` → `ic_file_manager_audios`
- Documents 分类：`ic_documents` → `ic_file_manager_documents`

Images、Databases、Other 没有新版，不动。

### 4.4 File Manager 内部文件行

- `app/src/main/java/com/aicleanerstorage/spaceclean/app/view/common/files/ui/part/FileManagerBrowserViews.kt`
  - 音频行：`ic_audio_yellow` → `ic_file_manager_audios`
  - 文档行：`ic_file_yellow` → `ic_file_manager_documents`
- `app/src/main/java/com/aicleanerstorage/spaceclean/app/view/common/files/ui/part/FileAudioContent.kt`
  - `ic_audio_yellow` → `ic_file_manager_audios`
- `app/src/main/java/com/aicleanerstorage/spaceclean/app/view/duplicates/ui/part/DuplicateFileGroupList.kt`
  - `ic_file_yellow` → `ic_file_manager_documents`

## 5. 扫描动画中心图标

这些位置使用 `ToolboxScanningContent`，中心图标按 74dp 显示并裁成圆角方块。3D 图标统一使用已经从原始素材导出的 320×320 版本。

| 页面 | 当前中心图标 | 替换为 |
|---|---|---|
| App Usage | `ic_scan_app_usage` | `ic_toolbox_app_usage`（新版矢量，可缩放） |
| Network Usage | `ic_scan_app_usage` | `ic_tool_feature_network_usage` |
| Notification Cleaner | `ic_scan_notification_clean` | `ic_tool_feature_notification_cleaner` |
| WhatsApp Cleaner | `ic_scan_whatsapp_cleanner` | `ic_tool_feature_whatsapp_cleaner` |
| Device Info | `ic_scan_device_info` | `ic_tool_feature_device_info` |
| Battery Info | `ic_scan_battery_info` | `ic_tool_feature_battery_info` |
| Junk Clean 动画 | `junk_cleaning_trash_figma` | `ic_tool_feature_junk_clean` |

对应文件：

- `app/src/main/java/com/aicleanerstorage/spaceclean/app/view/appusage/ui/AppUsageScreen.kt`
- `app/src/main/java/com/aicleanerstorage/spaceclean/app/view/networkusage/ui/part/NetworkUsageContent.kt`
- `app/src/main/java/com/aicleanerstorage/spaceclean/app/view/notificationcleaner/ui/part/NotificationScanningContent.kt`
- `app/src/main/java/com/aicleanerstorage/spaceclean/app/view/whatsappcleaner/ui/part/WhatsAppLoadingContent.kt`
- `app/src/main/java/com/aicleanerstorage/spaceclean/app/view/deviceinfo/ui/DeviceInfoScreen.kt`
- `app/src/main/java/com/aicleanerstorage/spaceclean/app/view/battery/ui/BatteryInfoScreen.kt`
- `app/src/main/java/com/aicleanerstorage/spaceclean/base/designsystem/component/animations/CleanXSpiralCleaningContent.kt`

Network Usage 目前复用 App Usage 的 `ic_scan_app_usage`，这次会一并改成网络用量图标，同时解决语义错配。

App Usage 是目前唯一没有新版 3D 素材的扫描项：先用新版工具箱 `ic_toolbox_app_usage` 2D 矢量替换，矢量放大到 74dp 不会糊。如果希望它和其他扫描页的 3D 图标完全统一，需要另外补一张 3D App Usage 素材。

## 6. 旧资源清理

以下旧资源在引用迁完后删除；删除前先全局搜索活动引用。

- 文件管理旧图：`ic_videos`、`ic_audios`、`ic_documents`
- 工具箱旧图：`ic_app_usage`、`ic_network_speed`、`ic_notification_cleaner`、`ic_whats_app_cleaner`、`ic_network_usage`、`ic_network_scan`
- 结果卡片旧图：`junk_cleaning_trash_figma`
- 快捷入口/退出提示旧图：`ic_device_phone`、`ic_battery`
- 文件行旧占位图：`ic_audio_yellow`、`ic_file_yellow`
- 扫描中心旧插画：`ic_scan_app_usage`、`ic_scan_notification_clean`、`ic_scan_whatsapp_cleanner`、`ic_scan_device_info`、`ic_scan_battery_info`

不能删或本轮不处理的：

- Photos、Similar Photos、Photo Privacy 的旧资源：`ic_photos`、`ic_similar_photos`、`ic_photo_privacy`
- WhatsApp Images/Databases/Other：`ic_photos`、`ic_file_blue`、`ic_file`
- 病毒、应用锁、Home 卡片：`home_virus_figma_cropped`、`home_app_lock_figma`
- 常驻通知：`ic_persistent_*`
- SDK 默认内容图标：`mipmap/ic_push_files`、`ic_push_photos`、`ic_push_videos`、`ic_push_recoverd`

`ToolFeatureBanners` 注释中引用 `ic_app_usage`、`ic_network_speed` 的旧代码已改为对应的新版工具箱资源，避免资源清理后注释恢复时编译失败。

## 7. 验收

1. `notification_custom_icons.xml` 中 `custom_1/5/6/7/8/9/10` 已改，`custom_2/3/4` 保持；`custom_N` 编号不变。
2. 3D 资源已统一为 320×320；推送内容图标按 55dp 展示。
3. Toolbox 顶部两个入口、退出提示弹窗、WhatsApp Logo 与视频/音频/文档分类、文件行占位图均已切换，不再显示旧图。
4. 六个扫描动画中心图标和 Junk Clean 动画中心图标已切换；Network Usage 不再使用 App Usage 的图。
5. 已通过全局搜索确认旧资源没有活动引用，并删除被替换的旧文件。
6. 构建、规范检查、单元测试通过；结果页已完成的 3D 卡片未回退。

完成后，旧图标残留在应用内的位置应只剩明确未提供新版的类别（Photos、Similar Photos、Photo Privacy、病毒、应用锁、WhatsApp 的 Images/Databases/Other 等）。
