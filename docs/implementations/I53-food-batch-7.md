# I53 第 7 批成品（饮料、特殊膳食、酒类与其他类）

| 项 | 内容 |
| --- | --- |
| 状态 | 进行中 |
| 状态说明 | 2026-12-15 72 种成品（黄酒已在第 1 批随料酒实装）、酒心巧克力与本批 68 种中间体已实装（待确认答复后另加 5 种流体），三节点编译、数据生成与单元测试通过；I52 的两项后续（低档葡萄糖浆、毛霉的曲盘接种）一并做了。四处待确认当日已答复并实装（六种酒与速溶咖啡加配料段、八种成品补装袋，见“待确认（已答复）”）。2026-12-19 命名与做法已定稿，剩测试清单 O 节 |
| 阶段 | E 内容 |
| 依赖 | I52、I46 |
| 原文档 | [foods/21](../foods/21-batch7-beverages.md)、[foods/22](../foods/22-batch7-alcohol-snacks.md) |
| 节点 | 1.20.1-forge、1.21.1-neoforge、26.1.2-neoforge |
| 代码位置 | `content.recipes.food`（数据生成）、`content.recipes.food.Beverages`、`content.recipes.food.SpecialDiets`、`content.recipes.food.AlcoholicDrinks`、`content.recipes.food.OtherFoods`、`content.recipes.food.Intermediates`、`content.recipes.food.Confectionery`、`content.recipes.food.Condiments`、`content.recipes.food.Sweeteners`、`content.recipes.food.FoodRecipes`、`content.recipes.food.FoodSteps`、`content.recipes.food.FoodTiers`、`content.recipes.food.FoodTierSources`、`content.recipes.additive.Colorants`、`content.recipes.chemical.Organics`、`content.handcraft.ManualRecipes`、`content.machine.workshop.WorkshopMachines`、`content.food.Foods`、`tools/export/inputs/forms.json`、`tools/export/inputs/intermediates.json`、`tools/export/foods.py`、`tools/export/world_sources.py`；2026-12-02 重做后的包名 |

## 目标

72 种成品可做：34 种饮料、4 种特殊膳食用食品、17 种酒类、17 种其他类，连同吹瓶模、玻璃瓶、铝罐、PET 瓶、滤纸袋与橡木桶；另有从 [I52](I52-food-batch-6.md) 移来的酒心巧克力（用户定（2026-12-15））。

## 范围

- 做：四类成品的配方与数值核对、碳酸化、蒸馏与陈酿、特殊膳食的强化配方、其他类的小食；I52 的两项后续：葡萄糖浆的低档做法、雅致放射毛霉的曲盘接种（用户定（2026-12-15））
- 不做：容器与模具的注册（[I40](I40-molds-and-containers.md)）；维生素与矿物质的结算（[I46](I46-vitamins-and-minerals.md)）；每份数值的录入（[I45](I45-food-nutrition-generation.md)）；口香糖的“嚼后吐出”只写进 JEI 信息页与手册，随 [I54](I54-food-integrations.md)（用户定（2026-12-15））

## 清单

| 节 | 内容 | 项数 | 原文档 |
| --- | --- | --- | --- |
| 果汁与蔬菜汁 | 苹果汁、浆果汁、胡萝卜汁、甜菜汁、西瓜汁、葡萄汁、柑橘汁 | 7 | [foods/21 §2](../foods/21-batch7-beverages.md) |
| 汽水与功能饮料 | 柠檬水、四种汽水、苏打水、气泡水、运动饮料、能量饮料、维生素水、果味饮料、薄荷饮料、果味冲剂 | 13 | [foods/21 §3](../foods/21-batch7-beverages.md) |
| 茶、咖啡与植物奶 | 酸梅汤、凉茶、冰红茶、绿茶饮料、奶茶、珍珠奶茶、罐装咖啡、速溶咖啡、豆奶、核桃露、乳酸菌饮料、酸奶饮品、蜂蜜柠檬茶、姜茶 | 14 | [foods/21 §4](../foods/21-batch7-beverages.md) |
| 特殊膳食用食品 | 婴儿米粉、蛋白粉、代餐粉、能量胶 | 4 | [foods/21 §5](../foods/21-batch7-beverages.md) |
| 酒类 | 甜米酒、黄酒（已有）、白酒、啤酒、苹果酒、浆果酒、葡萄酒、起泡酒、蜂蜜酒、白兰地、威士忌、伏特加、朗姆酒、青梅酒、两种利口酒、红曲酒 | 17 | [foods/22 §2](../foods/22-batch7-alcohol-snacks.md) |
| 其他类 | 三种果冻、杏仁豆腐、焦糖布丁、龟苓膏、爆爆珠、椰果、六种小食、调味茶包、胶原蛋白肠衣、干酵母 | 17 | [foods/22 §3](../foods/22-batch7-alcohol-snacks.md) |
| 移入 | 酒心巧克力（第 6 批，等利口酒） | 1 | [foods/20 §3.6](../foods/20-batch6-confectionery.md) |
| 合计 | 饮料 34、特殊膳食 4、酒 17、其他 17，另移入 1 | 73 | — |

## 每一项的通用步骤

1. 物料：成品物品已在 [I21](I21-finished-products.md) 注册，补齐食物属性、堆叠上限与分类标签；中间体与半成品按本批设计文档的“中间体”一节新注册（[I05](I05-materials-registry.md)、[foods/08 §3、§4](../foods/08-recipe-format-and-intermediates.md)）
2. 配方：按卡片的工序逐条写进数据生成，配方类型、模式与设备按 [machines/05 §1、§2](../machines/05-final-design.md)，写法按 [foods/08 §2](../foods/08-recipe-format-and-intermediates.md)
3. 品质与容器：配料段的品质位按 [foods/04 §2](../foods/04-quality.md)，容器与模具按 [machines/05 §3、§4](../machines/05-final-design.md) 与本批的“原料、模具与容器”一节
4. 数值：每份的营养与代谢数据由 [I45](I45-food-nutrition-generation.md) 的输入文件提供，本计划只核对卡片与生成结果一致
5. 检查：JEI 可见、最早档次的设备上能做出、唯一性检查无冲突、容器返还正确

