# I07 世界生成、作物与采集方块

| 项 | 内容 |
| --- | --- |
| 状态 | 已完成 |
| 阶段 | B 物料 |
| 依赖 | I05 |
| 原文档 | [additives/08 §C](../additives/08-raw-materials.md)、[additives/07 §世界交互](../additives/07-manual-crafting.md)、[additives/11 §待定问题 14](../additives/11-roadmap.md) |
| 节点 | 1.20.1-forge、1.21.1-neoforge、26.1.2-neoforge |
| 代码位置 | `content.world`、`content.recipes.food`（成品档次报表的来源）、`content.recipes.chemical`（油页岩与煤的干馏）、`platform.item`（焦炭的燃料值）、`core.datagen`（原版烧炼配方）、`dev`（扫描命令的高度）、`platform`（配置、世界生成开关、事件）、`platform.fluid`、`platform.recipe`、`platform.world`、`platform.datagen`、`tools/export`、`tools/models`、`tools/reports`；2026-12-02 重做后的包名 |

## 目标

本模组新增的矿石、作物、海洋植物、树木能在世界中获得；依赖模组缺席的节点有后备来源。

## 范围

- 做：矿石、作物、海洋植物、橡胶树（含木材套组）、硝土方块、后备来源
- 不做：世界交互的玩法逻辑（I12，含 H11 硝土生成、H15 割取）
- 不做：橡胶木告示牌、悬挂式告示牌、船、运输船（2026-11-04 定列入后续，尚未排入计划）

## 任务

- [x] 矿石与地表方块：石膏矿石、天然碱矿、岩盐、钠硝石矿、菱镁矿、后备磷灰石（[additives/08 §C](../additives/08-raw-materials.md)）；矿石物品 ID 加 `_ore`，与 I05 已注册的同名化学品分开（[additives/08 §标签体系 规则 3](../additives/08-raw-materials.md)）
- [x] 作物与灌木：甜菊、薄荷、香荚兰、蓼蓝、迷迭香、栀子等（[additives/08 §C](../additives/08-raw-materials.md)）
- [x] 海洋植物：红藻（石花菜）、麒麟菜；橡胶树（[additives/08 §C](../additives/08-raw-materials.md)）
- [x] 硝土方块（供 W01 方块转化）（[additives/07 §世界交互 H11](../additives/07-manual-crafting.md)）
- [x] 后备来源：未装热力或农夫乐事的节点提供硫、镍、锡、银、铅、乳胶、松脂、树皮、稻米的替代获取方式（[additives/11 §待定问题 14](../additives/11-roadmap.md)）。按 2026-11-04 的回答只做硫、磷灰石、稻谷、树皮；镍、锡、银、铅不做；乳胶、松脂来自本模组橡胶树与 H15
- [x] 新物品与流体加入 08 中对应的标签（`materials/<名>`，松脂流体进 `resin`）；08 §C“获取”栏写的导入（`#forge:ores/gypsum` 等）按 I06 的做法核对后写进 08 的标签表
- [x] 群系修改器按加载器分别生成（[CONVENTIONS §5](../../CONVENTIONS.md)）
- [x] 后备银矿石（2026-12-16 用户定，[11 问题 14](../additives/11-roadmap.md)）：同硫矿石，未装热力时生成、配置可强制启用；掉落粗银，粗银在熔炉、高炉中烧炼成银锭，银锭进 `materials/silver`；主世界 0–32 层，每区块 3 次，规模 7，只替换石头，铁镐开采（[additives/08 §C](../additives/08-raw-materials.md)）
- [x] 其余十一种金属矿石、后备油页岩与焦炭（2026-12-17 用户定，[11 问题 4、14](../additives/11-roadmap.md)）：镍、钴、锡、铝、锌、钒、铑、钼、铋、铂、钨各有矿石、粗金属与锭，照银矿石（镍、锡未装热力时生成，其余九种总是生成）；油页岩未装热力时生成，土窑干馏成原油；煤干馏副产焦炭，焦炭是熔炉燃料

## 节点差异

