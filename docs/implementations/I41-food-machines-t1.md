# I41 成品线 T1 设备与现有设备的新增能力

| 项 | 内容 |
| --- | --- |
| 状态 | 进行中 |
| 状态说明 | 七台机器与现有设备的新增能力已做，ID 与合成已确认（2026-11-19）；农夫乐事厨锅、砧板的配方与煎锅、炉灶的 JEI 催化剂 2026-12-15 做完（I54）；漏斗与侧面配置的自动化、添加剂面与传动接口驱动由 GameTest 在三个节点验证（2026-12-16，D9）；他模组管道、AE2 样板（I54）与游戏内查看未做 |
| 阶段 | D 设备 |
| 依赖 | I38、I40、I09、I10 |
| 原文档 | [machines/05 §2.1–§2.3](../machines/05-final-design.md)、[foods/05 §5、§7](../foods/05-equipment.md)、[foods/07 §4–§6](../foods/07-machine-basic-design.md) |
| 节点 | 1.20.1-forge、1.21.1-neoforge、26.1.2-neoforge |
| 代码位置 | `content.machine.kitchen`、`core.machine.definition`、`core.machine.entity`、`core.machine.processing`、`platform.machine`、`compat.external`、`platform.compat.external`、`dev.gametest`（GameTest）、`platform.dev`；2026-12-02 重做后的包名 |

## 目标

成品线的七台 T1 单方块机器可放、可开工、可自动化；工作台、原版设备、H03–H07 与 M03–M30 的新增模式一并落地，让 T0–T1 的成品配方跑得起来。

## 范围

- 做：M38、M41、M42、M46、M48、M50、M52 七台；手摇柄与传动接口；添加剂槽 A 装在 M41；现有设备的新增能力（[machines/05 §2.3](../machines/05-final-design.md)）；界面与侧面配置
- 不做：T2 多方块机组（[I42](I42-food-machines-t2.md)）；海水泵（[I43](I43-seawater-pumps.md)）；配方数据（[I47](I47-food-batch-1.md)–[I53](I53-food-batch-7.md)）；JEI 与手册（[I54](I54-food-integrations.md)）

## 清单

| ID | 机器 | 动力 | 跑的类型与模式 | 原文档 |
| --- | --- | --- | --- | --- |
| M38 | 手摇压面机 | 手摇柄 | R20 全部模式 | [machines/05 §2.2](../machines/05-final-design.md) |
| M41 | 手摇搅拌桶 | 手摇柄 | R19 调配、搅打、搅乳（带添加剂槽 A） | 同上 |
| M42 | 砖烤炉 | 燃料 | R23 烘烤、焙炒 | 同上 |
| M46 | 手摇绞肉机 | 手摇柄 | R26 切割、斩拌、灌肠 | 同上 |
| M48 | 糖果台 | 燃料加热 + 石台冷却 | R27 调温、浇注、包衣 | 同上 |
| M50 | 冰盐冷冻桶 | 手摇柄；每批耗冰或冰加盐 | R28 冷却、速冻、凝冻 | 同上 |
| M52 | 手摇灌装封口机 | 手摇柄 | R29 | 同上 |

## 任务

### 七台新机器

- [x] 按 [I09](I09-machine-framework.md) 的定义格式登记七台：槽位、储罐、朝向、能耗与耗时的档次参数按 [foods/05 §4.2](../foods/05-equipment.md)、IO 布局按 [machines/03](../machines/03-io-layout.md)
- [x] 手摇柄：M38、M41、M46、M50、M52 可放手摇柄与机械动力传动接口，做法同 M01、M02（[machines/05 §2.2](../machines/05-final-design.md)、[I14](I14-machines-t1.md)）
- [x] M41 带添加剂槽 A（8 格），接 [I38](I38-food-recipe-types.md) 的槽位角色与归项
- [x] M42 烧燃料，M48 一半加热一半冷却（放在石质方块上才给冷却能力），M50 每批耗 1 份冰（冷却）或冰 + 盐（冷冻），按 [machines/05 §2.2](../machines/05-final-design.md)
- [x] 界面与侧面配置按 [I10](I10-machine-gui.md) 的现成模板；Jade 显示接 [I32](I32-jade.md)（Jade 的新读数随 [I54](I54-food-integrations.md)）
- [x] 贴图：每台四张（`_front`、`_front_active`、`_side`、`_top`），文件名与参考外观并入 [texture-requirements §机器](../texture-requirements.md)

### 现有设备的新增能力（[machines/05 §2.3](../machines/05-final-design.md)）

