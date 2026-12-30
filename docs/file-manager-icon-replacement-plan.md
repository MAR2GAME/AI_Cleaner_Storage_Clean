# 文件管理图标替换方案

> 执行状态：已按方案 A 完成（2026-12-18）。六个新矢量已接入 File Manager，旧文件管理专用资源已清理；Debug 构建、单元测试与真机截图核对通过。后续已在全场景接管中迁移 WhatsApp、推送等共享引用，相关旧资源已清理。

## 目标

把首页 **File Manager** 九宫格中的六个分类图标替换为本次提供的 SVG：

- Screenshots / Videos / Audios
- Large Files / Duplicate Files / Documents

Photos、Similar Photos、Photo Privacy 本次不动。你提供的截图与六枚新 SVG 的组合一致，按该截图作为验收目标；仓库当前这六枚资源仍是旧版（蓝色文件夹、绿色唱片、蓝色文档等）。

![替换前后对照](./file-manager-icon-replacement-preview.png)

## 资产映射

| 分类 | 提供文件 | 建议新资源名 | 仓库当前资源 | 处理 |
|---|---|---|---|---|
| Screenshots | `截图.svg` | `ic_file_manager_screenshots.xml` | `drawable-nodpi/ic_screenshots.png` | 新增矢量，删除旧 PNG |
| Videos | `视频.svg` | `ic_file_manager_videos.xml` | `drawable-nodpi/ic_videos.png` | 新增矢量，旧资源保留给其他页面 |
| Audios | `音频.svg` | `ic_file_manager_audios.xml` | `drawable-nodpi/ic_audios.png` | 新增矢量，旧资源保留给其他页面 |
| Large Files | `大文件.svg` | `ic_file_manager_large_files.xml` | `drawable-nodpi/ic_large_files.png` | 新增矢量，删除旧 PNG |
| Duplicate Files | `重复文件.svg` | `ic_file_manager_duplicate_files.xml` | `drawable-nodpi/ic_duplicate_files.png`、`drawable/ic_duplicate_files.xml` | 新增矢量，删除两份旧资源 |
| Documents | `文档.svg` | `ic_file_manager_documents.xml` | `drawable-nodpi/ic_documents.png` | 新增矢量，旧资源保留给其他页面 |

Photos / Similar Photos / Photo Privacy 沿用现有资源，不改名、不替换。

## 为什么要新增 `ic_file_manager_*` 资源名

这六个旧资源并不都只用于文件管理：

| 旧资源 | 其他引用 | 直接覆盖资源名的影响 |
|---|---|---|
| `ic_videos` | WhatsApp 清理页 Videos 分类；`values/notification_custom_icons.xml` 中的 `ic_push_custom_5` | 连带改 WhatsApp 图标和推送小图标 |
| `ic_audios` | WhatsApp 清理页 Audios 分类 | 连带改 WhatsApp 图标 |
| `ic_documents` | WhatsApp 清理页 Documents 分类 | 连带改 WhatsApp 图标 |
| `ic_screenshots` | 无 | 仅文件管理 |
| `ic_large_files` | 无 | 仅文件管理 |
| `ic_duplicate_files` | 无 | 仅文件管理 |

WhatsApp 分类图标配有按旧图标选择的浅色底（`iconBackground`）。直接换图会同时改变该页配色平衡，而本次需求只针对 File Manager。

所以推荐**方案 A**：

- 六个新图标全部使用 `ic_file_manager_*` 独立命名；
- `HomeFeatureUiSpec.kt` 只改文件管理目标的六处引用；
- WhatsApp、推送通知保持原样；
- 三个只被文件管理使用的旧资源在新引用生效后删除，另外三个共享旧资源保留。

只有当你希望 WhatsApp 清理页一并换新视觉时，才采用**方案 B**：直接覆盖旧资源名。此时需要额外验收 WhatsApp 分类卡片，并验证 `ic_push_custom_5` 在通知栏中的显示效果，同时不再保留旧图。

## 实施内容

### 1. 新增六个 VectorDrawable

目录：`app/src/main/res/drawable/`

