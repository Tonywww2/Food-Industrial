# I52 第 6 批成品（果蔬豆类菌藻坚果、可可与糖果）

| 项 | 内容 |
| --- | --- |
| 状态 | 进行中 |
| 状态说明 | 2026-12-15 其余 67 种成品（含改走卡片路线的苹果干、浆果干）与本批 14 种中间体已实装，三节点编译、数据生成与单元测试通过；酒心巧克力移到 I53 并已实装（用户定（2026-12-15））。三处待确认已答复，其中低档葡萄糖浆与毛霉的曲盘接种随 [I53](I53-food-batch-7.md) 实装（见“待确认”）；2026-12-19 命名与做法已定稿，剩测试清单 N 节 |
| 阶段 | E 内容 |
| 依赖 | I51 |
| 原文档 | [foods/19](../foods/19-batch6-produce.md)、[foods/20](../foods/20-batch6-confectionery.md) |
| 节点 | 1.20.1-forge、1.21.1-neoforge、26.1.2-neoforge |
| 代码位置 | `content.recipes.food`（数据生成）、`content.recipes.food.Produce`、`content.recipes.food.SoyProducts`、`content.recipes.food.NutsAndSeaweed`、`content.recipes.food.Confectionery`、`content.recipes.food.Intermediates`、`content.recipes.food.FoodRecipes`、`content.recipes.food.FoodTiers`、`content.machine.mechanical.MechanicalMachines`、`content.machine.chemical.data.ChemicalData`、`content.handcraft.ManualRecipes`、`core.machine.definition.MachineModule`、`content.food`、`tools/export/inputs/forms.json`、`tools/export/inputs/intermediates.json`、`tools/art/item_art.py`；2026-12-02 重做后的包名 |

## 目标

74 种成品可做：50 种果蔬豆类食用菌藻类坚果制品、24 种可可制品巧克力与糖果，连同豆腐模、巧克力模、硬糖模、棒棒糖模、淀粉模与糖衣锅。用户定（2026-12-15）：酒心巧克力移到 [I53](I53-food-batch-7.md)，本计划做 73 种。

## 范围

- 做：两类成品的配方与数值核对、本批中间体、新增作物与他模组标签的接入、糖果与巧克力的三种模式
- 不做：模具的注册（[I40](I40-molds-and-containers.md)）；M48、M49 的设备本体（[I41](I41-food-machines-t1.md)、[I42](I42-food-machines-t2.md)）

## 清单

| 节 | 内容 | 项数 | 原文档 |
| --- | --- | --- | --- |
| 水果制品 | 果脯、果酱、果干、糖渍橘皮、冰糖葫芦等 | 见原文档 | [foods/19 §3](../foods/19-batch6-produce.md) |
| 蔬菜制品 | 榨菜、雪菜、泡菜、酸菜、腌黄瓜、醋渍甜菜根等 | 见原文档 | [foods/19 §4](../foods/19-batch6-produce.md) |
| 豆制品 | 北豆腐、南豆腐、豆干、腐乳、豆豉、豆浆、素肉等 | 见原文档 | [foods/19 §5](../foods/19-batch6-produce.md) |
| 食用菌、藻类、坚果与籽类 | 干菇、调味海苔、凉拌海带丝、琼脂凉粉、椒盐坚果、琥珀核桃等 | 见原文档 | [foods/19 §6](../foods/19-batch6-produce.md) |
| 可可制品与巧克力 | 可可粉、可可脂、三种巧克力、巧克力豆、酒心巧克力等 | 见原文档 | [foods/20 §3](../foods/20-batch6-confectionery.md) |
| 糖果 | 硬糖、润喉糖、棒棒糖、奶糖、软糖、棉花糖、糖衣巧克力豆、龙须酥等 | 见原文档 | [foods/20 §4](../foods/20-batch6-confectionery.md) |
| 合计 | 果蔬等 50、可可与糖果 24 | 74 | — |

## 每一项的通用步骤

1. 物料：成品物品已在 [I21](I21-finished-products.md) 注册，补齐食物属性、堆叠上限与分类标签；中间体与半成品按本批设计文档的“中间体”一节新注册（[I05](I05-materials-registry.md)、[foods/08 §3、§4](../foods/08-recipe-format-and-intermediates.md)）
2. 配方：按卡片的工序逐条写进数据生成，配方类型、模式与设备按 [machines/05 §1、§2](../machines/05-final-design.md)，写法按 [foods/08 §2](../foods/08-recipe-format-and-intermediates.md)
3. 品质与容器：配料段的品质位按 [foods/04 §2](../foods/04-quality.md)，容器与模具按 [machines/05 §3、§4](../machines/05-final-design.md) 与本批的“原料、模具与容器”一节
4. 数值：每份的营养与代谢数据由 [I45](I45-food-nutrition-generation.md) 的输入文件提供，本计划只核对卡片与生成结果一致
5. 检查：JEI 可见、最早档次的设备上能做出、唯一性检查无冲突、容器返还正确

