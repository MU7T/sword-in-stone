# 誓约胜利之剑 (Excalibur)

适用于 **Minecraft Java 版 1.21.1 / NeoForge** 的模组。

在世界上会随机生成一座被岁月侵蚀的**誓约祭坛遗迹**：六层石阶托起**剑之底座**，底座上插着一把**誓约胜利之剑**；
祭坛北侧立着一位须发花白、拄剑俯首的老骑士石像 —— 那是把剑留给后人的年迈战士。
它是一把可以前期就靠运气拿到的中后期武器 —— 只要你找得到它，并且攒够经验。

---

## 一、内容一览

### 1. 誓约祭坛遗迹（结构 `sword_in_stone:sword_tower`）

* 生成生物群系：平原、森林、白桦林、黑森林、针叶林、雪原、热带草原、丛林、沼泽、恶地、石岸、沙漠等主世界陆地群系。
* 生成频率：**约为村庄的一半**（结构集 `spacing = 68`，村庄为 34，即单位面积上的刷新密度减半）。
* 结构形态（全部由代码生成，不含二进制 `.nbt` 模板）：

```
     +10~+11  老骑士石像的头 / 盔顶（北侧 dz -4..-2，须发用方解石）
       +6     剑之底座（誓约胜利之剑插在这里，中心南移 2 格）
       +5     第五层 3×3
       +4     第四层 3×3（全雕纹）
       +3     第三层 5×5
       +2     第二层 7×7（整体南移 2 格，给石像让位）
       +1     第一层 9×9（四角残柱从这一层顶面起）
        0     地台 13×13（切掉四角）
   -4 .. -1   埋地地基（石砖外圈 + 石头内里，beard_thin 随地形平滑衔接）
```

* 一座**露天**祭坛：六层台阶沿南侧中轴线拾级而上，把剑坛一路抬到老骑士石像**胸口的高度**，让「插在坛上的剑」成为第一眼看到的中心。
* **老骑士石像**（北侧，约 10 格高）：花白胡须（方解石）、低垂的头、宽肩披风、垂在两侧的手臂，双手拄着一把石剑；面朝南方的入口。身后的披风用苔石砖做成做旧的绿色。
* 四角**残柱**高低不一（9 / 5 / 7 / 3 格），石砖 / 苔石砖 / 裂纹石砖 / 雕纹石砖随机混合；地台边缘有 4 处缺口，表面散落青苔毯，残柱侧面垂着藤蔓。
* 阶梯上层两角对称燃着两团**灵魂营火**（幽蓝火焰，会冒烟），夹着入口石阶。
* 东侧地台环上有一只**战利品箱**（使用原版地牢战利品表）。
* > 旧存档里已经生成过的区块不会重刷。要看到新祭坛，请用**新世界**，或到尚未生成过的远处（例如 `/locate` 后传送）查看。

### 2. 剑之底座（`sword_in_stone:sword_pedestal`）

* 只有**祭坛顶端**那一个是插着剑的（`has_sword=true`）。
* 空手或手持物品右键点击插着剑的底座即可尝试拔剑（无需潜行、无需特定物品）。
* 拔剑条件：**玩家经验等级 ≥ 10 级**。
  * 不足 10 级：剑纹丝不动，只会提示当前需要的等级，不会扣经验。
  * 满足条件：扣除 **10 级经验**，誓约胜利之剑直接进入背包（背包满了会掉在脚下），底座变为空底座。
* **剑可以插回去**：手持誓约胜利之剑右键点击**空底座**，剑就会重新插回石中，底座回到 `has_sword=true`。
  这样你可以把它当成一个可反复开关的"祭坛"来用（注意：插回去不返还经验）。
* 底座造型（1.1.0 重做）：三级八角石台 + 金饰带 + 四面发光符文板 + 柱身金箍 + 柱头 + 顶面符文法阵 + 四角水晶尖塔；插着剑时，剑从顶面法阵中央穿出，剑柄朝上。
* 空底座也可以正常放置、破坏，行为与普通装饰方块一致。

### 3. 誓约胜利之剑（`sword_in_stone:stone_sword`）

* 贴图（1.1.0 重做）：32×32 冰晶蓝剑身（中央亮脊 + 两侧倒角渐变）、翼形金护手 + 中央青色宝石、缠金线的皮革握柄、金色球首；手持姿势用 `item/handheld`。
* 稀有度 RARE、1800 耐久、抗火（掉进岩浆不会烧掉）。
* 攻击力：+7（合计 8 点伤害，与钻石剑同级），攻速 1.6。
* 自带技能：**庇护（Sanctuary）**