- `ic_file_manager_screenshots.xml`
- `ic_file_manager_videos.xml`
- `ic_file_manager_audios.xml`
- `ic_file_manager_large_files.xml`
- `ic_file_manager_duplicate_files.xml`
- `ic_file_manager_documents.xml`

转换规则：

- 画布：`width="40dp"`、`height="40dp"`、`viewportWidth="40"`、`viewportHeight="40"`；与 SVG 的 40×40 画布 1:1 对应。
- 只保留纯色 `path` 填充；颜色使用 SVG 原值，不统一 tint：
  - 黄色文件夹 / 浅黄 / 橙：`#FFCA28`、`#FFE9B4`、`#FFB02C`、`#F17033`
  - 蓝色截图：`#7AAEFF`、`#619FF8`、`#A7CBFF`
  - 青色视频：`#53DEDC`，场记板黑白线条保持原色
  - 绿色音频：`#42C687`
  - 文档黄色 / 红书签：`#FFCA28`、`#FFA000`、`#F44336`
- `音频.svg` 折角的 `fill-opacity="0.5"` 转为 `android:fillAlpha="0.5"`。
- `重复文件.svg` 的白色标记裁切区域完全包住标记；`截图.svg` 的 `clipPath` 是整张画布。两处裁切都不会改变可见几何，转换时可省略，减少 XML 嵌套。
- 不在 `res` 下放裸 `.svg`；Android 直接使用编译后的 VectorDrawable。
- 图标自带透明底及内部白色填充，不加背景、不加 tint、不改成单色图标。

### 2. 修改文件管理引用

`app/src/main/java/com/aicleanerstorage/spaceclean/app/view/home/interaction/HomeFeatureUiSpec.kt`：

- 六条 `FileManagerTargets` 的 `iconRes` 改为对应 `ic_file_manager_*`；
- `ic_photos`、`ic_similar_photos`、`ic_photo_privacy` 三条保持不变。

`app/src/main/java/com/aicleanerstorage/spaceclean/app/view/home/ui/part/FilesManagerTabContent.kt`：

- 六个新图标统一按 `DpSize(40.dp, 40.dp)` 渲染，避免新方形矢量被旧的非等比尺寸（如 Videos 的 40×30、Documents 的 44×38）压扁或拉伸；
- 三个照片类图标维持现有尺寸；
- 44dp 图标容器、20dp 行间距、文字样式均不变。

### 3. 旧资源清理

方案 A 下可删除：

- `app/src/main/res/drawable-nodpi/ic_screenshots.png`
- `app/src/main/res/drawable-nodpi/ic_large_files.png`
- `app/src/main/res/drawable/ic_duplicate_files.xml`
- `app/src/main/res/drawable-nodpi/ic_duplicate_files.png`

保留：

- `ic_videos`、`ic_audios`、`ic_documents` 的旧资源，供 WhatsApp 清理页继续使用；
- `ic_videos` 还被通知图标别名 `ic_push_custom_5` 引用，不能删除。

## 验收标准

1. 视觉：六个新图标在 44dp 容器内按 40dp 渲染，与提供的目标截图一致；无裁切、无拉伸、无锯齿；九宫格行距与文字位置不变。
2. 回归：File Manager 之外的 WhatsApp 分类图标、推送自定义图标 5 不被改动（方案 A）。
3. 尺寸：至少检查 320dp、375dp、412dp 宽度；两行标签不折成三行、不挤压图标。
4. 资源：旧文件管理专用资源已删除；无重复资源名；`painterResource` 检查通过。
5. 工程门禁：
   - `.\scripts\check-rules.cmd`
   - `.\gradlew.bat :app:assembleDebug`
   - 合并前执行 `.\scripts\ci.ps1`

## 备注

- 三枚照片类图标没有提供新稿，且与六枚新图标的风格并非同一套（Similar Photos 为立体渐变，六枚新图标为扁平纯色）。本次按目标截图保留现状；若后续要整套统一，需要补 Photos、Similar Photos、Photo Privacy 三枚 SVG 后再统一尺寸。
- 本次不修改文案、本地化资源、导航或业务逻辑。
- 预计改动量：图标资源与 2 个 Kotlin 文件，约半天含截图回归。
