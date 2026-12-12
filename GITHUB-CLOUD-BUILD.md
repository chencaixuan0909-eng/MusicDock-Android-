# 用 GitHub Actions 云端编译 Android APK

本项目已包含自动构建工作流：`.github/workflows/android-build.yml`。
它会在 `main` / `master` 分支有新提交时运行，也可以在 GitHub 的 Actions 页面手动触发。

## 手机操作步骤

1. 在 GitHub 创建一个新仓库。建议设为 **Private**，不需要公开你的移植工程。
2. 将本目录中的项目文件放到仓库根目录。仓库根目录应直接看到 `app/`、`build.gradle`、`settings.gradle` 和 `.github/`，不要多套一层 `MusicDock-Android/` 目录。
3. 确保 `.github/workflows/android-build.yml` 也提交到仓库。若手机文件选择器隐藏了 `.github` 目录，可在 GitHub 网页端选择 **Add file → Create new file**，文件名填写 `.github/workflows/android-build.yml`，把本目录的 `GITHUB-ACTIONS-WORKFLOW.yml` 全文复制进去并提交。
4. 提交后打开仓库的 **Actions → Android APK build**。等待这次运行结束并显示绿色成功状态。
5. 打开成功的运行记录，在页面底部 **Artifacts** 区域下载 `musicdock-android-debug-apk`，解压后得到 `app-debug.apk`。

## 手动重新构建

打开 **Actions → Android APK build → Run workflow**。不需要配置 API Key、签名密码或其他 Secrets。

## 构建环境

- GitHub-hosted Ubuntu 24.04 runner
- JDK 17
- Android SDK Platform 35 / Build Tools 35.0.0
- Gradle 8.13
- Android Gradle Plugin 8.11.1
- Chaquopy 17.2.0 / Python 3.11

该工作流会真实执行 Chaquopy 的 Android Python 依赖解析和 `:app:assembleDebug`。若某个 Python 包没有适用的 Android wheel，构建会失败并在 Actions 日志中显示具体依赖错误；不要把宿主机 Python 测试当成 Android wheel 验证。

## 安装说明

这是 debug 测试包，不是 Play 商店发布包。Android 安装时可能需要允许当前浏览器或文件管理器“安装未知应用”。只从自己仓库的成功构建记录下载 APK。
