# 智能遥控定时版

一款面向带红外发射器 Android 手机的空调遥控应用。它支持按品牌筛选候选协议、逐个实机试码、保存多个遥控器，以及创建一次性或每日重复的定时任务。

当前公开测试包为 **2.1.0-alpha.5**。这是经过 Android 15 真机安装与启动验证的测试版本，APK 使用调试证书签名，适合个人测试，不建议作为应用商店正式发行包。

## 主要功能

- 按品牌搜索和选择空调，并显示同一品牌可能使用的全部候选协议。
- 每次点击测试电源键都会重新发射信号，便于用户举着手机寻找正确角度。
- “有响应 / 无响应”固定显示在试码页底部；误点后可返回上一个候选。
- 电源初步匹配后可继续测试模式等按键，也可直接保存遥控器。
- 首页保存多个遥控器，支持打开、重命名和删除。
- 遥控界面根据协议能力显示电源、温度、模式、风速、扫风等可用控制项；内容较多时可上下滚动。
- 支持精确到分钟的一次性或每日定时任务，并可命名、启停和删除。
- 定时设置页提供即时测试，方便确认手机仍对准空调。
- 自适应桌面图标和系统弹窗图标均使用“遥控器 + 定时”主题图标。

## 使用条件

1. Android 8.0 或更高版本。
2. 手机必须具有系统可访问的红外发射器；没有红外硬件的手机无法发射空调信号。
3. 定时任务执行时，手机需要保持开机，并让红外发射端朝向空调接收窗。普通手机不能像墙上红外网关一样隔墙或远程发射。
4. 不同空调即使品牌相同也可能使用不同协议，因此首次使用必须由用户观察空调是否响铃、开机或改变模式来确认。

## 安装

1. 打开本仓库的 **Releases** 页面。
2. 下载 `smart-remote-timer-2.1.0-alpha.5.apk`。
3. 在手机上打开 APK；如果系统提示，请允许当前文件管理器“安装未知应用”。
4. 安装完成后，桌面名称显示为“智能遥控定时版”。覆盖安装新版本会保留已保存的数据；卸载应用会清除数据。

## 添加一个空调遥控器

1. 在“智能遥控”首页点击右上角 `+`。
2. 搜索或滚动选择空调品牌。品牌是用户入口，一个底层协议被多个品牌使用时，会进入每个相关品牌的候选列表。
3. 将手机红外发射端对准空调，反复点击大号电源按钮。每次点击都会实际发射当前候选信号。
4. 如果没有响应，点击“无响应”进入下一个候选；页面会显示当前位置和总候选数。
5. 如果误操作跳过了有效候选，点击“上一个”即可退回，不必退出重来。
6. 空调响应后点击“有响应”，再测试模式等第二个按键以提高匹配准确度。
7. 选择“测试更多按键”或“直接使用”，输入遥控器名称并保存。

候选数量代表可测试的协议/型号组合，不等同于品牌官方销售的产品型号数。应用不能自动读取空调型号，最终是否兼容以实机响应为准。

## 使用遥控器

- 点击首页卡片进入遥控界面。
- 关机状态与开机状态使用不同图标和颜色；开机后顶部显示目标温度、运行模式、风速和风向状态。
- 只有当前协议声明支持的控制项才会显示或启用。某些协议没有独立风速档位时，不会伪造多档状态。
- 功能按钮较多时页面可以上下滚动，按钮不会为了挤进一屏而缩得过小。
- 长按首页遥控器可重命名或删除。

## 创建定时任务

1. 进入已保存的遥控器，点击“定时”。
2. 新建任务并上下滚动选择小时、分钟。
3. 选择执行一次或每天重复，并设置任务名称和要发射的空调状态。
4. 点击即时测试按钮，确认手机当前方向可以正常控制空调。
5. 保存任务，并在任务列表中启用开关。

Android 可能因为省电策略延迟后台任务。若定时可靠性很重要，请允许应用后台运行，并关闭系统针对本应用的过度省电限制。

## 协议覆盖

原生协议层基于 `IRremoteESP8266` 的空调状态接口，当前构建纳入 66 种可发送的空调协议类型。品牌与协议采用多对多关系：只要某协议可能被某品牌使用，它就会出现在该品牌的试码候选中。

协议实现、品牌映射、已知限制和生成方式详见 [PROTOCOL_COVERAGE.md](PROTOCOL_COVERAGE.md)。第三方版本锁定见 [THIRD_PARTY_LOCK.md](THIRD_PARTY_LOCK.md)，许可与署名见 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)。

