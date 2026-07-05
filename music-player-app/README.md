# StArtadio 1.0.0Bata

StArtadio 是一个面向 Android 手机的音乐播放器项目雏形，当前以“轻量、简洁、聚合播放”为核心方向，已经完成了一个可演示的基础版本。

## 当前版本定位

- 版本号：1.0.0Bata
- 目标：完成音乐聚合首页、播放器体验、收藏与歌单入口、登录授权入口的雏形
- 适用场景：Android 手机端原型演示与后续功能扩展

## 当前已实现功能

- 多平台音乐入口展示（QQ音乐、网易云、汽水音乐）
- 基础音乐播放能力：播放、暂停、上一首、下一首
- 歌曲列表点击切换播放
- 收藏页与长按删除
- 播放详情页：封面占位、歌词占位、进度条
- 扫码登录页面与授权入口
- 当前歌单详情页
- 账号头像与平台状态卡片
- 浅色 / 深色主题切换
- 圆角卡片与简洁毛玻璃风格界面

## 项目结构

- app/src/main/java/com/example/musicplayer/MainActivity.kt：主页面逻辑与播放器控制
- app/src/main/java/com/example/musicplayer/SongAdapter.kt：歌曲列表适配器
- app/src/main/java/com/example/musicplayer/Playlist.kt：歌单数据模型
- app/src/main/java/com/example/musicplayer/PlaylistAdapter.kt：歌单列表适配器
- app/src/main/java/com/example/musicplayer/PlaylistDetailActivity.kt：当前歌单详情页
- app/src/main/res/layout/activity_main.xml：主页面布局
- app/src/main/res/layout/activity_player.xml：播放器详情页布局
- app/src/main/res/layout/activity_login.xml：登录页布局
- app/src/main/AndroidManifest.xml：应用权限与入口配置

## 如何在 Android Studio 中运行

1. 安装 Android Studio 和 JDK 17
2. 打开 Android Studio，选择“Open an existing project”
3. 选择当前目录下的 music-player-app
4. 等待 Gradle 同步完成
5. 连接手机或启动模拟器
6. 点击 Run 按钮即可运行

## 如何打包 APK

1. 在 Android Studio 中打开项目
2. 选择 Build > Generate Signed Bundle / APK
3. 选择 APK
4. 按提示生成签名文件并完成打包
5. 输出 APK 将出现在 app/build/outputs/apk 目录下

## 版本迭代记录

查看 [VERSION_LOG.md](VERSION_LOG.md) 了解当前版本与后续迭代计划。

## 下一步建议

### 第一阶段：完善基础体验
- 接入真实音乐平台登录与授权
- 接入用户歌单和个人资料接口
- 支持本地音乐扫描与播放

### 第二阶段：提升产品感
- 优化毛玻璃效果、动画与播放器页
- 增加真实歌词、封面与播放控制细节
- 完善浅色 / 深色主题细节

### 第三阶段：接近正式产品
- 支持多平台统一播放与切换
- 做更完整的账号中心与设置页
- 优化性能、缓存与离线能力
