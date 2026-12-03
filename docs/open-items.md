# 未完成事项（2026-12-02）

换方向前的汇总，回来时从这里找入口。各项的状态以原文档为准：实装计划看各计划的表头（索引在 [implementations/README](implementations/README.md)），贴图看 [texture-requirements](texture-requirements.md)。做完一项就从这里删掉。架构重做已全部完成（P0–P7，2026-12-02），记录见 [restructure-plan](restructure-plan.md)，现在的结构见 [ARCHITECTURE](../ARCHITECTURE.md) 与 [CONVENTIONS](../CONVENTIONS.md) 第 12 节。

## 一、等用户决定或操作

### 构建速度

实测见 [CONVENTIONS](../CONVENTIONS.md) 第 7 节 2026-11-26 的记录：慢在 Defender 实时防护，NeoForge 原地读生成资源、Stonecutter 不再复制资源两处已改。改了代码后三节点 `build` 仍要十几分钟，大头是 `jar` 和 `remapJar` 重写约 3.5 万个文件。

- 用户操作：管理员 PowerShell 加排除项，或把项目放到 Dev Drive：
  `Add-MpPreference -ExclusionPath 'C:\Users\Tony\Documents\EX\ForgeDev\FoodIndustrial','C:\Users\Tony\.gradle'`
- 待定：加不了排除项时，是否改 Forge 节点的打包流程（`remapJar` 只处理代码和手写资源，最后再装入生成资源；估计省约 7 分钟，jar 要进游戏重新验证）。

### 贴图

- I55 参考图 `I55_crops_bushes_trees_16x16.png` 第二行第 4 株对应哪种作物（`tools/art/reference/extras.py` 里留空）。
- [I33](implementations/I33-chemical-textures.md)：用户看核对页与游戏内效果（物品栏、JEI、储罐、放置的流体）。
- 已确认并完成（2026-11-27）：手摇柄、传动接口、模组手册暂不另画；流体模板已做成 16x 垂直帧条动画（配 `.mcmeta`）；全部 80 个灰度模板与全部 161 张非模板物品贴图已统一按 9 级光照脚本重绘并同步生成 1,851 个衍生贴图。

### 待审

- [I44](implementations/I44-ingredient-sources.md)“待审”一节共 10 项：生成清单数值、农民交易、种属的处理、灵猫与河狸、肢解掉落、燕根、龙涎香概率、矿层名称与分布、螺旋藻与盐藻的样本、鸭等的他模组标签名。I51 依赖 I44，开始第 5 批前要确认。
- [I35](implementations/I35-metabolism.md)：30 天缺乏这类长周期体验是否移入[最终验收测试](final-acceptance.md)。

## 二、贴图未完成

- 未重绘：香荚兰、石花菜、麒麟菜；橡胶木门两张（门面取出来不方正）；I55 参考图没画的 9 种作物。
- 用户定以后修：I55 灌木丛（参考图画成树叶方块）、蚝礁（参考图多了底座）。
- 参考图没画到的其余部分，以后按参考图风格另画：I44 的其余物种、界面、实体（灰度模板、流体动画与全部 161 张非模板物品贴图已于 2026-11-27 完成）。

## 三、已知的小问题

搬家演练时在日志里看到，搬家前就有，不影响游戏：

- 数据生成直接读 `src/main/resources`，那里的 `pack.mcmeta` 是打包时才展开的 `${packFormat}` 占位符，三个节点的数据生成日志都报 `Couldn't load filter metadata`。
- 开发测试方块（`dev_casing`、`dev_fermenter`、`dev_fuel_crystallizer`、`dev_multiblock`、`dev_reactor`、`platform_test`、`purity_test`、`purity_test_fluid` 及其桶）没有方块、物品与方块状态模型。
- 26.1.2 没有机械动力，`transmission_interface` 的模型缺贴图。

重做时看到的残留，不影响游戏：

