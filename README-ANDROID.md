# RuiC-MusicDock Android 移植工程（实验性）

本工程采用 Android Activity + WebView + Chaquopy Python runtime：
- 原 `musicdock/` Python 包保持原样放入 `app/src/main/python/`
- 原 `web/` 前端保持原样
- Android Activity 启动本机 FastAPI 服务，再由 WebView 访问 `127.0.0.1:8765`
- MusicDock 数据放在应用私有目录；下载文件先放在应用外部专属目录

## 当前状态
这是第一阶段移植骨架，不是已验证可安装的 APK。Chaquopy 对 FastAPI/Pydantic 依赖及其 Android wheel 的兼容性、Android 设备上的网络音源行为、下载文件导出和后台服务生命周期都仍需实机/构建验证。为规避 Pydantic 2 的 pydantic-core 原生扩展 Android wheel 风险，当前固定 Pydantic 1.x 与 FastAPI 0.115.x。

## 构建
需要 Android Studio 或 Android SDK、JDK 17、Gradle 8.13+，并可联网下载 Android Gradle Plugin、Chaquopy 和 Python 包。
打开本目录为 Gradle 项目后执行 `:app:assembleDebug`。


## 依赖兼容性检查记录（2026-12-12）

- 已检查原项目 `pyproject.toml`：运行时依赖只有 FastAPI、Uvicorn、HTTPX、Mutagen。
- Chaquopy 17.2 支持 Python 3.11、Android API 24+，并支持当前配置的 Android Gradle Plugin 8.11.1。
- 将 FastAPI 限定在 0.115.x，并显式限定 Pydantic 1.x，避免 Pydantic 2 引入的 `pydantic-core` 原生扩展成为 Android wheel 阻断点。Pydantic 2 的 Android wheel 可用性是当前方案的主要风险。
- 已通过 Python `compileall` 对 Android 侧 Python 启动文件及复制的业务代码进行语法检查。
- 原项目测试：`PYTHONPATH=. python -m pytest -q`，56 项通过。
- 尚未完成：Chaquopy 实际解析 Android wheel、Gradle assembleDebug、真机启动和音源网络测试。本执行环境没有 Android SDK/Gradle，不能把上述静态检查冒充 APK 构建成功。

## 手机端云编译（GitHub Actions）

仓库内已加入 `.github/workflows/android-build.yml`。把 Android 工程文件提交到 GitHub 仓库根目录后，GitHub Actions 会在云端安装 JDK / Android SDK / Gradle 并执行真实 APK 构建，成功后上传 `musicdock-android-debug-apk` 构建产物。手机端操作步骤见 `GITHUB-CLOUD-BUILD.md`。

当前工作流固定使用 JDK 17、Gradle 8.13、Android SDK 35。构建是否成功仍取决于 Chaquopy 能否为配置的 Python 依赖找到 Android wheel；只有 Actions 构建完成并上传 APK 后，才算真正得到安装包。
