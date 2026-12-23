# I56 遗留设定的实装

| 项 | 内容 |
| --- | --- |
| 状态 | 进行中 |
| 状态说明 | 2026-12-16 用户委托 Claude 定下八项遗留设定（[additives/11 问题 80–87](../additives/11-roadmap.md)），同日用户全部批准（[review-2026-12 第七节](../review-2026-12.md)）。同日云端分三轮做完：第一轮氯化改到流化床、深冷分离空气、番茄红素的发酵路线、内酯的酶法路线、mixin 插件，第二轮排放有毒气体的后果、喝的动画，第三轮全量验证（关口 11/11、五次 GameTest 全过、mixin 插件的启动核对、I27 性能复测，见“验收”）。同日晚随第 92 批同步，2026-12-17 已并入 `master`（`79f006bb`）。2026-12-19 [审定页](../review-2026-12.md) 3.3、4.4、5.7 已确认，剩游戏内项（[测试清单](../test-checklist-2026-12.md) P 节） |
| 阶段 | E 内容 |
| 依赖 | I11、I15、I16、I19、I20、I53、I54 |
| 原文档 | [machines/03 §1、§3、§4.1](../machines/03-io-layout.md)、[foods/08 §1](../foods/08-recipe-format-and-intermediates.md)、[additives/04](../additives/04-production-routes.md)、[additives/05](../additives/05-processes.md)、[additives/09](../additives/09-chemical-formulas.md)、[additives/13](../additives/13-batch-2.md)、[additives/11 问题 80–87](../additives/11-roadmap.md)、[text-standard §3.1](../text-standard.md) |
| 节点 | 1.20.1-forge、1.21.1-neoforge、26.1.2-neoforge |
| 代码位置 | `core.machine.component`（排放）、`core.machine.component.ToxicGas`、`core.machine.entity.ToxicVenting`、`platform.machine.PlatformHazards`、`core.datagen.DamageTypes`、`content.machine.chemical.ChemicalMachines`（M22、M27）、`content.machine.chemical.AirSeparationRecipe`、`core.machine.definition.SavedModes`、`platform.mixin.MixinPlugin`、`content.machine.mechanical.MechanicalMachines`（M20）、`content.recipes.additive`、`content.recipes.chemical`、`content.food.FoodLine`、`platform.item.PlatformItems`、`platform.PlatformConfig`、`tools/export` |

## 目标

各计划“待定”里挂到最后的八个设计问题定下后，把要动代码的六项做完：排放有毒气体有后果，饮料与酒用喝的动画，氯化改到流化床，精馏塔深冷分离空气，番茄红素的发酵路线，内酯的酶法路线；另加没装农夫乐事时的 mixin 插件。问题 85（维生素 A 乙酸酯的合成路线）定为不做，没有任务。

## 范围

- 做：下面七组任务；数据生成、语言文件、JEI 与手册里随之要改的地方
- 不做：碱熔的三条配方（照问题 42、44 不动）；防毒面具之类的防护装备；液体的泄漏；可燃气体的燃爆；试玩后的数值调整

## 任务

### 排放有毒气体的后果（问题 80，[machines/03 §4.1](../machines/03-io-layout.md)）

- [x] 流体标签 `foodindustrial:highly_toxic_gases`（8 种）与 `foodindustrial:toxic_gases`（9 种）由数据生成写出，名单照 §4.1 的表
- [x] 结算：排放的方块最近 20 tick 内排过这两档气体时，每 20 tick 对范围内的生物结算一次；半径、效果、见天减 2 格、创造与旁观除外照 §4.1；免疫用实体类型标签 `foodindustrial:gas_immune`
- [x] 伤害类型 `foodindustrial:toxic_gas`（不计护甲）与死亡信息，文字按 [text-standard](../text-standard.md)
- [x] 显示：储罐与 JEI 流体提示里的“剧毒”“有毒”（[text-standard §3.1](../text-standard.md)）；排放开关变红与悬停行“排放会伤及周围生物”；Jade 一行；手册机器章加一段
- [x] 配置 `[hazards] toxic_gas_venting`，默认 `true`，多人以服务端为准
- [x] GameTest：排氯气的机器旁的生物掉血；排放处见天时范围缩小；关掉配置后没有后果；排二氧化碳没有后果

