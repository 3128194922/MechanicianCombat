# MechanicianCombat（Forge 1.20.1 移植）

![Minecraft 1.20.1](https://img.shields.io/badge/Minecraft-1.20.1-62b47a?style=flat-square)
![Forge 47.4.28](https://img.shields.io/badge/Forge-47.4.28-f16436?style=flat-square)
![Java 17](https://img.shields.io/badge/Java-17-ee9258?style=flat-square)

本仓库是 [OrcosD-art/MechanicianCombat](https://github.com/OrcosD-art/MechanicianCombat) 的 **Minecraft 1.20.1 / Forge 移植 Fork**，只保留 `main` 分支。

目标是在 1.20.1 上尽量完整地保留上游的枪械、近战、战斗背包、机械师护甲、技能、动画和视觉反馈，同时把 1.21.1 专用 API 替换为 1.20.1 / Forge 可用的实现。

> **这不是上游 1.21.1 版本的等价发行版。** 本 Fork 与上游的模组 ID、网络协议、物品数据和依赖均不同，不能与上游 JAR 混装，也不能直接加载 1.21.1 世界。

## 与上游版本的主要差异

| 项目 | 上游 OrcosD-art/MechanicianCombat | 本 Fork |
| --- | --- | --- |
| Minecraft | 1.21.1 | **1.20.1** |
| 加载器 | NeoForge 21.1+ / Fabric | **Forge 47.x（基准 47.4.28）** |
| Java | 21 | **17** |
| 模组 ID / 命名空间 | `mechaniciancombat` | **`tkgun`** |
| 管理命令 | `/mechaniciancombat` | **`/tkgun`** |
| 物品数据 | 1.21.1 数据组件 | **1.20.1 `CompoundTag` / NBT** |
| 饰品与背包槽 | Accessories | **Curios（背包使用 `back` 槽）** |
| 风弹 | 1.21.1 原版风弹 | **自带 `tkgun:wind_charge`，不依赖额外风弹模组** |
| 可选联动 | Better Combat、Cloth Config | **Combat Roll、Shoulder Surfing、Cloth Config** |
| 世界兼容 | 1.21.1 世界 | **仅 1.20.1；不支持 1.21.1 世界降级** |
| 内容基线 | r1071 | **主要对齐 r994，并包含部分 r1034 改动** |

由于模组 ID 和资源命名空间从 `mechaniciancombat` 改成了 `tkgun`，上游 1.21.1 的资源包、数据包、配方、标签和命令不能直接套用；跨版本联机也不可行。

## 已移植的玩法内容

除平台适配外，本 Fork 保留并接入了以下系统：

- **枪械与弹药**：破垒重炮、静谧风暴、专注/腰射、装填、过热、弹药环，以及熔铁弩矢、爆破弹、切割风弹、幽匿弹、玫瑰石英弹、霰弹等弹种。
- **近战与技能**：枢德之裁、动能剑、灵魂之锚、灵魂锁链、战旗、要塞技能及相关冷却、粒子、音效和第一/第三人称表现。
- **战斗背包**：18 种背包（含配色变体）、改装台、背包核心、便携发射器、自动便携发射器、跳跃背包推进器、推进导弹舱。
- **机械师护甲**：底衣、胸甲、护腿、战靴、护甲零件、内衬显示与服务端能力判定。
- **召唤物与部署物**：机械师猎矛及固定炮台、动力剑相关实体等。
- **表现层**：GeckoLib 模型、PlayerAnimator 玩家动作、越肩相机、HUD、准星、枪口火焰、能量与命中特效。

上游的部分玩法数值、动作时序和资源名保持不变，以便整合包作者按原项目文档配置。

## 移植实现上的差异

### 平台与数据

- 注册全部改为 Forge `DeferredRegister`，生命周期与游戏事件分离。
- 网络改为 Forge 1.20.1 `SimpleChannel`，沿用服务端权威的弹药、伤害、冷却和状态机设计。
- 1.21.1 数据组件替换为 1.20.1 NBT，保留原有键含义，并处理换枪、重登、空弹匣和菜单关闭后的持久化。
- 客户端渲染、按键和相机代码与专用服务端隔离，专用服务端不会加载 `net.minecraft.client.*`。

### 依赖替换

- **Accessories → Curios**：背包、底衣和护甲零件改走 Curios 槽位与标签，其中背包固定使用 `back` 槽。
- **原版风弹 → 自带风弹**：1.20.1 没有原版风弹，因此新增 `tkgun:wind_charge` 物品、实体、方块交互、击退和坠落保护逻辑。
- **熔铁弩矢忠诚**：按 1.20.1 的附魔与三叉戟返航机制重写，支持附魔台和铁砧，并保留撞方块后 50% 消失的规则。
- **Combat Roll / Shoulder Surfing**：作为可选联动接入；未安装时不影响模组基础功能。

### 渲染与动画

- 1.21.1 的部分渲染管线、后处理和动画接口在 1.20.1 不存在，相关效果改为 GeckoLib、`PoseStack` / `BufferSource` 和手写状态同步实现。
- 玩家骨骼动作通过 PlayerAnimator 与自定义姿态桥接；猎矛部署等动作直接解析上游动画资源，避免依赖 1.21.1 的动画注册表行为。
- 受平台能力限制，个别特效的层次、遮挡和过渡不会与 1.21.1 逐帧一致。

## 尚未同步的上游内容

本 Fork 目前主要对齐到上游 **r994 / r1034** 一线，以下较新的表现层内容尚未完整移植：

- r1055 的玩家常态动作体系、镜头切换过渡、斩击命中序列图和模板缓冲遮挡方案。
- r1071 的动画平滑、战斗反馈调整，以及背包锁定音效和锁定粒子。

因此，本 Fork 的第三人称动作、命中特效和部分镜头表现仍使用较早的实现，不能按上游 r1071 的画面标准对照。

## 当前状态与已知限制

- 构建、资源契约和主要服务端行为已通过本地检查；GameTest 覆盖枪械状态机、技能、背包、护甲、网络包和部分实体行为。
- 最近一轮 GameTest 中仍有 1 项既有的滑铲尾段移速用例失败，尚未修复。
- 真实客户端的第三人称动作、护甲/背包外观、命中特效和音效仍未完成系统性的画面验收。
- 多人环境下的远端动作、弹体、粒子、音效和延迟表现尚未完整验收。
- 上游 r1055 / r1071 的最新动画与战斗反馈尚未同步，详见上一节。
- 不提供 Fabric 构建，也不提供 1.21.1 → 1.20.1 的世界转换。

## 安装

**环境**

- Minecraft **1.20.1**
- Minecraft Forge **47.4.28**（`mods.toml` 要求 `[47.4.28,48)`）
- Java **17**
- 客户端与服务端都需要安装本模组

**必需前置**

| 模组 | 版本 |
| --- | --- |
| GeckoLib | 4.8.4+（Forge 1.20.1） |
| PlayerAnimator | 1.0.2-rc1+1.20-forge 或更高 |
| Curios API | 5.11.1+1.20.1 或更高 |

**可选前置**

| 模组 | 用途 |
| --- | --- |
| Combat Roll 1.3.3+1.20.1 | 翻滚与闪避联动；需要 Cloth Config 11.1.136+ |
| Shoulder Surfing Reloaded 4.21.0 | 越肩视角联动 |

不要同时安装上游 1.21.1 版本与本 Fork。

## 构建

需要 JDK 17。项目使用 Gradle 8.8 / ForgeGradle 6.0.54 和 Mojang 官方 1.20.1 映射。

```powershell
.\gradlew.bat build
```

离线环境可使用项目脚本绕过 ForgeGradle 的联网证书预检：

```powershell
.\tools\build-offline.ps1 -Task build
```

产物位于 `build/libs/`。文件名带 `-gametests` 的是测试模组，不要放入正式整合包。

## 文档

- [移植指导](docs/PORTING_GUIDE.md)
- [移植执行记录](docs/PROGRESS.md)
- [Forge 47.4.28 移植现状](docs/Forge-47.4.28移植现状与后续行动报告.md)
- [依赖锁定清单](docs/DEPENDENCIES.json)
- [近期修复记录](docs/fixes-2026-11-23.md)

## 署名与许可

玩法、美术资源与原始代码来自 [OrcosD-art/MechanicianCombat](https://github.com/OrcosD-art/MechanicianCombat)。本仓库仅做 Minecraft 1.20.1 / Forge 平台移植与适配，不重新授权上游美术资源；源代码元数据沿用 MIT，原始资源权利归原作者所有。
