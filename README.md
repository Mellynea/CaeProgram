# CaeDuex

<p align="center"><strong>English</strong> | <a href="docs/README.zh-CN.md">中文简体</a> | <a href="docs/README.zh-TW.md">中文繁體</a> | <a href="docs/README.ja.md">日本語</a> | <a href="docs/README.ko.md">한국어</a> | <a href="docs/README.es.md">Español</a> | <a href="docs/README.fr.md">Français</a> | <a href="docs/README.de.md">Deutsch</a></p>

A customizable Minecraft client for **Fabric, Forge, and NeoForge** featuring in-world 2D/3D projection, spatial audio, particle scenes, floating lyrics, and AI creative tools.

Latest release: **[v1.4.0fix2](https://github.com/Mellynea/CaeProgram/releases/tag/v1.4.0fix2)** ([Release Notes](docs/releases/caeduex-v1.4.0fix2.md) · [Changelog](CHANGELOG.md))

## Features

- **2D & 3D Projection**: Place flat, curved, or 45° rear-projection 3D windows/desktops in-world with mouse/keyboard interaction, content-responsive projector light beams, ambient lighting, and [shared viewing](docs/shared-projections.md). *(Windows capture helpers)*
- **Spatial Audio**: World-space audio sources with material-aware reflection, obstruction, and reverb.
- **Music & Floating Lyrics**: 3D album layouts and world-space lyrics, including **Random visible area (8 blocks)** and multiplayer sharing.
- **Buildings & AI Architect**: 3D block material counts, layer inspection, first-person visit preview, and subject-driven AI building design using your own API key.
- **Particles & Config Codes**: Native particle path editor, AI particle designer, and shareable configuration codes.
- **AutoParkour & AI Control / Players**: Waypoint parkour planner, AI workspaces with image input, plus HUD, liquid-glass panel, and utility tools.

## Quick Start

1. Download the single `caeduex-v1.4.0fix2-<loader>-mc<version>.jar` matching your Minecraft version and loader from [Releases](https://github.com/Mellynea/CaeProgram/releases) and place it in `mods/`.
2. Launch Minecraft and press **Right Shift** to open the panel (rebindable). Settings live in `config/cheatprogram-open/`.

| Loader | Java 21+ | Java 25+ |
| --- | --- | --- |
| Fabric | 1.20.1, 1.20.4, 1.21.4, 1.21.10, 1.21.11 | 26.1, 26.1.1, 26.1.2, 26.2, 26.3 |
| Forge | 1.20.1, 1.20.4, 1.21.1, 1.21.10, 1.21.11 | 26.3 |
| NeoForge | 1.21.1, 1.21.10 | 26.2, 26.3 |

## Build from Source

```powershell
python tools/build_fabric.py 1.21.4
python tools/build_forge.py 1.20.4
python tools/build_neoforge.py 26.3
```

See [Forge guide](docs/FORGE.md), [compatibility matrices](compatibility/matrix.json), and [verification guide](verification/README.md).

## License

Source-available for noncommercial use under [PolyForm Noncommercial 1.0.0](LICENSE); historical MIT portions retain their original terms. See [LICENSING.md](LICENSING.md) and [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
