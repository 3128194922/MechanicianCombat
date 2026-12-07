# MechanicianCombat 项目工作规范

## 当前工作阶段（优先遵守）

- 用户于 2026-10-25 明确要求依据本规范和项目文档完成 Forge 移植；已恢复实施，按 [移植指导文档](docs/PORTING_GUIDE.md) 的 R1–R5 阶段推进。
- 此前 `src`、构建配置和迁移工具为未完成草稿。实施前审查并在此基础上修复，不覆盖式重跑迁移脚本，不将草稿视为已完成移植。
- 仅修改主项目；参考源码、其他模组和原始美术文件只读。按阶段记录编译与运行证据。
- 原有依赖批准继续有效，但不等同于要求立即实施。
- 用户已决定在本项目内实现风弹，参考 GitHub 的 Forge 1.20.1 回移项目；参考研究与固定提交见 `docs/风弹参考项目与实现方案.md`。不新增风弹模组前置；获取方式由整合包配置配方或掉落，本模组不内置配方。当前手持使用、消耗、生成、实体命中/击退、按钮、雪球偏转、失败生成保护及落伤保护已在正式映射隔离专服通过；真实客户端输入和观察者效果同步仍未验证。
- 用户已要求移植忠诚附魔支持，落实到熔铁弩矢的移植需求；不据此开放其他附魔。关于撞方块消失，用户要求完全复刻原项目，因此保留 50% 消失，只有未消失的弩矢可忠诚返回；具体证据见移植评估报告第 6.2 节。忠诚附魔入口已接入附魔台和铁砧；目标版专服已验证 API、512 次方块命中消失采样，以及手持、枪械和 Curios 背包三条真实墙面碰撞、自然回飞、拾取和单次充能结算。生存客户端附魔台/铁砧手动 UI 仍待验。
- 用户已确认熔铁弩矢的忠诚附魔在生存模式下同时支持附魔台与铁砧。
- 用户于 2026-10-25 批准固定版本 MixinGradle 0.7.38 作为构建期插件，用于生成 Forge Mixin refmap；不作为运行时依赖。
- 用户于 2026-10-26 明确批准将 Accessories 集成替换为 Curios API；不删减背包玩法。当前选用官方 Curios Forge 1.20.1 `5.11.1+1.20.1`，依赖 JAR 的 SHA-512 为 `b6dffc8d2da3e79203b6db7bd3970de7363cabfdd0139b475cf77b049419ea19dd857c74e5450728a1606c2c54957fb9ff0a50381311771e8507b5f05048bb46`。运行时前置范围按最低版本开放，不限定锁文件中的精确版本；Minecraft 仍精确 1.20.1，Forge 仍限制 47.4.28 系列。Curios 背包槽/标签/装备查询已在目标正式映射服通过断言。当前正式候选主 JAR 为 `015048C12297DC4E68A22B2A085386823B02B5FE369E0255E41B3941672B7A8D`（980,699 字节）；`build/libs/`、`dist/` 哈希相同，并与最新重复 clean build、专服双进程行为/NBT验收和 G/H 双客户端 UI/NBT 同步证据一致。此前 `2AC7A0D07F28CE4661D6474FDEA19AAD714D33CE6271D741578377C9BB395B1D`（973,544 字节）是前一候选，仅保留为历史证据。枪械灰白几何、真实手动菜单/断线安全、观察者同步与听音仍未验收。Accessories beta46 的运行日志与对照均是历史证据，不再作为当前运行依赖。详见 `docs/PROGRESS.md` 及 `docs/evidence/forge-47.4.28/`；不得把编译通过等同完整玩法验收。
- 用户已于 2026-10-25 再次明确恢复实施，并将唯一最终目标锁定为 Forge 47.4.28 / Java 17。先前 47.4.6 的 JAR 与日志仍仅作历史基线；当前正式哈希 `015048C12297DC4E68A22B2A085386823B02B5FE369E0255E41B3941672B7A8D` 已通过重复 clean build、两进程专服验收、默认早显 G/H 双客户端启动和菜单/NBT同步验收。早先主显示器初始化错误为间歇性历史阻断；真实键盘/动作、观察者战斗同步、音效试听、异常菜单断线与视觉对照仍未验收，整体仍未完成。

## 项目目标与边界

