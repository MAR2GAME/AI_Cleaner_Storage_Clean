# 结果页底部工具推荐样式调整方案

> 执行状态：已按本方案完成（2026-12-18）。公共组件 `ToolFeatureBanner` 已统一样式，所有使用 `ToolFeatureBanners` 的结果页同步生效。

## 1. 范围

本次调整的是结果页底部由 `ToolFeatureBanners` 渲染的工具推荐卡片，不改变推荐逻辑、排序、随机种子、排除目的地和点击分析。

覆盖入口：

- `CommonResultContent`：WhatsApp 清理结果、文件管理相关结果、通知清理完成页
- 垃圾清理结果：`JunkClean` 路由通过 `resultTools` 传入
- 病毒查杀无威胁结果：`NoVirusResultContent`
- 网络测速结果：`NetworkSpeedResultContent`

![结果页横向推荐卡片实际效果](./result-banner-redesign-preview.png)

## 2. 视觉规范

参考图对应的卡片尺寸为 343×120dp；当前 360dp 宽设备上卡片宽度为 328dp。

| 元素 | 规范 |
|---|---|
| 卡片 | 高度 120dp，圆角 12dp，背景 `#F6F7FB`，无渐变图标底、无阴影 |
| 图标 | 44dp，直接展示 3D 透明底图标，`ContentScale.Fit` |
| 内边距 | 左右 16dp，顶部 20dp；图标与文字间距 10dp |
| 标题 | 20sp，行高 23sp，Medium，`#1D2959`，单行省略 |
| 说明 | 16sp，行高 19sp，`#A61D2959`（在 `#F6F7FB` 上合成 `#697192`），与标题间距 4dp，单行省略 |
| 操作 | 20sp，行高 24sp，Medium，`#4179FC`，距右 16dp，顶部 76dp，右下角显示 |
| 点击 | 整卡点击，行为与原来一致 |

## 3. 图标资产

为结果页推荐卡片单独新增资源，不复用工具箱、通知栏和 WhatsApp 页面的现有资源：

| 推荐工具 | 新资源 | 来源素材 |
|---|---|---|
| 垃圾清理 | `ic_tool_feature_junk_clean.webp` | 垃圾清理 3D 图 |
| 设备信息 | `ic_tool_feature_device_info.webp` | 设备信息 3D 图 |
| 电池信息 | `ic_tool_feature_battery_info.webp` | 电池信息 3D 图 |
| 通知清理 | `ic_tool_feature_notification_cleaner.webp` | 通知栏 3D 图 |
| WhatsApp 清理 | `ic_tool_feature_whatsapp_cleaner.webp` | WhatsApp 3D 图 |
| 网络用量 | `ic_tool_feature_network_usage.webp` | 路由器 3D 图 |
| 网络扫描 | `ic_tool_feature_network_scan.webp` | Wi-Fi 3D 图 |

处理方式：

- 原图保留透明通道。
- 后续按全场景接管方案统一重新导出为 320×320 WebP，同时覆盖 44dp、55dp、74dp 场景。
- 保留原始画布留白，避免不同素材的视觉大小被错误放大。
- 旧资源在后续全场景接管中迁移，已无引用的部分已清理。

## 4. 代码调整

- `ToolFeature` 移除不再使用的 `gradient` 字段，避免样式改造后残留无效的渐变配置。
- `AllToolFeatures` 的七个有效推荐项改用上述七个新资源；垃圾清理、设备信息、电池信息、通知清理、WhatsApp 清理、网络用量、网络扫描的标题、说明、操作文案和目的地均未改动。
- 原有的两个禁用推荐项（应用使用、网络测速）保持注释状态；本次没有提供对应的 3D 素材，不擅自启用。
- `ToolFeatureBanner` 改为新样式：去掉 44dp 渐变图标盒，图标直接按 44dp 展示；卡片高度从 116dp 调整为 120dp；左右内边距改为 16dp；标题说明间距从 6dp 调整为 4dp。
- 选择逻辑、最多两条推荐、排除当前目的地、点击埋点均未修改。

## 5. 验证

已完成：

- `.\scripts\check-rules.cmd`：通过。
- `.\scripts\check-encoding.ps1`：通过。
- `.\gradlew.bat :app:testDebugUnitTest`：通过。
- `.\gradlew.bat :app:assembleDebug`：通过。
- 真机进入垃圾清理结果页，确认两张推荐卡片已呈现新样式：3D 图标、浅蓝灰卡片、深蓝标题、蓝色操作文案。

结果页的推荐卡片由同一个 `ToolFeatureBanners` 组件渲染，因此上述入口会同步生效。本次未逐一走完所有依赖权限或真实数据的结果页；依赖这些页面自身的数据/权限流程。

全量 CI 的 `ktlintMainSourceSetCheck` 仍被其他文件的已有格式问题阻塞；本次修改的两个 Kotlin 文件不在报错列表中。
