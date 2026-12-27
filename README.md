# Android 客户端说明（android/）

电脑装机服务平台的 **Android 原生客户端**（Kotlin + Jetpack Compose）。通过 Retrofit 调用 FastAPI 后端（见 `../backend/README.md`）。

> 本文档只针对 `android/` 目录；整个项目（前后端 + 数据库设计）的说明见项目根目录 `README.md`。

---

## 一、技术栈

| 分类 | 技术 | 版本 |
|------|------|------|
| 语言 | Kotlin | 2.0.21 |
| UI | Jetpack Compose + Material 3（BOM） | 2024.12.01 |
| 架构 | MVVM（ViewModel + StateFlow + Repository） | — |
| 网络 | Retrofit + OkHttp + kotlinx.serialization | 2.11.0 / 4.12.0 |
| 导航 | Navigation Compose（单 Activity） | 2.8.5 |
| 本地存储 | DataStore Preferences（Token 持久化） | 1.1.1 |
| 构建 | AGP + Gradle（wrapper） | 8.7.3 / 8.9 |

---

## 二、项目结构

```
android/
├── settings.gradle.kts / build.gradle.kts   # 工程与插件配置
├── gradle/libs.versions.toml                # 版本目录（统一管理依赖版本）
├── gradle/wrapper/                          # Gradle wrapper（腾讯镜像）
├── local.properties                         # sdk.dir（本机路径，gitignore）
└── app/
    ├── build.gradle.kts                     # 模块配置 + BASE_URL 构建参数
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml          # 主清单（release 禁明文 HTTP）
        │   ├── java/com/pcassemble/app/
        │   │   ├── PcAssembleApp.kt         # Application：初始化 Repository + 恢复登录态
        │   │   ├── MainActivity.kt          # 单 Activity 入口
        │   │   ├── data/                    # 数据层
        │   │   │   ├── dto.kt               #   与后端 schema 对应的 DTO（snake_case 对齐）
        │   │   │   ├── api.kt               #   Retrofit ApiService（30+ 接口）+ Network 工厂
        │   │   │   ├── AuthStore.kt         #   DataStore Token 存储（含内存缓存供拦截器）
        │   │   │   └── Repository.kt        #   全局仓库：登录态 + 业务透传 + sessionReady
        │   │   ├── ui/
        │   │   │   ├── nav/AppNavHost.kt    #   导航图（15 条路由）+ Routes 定义
        │   │   │   ├── theme/Theme.kt       #   Material 3 主题 + Tokens.kt（GitHub 式设计令牌）
        │   │   │   ├── components/Ui.kt     #   共享组件（SectionTitle/PriceText/LevelTag/EmptyState/AppAsyncImage/NavEntryCard）
        │   │   │   ├── screens/             #   14 个页面（见第四节）
        │   │   │   └── viewmodel/           #   7 个 ViewModel + BuilderSession 共享会话
        │   │   └── util/Formats.kt          # 类型/状态中文映射、金额格式化
        │   └── res/                         # 资源（主题/图标/字符串）
        └── debug/
            └── AndroidManifest.xml          # 仅 debug 放行明文 HTTP（本地联调）
```

---

## 三、架构说明

**MVVM + Repository 单例**：

```
Composable(页面) ──collectAsState──> ViewModel(StateFlow) ──> Repository ──> Retrofit ApiService
                                          │                          ▲
                                          └── BuilderSession ────────┘（跨页共享选配状态）
```

- **数据流**：ViewModel 持有 `StateFlow`，页面用 `collectAsState()` 读取（不要在组合中直接读 `.value`，这是 lint 红线）
- **登录态**：`Repository.token`（内存）+ `AuthStore`（DataStore 持久化）；OkHttp 拦截器从 `AuthStore.cachedToken()` **同步**读取并自动加 `Authorization: Bearer` 头
- **冷启动**：`Repository.sessionReady` 为 true 后 `MainScreen` 才决定是否跳登录页（避免已登录用户被强制重登）
- **跨页共享**：选配器 → 下单确认页通过 `BuilderSession` 单例传数据（避免导航传复杂参数）
- **服务器地址动态配置**：`AuthStore` 持久化用户改过的后端地址 → App 启动时 `Repository.initServerUrl()` 加载并重建 Retrofit；设置页改地址走 `Repository.reconfigureServer()` **立即重建 ApiService 并持久化**，无需重新安装（电脑 IP 变化不再影响联调）

---

## 四、UI 设计体系

整体风格：**科技浅色**（浅灰画布 + 白卡片 + 细描边 + 品牌蓝），深色模式随系统自动切换（同一套 token 两套取值）。

