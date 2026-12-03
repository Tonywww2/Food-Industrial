# 架构重做计划

2026-11-26 起草，2026-12-01 用户批准（第 6 节的七项决定），2026-12-02 全部完成（P0–P7）。现在的结构以仓库根目录的 [ARCHITECTURE.md](../ARCHITECTURE.md) 与 [CONVENTIONS](../CONVENTIONS.md) 第 12 节为准；本文是这次重做的依据、步骤与实际交付的记录。

| 步骤 | 内容 | 状态 |
| --- | --- | --- |
| P0 | 地图与护栏 | 完成（2026-12-01） |
| P1 | 搬家 | 完成（2026-12-01），含代码里的完整类名改 import |
| P2 | 解环 | 完成（2026-12-02），越界基线清零 |
| P3 | 数据生成整理 | 完成（2026-12-02），每个内容模块一个入口 |
| P4 | 配方按领域 | 完成（2026-12-02），配方 ID 已改名 |
| P5 | 工具与资源 | 完成（2026-12-02），工具经 `tools/fi.py` 运行，产出在 `src/main/resources-tools` |
| P6 | 拆大类 | 完成（2026-12-02），五个大类按段拆成 22 个类，存档与性能不变 |
| P7 | 收尾 | 完成（2026-12-02），结构规范进 CONVENTIONS 第 12 节，实装计划表头的代码位置已改；重做全部完成 |

分工（2026-12-01，用户）：具体的代码工作由 Opus 5.5 子代理做，主会话只负责验收。

P0 实际交付与正文的出入（2026-12-01）：

- 越界基线按最终的规则表实测是 83 处越层或跨内容模块的引用、5 处客户端引用（正文第 3.4、4.2、4.4 节按较粗的模型估的是 71 与 28；内容模块引用 `content.material` 按规则允许，不再计入）。规则表在 `src/test/resources/architecture/layers.txt`，基线在同目录的 `baseline.txt`。
- “数据生成零差异”不另存哈希清单：生成资源本来就在 git 里，数据生成后 `git status` 在 `versions/` 下没有变化即为零差异。注册顺序写进同样受 git 跟踪的 `versions/<节点>/src/generated/registry-order.txt`（26.1 的数据生成建不出物品堆，那个节点没有创造栏内容）。jar 条目清单由 `tools/restructure/gate.sh` 的 `jars` 与 `compare` 模式现做现比。
- 搬家前要先合入一个准备提交：10 个静态方法（12 处声明）从包内可见改为 `public`（拆包后跨包调用），除此之外搬家脚本只移动文件和改引用。
- 写在代码里的完整类名，搬家脚本只改成新名字；改成 import 放在搬家之后单独提交（P1b）：251 处改成 import，其中 5 个只在部分节点用到的 import 放进对应节点的条件 import 块；留下 10 处（2 处与同名类冲突或用于反射，8 处在文件没有 import 该类的 Javadoc 里）。字节码与搬家后相同。
- 对照表里的三处取舍：`ModMachines` 暂留 `core.machine`（P2 把它的目录职责移到 `content/Content`）；`FoodTiers` 去 `content.recipes`（它列举成品与标签）；`PlatformKinetics` 去 `platform.machine`（机器的转动动力接口，机械动力只是来源）。

P1 云端演练（2026-12-01）：

- 搬家移动 307 个文件、原地改写 37 个，补 75 条 import、删 5 条。结果是分支 `restructure/p1-moved` 的一个提交；脚本在用户的 Windows 换行设置下得到同一棵树。
- 搬家前后三节点编译、数据生成、167 个测试都通过，越界基线不变（83、5）；三个 jar 除类名外条目相同、类数相同。
- 三节点的服务端启动与关闭、客户端摆放 46 台机器、机器界面、JEI、三种动物，搬家前后日志与画面没有差别。
- 用户的仓库（2026-12-01，用户授权由 Claude 操作）：先提交现有改动，再运行 `--check`、`--apply`、`--verify`，三步都通过；搬家单独一个提交。结果与云端相同（Java 源码树的 git 树哈希一致）。

P2 实际交付（2026-12-02，分支 `restructure/p2` 的 13 个提交）：

- 基线从 88 行（83 处越层、5 处客户端）减到 0。每个提交单独通过关口，各节点测试 167 → 169 个；注册顺序、全部生成数据和数据生成的报表与 P1 后相同；jar 里非类条目相同，类只多出搬走的类和新建的类。三节点服务端启停、客户端（46 台机器、机器界面、菌种工作台界面、JEI、三种动物的成体与幼体）前后画面与日志没有差别。
- 移动 18 个文件（17 个主代码类、1 个测试类；每个提交的说明里列出原路径与新路径）；新建 16 个类，主要是登记点（`MachineAddons`、`MachineReadout.Source`、`ProcessingWidget`、`MachineWindows`）和从上层收下来的能力（`core.ModInfo`、`core.quality.FoodStacks`、`core.quality.Flavors`、`core.purity.PurityText`）。
- 与正文的出入：
  - 初始化按“区域”而不是严格按层：严格按层会改变物品注册顺序（机器端口与工具要在世界方块和机器组之间注册），也会改变挖掘标签和网络频道的顺序。所以 `content/Content` 在原来的位置启动夹在内容之间的框架部分（`ProcessTypes`、`ModMachines`、`ModMenus`），`core/Core` 只启动在全部内容之前的框架模块。
  - 规则表新增两种写法：模块可以只含一个类（`platform.ModEntrypoint` 归入入口，`core.Core` 是框架目录）；`allow <类> -> <类> <理由>` 行允许内容模块之间的单条引用。7 处内容模块之间的引用是设计上的关联，登记为允许，没有改代码：成品合成显示本模组的流体瓶（2 处）、两台海水泵执行取水配方 W03（2 处）、T0 设备做的果干取成品的食物数值、木桶承载 H14 酒石沉淀（2 处）。
  - R2 收紧：入口只能被外围引用，不设基线。
  - “每个模块只有一个入口类”没有在这一步做：`content.food` 还有 5 个入口，`content.world` 有 2 个，留给 P3。

P3 实际交付（2026-12-02，分支 `restructure/p3` 的 8 个提交）：

- 每个提交单独通过关口，各节点测试 169 → 171 个；注册顺序、全部生成数据（含 `.cache`）和数据生成的报表与 P2 后相同，三个节点数据生成的生成器次序也逐条相同（28、29、29 个）。jar 里非类条目相同，类只多出搬走、改名和新建的类。三节点服务端启停、客户端（46 台机器、机器界面、菌种工作台界面、JEI、三种动物）前后画面与日志没有差别。
- 公用写法收进 `core.datagen`：`Models`、`Loot`、`Crafting`、`Tags`、`Features`、`Json`，19 个类里的重复删掉（26 个文件，+793/−1596 行）。输出不同的写法没有合并（旋转与多部件的方块状态、带计数的掉落、储罐的模型元素等）；`ModWorldData` 与 `SourceData` 里时运加成、剪刀或精准采集的条件各有一份相同的 JSON 写法，漏合，留作小的后续。
- 移动 20 个文件：17 个数据生成类移入 `data` 子包（机器每组一个；`content/world/data` 由矿石、作物、动物、来源与世界交互共用；`content/food/data`；`content/handcraft/data`、`content/logistics/data`、`core/machine/data`），3 个入口改名（`T0Devices` → `Handcraft`、`ModLogistics` → `Logistics`、`ModContent` → `Recipes`）。新建 15 个类：`core.datagen` 的 7 个（含 `Generators`）、入口 `Materials`、`World`、`Foods`，从运行类里分出来的生成器 `MaterialData`、`TagData`、`FlavoringData`、`ProductNutrition`、`AnimalData`。新建 36 个 `package-info.java`（连同原有的共 37 个）。
- 与正文的出入：
  - 正文的“29 处登记”实为 28 处 `register` 加 1 处 `registerLast`；堆肥概率（`compostables`）只在 NeoForge 节点有，由 `PlatformCompost.generator()` 给出，登记在原来的位置。
  - 没有一张全局总表（R1 不允许 `core` 引用内容）：`core.datagen.Generators` 只做登记点，三个层目录 `core.Core`、`content.Content`、`compat.Compat` 各有一张 `generators()` 表，在各自 `bootstrap()` 的最后调用。只有 `core.text.TagNames`（在 `core.datagen` 下面一层）还直接调 `PlatformDatagen.addCheck`。
  - 框架自己的生成器（`PurityData`、`BundledPurityRules`、`Lang`、`RecipeGen`）和手册 `ManualBook` 留在原处。数据类原来在 `bootstrap()` 里声明的共享标签移到调用它的运行入口，在同一位置声明。
  - `World` 分两次调用（`bootstrap`、`afterRecipes`），合成一次会改变注册顺序；五个机器组仍是各自的模块，没有总入口；框架模块的入口没有统一（`core.text` 有两个，`core.quality` 没有）。
  - 新规则 R5（不设基线）：包名里有 `data` 一段的类只被数据生成与 `layers.txt` 里 `data-wiring` 的类（`content.Content`）引用；`core.data`、`platform.data` 声明为 `not-data`。客户端代码没有写成“只被入口引用”的规则：通用代码里有 17 处在客户端判断内调用客户端代码，都符合 R3，全挪进入口会改变客户端启动的顺序。
  - P2 的两处残留一并改掉：`FluidAmount` 的 Javadoc、`layers.txt` 里 `content.food` 一行的 `platform.food`。