- [x] 工作台：R20、R26、R27、R29 的 T0 做法与 R19 配料段；刀与模具不消耗；R26 一次两产物时副产留在合成格
- [x] 营火、熔炉、烟熏炉：R23 的一进一出配方，取结果时带上输入的品质与标签（桥接照 [I13](I13-vanilla-device-bridge.md)）
- [x] 农夫乐事厨锅、砧板、煎锅：厨锅 R22，砧板 R20 切条与 R26 切割，煎锅 R23；带不出物品数据时只注册不带品质的配方（[I25](I25-mod-integrations.md)）：2026-12-15 按农夫乐事源码核对（见实现记录），厨锅、砧板的产物由配方文件写死、不随输入，只注册输入都不能带品质的配方（用户定（2026-12-15））：1.20.1、1.21.1 各 3 条厨锅、8 条砧板；煎锅（放置）跑营火配方时用 `assemble`，桥接配方原本就保留品质，煎锅与 1.21.1 的炉灶列为营火桥接配方的 JEI 催化剂；1.20.1 的炉灶与手持煎锅带不出（待确认）
- [x] H03 锅：R21、R22、R23 干炒、R24、R11 凝固与凝乳；同一输入靠模式区分，模式切换按 [machines/05 §7](../machines/05-final-design.md) 第 1 项已定的做法（不加开关，按配方选）
- [x] H04 陶坛：R25 与 R28 冷却（环境判定）；H07 晾晒架：R28 冷冻（寒冷群系露天，判定同 H12）
- [x] M03 熬煮灶：新增蒸煮、油炸、焙炒、杀菌四个模式，原有配方留在熬煮模式；M04 浸提桶：R12 常压通气；M05 发酵缸：R25 醒发、腌制、陈酿；M08 蒸馏甑：R10 一次蒸馏
- [x] M14 搅拌反应罐：R11 凝固与凝乳的成品配方；M21 调配机：R19 搅打、搅乳、高压均质与添加剂槽 A
- [x] M19 吸收塔：R12 加压碳酸化；M22 精馏塔：R10 精馏；M28 喷雾干燥塔：R07 喷雾干燥；M29 无菌发酵罐：R11 酶解与无菌发酵（成品线的发酵优先 M45）
- [x] 以上改动同步回各自的计划（[I12](I12-t0-manual-devices.md)、[I13](I13-vanilla-device-bridge.md)、[I14](I14-machines-t1.md)–[I17](I17-machines-t4.md)）的任务表，状态改回“进行中”直到验收

## 节点差异

| 项 | 1.20.1-forge | 1.21.1-neoforge | 26.1.2-neoforge |
| --- | --- | --- | --- |
| 机械动力传动接口 | 有 | 有 | 版本缺失时只留手摇柄 |
| 农夫乐事设备 | 有：厨锅 3 条、砧板 8 条；煎锅为营火催化剂 | 有：同左；煎锅、炉灶为营火催化剂 | 暂缺，相关配方不注册 |

## 验收

- [x] 三个节点 `compileJava` 通过，platform 以外的自检无结果（[CONVENTIONS §7](../../CONVENTIONS.md)）
- [x] 七台机器各跑通一条样例配方，手摇柄与传动接口都能驱动：传动接口 2026-12-16 由 GameTest 测过（1.20.1、1.21.1 装机械动力，见实现记录；26.1.2 没有机械动力）
- [x] M41 的添加剂槽按品质位归项，品质档随添加剂变化（与 [I39](I39-food-quality.md) 联测）
- [x] 现有设备的新增模式不影响原有配方：第一批到第五批添加剂的回归测试照旧通过
- [x] 漏斗与侧面配置能自动化七台机器：GameTest `i41/<机器>/automation`、`additive_face`（三个节点，2026-12-16，见实现记录）
- [ ] 他模组的管道与 AE2 样板能自动化七台机器（AE2 部分在 [I54](I54-food-integrations.md) 复测；管道走同一套能力接口，云端没有管道模组可测）

## 实现记录

- 七台机器在 `machine.kitchen.KitchenMachines`：

