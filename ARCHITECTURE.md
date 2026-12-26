# FI架构 · Food Industrial 架构总览

**FI架构**（FI 取自 Food Industrial）是本项目为 Stonecutter 单源码树设计的跨版本、跨加载器架构。四层依赖规则决定模块之间能引用谁，同名的 `platform` 子包负责隔离版本差异，R1–R5 架构测试检查这些边界。

本文描述项目现在的结构。架构重做（[docs/restructure-plan.md](docs/restructure-plan.md)，2026-12-01 批准）的 P0–P7 已于 2026-12-02 全部完成：代码在第 3 节的包里，依赖只向下、越层引用为零，由架构测试检查；数据生成在各模块的 `data` 子包；配方按领域归入 `content.recipes` 的 chemical、additive、food、flavor、culture，配方 ID 已随之改名；Python 工具按组放在 `tools/`、经 `tools/fi.py` 运行，工具写的资源在 `src/main/resources-tools`；五个大类（`MachineBlockEntity`、`MachineScreen`、`MetabolismClient`、`T0DeviceBlockEntity`、`RecipeProcessor`）按段拆成了组件；结构规范写进了 CONVENTIONS 第 12 节。规范以 [CONVENTIONS.md](CONVENTIONS.md) 为准，本文不重复。

## 1 项目是什么

一个 Minecraft 模组，一棵源码树，用 Stonecutter 构建四个节点：`1.20.1-forge`（Forge 47.4.0，默认 / 激活）、`1.21.1-neoforge`（NeoForge 21.1.235）、`26.1.2-neoforge`（NeoForge 26.1.2.109）、`26.4.1-neoforge`（NeoForge 26.4.1.5-beta，2026-12-22 加）。内容是食品添加剂、化工中间体和成品食品的生产线，共 46 台机器。

| 项 | 数量（2026-12-02 实测，重做完成后） |
| --- | --- |
| 主代码 `src/main/java` | 519 个 Java 文件（含 42 个 `package-info.java`），73,527 行 |
| 测试 `src/test/java` | 29 个文件，4,238 行 |
| Python 工具 `tools` | 79 个 `.py` 文件，20,723 行 |
| 数据表 `src/main/resources-tools/foodindustrial/*.json` | 10 张 |
| `src/main/resources-tools`（工具写的资源） | 5,342 个文件 |
| `src/main/resources`（手写的资源） | 4 个文件 |
| 1.20.1 节点的生成资源（不含 `.cache`） | 33,955 个文件，其中配方 JSON 14,386 个 |

仓库根目录：

| 目录 | 内容 |
| --- | --- |
| `src/main/java/com/tonywww/foodindustrial` | 全部 Java 代码（四个节点共用） |
| `src/create05/java` | 只给 `1.20.1-forge` 的机械动力 0.5.1 桥接（CONVENTIONS 第 6 节） |
| `src/main/resources` | 手写的资源：`META-INF/mods.toml`、`META-INF/neoforge.mods.toml`、`pack.mcmeta`、mixin 配置 |
| `src/main/resources-tools` | Python 工具写的资源：数据表、贴图、方块状态与模型（不手改，用 `tools/fi.py` 重新生成） |
| `src/test/java` | 不启动 Minecraft 的 JUnit 测试 |
| `versions/<节点>/` | 节点的 `gradle.properties` 与数据生成输出 `src/generated/resources` |
| `tools/` | Python：导出数据表（`export/`）、画贴图（`art/`）、方块模型与 Blockbench（`models/`）、报表（`reports/`）、录片与截图（`trailer/`，含一个不随模组发布的驱动模组），公用部分在 `lib/`；统一入口 `tools/fi.py`，说明在 `tools/README.md` |
| `docs/` | 设计文档（`additives`、`foods`、`machines`）与实装计划（`implementations`） |

## 2 四层与一条规则

规则只有一条：**依赖只能向下。** 每一层只能引用它下面的层。

```text
层      业务包（platform 以外）              platform 里的另一半
------  -----------------------------------  ---------------------------------
外围    FoodIndustrial（入口） compat/ dev/  platform/ModEntrypoint（入口）
                                             platform/compat/<模组>/
  |
  v
内容    content/                             platform/world/
  |
  v
框架    core/  api/                          platform/purity/  platform/recipe/
                                             platform/machine/  platform/gui/
  |
  v
适配    core/ModInfo（模组 ID 与日志）       platform 地基：根目录、item/ fluid/
        core/data/ storage/ text/            player/ data/ network/ datagen/
                                             client/ mixin/
```