## 任务

- [x] 提前补齐 I50 的果酱、可可粉和巧克力来源，见下方实现记录
- [x] 按 [foods/19 §5.15](../foods/19-batch6-produce.md) 提前补齐豆豉，供 I51 使用

- [x] 按清单逐节写配方；糖果与巧克力走 R27 的调温、浇注、包衣，凝固走 R11，腌制走 R25，干燥走 R07
- [x] 新增作物（黑豆、芥菜、梅子、山楂）与他模组标签（黄瓜、萝卜、甜菜根、核桃、坚果）接 [I44](I44-ingredient-sources.md)：标签与来源 I44、I55 已生成；本批另加南瓜种子、红色蘑菇两个原料标签
- [x] 豆腐模改走 R20 成型的模具（用户定（2026-12-15），原写 R02 压榨的催化剂），苦卤与石膏两条点卤路线都保留（[foods/19 §5](../foods/19-batch6-produce.md)）
- [x] 酒心巧克力移到 [I53](I53-food-batch-7.md)（用户定（2026-12-15），组标签 `foods/liqueur`）；腐乳的酒精量在 [I45](I45-food-nutrition-generation.md) 的输入里已有（0.8 g）
- [x] 大豆素肉的挤压膨化走 M39 的挤压膨化段模块（[foods/19 §5](../foods/19-batch6-produce.md)）
- [x] 跳跳糖的高压碳化：M19 加 T3 模块“高压单元”（用户定（2026-12-15）），见“待审”
- [x] 后续（用户定（2026-12-15），随 [I53](I53-food-batch-7.md)）：葡萄糖浆的低档做法、毛霉的曲盘接种；口香糖的注释随 I54
- [ ] 游戏内测试（用户进游戏，清单见下方“游戏内测试”）

## 验收

- [x] 三个节点 `compileJava` 通过，platform 以外的自检无结果（[CONVENTIONS §7](../../CONVENTIONS.md)）
- [x] 清单里每一项的最早档次由三节点报表给出（见“最早档次”）；用玉米糖浆的糖果原落到 T4，补了酸法葡萄糖浆后从 T1 起（待确认第 3 条，已答复）
- [x] 数据生成检查全部通过（耗时为 4 的倍数、每条配方至少一台设备可执行、唯一性无冲突、标签有名称、半成品阶段有名称）
- [ ] 每种成品的品质档随添加剂变化，Tooltip 的品质行与营养成分组件显示正确（待游戏内测试）
- [x] 本批新增的中间体与高压单元都有名称、贴图与合成（模具与容器为 I40 已有）

## 实现记录

2026-12-14 用户确认，`Produce` 为 [I51](I51-food-batch-5.md) 的豆豉鲮鱼罐头补齐蒸黑豆、米曲霉制曲、拌盐腌制、陈酿、干燥和纸袋包装。豆豉最早 T1，罐头另需外部锡锭。

2026-12-14 用户确认提前实现以下 5 种成品。苹果干和浆果干已有配方，未计入这 5 种。

- `Produce` 按 [foods/19 §3.2–3.3](../foods/19-batch6-produce.md) 分开使用甜浆果和发光浆果。每种浆果 ×4 加糖 ×2 和果胶 ×1 调配成料 ×4，熬成散装果酱 ×2，每份装一罐。两种果酱最早 T2。用户确认食用或在工作台消耗后按 [I40](I40-molds-and-containers.md) 返还玻璃罐。
- `Intermediates` 按用户确定的用量，R01 将可可碎粒 ×4 磨成可可液块 ×4，R02 将可可液块 ×4 压出可可脂 ×2 和可可粉 ×2。两个固体输出需要 M12（T2）。三种中间体均有物料、标签、名称、说明和贴图。
- `Confectionery` 按 [foods/20 §3.1–3.3](../foods/20-batch6-confectionery.md) 分别调配、精磨、调温、浇注。调温在 M48 或 M49 进行，同时要求加热和冷却。浇注时工作台保留巧克力模，机器按次使用。黑巧克力最早 T2，牛奶和白巧克力用奶粉，最早 T3。整板散装按 [foods/08](../foods/08-recipe-format-and-intermediates.md) 每组 16 个。
- 三节点的编译、数据生成和单元测试已通过。1.20.1 Forge 客户端已验证两种果酱的食用容器与工作台返还物都是玻璃罐，三种巧克力的堆叠上限和调温条件正确，可可压榨配方读出两项产物。实际进食、操作设备和整批验收仍待进游戏验证。
- [I45](I45-food-nutrition-generation.md) 的营养校验仍有原先的 47 条警告。其中黑巧克力按三大营养素折算为 542 kcal/100 g，卡片为 480 kcal/100 g，沿用原表值。

## 用户定（2026-12-15）

