# CaeDuex v1.4.0fix2

[中文说明](#中文说明) · [English](#english)

[English](#english) · [中文说明](#中文说明)

[中文说明](#中文说明) · [English](#english)

## 中文说明

- **睡醒后仍是夜晚（26.3）**　修复客户端丢失服务器时间更新的问题。服务器跳过夜晚后，主世界会显示清晨。开启「时间修改」时仍显示你设定的时间，关闭后立即跟随服务器。此修复保留原有睡眠规则。旧版的时钟读取方式没有同一问题。
- **输入法切换**　在原版界面和模组文本框输入时，面板快捷键（默认右 Shift）让出按键。26.3 会在文本框获得焦点且 SDL 输入会话丢失时恢复输入。26.x 的世界面板和投屏文字模式支持输入法预编辑。使用 GLFW 的 Windows 版本也改进了切换输入法时的按键处理。

### 安装

从 20 个包中选择与游戏版本和加载器匹配的一个 JAR，替换 `mods` 里的旧版。共提供 Fabric 10 个、Forge 6 个、NeoForge 4 个。可用 `SHA256SUMS.txt` 校验。Fabric 可能提示 `1.4.0fix2` 不符合语义化版本格式，本次验证中该提示未阻止加载。

### 验证范围

在 26.3 Fabric 的实际客户端时钟类上验证了从夜晚跳到清晨、暂停、变速和「时间修改」开关。另检查了 Windows 输入法消息、快捷键和投屏输入。未启动完整游戏，也未在反馈者的输入法环境中实测。

## English

- **Still dark after sleeping on 26.3** — The client now keeps the clock that receives server time updates. When the server skips the night, the Overworld shows morning. TimeChanger still shows the selected time while enabled and returns to server time as soon as you turn it off. Sleep rules are unchanged. Earlier versions use a different clock read path.
- **Input method switching** — The panel shortcut (Right Shift by default) yields to vanilla screens and mod text fields. On 26.3, focused editors can recover a lost SDL text session. World panel and projection text input on 26.x now support native composition. Windows GLFW builds also handle input language changes during composition.

### Installation and checks

Replace the old file in `mods` with one JAR matching your game and loader. There are 10 Fabric, 6 Forge and 4 NeoForge builds. Verify your download with `SHA256SUMS.txt`. Fabric may warn about the version format `1.4.0fix2`. This warning did not block loading in our checks.

Tests covered night-to-morning updates, pause, rate changes and TimeChanger toggling on the actual 26.3 Fabric client clock classes. Separate checks covered Windows IME messages, shortcut routing and projection input. We did not launch a full game or test the reporter’s specific IME setup.
