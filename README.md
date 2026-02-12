# ReShare - 第三方微博客户端 (Android)

> 轻量级 Android 应用，通过 WebView 技术解析 m.weibo.cn 数据。

## 🚀 快速开始

### 环境要求
- **Android Studio**: 2023.1.1+
- **JDK**: 17+
- **Gradle**: 8.4+
- **Android SDK**: 34 (API Level 34)

### 安装依赖

```bash
# 在 Android Studio 中打开项目
# 等待 Gradle 同步完成 (会自动下载依赖)

# 或者在命令行构建
./gradlew assembleDebug
```

### 运行到设备

1. 开启手机的 **开发者模式** → **USB 调试**
2. 连接手机到电脑
3. 点击 Android Studio 右上角的 ▶️ **Run** 按钮

## 📱 功能说明

### 技术验证模式 (当前阶段)
- 展示 WebView 加载微博移动版
- 底部调试面板显示提取的 JSON 数据
- 验证 JS 注入 + 数据解析可行性

### 后续规划
- [ ] 原生列表展示微博 Feed
- [ ] 下拉刷新 + 无限加载
- [ ] 图片懒加载
- [ ] 离线缓存

## 🏗️ 项目结构

```
app/src/main/
├── java/com/reshare/app/
│   ├── ui/
│   │   └── MainActivity.kt      # 主界面 (WebView)
│   └── webview/
│       └── WeiboJSIInterface.kt # JS 注入接口
├── res/
│   ├── layout/
│   │   └── activity_main.xml    # 布局文件
│   └── values/
│       ├── strings.xml
│       └── themes.xml
└── AndroidManifest.xml
```

## 📄 许可协议

MIT License