P4 实际交付（2026-12-02，分支 `restructure/p4` 的 5 个提交）：

- 用户定（2026-12-02）：配方 ID 加一级类别，`chemical/<名>`、`additive/<GB 2760 附录 D 类别>/<名>`、`food/<foods.json 大类>/<名>`，只换批次那一段，其余不变；他模组机器的镜像与原版设备的副本随之改；`flavors/`、`cultures/`、`manual/`、`world/` 不变。添加剂按附录 D 分 25 类（营养强化剂分 `vitamin`、`mineral`、`other_nutrient`，拼写 `colorant`）；中间体与产品跟路线走，几条路线共用的段落归 `chemical`；第五批的精制按产品所属路线归类；香料原料（第 1 批第 29–30 条、第 3 批第 122–133 条）归 `additive/flavoring`；香精调配归 `food/flavorings`，成品中间体归 `food/intermediate`。
- ID 变化：1.20.1-forge 4,174 个（本模组 2,490：添加剂 1,539、化学品 112、成品 839；他模组机器的镜像 1,642；原版设备 42），1.21.1-neoforge 3,061 个（镜像 529），26.1.2-neoforge 2,532 个（没有镜像）。对照表 `tools/restructure/recipe-ids.tsv`（带节点列），检查脚本 `tools/restructure/verify_recipe_ids.py`：每个改名的配方文件内容不变（同一 blob），其余生成文件（含注册顺序清单）不变，`.cache` 只有加工配方那一份按对照表改名。Windows 下最长路径由 179 增到 192 个字符。
- 前三个提交只换文件、ID 不变，生成数据零差异；第四个提交改 ID；第五个提交改注释与 I47–I49 的 ID 写法（加 2026-12-02 的注）。每个提交单独通过关口，各节点测试 171 个；jar 里非类条目按对照表改名后相同。三节点服务端启停、客户端（46 台机器、机器界面、背包、JEI）前后日志与画面没有差别，粉碎机、原版熔炉跑的配方显示新 ID。
- 文件：`content.recipes` 下按领域分 `chemical`（`Inorganics`、`Organics`、`Petrochemicals`、`Aromatics`、`Catalysts`，入口 `Chemicals`）、`additive`（25 类各一个类、精制 `Refining`，入口 `Additives`，按附录 D 的次序登记）、`food`（`FatsAndOils`、`Sweeteners`、`Condiments`（含复合调味料）、`Intermediates`、`Cereals`、`Bakery`、`FlavoringBlends`，共用写法 `FoodSteps`，报表 `FoodTiers`，入口 `FoodRecipes`）、`flavor`（`FlavorRecipes`、`FlavorManual`）、`culture`（`Cultures`）。新建 36 个文件（含 5 个 `package-info.java`），删除 7 个，改名或移动 15 个。`Batch.under` 让一段配方写在另一个前缀下（`Refining` 用）；`Workbench` 是否香精调配改由构造参数给出，不再比较前缀 `food2`。
- 与正文的出入：
  - 第 3.6 节的“磷酸盐”“盐类”没有单独的类：磷酸盐按附录 D 分进保湿剂、膨松剂、抗结剂等，盐类分进化学品与各添加剂类；“精制”在 `additive` 而不在 `chemical`。
  - 数据生成报表 `food_tiers.md` 每个节点有 3 行的“经由”列换成同一档次的另一条配方（油酸、大米、磷酸三钙），档次不变：报表取生成次序里第一条达到该档次的步骤，拆类改变了生成次序。用户定（2026-12-02）接受，记入遗留。`slot_fit.md` 的行序也随生成次序变了，内容相同。
  - 26.1.2 的 JEI 在 P4 前后都不显示配方 ID 一行；原版设备的副本（桥接配方）JEI 按设计隐藏，改用原版熔炉烘烤白面包坯核对 `vanilla/furnace/food/bakery/white_bread`。

P5 实际交付（2026-12-02，分支 `restructure/p5` 的 7 个提交）：

- 用户定（2026-12-02）：PNG 只在解码后的像素变化时重写，`art/generated.json` 记磁盘上文件的哈希；工具只经 `tools/fi.py` 运行（`export`、`art`、`models`、`reports`、`check`、`all` 与单步，每步一个进程），各脚本不再按路径单独运行；脚本改名照提案（去掉 `export_` 前缀，`foods/nutrition.py` → `export/food_nutrition.py`，`art.py` → `template_art.py`，`redraw_items.py` 并入 `fi.py`），旧路径 → 新路径表在 `tools/README.md`。其余照子代理的建议定（主会话）：导出器认“同左”，营养输入移到 `tools/export/nutrition/` 与 `nutrition/mods/`，占位脚本只补缺少的文件、`all` 不带 `--force`，需要仓库外输入的步骤（参考图包、Blockbench、营养来源与 FDC 缓存）不进 `all`，46 个 `_shape.json` 也移到 `resources-tools`，工具写的 3 个文档文件留在 `docs/`，`check` 有差异即失败、`reports no-source` 只供参考，实装计划不改。
- `tools/` 分 `export`、`art`、`models`、`reports`、`lib` 五组，移动 153 个文件（`tools/models` 与 `tools/restructure` 不动）。各组是 Python 包：22 个文件里的 24 处 `sys.path.insert`（正文写 21 处）、`micronutrients` 按路径加载 `fetch_sources`、`redraw_items` 按路径起子进程，都换成包内引用（组内相对、组间 `from lib import paths` 这样）。`lib/`：`paths.py`（仓库路径）、`markdown.py`（表格解析，原有两份）、`assets.py`（`world_assets` 与 `source_assets` 相同的方块状态与模型写法，七份“缺少才写”的占位写法）、`png.py`。
- 工具写的 5,342 个文件移到 `src/main/resources-tools`（git mv，内容不变）：`assets/foodindustrial`（贴图、方块状态、方块与物品模型、46 个 Blockbench 形状）与 10 张数据表。`src/main/resources` 只剩 4 个手写文件（两个 mods.toml、`pack.mcmeta`、mixin 配置）。两个节点脚本把它加为主源码集的第二个资源目录、数据生成多一个 `--existing`，Stonecutter 的生成任务像排除 `resources/**` 一样排除它；数据生成的营养输入目录改为 `tools/export/nutrition/mods`。不涉及加载器，Java 只改提示与注释。
- 验收：前六个提交各自通过关口（11 项，各节点测试 171 个）；移动资源的提交与其后的 Java 提交，三个 jar 与 P4 后相比非类条目逐项相同、类数相同；Stonecutter 的生成目录里没有 `resources-tools`，各节点 `processResources` 仍处理 5,345 个文件。每一步工具（含不在 `all` 里的）在临时副本上重新运行，产出与 git 逐字节相同；`fi.py all` 不改动任何文件，`fi.py check` 退出码 0，改一处设计文档时 `check` 列出改动、退出码 1。最后一个提交只改文档和 `world_sources.py` 写进 I44 清单的一行文字，没有单独过关口。主会话核对过最后一个提交不改构建输入；子代理在分支末端跑 `fi.py check`，退出码 0。用户定（2026-12-02）全部完成前不做多余的测试，所以末端没有再过关口，也没有做 1.20.1 冒烟（三个 jar 与 P4 后相同）。
- 与正文的出入：
  - 先修了一处导出与文档的脱节（第一个提交）：`docs/additives/08` 稻草一行 1.21 列自 I55 起写“同左”，导出器只认反引号，重新导出会从 1.21 起节点的 `materials/straw` 去掉 `farmersdelight:straw`。改为“同左”取 1.20.1 列，导出与已提交的 `tag_imports.json` 逐字节相同。
  - PNG 的字节随写它的 Pillow 而不同：仓库里 2,274 个 PNG 是 zlib 压缩流，云端的 Pillow 12.3 用 zlib-ng，原样重跑会把它们全部改写（像素不变）。所以 `lib/png.py` 在像素相同时不写（用户定）。
  - `tools/models/specs` 的 46 个机器规格与 6 个动物规格记着贴图路径，随目录改名（只改路径，220 行）；`docs/implementations/lists/I44-generation-list.md` 的表头改写为新命令（脚本写出）。
  - 云端重新生成不了的：46 个 `_shape.json`（要用户电脑上的 Blockbench 导出）；参考图取样的 125 张贴图要参考图包（在用户电脑的 FI_Create_Texture_Pack，不提交；云端用会话附件验证过一次，逐字节相同）。
  - `fi.py art` 照 `redraw_items` 带 `--force` 重画模板，物品贴图（`art items`）不带 `--force`，保留手画的贴图（现在没有，产出相同）。新增 `models parts`（部件图集原来只在预览与 Blockbench 脚本里顺带写出）。`art reference` 之后自动再跑 `ingredient-art`，它重画参考图取样的 30 张原料。
  - 26.1.2 的数据生成日志多一行 INFO `Duplicate entries for existing Unindexable`（`--existing` 给了两次）；生成器不读已有文件，生成数据不变。