| 项 | 1.20.1-forge | 1.21.1-neoforge | 26.1.2-neoforge |
| --- | --- | --- | --- |
| 群系修改 | Forge biome modifier | NeoForge biome modifier | 同 1.21.1 |
| 后备来源 | 运行时按是否装有热力（Thermal Foundation）、农夫乐事启用；开发环境两者都有，默认全部关闭（钴、铝、锌、钒、铑、钼、铋、铂、钨矿石不是后备，照常生成） | 开发环境无热力：硫矿石、磷灰石矿石、银矿石、镍矿石、锡矿石、油页岩启用 | 开发环境两者都无：全部启用 |
| 燃料（焦炭） | Forge 的燃烧时间事件 `FurnaceFuelBurnTimeEvent` | 数据映射 `neoforge:furnace_fuels`（数据生成） | 同 1.21.1 |
| 方块类 | `BushBlock`、`AbstractTreeGrower`、`LeavesBlock` | `BushBlock`（需 `codec()`）、`TreeGrower`、`LeavesBlock` | `VegetationBlock`、`TreeGrower`、`TintedParticleLeavesBlock` |
| 木制方块构造参数 | 属性在前、`BlockSetType` 在后 | `BlockSetType` 在前 | 同 1.21.1 |
| 去皮 | `ToolAction` | `ItemAbility` | 同 1.21.1 |
| 树的泥土 | `dirt_provider` + `force_dirt` | 同 1.20.1 | `below_trunk_provider` |
| 镂空渲染 | 模型 `render_type` | 同 1.20.1 | 按贴图透明度自动 |

## 验收

- [x] 三个节点 `compileJava` 通过，platform 以外的自检无结果（[CONVENTIONS §7](../../CONVENTIONS.md)）
- [x] 新建世界中每种矿石、作物在设计的群系中出现

## 实现记录

- 方块（`world.ModWorldBlocks`）：矿石 6 种（石膏、明矾石、菱镁矿、岩盐、后备磷灰石、后备硫；硫矿石掉落硫并给经验）、地表矿 2 种（天然碱矿、钠硝石矿）、硝土；作物 5 种（甜菊、薄荷、迷迭香、蓼蓝、后备稻谷），各有农田作物方块与野生植株，收获物本身可种；栀子丛（同甜浆果丛，右键采栀子果，不扎人）；香荚兰（同可可果，长在丛林原木侧面）；石花菜、麒麟菜（同海草，骨粉使其向附近水中蔓延）；橡胶木套组 15 个方块。物品放进“矿物与原料”标签页
- 树皮（后备）与松脂流体走物料主表（08 §C，原料；松脂的 K0 含量由 I28 加上）；树皮在用斧给原木去皮时掉落（后备启用时）
- 后备开关（`world.Fallbacks`）：硫、磷灰石看 `thermal_foundation`，稻谷、树皮看 `farmersdelight`，运行时判断；配置文件 `config/foodindustrial-common.toml` 的 `[fallbacks] force_<名>` 可强制启用。世界生成用自注册的放置过滤器 `foodindustrial:enabled` 判断开关
- 资源：方块状态、方块与物品模型、占位贴图由 `tools/world/world_assets.py` 生成到 `src/main/resources`（三个节点通用；橡胶木文件取自原版橡木，三个节点的原版文件已核对一致）；26.1.2 的物品定义、战利品表、原版方块与物品标签、木材配方、世界生成与群系修改器由数据生成按节点输出
- 原版差异进 platform：`platform.world`（作物、野生植株、果丛、海草类、可去皮原木、树苗、树叶、木制方块构造）、`PlatformConfig`、`PlatformWorldgen`（开关过滤器、开发用放置与统计）、`PlatformEvents.onAxeStrip`、`PlatformRegistry.placingItem` / `doubleHighBlockItem`、`PlatformBlocks.copy` / `experienceDropping`、`PlatformDatagen` 的 JSON 写法（整数区间、树下方块、配方原料与产物、精准采集与剪刀判定、镂空渲染）；Mixin `FireBlockAccessor` 设置木头的可燃性
- 运行验证（三个节点服务端，固定种子 20261104 新建世界，`/fidev scan` 统计周围区块）：沙漠有石膏、天然碱、钠硝石；尖峭山峰有明矾石；全世界有岩盐、菱镁矿；平原有野生甜菊、薄荷；草甸有野生迷迭香；沼泽有野生蓼蓝；丛林有橡胶树、香荚兰、栀子丛；暖水海洋有石花菜、麒麟菜。后备：1.20.1 默认全部关闭、改配置后启用；1.21.1 只有硫与磷灰石；26.1.2 全部启用（沼泽出现野生稻谷）
- 未实测：用斧去皮掉落树皮（需要玩家操作）
- 2026-11-10（I12，用户确认）：新增姜黄根茎、辣椒两种作物与野生植株（丛林、热带草原；热带草原、平原），做法同上，贴图由 `tools/world/world_assets.py` 生成
- 2026-11-12（用户确认待审时补）：岩盐调低为每区块 2 次、规模 16（原 3 次、24，实测每区块约 100 块；调后 1.20.1 新世界种子 20261104 两处各 81 个区块实测每区块约 26–30 块，同处菱镁矿约 18–19 块）；原版堆肥桶可收本模组作物与植物（`PlatformCompost`：1.20.1 在通用初始化时写进堆肥桶的表，1.21 起由数据生成写 NeoForge 的数据映射 `neoforge:compostables`），概率照原版同类：七种作物的收获物 0.65（同小麦、胡萝卜）、香荚兰豆 0.65（同可可豆）、栀子果 0.3（同甜浆果）、石花菜与麒麟菜 0.3（同海草、海带）、橡胶树树苗与树叶 0.3（同其他树苗、树叶）。1.20.1 服务端实测：漏斗往堆肥桶送薄荷，堆肥桶层数上升