问题来自 2026-12-15 的现状调查（11 问），用户逐条答复。每条已写回对应卡片或设计文档，注“用户定（2026-12-15）”。

1. 豆腐模：卤水豆腐、石膏豆腐、豆干的压制改为 R20 成型，豆腐模作模具，在已有模具格的工作台、M38、M39 上做，机器槽位不改（foods/19 §1.3、§5.1、§5.2、§5.6，machines/05 §1.2、§3）
2. 跳跳糖的 600 psi 留在 T3：M19（T2）加一个 T3 部件提供高压，汽水仍在 M19 加压碳化（T2）。部件的设计与合成列入“待审”（foods/19 §7 第 8 条，foods/20 §4.18、§5，additives/06，machines/05 §2.1、§2.3，foods/07 §7）
3. 酒心巧克力移到 [I53](I53-food-batch-7.md)，灌心收新组标签 `foods/liqueur`（薄荷利口酒、草本利口酒）；本计划不做（foods/20 §3.6，foods/08 §4.6，I53 任务）
4. 冰糖葫芦蘸硬糖的糖膏（149 ℃），不自熬糖液（原写的“糖 + 水”与 `manual/caramel` 的输入相同）；苹果另写一条（foods/20 §4.14）
5. 玻璃罐一律返还（I40、machines/05 §4 与现有代码），改 foods/19 §1.2 的“不返还”，不改代码
6. 苹果干、浆果干改走卡片路线（苹果片或烫过的甜浆果干燥 4 → 1，散装 ×4 + 纸袋），删去 I12 的直接晒干与加热干燥（`ManualRecipes.driedFood`、`heatedDrying`），改 additives/07 第 25 条；硫熏标签 `fumigatable` 保留，暂无效果
7. 没有起始来源的菌种补 H13 自然接种，同 I50 的乳酸乳球菌（不放菌种的那一步另出菌种 ×1，来源 20%，48,000 tick）：雅致放射毛霉来自不放毛霉的腐乳坯块；纳豆菌的自然发酵另加稻草作输入，只在 T1 曲房做。已写回 additives/07 的自然接种表与手工链表、additives/08 的菌种表、foods/19 §2、§5.16（毛霉一条的设备见待确认第 1 条）
8. 蘑菇罐头、红腐乳、琥珀核桃、糖衣巧克力豆没有配料段，不带品质数据，改卡片
9. 甘油 ×1 = 250 mB，盐酸 ×1 = 100 mB；大豆蛋白不带纯度；豆花的凝固剂标签收石膏与熟石膏；新中间体焙炒花生（花生酱、牛轧糖、花生糖共用）；芝麻酱沿用熟芝麻；腐竹湿膜、巧克力豆散装与硬糖的两种糖膏作共用半成品；6.12 的 R03 残渣按证据定（取豆渣，依据见实现记录）。接受的档次：塑料袋使内酯豆腐、琥珀核桃、巧克力豆、糖衣巧克力豆从 T3 起；豆腐从 T1 起；5 种罐头要他模组的锡
10. 调查已按证据定的其余各点照办；新 ID、流体名、标签与阶段名由实装起草，一次确认（见“待审”）

## 实现记录（2026-12-15）