P6 实际交付（2026-12-02，分支 `restructure/p6` 的 5 个提交，一个大类一个）：

- 只移动代码、不改逻辑：存档的键与次序、网络与同步、注册顺序、界面布局与文字都不变。拆出来的部分是持有原类的组件，都在原来的包里，除 `core.quality.QualitySettlement` 外只在包内可见（没有新包，没有新的 `package-info.java`）；原类保留对外的 public / protected 方法与 Javadoc，方法体改成一两行的委托。
- `MachineBlockEntity` 1,457 → 682 行：`MachineSettings`（设置：红石、模式、香型、侧面、排气开关、锁定、扳手旋转、套用拆下的设置与红图）、`MachineConditions`（运行条件：进气口、气体、露天环境、发酵室温湿、手摇与机械动力驱动、燃料，以及它们与模式、模块合成的能力）、`MachineScheduler`（相位、睡眠与唤醒、排气、方块的 active 状态）、`MachineAutomation`（自动输入输出与退避）、`MachineViews`（各面的自动化视图）、`MachinePersistence`（存档）。
- `MachineScreen` 1,377 → 701 行：`IoPanel`（输入输出面板）、`RedstonePanel`、`StructurePage`（结构页）、`MachineInfo`（状态行、产物纯度、信息与升级面板的文字）、`WindowTooltips`（主窗口的提示）。
- `MetabolismClient` 793 → 36 行（只做登记）：`MetabolismHud`（摇晃、变暗、黑屏、修正图标）、`BodyPanel`（背包旁的统计页与倒计时）、`BodyCard`（悬停卡片）、`FoodTooltip`（食物提示的营养部分）、`MetabolismStyle`（共用的键前缀、颜色与写法）。
- `T0DeviceBlockEntity` 761 → 312 行：`DeviceInteraction`（右键交互）、`DeviceProcessing`（就地加工：被动批次、熏蒸、淋灰桶排液）、`DevicePersistence`（存档与同步数据）。
- `RecipeProcessor` 687 → 222 行：`RecipeMatcher`（匹配）、`RecipeSettlement`（计划产物与完成一次的结算）；品质结算进 `core.quality.QualitySettlement`。品质模块在配方框架下一层，不认识 `ProcessRecipe`，所以移过去的是每个输入带给品质的规则与给产物打上品质，遍历配方输入仍在 `RecipeSettlement`，调用次序不变。
- 验收在分支末端做一次（用户定，全部完成前不做多余的测试；主会话审阅了证据，没有重跑）：关口 11 项通过（含 `ArchitectureTest`，各节点测试 171 个），数据生成后 `versions/` 无变化。存档兼容（1.20.1）：master 摆出运行中的粉碎机、煮锅、石磨、混合机（各带改过的设置、锁定、排气、手摇储能、香型、添加剂）、晾晒中的晾晒架与封口的陶坛后存档，分支读入后静止的方块实体数据逐键相同，粉碎机与晾晒架从存的进度接着走。`MachinePerf`（I27 基准，500 台运行 + 500 台睡眠的粉碎机，各两轮）：master 0.71–1.01 µs/批，分支 0.37–0.83 µs/批，服务器每 tick 3.5–4.5 ms，没有回退（云端波动大）。1.20.1 客户端同一脚本前后各跑一次：机器界面、输入输出面板与高级选项、红石面板、信息面板、结构页在界面范围内逐像素相同，统计页、卡片与食物提示相同；HUD 与 T0 设备的交互在分支上看过。1.21.1、26.1.2 服务端启停正常，粉碎机选到配方并运行。没有在游戏里试的：成形的多方块与端口、向真实邻居的自动推拉、JEI 拖放锁定；存档兼容、`MachinePerf` 与客户端只在 1.20.1 上做；没有比对 jar 条目。
- 与正文的出入：
  - 按第 3.8 节“超过 600 行或要靠分段注释才读得下去就按段拆”，比表里多拆了运行条件（`MachineConditions`）、界面文字与主窗口提示（`MachineInfo`、`WindowTooltips`）、代谢的卡片与共用写法（`BodyCard`、`MetabolismStyle`）。
  - `MachineBlockEntity`（682 行，对外方法与子类钩子的门面）与 `MachineScreen`（701 行，布局、主窗口绘制与分发）仍超过 600 行，记入遗留。
  - 第 4.8 节的逐类验收改为末端一次（用户定）。
  - 非逻辑的小改：拆出的部分经 `getLevel()` / `getBlockPos()` 读位置；`T0DeviceBlockEntity` 多一个包内的 `flush()`；`MachineBlockEntity` 不再有 protected 的 `wantsItem`、`roomFor`、`insertInput`、`scopeAllows` 与内部类 `ItemView`、`FluidView`（没有子类用或覆写）；`MetabolismClient.foodTooltip` 改为 `FoodTooltip.rows`；`RecipeProcessor.find()` 错位的 Javadoc 合回原处。

P7 实际交付（2026-12-02，分支 `restructure/p7` 的 10 个提交）：