| ID | 机器 | 槽位 | 模式 | 动力 |
| --- | --- | --- | --- | --- |
| `noodle_press` | M38 手摇压面机 | I 3、O 1、FI 1、C 1（模具）、A 8 | 和面、压延、切条、成型 | 手摇柄 |
| `mixing_churn` | M41 手摇搅拌桶 | I 3、O 1、FI 2、FO 1、A 8 | 配料、搅打、搅乳 | 手摇柄 |
| `brick_oven` | M42 砖烤炉 | I 2、O 2、C 1（模具）、F 1 | 烘烤、焙炒 | 燃料 |
| `meat_grinder` | M46 手摇绞肉机 | I 2、O 2、C 1（刀具或灌肠嘴） | 切割、斩拌、灌肠 | 手摇柄 |
| `candy_table` | M48 糖果台 | I 2、O 1、FI 1、C 1（模具）、F 1 | 调温、浇注、包衣 | 燃料加热；放在石块上才有冷却 |
| `ice_salt_freezer` | M50 冰盐冷冻桶 | I 2、O 1、FI 1、C 3（冰、盐、模具） | 冷却、速冻、凝冻 | 手摇柄；有冰才冷却，冰加盐才冷冻 |
| `filling_sealer` | M52 手摇灌装封口机 | I 3、O 1、FI 1 | — | 手摇柄 |

- 冰盐冷冻桶：要冷却的配方每批耗 1 块冰，要冷冻的每批耗 1 块冰加 1 份盐，不要求温度的配方都不耗；冰收冰、浮冰、蓝冰（标签 `foodindustrial:coolants/ice`），盐收盐（`chemicals/salt`）
- 糖果台：台下是石头一类的方块（标签 `foodindustrial:cooling_stone`：主世界石头类、平滑石、石砖、磨制的安山岩闪长岩花岗岩、方解石、石英块）时多出冷却；机器定义新增 `mayHave`，把运行时才有的能力计入配方的“哪台设备能做”
- 糖衣锅按 [foods/20 §1](../foods/20-batch6-confectionery.md) 与 [machines/05 §3](../machines/05-final-design.md) 作模具（催化剂槽），不做机器模块（本计划起草时写的“归机器模块”作废），登记在 I40 的模具里
- 添加剂槽的界面：带 A 槽的单方块机器在左侧多一个“添加剂”面板（4 × 2 格），默认打开；关掉后格子隐藏，自动化照常送入
- 现有设备：
  - H03 陶锅、铁锅：加 R21、R22、R24，铁锅另加 R23 焙炒；锅不分模式，同时提供巴氏杀菌、罐内灭菌、煮、蒸、卤、凝固、凝乳（铁锅加焙炒）这些模式，按配方的输入与条件选
  - H04 陶坛：加 R25 醒发、腌制、陈酿与 R28 冷却；在寒冷群系或六面挨着冰、浮冰、蓝冰时有冷却
  - H07 晾晒架：加 R28；寒冷群系露天时有冷冻（速冻模式）
  - M03 熬煮灶：新增五个模式：熬煮（原有配方，另含凝固、凝乳）、蒸煮、油炸、焙炒、杀菌；条件词表加“熬煮、蒸煮、油炸、杀菌”
  - M05 发酵缸：原三个模式只跑 R16，新增醒发、腌制、陈酿（橡木桶放催化剂槽）
  - M14 搅拌反应罐：新增凝固、凝乳；M19 吸收塔：碳化模式带“加压”；M21 调配机：新增搅打、搅乳、高压均质与 A 槽 8 格（machines/05 §2.3 终稿，foods/05 §5.2 说只有 M40 能高压均质的一句以 machines/05 为准）；M29 无菌发酵罐：新增酶解（R11）
  - M04 常压通气、M08 一次蒸馏、M22 精馏、M28 喷雾干燥沿用已有能力，不用改
- 手摇柄与传动接口的描述改为“装在人力机器顶上”
- 2026-11-19 补记（I42 实测时发现）：自动化从“添加剂”面送入时原先也会进输入槽，已改为只进 A 槽、输入面也不进 A 槽（`MachineBlockEntity.ItemView#canInsert`）
- 实测（2026-11-19，1.20.1，测试数据包的样例配方，用开发命令放料、摇手柄、推进）：
  - 七台机器都做出产物；压面机和面时放 1 份琼脂（状态项的添加剂）做出的面团品质码 292（状态良好、特级），重启存档后还在；绞肉机用燧石小刀切瓜，刀计次 1
  - 糖果台放在木板上缺冷却，换成石头后有冷却并做出产物；冷冻桶有冰时冷却、耗 1 块冰，没盐时提示缺“冷冻”，加盐后做出冰、冰和盐各耗 1
  - 熬煮灶切到蒸煮模式跑 R22 样例
  - 压面机界面左侧的添加剂面板默认打开，8 格