**platform 的“两半”规则。** `platform` 的子包与它服务的包同名，两半合起来算一个模块，层级跟业务那一半走：`platform.machine` 对 `core.machine`，属于框架层；`platform.world` 对 `content.world`，属于内容层；`platform.compat.jei` 属于外围。没有同名业务包的部分（根目录、`item`、`fluid`、`player`、`data`、`network`、`datagen`、`client`、`mixin`）是最底下的地基。这条规则只给 `platform` 内部定次序，不改变“版本条件只在 `platform`”。

| 层 | 顶层包 | 管什么 | 不允许 |
| --- | --- | --- | --- |
| 外围 | `compat`、`dev`、入口类 | 其他模组的联动、开发命令、把各层接起来 | 被下面三层引用 |
| 内容 | `content` | 每一样具体的东西：物料、机器、手工设备、食品、世界、配方 | 引用 `compat`；内容模块之间随意互相引用 |
| 框架 | `core` | 机制与框架：纯度、品质、配方、机器、界面 | 出现任何具体的机器、物料或食物 |
| 适配 | `platform` 地基；`core` 的根目录（`ModInfo`）与 `data`、`storage`、`text` | 各节点的 API 差异；各层都要用的基础类型 | 写业务规则 |

`api` 是纯度对外的门面，与 `core.purity` 算同一个模块。

越层引用为零（P2 起），`baseline.txt` 为空。内容模块之间有 7 处设计上需要的引用（例如木桶沉淀酒石、海水泵用取水配方），逐条写明原因，登记在 `layers.txt` 的 `allow` 行。入口类 `FoodIndustrial` 与加载器入口 `platform.ModEntrypoint` 只做装配，只有外围能引用它们（规则 R2）；各层要用的模组 ID 与日志在 `core.ModInfo`。

## 3 包结构

### 3.1 包结构

```text
com.tonywww.foodindustrial
├─ FoodIndustrial          入口：init() 依次启动各层的目录 Core、Content、Compat（开发环境再启动 DevTestContent）
├─ api/                    对外接口（纯度）
├─ platform/               版本与加载器适配，唯一能写 //? 的地方
│  ├─ （根）               加载器入口 ModEntrypoint、注册、事件、配置、标识
│  ├─ item/ fluid/ player/ data/ network/ datagen/ client/ mixin/    地基
│  ├─ purity/ recipe/ machine/ gui/   core 各模块的另一半
│  ├─ world/                          content.world 的另一半（含 client/ 里的动物模型与渲染）
│  ├─ dev/                            dev 的另一半：各节点的 GameTest 接入
│  └─ compat/<模组>/                  JEI、Jade、Patchouli、机械动力、他模组机器
├─ core/                   框架与机制，不认识具体内容
│  ├─ ModInfo                         模组 ID 与日志，最底层
│  ├─ Core                            框架目录：在内容之前启动的框架模块；框架的数据生成器表
│  ├─ data/ storage/ text/            基础类型
│  ├─ registry/                       创造栏、共享标签
│  ├─ datagen/                        数据生成的登记点 Generators 与公用写法 Models、Loot、Crafting、Tags、Features、Json
│  ├─ material/                       物料表的结构与读取
│  ├─ purity/                         纯度
│  ├─ quality/                        品质、香型与剂型
│  ├─ recipe/                         配方模型、匹配、结算；gen/ 配方的写法与检查
│  ├─ machine/                        机器框架：definition、component、processing、entity、block、display、tool
│  └─ gui/                            界面框架：菜单、布局、屏幕、配方页
├─ content/                内容
│  ├─ Content                         内容目录：每个模块的入口一行，顺序就是注册顺序；在内容之间注册的框架部分也由它启动；内容的数据生成器表
│  ├─ material/                       物料注册、标签（入口 Materials）
│  ├─ machine/                        workshop、mechanical、chemical、bio、kitchen 五组共 46 台（入口 <组>Machines）
│  ├─ handcraft/                      T0 手工工具与设备（入口 Handcraft）
│  ├─ logistics/                      储罐、气瓶（入口 Logistics）
│  ├─ food/                           成品、半成品、营养、代谢、香精、食具（入口 Foods）
│  ├─ world/                          矿石、作物、动物、世界交互（入口 World）
│  └─ recipes/                        全部配方（入口 Recipes），按领域：chemical、additive、flavor、food、culture（入口 Chemicals、Additives、FlavorRecipes、FoodRecipes、Cultures）
├─ compat/                 联动里与版本无关的部分：他模组机器、手册内容；Compat 是联动目录，也列出手册的数据生成器
└─ dev/                    开发命令与测试内容；gametest/ GameTest（I41、I42），data/ 测试内容的模型
```