- 用户定（2026-12-02）：代码注释里的计划编号（约 620 处、276 个文件）保留，不改写，ARCHITECTURE 改为“编号指向实装计划”；不设硬性的行数标准，“约 600 行或要靠分段注释才读得下去就按段拆”写成参考线，`MachineBlockEntity`（682 行）、`MachineScreen`（701 行）不再拆；open-items 第三节的遗留在 P7 一并处理。
- 规范与文档：CONVENTIONS 新增第 12 节“结构规范”（四层与依赖、包与模块布局、入口类与层目录的次序、大类的参考线、`ArchitectureTest` 的 R1–R5 与布局检查），第 2 节加第 7 条“`platform` 的子包与它服务的包同名”，第 2.1 节联动一行写出两半，第 3 节的类名带上子包，第 7 节的提交前自检改为跑 `ArchitectureTest`（R4 就是原来的 `Select-String` 搜索）；CLAUDE.md、AGENTS.md 同步。ARCHITECTURE 不再写“以后”，数字重新实测。docs/machines/02 第 2 节的包图换成现在的包（第 1 节的表一并改），第 4、4.1 节加上 P6 拆出的八个部分。
- 代码位置：`tools/restructure/renames.tsv` 从 git 历史逐个提交整理出 P1–P6 的全部移动与改名（57 个旧包、319 个类、154 个工具文件与两个资源目录，另有 11 个计划表头写过、从未建立的包）；`tools/restructure/code_locations.py` 按它改写了 57 份实装计划中 49 份的表头“代码位置”（其余 8 份写的已是现在的包名），改过的行以“2026-12-02 重做后的包名”结尾，正文不变；`--check` 检查表头里的名字都存在。实装计划 README 加第 8 条，第 4 条改为架构测试。
- 遗留（open-items 第三节）：删掉 `platform.fluid.PlatformFluidPickup` 与三个节点的 `LiquidBlockMixin`（mixin 配置少一行）；`ModWorldData`、`SourceData` 的精准采集、剪刀与时运写法收进 `core.datagen.Loot`；57 个文件里 174 处写全名的 `java.util` 类改成 import（含 platform，只在一个分支用的 import 放进该分支的 import 块），删掉 10 行没用的 import；`ChemicalMachines`、`BioMachines` 用 `ModInfo.MOD_ID`；`SourceBlocks.bootstrap` 的局部变量改名；`/fidev t0 show|use|advance`（以及 `env`、`tartar`）改用原版的方块坐标参数，认 `~`、`^`。工具：`intermediates.json` 的 `about`，`food_tool_art.py` 重复的 `'E'`（两处同值），`food_nutrition.py` 与 `art/reference` 没用的 import 与变量。
- JEI：26.1.2 不显示配方 ID 一行，是因为 JEI 29 从 `getSourceRecipeIds` 取 ID，默认调用 `getIdentifier`；`getRegistryName` 在 JEI 29 已弃用，只转发给 `getIdentifier`，本模组覆写的 `getRegistryName` 没有人调用。26.1 分支改为覆写 `getIdentifier`。1.21.1 标签页的次序没有改，原因与建议见 open-items。
- 验收在分支末端做一次：关口 11 项通过（含 `ArchitectureTest`，各节点测试 171 个），三个节点数据生成后 `versions/` 无变化；`python tools/fi.py check` 退出码 0；`code_locations.py --check` 没有找不到的名字；CONVENTIONS 写的 `:1.20.1-forge:test --tests com.tonywww.foodindustrial.ArchitectureTest` 实跑通过。三个 jar 与 P6 后相比，非类条目只有 mixin 配置不同（1.20.1 另有 Loom 生成的 refmap，只少了 `LiquidBlockMixin` 的两段），类各少 3 个（`PlatformFluidPickup`、`PlatformFluidPickup$Hook`、`LiquidBlockMixin`）：849 → 846、825 → 822、819 → 816。三个节点的客户端：生存模式下空桶取水得到水桶、取盐水（`foodindustrial:brine`）得到盐水桶，源方块变成空气；`/fidev t0 show ~ ~ ~2` 与 `execute positioned ~ ~ ~2 run fidev t0 show ~ ~ ~` 都返回晾晒架的内容；26.1.2 的 JEI 输出格提示有“配方ID：foodindustrial:chemical/quicklime”。
- 没有验证的：海洋群系取水与发射器取液体（钩子自 I43 起本来就没人设置）；1.20.1、1.21.1 的 JEI（只改了 26.1 分支）；P6 遗留的几项游戏内检查仍没做。
- 与正文的出入：
  - 第 4.9 节的“59 份文档”是 57 份实装计划与两个模板（模板是占位符）；设计文档的表头没有“代码位置”一行。
  - 第 3.3 节“注释写位置和原因，计划编号只留在提交信息和文档里”与第 6 节末“把只有编号的注释补成解释”，按用户的决定不做。
  - 第 5.3 节只提第 2.1 节的路径（P3 已大体更新）；这次另把第 3 节的类名补上子包，模板 `_template-system.md` 的验收一行改为架构测试。
  - `renames.tsv` 与 `code_locations.py --check` 留作以后用；`--apply` 只在 P7 用过一次。

## 结论

难读的根源是结构，不是单个类的写法。建议把项目整理成四层、六个顶层包、依赖只向下，分八步做，全程不改变玩家看得到的任何东西。

- **现在的问题**（第 1 节）：没有覆盖全项目的地图；16 个顶层包按层、按功能、按交付批次三种标准混排；73 个子包里 64 个互相循环依赖；`platform` 一个包装了地基、适配、方块类和全部联动；一样东西分在设计文档、Python、JSON、Java 四处；配方按批次存放，着色剂分在四个文件里。
- **目标**（第 3 节）：`platform`（适配）、`core`（框架）、`content`（内容）、`compat`（联动）四层。每个模块同一种内部布局，配方按领域归类，工具有统一入口，规则写成测试，越界就失败。
- **依据**（第 2 节）：Create、GregTech CEu Modern、Mekanism 等八个模组的共同做法，最关键的两条是框架与内容分开、内容按领域归类。
- **怎么做**（第 4 节）：P0 地图与护栏，P1 搬家，P2 解环，P3 数据生成，P4 配方，P5 工具与资源，P6 拆大类，P7 收尾。每一步用“数据生成零差异”验收。
- **不做**（第 5 节）：不改注册 ID、存档、文本；不拆 Gradle 模块；不改内容的源头；不重新设计框架。
- **等你定**（第 6 节）：七个问题，最要紧的是顶层命名和品质归哪一层。


## 1 现状诊断

难读不是因为单个类写得乱，而是项目没有统一的组织原则：读者找不到入口，也没法自下而上地读。数字都是 2026-11-26 在当前源码上量的。

**体量**：主代码 401 个 Java 文件、70,196 行；测试 26 个文件、2,738 行；Python 工具 55 个文件、13,197 行；`src/main/resources` 5,340 个文件；数据生成每个节点 2.7–3.4 万个文件，其中配方 14,386 条；设计文档与计划 116 份。这些是 23 天、163 次提交写出来的，结构一直随功能追加，没有整体整理过。

| 顶层包 | 文件 | 行数 | 里面是什么 | 结构问题 |
| --- | --- | --- | --- | --- |
| `platform` | 107 | 16,877 | 版本适配、十多个方块类、界面绘制、JEI / Jade / 机械动力联动 | 占全部代码 24%；根目录平铺 34 个类 |
| `machine` | 74 | 11,162 | 机器框架，加五组共 46 台机器的定义与数据生成 | 框架与内容同包 |
| `content` | 28 | 8,629 | 只有配方：写法 8 个类，内容 20 个文件，按交付批次分 | 名叫“内容”，物料、成品、机器却在别处 |
| `food` | 39 | 6,615 | 成品、品质、营养、代谢、香精 | 品质与香型被机器框架直接引用 |
| `gui` | 26 | 6,383 | 机器界面、配方页 | 与 `machine` 互相引用 |
| `recipe` | 22 | 3,959 | 配方模型、匹配、结算、检查、生成 | 22 个类平铺 |
| `core` | 28 | 3,638 | 数据、存储、文本、纯度 | 与 `platform` 互相引用 |
| `manual` | 16 | 3,587 | T0 手工工具与设备 | 名字像“手册” |
| `world` | 19 | 3,372 | 矿石、作物、动物、世界交互 | 植株的方块类在 `platform.world` |
| `devtest` | 12 | 1,858 | 开发命令与测试内容 | 在主代码里，随 jar 发布 |
| `logistics` | 8 | 1,139 | 储罐、气瓶 |  |
| `integration` | 6 | 973 | 他模组机器跑本模组配方 | 另一半在 `platform.compat.integration` |
| `material` | 8 | 960 | 物料表、标签 |  |
| `book` | 1 | 542 | Patchouli 手册的内容 | 与 `manual` 易混 |
| `api` | 4 | 331 | 对外的纯度接口 |  |
| `registry` | 2 | 103 | 创造栏、共享标签 | 只有 2 个类 |