- 配方（`content.recipes.food`）：果蔬 `Produce`、豆制品 `SoyProducts`、菌藻坚果 `NutsAndSeaweed`（三类同属 foods.json 的 `fruits_vegetables`，配方 ID 都在 `food/fruits_vegetables/…`；豆豉从 `Produce` 移到 `SoyProducts`，ID 不变）、可可与糖果 `Confectionery`（`food/cocoa_confectionery/…`）、共用中间体 `Intermediates`（`food/intermediate/…`）。新写设备配方 218 条（`food/fruits_vegetables` 128、`food/cocoa_confectionery` 73、`food/intermediate` 17），工作台配方 114 条，原版营火、熔炉、烟熏炉的桥接 10 条，高压单元的合成 1 条；联动生成器另为他模组机器写出 1.21.1 的 52 条（机械动力 45、Mekanism 4、气动工艺 3），1.20.1 再多热力与 NuclearCraft 的 6 条，26.1.2 没有这些联动。旧配方文件除删去的 6 个（苹果干、浆果干的直接干燥与其桥接）外零差异。机器配方逐步照卡片，配料段与工作台放得下的成型、切割、糖果、灌装另写工作台配方
- 各步的设备与 T0 做法照前几批：陶锅、铁锅（搅拌 8 次）做 R11 凝固、R22、R05、R21、R24 与铁锅的 R23 焙炒；陶坛做 R25、R16（泡菜、酸菜、臭卤封口）与不要求温度的 R28 冷却（琼脂凉粉）；晾晒架做 R07 与寒冷群系的速冻（冻豆腐）；研钵做花生浆与跳跳糖的研磨；布袋做榨菜的压榨（4 下）；工作台做 R19、R20、R26、R27、R29。1 进 1 出的 R23（调味海苔、炒南瓜子、焙炒花生）另走原版营火、熔炉、烟熏炉，熏豆干走原版烟熏炉（R08，加热）
- 从 T1 起：豆浆的湿磨（M01）、毛霉制坯与纳豆（M06 曲房；曲盘没有催化剂格）、出流体的配料段（内酯浆）、胡萝卜泥的湿磨；T2：大豆蛋白的离心（M12 离心转鼓）、大豆素肉的高温挤压（M39 挤压膨化段）、低酸罐头的加压罐内灭菌（M53）；高酸罐头与腌黄瓜、低糖果酱的沸水浴在 T0 的锅里做
- 豆腐模（用户定第 1 条）：三处压制写成 `step(FORMING, "molding")`，豆腐模在工作台留在格里、在 M38、M39 计 64 次
- 高压单元（用户定第 2 条）：`MechanicalMachines.HIGH_PRESSURE_UNIT`，模块，能力 `pressure.high`，装进 M19 的模块格（与铅室衬里共用一格，槽位不改）；跳跳糖的碳化配方写碳化模式加 `pressure("high")`，只有装了它的 M19 能做。代码里给模块加了档次（`MachineModule.tier`），T3、T4 模块按 additives/06 标上；最早档次报表在某台机器只靠高档模块才做得出一步时，按模块的档次计（`FoodTiers.withModules`）。合成在 `ChemicalData`（化工塔壁 ×4 + 活塞 ×2 + 铁块 ×2 + 红石 ×1），贴图在 `tools/art/item_art.py`
- 冰糖葫芦（第 4 条）：R27 包衣，山楂或苹果 ×4 + 木棍 ×4 + `hard_candy|candy_mass` ×1 → 冰糖葫芦 ×4；硬糖的两种糖膏 `hard_candy|candy_mass`（润喉糖、冰糖葫芦用）、`hard_candy|flavored_mass`（棒棒糖用）是共用半成品
- 苹果干、浆果干（第 6 条）：删去 `manual/dried_apple`、`manual/dried_berries`、`manual/dried_apple_heated` 及其原版桥接；物品仍是 I12 在 `Handcraft` 注册的那两个（食物数值取 I45 的营养，`FinishedFoods` 只给标签），forms.json 记下纸袋
- 自然接种（第 7 条）：`food/intermediate/salted_pehtze_moldy_wild`、`food/fruits_vegetables/natto_wild`，同加菌种的一条输入集合不同，唯一性检查不冲突；放了菌种时按 `ProcessRecipe.specificity` 先取加菌种的一条
- 大豆蛋白（第 9 条）：碱提（R04）→ 离心（R03，出上清与豆渣 ×1）→ 酸沉（R11 凝固，盐酸 100 mB）→ 干燥（R07）。残渣取豆渣的依据：卡片引用的谭文豪等 2024 写“滤去豆渣后离心取上清”
- 芝麻酱（第 9 条“沿用熟芝麻”）：第 1 批已把熟芝麻磨成芝麻酱的散装流体 `sesame_paste`（foods/09 §3.5：“芝麻酱成品的散装形态”）；卡片 6.11 的“研磨成半成品”与它输入相同，改为由散装流体灌装（250 mB + 玻璃罐，工作台一桶 4 罐），forms.json 给芝麻酱加玻璃罐（读法列入“待审”）
- 标签：组标签 `foods/tofu`（北豆腐、南豆腐）；原料标签 `materials/pumpkin_seeds`（原版南瓜种子与 `forge:seeds/pumpkin`、`c:seeds/pumpkin`）、`materials/red_mushroom`；配方标签 `pickling_mushrooms`（棕色蘑菇标签与红色蘑菇）、`gypsum_coagulants`（石膏、熟石膏）。名称写进 [tag-names](../tag-names.md) 第 2 节
- 中间体（`tools/export/inputs/intermediates.json`）：物品 6 个（苹果片、海带丝、腐乳盐坯、梅坯、焙炒花生、大豆蛋白，贴图由 `fi.py art items` 照模板生成）；流体 8 种（豆浆、熟豆浆、黄浆水、臭卤 4 种共用，内酯豆腐（内酯浆）、琼脂凉粉（胶液）、大豆蛋白（碱提液）、大豆蛋白（上清）4 种专属）；Shift 描述写进 `material_descriptions.json`（数据生成要求每个物料都有）
- 成品形态（`tools/export/inputs/forms.json`）：本批 66 行，另给芝麻酱加玻璃罐；臭豆腐按卡片散装（§1.2 原列玻璃罐，见“待审”）
- 半成品阶段名：新 63 个，沿用 7 个（料、散装、封罐、卤坯、调味坯、胶液、湿坯），见“待审”
- 新增数据生成检查：成品线配方与工作台配方用到的半成品阶段都要有名称（`FoodRecipes.undeclaredStages`），前几批全部通过
- 每份营养与代谢数据在 [I45](I45-food-nutrition-generation.md) 的 `batch6.json` 里已有 74 条；本批没有改营养数据。酒心巧克力缺的酒精 2.4 g 随 I53 补