- 2026-12-16 晚（用户定，I20 待审第 3 条的答复）：后备银矿石。方块 `silver_ore`（银矿石，属性照原版金矿石）、物品 `raw_silver`（粗银）、`silver_ingot`（银锭），在 `world.ModWorldBlocks`，排在铬铁矿石之后，物品放进“矿物与原料”页、接在银矿石后面。后备开关 `Fallbacks.SILVER`（看 `thermal_foundation`，配置 `[fallbacks] force_silver`，世界生成开关 `fallback/silver`）。世界生成同硫矿石的写法（`ModWorldgen.ore`）：主世界、`#minecraft:stone_ore_replaceables`、规模 7、每区块 3 次、Y 0–32，带 `foodindustrial:enabled` 过滤器，群系修改器按加载器分别生成。掉落照原版金矿石的战利品表（精准采集保留矿石，否则粗银 ×1、时运按矿石公式、爆炸损耗）；进 `minecraft:mineable/pickaxe` 与 `minecraft:needs_iron_tool`。熔炼四条（粗银、银矿石 × 熔炉、高炉 → 银锭，经验与时间同原版金锭）：原版烧炼配方的写法进 `core.datagen.Crafting.cooking`，产物格式按节点在 `PlatformDatagen.cookingResult`。通用标签每个节点 `forge:`、`c:` 都写：`ores/silver`（方块与物品）、`raw_materials/silver`、`ingots/silver`；银锭写进 08 的 I07 标签表，随 §B 的 `materials/silver` 导入合并（`tag_imports.json`）。JEI 信息页同硫矿石。成品档次报表把银锭算作本模组的来源（`FoodTierSources`，同硫）。贴图脚本画：`tools/art/draw/ores.py`（方块，随 `fi.py art machine-faces`）、`tools/art/item_art.py`（两种物品），方块状态与模型由 `tools/models/world_assets.py` 写。开发命令 `/fidev scan` 另报出每种方块的最低、最高 Y（`PlatformWorldgen.countBlocks` 多一个参数），用来核对生成高度
- 2026-12-16 晚，运行验证（三个节点服务端，固定种子 20261104 新建世界，`/fidev scan` 统计 (0, 0) 与 (1000, 1000) 两处各 9×9 = 81 个区块）：1.21.1 银矿石 767 与 872 块（每区块约 9.5、10.8 块），26.1.2 为 777 与 872 块（约 9.6、10.8 块），`/fidev fallbacks` 两节点都是 `silver enabled=true`；1.20.1 装着热力，默认配置下两处都没有银矿石（硫、磷灰石矿石也没有，`silver enabled=false`），设 `force_silver = true` 后另建的新世界为 700 与 829 块（约 8.6、10.2 块）。高度：矿脉的放置点在 Y 0–32，矿块因矿脉向四周伸展落在 Y −3 到 32（同处硫矿石为 −3 到 31，原版矿脉也如此）。1.20.1 的 `foodindustrial:materials/silver` 载入后含本模组银锭与热力银锭，`forge:ores/silver` 含本模组银矿石与热力的两种银矿石。三个节点的服务端与 GameTest 日志里没有本模组的配方、战利品表、标签与世界生成错误