### 3.2 旧包 → 新包

搬家前 `com.tonywww.foodindustrial` 下有 16 个顶层包和入口类 `FoodIndustrial`。P1 的搬家用的是对照表 [tools/restructure/moves-applied.tsv](tools/restructure/moves-applied.tsv)（51 条包规则、41 条类规则）；P1–P6 全部的移动与改名（旧包 → 现在的包，每个类，`tools` 的每个文件）在 [tools/restructure/renames.tsv](tools/restructure/renames.tsv)，读旧文档时用它找现在的位置。下表是按包的概要。

| 搬家前 | 去向 | 说明 |
| --- | --- | --- |
| `core`（`data`、`storage`、`text`、`purity`） | 不动 | |
| `api` | 不动 | |
| `registry` | `core.registry` | |
| `recipe` | `core.recipe`、`core.recipe.gen` | 模型与运行一处，生成与检查一处 |
| `content` 根目录的 `Batch`、`Chem`、`ContentRecipe`、`Workbench` | `core.recipe.gen` | 配方的写法，不是内容 |
| `machine` 的 `definition`、`component`、`processing`、`entity`、`block`、`display`、`tool` | `core.machine.*` | 机器框架 |
| `machine` 的 `workshop`、`mechanical`、`chemical`、`bio`、`kitchen` | `content.machine.*` | 46 台机器 |
| `gui` | `core.gui` | 只属于某一种内容的页面跟着内容走 |
| `food.quality`，`food.flavor` 里的类型 | `core.quality` | |
| `material` 的 `MaterialDef`、`MaterialTable` | `core.material` | 表的结构与读取 |
| `material` 其余、`material.tags` | `content.material` | 注册与标签 |
| `manual` | `content.handcraft` | T0 手工设备，不是手册 |
| `logistics` | `content.logistics` | |
| `food` 其余 | `content.food` | |
| `world` | `content.world` | |
| `content.batch1`–`batch5`、`food1`–`food3`、`flavors` | `content.recipes.*` | P1 先原样换到 `content.recipes.<原名>`；P4 按领域归入 chemical、additive（GB 2760 附录 D 一类一个类）、food（食品大类一个类）、flavor、culture，配方 ID 随之改名（对照表 `tools/restructure/recipe-ids.tsv`） |
| `integration` | `compat.external` | |
| `platform.compat.integration` | `platform.compat.external` | 与 `compat.external` 成对 |
| `book` | `compat.guide` | Patchouli 手册的内容生成 |
| `devtest` | `dev` | |
| `platform` 根目录的 34 个类 | 按职责分进 `item`、`fluid`、`player`、`data` 等子包 | 根目录只留入口、注册、事件、配置、标识 |

上表没有覆盖的旧类（例如 `content` 根目录的 `Cultures`、`FoodTiers`、`ModContent`、`SlotFit`，`machine` 根目录的 `MachineData`、`MachinePerf`、`ModMachines`、`MultiblockRegistry`，`core` 根目录的 `Tier`）去向见对照表；其中 `Cultures`、`FoodTiers` 在 P4 又分别移到 `content.recipes.culture`、`content.recipes.food`。

## 4 模块内部的统一布局

```text
<模块>/
├─ （根）              声明与运行逻辑
├─ client/             只在客户端运行：屏幕、渲染、HUD
├─ data/               只在数据生成时运行：模型、战利品、合成、手册页
└─ package-info.java   一段话：这个模块是什么，入口是哪个类
```

- 每个内容模块只有一个入口类，名字就是模块名（`WorkshopMachines`、`Handcraft`、`Logistics`）。
- `data` 只被数据生成和所在层目录的生成器表引用，运行逻辑不引用它（规则 R5）。
- `client` 只被客户端代码引用，或在 `Platform.isPhysicalClient()` 判断内调用（规则 R3）。

现状：

