# CaeDuex

<p align="center"><a href="../README.md">English</a> | <a href="README.zh-CN.md">中文简体</a> | <strong>中文繁體</strong> | <a href="README.ja.md">日本語</a> | <a href="README.ko.md">한국어</a> | <a href="README.es.md">Español</a> | <a href="README.fr.md">Français</a> | <a href="README.de.md">Deutsch</a></p>

支援 **Fabric、Forge 與 NeoForge** 的 Minecraft 客戶端，整合世界內 2D/3D 投影、空間音訊、粒子特效、懸浮歌詞與 AI 創作工具。

最新版本：**[v1.4.0fix2](https://github.com/Mellynea/CaeProgram/releases/tag/v1.4.0fix2)**（[發布說明](releases/caeduex-v1.4.0fix2.md) · [更新日誌](../CHANGELOG.md)）

## 核心功能

- **2D / 3D 投影**：平面、曲面與 45° 背投膜 3D 投影，支援隨畫面亮區與色彩移動的體積投影光束、鍵鼠互動、環境光與[共享投影](shared-projections.md)。
- **空間音訊**：依材質與空間模擬吸收、反射、遮蔽與混響。
- **音樂與懸浮歌詞**：3D 專輯展示與世界內歌詞，支援**隨機區域（8 格內可見）**與多人共享。
- **建築與 AI 設計**：3D 材料統計、逐層剖析、第一人稱參觀，以及使用自有 API Key 依任意題材設計的 AI 建築。
- **粒子與配置碼**：原生粒子路徑編輯、AI 粒子設計與配置碼分享。
- **更多工具**：AutoParkour、AI 控制與 AI 玩家、液態玻璃面板與日常工具。

## 開始使用

從 [Releases](https://github.com/Mellynea/CaeProgram/releases) 下載匹配版本與載入器的單一 `caeduex-v1.4.0fix2-<loader>-mc<version>.jar` 放入 `mods/`，按 **Right Shift** 開啟面板（設定位於 `config/cheatprogram-open/`）。1.20.1–1.21.11 需 Java 21+，26.1–26.3 需 Java 25+。建置方式見[英文說明](../README.md#build-from-source)。

採用 [PolyForm Noncommercial 1.0.0](../LICENSE)（非商用），歷史 MIT 部分保留原條款。詳見 [LICENSING.md](../LICENSING.md) 與 [THIRD_PARTY_NOTICES.md](../THIRD_PARTY_NOTICES.md)。