### 喝的动画（问题 81，[foods/08 §1](../foods/08-recipe-format-and-intermediates.md) 第 8 条）

- [x] `tools/export` 按食品大类与容器给成品标出“喝”，数据生成核对数目：饮料 32、酒 17，共 49
- [x] `content.food.FoodLine` 注册时据此设使用动画与音效；节点差异收在 platform
- [x] `PlatformItems.consumeKind` 对这 49 种返回 `DRINK`，营养命令与代谢结算照旧
- [ ] 游戏内：喝一瓶啤酒是喝的动作与声音，喝完还回玻璃瓶；速溶咖啡（纸袋）仍是吃（并入测试清单 P-7；GameTest 只查了使用方式）

### 氯化改到流化床（问题 82）

- [x] 三氯化铝的配方由 R11（M23）改为 R13 流化床模式（M27，高温），原料与数量照现有配方：氧化铝 ×1 + 煤 ×3 + 氯气 3,000 mB → 三氯化铝 ×2 + 一氧化碳 3,000 mB
- [x] M27 的物品输入槽 1 → 2（[machines/03 §3](../machines/03-io-layout.md)），界面重排
- [x] 回转窑去掉没有配方用到的 `chlorination` 模式；核对旧存档里停在这个模式的回转窑回到默认模式
- [x] 回归：用三氯化铝作催化剂的配方（135、570、572、578 等）与 198 B 不受影响

### 深冷分离空气（问题 83）

- [x] M22 精馏塔加进气能力，结构里塔壁的位置接受进气口（做法同 M19、M20、M27）
- [x] 配方：R10 深冷分离模式，条件空气，没有物料输入 → 氮气 780 mB + 氧气 210 mB；框架不收没有输入的配方时，照 W03 取水的做法处理
- [x] JEI 显示条件“空气”；塔板少于 2 层时照常提示“塔板层数”
- [x] 手册与 JEI 信息页里氮气、氧气的来源各补一条

### 番茄红素的发酵路线（问题 84，[additives/13](../additives/13-batch-2.md) 第 59 项 B）

- [x] 物料 `imidazole`（[additives/09](../additives/09-chemical-formulas.md) 已补登）：导出、贴图、语言
- [x] 配方（M14，R11）：乙二醛 1,000 mB + 甲醛 1,000 mB + 氨 2,000 mB → 咪唑 ×1，生成的水不写
- [x] 配方（M29，R16，无菌通气，三孢布拉霉正负两株作催化剂）：葡萄糖 ×2 + 咪唑 ×1 + 水 2,000 mB → 番茄红素 ×1，来源纯度同 20 B
- [x] 唯一性检查通过：与 20 B 的输入集合不同

### 内酯的酶法路线（问题 86，[additives/04](../additives/04-production-routes.md) 第 13 号 A）

- [x] 配方（M14，R11，条件空气）：葡萄糖 ×2 + 水 1,000 mB，催化剂葡萄糖氧化酶（计次同其他酶）→ 葡萄糖酸 2,000 mB；纯度规则照加压氧化那一条
- [x] 覆盖报表里 98 号葡萄糖氧化酶有下游

### mixin 插件（问题 87）

- [x] Mixin 配置插件：农夫乐事没加载时不应用派、炉灶、手持煎锅三个 mixin
- [x] 三个节点各启动一次，26.1.2 的日志里不再有这三行 WARN，1.20.1、1.21.1 装着农夫乐事时三个 mixin 照常生效（2026-12-16 第三轮，`runGameTestServer` 的日志：26.1.2 的控制台与 `debug.log` 里没有一行 “Error loading class”，也没有提到农夫乐事；1.20.1、1.21.1 各有三行 “Mixing FarmersDelightPieMixin / FarmersDelightSkilletMixin / FarmersDelightStoveMixin … into vectorwing.farmersdelight…”，加 `-PfiWith=create` 的两次同样）

## 节点差异