| 层级 | 说明 |
|------|------|
| **设计令牌** `theme/Tokens.kt` | `AppPalette` 语义色（canvas/surface/surfaceAlt/border/text/textMuted/textFaint/brand/brandSoft/price/success/warning/danger/onBrand/imageScrim/onImage），浅色 `LightPalette` + 深色 `DarkPalette`；间距 `Sp.*`、圆角 `Rad.*`；辅助 `partTypeColor` / `levelColor` / `orderStatusColor` / `workOrderStatusColor` |
| **主题** `theme/Theme.kt` | `lightColorScheme` / `darkColorScheme` 由 token 派生；统一 Shapes（10/14/18）与 Typography；通过 `LocalAppPalette` 下发，页面用 `MaterialTheme.palette.xxx` 取色 |
| **共享组件** `components/Ui.kt` | `AppTopBar` 统一顶栏、`AppCard` 细描边卡片、`SectionTitle`、`PriceText`、`LevelTag`、`StatusPill` 状态胶囊、`Tag`、`Chip` 筛选 chip、`PrimaryButton`、`SecondaryButton`、`EmptyState`、`LoadingBox`、`Skeleton` 骨架屏、`NavEntryCard`；`AppAsyncImage` 占位/错误态 |
| **底部导航** | 4 tab：**首页 / 配机 / 社区 / 我的**（`MainScreen`，`rememberSaveable` 保持选中） |
| **首页** | 品牌头 + 价位段 `Chip` 筛选 + 官方方案卡片流（大图/标题/价格/件数·销量/档位）+ `Skeleton` 加载 |
| **配机 tab** | `BuildHubScreen`（`build_hub`）：DIY 组装 + 智能配机 两个入口 + 当前草稿摘要（`BuilderSession`） |
| **我的** | 头像 + 昵称资料区 + 分组菜单（装机与配置 / 服务与账号）+ 退出登录 |

> 自 2026-12 起完成 21 页 UI 全面重设计（设计令牌/主题/组件库 + 4 tab 信息架构）；功能与后端未变。

### 页面清单

| 页面 | 路由 | 功能 |
|------|------|------|
| 手势密码锁屏 | `pin_lock` | 6 位数字 PIN（`PinStore` 本地 SHA-256 加盐），连错 5 次锁定 |
| 登录/注册 | `auth` | JWT 登录、注册即登录 |
| 主界面 | `main` | 底部导航（首页 / 配机 / 社区 / 我的） |
| 首页 | 内嵌 | 品牌头 + 价位段筛选 + 官方方案卡片流 |
| 配机中心 | `build_hub` | DIY 组装 / 智能配机入口 + 当前草稿摘要 |
| 方案详情 | `config/{id}` | 头图 + 配件清单（**含配件图**）、收藏、克隆、按此方案选配 |
| **选配器** | `builder` | ★ 8 类配件选择/替换（**候选列表与已选槽位显示真实配件图 + 功耗**），底部抽屉**按品牌筛选** chip，实时调 `/validate` 显示总价/功耗/兼容性问题，**兼容异常可点「查看兼容替代」并一键替换** |
| **配件参数** | `part_params/{id}` | ★ 展示 **specs_full 完整中文参数** + **库存/官方质保/市场参考价**（门店零售字段） |
| 确认订单 | `order_confirm` | 收货信息 + 配件清单 + 提交 |
| 订单列表 | `order_list` | 我的订单（状态胶囊） |
| 订单详情 | `order/{id}` | 状态时间线 + 支付/取消/确认收货 |
| **装机进度** | `work_orders` | ★ 我的装机工单：状态胶囊 + 进度节点时间线（出库核对/组装/软件预装/成品检测）+ 技术员实拍留痕；**待验收时显示「确认验收」按钮**（写实际交付时间） |
| 社区 | 内嵌 | 帖子列表 + 搜索 |
| 帖子详情 | `post/{id}` | 内容 + 评论 + 发评论 |
| 发帖 | `new_post` | 标题 + 内容 |
| 预算配机 | `recommend` | ★ 输入预算 + **用途（均衡/办公/游戏/设计）→ 智能配机**，展示总价同时下方呈现**方案说明**与每件配件的**选型理由**，可一键进选配器微调 |
| 我的 | 内嵌 | 资料区 + 分组菜单（订单/工单/消息/收藏/咨询/服务器设置）+ 退出 |
| **我的消息** | `conversations` | 会话列表 + 未读 `Badge`（用户 ↔ 技术员） |
| **对话** | `chat/{id}` | 双向文本消息气泡 + 发送 |
| 收藏 | `favorites` | 收藏的配置单 |
| 咨询 | `consult` | 提交咨询 + 历史回复 |
| **服务器设置** | `settings` | ★ 修改后端地址（IP 变了不用重装）+ 测试连接 + 持久化；手势密码开关 |

---

## 五、运行

### 环境要求

- Android Studio（Ladybug 或更新，自带 JBR 17+）
- Android SDK（platform 35），`local.properties` 已指向本机 SDK

