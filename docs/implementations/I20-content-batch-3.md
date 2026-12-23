# I20 第三批添加剂内容（79–139）

| 项 | 内容 |
| --- | --- |
| 状态 | 已完成 |
| 阶段 | E 内容 |
| 依赖 | I19、I17 |
| 原文档 | [additives/14](../additives/14-batch-3.md)、[additives/05 §F](../additives/05-processes.md)、[additives/09](../additives/09-chemical-formulas.md) |
| 节点 | 1.20.1-forge、1.21.1-neoforge、26.1.2-neoforge |
| 代码位置 | `content.recipes.additive`、`content.recipes.chemical`（数据生成）；2026-12-02 重做后的包名 |

> 2026-11-10：[additives/07](../additives/07-manual-crafting.md) 的 T0 手工链（本批 96、107、136、137 号）已在 [I12](I12-t0-manual-devices.md) 实装，本计划只做 T1 起的路线；101 木瓜乳汁暂不做。
>
> 纯度模型已改为 v2（2026-11-04）：本计划中与 [I28](I28-purity-model-v2.md) 冲突的条目以 I28 为准。
>
> 2026-11-05 设计调整（以原文档为准）：
> - 79–84 每种色素的铝色淀是单独物品（`tartrazine_lake` 等，P71），界限见 [additives/10 §1.5](../additives/10-purity-jei-ae2.md)；清单已加 ID。
> - 94–106 的酶不带纯度（现实按酶活计价），粗酶与精制酶是同一物品（[additives/10 §1.1](../additives/10-purity-jei-ae2.md)）。
> - 96 的酶源为大麦麦芽 `enzymes/barley_malt`，大麦按 [additives/08 §来源规则](../additives/08-raw-materials.md) 归作物类（2026-11-18，问题 21）；小麦麦芽 `enzymes/malt` 只作 T1 糖化（[additives/08 §C 菌种与酶](../additives/08-raw-materials.md)）。101 的木瓜乳汁不带纯度。
> - 105 A 用的皱胃 `materials/abomasum` 由实体掉落给出（2026-11-18，11 问题 69）；表 C.3 第 39 项（大肠杆菌来源）由工程菌（凝乳酶）覆盖，属第四批（[additives/15 §F 酶制剂（374–423）](../additives/15-batch-4.md)）。
> - 107 A 的鱼肝油、108 的羊毛脂、137 的松脂与松香是多组分混合物，不带纯度。
> - 117 的乙二胺四乙酸按第四批 281：A 氰甲基化为可选路线、照常注册（不设配置项禁用，2026-11-05），B 氯乙酸法；第四批暂无实装计划，这条中间体路线在本计划先做。
> - 138 蜡最早 T0（蜂蜡手工熔炼），清单已改。
> - 不带纯度的物料（2026-11-05，[additives/10 §1.1](../additives/10-purity-jei-ae2.md)）：酶与酶源（麦芽、大麦麦芽、木瓜乳汁等）、蒸馏水、多组分混合物（苦卤、灰、碱液、硝水、发酵液、天然油脂、松脂、焦油、原油等）。这些物料的产出不写 `Purity`，配方不对它们设门槛，它们也不参与起点纯度；输入全部不带纯度时产物按来源方式取值。

## 目标

第三批 61 项可做，芳烃精细合成与四份专项名单落地。

## 范围

- 做：合成色素、高倍甜味剂、合成抗氧化剂、酶制剂、营养强化剂、香料、胶基

## 清单