## 任务

- [x] 按清单逐节写配方；碳酸化只在 M19 加压（用户定（2026-12-15），不写 M04 常压通气），蒸馏按 R10 的一次蒸馏（M08）与精馏（M22）两模式，陈酿按 R25 加橡木桶催化剂
- [x] 酒心巧克力（用户定（2026-12-15），从 I52 移来）：按 [foods/20 §3.6](../foods/20-batch6-confectionery.md) 写四步；灌心收新组标签 `foods/liqueur`（薄荷利口酒、草本药酒，物品与流体）；每份酒精 2.4 g 补进 [I45](I45-food-nutrition-generation.md) 的 `batch6.json`；散装鲜品，堆叠 16
- [x] 酒类的每份酒精在 [I45](I45-food-nutrition-generation.md) 的 `batch7.json` 已有；Tooltip 的酒精注由 [I35](I35-metabolism.md) 提供
- [x] 特殊膳食用食品的强化成分接 [I46](I46-vitamins-and-minerals.md) 的每份数据（`batch7.json`），配方用维生素矿物质预混（必需）
- [x] PET 瓶由 M39 高温成型，材料链最低 T3。两种预混料的 R19 机器调配配方已完成（[foods/21 §1](../foods/21-batch7-beverages.md)）
- [x] 铝罐与马口铁罐的外部依赖：报表加铝罐一步（需他模组铝锭，记作 `materials/aluminum`）与“包装与预混料”一节的 18 行
- [x] 大麦、啤酒花、高粱已有作物（I44、I55）；椰子有本模组椰子树；草本组标签去掉薄荷与椒样薄荷（用户定（2026-12-15）），余 11 种
- [x] 麦糟、酒糟等副产按联产写；卡片的果渣用新物品“果渣”（可堆肥），药渣、杏仁渣、核桃渣用新物品“残渣”（用户定（2026-12-15），见“待审”）
- [x] M06 曲房加第二个催化剂格（用户定（2026-12-15），甜米酒的米根霉与酿酒酵母）
- [x] I52 后续：葡萄糖浆的低档做法（酸法，见“待审”）；雅致放射毛霉的曲盘接种（R18，只出菌种）
- [ ] 游戏内测试（用户进游戏，清单见下方“游戏内测试”）

## 验收

- [x] 三个节点 `compileJava` 通过，platform 以外的自检无结果（[CONVENTIONS §7](../../CONVENTIONS.md)）
- [x] 清单里每一项的最早档次由三节点报表给出（见“最早档次”）
- [x] 数据生成检查全部通过（耗时为 4 的倍数、每条配方至少一台设备可执行、唯一性无冲突、标签有名称、半成品阶段有名称、Shift 描述）
- [ ] 每种成品的品质档随添加剂变化，Tooltip 的品质行与营养成分组件显示正确（待游戏内测试）
- [x] 本批新增的中间体都有名称、贴图与合成（容器与模具为 I40 已有）

## 用户定（2026-12-15）

问题来自 2026-12-15 的现状调查，用户逐条答复。每条已写回对应卡片或设计文档，注“用户定（2026-12-15）”。

1. 每种液体成品有自己的散装流体（灌装前最后一种流体，ID 同成品），一律按 250 mB 灌装；果冻与能量胶只做物品（foods/21 开头与 §5.4，foods/22 §3.1–3.5）
2. 果汁与绿茶饮料的抗坏血酸改作品质添加剂（果汁从 T1 起）；果味饮料与果味冲剂仍为必需输入（foods/21 §2、§3.11、§3.13、§4.4）
3. 冲突照建议：白酒与陈醋共用白酒酒醅；柠檬水不加柠檬酸；绿茶饮料用抹茶浸提；焦糖布丁用现有焦糖浆；速溶咖啡用共用的一豆咖啡液；薄荷与椒样薄荷移出草本组标签（foods/21 §1.4、§3.1、§4.4、§4.8，foods/22 §2.3、§3.5，foods/10 §3.5，additives/08 B 节）
4. 设备照建议：M06 加第二个催化剂格（甜米酒）；玉米片为 R19 调配（品质）+ R22 蒸（最低 T2，不加压）；液体干燥成粉一律普通 R07、最早 T2、品质不减档；不写 M04 配方；起泡酒另给 M19 罐式（葡萄酒 1,000 mB + 二氧化碳 250 mB）（machines/03 §3，foods/21 开头，foods/22 §2.1、§2.8、§3.11）
5. 可选输入：品质栏里的添加剂（香精、着色剂、焦糖色、乳化剂、味精）作品质添加剂，其余可选输入删去；没写数量的物品 ×1、流体 250 mB（酸 100 mB）；伏特加的精馏按 92.4% 来源纯度。副产物不删，另设一个可堆肥的通用果渣与一个通用残渣（foods/21、foods/22 各卡片）
6. 塑料袋装的小食按卡片堆叠 16；调味茶包 1 个滤纸袋出 4 包照卡片（foods/22 §3.9–3.15）
7. 变体照建议：水果果冻的果汁收一个流体标签；大麦麦芽进 `enzymes/malt`；删去奶粉冲的奶茶、杏仁露、大豆蛋白版蛋白粉；保留直接发酵的苹果酒；干酵母进 `cultures/yeast`（foods/21 §4.5、§4.10、§5.2，foods/22 §2.5、§3.1、§3.17，foods/08 §4.1）
8. 调味茶包加一条冲泡配方（茶包 + 热水 → 茶汤），草拟后待审（foods/22 §3.15，见“待审”）
9. 命名在最后一次确认（见“待审”）

