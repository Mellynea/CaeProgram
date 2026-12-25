# CaeDuex

<p align="center"><a href="../README.md">English</a> | <a href="README.zh-CN.md">中文简体</a> | <a href="README.zh-TW.md">中文繁體</a> | <strong>日本語</strong> | <a href="README.ko.md">한국어</a> | <a href="README.es.md">Español</a> | <a href="README.fr.md">Français</a> | <a href="README.de.md">Deutsch</a></p>

**Fabric・Forge・NeoForge** 対応の Minecraft クライアント。2D/3D 画面投影、空間音響、パーティクル、浮かぶ歌詞、AI 制作ツールを備えます。

最新リリース：**[v1.4.0fix2](https://github.com/Mellynea/CaeProgram/releases/tag/v1.4.0fix2)**（[リリースノート](releases/caeduex-v1.4.0fix2.md) · [変更履歴](../CHANGELOG.md)）

## 主な機能

- **2D / 3D 画面投影**：平面・曲面・45° リアプロジェクション投影、画面の明部と色に追従するボリューム投影光線、操作入力、[共有投影](shared-projections.md)。
- **空間音響**：材質と空間に応じた反射・遮蔽・残響の近似。
- **音楽と浮かぶ歌詞**：3D アルバム表示と**ランダムな可視範囲（8ブロック以内）**対応のワールド内歌詞。
- **建築と AI 設計**：3D 素材集計、階層プレビュー、一人称見学、任意テーマ対応の AI 建築（自身の API キー使用）。
- **パーティクル・設定コード・その他**：ネイティブ粒子経路編集、AI 粒子設計、共有コード、AutoParkour、AI Control / Players。

## 導入

[Releases](https://github.com/Mellynea/CaeProgram/releases) から一致する `caeduex-v1.4.0fix2-<loader>-mc<version>.jar` を1つだけ `mods/` に入れ、**Right Shift** でパネルを開きます（設定: `config/cheatprogram-open/`）。1.20.1–1.21.11 は Java 21+、26.1–26.3 は Java 25+。[ビルド方法](../README.md#build-from-source)。

非商用ソース公開：[PolyForm Noncommercial 1.0.0](../LICENSE)（既存 MIT 部分は原条件維持）。詳細は [LICENSING.md](../LICENSING.md) と [THIRD_PARTY_NOTICES.md](../THIRD_PARTY_NOTICES.md)。