- 客户端代码都在各自的 `client` 子包（如 `core/gui/client`、`core/quality/client`、`content/machine/bio/client`）。
- 数据生成类都在 `data` 子包：机器每组一个（`content/machine/<组>/data`），另有 `content/material/data`、`content/world/data`（矿石、作物、动物、来源与世界交互共用）、`content/food/data`、`content/handcraft/data`、`content/logistics/data`、`core/machine/data`。框架自己的生成器（`core/purity/PurityData`、`BundledPurityRules`，`core/text/Lang`，`core/recipe/gen/RecipeGen`）和手册 `compat/guide/ManualBook` 留在原处。
- 每个内容模块一个入口：`Materials`、`World`、`Logistics`、`Handcraft`、`Foods`、`Recipes` 和五个机器组。`World` 分两次调用（`bootstrap`、`afterRecipes`），因为世界交互要在配方之后注册。框架模块的入口没有统一：`core.text` 有 `Lang` 与 `ConditionVocabulary` 两个，`core.quality` 没有。
- 42 个 `package-info.java`：`layers.txt` 的每个模块一个，加五个机器组（P3）与五个配方领域（P4）。
- `client` 没有写成“只被入口引用”的规则：通用代码里有 17 处在 `Platform.isPhysicalClient()` 判断内调用客户端代码，都符合 R3；把它们都挪进入口会改变客户端启动的顺序。

## 5 规则怎么执行

| 手段 | 状态 | 管什么 |
| --- | --- | --- |
| 版本条件规则（[CONVENTIONS](CONVENTIONS.md) 第 2 节） | 现行 | `//?`、`/*?` 与加载器 import 只在 `platform`；业务代码只调 `platform` 的语义化 API |
| 提交前自检（CONVENTIONS 第 7 节） | 现行（P7 起） | 跑 `ArchitectureTest`；它的规则 R4 就是原来的 PowerShell 搜索：`platform` 以外不许有版本条件与版本相关类型 |
| 结构规范（CONVENTIONS 第 12 节） | 现行（P7 起） | 四层与依赖、包与模块布局、入口类、大类的参考线、架构测试各条规则的含义 |
| `ArchitectureTest`（`src/test/java/com/tonywww/foodindustrial/`，随每个节点的 `test` 运行） | 现行（P0 起） | 读源码里的引用，对照层次表 `src/test/resources/architecture/layers.txt`：层的次序、客户端代码的可见性、版本条件的位置、包名与目录一致。越界引用的基线 `baseline.txt` 只许减少，P2 起为空；入口只能被外围引用（R2，不设基线）；内容模块之间允许的引用写在 `layers.txt` 的 `allow` 行，每行一条理由，用不到的允许行也算失败；包名里有 `data` 一段的数据生成类只被数据生成和 `layers.txt` 里 `data-wiring` 的类（`content.Content`）引用（R5，不设基线；`core.data`、`platform.data` 声明为 `not-data`） |
| 注册顺序清单 `versions/<节点>/src/generated/registry-order.txt` | 现行（P0 起） | 数据生成时写出每个注册表里本模组 ID 的顺序和创造栏内容；重构后这份文件不许变 |
| 关口脚本 `tools/restructure/gate.sh` | 现行（P0 起） | 一条命令跑完每一步的验收：四节点编译、数据生成零差异、测试；`jars`、`compare` 比对 jar 条目 |
| 实装计划表头的“代码位置”（`tools/restructure/code_locations.py --check`） | 现行（P7 起） | 表头里的包、类与路径都存在 |

## 6 内容管线

物料、成品、香料的源头是设计文档里的 Markdown 表格。表格经 Python 导出为 JSON 数据表，Java 启动时读表注册，数据生成再写出配方、模型、标签和语言文件。

```text
docs/ 设计文档的表格
   |  python tools/fi.py export（第 6.2 节）
   v
src/main/resources-tools/foodindustrial/*.json     10 张数据表，随 jar 发布
   |                     \
   |                      \ python tools/fi.py art
   |                       v
   |                  src/main/resources-tools/assets/foodindustrial/textures/
   |  Java：启动时读表，注册物品、流体、方块
   |  Java：数据生成（runData）时各模块的生成器写出资源
   v
versions/<节点>/src/generated/resources      配方、模型、标签、语言、纯度数据
```

两种生成物、两套重新生成的命令：改了设计文档的表格，先跑 `python tools/fi.py export`（或其中一步），再跑四个节点的数据生成。`python tools/fi.py check` 检查工具写的文件是否都已重新生成。

### 6.1 例子：生石灰 `quicklime`