| 项目 | 数值 |
| --- | --- |
| 触发方式 | 手持誓约胜利之剑，**按住右键蓄力 1.5 秒**后松开 |
| 蓄力不足 | 松开时提示“蓄力被打断”，不消耗、不进冷却 |
| 庇护效果 | **抗性提升 III** + **力量 II** + **迅捷 II** |
| 持续时间 | **10 分钟** |
| 冷却时间 | **12 分钟**（物品栏中会显示冷却读条） |

* 三个效果都是本模组注册的自定义效果，数值与原版同等级药水完全一致：
  * 抗性提升 III → 击退抗性 +0.9，免疫大部分伤害减免（每级 +0.3 击退抗性 + 原版伤害减免逻辑）
  * 力量 II → 近战伤害 +3
  * 迅捷 II → 移动速度 +20%
* 三个效果都有**专属像素图标**（1.1.0 重绘，18×18）：抵抗＝金边蓝盾 + 中央白剑徽；力量＝直立誓约剑 + 金色星芒；速度＝金翼战靴 + 金色速度线。HUD 与物品栏正常显示倒计时，等级显示为 III / II / II。
* 蓄力期间会有拉弓动作、进度音效，蓄力完成后有提示音与“庇护已就绪”提示。

---

## 二、安装方法

### 方式一：直接使用构建好的 jar（推荐）

1. 安装 **NeoForge 21.1.250**（或任意 21.1.x）对应的 Minecraft 1.21.1 客户端/服务端。
2. 把 `sword_in_stone-1.1.0.jar` 放进 `.minecraft/mods/` 目录。
3. 启动游戏即可，无需其他前置模组。

### 方式二：从源码构建

需要 **JDK 21**（Minecraft 1.21.1 要求 Java 21）。

```bash
# Windows
gradlew.bat build

# macOS / Linux
./gradlew build
```

产物位于 `build/libs/sword_in_stone-1.1.0.jar`。

开发环境常用任务：

```bash
gradlew.bat runClient     # 启动带模组的客户端
gradlew.bat runServer     # 启动带模组的服务端
gradlew.bat runData       # 运行数据生成器
```

---

## 三、游戏内指令（调试 / 服主用）

```mcfunction
# 立即在当前位置生成一座誓约祭坛遗迹
/place structure sword_in_stone:sword_tower ~ ~ ~

# 直接获得石中剑 / 底座
/give @s sword_in_stone:stone_sword
/give @s sword_in_stone:sword_pedestal

# 直接给自己上庇护的三个效果（测试用，各 10 分钟）
/effect give @s sword_in_stone:sanctuary_resistance 600 2
/effect give @s sword_in_stone:sanctuary_strength 600 1
/effect give @s sword_in_stone:sanctuary_speed 600 1
```

> 提示：`/place structure` 会以当前位置为结构原点；剑坛在原点上方约 6 格、向南 2 格处。请在空旷处执行。

---

## 四、可调参数

想改数值的话，所有关键数字都集中在这两个文件里：

| 想改什么 | 文件 | 常量 |
| --- | --- | --- |
| 蓄力时长 / 持续时间 / 冷却 | `src/main/java/com/dsh/swordinstone/item/StoneSwordItem.java` | `CHARGE_TICKS` / `SANCTUARY_DURATION_TICKS` / `COOLDOWN_TICKS` |
| 拔剑所需等级 | `src/main/java/com/dsh/swordinstone/block/SwordPedestalBlock.java` | `REQUIRED_LEVELS` |
| 效果等级 | 同上 `StoneSwordItem.java` | `castSanctuary()` 里的 amplifier（2 = III 级，1 = II 级） |
| 生成频率 | `src/main/resources/data/sword_in_stone/worldgen/structure_set/sword_towers.json` | `spacing` / `separation`（调大 = 更稀有） |
| 生成群系 | `src/main/resources/data/sword_in_stone/tags/worldgen/biome/has_structure/sword_tower.json` | `values` 列表 |
| 祭坛的战利品 | `SwordTowerStructure.java` | `buildDecor()` 中的 `createChest(... BuiltInLootTables.SIMPLE_DUNGEON)` |

---

## 五、已验证内容