| 编号 | 名称 | 最早阶段 | 物料 ID（09） | 路线（原文档） | 状态 |
| --- | --- | --- | --- | --- | --- |
| 79 | 柠檬黄 | T3 | `tartrazine`、`tartrazine_lake` | [additives/14 §A 合成色素（79–84）](../additives/14-batch-3.md) | 已完成 |
| 80 | 日落黄 | T3 | `sunset_yellow`、`sunset_yellow_lake` | [additives/14 §A 合成色素（79–84）](../additives/14-batch-3.md) | 已完成 |
| 81 | 胭脂红 | T3 | `ponceau_4r`、`ponceau_4r_lake` | [additives/14 §A 合成色素（79–84）](../additives/14-batch-3.md) | 已完成 |
| 82 | 诱惑红 | T3 | `allura_red`、`allura_red_lake` | [additives/14 §A 合成色素（79–84）](../additives/14-batch-3.md) | 已完成 |
| 83 | 亮蓝 | T3 | `brilliant_blue`、`brilliant_blue_lake` | [additives/14 §A 合成色素（79–84）](../additives/14-batch-3.md) | 已完成 |
| 84 | 靛蓝 | T1 / T3 | `indigo_carmine`、`indigo_carmine_lake` | [additives/14 §A 合成色素（79–84）](../additives/14-batch-3.md) | 已完成 |
| 85 | 天门冬酰苯丙氨酸甲酯（阿斯巴甜） | T4 | `aspartame` | [additives/14 §B 高倍甜味剂（85–89）](../additives/14-batch-3.md) | 已完成 |
| 86 | 乙酰磺胺酸钾（安赛蜜） | T3 | `acesulfame_potassium` | [additives/14 §B 高倍甜味剂（85–89）](../additives/14-batch-3.md) | 已完成 |
| 87 | 三氯蔗糖 | T4 | `sucralose` | [additives/14 §B 高倍甜味剂（85–89）](../additives/14-batch-3.md) | 已完成 |
| 88 | 纽甜 | T4 | `neotame` | [additives/14 §B 高倍甜味剂（85–89）](../additives/14-batch-3.md) | 已完成 |
| 89 | 环己基氨基磺酸钠（甜蜜素） | T3 | `sodium_cyclamate` | [additives/14 §B 高倍甜味剂（85–89）](../additives/14-batch-3.md) | 已完成 |
| 90 | 二丁基羟基甲苯 | T3 | `bht` | [additives/14 §C 合成抗氧化剂（90–93）](../additives/14-batch-3.md) | 已完成 |
| 91 | 丁基羟基茴香醚 | T3 | `bha` | [additives/14 §C 合成抗氧化剂（90–93）](../additives/14-batch-3.md) | 已完成 |
| 92 | 特丁基对苯二酚 | T3 | `tbhq` | [additives/14 §C 合成抗氧化剂（90–93）](../additives/14-batch-3.md) | 已完成 |
| 93 | 没食子酸丙酯 | T2 | `propyl_gallate` | [additives/14 §C 合成抗氧化剂（90–93）](../additives/14-batch-3.md) | 已完成 |
| 94 | α-淀粉酶 | T4 | — | [additives/14 §D 酶制剂（94–106）](../additives/14-batch-3.md) | 已完成 |
| 95 | 葡萄糖淀粉酶 | T4 | — | [additives/14 §D 酶制剂（94–106）](../additives/14-batch-3.md) | 已完成 |
| 96 | β-淀粉酶 | T1 | —（酶，不带纯度；酶源 `enzymes/barley_malt`） | [additives/14 §D 酶制剂（94–106）](../additives/14-batch-3.md) | 已完成 |
| 97 | 普鲁兰酶 | T4 | — | [additives/14 §D 酶制剂（94–106）](../additives/14-batch-3.md) | 已完成 |
| 98 | 葡萄糖氧化酶 | T4 | — | [additives/14 §D 酶制剂（94–106）](../additives/14-batch-3.md) | 已完成 |
| 99 | 果胶酶 | T4 | — | [additives/14 §D 酶制剂（94–106）](../additives/14-batch-3.md) | 已完成 |
| 100 | 纤维素酶 | T4 | — | [additives/14 §D 酶制剂（94–106）](../additives/14-batch-3.md) | 已完成 |
| 101 | 蛋白酶（木瓜蛋白酶、菠萝蛋白酶） | T1 | — | [additives/14 §D 酶制剂（94–106）](../additives/14-batch-3.md) | 已完成 |
| 102 | 脂肪酶 | T4 | — | [additives/14 §D 酶制剂（94–106）](../additives/14-batch-3.md) | 已完成 |
| 103 | 乳糖酶 | T4 | — | [additives/14 §D 酶制剂（94–106）](../additives/14-batch-3.md) | 已完成 |
| 104 | 谷氨酰胺转氨酶 | T4 | — | [additives/14 §D 酶制剂（94–106）](../additives/14-batch-3.md) | 已完成 |
| 105 | 凝乳酶 | T1 / T4 | — | [additives/14 §D 酶制剂（94–106）](../additives/14-batch-3.md) | 已完成 |
| 106 | 转化酶（蔗糖酶） | T2 | — | [additives/14 §D 酶制剂（94–106）](../additives/14-batch-3.md) | 已完成 |
| 107 | 维生素 A 乙酸酯 | T1 / T4 | `retinyl_acetate` | [additives/14 §E 营养强化剂（107–121）](../additives/14-batch-3.md) | 已完成 |
| 108 | 维生素 D3 | T4 | `cholecalciferol` | [additives/14 §E 营养强化剂（107–121）](../additives/14-batch-3.md) | 已完成 |
| 109 | 盐酸硫胺（维生素 B1） | T4 | `thiamine_hydrochloride` | [additives/14 §E 营养强化剂（107–121）](../additives/14-batch-3.md) | 已完成 |
| 110 | 烟酰胺 / 烟酸 | T4 | `nicotinamide` | [additives/14 §E 营养强化剂（107–121）](../additives/14-batch-3.md) | 已完成 |
| 111 | 叶酸 | T4 | `folic_acid` | [additives/14 §E 营养强化剂（107–121）](../additives/14-batch-3.md) | 已完成 |
| 112 | 碳酸钙（轻质） | T2 | `calcium_carbonate` | [additives/14 §E 营养强化剂（107–121）](../additives/14-batch-3.md) | 已完成 |
| 113 | 葡萄糖酸钙 | T3 | `calcium_gluconate` | [additives/14 §E 营养强化剂（107–121）](../additives/14-batch-3.md) | 已完成 |
| 114 | 乳酸钙 | T2 | `calcium_lactate` | [additives/14 §E 营养强化剂（107–121）](../additives/14-batch-3.md) | 已完成 |
| 115 | 硫酸亚铁 | T1 | `ferrous_sulfate` | [additives/14 §E 营养强化剂（107–121）](../additives/14-batch-3.md) | 已完成 |
| 116 | 焦磷酸铁 | T3 | `ferric_pyrophosphate` | [additives/14 §E 营养强化剂（107–121）](../additives/14-batch-3.md) | 已完成 |
| 117 | 乙二胺四乙酸铁钠 | T4 | `sodium_iron_edta` | [additives/14 §E 营养强化剂（107–121）](../additives/14-batch-3.md) | 已完成 |
| 118 | 硫酸锌 / 葡萄糖酸锌 | T2 / T3 | `zinc_sulfate` | [additives/14 §E 营养强化剂（107–121）](../additives/14-batch-3.md) | 已完成 |
| 119 | 碘酸钾 | T3 | `potassium_iodate` | [additives/14 §E 营养强化剂（107–121）](../additives/14-batch-3.md) | 已完成 |
| 120 | 牛磺酸 | T3 | `taurine` | [additives/14 §E 营养强化剂（107–121）](../additives/14-batch-3.md) | 已完成 |
| 121 | 二十二碳六烯酸 | T4 | `dha` | [additives/14 §E 营养强化剂（107–121）](../additives/14-batch-3.md) | 已完成 |
| 122 | 乙基香兰素 | T3 | `ethyl_vanillin` | [additives/14 §F 食品用香料（122–133）](../additives/14-batch-3.md) | 已完成 |
| 123 | 麦芽酚 | T2 | `maltol` | [additives/14 §F 食品用香料（122–133）](../additives/14-batch-3.md) | 已完成 |
| 124 | 乙基麦芽酚 | T4 | `ethyl_maltol` | [additives/14 §F 食品用香料（122–133）](../additives/14-batch-3.md) | 已完成 |
| 125 | 柠檬醛 | T1 | `citral` | [additives/14 §F 食品用香料（122–133）](../additives/14-batch-3.md) | 已完成 |
| 126 | 肉桂醛 | T1 / T3 | `cinnamaldehyde` | [additives/14 §F 食品用香料（122–133）](../additives/14-batch-3.md) | 已完成 |
| 127 | 苯甲醛 | T2 / T3 | `benzaldehyde` | [additives/14 §F 食品用香料（122–133）](../additives/14-batch-3.md) | 已完成 |
| 128 | 乙酸异戊酯 | T2 | `isoamyl_acetate` | [additives/14 §F 食品用香料（122–133）](../additives/14-batch-3.md) | 已完成 |
| 129 | 丁酸乙酯 | T2 | `ethyl_butyrate` | [additives/14 §F 食品用香料（122–133）](../additives/14-batch-3.md) | 已完成 |
| 130 | γ-癸内酯 | T4 | `gamma_decalactone` | [additives/14 §F 食品用香料（122–133）](../additives/14-batch-3.md) | 已完成 |
| 131 | 呋喃酮（4-羟基-2,5-二甲基-3(2H)-呋喃酮） | T2 | — | [additives/14 §F 食品用香料（122–133）](../additives/14-batch-3.md) | 已完成 |
| 132 | 2,3,5-三甲基吡嗪 | T3 | `trimethylpyrazine` | [additives/14 §F 食品用香料（122–133）](../additives/14-batch-3.md) | 已完成 |
| 133 | d-香芹酮 | T1 / T3 | `d_carvone` | [additives/14 §F 食品用香料（122–133）](../additives/14-batch-3.md) | 已完成 |
| 134 | 聚乙酸乙烯酯 | T3 | `polyvinyl_acetate` | [additives/14 §G 胶基（134–139）](../additives/14-batch-3.md) | 已完成 |
| 135 | 聚异丁烯 | T3 | `polyisobutylene` | [additives/14 §G 胶基（134–139）](../additives/14-batch-3.md) | 已完成 |
| 136 | 天然橡胶 | T1 | `natural_rubber` | [additives/14 §G 胶基（134–139）](../additives/14-batch-3.md) | 已完成 |
| 137 | 松香甘油酯 | T2 | `rosin_glycerol_ester` | [additives/14 §G 胶基（134–139）](../additives/14-batch-3.md) | 已完成 |
| 138 | 蜡 | T0 / T3 | — | [additives/14 §G 胶基（134–139）](../additives/14-batch-3.md) | 已完成 |
| 139 | 胶基与口香糖 | T3 | — | [additives/14 §G 胶基（134–139）](../additives/14-batch-3.md) | 已完成 |