### 最早档次（2026-12-15 三节点数据生成）

三份 `build/reports/foodindustrial/food_tiers.md` 的本批各行一致（见“验证”）。计入工作台、催化剂、副产档次、包装与模块的档次，不计设备本身的合成。

| 档次 | 果蔬（22） | 豆制品（17） | 菌藻坚果（11） | 可可与糖果（23，不含酒心巧克力） |
| --- | --- | --- | --- | --- |
| T0 | 柑橘果酱、苹果干、浆果干、糖渍橘皮、话梅、四川泡菜、酸菜、榨菜、雪菜、脱水蔬菜 | — | 海带结、炒南瓜子、椒盐坚果 | — |
| T1 | 苹果酱、腌黄瓜、醋渍甜菜根、糖醋胡萝卜 | 卤水豆腐、石膏豆腐、豆花、冻豆腐、豆干、五香豆干、卤豆干、熏豆干、腐竹、油豆皮、白腐乳、红腐乳、臭豆腐、豆豉、纳豆 | 凉拌海带丝、琼脂凉粉、调味海苔、腌蘑菇、芝麻酱 | 薄荷糖、棉花糖、龙须酥、芝麻糖 |
| T2 | 浆果果酱、发光浆果果酱、蜜饯苹果片 | 大豆素肉 | 花生酱 | 黑巧克力、果汁软糖 |
| T3 | 低糖果酱 | 内酯豆腐 | 琥珀核桃 | 牛奶巧克力、白巧克力、巧克力豆、糖衣巧克力豆、牛轧糖 |
| T4 | — | — | — | 硬糖、润喉糖、明胶软糖、太妃糖、焦糖块、奶糖、棒棒糖、冰糖葫芦、花生糖、跳跳糖 |
| 单独安装做不出 | 糖水苹果罐头、浆果罐头、胡萝卜泥、什锦蔬菜罐头 | — | 蘑菇罐头 | 口香糖、无糖口香糖 |

- T1 的原因：苹果酱要柠檬酸，腌菜与凉拌要食醋，凉拌海带丝、调味海苔与腌蘑菇要食用油，豆腐类要 M01 湿磨豆浆，毛霉与纳豆在 M06 曲房，芝麻酱的散装流体要 M01。2026-12-16 给 `foods/cooking_oil` 补了 T0 的液体油（猪油熔化，[I49](I49-food-batch-3.md) 实现记录末条，待审）后，调味海苔为 T0；凉拌海带丝、腌蘑菇仍因食醋为 T1
- T2：果胶、氯化钙、单硬脂酸甘油酯、大豆蛋白（离心）、大豆素肉（M39 挤压）、可可脂（M12）；T3：山梨糖醇、葡萄糖酸-δ-内酯、奶粉、塑料袋
- T4：卡片的“玉米糖浆”是第 1 批的葡萄糖浆，它的糖化要葡萄糖淀粉酶（T4），用到它的十种糖果都落到 T4；冰糖葫芦按用户定第 4 条蘸硬糖的糖膏，也落到 T4。跳跳糖的碳化步按高压单元计 T3，整条仍由葡萄糖浆定为 T4（待确认第 3 条）。2026-12-15 补了酸法葡萄糖浆（T1，I53）后这一行变为：八种 T1、奶糖与跳跳糖 T3（见上方“待确认”第 3 条）
- 单独安装做不出：5 种罐头要外部锡锭（已接受）；口香糖要胶基，胶基的各条路线要镍、原油、朗姆酒或废酵母。报表“包装与预混料”一节假定外部金属与原油可直接取得：糖水苹果罐头、浆果罐头 T0，胡萝卜泥、什锦蔬菜罐头、蘑菇罐头 T2，无糖口香糖 T3，口香糖 T4（葡萄糖浆）

## 待审（2026-12-15，一次确认）

> 2026-12-19 用户已确认[审定记录](../review-2026-12.md)第 2、3.1、5 节中本计划的事项按现状定稿。下列原文保留备查。

用户定（2026-12-15）：本节的名称与读法同 I53 的命名在最后一次确认。

