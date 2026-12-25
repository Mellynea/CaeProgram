# CaeDuex

<p align="center"><a href="../README.md">English</a> | <strong>中文简体</strong> | <a href="README.zh-TW.md">中文繁體</a> | <a href="README.ja.md">日本語</a> | <a href="README.ko.md">한국어</a> | <a href="README.es.md">Español</a> | <a href="README.fr.md">Français</a> | <a href="README.de.md">Deutsch</a></p>

支持 **Fabric、Forge 与 NeoForge** 的 Minecraft 客户端，提供世界内 2D/3D 投屏、空间音频、粒子特效、悬浮歌词与 AI 创作工具。

最新版本：**[v1.4.0fix2](https://github.com/Mellynea/CaeProgram/releases/tag/v1.4.0fix2)**（[发布说明](releases/caeduex-v1.4.0fix2.md) · [更新日志](../CHANGELOG.md)）

## 核心功能

- **2D / 3D 投屏**：支持平面、曲面与 45° 背投膜 3D 投屏，带随画面亮区与色彩移动的真实投影光束、鼠标键盘交互、环境光与[共享投屏](shared-projections.md)（Windows 采集助手）。
- **空间音频**：基于材质与空间的世界内音源模拟（吸收、反射、遮蔽与混响）。
- **音乐与悬浮歌词**：3D 专辑展示与世界内悬浮歌词，支持**随机区域（8 格内可见）**与多人共享。
- **建筑与 AI 设计**：3D 材料统计、逐层预览、第一人称飞行参观，以及使用自有 API Key 按任意题材自主设计的 AI 建筑。
- **粒子与配置码**：原生粒子路径编辑、AI 粒子设计与独立配置码分享。
- **AutoParkour 与 AI 工具**：路径规划跑酷、AI 控制与 AI 玩家、液态玻璃面板及常用工具。

## 开始使用

1. 从 [Releases](https://github.com/Mellynea/CaeProgram/releases) 下载与 Minecraft 版本及加载器完全匹配的单个 `caeduex-v1.4.0fix2-<loader>-mc<version>.jar` 放入 `mods/`。
2. 启动游戏后按 **Right Shift** 打开面板（可改键）；设置保存在 `config/cheatprogram-open/`。
3. 1.20.1–1.21.11 需 Java 21+，26.1–26.3 需 Java 25+。构建说明见[英文文档](../README.md#build-from-source)。

## 许可

非商用源码可见，采用 [PolyForm Noncommercial 1.0.0](../LICENSE)，历史 MIT 部分保留原条款。详见 [LICENSING.md](../LICENSING.md) 与 [THIRD_PARTY_NOTICES.md](../THIRD_PARTY_NOTICES.md)。