I52 的后续（同日答复）：用玉米糖浆的糖果另给葡萄糖浆一条低档做法（草拟、待审）；雅致放射毛霉加一条只出菌种的 R18 曲盘配方，曲房的自然长霉保留；口香糖的注释只写进 JEI 信息页与手册（I54），不加 Tooltip 行；I52 的命名同在最后一次确认。

## 实现记录（2026-12-15）

- 配方（`content.recipes.food`）：饮料 `Beverages`（`food/beverages/…`）、特殊膳食 `SpecialDiets`（`food/special_dietary/…`）、酒类 `AlcoholicDrinks`（`food/alcoholic/…`）、其他类 `OtherFoods`（`food/other/…`），共用中间体加进 `Intermediates`，酒心巧克力在 `Confectionery`。新写设备配方 260 条（饮料 98、酒类 64、其他 71、特殊膳食 11、中间体 9、酒心巧克力 4、葡萄糖浆 2、曲盘 1），工作台配方 79 条，原版营火、熔炉、烟熏炉的桥接 3 条（焙炒咖啡豆）；联动生成器另为他模组机器写出 1.20.1 的 93 条、1.21.1 的 79 条，26.1.2 没有联动。删去 3 条旧配方（葡萄汁、柑橘汁由原汁直接装瓶的两条，陈醋的酒醅一步），旧配方另有 5 条改动（苹果原汁、浆果原汁、甜菜原汁的压榨加出果渣，陈醋的醋醅改收白酒酒醅，果酒蒸馏乙醇改收果酒类标签），其余零差异
- 液体成品（用户定第 1 条）：最后一步调配直接出成品的散装流体（`fout(<成品>)`），机器按 250 mB 灌装，工作台一桶灌 4 个容器、桶还回；要杀菌的先灌成“成品（封瓶）”或“成品（封罐）”再巴氏杀菌（锅，T0 起）或加压罐内灭菌（M53，T2）。共 44 种新的散装流体（forms.json）；气泡水倒出共用的碳酸水，葡萄酒倒出现有的葡萄酒（foods/08 §5）；珍珠奶茶带粉圆，没有散装形态
- 碳酸化（用户定第 4 条）：碳酸水与各汽水、苏打水、能量饮料、罐式起泡酒都写碳化模式加 `pressure("pressurized")`，只有 M19 吸收塔（T2）能做；汽水按卡片用糖浆 250 mB + 碳酸水 750 mB
- 蒸馏与陈酿：白酒、白兰地、威士忌、朗姆酒在 M08 的一次蒸馏模式；伏特加在 M22 的常压精馏模式，出乙醇 120 mB，来源纯度 92.4%（95% vol 折质量分数，用户定第 5 条）；三种陈酿酒在陶坛、发酵缸、发酵陈酿库加橡木桶（计次 64）；酒精发酵照现有黄酒、米醋、苹果酒一律密封
- M06（用户定第 4 条）：`WorkshopMachines.KOJI_ROOM` 的布局改为 2 个催化剂格，第一格“菌种”、第二格默认的“催化剂”（同 I47.5 的发酵缸）；槽位按角色存档（I47.5），旧存档不串位；甜米酒的米酒醪写米根霉与酿酒酵母两个催化剂，只有曲房能做（曲盘没有催化剂格）
- 冲突的处理（用户定第 3 条）：白酒酒醅 `baijiu_mash` 为共用物品，陈醋原来的酒醅一步删去、醋醅一步改收它；柠檬水去掉柠檬酸；茶汤 `black_tea_infusion` 由红茶或抹茶浸提（茶叶加水是茶多酚的提取），绿茶饮料与冰红茶都用它；焦糖布丁直接用第 1 批的焦糖浆 `caramel_syrup`；速溶咖啡用共用的一豆咖啡液
- 品质（用户定第 2、5 条）：果汁写“滋味和气味、色泽（抗坏血酸）、保存性（山梨酸钾）”；品质栏里的香精、着色剂、焦糖色、乳化剂、味精不再是输入；必需的乳化剂（罐装咖啡、核桃露）、焦糖色（可乐）仍是输入并在品质位上点名
- 副产物（用户定第 5 条）：果渣 `pomace`（苹果、浆果、甜菜、胡萝卜、西瓜压汁）可放进堆肥桶，概率 0.5（`Foods` 登记，1.21 起写进 `neoforge:compostables` 数据映射）；残渣 `residue`（酸梅汤、龟苓膏的滤渣，核桃浆、杏仁浆的滤渣）。葡萄、柑橘仍出葡萄皮渣、柑橘皮
- 标签：组标签 `foods/liqueur`（物品与流体）；流体标签 `fruit_wines`（果酒、苹果酒、浆果酒，乙醇蒸馏用；果酒加醋酸菌做食醋仍只认果酒）、`jelly_juices`（浆果原汁、柑橘原汁、苹果原汁）；`cultures/yeast` 加干酵母，`enzymes/malt` 加大麦麦芽；`materials/herbs` 去掉薄荷与椒样薄荷（`tools/export/world_sources.py`）。名称写进 [tag-names](../tag-names.md) 第 2 节
- 中间体（`tools/export/inputs/intermediates.json`）：物品 9 个（果渣、残渣、白酒酒醅、米酒醪、椰果菌膜、虾片干片、玉米片坯、米片坯、鲜酵母，贴图由 `fi.py art items` 照模板生成）；流体 59 种（共用 20 种：茶汤、咖啡液、碳酸水、麦汁、啤酒花麦汁、麦芽酒液、糖蜜酒液、红曲酒醪、新酒、三种原酒、两种浸提液、蜂蜜水、杏仁浆、龟苓膏汁、椰子水、胶原浆，与葡萄糖浆的酸解液；只属一种成品的 39 种）；Shift 描述写进 `material_descriptions.json`
- 成品形态（`tools/export/inputs/forms.json`）：本批 71 行，另给苹果酒加玻璃瓶；导出脚本允许带容器的成品按卡片写堆叠 16（塑料袋装的小食，用户定第 6 条；纸杯装的西瓜汁与柠檬水按卡片的“散装鲜品”）
- 半成品阶段名：新 27 个，沿用 9 个（封瓶、封罐、散装、料、生坯、干片、湿片、干坯、调温浆），见“待审”
- 焙炒咖啡豆原来没有配方（additives/08 C 节写“熔炉 / M17，同可可豆焙炒”），罐装咖啡、速溶咖啡因此做不出：照焙炒花生补一条 R23 焙炒（1 进 1 出，铁锅、熬煮灶、烤炉与原版营火、熔炉、烟熏炉）
- 锅巴的配料段（用户定（2026-12-16））：米片坯在 R20 压延一步拌入糖、盐、麦芽（卡片 foods/22 §3.13），这一步带品质规格；这是 foods/05 §5.1“压延、切条、成型是加工段”的例外，已写进 foods/05 §5.1（原为 [I39](I39-food-quality.md) 的待确认）。代码不按模式限制配料段，不用改
- 待确认答复后（2026-12-15，见“待确认（已答复）”）：六种成品加配料段、八种补装袋。设备配方新写 22 条（五条 R19 调配、速溶咖啡的干燥，八条散装与八条装袋），删去 8 条直接出成品的配方并改写速溶咖啡的散装一步；工作台配方新 11 条、删 2 条；黄酒的压榨一步改出生酒。中间体另加 5 种流体（共 73 种），沿用阶段名 `powder`
- 每份营养与代谢数据在 [I45](I45-food-nutrition-generation.md) 的 `batch7.json` 已有 69 条（调味茶包、胶原蛋白肠衣、干酵母不食用）；酒心巧克力补酒精 2.4 g。营养校验的警告由 47 条变为 48 条，多出的一条是酒心巧克力：卡片的碳水 59 g 已含酒精，再按酒精 7 kcal/g 加上后折 494 kcal/100 g（卡片 437），沿用卡片值