| 项 | 1.20.1-forge | 1.21.1-neoforge | 26.1.2-neoforge |
| --- | --- | --- | --- |
| 喝的动画 | 覆写物品的使用动画与吃完的音效 | 同左 | 可食用组件换成原版的“喝”（动画、音效） |
| 伤害类型 | 数据包里的伤害类型 | 同左 | 同左 |
| 亡灵的判定 | 生物类型（代码判定，标签里没有亡灵） | 实体类型标签（`gas_immune` 引用 `#minecraft:undead`） | 同 1.21.1 |
| 反胃 | `MobEffects.CONFUSION` | 同左 | `MobEffects.NAUSEA` |
| 伤害 | `hurt` | 同左 | `hurtServer` |
| 农夫乐事 | 有 | 有 | 没有，mixin 由插件跳过 |

API 名称在实装时按目标版本的反编译源码核对（[CONVENTIONS §4](../../CONVENTIONS.md)）。

## 验收

- [x] 三个节点 `compileJava` 通过，架构测试无结果（[CONVENTIONS §7](../../CONVENTIONS.md)）：2026-12-16 第三轮 `tools/restructure/gate.sh` 11/11（三节点编译、数据生成后 `versions/` 无变化、单元测试每个节点 31 个测试类 169 项全过，含架构测试）
- [x] 数据生成检查全部通过：唯一性无冲突，每条配方至少一台设备放得下（三个节点的 `runData`；`slot_fit.md` 6,923 条配方，无设备可执行 0 条）；`fi.py check` 无改动，`code_locations.py --check`、`plan.py check`（57 份计划）通过
- [ ] 七组任务里的 GameTest 与游戏内项通过，手动项并入[游戏内测试清单](../test-checklist-2026-12.md)：GameTest 全过（第三轮：1.20.1 24 项、加机械动力 29 项，1.21.1 24 项、加机械动力 29 项，26.1.2 25 项，其中 I56 的 6 项）；手动项已并入测试清单 P 节（15 行），游戏内未做
- [x] 前五批添加剂与七批成品的回归测试通过，性能基准不低于 [I27](I27-performance.md) 的门槛：配方 JSON 只有三氯化铝一条按计划改了（第一轮核对），数据生成后无差异；I27 复测（[2026-12-16 晚](I27-performance.md#复测2026-12-16-晚i56-之后)）本模组机器 0.06–0.12 ms/tick，低于 1 ms/tick；JFR 里没排有毒气体的机器每批不分配、不扫实体

## 实现记录

2026-12-16 云端（分支 `work/i56`）做完氯化、深冷分离、番茄红素、内酯与 mixin 插件五组；排放有毒气体的后果、喝的动画留到下一轮。

- 氯化改到流化床（问题 82）：`content.recipes.additive.Sweeteners` 的三氯化铝由 R11 改为 R13 `fluidized_bed`、高温，原料、数量与配方 ID（`additive/sweetener/aluminium_chloride`）不变。`ChemicalMachines.GAS_PHASE_REACTOR` 的布局为 I 2、O 1、FI 3、FO 3、C 1、U 3；界面由 `GuiLayout` 自动排布，`GuiLayoutTest` 换成新布局，`slot_fit.md` 中该配方放进 M27（I 2/2）。回转窑的 `chlorination` 模式与条件词去掉。机器模式按序号存档，`MachineDefinition.Builder.retiredMode` 让去掉的模式保留原序号（`core.machine.definition.SavedModes`）：停在氯化的旧回转窑读回煅烧，排在后面的还原仍读回还原，单元测试 `SavedModesTest` 3 项。回归：三个节点的配方 JSON 只有这一条变了，用三氯化铝作催化剂的配方与 198 B 的四氯化钛不变
- 深冷分离空气（问题 83）：M22 加进气能力，塔壁位置接受进气口（`ChemicalMachines.DISTILLATION_COLUMN`）。加工配方必须有输入（`ProcessRecipe.structureProblems`，配方按输入建索引），所以照 W03 取水另设配方种类 `foodindustrial:air_separation`（`content.machine.chemical.AirSeparationRecipe`，数据由 `ChemicalData` 写成 `chemical/air_separation`）：深冷分离模式、空气、T3，每批氮气 780 mB + 氧气 210 mB，来源纯度，用时取精馏的基础用时 200 tick。精馏塔在深冷分离模式且输入储罐为空时自己运行它（框架新增钩子 `ProcessingMachineBlockEntity.batchWithoutRecipe`，`DistillationColumnBlockEntity` 实现）：红石、缺空气、塔板层数照常显示在状态行，能耗与速度同配方处理器，进度存档，“排出溢出”照常；储罐里有料液时照常做该模式的配方（二氧化碳精馏、裂解气分离）。JEI 把它显示在 R10 精馏页，条件为“空气”“深冷分离”；氮气、氧气各有一页流体信息页（新增 `RecipeInfo.fluidPage`，JEI 的 `addIngredientInfo` 三个版本签名相同）；手册化工章加“空气分离”一条
- 番茄红素的发酵路线（问题 84）：`imidazole` 由 `tools/fi.py export`、`art items` 生成（数据表、贴图），Shift 文字写在 `material_descriptions.json`；`Colorants` 加咪唑（M14 写法 `m14()`，放得下的设备为 M14、M23）与 59 B `lycopene_aseptic`（M29，无菌通气，三孢布拉霉正负两株，来源纯度 50 同 20 B）；数据生成的唯一性检查通过
- 内酯的酶法路线（问题 86）：`Stabilizers` 加 `gluconic_acid_enzymatic`：葡萄糖 ×2 + 水 1,000 mB，葡萄糖氧化酶 16 次，条件空气 → 葡萄糖酸 2,000 mB，纯度取类型默认（同加压氧化那一条）。放得下的设备为 M14 与 M29（酶解模式有进气口）。覆盖报表 `coverage_report.md` 原来只列成品、添加剂与香料，加一节“酶制剂”（物料表里标签为 `enzymes/` 的 75 种）：98 号有下游；另有 38 种酶没有下游，列在报表里，只供参考
- mixin 插件（问题 87）：`platform.mixin.MixinPlugin`（`foodindustrial.mixins.json` 的 `plugin`）按加载器的早期模组表 `LoadingModList` 判断农夫乐事是否加载；Mixin 在读 `@Pseudo` 目标之前问插件（sponge-mixin 0.17.3 的 `MixinInfo.readDeclaredTargets`）。核对：26.1.2 跑一次 `runGameTestServer`，日志里没有 “Error loading class”（19 项测试全过）；1.20.1、1.21.1 的数据生成日志里三个 mixin 都有 “Mixing … into vectorwing.farmersdelight…”
- 检查：`tools/restructure/gate.sh` 11/11（单元测试每个节点 169 项），`fi.py check` 无改动，`code_locations.py --check`、`plan.py check` 通过

节点差异：插件只在 import 上分 Forge 与 NeoForge（`net.minecraftforge.fml.loading.LoadingModList` / `net.neoforged.fml.loading.LoadingModList`），其余三个节点相同。

2026-12-16 第二轮（同一分支）做完排放有毒气体的后果与喝的动画两组。

- 排放有毒气体的后果（问题 80）：`core.machine.component.ToxicGas` 管两档（按流体标签）、半径、名称后的毒性字样、免疫的实体类型标签 `foodindustrial:gas_immune`、伤害类型 `foodindustrial:toxic_gas` 与配置 `[hazards] toxic_gas_venting`（`PlatformConfig.commonBoolean`，通用配置只由服务端结算，界面上的红色开关与悬停行随服务端的值，见下）。名单在内容层：`content.material.data.TagData` 写两个流体标签（剧毒 8 种、有毒 9 种，甲硫醇即物料 `methyl_mercaptan`；每项须是物料表里的气体，否则数据生成失败），标签名写进 [tag-names](../tag-names.md) 第 2 节；伤害类型与免疫标签由 `core.machine.data.MachineData` 写。原版 `minecraft:bypasses_armor` 标签原由代谢的 `MetabolismData` 一处写出，现改为 `core.datagen.DamageTypes` 收集各处写的伤害类型、由框架目录在全部生成器之后写一次（酒精、亚硝酸盐中毒与有毒气体三项）
- 结算：`MachineScheduler.vent` 每排一次气体告诉 `core.machine.entity.ToxicVenting`（配置关着时不记）；最近 20 tick 内排过某档时，批次末尾结算，第一次排即结算，之后每 20 tick 一次。中心是 `MachineBlockEntity.ventPos()`：单方块为机器本身，多方块为第一个设成输出的流体仓（`MultiblockControllerBlockEntity`），排放的烟也改从这里冒；见天用环境能力“露天”的同一判定（上方一格看得见天空，`ToxicGas.openSky`）。对象是玩家（创造、旁观除外）与 `Mob`，活着且不在免疫标签里；距离取生物碰撞箱到方块中心的最近距离（紧挨机器的生物约 0.55 格）。剧毒：`PlatformHazards.hurt` 2 点（不计护甲）与反胃 200 tick；有毒：中毒 I 级 100 tick。没排有毒气体的机器每批只多一次 `long` 比较，排放时多一次标签查询，不分配、不扫实体
- 显示：`ToxicGas.name` 在气体名后加红色“剧毒”“有毒”，用于机器与仓口界面的储罐提示、储罐方块与气瓶的物品提示；JEI 配方页的流体格经 `JeiSupport.appendToName` 接在名称行后（1.20.1 的提示构建器只能列出、移除文字行，取出改名再放回；1.21.1 起改它的行表；别的查看器的桥接不让改时另起一行）。`MachineView` 的储罐组带服务端的配置值，储罐里是这两档气体且开关不在“关闭”时开关盖一层红色（`Widgets.ventButton`），悬停加“排放会伤及周围生物”；Jade 在 `MachineBlockEntity.ventingToxicGas()` 为真时显示同一行；手册化工阶段一章加“有毒气体的排放”一条
- GameTest（`dev.gametest.HazardTests`，三个节点）：排氯气时紧挨搅拌反应罐的猪掉血；排二氧化碳 60 tick 内两头猪都不掉血、气体照常排掉；屋顶下 4 格外的猪受伤、露天时不受伤（紧挨的那头两种情况都受伤）；配置关掉时排氯气不伤猪。测试服务端把测试场地放在地下的洞里（1.20.1 实测上方是 30 多格岩层，天空光为 0），所以见天的两项与关配置的一项在一个动作里换掉见天判定与配置开关、跑一批、立刻换回（`ToxicGas.swapSkyCheck`、`swapSwitch`），别的测试看不到；另有 `i56/drink_animation` 核对啤酒是喝、速溶咖啡是吃
- 喝的动画（问题 81）：`tools/export/foods.py` 给第 14、15 类里装在玻璃瓶、铝罐、PET 瓶、纸杯、玻璃罐里的成品写 `"drink": true`（49 种）；`FoodData` 在数据生成时核对饮料 32、酒 17，且每种都有食物数值。`FinishedFoods` 读这个标记，注册时交给 `FoodLine.FoodItem`，它经 `PlatformItem(Properties, boolean drunk)` 设动画与音效：1.20.1、1.21.1 覆写 `getUseAnimation`（吃 → 喝）与 `getEatingSound`（喝完的声音同原版蜂蜜瓶，用喝的声音）；26.1 把可食用组件换成原版 `Consumables.DEFAULT_DRINK`（1.6 秒、喝的动画与声音，与默认的吃同样 1.6 秒）。`PlatformItems.consumeKind` 按使用动画判定，不用改，对这 49 种返回 `DRINK`；营养命令、代谢结算、用时与返还容器不变
- 检查：三个节点 `runGameTestServer` 全过（1.20.1、1.21.1 各 24 项，26.1 25 项，含 I56 的 6 项）；`tools/restructure/gate.sh` 11/11（单元测试每个节点 169 项），`fi.py check` 无改动，`code_locations.py --check`、`plan.py check` 通过

节点差异：伤害（`hurt` / 26.1 `hurtServer`）、反胃（`CONFUSION` / 26.1 `NAUSEA`）、亡灵（1.20.1 按生物类型；1.21 起免疫标签引用原版 `#minecraft:undead`，可选项，1.20.1 跳过）、喝的动画（见上）收在 `platform.machine.PlatformHazards` 与 `platform.item.PlatformItem`；JEI 名称行的写法在 `platform.compat.jei.JeiSupport`。

2026-12-16 第三轮（同一分支）：收尾的全量验证与文档。

- 验证：见“验收”。关口 11/11；五次 GameTest 全过；mixin 插件按日志核对；I27 复测三个节点低于阈值，排放的结算在 JFR 里不分配、不扫实体
- 同轮做的其他项：[I35](I35-metabolism.md) 整条结算路径的分配检查（GameTest 里经登录流程连上的玩家，找到 9 处每次结算的分配并改掉，平台层 `PlatformConfig`、`PlatformPlayerData`、`PlatformAttributes`、`PlatformPlayers` 随之小改，结果不变）；[I20](I20-content-batch-3.md) 设计侧对照（9 处差异列入审定页 2.7，没改配方）；`PlatformGameTests` 的 Javadoc 改正：测试场地在地下（第二轮实测），不是平地
- 文档：测试清单加 P 节、A-4；审定页加 2.7、3.3、4.4、5.7；open-items、计划索引随之更新

## 待审

> 2026-12-19 用户已确认[审定记录](../review-2026-12.md)第 3.3、4.4、5.7 节中本计划的事项按现状定稿。下列原文保留备查。

1. 深冷分离只在输入储罐为空时分离空气，储罐里有料液时做该模式的配方（依据：machines/03 第 3 节 M22 “深冷分离空气时不占储罐”；同一模式下已有二氧化碳精馏与裂解气分离），已写进 machines/03 第 1 节
2. 空气分离是单独的配方种类而非 R10 加工配方，JEI 借 R10 页显示（依据：本计划“框架不收没有输入的配方时，照 W03 取水的做法处理”）；每批用时取精馏的基础用时 200 tick（设定未写用时，同其他不写用时的配方）
3. 内酯酶法与咪唑配方也能在 M29、M23 上做（依据：配方只写设定的条件；M29 酶解模式有空气，M23 有加热，同其他 `m14()` 写法的配方）
4. 覆盖报表新增“酶制剂”一节，列出 38 种没有下游的酶（依据：本计划要求报表里看得到 98 号有下游，原报表没有酶）
5. 结算的距离取生物碰撞箱到排放方块中心的最近距离，对象是玩家与 `Mob`（盔甲架之类不算）（依据：machines/03 §4.1“以排放的方块为中心成球形”“玩家与活的生物”；按脚下位置算时露天的有毒一档 1 格连紧挨机器的生物都够不着）
6. 效果的时长：反胃 200 tick、中毒 100 tick，在范围内每 20 tick 续上（依据：§4.1 只写效果；反胃的画面要几秒才显出来，原版河豚给 300 tick；试玩后可调，同 §4.1 的拟定值）
7. 多方块的排放中心取第一个设成输出的流体仓，没有时取控制器；排放的烟也从这里冒（依据：§4.1“多方块为流体仓”；多方块要成形必有输出流体仓）
8. 配置关掉时开关不变红、悬停行与 Jade 行不显示，毒性字样照旧（依据：§4.1“关掉后排放没有后果，提示里的毒性字样照旧”“多人游戏以服务端为准”：开关的红色与悬停行说的是后果，界面取服务端的值）
9. 毒性字样也加在储罐方块与气瓶的物品提示上（依据：text-standard §3.1“储罐、气瓶与 JEI 中的流体共用同一条描述”，同一处显示流体名的地方）
10. 免疫标签里的傀儡是铁傀儡、雪傀儡与 26.1 的铜傀儡（可选项，旧节点跳过）（依据：§4.1“傀儡不受影响”）
11. 手册的一段放在化工设备一章，作单独一条“有毒气体的排放”（依据：本计划“手册机器章加一段”；化工阶段是气体与尾气处理的一章，同第一轮的“空气分离”）

## 待定

- 设计问题没有待定的：八项设定已于 2026-12-16 由用户批准（[review-2026-12 第七节](../review-2026-12.md)）
- 排放结算的半径、伤害与分档界限是拟定值，试玩后调整