物料 ID 为“—”的项还没有在 09 中登记（添加剂本身的化学式见 [additives/02](../additives/02-gb2760-additive-list.md)），在 I05 中补登后填入。

## 每一项的通用步骤

1. 物料：按 09 注册物品或流体（I05），名称按文本规范（I04），标签按 08（I06）。
2. 配方：按路线逐条写入数据生成；配方类型与设备按 [machines/01 §2](../machines/01-recipe-types.md)，T0 工序写 `manual.purity`（[additives/10 §2.1](../additives/10-purity-jei-ae2.md)）。
3. 门槛：需要纯度的输入写纯度原料（[additives/10 §4](../additives/10-purity-jei-ae2.md)）。
4. 检查：JEI 可见、最早阶段能做出、化学式与 09 一致。

## 验收

- [x] 清单中每一项在“最早阶段”的设备上能做出，并能沿路线升级到最终阶段
- [x] 数据生成检查全部通过（时长为 4 的倍数、每条配方至少一台设备可执行、带纯度的产出写入纯度、不带纯度的物料不写纯度也不设门槛）
- [x] 三个节点的数据生成输出无报错
- [x] 营养强化剂逐项对照 GB 14880 现行版本后再实装（[additives/14 §E 营养强化剂（107–121）](../additives/14-batch-3.md)）

## 实现记录