| 站 | 文件 | 内容 |
| --- | --- | --- |
| 设计文档 | `docs/additives/09-chemical-formulas.md` 第 98 行 | 表格行：`quicklime`、氧化钙（生石灰）、`CaO`、固、GT 名 quicklime、英文名、化学品、纯度类别 K1 |
| 导出脚本 | `tools/export/materials.py`（`python tools/fi.py export materials`） | 读 09 与 08 的表；贴图种类由 `tools/art/groups.py` 给出 |
| 数据表 | `src/main/resources-tools/foodindustrial/materials.json` | `"id": "quicklime"`，`formula` `CaO`，`category` `chemical`，`tag` `chemicals/quicklime`，`purity.category` `foodindustrial:k1_inorganic`，`texture` `powder` |
| 读表 | `core/material/MaterialTable.java` | 从 jar 读 `/foodindustrial/materials.json` |
| 注册 | `content/material/ModMaterials.java` | 每个物料一个 `PlatformRegistry.item(...)`，并登记名字（`Lang.addName`） |
| 数据生成 | `content/material/data/MaterialData.java`、`TagData.java` | 物品模型与标签；在 `content/Content.java` 的生成器表里登记（`materials`、`tags`） |
| 配方 | `content/recipes/chemical/Inorganics.java` 第 39–41 行（`calcium()`）；`content/handcraft/ManualRecipes.java` 第 309–310 行 | 窑炉煅烧碳酸钙或石灰石；T0 与原版熔炉、高炉的手工路线 |
| 贴图 | `tools/art/generate.py`（`fi.py art items`）→ `src/main/resources-tools/assets/foodindustrial/textures/item/quicklime.png` | 用 `tools/art/templates/item_powder.png` 着色；哈希记在 `tools/art/generated.json` |

上表的 Java 路径都在 `src/main/java/com/tonywww/foodindustrial/` 下。1.20.1 节点生成的文件（`versions/1.20.1-forge/src/generated/resources/` 下）：

| 文件 | 写它的类 |
| --- | --- |
| `data/foodindustrial/recipes/chemical/quicklime.json`、`chemical/quicklime_from_limestone.json` | `core/recipe/gen/RecipeGen.java`（`chemical.Inorganics` 登记的生成器） |
| `data/foodindustrial/recipes/manual/quicklime.json`、`recipes/vanilla/furnace/manual/quicklime.json`、`recipes/vanilla/blast_furnace/manual/quicklime.json` | 同上（`ManualRecipes`） |
| `data/foodindustrial/tags/items/chemicals/quicklime.json`、`data/forge/tags/items/dusts/quicklime.json`、`data/c/tags/items/dusts/quicklime.json` | `content/material/data/TagData.java`（按 `content/material/tags/ModTags.java`、`TagPlan.java` 的计划） |
| `data/foodindustrial/purity_materials/quicklime.json` | `core/purity/PurityData.java` |
| `assets/foodindustrial/models/item/quicklime.json` | `content/material/data/MaterialData.java` |
| `assets/foodindustrial/lang/zh_cn.json`、`en_us.json` 中的 `item.foodindustrial.quicklime` | `core/text/Lang.java`（名字由 `content/material/ModMaterials.java` 登记） |

1.21 起的节点数据目录是单数（`recipe`、`loot_table`），路径相应不同。P4 起配方 ID 按领域改名：原来的 `batch1/quicklime` 现在是 `chemical/quicklime`（对照表 `tools/restructure/recipe-ids.tsv`）。

### 6.2 脚本、数据表与来源

数据表（`src/main/resources-tools/foodindustrial/`；每个脚本由 `python tools/fi.py export <步骤>` 运行，步骤名见 `tools/README.md`）：