- 没有测到的：传动接口驱动；漏斗与侧面配置的自动化（含“添加剂”方向）；H03、H04、H07 的新增配方（还没有配方，随各批）；1.21.1、26.1.2 上的实测
- GameTest（2026-12-16，用户定（2026-12-15）D9）：`dev.gametest.KitchenMachineTests`，`runGameTestServer` 在 1.20.1、1.21.1（两者另加 `-PfiWith=create`）、26.1.2 上全部通过：
  - `i41/<机器>/automation`（七台）：机器朝北，左面设为物品输入，左面一个漏斗从上方木桶把样例配方的原料送进去；烧燃料的两台另送 4 个煤，煤要进燃料格；输入面送的东西不进 A 槽；手摇的五台每 tick 摇一下；产物经底面由机器下方的漏斗取进木桶（糖果台要垫石头：背面设为输出、打开自动输出，推进背后的木桶），数量与配方相同、机器里不留。样例配方（省去 `foodindustrial:food/`）：压面机 `aquatic/crab_sticks`、搅拌桶 `aquatic/salted_fish_salted`、砖烤炉 `intermediate/roasted_peanut`、绞肉机 `intermediate/minced_pork`（刀放催化剂格）、糖果台 `cocoa_confectionery/liqueur_chocolate_tempering`、冷冻桶 `condiments/curry_roux`（冰放冷媒格）、灌装封口机 `cereals/egg_noodles_packaging`
  - `i41/<机器>/additive_face`（有 A 槽的压面机、搅拌桶）：左面输入、右面“添加剂”各接一个漏斗，小麦只进输入槽，糖只进 A 槽
  - `i41/<机器>/transmission`（手摇的五台，只在装了机械动力时登记）：机器顶上放传动接口，再上面放机械动力的创造马达（32 RPM，向下），不摇手柄，传动接口转起来后机器做完样例配方，手摇储能始终为 0
  - 查出并修好的错：漏斗从输入面送来的煤进了砖烤炉、糖果台的模具格（没有标签限制的催化剂格），不会烧，机器一直缺动力。自动化现在照 Shift 点击已有的规矩（I14）：没有配方用到的燃料只进燃料格（`MachineViews`）

- 农夫乐事（2026-12-15，I54；用户定（2026-12-15）：厨锅、砧板只收输入都不能带品质的纯物品配方，煎锅本来就行，煎锅与炉灶作营火桥接配方的 JEI 催化剂）：
  - 核对（1.20.1 用农夫乐事 1.2.8，Gradle 缓存 `curse.maven:farmers-delight-398521:6597298`；1.21.1 用 1.3.4，`8765184`；反编译 `CookingPotRecipe`、`CuttingBoardRecipe`、`ChanceResult`、各方块实体与 `SkilletItem`）：
    - 厨锅：`assemble` 返回结果的副本，不读输入；最多 6 个原料（每个物品一项）、不收流体、一个产物；结果 1.2.8 由 Forge `CraftingHelper.getItemStack(json, true)` 读（`item`、`count`、`nbt`），1.3.4 为 `ItemStack.STRICT_CODEC`（`id`、`count`、`components`）
    - 砧板：一次放 1 个物品，配方 1 个原料、1 个工具、最多 4 个产物（带概率）；产物同样写死。1.2.8 的 `ChanceResult.deserialize` 读 `nbt`，但只认字符串（SNBT），所以写成字符串时阶段键与纯度带得出，与调查时“1.20.1 丢掉全部 NBT”的说法不同（待确认中说明）；1.3.4 的 `item` 为完整物品栈（含 `components`）
    - 工具标签：1.2.8 为 `forge:tools/knives`（本模组的燧石刀也在里面），1.3.4 的配方写 `c:tools/knife`（单数，另有 `farmersdelight:item_ability`）
    - 煎锅：放置的煎锅跑营火配方时调 `assemble`（两个版本），桥接配方按输入算品质与纯度；手持煎锅 1.2.8 调 `assemble` 时传空容器（输入读不到），1.3.4 传真实输入。炉灶：1.2.8 取 `getResultItem`（只有基础结果），1.3.4 的 `AbstractStoveBlockEntity` 调 `assemble`
  - 生成：`ExternalMachine` 加两台（`farmersdelight:cooking` 跑 R22 的煮、蒸、卤，`farmersdelight:cutting` 跑 R26 切割、斩拌与 R20 切条，以刀为工具），新字段 `tool`（刀以外的催化剂不收）与 `fixedProducts`（产物不随输入的机器只收输入不能带品质的配方，判定见 I54 的 `FoodGraph`）。生河豚只带标记，砧板配方的原料除去 `minecraft:pufferfish`（差集原料）而不是整条不写（待确认中说明）。农夫乐事自带配方占用的原料照 I25 交给它：鱼肉的原料除去鳕鱼、鲑鱼，肉糜除去原版生牛肉、生猪排
  - 结果（1.20.1、1.21.1 相同）：厨锅 燕麦片（蒸麦）、抹茶（蒸青叶）、蒸豆；砧板 鱼肉（另出鱼皮）、虾仁（另出虾蟹壳）、苹果片、猪肉糜、牛肉糜、天然肠衣（刮净）、椰果（生块）、马铃薯片（生片）。括号内为半成品阶段，带阶段键。文件在 `data/foodindustrial/recipe(s)/compat/farmersdelight/`，只在装了农夫乐事且联动开着时加载
  - JEI：`RecipeDevices.addVanillaRunner` 登记他模组的原版设备替代物，`PlatformIntegrationFormats.campfireDevices()` 按节点给出（1.20.1 煎锅；1.21.1 煎锅、炉灶；26.1.2 无），R07、R09、R23 类别多出这些催化剂