### 最早档次（2026-12-15 三节点数据生成）

三份 `build/reports/foodindustrial/food_tiers.md` 逐字节相同（可做出 298 种，缺料 32 种，尚无成品配方 0 种）。计入工作台、催化剂、副产档次、包装与模块的档次，不计设备本身的合成。

| 档次 | 饮料（34） | 特殊膳食（4） | 酒类（17） | 其他（17）与移入（1） |
| --- | --- | --- | --- | --- |
| T0 | 凉茶 | — | — | — |
| T1 | 苹果汁、浆果汁、甜菜汁、西瓜汁、葡萄汁、柑橘汁、柠檬水、酸梅汤、奶茶、珍珠奶茶、蜂蜜柠檬茶、姜茶 | — | 甜米酒、黄酒、白酒、啤酒、苹果酒、葡萄酒、起泡酒、蜂蜜酒、白兰地、威士忌、朗姆酒、青梅酒、薄荷利口酒、草本药酒、红曲酒 | 水果果冻、琼脂果冻、明胶果冻、杏仁豆腐、焦糖布丁、椰果、调味茶包 |
| T2 | 速溶咖啡、豆奶、核桃露 | 蛋白粉 | 浆果酒、伏特加 | 干酵母、酒心巧克力 |
| T3 | — | 能量胶 | — | 胶原蛋白肠衣；爆爆珠、马铃薯片、虾片、玉米片、爆米花、锅巴、膨化米饼（塑料袋） |
| T4 | 果味冲剂 | — | — | — |
| 单独安装做不出 | 胡萝卜汁、柠檬汽水、可乐、姜汁汽水、橙味汽水、苏打水、气泡水、运动饮料、能量饮料、果味饮料、罐装咖啡（铝罐）；维生素水、冰红茶、绿茶饮料、乳酸菌饮料、酸奶饮品、薄荷饮料（PET 瓶） | 婴儿米粉、代餐粉（预混料要锌） | — | 龟苓膏（马口铁罐） |

- T0：凉茶在锅里热水浸提草本。葡萄酒原为 T0（陶坛发酵的葡萄酒陈酿后在工作台灌装），加了配料段后由 M41 调配出料液，从 T1 起。果汁、柠檬水、奶茶等的 T1 来自 M02 压汁或 M41 调配出流体；酸梅汤要冰糖与 R03 滤渣；酒类的 T1 来自 M06（甜米酒、白酒酒醅）、M08 蒸馏、R03 压榨或过滤、食用级乙醇（T1）
- T2：豆奶、核桃露的加压罐内灭菌（M53）；速溶咖啡、蛋白粉、婴儿米粉的流体干燥（M17，用户定第 4 条）；浆果酒的焦亚硫酸钾；伏特加的活性炭（见待确认第 2 条）；干酵母的离心（M12）；酒心巧克力随巧克力。爆爆珠（海藻酸钠）、玉米片（M44）、膨化米饼（M39）不装袋时是 T2
- T3：能量胶与七种塑料袋装成品（爆爆珠、六种小食，用户定（2026-12-15）补装袋）的塑料袋；胶原蛋白肠衣的氨；T4：果味冲剂的抗坏血酸（必需，用户定第 2 条）
- 单独安装做不出：铝罐要他模组的铝锭（11 种），PET 瓶缺钴与银（6 种），龟苓膏要锡；婴儿米粉与代餐粉的维生素矿物质预混缺锌。报表“包装与预混料”一节假定外部原料可得：运动饮料 T1；胡萝卜汁、柠檬汽水、可乐、姜汁汽水、苏打水、气泡水、罐装咖啡、龟苓膏 T2；橙味汽水（日落黄）、冰红茶、绿茶饮料、乳酸菌饮料、酸奶饮品、薄荷饮料 T3；能量饮料（B 族预混）、维生素水、果味饮料 T4；婴儿米粉与代餐粉随预混料 T4
- 本批改动带来的其他档次变化（与 I52 的报表逐行对比）：葡萄糖浆 T4 → T1（酸法），硬糖、润喉糖、棒棒糖、明胶软糖、太妃糖、焦糖块、花生糖、冰糖葫芦 T4 → T1，奶糖 T4 → T3（奶粉），跳跳糖 T4 → T3（高压单元），口香糖在“包装与预混料”一节 T4 → T3；糟蛋 T1 → T0（麦汁在锅里糖化出酒糟）；由做不出变为可做的：咖啡酊 T1（焙炒咖啡豆）、折叠苹果香精 T2（苹果汁）、转化酶 T2 与鸟苷酸二钠、肌苷酸二钠 T4（啤酒联产的啤酒酵母）；果葡糖浆仍 T4（固定化异构酶）