1. 名称：
   - 中间体物品：`apple_slices` 苹果片 Apple Slices、`kelp_strips` 海带丝 Kelp Strips、`salted_pehtze` 腐乳盐坯 Salted Pehtze、`salted_plum` 梅坯 Salted Plum、`roasted_peanut` 焙炒花生 Roasted Peanuts、`soy_protein` 大豆蛋白 Soy Protein
   - 流体：`raw_soy_milk` 豆浆 Raw Soy Milk、`cooked_soy_milk` 熟豆浆 Cooked Soy Milk、`soy_whey` 黄浆水 Soy Whey、`stinky_brine` 臭卤 Stinky Brine、`lactone_tofu_mix` 内酯豆腐（内酯浆）Lactone Tofu (Coagulant Mix)、`agar_cold_jelly_gel` 琼脂凉粉（胶液）Agar Cold Jelly (Gel Solution)、`soy_protein_extract` 大豆蛋白（碱提液）Soy Protein (Alkaline Extract)、`soy_protein_supernatant` 大豆蛋白（上清）Soy Protein (Supernatant)
   - 标签：`foods/tofu` 豆腐 Tofu、`materials/pumpkin_seeds` 南瓜种子 Pumpkin Seeds、`materials/red_mushroom` 红色蘑菇 Red Mushroom、`pickling_mushrooms` 腌渍用蘑菇 Mushrooms for Pickling、`gypsum_coagulants` 石膏凝固剂 Gypsum Coagulants
   - 14 个中间体的 Shift 描述（`material_descriptions.json`）
   - 新阶段名 62 个（键 中文 English；2026-12-16 按代码更正，原写 63）：peel_and_pulp 果肉与皮丝 Pulp and Peel、scalded_berries 烫过的浆果 Scalded Berries、candied 糖渍 Candied、sugar_infused 渗糖果片 Sugar-infused Slices、debittered 脱苦皮 Debittered Peel、sugar_infused_peel 渗糖皮 Sugar-infused Peel、desalted 脱盐坯 Desalted、dried_blank 干坯 Dried Blank、cleaned 净菜 Trimmed Vegetables、salt_cured 盐坯 Salt-cured、pickled 泡菜 Pickled、air_dried_head 风干菜头 Air-dried Stems、pressed 榨坯 Pressed、seasoned_mash 料坯 Spiced、vinegar_cured 醋坯 Vinegar-cured、cooked_beet 熟甜菜 Cooked Beetroot、carrot_sticks 胡萝卜条 Carrot Sticks、cooked_carrot 熟胡萝卜 Cooked Carrots、vegetable_pulp 菜浆 Vegetable Pulp、vegetable_chunks 菜块 Vegetable Chunks、cooked_vegetables 熟菜 Cooked Vegetables、vegetable_slices 菜片 Vegetable Slices、blanched_slices 烫漂菜片 Blanched Slices、curd_flower 豆腐花 Curds、sealed_box 封盒 Sealed Pack、white_blank 白坯 Pressed Blank、oven_dried 烘坯 Oven-dried、wet_film 湿膜 Wet Film、jarred 装坛 Jarred、stinky_blank 臭坯 Brine-soaked、conditioned 调质料 Conditioned Mix、extruded 挤出条 Extrudate、cooked_kelp 熟海带 Cooked Kelp、cubes 坯块 Cubes、moldy 毛坯 Mold-grown Cubes、salt_soaked 盐渍 Salt-soaked、protein_curd 蛋白沉淀 Protein Precipitate、jelly_cubes 凉粉块 Jelly Cubes、seasoned_sheet 调味片 Seasoned Sheets、cooked_mushroom 熟蘑菇 Cooked Mushrooms、deastringed 去涩核桃 Blanched Walnuts、sugar_coated 糖衣核桃 Sugar-coated Walnuts、peanut_paste 花生浆 Ground Peanuts、finished_paste 成酱 Finished Paste、candy_mass 糖膏 Candy Syrup、flavored_mass 调味糖膏 Flavoured Candy Syrup、tablet_mix 压片料 Tablet Mix、lozenge_mix 含片料 Lozenge Mix、thick_gel 浓胶液 Thickened Gel、wet_candy 湿糖坯 Wet Candy、oiled 上油糖 Oiled、sugar_rolled 裹糖糖 Sugar-rolled、syrup 糖浆 Syrup、sugar_paste 糖胶 Aerated Syrup、candy_blank 糖坯 Candy Base、candy_slab 糖板 Candy Slab、gum_mix 胶料 Gum Mix、gum_strips 胶条 Gum Strips、sugar_lump 糖坨 Sugar Lump、sugar_threads 糖丝 Sugar Threads、carbonated 含气糖块 Carbonated Candy、cooled 冷糖块 Cooled Candy
   - 按中文同名沿用的旧键，英文对本批不贴切的四个：`seasoned_fish` 调味坯 Seasoned Fish（话梅）、`gelatin_stock` 胶液 Gelatin Stock（果汁软糖）、`canned` 封罐 Sealed Can（低糖果酱、腌黄瓜是玻璃罐）、`brined` 卤坯 Brined（五香豆干）。可选：照旧；或把这四个旧键的英文改成通用的 Seasoned、Gel Solution、Sealed、Braised（会改动第 1、4、5 批的英文显示）