- 2026-12-17（用户定，来源审计的答复，[审定页 3.6](../review-2026-12.md)）：其余十一种金属矿石、后备油页岩、煤干馏出焦炭。银矿石的代码改成一张表 `content.world.OreMetal`（ID、中英文名、生成高度、次数、规模，与生成条件：`Fallbacks` 的一项，或 `null` 表示总是生成），`ModWorldBlocks` 按表的次序在银矿石原来的位置注册每种的矿石、粗金属、锭（银仍是第一行，ID、数据与注册位置不变），`ModWorldData` 的战利品、标签、熔炼与 `ModWorldgen`、`WorldInfo` 都按表循环。镍、锡、油页岩是 `Fallbacks` 的新项（`force_nickel`、`force_tin`、`force_oil_shale`，开关 `fallback/<ID>`）；钴、铝、锌、钒、铑、钼、铋、铂、钨的生成条件是 `null`，总是生成（用户定）。生成参数见 08 世界生成表（实现方拟定，待审）。油页岩：方块 `oil_shale`，属性照煤矿石，石镐（`minecraft:needs_stone_tool`），掉落自身，进 `materials/oil_shale`；配方 `chemical/oil_shale_dry_distillation`（土窑干馏：油页岩 ×4 → 原油 1,000 mB，T1，400 tick，原油不带纯度）。焦炭：物品 `coke`（注册在 `ModWorldBlocks`，同粗银），煤干馏 `chemical/coal_coking` 多出焦炭 ×3（土窑物品输出 3 格，`slot_fit.md` O 1/3），进 `materials/coke` 并导出到 `coal_coke`、`gems/coke`；燃料 3,200 tick 由 `PlatformFuel.register` 登记（1.20.1 燃烧时间事件，1.21 起数据生成写 `neoforge:furnace_fuels`，生成器 `furnace fuels` 登记在 `content.Content`）。锭写进 08 的 I07 标签表，并进各自的 `materials/<名>`（`materials/aluminum` 新建，另导入 `ingots/aluminum`）。成品档次报表把十二种锭算作来源（`FoodTierSources`），马口铁罐、铝罐两步的标签按配方原料展开（`FoodGraph`）。贴图：`ores.py`（十一种矿石与油页岩）、`item_art.py`（22 种粗金属与锭、焦炭），色阶在 `palette.py` 的 `METAL_RAMPS`；方块状态与模型由 `world_assets.py` 写
- 2026-12-17，运行验证（同银矿石那一轮：固定种子 20261104 新建世界，`/fidev scan` 统计 (0, 0) 与 (1000, 1000) 两处各 81 个区块，块数写作“(0, 0) 处 / (1000, 1000) 处”）。1.20.1 装着热力、默认配置：`/fidev fallbacks` 中银、镍、锡、油页岩都是 `enabled=false`，两处都没有这四种；九种总是生成的照常生成：钴 595 / 686、铝 1,486 / 1,072、锌 1,182 / 1,207、钒 382 / 440、铑 79 / 108、钼 401 / 481、铋 450 / 487、铂 122 / 143、钨 356 / 475。1.20.1 设 `force_silver`、`force_nickel`、`force_tin`、`force_oil_shale` 为 `true` 后另建世界：银 749 / 809、镍 1,263 / 1,330、锡 1,676 / 1,354、油页岩 1,834 / 1,649，其余同上下几块。1.21.1（无热力，全部启用）：银 734 / 885、镍 1,239 / 1,411、钴 603 / 693、锡 1,706 / 1,384、铝 1,486 / 994、锌 1,302 / 1,108、钒 374 / 437、铑 84 / 97、钼 435 / 443、铋 434 / 483、铂 91 / 143、钨 396 / 429、油页岩 1,935 / 1,689；26.1.2 与 1.21.1 相差不到 1%（(1000, 1000) 一处完全相同）。高度都在拟定范围内，矿脉向四周伸出至多 3 格（例：钴 Y −3 到 32、锡 13 到 63、铝 29 到 78、铑 −2 到 16、钨 −2 到 24、油页岩 −2 到 64）。载入后的标签：1.20.1 `materials/nickel` 含本模组镍锭与热力的镍锭、镍粉，`materials/coke` 含本模组焦炭与热力焦炭；1.21.1 `materials/aluminum` 含本模组铝锭；26.1.2 `materials/coke` 含本模组焦炭。三个节点的服务端与 GameTest（1.20.1、1.21.1 各 24 项，26.1.2 25 项，全部通过）日志里没有本模组的配方、战利品表、标签与世界生成错误；只有配置文件加了三个新键时的“Correcting”与 1.20.1 旧测试世界方块编号移位的提示

