# CaeDuex v1.4

[English](#english) | [中文说明](#中文说明)

## 中文说明

**CaeDuex v1.4** 正式发布，带来 **3D 投屏与真实投影光束**、**悬浮字幕 8 格内可见随机区域播放**、**任意题材自主设计的 AI 建筑提示词**，并完整包含 `v1.3fix` 的原生内存与稳定性修复。所有历史版本与标签保持不变。

### 本版亮点

- **3D 投屏（45° 背投膜）与真实投影光线**：
  - 支持将应用窗口或桌面以 45° 光学背投膜方式投影到世界中，提供 **增强 (`film_enhanced`)**、**原生 (`film_native`)**、**经典 (`film_classic`)** 三种画质模式，支持黑色背景抑制、投影仪位置自定义/自动定位、光路遮挡检测、背面观看自动镜像与环境光联动。
  - 关闭「隐藏投影仪」（即开启投影仪显示）后，投影仪镜头会向屏幕中正在发光的位置投射真实的加色体积光束：光线颜色和落点随画面亮区同步移动，近镜头聚束、远端自然衰减，全黑画面不发光，并开启深度测试防止穿墙透出。
  - 性能控制：直接复用已有显示帧像素，无显存回读；固定 `8×6` 采样网格，上限 30Hz 并在静止画面收敛后跳过采样，单次绘制最多 1152 个顶点。
- **悬浮字幕新增「随机区域（8 格内）」定位模式 (`lyrics_random`)**：
  - 每句歌词在玩家 **8 格以内** 的可见空间随机选位显示，完整检测主歌词、译文与动画位移后的 8 个包围盒角点，确保始终位于当前视野内且不被方块遮挡。
  - 玩家转身导致歌词离开视野或被遮挡时会立即重新选位；在窄房间内自动回退到更近的可见距离，完全贴墙被挡时隐藏并限频重试。
- **AI 建筑按任意题材自主设计**：
  - 重构 AI 建筑设计提示词，不再默认套用房间/房屋模板，AI 会根据用户请求自主设计船只、森林、雕塑、像素画还原、桥梁或建筑等任意题材，同时保留材料统计、逐层检查与第一人称飞行预览。
- **原生内存与稳定性修复（含 `v1.3fix` 全部修复）**：
  - 复用 Minecraft 1.20.1 / 1.20.4 HUD 原生绘制缓冲区，安全释放旧版预览缓冲区，在预览/着色器初始化失败时释放资源，并拦截尺寸溢出的损坏建筑文件。
- **保留原有核心功能**：
  - 完整保留普通 2D 平面/曲面投屏、原生分辨率与原生帧率捕获、多屏管理、鼠标键盘交互、共享投屏与共享歌词、空间音频、粒子特效、AutoParkour、AI 控制与 AI 玩家等全部功能。

### 安装与升级

- 选择与你的 **Minecraft 版本**和**加载器（Fabric / Forge / NeoForge）**完全匹配的一个 `caeduex-v1.4-<loader>-mc<version>.jar`，放入该实例的 `mods` 目录并替换旧版 JAR（不要同时放入多个版本）。
- 现有配置文件与建筑文件保持兼容，本地设置存放在 `config/cheatprogram-open/`。
- 本次提供全部 **20 个兼容安装包**（10 个 Fabric、6 个 Forge、4 个 NeoForge）及 `SHA256SUMS.txt` 校验清单。

### 验证说明

- 通过了悬浮字幕可见性/8 格范围/遮挡重选、3D 投影仪亮区追踪/色彩/衰减/性能、应用投屏设置、捕获纹理格式、AI 设计提示词及建筑 NBT 文件等离线无窗口专项校验。
- 20 个兼容目标均经过独立构建、Mixin/元数据/完整性清单与功能字节码审计，源码哈希一致。
- 本次未执行闪屏测试或完整游戏内逐版本全功能回归测试，欢迎在实际使用中反馈问题。

---

## English

**CaeDuex v1.4** introduces **3D rear-projection film with content-responsive volumetric projector light**, **visible random-area floating lyrics within 8 blocks**, **subject-driven AI building design prompts**, and includes all native-memory and stability fixes from `v1.3fix`. All previous releases and tags remain untouched.

### Highlights

- **3D rear-projection film & realistic projector light beams**:
  - Project application windows or your desktop onto an angled 45° rear-projection film in-world with **Enhanced**, **Native**, and **Classic** film modes, optional black suppression, automatic or custom projector placement, optical-path obstruction checks, rear-view mirroring, and ambient lighting.
  - When projector display is enabled (with **Hide projector** turned off) and the light path is clear, additive volumetric light shafts extend from the projector lens to glowing areas of the screen and move synchronously with bright highlights and their colors. Beams feature lens-throat concentration, two-stage distance falloff, depth testing against walls, rear-view mirror alignment, automatic density damping on bright frames, and zero emission on dark/black frames.
  - Performance-bounded: samples existing CPU-side displayed frame pixels with no GPU readback, fixed `8×6` sampling capped at 30 Hz (0 reads once a static frame settles), and a single draw call bounded to at most 1,152 vertices.
- **Floating lyrics — Random visible area (within 8 blocks) (`lyrics_random`)**:
  - Places each lyric line at a random world position strictly within 8 blocks of the player, testing all 8 corners of the conservative bounds (including translations and animation offsets) against both the camera frustum and visual block occlusion.
  - Relocates immediately if the player looks away or a block obstructs the caption, falls back to closer distances in tight rooms, and hides with rate-limited retries when completely blocked.
- **Subject-driven AI creation prompts**:
  - Updated AI architect prompts design freely for any requested subject (ships, forests, image recreations, sculptures, bridges, buildings, and more) rather than assuming a house/room layout.
- **Native memory & stability fixes (includes all `v1.3fix` fixes)**:
  - Reuses native drawing buffers on Minecraft 1.20.1 / 1.20.4, safely releases legacy preview buffers, cleans up preview meshes/GPU/shader resources on failure, and rejects building files with overflowed dimensions.
- **Existing features retained**:
  - Keeps standard flat/curved app casting, native resolution and frame rate capture, mouse/keyboard interaction, shared projections & lyrics, spatial audio, particles, AutoParkour, AI Control, and AI Players.

### Installation

- Download the single `caeduex-v1.4-<loader>-mc<version>.jar` matching both your exact Minecraft version and mod loader (Fabric, Forge, or NeoForge), and replace any previous CaeDuex JAR in that instance's `mods` directory.
- Includes all **20 builds** (10 Fabric, 6 Forge, 4 NeoForge) and `SHA256SUMS.txt`. Existing configurations and building files remain compatible under `config/cheatprogram-open/`.

### Verification Scope

- Passed offline headless checks for visible 8-block random lyric bounds/occlusion, projector light highlight tracking/color/falloff/performance, AppCast slot settings across all version layers, capture texture format and scheduling, AI design prompts, and building NBT bounds.
- All 20 compatibility targets passed independent builds and artifact/integrity audits from one verified source tree.
- No flashing tests or exhaustive in-game gameplay regressions across every version were performed.