本项目在真实的 NeoForge 21.1.250 专用服务器上跑过以下验证（非仅编译通过）：

| 项目 | 结果 |
| --- | --- |
| 编译 / 打包 | `gradle build` 成功，产出 `sword_in_stone-1.1.0.jar` |
| 服务端加载 | 启动无报错，`neoforge.mods.toml`、物品/方块/效果/结构全部注册成功 |
| 自定义效果 | `/effect give` 成功施加，`active_effects` 中 amplifier 正确（抗性 2 / 力量 1 / 迅捷 1） |
| 自然生成（1.1.0） | 新建测试世界后用 `/locate structure sword_in_stone:sword_tower` 命中，并传送到未生成区块；确认**新祭坛**（六层石阶、老骑士石像、白胡须、残柱藤蔓、两团灵魂营火、剑坛）完整生成 |
| 资源完整性 | 全部 JSON（结构、结构集、群系标签、战利品表、模型、语言文件）解析通过 |
| 模型烘焙（游戏内，1.1.0） | 进世界时自检：`has_sword=true` → **432 面**（6 张贴图：base/gold/rune/top/crystal/sword），`has_sword=false` → **240 面**（5 张，无 sword）；模型与贴图全部接上（见下方"踩过的坑"） |
| 剑的外观与朝向 | 游戏内截图确认：金色球首朝上、蓝色剑刃朝下插入底座 |

> 1.1.0 的 3D 模型/贴图是先离线用自写的 z-buffer 渲染器出预览校对，再进游戏用新世界实测的。
> 注意：**旧存档里已经生成过的区块不会重刷**，之前的验收截图里看到的仍是旧塔；请用新世界或未生成区块查看新遗迹。

> 说明：受限于纯命令行验证环境（无图形客户端、无真实玩家账号），**“右键蓄力 1.5 秒 → 庇护 → 12 分钟冷却”这条技能路径没有用真人账号点过**。
> 该路径的代码已逐行核对过 1.21.1 的 API 签名，但请在正式游玩前自行进游戏确认一次手感。

### 踩过的坑（供改模型的人参考）

这两个问题都是"MC 静默失败、不报任何错"，排查花了很久，记在这里免得重踩：

1. **UV 空间恒为 `0..16`。** MC 的 `BlockFaceUV` 只做 `convertToFloat`，**不存在 `texture_size` 字段**（原版和 NeoForge 都不解析它）。
   如果按 `0..64` 写 UV，会被当成 `0..16` 解读、全部指到贴图外，MC 会**静默丢掉整个模型**——
   表现就是"方块放下去什么都不显示"。
2. **`parent` 跨命名空间继承不可靠。** 曾把插剑状态的模型写成 `"parent": "sword_in_stone:block/sword_pedestal_empty"`，
   只保留剑的元素，结果游戏里插着剑的状态**只有剑、台座整块不见了**。
   现改为把台座元素**内联**进 `sword_pedestal_with_sword.json`（两个模型都只挂原版 `block/block`），彻底消除该失败点。
   代价：改动台座形状时要同时改两个文件。

`client/PedestalModelCheck.java` 会在进世界时把两个状态模型的烘焙面数与所用贴图打进日志，出问题时先看那里。

---

## 六、工程结构

```
src/main/java/com/dsh/swordinstone/
├── SwordInStone.java                     模组主类，注册所有内容
├── block/SwordPedestalBlock.java         底座方块：拔剑交互 + 含水状态 + 碰撞箱
├── client/PedestalModelCheck.java        启动自检：把底座模型烘焙结果写进日志
├── client/SanctuaryClientEffects.java    三个效果的像素图标绘制
├── effect/SanctuaryEffect.java           庇护效果（无逐帧行为）
├── item/StoneSwordItem.java              石中剑：蓄力、庇护、冷却、悬浮提示
├── item/SwordFeedback.java               动作栏提示小工具
├── registry/ModBlocks.java              方块注册
├── registry/ModItems.java               物品注册 + 创造模式物品栏
├── registry/ModEffects.java             三个自定义效果 + 玩家属性加成
├── registry/ModDataComponents.java      蓄力起始时间数据组件
├── registry/ModStructures.java          结构类型 / 结构碎片类型注册
└── worldgen/SwordTowerStructure.java    誓约祭坛遗迹的代码化生成逻辑

src/main/resources/
├── assets/sword_in_stone/               模型、方块状态、贴图、中英文语言文件
└── data/sword_in_stone/                 结构 JSON、结构集、群系标签、战利品表
```