- 将 `E:\Server_mod\MechanicianCombat-source-r349-20261025_030512` 的 r349 功能移植到 Minecraft **1.20.1 / Minecraft Forge / Java 17**。
- 主项目只能是 `E:\Server_mod\MechanicianCombat`。参考源码、其他模组和原始美术文件只读；禁止在参考目录修复、生成文件或运行会写入的构建脚本。
- 开始工作先阅读 [移植指导文档](docs/PORTING_GUIDE.md)，检查其中的依赖批准记录、阶段状态与验收要求。
- 使用 `minecraft-forge` 技能；查询 1.20.1 实际 API，不能套用 NeoForge、1.20.5+ 数据组件或 1.21 网络接口。
- 遇到不确定且会改变玩法、依赖、兼容性或实施范围的方案，停止相关实施，给用户多个选项；可以继续不依赖该决定的检查和文档工作。

## 上游移植必须保留的本地方案（强制）

从上游 `OrcosD-art/MechanicianCombat`（当前基线 r1421 / `b72fec1`，含 r1055 / r1071 / r1235 历史快照）同步代码或资源前，
先核对本节。以下三块是本地已交付的差异方案：**禁止用上游实现整体覆盖、简化、回退或“顺手统一”**。
上游存在同名文件时只允许增量合并；冲突时以本地方案为准，并在提交信息和 `docs/PROGRESS.md`
写明“保留本地实现”及原因。逐项验收不通过时，按“未验证”标注，不得声称移植完成。

### 1. 动力剑当前方案

- 物品链路：`item/KineticSwordItem` 继承 `BowgunItem`，复用枪械状态机、rig 与第一人称链路；
  右键不进入瞄准。弹药环对动能剑整体关闭（滚轮、中键、F、K、右下角弹药 HUD 均不生效，
  见 `TkGun.usesAmmoRing`）。
- 连段：左键 `GS_ATK_1..6` 六段、服务端伤害帧、前冲、连段缓冲、松手后的 `_back-idle` 收势，
  全部保留；不得用上游新连段表直接替换。
- 立场与热量：空格发送 `KineticStancePayload` 切换本地立场；开启时伤害改为 `indirectMagic`，
  热量每秒 +1%、每命中有效实体 +5%、满 100% 强制关闭，关闭后每秒 −1%，右下角复用热量槽；
  能量面 `KineticSwordEnergy*` 在立场开启期间常亮。
- 右键：上游特殊分支 `GS_ATK_2-5 / 3-5 / 4-5` 与 `rotate_effect`、专属 spark，
  只在 ATK1/2/3 中后段按 `kineticSwordSpecialCutTick` 触发；结束后按住左键回 ATK2，否则收势。
- 翻滚六连斩：Alt/Combat Roll 沿翻滚方向进入六连斩，期间 `state` 保持 `ROLL`；
  `BowgunRig.pickKineticSword` 必须先判断 `ROLL && kineticRollCombo`，再回退普通 `ROLL -> GS_run`
  （历史 bug：顺序写反导致连斩播跑步动画）。
- 动作与资源：保留本地 `GS_ATK_*_draft`、`roll` 等拆分片段和本地
  `bowgun_rig` / `veritas` 动画表；上游动画 JSON 只增量合并，禁止整文件覆盖。
- 输入边界：攻击硬直或技能动作期间，只有 `canTriggerDodge` 为真才预转向/发送翻滚方向；
  翻滚期间不锁 WASD；后滚只位移、不发速度奖励，结束恢复相机朝向。

### 2. 根据 WASD 控制的冲刺/翻滚方向

- 方向来源唯一：`TkGunClient.rollInput` 读取 `keyUp/keyDown/keyLeft/keyRight`，
  生成 `GunRollPayload(forward, left, yaw)`，yaw 取当前越肩/主相机。
  禁止改成固定前向、仅 W、或鼠标朝向决定冲刺方向。
- 按键帧：`SprintDirectionCorrection.alignForRoll` 只把原始 `forwardImpulse/leftImpulse`
  写回输入，**不提前修改玩家 yaw**；Combat Roll 用原始输入自行旋转。
  提前掰朝向会造成“后退变前冲、左右翻滚方向错位”。
- 服务端权威：`TkGunServer.handleRollInput` / `RollDirection.fromInput` 按
  `forward/left/yaw` 计算翻滚、滑铲和六连斩位移；客户端预测必须与之保持一致。
- 翻滚后疾跑转向：`SprintDirectionCorrection.correct` + `DodgeSprintControl`
  只处理“仅按 W 且疾跑”的 A/D ±4°/tick 缓慢转向；`GunClientState.dashing` 的加速窗口内
  不接管 A/D（否则左右翻滚会被持续拉偏）。