## 待审（2026-12-15，一次确认）

> 2026-12-19 用户已确认[审定记录](../review-2026-12.md)第 2、3.2、5 节中本计划的事项按现状定稿。下列原文保留备查。

1. 名称：
   - 中间体物品：`pomace` 果渣 Pomace、`residue` 残渣 Residue、`baijiu_mash` 白酒酒醅 Baijiu Fermented Grains、`sweet_rice_mash` 米酒醪 Sweet Rice Mash、`nata_pellicle` 椰果菌膜 Nata Pellicle、`dried_shrimp_chips` 虾片干片 Dried Shrimp Chips、`corn_flake_base` 玉米片坯 Corn Flake Base、`rice_chip_base` 米片坯 Rice Chip Base、`fresh_yeast` 鲜酵母 Fresh Yeast
   - 共用流体：`black_tea_infusion` 茶汤 Tea Infusion、`coffee_extract` 咖啡液 Coffee Extract、`carbonated_water` 碳酸水 Carbonated Water、`wort` 麦汁 Wort、`hopped_wort` 啤酒花麦汁 Hopped Wort、`malt_wash` 麦芽酒液 Malt Wash、`molasses_wash` 糖蜜酒液 Molasses Wash、`red_yeast_mash` 红曲酒醪 Red Yeast Rice Mash、`new_make_spirit` 新酒 New-make Spirit、`raw_baijiu` 白酒原酒 Raw Baijiu、`raw_rum` 朗姆原酒 Raw Rum、`raw_brandy` 白兰地原酒 Raw Brandy、`mint_tincture` 薄荷浸提液 Mint Tincture、`herbal_tincture` 草本浸提液 Herbal Tincture、`honey_must` 蜂蜜水 Honey Must、`almond_slurry` 杏仁浆 Almond Slurry、`guilinggao_broth` 龟苓膏汁 Guilinggao Broth、`coconut_water` 椰子水 Coconut Water、`collagen_slurry` 胶原浆 Collagen Slurry、`glucose_syrup_acid_hydrolysate` 葡萄糖浆（酸解液）Glucose Syrup (Acid Hydrolysate)
   - 只属一种成品的流体（中文为“成品（阶段）”，英文同理）：`carrot_juice_raw` 胡萝卜汁（原汁）、`lemon_soda_syrup` 柠檬汽水（糖浆）、`cola_syrup` 可乐（糖浆）、`ginger_ale_infusion` 姜汁汽水（姜汁）、`ginger_ale_syrup` 姜汁汽水（糖浆）、`orange_soda_syrup` 橙味汽水（糖浆）、`soda_water_base` 苏打水（料液）、`energy_drink_base` 能量饮料（料液）、`mint_drink_infusion` 薄荷饮料（薄荷汤）、`sour_plum_drink_broth` 酸梅汤（汤液）、`instant_coffee_concentrate` 速溶咖啡（浓缩液）、`walnut_milk_slurry` 核桃露（核桃浆）、`probiotic_milk_drink_ferment` 乳酸菌饮料（发酵乳）、`energy_gel_mix` 能量胶（胶液）、`apple_wine_must`、`berry_wine_must` 苹果酒、浆果酒（发酵液）、`baijiu_aged` 白酒（陈酒）、`beer_raw` 啤酒（原酒）、`wine_aged` 葡萄酒（陈酿）、`sparkling_wine_base` 起泡酒（装瓶液）、`mead_young` 蜂蜜酒（新酒）、`brandy_aged`、`whisky_aged`、`rum_aged` 三种（陈酿）、`vodka_spirit` 伏特加（精制酒精）、`plum_wine_steep` 青梅酒（浸泡液）、`plum_wine_aged` 青梅酒（陈酿）、`fruit_jelly_mix`、`fruit_jelly_sol` 水果果冻（料液、溶胶液）、`agar_jelly_dessert_mix`、`agar_jelly_dessert_sol` 琼脂果冻（料液、溶胶液）、`gelatin_jelly_mix` 明胶果冻（料液）、`almond_tofu_mix`、`almond_tofu_sol` 杏仁豆腐（料液、溶胶液）、`herbal_jelly_clear`、`herbal_jelly_mix`、`herbal_jelly_paste` 龟苓膏（清汁、料液、糊化液）、`popping_boba_mix` 爆爆珠（料液）、`dry_yeast_broth` 干酵母（培养液）
   - 44 种成品的散装流体用成品的名称与 ID（forms.json 的颜色为草拟）
   - 标签：`foods/liqueur` 利口酒 Liqueurs（物品、流体）、`fruit_wines` 果酒类 Fruit Wines、`jelly_juices` 果冻用果汁 Juices for Jelly；`cultures/yeast` 酿酒酵母 Brewer's Yeast、`enzymes/malt` 麦芽 Malt 因加了第二种物品要表里的名称
   - 68 个中间体的 Shift 描述（`material_descriptions.json`）
   - 新阶段名 27 个（键 中文 English）：fruit_powder 果粉 Fruit Powder、cooked_pearls 熟粉圆 Cooked Pearls、rice_flakes 米片 Rice Flakes、rice_flour 米粉 Rice Flour、whey_powder 乳清粉 Whey Powder、bottle_fermenting 瓶内发酵 Bottle-fermenting、on_lees 带酒脚 On the Lees、pasteurized 杀菌后 Pasteurized、cooked_blank 熟坯 Cooked Blank、hardened 硬坯 Hardened Blank、raw_cubes 生块 Raw Cubes、candied_cubes 糖渍块 Candied Cubes、raw_slices 生片 Raw Slices、scalded_slices 烫片 Scalded Slices、soaked_slices 浸片 Soaked Slices、fried_slices 炸片 Fried Slices、cooked_grains 熟粒 Cooked Grains、conditioned_grains 调湿粒 Conditioned Grains、conditioned_corn 调湿玉米 Conditioned Corn、plain_puffed 素坯 Unseasoned、plain_cake 素饼 Unseasoned Cake、tea_blend 拼配茶 Tea Blend、acid_hide 酸皮 Acid-treated Hide、wet_tube 湿管 Wet Tube、set_tube 定形管 Set Tube、hollow_shell 空壳 Hollow Shell、filled 灌心 Filled Shell
   - 待确认答复后新加的流体（2026-12-15）：`huangjiu_raw` 黄酒（生酒）Huangjiu (Raw Wine)、`beer_bright` 啤酒（清酒液）Beer (Bright Beer)、`wine_mix` 葡萄酒（料液）Wine (Mix)、`plum_wine_filtrate` 青梅酒（滤液）Plum Wine (Filtrate)、`red_yeast_wine_raw` 红曲酒（生酒）Red Yeast Rice Wine (Raw Wine)，及其 Shift 描述
   - 按中文同名沿用的旧键：`powder` 粉（速溶咖啡的干燥产物）、`sealed` 封瓶（PET 瓶同用）、`canned` 封罐 Sealed Can（铝罐、玻璃罐、马口铁罐同用）、`bulk` 散装、`mix` 料、`blank` 生坯 Shaped（虾片、焦糖布丁）、`dry_flakes` 干片 Dried Flakes（马铃薯片）、`wet_flakes` 湿片 Wet Flakes（虾片）、`dried_blank` 干坯（锅巴）、`tempered` 调温浆（酒心巧克力）