### 1.1 没有地图

仓库里没有 README，也没有覆盖全项目的架构总览。`docs/machines/02` 只讲机器与配方子系统。116 份文档按设计主题和计划编号（I01–I55）排列。代码注释有 585 处引用计划编号，分布在 238 个文件里，读注释要先知道开发历史。

### 1.2 顶层包按三种标准混排

- 按层：`core`、`api`、`registry`、`gui`、`platform`。
- 按功能：`machine`、`food`、`world`、`logistics`、`manual`。
- 按交付批次：`content.batch1`–`batch5`、`content.food1`–`food3`。

名字还互相干扰：`manual`（手工设备）、`book`（手册）、`FlavorManual`（人手写的香料配方，相对于表格导出的）；`integration`、`platform.compat`、`platform.compat.integration` 三处都是联动。

### 1.3 依赖没有方向

73 个子包里有 64 个处在同一个循环依赖里，任何一个文件都可能牵出任何另一个。真正造成循环的引用其实不多（第 4 节的 P2 逐条列出），但现在没有任何检查拦着它们继续增加。

### 1.4 platform 按“规则”组织，不按“职责”

`platform` 是唯一能写版本条件的地方，于是底层工具、各子系统的适配、具体的方块类、界面绘制和全部联动都进了这一个包。实测它其实是两种东西：

- 联动以外的 89 个类只依赖 `core` 的 13 个类型和 1 个 `api` 类型，是干净的底层。
- 联动的 18 个类（`platform.compat`）依赖 `gui`、`recipe`、`machine`、`food`、`world`、`manual`，是最上层。

### 1.5 同一样东西分在四种载体里

内容的源头是设计文档里的 Markdown 表格，经 Python 导出成 JSON，Java 读表注册，再由数据生成写出资源。

（图：以生石灰为例的内容管线，见 ARCHITECTURE.md 的“内容管线”一节。）

这条链路本身是合理的，问题在于它没有写在任何地方，每一站的入口也不统一：

- Python 至少有 26 个要单独运行的入口，没有统一入口，也没有说明；脚本之间靠 21 处 `sys.path.insert` 互相引用。
- `src/main/resources` 的 5,340 个文件绝大部分是工具写出的（贴图 3,373、模型与方块状态 1,953、数据表 10），与 4 个手写的元数据文件和少量人画的贴图混在一起，哪些能手改只有脚本的清单知道。
- 生成物有两个去处、两套重新生成的命令：Python 写进 `src/main/resources`，Java 数据生成写进 `versions/<节点>/src/generated/resources`。

### 1.6 配方按交付批次存放

要找一种产品的路线，得先知道它是哪一批交付的。着色剂的配方分在 `batch1`、`batch2`、`batch3`、`batch4` 四处；增稠剂、防腐剂、乳化剂、抗氧化剂、酶、营养强化剂、磷酸盐、胶基、催化剂各分在两处。配方 ID 也带批次名，例如 `foodindustrial:batch1/quicklime`。

### 1.7 其他

- 数据生成的公用写法复制了多份：`dropSelf` 8 份、`shaped` 8 份、`itemDefinition` 9 份、`keys` 9 份。
- 初始化靠 110 个 `bootstrap()` 和 24 个静态块，顺序分散在多层调用里。
- 约 200 处在代码里直接写完整类名（65 个文件），是逐次追加留下的痕迹。
- 38 个文件超过 400 行。`MachineBlockEntity` 1,444 行，注释把它分成 13 段职责；`MachineScreen` 1,401 行。

### 1.8 值得保留的

- 版本条件只在 `platform` 里，自检一直通过。同样用 Stonecutter 的 Controlify 把条件散在多个包里（第 2.2 节），这条规范是本项目的长处。
- 一台机器由一处 `MachineDefinition` 声明，名称、槽位、模式、动力都在一起。
- 每个功能自带数据生成类（`WorkshopData`、`KitchenData` 等），客户端代码都在各自的 `client` 子包，没有泄漏到服务端代码里。
- 配方用统一的写法（`r(GRINDING).in(...).out(...)`），已经按产品族分成了方法，重新归类是搬动而不是重写。

## 2 参考模组

八个参考模组的包名各不相同，做法却高度一致：框架与内容分开，每类注册有固定的索引，内容按领域归类，数据生成自成一处，联动按模组隔离。本项目与 GregTech CEu Modern（物料表、机器定义、大量配方）和群峦传说（食物、营养、Python 生成资源）最接近。

下表是从各仓库当前分支的文件树里数出来的。

