<div align="center">
  <a href="https://github.com/SYSU-Tang/Sysuer">
    <img src="app/src/main/res/mipmap-xxxhdpi/icon.png" alt="Sysuer Logo" width="128" height="128">
  </a>
  <h1>Sysuer · 中大儿</h1>
  <p>面向中山大学（SYSU）同学的开源校园生活与教务助手</p>
  <p>
    <a href="https://github.com/SYSU-Tang/Sysuer/releases/latest">
      <img src="https://img.shields.io/github/v/release/SYSU-Tang/Sysuer?style=flat-square&label=Release" alt="Release">
    </a>
    <img src="https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android">
    <img src="https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin">
    <img src="https://img.shields.io/github/license/SYSU-Tang/Sysuer?style=flat-square" alt="License">
    <img src="https://img.shields.io/github/stars/SYSU-Tang/Sysuer?style=flat-square" alt="Stars">
  </p>
  <p>
    <a href="https://github.com/SYSU-Tang/Sysuer/releases/latest">📥 下载最新版本</a> ·
    <a href="https://sysu-tang.github.io/sysuer-website/">🌐 官方网站</a> ·
    <a href="https://sysu-tang.github.io/sysuer-website/docs/user/introduction/">📖 使用指南</a> ·
    <a href="https://sysu-tang.github.io/sysuer-website/docs/developer/introduction">🧑‍💻 开发文档</a> ·
    <a href="https://github.com/SYSU-Tang/Sysuer/issues">🐛 问题反馈</a>
  </p>
</div>

---

## ✨ 简介

**Sysuer（中大儿）** 将教务系统、在线教学平台、学工系统、门户与常用校园服务整合进一个轻量、现代的原生 Android 应用。无需在多个网页和小程序间反复跳转，即可高效完成查课表、查成绩、评教、缴费、预约与日程管理。

- 🎨 **四套原生 UI 风格**：Material 3 Expressive / Miuix（HyperOS 3）/ HyperOS 4 玻璃态 / COUI，支持动态取色、深浅色主题与平板/折叠屏自适应多栏布局。
- 🌍 **多语言即时切换**：完整支持简体中文、英文与跟随系统，切换语言无需重启 Activity，并自动同步 HTTP `Accept-Language` 请求头。
- 🧩 **桌面小组件**：提供下节课（含紧凑 2×1 布局）、今日课程、最近课程、明日课程四款组件，适配 Android 12+ 动态壁纸色与各厂商桌面圆角。
- 🤖 **内置本地 MCP 服务**：开发者模式内置回环 HTTP MCP Server（仅监听 `127.0.0.1`），方便本地 AI Agent 通过 `adb forward` 安全调用校园数据接口。

## 📸 预览

<div align="center">
  <img src="assets/screenshot_1.jpg" alt="首页预览" height="420" />
  &nbsp;&nbsp;
  <img src="assets/screenshot_2.jpg" alt="功能预览" height="420" />
</div>

## 🚀 功能概览

| 分类           | 核心功能                                                                                                                                                                   |
|----------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **教务助手**   | 周/日课表、学期/周次切换、自定义课程、成绩与等级分查询、GPA、考试安排、选课/退课/收藏、空闲教室、一键评教、个人培养方案、全校课程/专业/助教/教室占用查询、校历、离返校登记 |
| **学习平台**   | 在线教学平台课程与作业清单、雨课堂课件与记录查看                                                                                                                           |
| **校园生活**   | 宿舍水电费查询与缴费、校园网状态/暂停/续费、体育场馆查询与体育时预约、校车时刻表、校园卡（逸仙卡快捷入口）、资讯聚合、接诉即办广场、校医院信息                             |
| **效率与工具** | 首页仪表盘与远程公告、待办事项（支持提醒与附件）、统一搜索与服务收藏/排序、内置浏览器与自定义网页脚本（含 WeLearn 辅助、教学平台视频、自由复制、界面美化）                 |
| **桌面体验**   | 4 款主题自适应桌面小组件、统一 `WidgetUpdateScheduler` 调度器、横屏/平板侧栏与双栏/多栏自适应                                                                              |