| 数据表 | 写它的脚本 | 读的文档或输入 | Java 读者（`src/main/java/com/tonywww/foodindustrial/` 下） |
| --- | --- | --- | --- |
| `materials.json` | `tools/export/materials.py` | `docs/additives/09`、`08` §C；`tools/export/inputs/intermediates.json` | `core/material/MaterialTable.java` |
| `purity_categories.json` | 同上 | `docs/additives/10` §1.4 | `core/purity/PurityData.java` |
| `tag_imports.json` | 同上 | `docs/additives/08` §A、§B | `content/material/tags/TagImports.java` |
| `foods.json` | `tools/export/foods.py` | `docs/additives/12-finished-products.md`；`tools/export/inputs/forms.json` | `content/food/FinishedFoods.java` |
| `food_nutrition.json` | `tools/export/food_nutrition.py` | `tools/export/nutrition/batch*.json`、`sources.json` | `content/food/FoodNutrition.java` |
| `additive_functions.json` | `tools/export/additive_functions.py` | `docs/additives/02-gb2760-additive-list.md` | `core/quality/AdditiveFunctions.java` |
| `flavor_notes.json` | `tools/export/flavor_notes.py` | `docs/foods/12-flavor-groups.md` | `core/quality/Flavors.java` |
| `flavors.json` | `tools/export/flavors.py` | `docs/additives/18-batch-5-flavors.md`、`19-batch-5-synthetic-flavors.md` | `content/recipes/flavor/FlavorRecipes.java` |
| `tag_names.json` | `tools/export/tag_names.py` | `docs/tag-names.md` §2 | `core/text/TagNames.java` |
| `world_sources.json` | `tools/export/world_sources.py` | `docs/additives/08-raw-materials.md` §C | `content/world/source/SourceTable.java` |

资源文件夹（`src/main/resources-tools/assets/foodindustrial/` 下；`python tools/fi.py art`、`fi.py models` 运行这些脚本）：

| 脚本 | 写到 | 依据 |
| --- | --- | --- |
| `tools/art/generate.py` | `textures/item/`（物料、成品）、`textures/block/`（流体） | `materials.json`、`foods.json`、`tools/art/templates/` |
| `tools/art/item_art.py`、`flavoring_art.py`、`food_tool_art.py`、`ingredient_art.py` | `textures/item/` | `docs/texture-requirements.md` |
| `tools/art/metabolism_icons.py` | `textures/gui/metabolism/` | |
| `tools/art/draw/run.py` | `textures/block/`（脚本画的机器贴图） | CONVENTIONS 第 11 节 |
| `tools/art/reference/run.py` | `textures/block/`、`textures/item/` | 参考图包，`docs/texture-requirements.md` |
| `tools/art/placeholders/machines.py`、`manual.py`、`logistics.py` | `textures/block/`、`textures/item/` 的占位贴图 | |
| `tools/art/gui/gui_textures.py`、`recipe_textures.py` | `textures/gui/` | `docs/machines/04-gui.md` |
| `tools/models/install.py` | `models/block/<id>_shape.json` | `tools/models/machines.py` 与 Blockbench 导出 |
| `tools/models/world_assets.py`、`source_assets.py` | `blockstates/`、`models/`、`textures/` | `tools/export/world_sources.py` |

## 7 三种资源目录

| 目录 | 谁写 | 能手改吗 | 状态 |
| --- | --- | --- | --- |
| `src/main/resources` | 人 | 能 | 现行。4 个文件：`META-INF/mods.toml`、`META-INF/neoforge.mods.toml`、`pack.mcmeta`、`foodindustrial.mixins.json` |
| `src/main/resources-tools` | Python 工具（`tools/fi.py`） | 不能，改设计文档或脚本后重新生成 | 现行（P5 起）。5,342 个文件：贴图 3,373 个、模型与方块状态 1,953 个、数据表 10 张、流体贴图的 `.mcmeta` 6 个。两个构建脚本把它加为主源码集的第二个资源目录（同一路径不能同时在两个目录里），数据生成以 `--existing` 读取 |
| `versions/<节点>/src/generated/resources` | Java 数据生成 | 不能 | 现行；四个节点各一份，开发运行与打包原地读取（CONVENTIONS 第 5 节） |

## 8 我要找某样东西，去哪

Java 路径在 `src/main/java/com/tonywww/foodindustrial/` 下。