- 触发方式：`TkGunClient.isRollTriggerTick` 做按下边沿检测；验收时不能用
  `KeyMapping.setDown(true)` 模拟“按一下”，要发真实 C2S 包或走 `gameMode`。

### 3. 枪口指示器、准心常态显示与腰射

- 枪口指示器：`GunReticle.drawMuzzleReticle` 画的是**实际弹着点圈**
  （`GunCamera.impactPointForRender`，从枪口沿枪管方向第一个命中点的屏幕投影），不是枪口本身；
  瞄准时圈收敛到准心，超出枪口左右 25° 扇区时显示左右箭头。
  保留既有规格：256×256 画布、15×15 单像素白圈、15×15 单像素 X 准心、命中 3px 四向闪光。
- 准心常态显示：持枪即显示自绘 X 准心和落点圈，不要求瞄准或按右键。
  `GunCrosshairEvents` 只在 `TkGun.usesAmmoRing`（真枪）时取消原版准心；动能剑保留原版准心。
  禁止改成“仅瞄准时显示”，也禁止恢复原版准心覆盖自绘准心。
- 腰射：左键立即 `fireHipImmediately`，不要求右键或进入瞄准；起点用
  `GunCamera.hipFireOrigin`，方向用 `directionToCrosshair`。
  **必须先算射线、再掰玩家朝向**，否则子弹会相对指示圈系统性偏左。
- 腰射参数：`MAG_CAPACITY_HIP`、`HIP_AIM_RAISE_TICKS` / `HIP_AIM_LOWER_TICKS`、
  `HIP_QUEUE_MAX` 与腰射射击节奏保持不变；`HipFireOrigin` 在奔跑姿态下按枪口前向/侧向偏移
  预测枪口，不得删除。
- 枪口表现：`captureMuzzle` 每帧从 `locator` 骨骼取样，`MuzzleGlowParticle` 与枪口火光保留；
  不要再加白色定位点或每帧调试日志。

每次上游移植后至少验收：动力剑六段、右键特殊段、空格立场与热量、W/A/S/D 四个方向的
翻滚/冲刺、持枪准心常显与落点圈一致、左键腰射弹道与圈一致。未通过项写入
`docs/PROGRESS.md` 并标注“未验证”。

## 身份与目录

- 展示名称：`MechanicianCombat`；模组 ID 与资源命名空间：`tkgun`，保留源项目注册 ID。
- 目标 Java 根包：`com.mechaniciancombat`。这是移植组织方案，不改变物品和资源 ID；包路径禁止出现 `example`。
- 使用标准 Gradle 工程结构：`src/main/java`、`src/main/resources`、`src/test/java`、`docs`。
- 不把参考包的 `build`、`release`、`deps/*-named.jar`、`fapi-named` 当作 Forge 工程或运行依赖复制进来。

## 依赖规则

- Minecraft、Forge 与其标准构建工具以外的第三方依赖，必须先确认参考项目有使用依据，并取得用户同意；批准记录写入指导文档。
- 用户于 2026-10-25 已批准 **A 方案**：允许原项目已有前置的 Forge 1.20.1 对应版本，完整保留玩法；额外新依赖仍需单独确认。具体版本须检查实际元数据/API，不因文件名或目录中已有 JAR 就视为兼容。
- 传递依赖同样列入清单；用户已明确批准使用 Curios API 替换 Accessories。除此之外仍禁止擅自添加 Architectury、兼容加载层、动画替代库或测试库。
- 未经同意不得修改其他模组来配合本项目。目标前置无适用版本时，先提出方案，不可静默删功能。
- 依赖版本必须锁定，记录来源、用途、加载器、运行侧和必要性；禁止 `+` / `latest` 动态版本。

## 实现规则

- 注册使用 Forge `DeferredRegister` / `RegistryObject`；模组生命周期与游戏事件分清事件总线。
- 服务端决定弹药、伤害、冷却、状态迁移与背包目标；客户端发送意图并显示服务端结果。
- 网络使用 Forge 1.20.1 `SimpleChannel`；固定消息编号和方向、校验输入、在游戏线程执行；不信任客户端提交的伤害、目标或物品。
- 1.20.1 物品数据使用 `CompoundTag` 等该版本机制，保留原键含义，验证空弹匣、换枪、重登与菜单关闭后的持久化。
- 客户端渲染、HUD、按键、相机和客户端前置必须隔离加载；专用服务端不能加载 `net.minecraft.client.*`。
- 优先 Forge 事件。确需 Mixin 时逐个核对 1.20.1 目标签名、侧别和 refmap，不能靠关闭 required / 降低 require 掩盖失效。
- 保留动作时序、注册 ID、模型骨骼名、动画名和声音事件名。禁止用占位物品、空实现、禁用关键代码冒充完整移植。
- 只做移植所需重构，尊重用户现有修改；不要顺便改平衡、操作方式或重导出美术资源。