| 模组 | Java 文件 | 顶层怎么分 | 找东西的入口 | 数据生成放哪 |
| --- | --- | --- | --- | --- |
| [Create](https://github.com/Creators-of-Create/Create) | 2,017 | `api` / `foundation`（框架）/ `content`（内容，先按领域再按物件分目录）/ `infrastructure`（配置、命令、数据生成入口）/ `compat` | 根目录 36 个 `All*` 类：`AllBlocks`、`AllItems`、`AllRecipeTypes` 等 | 主代码里的 `foundation/data`；配方一种配方类型一个类 |
| [GregTech CEu Modern](https://github.com/GregTechCEu/GregTech-Modern) | 1,810 | `api`（框架，615 个文件）/ `common`（实现，518）/ `client` / `data` / `integration` | `common/data` 下 34 个 `GT*` 类：`GTMachines`、`GTMaterials`、`GTRecipeTypes` 等 | `data` 包：化工配方按专题分 20 个文件（`AcidRecipes`、`PolymerRecipes`、`PetrochemRecipes`），文本集中在 `data/lang` |
| [Mekanism](https://github.com/mekanism/Mekanism) | 2,458 | 源码集 `api` / `main` / `datagen` 加三个子模组；主代码分 `common` 与 `client` | `common/registries` 下 26 个 `Mekanism*` 类 | 独立源码集，不进 jar；配方一种机器一个类，共 34 个 |
| [Applied Energistics 2](https://github.com/AppliedEnergistics/Applied-Energistics-2) | 1,469 | 按子系统分包；客户端是独立源码集（314 个文件）；`api` 266 个文件 | `core/definitions`：`AEBlocks`、`AEItems`、`AEParts` | 客户端源码集里的 `datagen` |
| [TerraFirmaCraft](https://github.com/TerraFirmaCraft/TerraFirmaCraft)（群峦传说） | 1,751 | `common`（blocks / blockentities / items / recipes / component）/ `client` / `world` / `compat` | 各包一个 `TFC*` 类：`TFCBlocks`、`TFCItems`、`TFCFluids` | 独立源码集，一个数据域一个 `Builtin*` 类；另有 17 个 Python 脚本生成资源，内容表集中在 `constants.py` |
| [Immersive Engineering](https://github.com/BluSunrize/ImmersiveEngineering) | 1,305 | 源码集 `api` / `main` / `datagen` / `manual`；主代码分 `common` 与 `client` | `common/register`：`IEBlocks`、`IEItems` 等 | 独立源码集 |
| [Farmer's Delight](https://github.com/vectorwing/FarmersDelight)（农夫乐事） | 246 | `common` / `client` / `data` / `integration` | `common/registry` 下 25 个 `Mod*` 类 | `data` 包 |
| [JEI](https://github.com/mezz/JustEnoughItems) | 1,269 | Gradle 模块 `Common` / `Library` / `Gui` / `Fabric` / `NeoForge` | — | — |

### 2.1 六条共同做法

1. **框架与内容分开。** Create 的 `foundation` 与 `content`，GTCEu 的 `api` 与 `common`：框架不认识任何具体的机器或物料，内容只是用框架做声明。
2. **每类注册对象有固定的索引。** `AllBlocks`、`GTMachines`、`MekanismBlocks`、`AEBlocks`：读者记住一个地方，就能顺着 ID 找到任何东西。
3. **内容按领域归类，不按开发先后。** GTCEu 的配方按化工专题分文件，Mekanism 按机器，Create 按配方类型；没有一个按版本或批次分。
4. **数据生成自成一处，有一个总入口。** 要么是独立源码集（Mekanism、IE、群峦传说、AE2），要么是专门的包（GTCEu、农夫乐事、Create）。
5. **联动按模组隔离。** `compat/<模组>` 或 `integration/<模组>`，删掉一个目录不影响其余部分。
6. **层与层的边界由构建强制。** JEI 用 Gradle 模块，Mekanism、IE 用 `api` 源码集：越界的引用编译不过。

### 2.2 不照搬的地方

- **拆 Gradle 模块或源码集。** 本项目三个节点用两套构建后端（Loom、ModDevGradle），拆模块的代价高、风险大。改用一个架构测试强制同样的边界（第 3.3 节）。
- **一个类列出全部物品。** 本项目的物料表有 3,593 行、成品表 330 行，物品和流体由表注册，不适合手写索引。索引改成“内容目录”（第 3.4 节）。
- **顶层 `client` 包。** 本项目的客户端代码已经都在各功能的 `client` 子包里，继续就地放，与 Create 相同。
- **版本适配。** 参考模组都是单版本或多加载器，没有“三个 MC 版本一棵源码树”的先例。与本项目同一套工具（Stonecutter + ModStitch）的 [Controlify](https://github.com/isXander/Controlify)，抽查 60 个文件有 6 个带版本条件，分布在 5 个包里。本项目把条件集中在 `platform` 更严格，保留。

来源：上表各仓库 2026-11-26 的分支（Create `mc1.21.1/dev`、GTCEu `1.20.1`、Mekanism `1.21.x`、AE2 `main`、群峦传说 `1.21.x`、IE `1.21.1`、农夫乐事 `1.21`、JEI 与 Controlify 的默认分支）。

## 3 目标架构

目标是六个顶层包、四层、一条规则：依赖只能向下。找具体的东西去 `content`，看它怎么运作去 `core`，看版本差异去 `platform`，看和别的模组怎么接去 `compat`。

（图：四层结构，见 ARCHITECTURE.md 的“四层”一节。）

每一层只能引用它下面的层。浅色底的 `platform` 子包与左边同名的包合起来算一个模块，所以“版本条件只在 platform”和“分层”两条规则互不冲突。

### 3.1 四层各管什么

| 层 | 顶层包 | 管什么 | 不允许 |
| --- | --- | --- | --- |
| 外围 | `compat`、`dev`、入口类 | 其他模组的联动、开发命令、把各层接起来 | 被下面三层引用 |
| 内容 | `content` | 模组里的每一样东西：物料、机器、手工设备、食品、世界、配方 | 引用 `compat`；模块之间随意互相引用 |
| 框架 | `core` | 机制与框架：纯度、品质、配方、机器、界面 | 出现任何具体机器、物料或食物 |
| 适配 | `platform` | 三个节点的 API 差异 | 写业务规则 |

`api` 是纯度对外的门面，与 `core.purity` 算同一个模块。

**platform 的“两半”规则。** `platform` 的子包与它服务的包同名：`platform.machine` 对 `core.machine`，`platform.world` 对 `content.world`，`platform.compat.jei` 对 JEI 联动。两半合起来算一个模块，层级跟业务那一半走。没有同名业务包的部分（注册、物品、流体、事件、网络）是最底下的地基。这条规则不改变“版本条件只在 `platform`”的规范，只是给 `platform` 内部定了次序。

### 3.2 包结构

```text
com.tonywww.foodindustrial
├─ FoodIndustrial          入口：init() 按层列出全部模块
├─ api/                    对外接口（纯度）
├─ platform/               版本与加载器适配，唯一能写 //? 的地方
│  ├─ （根）               入口、注册、事件、配置、标识
│  ├─ item/ fluid/ player/ data/ network/ datagen/ client/ mixin/    地基
│  ├─ purity/ recipe/ machine/        core 各模块的另一半
│  ├─ food/ world/                    content 各模块的另一半
│  └─ compat/<模组>/                  JEI、Jade、Patchouli、机械动力、他模组机器
├─ core/                   框架与机制，不认识具体内容
│  ├─ data/ storage/ text/            基础类型（不动）
│  ├─ registry/                       创造栏、共享标签
│  ├─ datagen/                        数据生成总表，模型、战利品、合成的公用写法（新增）
│  ├─ material/                       物料表的结构与读取
│  ├─ purity/                         纯度（不动）
│  ├─ quality/                        品质、香型与剂型
│  ├─ recipe/                         配方模型、匹配、结算
│  │  └─ gen/                         配方的写法与检查
│  ├─ machine/                        机器框架：definition、component、processing、entity、block、display、tool
│  └─ gui/                            界面框架：菜单、布局、屏幕、配方页
├─ content/                内容
│  ├─ Content                         内容目录：每个模块一行
│  ├─ material/                       物料注册、标签
│  ├─ machine/                        workshop、mechanical、chemical、bio、kitchen 五组共 46 台
│  ├─ handcraft/                      T0 手工工具与设备
│  ├─ logistics/                      储罐、气瓶
│  ├─ food/                           成品、半成品、营养、代谢、香精、食具
│  ├─ world/                          矿石、作物、动物、世界交互
│  └─ recipes/                        全部配方，按领域（第 3.6 节）
├─ compat/                 联动里与版本无关的部分：他模组机器、手册内容
└─ dev/                    开发命令与测试内容
```

| 现在 | 以后 | 说明 |
| --- | --- | --- |
| `core`（data、storage、text、purity） | 不动 | 28 个类的引用一行都不用改 |
| `registry` | `core.registry` |  |
| `recipe` | `core.recipe`、`core.recipe.gen` | 模型与运行一处，生成与检查一处 |
| `content` 根目录的 `Batch`、`Chem`、`ContentRecipe`、`Workbench` | `core.recipe.gen` | 它们是配方的写法，不是内容 |
| `machine` 的 definition、component、processing、entity、block、display、tool | `core.machine.*` | 机器框架 |
| `machine` 的 workshop、mechanical、chemical、bio、kitchen | `content.machine.*` | 46 台机器 |
| `gui` | `core.gui` | 只属于某一种内容的页面跟着内容走 |
| `food.quality`，`food.flavor` 里的类型 | `core.quality` | 品质与剂型是配方模型的字段，属于机制 |
| `material` 的 `MaterialDef`、`MaterialTable` | `core.material` | 表的结构与读取 |
| `material` 其余、`material.tags` | `content.material` | 注册与标签 |
| `manual` | `content.handcraft` | 不再与“手册”混淆 |
| `logistics` | `content.logistics` |  |
| `food` 其余 | `content.food` |  |
| `world` | `content.world` |  |
| `content.batch1`–`5`、`food1`–`3`、`flavors` | `content.recipes.*` | 按领域重新归类 |
| `integration` | `compat.external` | 与 `platform.compat.external` 成对 |
| `book` | `compat.guide` | 手册的内容生成 |
| `devtest` | `dev` |  |
| `platform` 根目录的 34 个类 | 按职责分进 `item`、`fluid`、`player`、`data` 等子包 | 根目录只留入口、注册、事件、配置、标识 |

### 3.3 模块内部的统一布局

每个模块的目录都长一个样，读者看过一个就会读其余的。

```text
<模块>/
├─ （根）       声明与运行逻辑
├─ client/      只在客户端运行：屏幕、渲染、HUD
├─ data/        只在数据生成时运行：模型、战利品、合成、手册页
└─ package-info.java   一段话：这个模块是什么，入口是哪个类
```

- 每个模块只有一个入口类，名字就是模块名（`WorkshopMachines`、`Handcraft`、`Logistics`）。
- `client` 与 `data` 子包只能被各自的总入口引用，运行逻辑不引用它们。现在的 `WorkshopData`、`KitchenData` 等移入 `data` 子包。
- 注释写“这段代码在结构里的位置和原因”，计划编号只留在提交信息和文档里，不再作为读懂代码的前提。

### 3.4 依赖规则怎么强制

规则写成一个测试，随 `gradlew test` 一起跑，越界就失败。

- `ArchitectureTest` 放在 `src/test`，读源码里的 import，对照一张规则表：层的次序、`client` 与 `data` 的可见性、版本条件的位置。
- 不引入新依赖。ArchUnit 读字节码，要跟三个节点的 Java 17、21、25 走；直接扫 import 更稳，和现有“不启动 Minecraft 的纯 JUnit 测试”一致。
- 现有的越界引用先记成基线，只许减少，不许增加。按目标分层量，现在是 71 处向上的引用和 28 处内容模块之间的引用，P2 逐组清掉。
- CONVENTIONS 第 7 节的提交前自检（现在是一条 grep 命令）并入这个测试。

### 3.5 找东西的入口

| 入口 | 作用 |
| --- | --- |
| `ARCHITECTURE.md`（仓库根目录，新增） | 给人看的地图：四层、包结构、内容管线、“我要找某样东西去哪” |
| `FoodIndustrial.init()` | 只做一件事：按层调用各层的目录 |
| `content/Content` | 内容目录：每个内容模块一行，顺序就是注册顺序 |
| `core/datagen/Generators` | 数据生成总表：现在分散的 29 处生成器登记集中成一张表 |
| 每个包的 `package-info.java` | 现在全项目只有 1 个 |

| 我要找 | 去哪 |
| --- | --- |
| 一台机器的定义 | `content/machine/<组>/` 的入口类 |
| 机器怎么运行、怎么存档 | `core/machine` |
| 一种产品的配方 | `content/recipes/<领域>/<类别>` |
| 一种物料的定义 | `docs/additives/09`、08 与 docs/foods 里的物料表，导出为 `materials.json` |
| 纯度或品质怎么结算 | `core/purity`、`core/quality` |
| 某个版本的 API 差异 | `platform/<同名子包>` |
| JEI、Jade、手册 | `platform/compat/<模组>`、`compat/guide` |

### 3.6 配方按领域归类

20 个配方文件、7,029 行配方内容从“按批次”改成“按领域”，方法本身不改，只是换文件。以后的成品批次（I50–I53）直接按大类落位，不再新增 `food4`、`food5`。

```text
content/recipes/
├─ chemical/    基础化学品与共用中间体：无机物、有机物、石化、芳烃、催化剂与吸附剂
├─ additive/    添加剂，GB 2760 附录 D 一类一个类（25 个，营养强化剂分维生素、矿物质、
│               其他营养物质），另有第五批的可选精制 Refining
├─ flavor/      香料：表格导出的路线、人手写的路线
├─ food/        成品，一个食品大类一个类：油脂、糖、调味品（含复合调味料）、粮食制品、
│               烘焙，另有香精调配、共用中间体、共用写法 FoodSteps 与报表 FoodTiers
└─ culture/     菌种
```

配方 ID 已改（第 6 节决定 3）：`batch1/quicklime` 现在是 `chemical/quicklime`，对照表 `tools/restructure/recipe-ids.tsv`。

### 3.7 工具与资源

Python 工具改成一条有入口、有说明的管线，生成的文件与手写的文件分开放。

```text
tools/
├─ fi.py        统一入口：export、art、models、reports、check、all
├─ README.md    每一步读什么、写什么、什么时候要重跑
├─ export/      设计文档 → 数据表（物料、成品、香料、标签、营养、世界来源）
├─ art/         贴图：模板、绘制、参考图
├─ models/      方块模型与 Blockbench
├─ reports/     报表
└─ lib/         公用：Markdown 表格解析、路径
```

| 资源目录 | 谁写 | 能手改吗 |
| --- | --- | --- |
| `src/main/resources` | 人 | 能 |
| `src/main/resources-tools`（新增） | Python 工具 | 不能，改设计文档或脚本后重新生成 |
| `versions/<节点>/src/generated/resources` | Java 数据生成 | 不能 |

内容的源头仍然是设计文档里的表格，这一点不变。

### 3.8 大类怎么拆

一个类只管一件事。超过 600 行，或者要靠分段注释才读得下去的类，按段拆成组件。

| 类 | 行数 | 拆法 |
| --- | --- | --- |
| `MachineBlockEntity` | 1,444 | 设置、调度、自动输入输出、自动化视图、存档各成组件；实体只做装配与委托 |
| `MachineScreen` | 1,401 | 输入输出面板、红石面板、结构页各成一个类；屏幕只管布局与分发 |
| `MetabolismClient` | 792 | HUD、统计页、提示分开 |
| `T0DeviceBlockEntity` | 761 | 交互、就地加工、存档分开 |
| `RecipeProcessor` | 686 | 匹配与结算分开，品质结算移到 `core.quality` |

机器的性能规则（`docs/machines/02` 第 6 节）不变，每拆一个类都用 `MachinePerf` 对比前后。

## 4 迁移步骤

分八步做，风险从低到高：先画地图、立护栏，再搬家，再理顺依赖，然后整理内容，最后才拆大类。前六步里只有配方 ID 改名（可选）会改变产物，其余都用“数据生成零差异”验收。

（图：八步路线，即上面的进度表。）

P6 用黄色框标出：它要把运行中的大类切开，是风险最高的一步。

### 4.1 每一步都用同一套验证

1. 三个节点编译通过，单元测试通过（含架构测试）。
2. 数据生成零差异。P0 先记下三个节点全部生成文件的哈希；之后每一步重新运行数据生成，除了该步明说要变的文件，其余必须逐字节相同。
3. 三个 jar 的条目与资源内容比对。
4. 实机冒烟：三个节点各进一次游戏，摆出 46 台机器，开一次界面，跑一条配方，打开一页 JEI。

每一步开始前打标签，出问题整步回退。

### 4.2 P0 地图与护栏

不动任何现有代码。

- 写 `ARCHITECTURE.md`，内容就是第 3 节定稿后的版本。
- 加 `ArchitectureTest`，把现有的 71 处向上引用和 28 处内容模块间引用记成基线。
- 记录验证用的基线：三个节点的生成文件哈希清单、jar 条目清单、注册 ID 的顺序清单。
- 写搬家脚本和完整的“旧类名 → 新类名”对照表，交给你审。

### 4.3 P1 搬家

只移动和改名，不改一行逻辑。

- 按对照表用脚本移动约 300 个文件，并改写全部 import。要审的是对照表，不是 400 个文件的差异。
- `platform` 根目录的 34 个类按职责分进子包。
- 约 200 处写在代码里的完整类名改成 import。
- 测试代码跟着换包。
- 按名字引用类的地方只有两处（mixin 配置、机械动力旧版桥接里的一处反射），都在不搬的包里。
- 一次提交完成。这一步期间不做功能开发。

### 4.4 P2 解环

只改引用的方向，不改行为。做完后架构测试的基线清零。

| 组 | 处数 | 现状 | 解法 |
| --- | --- | --- | --- |
| 入口接线 | 12 | `ModEntrypoint`、`ModMachines` 逐个引用各模块 | 入口归到外围层；`ModMachines` 的目录职责移到 `content/Content` |
| 生物设备写进了界面框架 | 8 | `gui` 的 6 个类直接引用培养台与发酵罐的类：`CultureBenchBlockEntity`、`ColonyLook` | 界面框架提供“附加部件”的登记点，这两台设备自己登记 |
| 地基引用了上层的适配 | 15 | `PlatformFluids`、`PlatformItem` 引用 `PlatformPurity`、`PlatformFoodData`；mixin 与事件引用 `platform.world` | 堆叠上的纯度与食物数据下沉为地基能力；mixin 与事件改成由上层登记回调 |
| 配方与机器框架认识成品线 | 9 | `ProcessInput`、`ProcessOutput`、`ProcessRecipe`、`RecipeProcessor` 引用 `FoodLine`、`SemiFinished` | 堆叠上的品质读写随品质一起进 `core.quality` |
| 配方写法引用物料注册 | 6 | `Chem`、`PurityReport` 引用 `MaterialTable`；`Flavorings` 引用 `ModMaterials` | 表的结构与读取下沉到 `core.material`；香精的物品注册留在内容层 |
| 界面框架引用具体内容 | 10 | `MachineReadout` 引用 T0 设备；`WorldPage`、`WorkbenchPage`、`RecipeInfo` 引用世界交互、合成、香料 | 内容专属的页面与读数搬到各自的内容模块，通过登记点接入 |
| 机器框架引用界面 | 4 | `MachineBlock`、`PortBlock` 引用 `ModMenus` | 打开菜单改成框架里的接口，界面层实现它 |
| 其余 | 7 | `Tooltips` 引用纯度；`MachineBlockEntity` 引用联动；两处适配放错了包 | 逐个处理 |

另外三件事在这一步一起做：

- `FoodIndustrial` 现在既是常量（`MOD_ID`、日志，被 97 个类引用）又是总装配。拆成两个类：常量在最底层，装配在最外层。
- 110 个 `bootstrap()` 的调用顺序收拢成两级：`FoodIndustrial.init()` 调各层的目录，各层的目录调各模块的入口。
- 内容模块之间的 28 处引用里有 16 处指向物料，物料表下沉后大部分消失；余下的逐条判断，要么改掉，要么登记为允许。

### 4.5 P3 数据生成整理

- 模型、战利品、合成、物品定义的公用写法收进 `core.datagen`，删除各处的 8–9 份重复。
- 各模块的数据生成类移入 `data` 子包，29 处登记集中到 `Generators` 总表。
- 验收：生成物零差异。

### 4.6 P4 配方按领域

- 20 个配方文件按第 3.6 节重新归类，配方的写法不变。
- 如果决定改配方 ID：1.20.1-forge、1.21.1-neoforge、26.1.2-neoforge 分别有 4,174、3,061、2,532 个 ID 变化（本模组 2,490、原版设备 42 各节点相同；他模组机器的镜像 1,642、529、0），I47–I49 文档里引用的 ID 同步更新。
- 验收：配方内容逐条相同（改 ID 时忽略 ID），配方检查通过。

### 4.7 P5 工具与资源

- `tools` 按第 3.7 节分组，加统一入口与说明；21 处 `sys.path.insert` 换成包内引用。
- 工具产出的资源移到 `src/main/resources-tools`，构建脚本加一个资源目录。
- 验收：用新入口全部重新生成，产出与移动前逐字节相同；三个 jar 的条目不变。

### 4.8 P6 拆大类

- 第 3.8 节的五个类，一次一个，各自独立提交。
- 每个都要过：现有测试、`MachinePerf` 前后对比、实机操作。
- 这一步风险最高，所以放在最后。前六步完成后结构已经可读，这一步可以按需暂停或只做一部分。

### 4.9 P7 收尾

- CONVENTIONS 新增“结构规范”一节，提交前自检改成跑架构测试；`CLAUDE.md`、`AGENTS.md` 的摘要同步。
- 59 份文档表头里的“代码位置”按对照表用脚本更新；正文保持历史原貌。
- `docs/machines/02` 第 2 节的包图更新。

## 5 风险、不做的事、对规范的改动

这次重做只动“东西放在哪、谁能引用谁”，不动玩家看得到的任何东西。

### 5.1 风险与对策

| 风险 | 对策 |
| --- | --- |
| 搬家漏改引用，某个节点编译不过 | 引用由脚本改写；三个节点都编译；非激活节点的预处理也要跑通 |
| 搬家或解环改变了类的初始化顺序，导致注册顺序、创造栏顺序或生成物变化 | P1 不动初始化顺序；P2 改顺序结构时，用 P0 记下的注册 ID 顺序清单和生成物哈希比对 |
| 存档、网络、配置不兼容 | 包名不进存档：方块实体、物品、菜单、配方类型都按注册 ID 保存。注册 ID、存档键、网络包、配置项一律不改 |
| 拆大类带来性能回退或行为差异 | 放在最后；一次一个；现有测试、`MachinePerf` 对比、实机操作三道关 |
| 历史文档里的类路径过时 | 表头的“代码位置”用脚本更新；`ARCHITECTURE.md` 附新旧包名对照；正文不改 |
| 与进行中的功能开发冲突 | P1 一次完成，期间不做功能；搬家脚本可以在新代码上重放 |
| 你电脑上的仓库留下旧文件 | 见第 6 节第 5 条 |

### 5.2 不做的事

- **不拆 Gradle 模块或源码集。** 三个节点、两套构建后端，拆了以后每个节点都要重新验证开发运行、数据生成和打包。边界改由架构测试强制。以后要拆（例如让数据生成不进 jar），有了清晰的 `data` 子包再拆会容易得多。
- **不改任何注册 ID、存档格式、网络包、配置项和玩家可见的文本。** 唯一的例外是配方 ID，由你决定。
- **不改内容的源头。** 设计文档里的表格仍然是物料、成品、香料的定义处。
- **不重新设计机器框架和配方框架。** 只移动和切分，不改它们的工作方式。
- **不重排 `docs/`。** I01–I55 保留为历史记录，只新增一张地图。
- **不顺手做功能或修问题。** 途中发现的问题记进 `docs/open-items.md`。

### 5.3 对 CONVENTIONS 的改动

- 第 2 节的核心规则不变：版本条件与加载器 import 只在 `platform`。
- 新增一条：`platform` 的子包与它服务的包同名。
- 第 2.1 节表格里的路径按新包名更新；可选模组联动仍在 `platform/compat/<模组>`。
- 第 7 节的提交前自检改成跑架构测试。
- 新增“结构规范”一节：四层、包结构、模块内部布局、入口类命名、大类的拆分线。

## 6 需要你决定的问题

**已定（2026-12-01，用户）：** 1 照此命名；2 品质放进 `core.quality`；3 改配方 ID；4 工具产出单独放；5 搬家脚本同步过去，由你在本机运行；6 P0–P2 期间暂停功能开发；7 五个大类都拆。另：具体的代码工作由 Opus 5.5 子代理做，主会话只负责验收。

七个问题，前两个决定 P0 能不能开始，其余可以到对应的步骤再定。每一条都给了我的建议。

1. **顶层命名。** 四层叫 `platform` / `core` / `content` / `compat`，外加 `api` 与 `dev`；`manual` 改 `content.handcraft`，`book` 改 `compat.guide`，`integration` 改 `compat.external`。建议照此；名字你可以换，结构不受影响。
2. **品质归哪一层。** 配方模型里本来就有品质和剂型两个字段，机器框架在结算时直接算品质。建议把品质、香型与剂型当作和纯度并列的机制放进 `core.quality`，成品、营养、代谢留在 `content.food`。另一种做法是框架只留挂接点，品质整个留在内容层，改动更大。
3. **配方 ID 是否改名。** `foodindustrial:batch1/quicklime` 改成按领域的 `foodindustrial:chemical/quicklime`，1.20.1 节点共 4,174 个（1.21.1 为 3,061，26.1.2 为 2,532）。建议改：模组版本还是 0.0.0，现在改没有兼容负担，发布以后再改会破坏整合包作者写的覆盖。
4. **工具产出的资源是否单独放。** 新增 `src/main/resources-tools`，与手写的 `src/main/resources` 分开。建议做；目录名可以换。
5. **搬家怎么落到你的仓库。** P1 会移动约 300 个文件，旧位置的文件要删。两种办法：你授权我在 FoodIndustrial 文件夹里删除文件；或者我把搬家脚本同步过去，你在本机运行一次。建议后者，这样 git 能识别出“移动”，文件历史不断。
6. **重做期间功能开发是否暂停。** 建议 P0–P2 期间暂停，P3 起可以和 I50 等成品批次穿插；新批次直接按新结构写。
7. **拆大类做到什么程度。** 五个都拆、只拆最大的两个，或者这次不拆。建议五个都拆，但放在最后，前面做完后再看一次是否还有必要。

还有一件小事不需要现在定：代码注释里 585 处计划编号。我的打算是不专门清理，搬到哪个文件，就把那里“只有编号、没有解释”的注释补成解释。