- 代码：`content.batch3.Batch3Recipes`（约 150 条：芳烃链（硝化、还原、磺化、重氮化、碱熔）、79–84 合成色素与六种铝色淀、85–89 高倍甜味剂、90–93 合成抗氧化剂、94–106 酶、107–121 营养强化剂、122–133 香料、134–139 胶基）；酶的发酵按菌种与培养基区分（同一菌种不同培养基得不同的酶）
- 物料补登（09、08）：2-萘磺酸、d-柠檬烯；酶 10 种：葡萄糖氧化酶、果胶酶、纤维素酶、木瓜蛋白酶、菠萝蛋白酶、脂肪酶、乳糖酶、谷氨酰胺转氨酶、凝乳酶、转化酶
- 铝色淀：色素 ×1 + 新制氢氧化铝 ×2 → 色淀 ×1，纯度为色素的三分之一（劣化 67%，起点只取色素）
- 没有中间体物料的多步合成合并为一步（吡唑啉酮、甲氧基甲苯胺磺酸、维生素 B1 的两环（2026-12-16 起只合并嘧啶环，噻唑环用第五批现成的 S0727）、叶酸的三组分、乙基麦芽酚、d-香芹酮的亚硝酰氯与肟），写在源码注释
- 过氧化氢由电解硫酸（过硫酸盐法）得到，供对苯二酚与 54 B；二氧化锰与高锰酸钾的矿源软锰矿石按 [additives/08 §来源规则](../additives/08-raw-materials.md) 归矿类（2026-11-18，问题 21），相应路线另给替代
- 验证：三个节点数据生成与单元测试通过；报表最早档次与 14 一致的：80–83 T3、85 T4、86 T3、88 T4、89–92 T3、94、95、97–100、102–104 T4、96、101、105 T1、106 T2、110 T4、112 T2、113 T3、115 T1、116 T3、119、120 T3、121 T4、122 T3、125、126 T1、127 T2、130 T4、131 T2、133 T3、134、135 T3、136 T0、138 T1、139 T3
- 与 14 不同的：79 柠檬黄、84 靛蓝 T2（铁粉还原苯胺在 T2 搅拌反应罐即可）；87 三氯蔗糖、109 硫胺素、111 叶酸、117 乙二胺四乙酸铁钠、124 乙基麦芽酚 T3（14 为 T4：T4 没有做液相反应的机器，见实现约定）；93 没食子酸丙酯、128 乙酸异戊酯 T3（正丙醇、异戊醇要精馏塔从乙醇分出杂醇油）；107 维生素 A 乙酸酯 T3（鱼肝油分子蒸馏；14 的 T1 是鱼肝油本身）；114 乳酸钙、118 硫酸锌、123 麦芽酚 T1（熬煮灶、土窑即可，14 为 T2）；129 丁酸乙酯 T4（丁酸梭菌要在菌种工作台分离）；132 三甲基吡嗪 T2（美拉德路线）；137 松香甘油酯 T3（250 °C 级要高温，搅拌反应罐只到加热）
- 游戏内抽查与 I18 一起做，见 [I18 实现记录](I18-content-batch-1.md)
- 2026-11-12 审定（11 问题 43）：2-萘酚拆成两条：萘磺酸 1 件 + 氢氧化钠 3 件在回转窑碱熔出 `sodium_2_naphtholate` 与亚硫酸钠各 1 件；萘酚钠 2 件 + 水 1 桶 + 硫酸 1 桶在 M14 酸化出 2-萘酚 2 件与硫酸钠 1 件（T2）。酶的英文名按 IUBMB 推荐名改了五种（Triacylglycerol Lipase、β-Galactosidase、Protein-Glutamine γ-Glutamyltransferase、Fruit Bromelain、β-Fructofuranosidase，常用名在括号里），其余五种不变，08 酶表下注明

## 2026-11-12 审定（11 问题 43）

设计侧审完本计划的待审三条（[additives/11 问题 43](../additives/11-roadmap.md)）。照准的：实现约定、配方数值、Naphthalene-2-sulfonic Acid 与 d-Limonene 两个英文名。要改的：