## 验证与交付

- 每个功能登记“未开始 / 实现中 / 编译通过 / 运行验证通过 / 阻塞”，不能将编译通过等同实机通过。
- 构建、资源检查、专用服务端启动、客户端启动、双人联机和关键玩法验收分别留证；未执行的检查明确标注。
- 构建失败应报告真实原因；禁止用旧 JAR、Fabric JAR 或空壳 JAR 作为 Forge 移植成果。
- 发布文件须包含 MC/加载器/移植版本标识，记录 SHA-256、依赖清单、已验证项和已知问题。
- 沿用原作者署名并核对授权。参考包中的第三方 JAR 不随本模组重新打包分发。
- 对用户使用简洁中文。每次用户可见答复均附：

【前端变前台，后端变后厨，python送到家，Java炒米粉】

## 实机验收脚本（`-Ptkgun.demo`）使用要点

`client/GunDebugHarness` 是隔离客户端里的自动演示/截图脚本，踩过的坑记录在此：

1. **必须用 `-Ptkgun.demo=1`，不是 `-Dtkgun.demo=1`**。
   Gradle 的 `-D` 只作用于 Gradle 进程本身，**不会**进入 `runClient` fork 出来的
   Minecraft JVM —— 表现是"demo 一直没跑"，日志里连一行 `[tkgun-demo]` 都没有。
   `build.gradle` 的 `client` run 已把 `tkgun.demo` 等属性转发给客户端 JVM。
2. **先删 `validation/forge-47.4.28/dev-run/saves/<world>/session.lock`**。
   上次客户端被强杀会留下锁文件，下次启动报
   `Failed to read level ... data`（`IOException`），世界打不开、`client.player` 为 null，
   demo 的 tick 直接 return。删除用 Python `pathlib.Path.unlink()`，`Remove-Item` 会被策略拦截。
3. **`/tkgun kit` 必须同时把选中槽位切到 0**。
   只 `setItem(0, ...)` 而玩家 `selected` 是别的格（实测 8）时，服务端看到的"主手"不是枪，
   `holdingGun` 仍为 false，开火包被忽略。命令里已补 `selected = 0` + `ClientboundSetCarriedItemPacket`。
4. **不要依赖第三方 HUD 模组的按键**。
   进专注原来走 `pressHudSkillKey`（模拟外部 HUD 技能键），隔离客户端没有那个 mod，
   按键永远找不到 → 整段 `Focus_*` 从未播放。现在直接发 `GunFocusPayload`。
5. **专注里必须真的扣扳机**，否则只会看到 `Focus_ready → Focus_hold`，
   永远没有 `Focus_shooting*`，蹲射"射击瞬间是否站起"就无从验收。
6. **`/tkgun kit` 必须同时初始化枪的弹药环**（`GunAmmoData.save`）。
   只把箭放进背包槽 1 是不够的：开火时服务端从**枪的 NBT 弹药环**取弹，
   环是空的就一直"空仓"静默拒绝 —— 扣了扳机但一发不出，日志里也没有明显报错。
   表现是 demo 跑了几千 tick、`rig ->` 里一次 `Focus_shooting` 都没有。
7. **按枪种验收**：`-Ptkgun.demoGun=abyssal_ancient_cannon` / `veritas_et_justitia`。
   蹲射 bug 只出现在这两把，只验默认的 `bowgun` 等于没验到问题所在。
   世界是持久化的，上一轮留下的枪会让 `holdingGun` 一进世界就为 true；
   demo 已改成"先按 `DEMO_GUN` 强制发一次再判断"，不要改回去。
8. **`KeyMapping.setDown(true)` 不能模拟"按一下"**。原版 `handleKeybinds` 用的是
   `consumeClick()`（按下边沿），`setDown` 不产生边沿，`Item#use` / 快捷栏切换
   都不会发生。要真的触发就用 `client.gameMode.useItem(...)` 或直接发对应的 C2S 包。
9. 演示世界是**持久化**的：上一次留下的实体（炮台、掉落物）会一直存在，
   可能占住数量上限或干扰计数。演示开头该清的先清（`kill @e[type=...]`）。