2. 副产物两件（用户定第 5 条）：`pomace` 果渣 / Pomace，Shift“榨汁剩下的果渣，可放进堆肥桶”，堆肥概率 0.5（原版苹果 0.65、西瓜片 0.5、种子 0.3，取中）；`residue` 残渣 / Residue，Shift“滤汤或磨浆后剩下的渣”，不可堆肥。两者暂无下游配方
3. 调味茶包的冲泡（用户定第 8 条）：R04 浸提，调味茶包 ×4 + 水 1,000 mB → 茶汤 1,000 mB，加热（锅搅拌 8 次，T0 起；熬煮灶、萃取罐），出共用的茶汤，所以泡出的茶可以接着做冰红茶、奶茶、蜂蜜柠檬茶。依据：卡片 3.15 写“泡出的茶汤按 21 第 4 节的茶饮料取值”“浸提出茶汤的配方在 21 第 1.4 节”；4 包对 1 桶取“一包冲一杯（约 250 mL）”。茶包 4 包合 1/2 份红茶加 1/4 份薄荷，比红茶直接浸提（1 份红茶出 1 桶）省
4. 葡萄糖浆的低档做法（I52 后续）：酸法转化。R11 加热（熬煮灶、搅拌反应罐、高压反应釜，T1 起；锅不做）：淀粉 ×4 + 碳酸钙 ×1 + 水 1,000 mB + 硫酸 100 mB → 葡萄糖浆（酸解液）1,000 mB + 石膏 ×1（中和与滤除石膏并入）；R05 熬煮：酸解液 1,000 mB → 葡萄糖浆 500 mB（不经活性炭脱色）。依据：卡片 foods/09 §4.7 写“常见酸法糖浆 DE 42”；additives/04 的共用中间体表写葡萄糖“麦芽糖化（T1）、酸水解或酶法液化 + 糖化（T2–T4）”；Wikipedia《Glucose syrup》：1811 年 Kirchhoff 用加热与硫酸首次制得，早期糖浆用玉米淀粉酸水解，DE 42；《Scientific American》13(48):377（1858）：淀粉加 1%–2% 稀硫酸蒸煮 2–3 小时，用白垩或大理石粉中和后蒸发；US 269,779（1882）：硫酸法糖浆用石灰中和、过滤、骨炭脱色后蒸发，所含硫酸钙被视为缺点。取硫酸而不取现有的盐酸（`glucose_by_acid` 用盐酸，T2）是为了最低档：硫酸、碳酸钙、淀粉都从 T1 起。酸用 100 mB 照用户定第 5 条“酸 100 mB”与现有盐酸法的用量。结果：葡萄糖浆与十种糖果降到 T1–T3（见“最早档次”），酶法路线不变
5. 雅致放射毛霉的曲盘接种（I52 后续）：`manual/actinomucor`，R18 菌种操作，腐乳坯块（`salted_pehtze|cubes`）×4 → 雅致放射毛霉 ×1（来源 20%），48,000 tick，要求遮光（`sheltered`，同米曲霉的曲盘接种）；只有曲盘能做。环境条件取米曲霉的“遮光”是读法（卡片与用户答复没写）
6. 焙炒咖啡豆的配方（见实现记录）：R23 焙炒，咖啡生豆 ×1 → 焙炒咖啡豆 ×1，桥接原版营火、熔炉、烟熏炉
7. 实装时的读法：
   - 气泡水倒出共用的碳酸水（同一物质，同食用植物油之例），不另设散装流体；凉茶的草本浸提液就是凉茶的散装流体（卡片的“草本汤”只有凉茶用），不另设 `herbal_infusion`
   - 葡萄酒的陈酿流体灌装后仍倒出现有的葡萄酒（卡片定的散装形态），陈酿只在灌装前体现
   - 葡萄汁、柑橘汁照卡片走调配、灌装、杀菌，删去添加剂线由原汁直接装瓶的两条（I20 的“待审”写法）
   - 果汁压汁照现有 R02 配方（卡片写 R03），苹果、浆果、甜菜原汁的压榨加出果渣 ×1；胡萝卜汁用胡萝卜泥那一步煮好的熟胡萝卜（两步输入相同，卡片写水 250 mB，现有那步 500 mB）
   - 液体灌装一律 250 mB（卡片 360、240、125、32 mB），果冻、能量胶也是 250 mB 一份；焦糖布丁一罐 50 mB 焦糖浆 + 200 mB 蛋奶液（卡片 25 + 100）
   - 卡片没写条件的热水浸提：茶汤、咖啡液、凉茶照 foods/08 §4.5 的“热水浸提”要加热（锅 T0 起）；姜汁、薄荷汤、马铃薯片的浸泡不加热（陶坛能做）
   - 酒精发酵（啤酒、麦芽酒液、糖蜜酒液、红曲酒醪、果酒、葡萄酒、蜂蜜酒、瓶内二次发酵）照现有黄酒、米醋、苹果酒写密封；椰果与干酵母的培养写通气
   - 起泡酒瓶内法的酿酒酵母是消耗的输入（调配出流体只能在 M41、M21 做，它们没有催化剂格）；吐泥（R03）在浸提桶、固液分离机做，T1
   - 爆爆珠的氯化钙作催化剂，计次 16（同转化糖浆的柠檬酸）；R11 凝固不要求加热的（爆爆珠、肠衣的氨气固化）锅也能做
   - 补装袋的八种（待确认第 3 条）按第 6 批巧克力豆的比例 4 份散装装 1 袋，所以一批出 1 袋（卡片原写直接出 ×4）；袋装数是读法
   - 速溶咖啡的浓缩写普通熬煮（卡片“减压浓缩”没有写成条件）；R03 离心（鲜酵母）照卡片要离心转鼓（M12，T2）
   - 品质位：果汁的护色写抗坏血酸；甜菜汁写甜菜红；胡萝卜汁写 β-胡萝卜素；橙味汽水写日落黄、β-胡萝卜素；薄荷饮料写薄荷醇（滋味）与叶绿素铜钠盐（色泽）；酸奶饮品写果胶、明胶；苏打水、伏特加有配料段但没有品质项（只管纯度）
   - 成品的形态：西瓜汁、柠檬水是纸杯装的散装鲜品，堆叠 16；珍珠奶茶只做物品；酒心巧克力、胶原蛋白肠衣散装，堆叠 16