## 🤖 开发者模式 · 本地 MCP 服务

应用内置基于 **JSON-RPC 2.0（Streamable HTTP）** 的本地 MCP 服务，默认关闭，**仅绑定 `127.0.0.1`**，不会暴露到局域网。

### 开启方式

1. 在 **设置 → 开发者选项** 中开启 **开发者模式**。
2. 在 **本地 MCP 服务** 分组下开启 **开启本地 MCP**。
3. 可按需修改 **监听端口**（默认 `18765`）、**仅只读模式**（默认开启，阻止写入/扣费类接口）及可选 **访问令牌（Bearer Token）**。
4. 点击 **服务状态** 可复制当前地址 `http://127.0.0.1:18765/mcp`。

### 通过 ADB 转发给本机 Agent

```bash
adb forward tcp:18765 tcp:18765
curl http://127.0.0.1:18765/health
```

### MCP 客户端配置示例

```json
{
  "mcpServers": {
    "sysuer": {
      "type": "http",
      "url": "http://127.0.0.1:18765/mcp",
      "headers": {
        "Authorization": "Bearer <你的可选访问令牌>"
      }
    }
  }
}
```

### 暴露的工具

| Tool                    | 说明                                                                             |
|-------------------------|----------------------------------------------------------------------------------|
| `sysuer_list_endpoints` | 按 `system` / `keyword` / `readOnly` 筛选并列出已注册的校园接口（13 个系统、171 个端点） |
| `sysuer_get_endpoint`   | 查询指定 `endpointId` 的完整元数据（含参数位置、格式、枚举可选值与上游来源）           |
| `sysuer_call_endpoint`  | 复用 App 当前会话调用接口并返回统一 8 字段 JSON 信封（受只读模式与令牌策略保护） |

> 完整技能规范与端点清单位于 [`app/src/main/assets/skills/sysuer-mcp/`](app/src/main/assets/skills/sysuer-mcp/)。此外也提供只读调试端点 `GET /health` 与 `GET /catalog?system=jwxt`。

## 🛠️ 技术栈

- **语言与构建**：Kotlin / Java · Gradle Kotlin DSL
- **UI 与适配**：Jetpack Compose · Material 3 Expressive · Miuix（含 HyperOS 4 Glass）· COUI · Navigation 3
- **状态与存储**：AndroidViewModel / StateFlow · Room 3 · DataStore Preferences · WorkManager
- **网络与解析**：OkHttp · kotlinx.serialization · ksoup · Glide · multiplatform-markdown-renderer
- **工程模块**：
  - `:app` — 主应用
  - `:CalendarView` — Compose / View 日历与农历组件
  - `:compose-preference` — 跨风格偏好设置组件库

## 💻 本地构建

建议使用最新版 [Android Studio](https://developer.android.google.cn/studio)：

```bash
git clone https://github.com/SYSU-Tang/Sysuer.git
cd sysuer
```

1. 使用 Android Studio 打开项目并同步 Gradle。
2. 运行 `:app` 或在命令行执行：

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

## 🤝 参与贡献

欢迎通过 Issue 或 Pull Request 参与改进：

1. Fork 本仓库并创建分支：`git checkout -b feature/your-feature`
2. 提交改动：`git commit -m "feat: describe your change"`
3. 推送分支并提交 Pull Request（建议附带验证结果或截图）。

## ⚠️ 免责声明

- 本项目由中山大学学生个人开源维护，**非中山大学官方应用**。
- 应用内数据直接来源于学校对应系统，项目本身不收集或上传用户的账号与密码。
- 请遵守学校相关规定，仅供学习交流使用；使用本应用及本地 MCP 服务产生的一切后果由使用者自行承担。

## 📄 开源协议

基于 [Apache License 2.0](LICENSE) 开源。