- 农夫乐事的后续（2026-12-16，I54；用户定（2026-12-15）：1.20.1 的炉灶与手持煎锅用两个薄 mixin 补上品质与纯度，炉灶在 1.20.1 也列为催化剂；规则推广到全部他模组机器）：
  - `platform.mixin.FarmersDelightStoveMixin`（1.20.1）：记下 `cookAndOutputItems` 里的单格容器与配方，把交给 `ItemUtils.spawnItemEntity` 的产物换成 `platform.item.PlatformCookingResults` 给的结果（地基里的登记点，mixin 不能引用上层；`PlatformVanillaCooking` 登记 `bridgeResult`：桥接配方按输入算出的结果，同原版营火）；不是桥接配方时不动
  - `platform.mixin.FarmersDelightSkilletMixin`（1.20.1）：手持煎锅给配方的 lambda（`lambda$finishUsingItem$1`）开头记下煎锅，原来的空容器换成装着 `Cooking` 里那个物品的容器，配方的 `assemble` 读得到输入
  - 两个 mixin 只指向农夫乐事自己的名字与构造器（`remap = false`），不经 refmap；1.21.1 为空类，26.1.2 没有农夫乐事时跳过。开发环境的 GameTest 服务端导出改写后的类（`-Dmixin.debug.export=true`），五处注入都在
  - `campfireDevices()`：1.20.1 也列炉灶（与 1.21.1 相同）
  - 厨锅、砧板的 `fixedProducts` 取消：输入可能带品质的配方对全部他模组机器都不生成，生河豚照样除去（I54 实现记录）

## 用户确认（2026-11-19）

- 七台机器的英文 ID 与英文名见上表（Noodle Press、Mixing Churn、Brick Oven、Meat Grinder、Candy Table、Ice-Salt Freezer、Filling Sealer）；Shift 描述：人力和面、压延、切条与成型 / 人力调配、搅打与搅乳 / 烧燃料烘烤与焙炒 / 人力切割、斩拌与灌肠 / 烧燃料加热，放在石块上才能冷却 / 人力冷却，加冰与盐才能冷冻 / 人力灌装与封口
- 合成（铁 = 铁锭，棍 = 木棍，板 = 木板，· = 空格）：

| 机器 | 形状 |
| --- | --- |
| 手摇压面机 | `铁铁铁` / `板棍板` / `板·板` |
| 手摇搅拌桶 | `·棍·` / `铁棍铁` / `·木桶·`（木桶 = 本模组的木质储罐） |
| 砖烤炉 | `砖砖砖` / `砖炉砖`（砖 = 红砖块，炉 = 熔炉） |
| 手摇绞肉机 | `·漏斗·` / `铁铁铁` / `·铁·` |
| 糖果台 | `平滑石台阶 ×3` / `板炉板` / `板·板` |
| 冰盐冷冻桶 | `板铁板` / `板桶板` / `板板板`（桶 = 原版铁桶） |
| 手摇灌装封口机 | `铁棍铁` / `铁活塞铁` / `铁·铁` |
| 糖衣锅（模具） | `铜·铜` / `铜铜铜` |

- 能给糖果台冷却的方块（见上）与冷冻桶收的冰（冰、浮冰、蓝冰）
- 熬煮灶的模式名：熬煮 `simmering`、蒸煮 `cooking`、油炸 `frying`、杀菌 `sterilizing`
- 添加剂面板放在左侧、默认打开
- 机器贴图为占位图（[texture-requirements](../texture-requirements.md) 已列）

## 待定

- 无。[machines/05 §7](../machines/05-final-design.md) 第 1 项（锅的模式切换）已定，第 2 项（多方块外形与合成）归 [I42](I42-food-machines-t2.md)
- 农夫乐事的四处待确认（1.20.1 炉灶与手持煎锅、生河豚除去、1.20.1 砧板带阶段键、熟鱼与农夫乐事的熟鱼配方重叠）记在 [I54](I54-food-integrations.md) 的“待定”