- `python tools/fi.py reports no-source` 列出两种没有来源的物料：`premix_vitamin_mineral`、`premix_vitamin_b`（P5 前就有；报表只供参考）。
- 26.1.2 的数据生成日志多一行 INFO `Duplicate entries for existing Unindexable`：P5 起 `--existing` 给了两次（`src/main/resources`、`src/main/resources-tools`）。本模组的生成器不读已有文件，生成数据不变。
- 空桶对放下的海水源方块会取到本模组的海水桶（三个节点相同，2026-12-03 游戏内测试）。I43 的任务清单写“海水流体不再给桶交互”，代码注释只保证“海洋里的水用桶取是原版水”（海洋取水与发射器取水都是原版水桶，符合 I43）。不是重做带来的；是否要让海水源方块不能用桶取，待用户定。
- 1.20.1 的测试存档 `fitest` 引用了 NuclearCraft（维度 `nuclearcraft:custom_overworld` 与它的方块、物品），开发环境没有这个模组，进存档停在数据包错误的安全模式；云端测试改用平坦存档 `jadetest`。
- 1.21.1 的 JEI 标签页里先显示哪个标签，每次启动不一样（重做前就这样）。原因（2026-12-02 查明）：JEI 19 按 `Registry.getTagNames()` 的次序建标签页（`TagInfoRecipeMaker`），1.21.1 的 `MappedRegistry` 把标签存在 `IdentityHashMap` 里，次序随对象的身份哈希而变；1.20.1（JEI 15）是同样的写法，次序同样没有保证；26.1（JEI 29 从 `getTags()` 取，表按固定次序建成）不变。所有模组的标签都这样，不是本模组的代码。没有改：标签页不在 JEI 的 API 里（`mezz.jei.library` 的内部类），本模组要排序只能动 JEI 内部；建议接受，或向 JEI 提议按标签 ID 排序。
- 数据生成报表 `food_tiers.md` 的“经由”列取生成次序里第一条达到该档次的步骤，配方类的次序一变就换成同档次的另一条（P4 拆类时 3 行）。用户定（2026-12-02）先接受，以后再定是否改成与次序无关。
- `docs/implementations/I45` 正文的链接 `../../tools/foods/nutrition/README.md` 自 P5 起指向不存在的文件（现在是 `tools/export/nutrition/README.md`），`plan.py check` 因此报错；正文按规定不改，是否只改这个链接待定。
- 开发命令里还有字面量 `"foodindustrial"`（`DevCommands` 统计方块时的命名空间、`DevTestContent`、`DevMachineCommands`，多是 JSON、ID 与命令名）；P7 只改了 `ChemicalMachines`、`BioMachines`。

## 四、实装计划

| 计划 | 状态 | 剩下的 |
| --- | --- | --- |
| [I42](implementations/I42-food-machines-t2.md) T2 多方块机组 | 进行中 | 其余六台机组的成形与样例配方；1.21.1、26.1.2 实测；AE2 随 I54 |
| [I41](implementations/I41-food-machines-t1.md) 成品线 T1 设备 | 进行中 | 农夫乐事厨锅、砧板、煎锅随有配方的批次；传动接口驱动、漏斗与侧面配置的自动化；1.21.1、26.1.2 实测 |
| [I35](implementations/I35-metabolism.md) 代谢 | 进行中 | 三节点游戏内逐项实测、换维度、配置项、多人、JFR 分配采样 |
| [I44](implementations/I44-ingredient-sources.md) 原料来源 | 进行中 | 待审 10 项（见上） |
| [I33](implementations/I33-chemical-textures.md) 物料与成品贴图 | 进行中 | 用户查看（见上） |
| I12–I15、I17 | 进行中 | 成品线新增能力随 I41 验收 |
| [I50](implementations/I50-food-batch-4.md)–[I53](implementations/I53-food-batch-7.md) 第 4–7 批成品 | 未开始 | I50 的依赖已完成，可直接开始 |
| [I54](implementations/I54-food-integrations.md) 成品线联动与验收 | 未开始 | 等 I47–I53 |

## 五、工作区

- 云端仓库的改动都已同步到用户电脑（最后一批 s88，含本文件）。重做期间由用户授权、Claude 在用户仓库里提交。
- 过时文件：2026-12-03 用户授权后删除（P2 留下的空目录、只剩 Python 缓存的 `tools\textures\`、`_to_delete\` 里的同步包与导出包、构建测速日志、`build\blockbench\` 的 Blockbench 导出）。