| 我要找 | 在哪 |
| --- | --- |
| 一台机器的定义 | `content/machine/<组>/<组>Machines.java`（如 `content/machine/workshop/WorkshopMachines.java`；厨房另有 `KitchenLines.java`），用 `MachineDefinition.builder(...)` 声明 |
| 机器怎么运行、怎么存档 | `core/machine/entity/MachineBlockEntity.java`（装配与委托：设置 `MachineSettings`、运行条件 `MachineConditions`、调度 `MachineScheduler`、自动输入输出 `MachineAutomation`、各面的自动化视图 `MachineViews`、存档 `MachinePersistence`）、`core/machine/processing/RecipeProcessor.java`（匹配 `RecipeMatcher`、结算 `RecipeSettlement`）；版本相关的存取在 `platform/machine/PlatformBlockEntity.java` |
| 机器界面 | `core/gui/`、`core/gui/client/MachineScreen.java`（布局与分发：输入输出面板 `IoPanel`、`RedstonePanel`、结构页 `StructurePage`、状态行与面板文字 `MachineInfo`、主窗口提示 `WindowTooltips`）；某种机器自己的界面部件在它的模块里登记（`core/gui/MachineAddons.java`，例如 `content/machine/bio/BioWindow.java`） |
| T0 设备的交互、加工与存档 | `content/handcraft/T0DeviceBlockEntity.java`（交互 `DeviceInteraction`、就地加工 `DeviceProcessing`、存档 `DevicePersistence`） |
| 代谢的 HUD、统计页与食物提示 | `content/food/metabolism/client/`（入口 `MetabolismClient`；`MetabolismHud`、`BodyPanel`、`BodyCard`、`FoodTooltip`） |
| 一种产品的配方 | 化学品 `content/recipes/chemical/`；添加剂 `content/recipes/additive/`（GB 2760 附录 D 一类一个类，营养强化剂分 `Vitamins`、`Minerals`、`OtherNutrients`，可选精制在 `Refining`）；成品 `content/recipes/food/`（食品大类一个类，香精调配 `FlavoringBlends`）；香料 `content/recipes/flavor/`；菌种 `content/recipes/culture/`；T0 手工 `content/handcraft/ManualRecipes.java` |
| 一种物料的定义 | `docs/additives/09`、`08` §C 的表 → `materials.json` → 读表 `core/material/MaterialTable.java`，注册 `content/material/ModMaterials.java` |
| 一种成品的定义 | `docs/additives/12` 的表 → `foods.json` → `content/food/FinishedFoods.java` |
| 纯度怎么结算 | `core/purity/`、`api/purity/`、`core/recipe/PurityRule.java` |
| 品质怎么结算 | `core/quality/`（`QualityRules.java`；一次加工的品质结算 `QualitySettlement.java`；堆叠上的品质读写 `FoodStacks.java`，香型与剂型 `Flavors.java`） |
| 某个 API 的版本差异 | 地基在 `platform/` 根目录（8 个类）与 `item/`、`fluid/` 等子包；某个模块的适配在同名子包（`platform/machine`、`platform/world` 等，CONVENTIONS 第 2 节第 7 条） |
| JEI | `platform/compat/jei/FoodIndustrialJeiPlugin.java`；与版本无关的配方页 `core/gui/client/recipe/RecipePage.java`、品质面板 `core/gui/QualityPanel.java`、信息页 `core/gui/RecipeInfo.java`；只属于某种内容的页面在该内容的 `client` 包（如 `content/world/client/WorldPage.java`）；计数核对 `compat/JeiCounts.java`（I54） |
| Jade | `platform/compat/jade/FoodIndustrialJadePlugin.java` |
| Patchouli 手册 | 内容 `compat/guide/ManualBook.java`，成品章节 `compat/guide/FoodChapter.java`（I54）；接入 `platform/compat/patchouli/PatchouliBooks.java` |
| 他模组机器跑本模组配方 | `compat/external/`、`platform/compat/external/`（农夫乐事的厨锅与砧板 I54） |
| 成品的路线、带品质的物品、覆盖报表 | `content/recipes/food/FoodGraph.java`（数据生成的配方图）、`content/recipes/RecipeCoverage.java`（`coverage_report.md`） |
| 一张贴图 | `src/main/resources-tools/assets/foodindustrial/textures/`；画它的脚本见第 6.2 节（`tools/art/`） |
| 世界生成与植物 | 世界生成的数据 `content/world/data/ModWorldgen.java`、`SourceWorldgen.java`；来源表 `content/world/source/SourceTable.java`；方块类与开关在 `platform/world/`（`PlatformPlants`、`HarvestPlantBlock`、`PlatformWorldgen` 等） |
| 开发命令 | `dev/DevCommands.java` 等 |
| GameTest | 测试 `dev/gametest/`（`KitchenLineTests` I42、`KitchenMachineTests` I41）；各节点的接入 `platform/dev/PlatformGameTests.java`；运行 `:<节点>:runGameTestServer`（CONVENTIONS 第 7 节） |
| 测试 | `src/test/java/com/tonywww/foodindustrial/`（按被测包分目录；架构测试在根目录） |
| 谁可以依赖谁 | `src/test/resources/architecture/layers.txt`；规则见 CONVENTIONS 第 12 节 |
| 旧文档里的包名、类名现在在哪 | `tools/restructure/renames.tsv`（P1–P6 的全部移动与改名）；实装计划表头的“代码位置”已是现在的包名 |
| 数据生成的登记 | 登记点 `core/datagen/Generators.java`；三个层目录各有一张生成器表 `generators()`：`core/Core.java`（纯度数据与规则、语言文件）、`content/Content.java`（内容）、`compat/Compat.java`（手册）。表里的次序就是数据生成的次序 |
| 某个模块的数据生成 | 模块的 `data` 子包（第 4 节）；公用写法在 `core/datagen/`（`Models`、`Loot`、`Crafting`、`Tags`、`Features`、`Json`） |
| 一个模块是什么、入口是哪个类 | 模块目录下的 `package-info.java` |
| 模块的初始化顺序 | `FoodIndustrial.init()` 依次调各层的目录 `core/Core.java`、`content/Content.java`、`compat/Compat.java`，目录再调各模块的入口（如 `content/material/Materials.java`、`content/food/Foods.java`）。注册顺序必须不变，所以在内容之间注册的框架部分（`ProcessTypes`、`ModMachines`、`ModMenus`）也由 `Content` 在原来的位置启动，原因写在 `Content` 的类注释里 |
| 模组 ID、日志 | `core/ModInfo.java` |