2. 高压单元（用户定第 2 条的部件）：ID `high_pressure_unit`，高压单元 / High-Pressure Unit；模块，提供 `pressure.high`，能耗不变，每组 1 个；装进 M19 唯一的模块格（与铅室衬里二选一）；Shift 描述“装入吸收塔后可在高压下碳化 / Absorption tower module: high-pressure carbonation”；合成（T3 档，`WPW` / `BRB` / `WPW`）：化工塔壁 ×4 + 活塞 ×2 + 铁块 ×2 + 红石 ×1；贴图：厚壁钢罐、两道铜箍、顶上一只压力表（`tools/art/item_art.py`）。读法：用户说的是“升级槽机制”，但本模组只有模块（X 槽）提供能力，升级（U 槽）只改速率、能耗、并行与规范化，所以做成模块
3. 实装时的读法：
   - 芝麻酱由第 1 批的散装流体灌装，4 份熟芝麻出 4 罐（卡片 6.11 写 1 罐）
   - 臭豆腐按卡片做散装、不装罐（foods/19 §1.2 原列玻璃罐）
   - 品质位：卡片只写“风味（香精）”时写滋味和气味项、不限风味类型（foods/11 §6），果酱沿用浆果果酱已实装的果香；括号里点名的品种或功能类别照写（氯化钙、抗坏血酸、山梨酸钾、果胶、薄荷醇；凝固剂 → 稳定剂；明胶、胶体 → 增稠剂；碳酸氢钠起泡 → 膨松剂）；点不出类别的（发泡剂、软化剂）写不限类别的状态项；奶糖“风味（香精、乳化剂）”的乳化剂归状态项
   - 牛轧糖两步 R19，品质放在加花生和奶粉的第 3 步，第 2 步搅打不带品质
   - 榨菜的压榨（R02）T0 用布袋拧压 4 下，T1 起螺旋压榨机
   - 话梅的脱盐（R04）不要求加热（卡片的条件栏没写加热），陶坛能做
   - 大豆蛋白的碱提与酸沉不设档次下限（T1 设备），整条由离心定为 T2；残渣取豆渣 ×1
   - 浆果干按卡片用甜浆果（I12 原用浆果标签）
   - 跳跳糖的碳化写碳化模式加高压；最早档次报表把只靠 T3 模块做得出的步骤计为 T3
   - 毛霉、纳豆的自然接种步骤不设档次下限，由曲房（T1）定

## 待确认（2026-12-15 已答复）

三处都已答复（用户定（2026-12-15）），两处随 [I53](I53-food-batch-7.md) 实装，原问题与证据见提交 `0153fc48` 的本节。

1. 雅致放射毛霉的自然接种放不进曲盘：用户定加一条只出菌种的 R18 曲盘配方（原选项 B），曲房的自然长霉（`salted_pehtze_moldy_wild`）保留。已实装：`manual/actinomucor`，腐乳坯块 ×4 → 雅致放射毛霉 ×1（来源 20%），48,000 tick，遮光（同米曲霉的曲盘接种，环境是读法，列入 I53 待审第 5 条）；写回 additives/07 的自然接种表
2. 口香糖的“嚼后吐出”：用户定只写进 JEI 信息页与手册（原选项 B，随 [I54](I54-food-integrations.md)），不加 Tooltip 行
3. 用玉米糖浆的糖果落到 T4：用户定给葡萄糖浆补一条低档做法（原选项 C，草拟、待审）。已实装酸法：淀粉、碳酸钙、水与硫酸 100 mB 在熬煮灶加热转化（石膏联产），酸解液熬成葡萄糖浆，T1 起；依据与配比见 I53 待审第 4 条，写回 foods/09 §4.7。结果：硬糖、润喉糖、棒棒糖、明胶软糖、太妃糖、焦糖块、花生糖、冰糖葫芦 T4 → T1，奶糖 T4 → T3（奶粉），跳跳糖 T4 → T3（高压单元），口香糖（补齐外部原料后）T4 → T3

## 游戏内测试

用户进游戏时按下面分组检查（1.20.1 Forge 为主，NeoForge 两个节点抽查）。