## 待确认（2026-12-15 已答复）

四处当日答复（用户定（2026-12-15）），已实装并写回卡片。

1. 品质栏有项目、步骤里没有配料段的卡片：加一步 R19 配料段，放卡片的品质位（括号里点名的照写）。黄酒：压榨出“黄酒（生酒）”`huangjiu_raw`，调配成散装黄酒（滋味和气味、保存性），料酒仍用散装黄酒；啤酒：过滤出“啤酒（清酒液）”`beer_bright`，调配成啤酒（滋味和气味、保存性）；葡萄酒：陈酿后调配成“葡萄酒（料液）”`wine_mix`（滋味和气味）再灌装，瓶子仍倒出现有的葡萄酒；青梅酒：过滤出“青梅酒（滤液）”`plum_wine_filtrate`，调配成青梅酒（滋味和气味）；红曲酒：压榨出“红曲酒（生酒）”`red_yeast_wine_raw`，调配成红曲酒（滋味和气味、色泽：红曲红素）；速溶咖啡：干燥出“速溶咖啡（粉）”，R19 调配成散装（滋味和气味、状态：抗结剂，工作台也能做）再装袋。六步都是 M41、M21 的调配（速溶咖啡另有工作台），唯一性检查无冲突。档次：葡萄酒 T0 → T1（调配出流体要 M41），其余不变（黄酒、啤酒、青梅酒、红曲酒 T1，速溶咖啡 T2）
2. 伏特加从 T2 起：接受，改卡片 2.12 的说明
3. 卡片形态写袋装、步骤里没有装袋的八种：补 R29 装袋，散装 ×4 + 袋 → 成品 ×1（同第 6 批巧克力豆的写法），原来直接出成品的一步改出“成品（散装）”。爆爆珠、马铃薯片、虾片、玉米片、爆米花、锅巴、膨化米饼用塑料袋，从 T3 起；干酵母用纸袋，仍 T2
4. 两个菌种的 R17 不给曲盘加催化剂格：甜米酒的米酒醪只在曲房做，T1 起（不改）

## 游戏内测试

用户进游戏时按下面分组检查（1.20.1 Forge 为主，NeoForge 两个节点抽查）。