- 2026-12-17 晚（用户定，来源审计收尾）：钯矿石。`OreMetal` 加一行 `PALLADIUM`（排在钨之后，所以注册顺序只在末尾追加），生成条件 `null`（总是生成，同钴等九种），0–16 层、每区块 1 次、规模 5（同铂）；矿石、粗钯、钯锭与十二种金属完全同构（战利品、标签、熔炼、JEI 信息页、创造栏都由表循环写出），钯锭写进 08 的 I07 标签表并进 `materials/palladium`（§B 的导入行照旧保留他模组的 `ingots/palladium`、`dusts/palladium`）。贴图：`palette.py` 的 `METAL_RAMPS` 加 `palladium`（冷灰），`ores.py` 的 `LAYOUT` 加一行（种子 1228、斑点平移 (8, 4)）
- 2026-12-17 晚，运行验证（同前两轮：固定种子 20261104 新建世界，`/fidev scan` 统计 (0, 0) 与 (1000, 1000) 两处各 9×9 = 81 个区块，写作“(0, 0) 处 / (1000, 1000) 处”）：钯矿石 1.20.1 为 125 / 159 块（装着热力也照常生成，每区块约 1.5、2.0 块），1.21.1 与 26.1.2 都是 121 / 144 块；高度 Y −2 到 16（矿脉向四周伸出至多 3 格，同铂的 −1 到 15）。三个节点载入后 `foodindustrial:materials/palladium` 都含本模组钯锭（开发环境没有提供钯的模组）。服务端与 GameTest（1.20.1、1.21.1 各 24 项，26.1.2 25 项，全部通过）的日志里没有本模组的配方、战利品表、标签与世界生成错误；只有开发依赖潘马斯作物的 `minecraft:rabbit_food` 标签解析错误（已知，不是本模组的）

## 待审

> 2026-12-19 用户已确认[审定记录](../review-2026-12.md)第 3.5、3.7、3.9 节中本计划的事项按现状定稿。下列原文保留备查。

- 钯矿石（2026-12-17 晚）：生成参数（0–16、每区块 1 次、规模 5）、排在表末尾、色阶等读法在[待审汇总 3.9](../review-2026-12.md) 第 7、8 条，名称在 5.11，信息页在 4.8；“总是生成”是用户定的。贴图进游戏看（测试清单 Q 节）
- 十一种金属矿石、油页岩与焦炭（2026-12-17）：生成参数、熔炼、方块属性与掉落、标签、干馏与焦炭的份数、焦炭的燃料值、贴图等读法在[待审汇总 3.7](../review-2026-12.md#37-金属矿石油页岩与焦炭的实装i07-待审2026-12-17)，文字与名称在 4.6、5.9；生成条件（哪几种看热力、哪几种总是生成）是用户定的，不在待审里；贴图进游戏看（测试清单 Q 节）
- 后备银矿石（2026-12-16 晚）：熔炼的经验与时间取原版金锭，方块属性、战利品表照原版金矿石，标签与贴图等读法汇总在[待审汇总 3.5](../review-2026-12.md#35-后备银矿石的实装i07-待审)，名称与文字在 4.5、5.8；贴图进游戏看（测试清单 Q 节）
- 已确认（2026-11-12，用户）：08 §C“世界生成”表的数值，其中岩盐按要求调低（见实现记录）；英文名；野生植株掉落 1–2 个收获物、去皮一次掉 1 个树皮；木材套组配方的原料用标签；橡胶木告示牌与船先不做；堆肥概率由实现方定（见实现记录）

## 待定

- 无。已定（2026-11-04）：同名作物照常注册本模组版本，`materials/<名>` 标签合并双方；生成数值与后备来源形式由实现方参照原版拟定，写回 [additives/08](../additives/08-raw-materials.md) 待审。另定（2026-11-04）：作物收获物本身可种；栀子按甜浆果丛、香荚兰按可可果；橡胶木做完整木材套组，告示牌与船列入后续；后备只做硫、磷灰石、稻谷、树皮，不做金属（2026-12-16 用户改定：银另做后备银矿石，镍、锡、铅不变；2026-12-17 再定：镍、锡同银做后备，钴、铝、锌、钒、铑、钼、铋、铂、钨的矿石总是生成，另加后备油页岩与焦炭，铅不变；见实现记录）；后备在各节点注册、缺对应模组时启用，配置可强制启用；方块 ID 与名称按 08 §C 的表。松脂：先按回答登记为原料、不带纯度；之后的纯度模型 v2（07 #137）改为 K0、按松香计含量，由 I28 落实