## 9 代码与文档里的编号

| 编号 | 指什么 | 清单在哪 |
| --- | --- | --- |
| `T0`–`T4` | 设备档次：T0 手工与原版设备，T1 作坊，T2 机械化，T3 化工，T4 生物 / 精细 | `docs/machines/01-recipe-types.md` 第 1 节；代码 `core/Tier.java` |
| `M01`–`M54` | 机器 | 添加剂线 `docs/additives/06-machines.md`、`docs/machines/01-recipe-types.md` 第 4.1 节；成品线 `docs/machines/05-final-design.md` 第 2.2 节 |
| `H01`–`H16` | T0 手工工具（H01–H09）、世界交互（H10–H15）、手摇海水泵（H16） | `docs/additives/07-manual-crafting.md` |
| `R01`–`R29` | 配方类型 | R01–R19 `docs/machines/01-recipe-types.md` 第 2 节；R20–R29 `docs/machines/05-final-design.md` 第 1.1 节 |
| `W01`–`W03` | 世界交互配方类型：方块转化、割取、取水 | `docs/machines/01-recipe-types.md` 第 2、3.3 节 |
| `P01`–`P105` | 工艺 | `docs/additives/05-processes.md` |
| `K0`–`K12` | 纯度类别（物料的档位界限） | `docs/additives/10-purity-jei-ae2.md` 第 1.4 节；各物料的类别在 09 表的“纯度类别”列 |
| `I01`–`I55` | 实装计划 | `docs/implementations/README.md`，文件 `docs/implementations/I<NN>-*.md` |

代码注释里的计划编号（如 `I37`）指向 `docs/implementations` 里对应的实装计划（2026-12-02 用户定：保留，不改写）。

## 10 当前状态

| 步骤 | 内容 | 状态 |
| --- | --- | --- |
| P0 | 地图与护栏：本文、`ArchitectureTest` 与越界基线、注册顺序清单、关口脚本、搬家脚本与对照表 | 完成 |
| P1 | 搬家：按对照表移动文件、改写 import，只移动不改逻辑 | 完成 |
| P2 | 解环：改引用方向，架构测试基线清零；`FoodIndustrial` 拆成常量与装配 | 完成 |
| P3 | 数据生成整理：公用写法收进 `core.datagen`，生成类移入 `data`，登记集中到 `Generators`；每个内容模块一个入口 | 完成 |
| P4 | 配方按领域：配方文件归入 `content.recipes`，配方 ID 改名 | 完成 |
| P5 | 工具与资源：`tools` 分组并加统一入口 `tools/fi.py`，工具产出移到 `src/main/resources-tools` | 完成 |
| P6 | 拆大类：`MachineBlockEntity`、`MachineScreen` 等五个类 | 完成 |
| P7 | 收尾：CONVENTIONS 新增结构规范，文档表头的代码位置更新 | 完成 |

重做已全部完成（2026-12-02）。每一步的细节、验证与和计划的出入见 [docs/restructure-plan.md](docs/restructure-plan.md)；以后结构有变，同时更新本文与 CONVENTIONS 第 12 节。