- 曲房第二个催化剂格（用户定第 4 条）：M06 界面（或仓口窗口）有两个催化剂格，悬停分别为“菌种”“催化剂”；放蒸糯米 ×4、水、米根霉与酿酒酵母，24,000 tick 后得米酒醪 ×4，两菌种各扣 1 次；旧存档里的曲房内容不串位。通过：只放一种菌种不开工
- 果汁（用户定第 1、2 条）：螺旋压榨机压苹果 ×4 得苹果原汁 1,000 mB + 果渣 ×1；M41 调配（A 槽放抗坏血酸、山梨酸钾、香精）得苹果汁 1,000 mB；M52 或工作台（桶 + 4 个玻璃瓶）灌成“苹果汁（封瓶）”；锅里搅拌 8 次巴氏杀菌得苹果汁。通过：品质行随 A 槽变化；喝完还回玻璃瓶；倒出 250 mB 苹果汁流体
- 果渣：放进原版堆肥桶有一半的概率加一层；残渣不能堆肥
- 汽水与碳酸化（用户定第 4 条）：M19 碳化模式水 + 二氧化碳得碳酸水；可乐糖浆 250 mB + 碳酸水 750 mB 得可乐；浸提桶不接任何碳化配方。通过：铝罐要他模组铝锭（没装时 JEI 里铝罐配方不显示）
- 茶与咖啡：锅里红茶或抹茶加水搅拌得茶汤；咖啡生豆在熔炉、营火里烤成焙炒咖啡豆，再浸提成咖啡液；调味茶包 ×4 + 水在锅里泡成茶汤（用户定第 8 条）。通过：茶叶加水仍出茶多酚，不出茶汤
- 植物奶与罐头饮料：豆奶、核桃露、罐装咖啡、胡萝卜汁只在 M53 加压罐内灭菌；核桃浆出残渣
- 酒类：M08 蒸馏模式把白酒酒醅蒸成白酒原酒 + 酒糟；陶坛加橡木桶陈酿白兰地原酒，橡木桶扣 1 次；M22 常压精馏麦芽酒液得乙醇 120 mB；起泡酒瓶内法（M41 调配 → 灌瓶 → 陶坛密封发酵 → 浸提桶吐泥）与 M19 罐式两条都能出起泡酒。通过：喝酒后血液酒精浓度上升（I35）
- 白酒与陈醋共用酒醅（用户定第 3 条）：曲房里蒸高粱 ×4 + 大曲出白酒酒醅 ×4；陈醋的醋醅一步收白酒酒醅。通过：JEI 里陈醋不再有自己的酒醅一步
- 果冻与甜点（用户定第 1 条）：水果果冻料液熬成溶胶液，灌罐、杀菌、在陶坛里静置凝固（不要冷）；明胶果冻、焦糖布丁要冷却。通过：果冻不能倒出流体
- 小食（用户定第 6 条与待确认第 3 条）：马铃薯片、虾片、玉米片、爆米花、锅巴、膨化米饼、爆爆珠在 M52 或工作台由散装 ×4 + 塑料袋装成 ×1，干酵母装纸袋；六种小食堆叠 16；玉米片的蒸只在蒸煮油炸机组（T2）做；膨化米饼只在和面成型机组装挤压膨化段时做
- 配料段（待确认第 1 条）：黄酒、啤酒、葡萄酒、青梅酒、红曲酒在 M41 调配时 A 槽放香精、山梨酸钾（红曲酒另可放红曲红素）后品质行变化；速溶咖啡的粉在工作台或 M41 调配（抗结剂）；料酒仍用散装黄酒。通过：葡萄酒倒出的仍是葡萄酒流体
- 酒心巧克力（用户定，I52 移来）：巧克力 ×4 在糖果台调温，工作台用巧克力模浇壳，用包馅模灌薄荷利口酒或草本药酒 250 mB，再浇底得酒心巧克力 ×4。通过：堆叠 16；吃后血液酒精浓度略升（2.4 g）
- 葡萄糖浆的低档做法（待审第 4 条）：熬煮灶里淀粉 ×4 + 碳酸钙 + 水 + 硫酸 100 mB 得酸解液与石膏，再熬成葡萄糖浆 500 mB；硬糖等糖果在 T1 就能做
- 雅致放射毛霉（待审第 5 条）：曲盘上放腐乳坯块 ×4（遮光处），两天后得毛霉 ×1（来源 20%）
- 名称与贴图：9 个新中间体物品、59 种中间体流体与 44 种成品散装流体（桶、储罐）、27 个新阶段名的半成品名称正常，Shift 描述一句话

## 验证（2026-12-15）

- 待确认答复后（2026-12-15）重跑：三节点编译（主代码、测试、create05）、数据生成、各 163 项单元测试、`fi.py check`、`code_locations.py --check`、`plan.py check`、`gate.sh .`，全部通过（`fi.py check` 0 变 / 0 新 / 0 删，`gate.sh` 11 项通过，没有新的同输入配方对）；三个节点的 `food_tiers.md` 逐字节相同（可做出 298 种，缺料 32 种）
- 编译：`:1.20.1-forge:compileJava`、`compileTestJava`、`compileCreate05Java`，`:1.21.1-neoforge:compileJava`、`compileTestJava`，`:26.1.2-neoforge:compileJava`、`compileTestJava` 通过
- 数据生成：三个节点 `runData` 通过，配方检查（设备可执行、耗时为 4 的倍数、唯一性、标签名称、Shift 描述、半成品阶段名）无报错；新写的配方没有“同输入、按规则放行”的配对
- 生成数据：新增配方文件 1.20.1 435 个、1.21.1 421 个、26.1.2 342 个（差别全是联动），三节点各删去 3 个；另有流体的方块状态与模型、物品模型、116 个新标签、语言文件、注册顺序清单的新增行；1.21 起的堆肥数据映射加果渣；三个节点的 `food_tiers.md` 逐字节相同
- 单元测试：三个节点各 163 项通过（含 `ArchitectureTest`；界面布局测试加入两个催化剂格的 M06）
- `python tools/fi.py check`：0 changed、0 new、0 removed
- `python tools/restructure/code_locations.py --check`、`python docs/implementations/plan.py check`：通过
- `bash tools/restructure/gate.sh .`（提交 `versions/` 的生成数据后）：11 项全部通过（激活节点 1.20.1-forge；三节点编译、数据生成；数据生成后 `versions/` 无变化；三节点各 163 项测试）