### 步骤

1. **Android Studio 打开 `android/` 目录**，等待 Gradle 同步（wrapper 已配腾讯镜像）
2. **启动后端**（见 `../backend/README.md`；真机联调用 `--host 0.0.0.0` + 防火墙放行 8000）
3. **配置 BASE_URL**（`app/build.gradle.kts`）：
   - 模拟器：默认 `http://10.0.2.2:8000/api/`（10.0.2.2 = 宿主机，无需改）
   - 真机：改成电脑局域网 IP，如 `http://192.168.1.100:8000/api/`
   - ⚠️ **必须以 `/` 结尾**（Retrofit 硬性要求，缺斜杠会导致启动闪退；代码已有兜底自动补全）
4. **点击 Run ▶**

### 构建产物

```bash
./gradlew.bat assembleDebug        # Windows
# 产物：app/build/outputs/apk/debug/app-debug.apk
```

质量检查（均已通过）：

```bash
./gradlew.bat test                 # 编译 + 单元测试任务
./gradlew.bat lint                 # Android Lint 静态检查（0 error）
```

---

## 六、关键设计决策

| 项 | 说明 |
|----|------|
| 明文 HTTP 仅 debug | `src/debug/AndroidManifest.xml` 单独放行；release 默认禁明文（安全审查要求） |
| BASE_URL 兜底 | `Network.normalizeBaseUrl()` 自动补 `/`，配置漏写不崩溃 |
| **服务器地址可配置** | 默认 `BuildConfig.BASE_URL`，设置页可改并持久化到 DataStore；`Repository` 持有 `@Volatile api`，改地址**立即重建 Retrofit 生效**，电脑 IP 变化无需重装 |
| **配件图片** | 后端静态服务（`/static/images/...`），库中只存相对路径；`Repository.imageUrl()` 按当前后端地址拼完整 URL，Coil 按需加载（跟随设置页改地址） |
| Token 明文存储 | DataStore 私有目录 + `allowBackup=false`；生产可换 EncryptedSharedPreferences |
| 日志脱敏 | OkHttp 日志仅 debug 开启 BODY（联调用）；release 关闭 |
| **Token 失效自动登出** | OkHttp 拦截器检测「携带 token 请求返回 401」→ 回调清 token/user，`MainScreen` 监听 `token` 变 null **自动跳登录页**（登录失败的无 token 401 不误触发） |
| **图片加载占位** | 统一 `AppAsyncImage` 组件（`SubcomposeAsyncImage`）：加载中显示浅色块+占位图标，失败显示断链图标，避免空白/碎裂 |
| **git 仓库规范** | `android/` 独立 `.gitignore`（忽略 `.gradle/`、`build/`、`.idea/`、`local.properties` 等构建产物），只跟踪源码，防止构建垃圾入库 |
| specs 解析 | 后端 `specs` 为 JSON 对象，DTO 用 `JsonObject?` + `specText(key)` 安全读取 |

---

## 七、常见问题（排障经验）

| 现象 | 原因 | 解决 |
|------|------|------|
| **启动即闪退**（logcat 见 `baseUrl must end in /`） | BASE_URL 缺结尾 `/` | 补 `/`（已加兜底，重装新包即可） |
| 点方案/订单/帖子闪退 | 导航路由参数化错误 | 已修复为 `config/{configId}` + `navArgument(IntType)` |
| 登录/注册成功闪退 | `popUpTo` 目标不在回退栈 | 已改为 `popUpTo(AUTH)` |
| 请求超时 | uvicorn 未绑 `0.0.0.0` / 防火墙拦截 / IP 不对 | 见上「运行步骤 2、3」 |
| 提示"无法连接服务器" | 后端未启动或 IP 不通 | 手机浏览器访问 `http://IP:8000/health` 自测 |
| **电脑 IP 变了连不上** | BASE_URL 写死了旧 IP | 「我的 → 服务器设置」改新 IP → 测试连接 → 保存，**无需重装** |
| DIY 页面只有部分类型有配件 | 配件库默认只加载 50 条（分页未拉全） | 已修复：按 8 类分页循环拉全量（1326 条） |
| 点击某个方案闪退 | 方案配件快照混入残留数据（同一配件重复）→ 列表 key 重复 | 已修复：导入清理残留 + 列表不设 key（重装新包） |
| 已登录却每次要重登 | 旧包行为（已修复） | 装最新 APK，冷启动会等 `sessionReady` |
| **操作后突然回到登录页** | token 已过期，接口返回 401 | 正常行为：`onUnauthorized` 自动清 token 并跳登录，重新登录即可 |

> 抓崩溃日志：Android Studio Logcat 过滤 `FATAL EXCEPTION`，或 `adb logcat -s AndroidRuntime:E`。

---

*最后更新：2026-08*