- 豆腐与豆浆：M01 湿磨泡发大豆 ×4 + 水得豆浆 1,000 mB 和豆渣 ×1；陶锅煮成熟豆浆；陶锅加氯化镁点成豆腐花并出黄浆水 750 mB，加石膏或熟石膏得豆花 ×4 与黄浆水 500 mB。通过：两种凝固剂都能点，熟石膏也被认
- 豆腐模（用户定第 1 条）：工作台放豆腐花 ×4 + 豆腐模得卤水豆腐 ×4，模具留在格里；M38 手摇压面机成型模式放入豆腐模也能做，模具每次扣 1 次耐用。豆花压成南豆腐、豆腐压成豆干白坯同理。通过：螺旋压榨机不再做这三步
- 内酯豆腐：M41 调配出内酯浆；工作台一桶内酯浆 + 塑料袋 ×4 得封盒 ×4、桶还回；陶锅加热凝成内酯豆腐。通过：内酯豆腐带品质行
- 腐乳与菌种（用户定第 7 条）：M06 曲房放腐乳坯块 ×4、不放毛霉，48,000 tick 后得毛坯 ×4 + 雅致放射毛霉 ×1（来源 20%）；放蒸豆 ×4 + 稻草 ×1、不放菌种得纳豆 ×4 + 纳豆菌 ×1。放了菌种时走 24,000 tick 的接种配方。通过：曲盘另有只出毛霉的一条（I53 实装，见 I53 的游戏内测试），纳豆的自然发酵只在曲房
- 跳跳糖与高压单元（用户定第 2 条）：高压单元能在工作台按 `WPW/BRB/WPW` 合成，只能放进 M19 的模块格；M19 碳化模式不装时跳跳糖糖膏 + 二氧化碳不开工（状态行缺“高压”），装上后开工；汽水类加压配方不受影响（I53 才有）。通过：贴图、名称、Shift 描述显示正常
- 冰糖葫芦（用户定第 4 条）：工作台或 M48 包衣模式放山楂 ×4（或苹果 ×4）+ 木棍 ×4 + 硬糖（糖膏）×1 得冰糖葫芦 ×4；铁锅里糖 + 水仍出焦糖色。通过：两种水果都能做
- 苹果干与浆果干（用户定第 6 条）：晾晒架与营火、熔炉、烟熏炉不再直接把苹果或浆果烘成果干；苹果片 ×4 或烫过的甜浆果 ×4 在晾晒架晒成散装 ×1，散装 ×4 + 纸袋得果干；熏蒸箱硫熏仍能加标记。通过：JEI 里两种果干只剩新路线
- 玻璃罐（用户定第 5 条）：吃四川泡菜、腌黄瓜、榨菜、花生酱、芝麻酱、白腐乳等玻璃罐装成品后还回空罐，工作台消耗时也还回。通过：每种都还回
- 果蔬、腌菜与罐头：四川泡菜、酸菜在陶坛封口加乳酸菌发酵；高酸罐头与腌黄瓜、低糖果酱在锅里沸水浴；低酸罐头只在 M53 加压。通过：装罐要马口铁罐（需他模组的锡）
- 芝麻酱：一桶芝麻酱散装 + 玻璃罐 ×4 得芝麻酱 ×4；吃掉或倒出后还回罐子，倒出 250 mB 芝麻酱流体
- 糖果与巧克力：巧克力豆在工作台用巧克力模滴成、装塑料袋；糖衣巧克力豆要糖衣锅；软糖、棉花糖用淀粉模；太妃糖、焦糖块浇注不要模具；棒棒糖用调味糖膏 + 木棍 ×4 + 棒棒糖模
- 品质：在配料段放添加剂（如苹果酱放山梨酸钾、香精，花生酱放乳化剂），成品品质行随之变化；蘑菇罐头、红腐乳、琥珀核桃、糖衣巧克力豆没有品质行（用户定第 8 条）
- 名称与贴图：6 个新中间体物品、8 种流体（桶与储罐显示）与新阶段名的半成品名称正常，Shift 描述一句话

## 验证（2026-12-15）

- 编译：`:1.20.1-forge:compileJava`、`compileTestJava`、`compileCreate05Java`，`:1.21.1-neoforge:compileJava`、`compileTestJava`，`:26.1.2-neoforge:compileJava`、`compileTestJava` 通过
- 数据生成：三个节点 `runData` 通过，配方检查（设备可执行、耗时为 4 的倍数、唯一性、标签名称、Shift 描述、半成品阶段名）无报错。1.20.1 第一次失败在 Loom 的资源目录不存在（`--assetsDir` 指向的 `~/.gradle/caches/fabric-loom/assets`），先跑一次 `:1.20.1-forge:downloadAssets` 后通过
- 生成数据：新增配方文件 1.20.1 401 个、1.21.1 395 个、26.1.2 343 个（差别全是联动），三节点各删去 6 个（苹果干、浆果干的直接干燥与桥接）；另有 8 种流体的方块状态、模型、流体标签，中间体与高压单元的物品模型，5 个新标签与语言文件、注册顺序清单的新增行；旧配方其余零差异；三个节点的 `food_tiers.md` 逐字节相同（可做出 248 种，缺料 12 种，尚无成品配方 70 种），“最早档次”一表与报表逐项核对一致
- 单元测试：三个节点各 163 项通过（含 `ArchitectureTest`）
- `python tools/fi.py check`：导出、贴图、模型各步无差异，只有 `docs/texture-requirements/elements.png`、`immersive_panel.png` 两张说明图不同；它们由 `art.gui.texture_figures` 画字，云端用 DejaVu、用户机器用 Arial，在未改动的 HEAD 上重画同样不同，与本批无关
- `python tools/restructure/code_locations.py --check`：通过
- `bash tools/restructure/gate.sh .`（提交 `versions/` 的生成数据后）：11 项全部通过（激活节点 1.20.1-forge；三节点编译、数据生成；数据生成后 `versions/` 无变化；三节点各 163 项测试）