---

## 七、兼容性

* Minecraft **1.21.1**，NeoForge **21.1.250**（`versionRange="[21.1.250,)"`）。
* 客户端与服务端**都需要**安装。
* 与其它模组无已知冲突；纯服务端逻辑（世界生成、技能结算）均在服务端执行。

---

## 八、构建

需要 **JDK 21**（Minecraft 1.21.1 要求）。仓库自带 Gradle wrapper，直接：

```bash
# Windows
gradlew.bat build

# macOS / Linux
./gradlew build
```

产物位于 `build/libs/sword_in_stone-1.1.0.jar`。

> 首次构建需要联网下载 NeoForge / Minecraft 依赖。若你的环境无法联网，可加 `--offline`
> 并使用已预热过的 `GRADLE_USER_HOME`。
>
> 国内网络下 Gradle 下载较慢时，可自行配置镜像后重试。

---

## 九、许可证

本项目采用 **MIT License**，全文见 [LICENSE](LICENSE)。

简单说，**你可以自由地**：

* 使用这个模组，包括放进整合包、服务器
* 阅读、修改源码，改成你自己想要的样子
* 再分发原版或你修改后的版本，甚至可以商用

**唯一的条件是**：在你分发的时候，保留原有的版权声明和这份 MIT 许可证文本。

软件按"原样"提供，不附带任何担保。

> 想给这个项目提交改动？欢迎直接开 Issue 或 Pull Request。
> Fork 之后改完提 PR 即可，不需要事先征求同意。

### English

This project is licensed under the **MIT License** — see [LICENSE](LICENSE) for the full text.

You are free to use, copy, modify, merge, publish, distribute, sublicense and/or sell
copies of this software. The only requirement is that you keep the original copyright
notice and the MIT license text in all copies or substantial portions of the software.

The software is provided "as is", without warranty of any kind.

Contributions are welcome — feel free to open an issue or send a pull request.

---

## 十、1.1.0 美术重做一览

| 内容 | 文件 | 1.1.0 的变化 |
| --- | --- | --- |
| 手持剑贴图 | `textures/item/stone_sword.png` | 32×32 重绘：冰晶蓝剑身（中央亮脊/渐变倒角）、上扬翼形金护手 + 青宝石、缠金线皮革握柄、金色球首 |
| 插入底座的剑（3D） | `models/block/sword_pedestal_with_sword.json` + `textures/block/pedestal_sword.png` | 64×64 竖向重绘；剑刃 9 段、剑脊、翼形护手 + 宝石凸块、握柄金环、球首；线框与贴图同一套设计语言 |
| 底座（祭坛）模型 | `sword_pedestal_empty.json` / `sword_pedestal_with_sword.json` | 40 个元素的八角祭坛：三级八角台 + 金饰带 + 金箍柱身 + 四面符文板 + 柱头 + 顶面法阵 + 四角水晶尖塔；空台座 240 面、插剑 432 面 |
| 底座贴图组 | `textures/block/pedestal_base.png`、`pedestal_gold.png`、`pedestal_rune.png`、`pedestal_top.png`、`pedestal_crystal.png` | 重绘深青石砖（苔痕/裂纹）；新增古金刷纹、发光符文板、顶面法阵、水晶四张 |
| 三个技能图标 | `textures/mob_effect/sword_in_stone/sanctuary_*.png` | 18×18 重绘：抵抗＝金边蓝盾+白剑徽；力量＝直立誓约剑+金色星芒；速度＝金翼战靴+速度线 |
| 遗迹结构 | `worldgen/SwordTowerStructure.java` | 由石砖塔重做为**誓约祭坛遗迹**：六层台阶 + 老骑士石像（方解石白须、披风、拄石剑）+ 四角残柱 + 苔毯藤蔓 + 两团灵魂营火 + 战利品箱 |
| 生成器/预览工具 | 工作区 `tools/art2026/`（仓库外） | `item-sword.js`、`block-sword.js`、`pedestal-tex.js`、`icons.js`、`build-models.js`、`preview-zbuf.js`、`shrine-plan.js` |

> 模型规则提醒：所有 UV 必须在 `0..16`；两个底座模型都要 `parent: block/block` 且元素内联；z-buffer 预览器不要用旧的画家算法排序（多层盒子会排错）。