- [x] 2-萘酚的碱熔按 11 问题 42 拆成两条：M20 碱熔出 `sodium_2_naphtholate`，M14 水溶、硫酸酸化出 2-萘酚（[additives/14](../additives/14-batch-3.md) 第 80 号已改，与 [I31](I31-content-batch-5.md) 同一处理）
- [x] 十种酶的英文名按国际生化学会（IUBMB）推荐名核对一遍（[additives/08 §C 菌种与酶](../additives/08-raw-materials.md) 的酶表）
- [x] 合并为一步的合成、酶的培养基、铝色淀的配比：设计侧下一轮对照源码核对。2026-12-16 云端对照了一遍（见下面“设计侧对照”一节），有 9 处设计与源码不一致或设计没写；同日用户逐条定（[待审汇总 2.7](../review-2026-12.md#27-第三批的设计与源码不一致处i20-设计侧对照2026-12-16)）：4 条配方改源码，其余照现状写进设计，已实装（云端分支 `work/i20`）
- [x] 铝色淀的染料含量按对应国标取值：2026-12-15 对照，现行做法与国标相符，不用改（见下节）

### 设计侧对照（2026-12-16，云端）

对照的设计：[additives/14](../additives/14-batch-3.md) A、D、E、F 各节，[additives/04 §实现约定](../additives/04-production-routes.md)（“合并步骤”“T4 化学合成”两条），[additives/05](../additives/05-processes.md) P71，[additives/08](../additives/08-raw-materials.md) 的菌种与酶表，[additives/09](../additives/09-chemical-formulas.md) 的中间体，[additives/10 §1.5](../additives/10-purity-jei-ae2.md)，[additives/15](../additives/15-batch-4.md) F 节，[additives/19](../additives/19-batch-5-synthetic-flavors.md) S0224、S0727。对照的源码：`content.recipes.additive` 的 `Colorants`（79–84 与六种铝色淀）、`Vitamins`（109、111）、`Flavorings`（122、124、133）、`Enzymes`（94–106 与本批新增的四种酶），`content.recipes.chemical.Aromatics`（新制氢氧化铝、肼基苯磺酸），`content.recipes.flavor.FlavorManual`（S0224 B，原 133 B）；放得下的设备取数据生成报表 `slot_fit.md`。

照设计的（与 04“没有对应物料的中间状态合并到相邻步骤”相符）：

- 合并为一步的合成：79 吡唑啉酮羧酸的缩合与偶合合成一步（09 没有吡唑啉酮）；82 甲氧基甲苯胺磺酸的重氮化与偶合合成一步；111 叶酸的三组分（蝶啶、对氨基苯甲酸都不在 09）由谷氨酸、尿素、苯胺、二氧化碳一步缩合；124 乙基麦芽酚的格氏加成、氯化扩环、水解合成一步（糠醛由 08 指定的 `materials/hemicellulose` 桦木做）；122 邻乙氧基苯酚由苯酚一步得到；S0224 B（原 133 B）的加成、成肟、水解合成一步，亚硝酰氯现制现用（19 S0224）。标 T4 的 109、111、124 在 T3 高压反应釜做，照 04“T4 化学合成”
- 酶：94–106 的来源全部与 14 D 节、08 酶表一致（94 枯草与地衣两种芽孢杆菌，95、98、99 黑曲霉，97 嗜酸普鲁兰芽孢杆菌，100 李氏木霉，101 木瓜、菠萝压榨，102 米黑根毛霉，103 乳克鲁维酵母，104 茂原链轮丝菌，105 皱胃浸提与乳克鲁维酵母，106 啤酒酵母自溶浸提，96 麦芽浸提液硫酸铵盐析）；单宁酶用米曲霉（14 第 93 号）
- 铝色淀：新制氢氧化铝照 14 A 节的方程式（硫酸铝 1 + 碳酸钠 3 → 氢氧化铝 2 + 硫酸钠 3 + 二氧化碳 3,000 mB）；色淀的纯度是染料含量（09“以色素计”），食品级色素做出的色淀高于 10 §1.5 的界限（见下节）

设计与源码不一致或设计没写的 9 处，2026-12-16 用户逐条定，同日实装（配方见源码，设计已写回）：

| # | 项 | 原状（设计 / 源码） | 用户定（2026-12-16） | 做了什么 |
| --- | --- | --- | --- | --- |
| 1 | 82 诱惑红的重氮组分 | 09：4-氨基-5-甲氧基-2-甲基苯磺酸 C8H11NO4S，14 没写怎么来 / 间甲酚 + 硫酸 + 氨一步，间甲酚只有 7 个碳，缺甲氧基的来源 | 改源码：对甲酚 + 甲醇 | `additive/colorant/cresidine_sulfonic_acid`（`Colorants`）改为对甲酚 ×1 + 甲醇 1,000 mB + 硫酸 1,000 mB + 氨 1,000 mB → 甲氧基甲苯胺磺酸 ×1，仍一步、加热、耐腐蚀，配方不写档次（T1）；14 第 82 号写明 |
| 2 | 109 硫胺素的噻唑环 | 04：没有对应物料的中间状态才合并，第五批已有 5-羟乙基-4-甲基噻唑（S0727）/ 尿素、硫、乙醛、氨、盐酸一步 | 改源码：经噻唑，替换原配方 | `additive/vitamin/thiamine_hydrochloride`（`Vitamins`）改为 `hydroxyethyl_methylthiazole` 1,000 mB + 尿素 ×1 + 乙醛 1,000 mB + 氨 1,000 mB + 盐酸 1,000 mB → 盐酸硫胺 ×1，去掉硫；仍 T3、加热、来源 80%；14 第 109 号、09 噻唑的备注写明 |
| 3 | 133 d-香芹酮的原料 | 14：葛缕子、莳萝籽 / 葛缕籽油（N216）与莳萝草油（N205，全草） | 照现状写进设计 | 14 第 133 号、17 第 498 行改为莳萝草油；`Flavorings` 两处注释改正（“125, 126 A, 133 B”去掉 133 B；N205 是全草油） |
| 4 | 94–106 的培养基 | 14、08 只写菌种 / 每种酶一种培养基或诱导物 | 照现状写进设计 | 14 D 节加培养基表 |
| 5 | 天冬氨酸酶、腈水合酶、嗜热菌蛋白酶的菌种 | 14 没配对，15 第 382 号写嗜热菌蛋白酶出自嗜热脂肪地芽孢杆菌 / 大肠杆菌、谷氨酸棒杆菌、枯草芽孢杆菌 | 照现状写进设计，不加菌种 | 14 D 节培养基表与“新增菌种”一段；08 酶表与三个菌种的“用于”；15 第 382 号保留现实的菌种，加“本模组由枯草芽孢杆菌发酵” |
| 6 | 铝色淀的配比 | 14、05、09 都没写 / 色素 ×1 + 新制氢氧化铝 ×2 + 水 1,000 mB → 色淀 ×1，劣化 67%，起点只取色素 | 照现状写进设计 | 14 A 节“铝色淀”一条、05 P71 |
| 7 | 铝色淀的设备 | 05 P71：M14 + M12 / 一步 R11，洗涤干燥并入 | 照现状写进设计 | 05 P71 改为 R11 一步，M03 熬煮灶（T1）、M14、M23、M29（`slot_fit.md`） |

第四批（[I30](I30-content-batch-4.md) 的范围，记录见 I30 “2026-12-16 用户定”一节）：

| # | 酶 | 原状（15 F 节 / 源码） | 用户定（2026-12-16） | 做了什么 |
| --- | --- | --- | --- | --- |
| 8 | 382 蛋白酶（微生物）、384 单宁酶 A | 382 豆粕；384 A 单宁为诱导物、曲房后浸提、T1 / 382 豆渣；384 A 蒸麦 + 水一步，没有单宁，注释写 T2 | 382 照现状；384 A 加树皮作诱导物 | `additive/enzyme/tannase_koji` 改为蒸麦 ×4 + 树皮（`materials/tannin_source`）×1 + 水 1,000 mB，注释改为 T1；15 第 382、384 号写明豆渣代豆粕、树皮作单宁原料 |
| 9 | 413 天门冬酰胺酶、414 脱氨酶 | 413 马铃薯汁；414 啤酒酵母 / 413 马铃薯；414 面筋 | 413 照现状；414 改啤酒酵母 | `additive/enzyme/deaminase_from_aspergillus_oryzae` 的面筋 ×2 换成啤酒酵母（`materials/spent_yeast`）×2（414 只有这一条配方）；15 第 413、414 号写明 |

实装后的报表（三个节点相同，数据生成前后对比）：

- `slot_fit.md`：只变三行。甲氧基甲苯胺磺酸 0/3/0/1/0 → 1/3/0/1/0，仍只有 M14 搅拌反应罐放得下（熬煮灶没有耐腐蚀，改前也一样，所以实际最早仍是 T2）；盐酸硫胺 2/3/0/1/0 → 1/4/0/1/0，仍在 M23 高压反应釜；曲房单宁酶 1/1/1/1/0 → 2/1/1/1/0，曲房物品输入 2/2 正好放下。全部配方仍都有设备可执行
- `food_tiers.md`：8 行。盐酸硫胺 T3 → 做不出（缺 `materials/silver`），二苯乙醇酮（`benzoin`，配方用到盐酸硫胺）T3 → 做不出；原本就做不出的婴儿米粉、代餐粉、维生素矿物质预混（两行）、维生素水、2,3-十一碳二酮的缺项里多了银。原因：噻唑的上游环氧乙烷只有银催化剂一条路线，银只来自他模组（08 §B，问题 4、14）。装有提供银的模组时，环氧乙烷在 M27（T3）、噻唑 T2、硫胺素配方本身 T3，最早档次仍是 T3（按配方档次推算，报表不计可选模组）。不在报表行里、同样随之依赖银的：470 硝酸硫胺，用到盐酸硫胺的 2,5-十一烷二酮、(Z)-8-十一碳烯-2,5-二酮
- `purity_report.md`：只变一行，甲氧基甲苯胺磺酸 T3、T4 能达到的最高纯度 92.6% → 97.4%（配方不写纯度规则，按输入算；对甲酚是 K3 固体），仍达不到食品级（中间体，不影响诱惑红那一行）
- `coverage_report.md`、`integration_report.md`、`jei_counts.md`：不变
- 间甲酚仍有下游：第五批 S0113 2,5-二甲基苯酚、S0191 2-羟基-4-甲基苯甲醛、S1117 3,6-二甲基-2(3H)-苯并呋喃酮三条配方，本身也是烟熏香精的主香

#### 加后备银矿石后的报表（2026-12-16 晚，云端）

用户定保留经噻唑的路线、加后备银矿石（待审第 3 条）。报表把银矿石、它掉落的粗银和熔炉烧出的银锭算作本模组的来源，同后备硫矿石（`FoodTierSources`：报表不计可选模组，后备来源按启用算）。三个节点的报表相同。

- `food_tiers.md`，对照本轮之前（提交 bba4a547）：成品仍是可做出 298 种、缺料 32 种，没有行增减。68 行的档次变了，都在“成品线用到的非 T0 原料”一节：做不出 → T3 47 行（含盐酸硫胺、二苯乙醇酮、牛磺酸、吡嗪、覆盆子酮等）、做不出 → T4 8 行、做不出 → T2 2 行（香茅酸、香茅酸甲酯）、T4 → T3 11 行（苯乙醇、苯乙酸酯类等，改走银催化的环氧乙烷后低了一档）。另 137 行档次不变、缺项里去掉了银：成品 9 行（婴儿米粉、代餐粉只缺锌；冰红茶、绿茶饮料、乳酸菌饮料、酸奶饮品、薄荷饮料只缺钴；维生素水缺钴与锌；能量饮料缺铝等七种外部原料），“包装与预混料”10 行（PET 瓶只缺钴，维生素矿物质预混只缺锌），非 T0 原料 118 行。报表里不再有 `materials/silver`（本轮之前 194 处）
- 对照第一轮之前的 master（44ff4068）：66 行档次变了，即上面 68 行去掉盐酸硫胺、二苯乙醇酮（在 master 上就是 T3，现在又是 T3）；131 行只是缺项变了。也就是说，第一轮之前就有 64 种香料原料因环氧乙烷、甲醛等的银催化剂而单装做不出，这次一并有了来源
- `coverage_report.md`、`integration_report.md`、`jei_counts.md`、`slot_fit.md`、`purity_report.md`、`nutrition_report.md`：不变（熔炼配方是原版类别，不计入本模组的类别与配方数）
- `registry-order.txt`：方块 2,726 → 2,727（`silver_ore`），物品 4,637 → 4,640（`silver_ore`、`raw_silver`、`silver_ingot`），“矿物与原料”标签页 386 → 389，三个节点相同

### 铝色淀的染料含量与国标（2026-12-15 对照）

本模组的六种铝色淀（`content.recipes.additive.Colorants`）：色素 ×1 + 新制氢氧化铝 ×2 → 色淀 ×1，纯度规则“劣化 67%”，起点只取色素，即色淀含量 = 色素纯度 × 0.33（[additives/10 §2.1](../additives/10-purity-jei-ae2.md)，劣化不按设备档次加成，再按纯度刻度向下取）。色素达到食品级（柠檬黄、日落黄 ≥87%，其余 ≥85%，[additives/10 §1.4、§1.5](../additives/10-purity-jei-ae2.md)）时色淀约 28.7% 或 28.1%，实验室级色素（95%）约 31.4%，色素纯度 100% 时的上限约 33%。

| 色淀 | 现行国标 | 国标的含量要求 | 本模组食品级界限（additives/10 §1.5） | 食品级色素做出的色淀 |
| --- | --- | --- | --- | --- |
| 柠檬黄铝色淀 `tartrazine_lake` | GB 4481.2-2010（现行） | 柠檬黄 ≥10.0%（additives/10 §1.5 的记录） | 10% | 约 28.7%，达到 |
| 日落黄铝色淀 `sunset_yellow_lake` | GB 1886.224-2016（现行），代替 GB 6227.2-2005 | 符合声称；旧标准为 10.0% | 10% | 约 28.7%，达到 |
| 胭脂红铝色淀 `ponceau_4r_lake` | GB 1886.221-2016（现行），代替 GB 4480.2-2001 | 胭脂红（以钠盐计）符合声称；旧标准 ≥20.0%（以色酸计，折合钠盐 22.4%） | 22% | 约 28.1%，达到 |
| 诱惑红铝色淀 `allura_red_lake` | GB 1886.223-2016（现行），代替 GB 17511.2-2008 | 诱惑红符合声称 | 10% | 约 28.1%，达到 |
| 亮蓝铝色淀 `brilliant_blue_lake` | GB 1886.218-2016 | 符合声称（additives/10 §1.5 的记录） | 10% | 约 28.1%，达到 |
| 靛蓝铝色淀 `indigo_carmine_lake` | GB 1886.357-2022 | 符合声称（additives/10 §1.5 的记录；本次只查到标准的名称与范围） | 10% | 约 28.1%，达到 |

- 结论：约三分之一的染料含量高于全部国标的下限（10.0%；胭脂红铝色淀按被代替标准 20.0% 以色酸计），现行 2016、2022 版只要求符合声称，没有冲突。JECFA 的铝色淀通用规格也只要求含量在生产者声称的范围内；市售品如 FD&C Red No. 40 铝色淀低含量型 14%–17%、FD&C Yellow No. 6 铝色淀 36%–42%，本模组的 28%–33% 落在其间。
- 色淀按自身的染料含量定档，同国标的做法：色淀的食品级界限是 10%，色素纯度降到粗制（50%）做出的色淀约 16.5%，除胭脂红铝色淀（22%，此时为精制）外仍是食品级。保持现行规则，不让色淀的档位随色素的档位走（用户定（2026-12-15））。
- 本次核对的来源：GB 1886.223-2016 正文的理化指标表（[chemalink](https://www.chemalink.net/standard/download/73ccda2150f3b6c4.html)）；GB 1886.221-2016 英文版（[chinesestandard.net](https://www.chinesestandard.net/PDF/English.amp.aspx/GB1886.221-2016)，含量“符合附录 A.4 的声称值”，代替 GB 4480.2-2001）；GB 6227.2-2005 日落黄铝色淀（[chemalink](https://www.chemalink.net/standard/download/a39bbeefea19bfaf.html)，含量 10.0%）与 GB 6227.1-2010 日落黄 ≥87.0%（[chemalink](https://www.chemalink.net/standard/download/645186a6d29e0de7.html)）；GB 1886.224-2016 现行（[ChemLinked](https://food.chemlinked.com/database/view/310)）；GB 4481.2-2010 现行（[chinesestandard.net](https://www.chinesestandard.net/Related.aspx/GB4481.2-1994)）；GB 1886.357-2022 的名称与范围（[chinesestandard.net](https://www.chinesestandard.net/PDF-EN/GB1886.357-2022EN-P08P-H6686H-839927.pdf)）；JECFA《Aluminium lakes of colouring matters, general specifications》（[FAO](https://www.fao.org/fileadmin/user_upload/jecfa_additives/docs/monograph11/additive-013-m11.pdf)）；DyStar 的 [FD&C Red No. 40 Lake Low](https://www.dystar.com/?p=22397) 与 [FD&C Yellow No. 6 Aluminum Lake](https://www.dystar.com/fdc-regulated-lakes/fdc-yellow-no-6-aluminum-lake-36-42/)。GB 4481.2-2010 的 10.0%、GB 4480.2-2001 的 20.0% 与 GB 1886.218、1886.357 的“符合声称”沿用 additives/10 §1.5（2026-11-05）的记录，本次没有查到原文

## 2026-12-17 晚（用户定）：本批的四项与木瓜乳汁

- 101 木瓜蛋白酶：去掉“木瓜 ×4 压榨”，改为木瓜乳汁 1 桶干燥 → ×1（同 416 无花果蛋白酶）；乳汁由树上割取（[I44](I44-ingredient-sources.md)）。菠萝蛋白酶的压榨不变
- 124 糠醛：半纤维素酸水解多一个副产木质素 ×1；另加一条由半乳糖醛酸来的（半乳糖醛酸 ×1 + 硫酸 100 mB → 糠醛 1 桶 + 二氧化碳 1 桶，M14 加热 T2；C6H10O7 → C5H4O2 + CO2 + 3 H2O，水不写）
- 137 松香甘油酯：加松香酸一条（松香 ×2 + 乙醇 1 桶 + 盐酸 100 mB → 松香酸 ×1（来源 90%）+ 乙醇 800 mB，R06 加热 T2）与由它酯化的 `rosin_glycerol_ester_from_abietic_acid`（高温档，纯度沿用松香酸）；原来由松香的一条不变
- 94–106 表达载体：`expression_vector` 的培养基由琼脂换成琼脂糖，其余培养台配方仍用琼脂（用户同意改这一条）
- 取消登记：4-氨基-1-萘磺酸（81）、牛磺酸钠（120）、二氢三甲基吡嗪（132 B）、异丁烷（§C 上游）与酶制剂总物料 `enzymes`，相邻两步本来就合成一条配方，信息留在 [09 §不再登记的中间体](../additives/09-chemical-formulas.md)

## 待审（实现时拟定，请确认）

> 2026-12-19 用户已确认[审定记录](../review-2026-12.md)第 3.4、3.10 节中本计划的事项按现状定稿。下列原文保留备查。

2026-11-12 的三条已审定（11 问题 43），处理见上节。2026-12-16 实装用户定的 9 处时拟定的（汇总在[待审汇总 3.4](../review-2026-12.md#34-第三批设计侧对照的实装i20-待审)；第 3 条同日晚已定）：

1. 用量：82 对甲酚 ×1、甲醇 1,000 mB；109 噻唑 1,000 mB；384 A 树皮 ×1；414 啤酒酵母 ×2（与原来的面筋同数）。都照这几条配方原有的“1,000 mB / ×1”写法，产量不变
2. 109 的纯度：照旧写来源 80%，不指定起点。来源方式不看输入（[additives/10 §2.1](../additives/10-purity-jei-ae2.md)），噻唑的纯度不传给硫胺素，纯度框架也不要求写起点
3. 已定（2026-12-16 晚，用户）：109 保留经噻唑的路线，不加第二条路线；另加后备银矿石，只装本模组也有银（实装见 [I07](I07-worldgen-and-crops.md) 实现记录、[additives/08 §C](../additives/08-raw-materials.md)、[11 问题 14](../additives/11-roadmap.md)）。原问题：噻唑的上游环氧乙烷只有银催化剂一条路线，银原先只来自他模组，盐酸硫胺、硝酸硫胺、二苯乙醇酮等单装时做不出（报表见上节）。加银矿石后的报表见上节“加后备银矿石后的报表”
4. 82 的档次：配方照旧不写档次（T1），但耐腐蚀只有 M14 有，实际最早仍是 T2，与改前相同
5. 05 P71 的设备照 `slot_fit.md` 写成 M03 熬煮灶（T1）、M14、M23、M29；233 胭脂红色淀的配比不同，写“见 15”

- 2026-12-17 晚“既无产出也无使用的物料”一轮实装时拟定（请确认）：读法逐条在[审定页 3.10](../review-2026-12.md)，新文字在 4.9，命名与标签名在 5.12。

## 待定

- 合成色素混用限量已定不做校验（2026-11-12，[additives/11 §待定问题 11](../additives/11-roadmap.md)）
- 回转窑的“氯化”模式没有流体输入（I15 的槽位 FI0），三氯化铝改在 T3 高压反应釜里通氯气制得；是否给回转窑加流体仓口另议。2026-12-16 定（[additives/11 问题 82](../additives/11-roadmap.md)，用户同日批准）：回转窑不加流体输入、去掉氯化模式，三氯化铝改到 M27 流化床模式，实装见 [I56](I56-legacy-decisions.md)
- 维生素 A 乙酸酯的合成路线（β-紫罗兰酮链增长）没做，只做鱼肝油分子蒸馏 → 视黄醇 → 乙酰化。2026-12-16 定（[additives/11 问题 85](../additives/11-roadmap.md)，用户同日批准）：合成路线不做
- 98 葡萄糖氧化酶已能制得，13 号内酯的酶法氧化没加（现有发酵与电解路线）。2026-12-16 定（[additives/11 问题 86](../additives/11-roadmap.md)，用户同日批准）：加酶法配方，实装见 [I56](I56-legacy-decisions.md)