## 项目结构

| 路径 | 作用 |
| --- | --- |
| `app/src/main/AndroidManifest.xml` | 应用名称、Activity、红外硬件声明、定时接收器和权限配置。 |
| `app/src/main/java/app/smartremote/timer/MainActivity.java` | 应用入口和主要页面导航。 |
| `app/src/main/java/app/smartremote/timer/Ui.java` | 公共界面组件、尺寸、颜色和交互样式。 |
| `app/src/main/java/app/smartremote/timer/RemoteStore.java` | 已保存遥控器的本地读写。 |
| `app/src/main/java/app/smartremote/timer/TaskStore.java` | 定时任务的数据模型与本地持久化。 |
| `app/src/main/java/app/smartremote/timer/ScheduleManager.java` | 向 Android 注册、更新和取消定时任务。 |
| `app/src/main/java/app/smartremote/timer/ScheduleAlarmReceiver.java` | 定时到点后恢复状态并触发红外发射。 |
| `app/src/main/java/app/smartremote/timer/ScheduleBootReceiver.java` | 手机重启后重新登记仍有效的任务。 |
| `app/src/main/java/app/smartremote/timer/ir/` | 品牌目录、候选协议、状态模型、红外发送器及 Java 协议适配层。 |
| `app/src/main/cpp/native_protocol_bridge.cpp` | Java 与 IRremoteESP8266 C++ 空调协议实现之间的 JNI 桥接。 |
| `app/src/main/cpp/CMakeLists.txt` | Android NDK 原生协议库构建配置。 |
| `app/src/main/res/` | 图标、颜色、主题、字符串以及 Android 资源文件。 |
| `third_party/IRremoteESP8266/` | 锁定版本的上游协议源码；保留上游许可证和原始文档。 |
| `tools/build-icon-assets.py` | 从原始图片生成带安全留白的 Android 自适应图标资源。 |
| `tools/generate-brand-aliases.ps1` | 从协议元数据生成品牌与协议别名映射。 |
| `tools/ProtocolSelfTest.java` | 在桌面 JVM 上校验协议目录、品牌映射和候选一致性。 |
| `build.ps1` | 下载/定位所需工具链并构建 APK。 |
| `test-protocol.ps1` | 编译并运行不依赖手机的协议自检。 |
| `releases/` | 发布版本的中文说明和校验值；APK 作为 GitHub Release 附件提供。 |
| `VERSION_HISTORY.md` | 版本号、提交和功能变化记录。 |

## 本地构建

在 PowerShell 中进入仓库目录后运行：

```powershell
powershell -ExecutionPolicy Bypass -File .\build.ps1
```

脚本会优先使用本机 Android SDK、NDK、CMake、JDK 和 Gradle 缓存。项目路径含中文时，脚本会使用临时盘符映射规避部分 Android 工具链的路径编码问题。

构建完成后 APK 位于：

```text
app\build\outputs\apk\debug\app-debug.apk
```

运行协议自检：

```powershell
powershell -ExecutionPolicy Bypass -File .\test-protocol.ps1
```

连接手机后安装并查看应用启动状态：

```powershell
adb devices
adb install -r .\app\build\outputs\apk\debug\app-debug.apk
adb shell am start -n app.smartremote.timer/.MainActivity
```

## 版本管理与发布

- `main` 保存当前可继续开发的主线。
- Git 标签保存通过隐私审计后的发布快照；早期测试标签已在隐私清理时撤下，功能变化仍记录在 `VERSION_HISTORY.md`。
- GitHub Release 只发布当前推荐安装的 APK，旧版本仍可通过标签和 `releases/` 目录追溯。
- 发布 APK 的 SHA-256 会写入对应版本目录的中文说明，下载后可自行校验。

## 数据与隐私

遥控器和定时任务保存在应用本地，不需要账号或云端服务。应用不会自动判断空调是否真的执行命令；红外是单向通信，界面状态表示应用最后一次发送或计划发送的状态。

## 已知限制

- 协议库覆盖范围很大，但不保证包含每个品牌的每个年代和地区型号。
- 同一协议可能被多个品牌使用，同一品牌也可能有大量候选，用户必须通过实机试码确认。
- 部分空调的遥控报文是整机状态帧，因此“温度 +1”等操作可能同时携带模式、风速等当前状态。
- 定时发射依赖手机的位置、红外方向、电量和 Android 后台调度策略。
