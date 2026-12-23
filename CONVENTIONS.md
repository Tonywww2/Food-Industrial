# Food Industrial 项目规范

本项目用 **Stonecutter** 维护一棵源码树，同时构建四个版本节点。本文件是强制规范；新代码、重构和 AI 代理生成的代码都必须遵守。

## 1. 版本节点

| 节点（project） | Minecraft | 加载器 | Java | 构建脚本 / 后端 |
|---|---|---|---|---|
| `1.20.1-forge`（**默认 / 激活 / VCS 版本**） | 1.20.1 | Forge 47.4.0 | 17 | `build.gradle.kts`（Architectury Loom） |
| `1.21.1-neoforge` | 1.21.1 | NeoForge 21.1.235 | 21 | `build-neoforge.gradle.kts`（ModStitch + ModDevGradle） |
| `26.1.2-neoforge` | 26.1.2 | NeoForge 26.1.2.109 | 25 | `build-neoforge.gradle.kts`（ModStitch + ModDevGradle） |
| `26.4.1-neoforge`（2026-12-22 加） | 26.4.1 | NeoForge 26.4.1.5-beta（26.4 线还没有正式版） | 25 | `build-neoforge.gradle.kts`（ModStitch + ModDevGradle） |

- 节点的版本号、元数据范围和依赖全部在 `versions/<节点>/gradle.properties`；全局 mod 元数据在根 `gradle.properties`。
- 提交到 git 的 `src/` 永远是 `1.20.1-forge` 的形态（`vcsVersion`）。切换到其他节点调试后，**提交前必须 Reset 回 `1.20.1-forge`**。
- 工具链快照：Gradle 9.5.0（守护进程 JDK 25，见 `gradle/gradle-daemon-jvm.properties`）、Stonecutter 0.9.7、Architectury Loom 1.11.458、ModStitch 0.8.5、ModDevGradle 2.0.151（ModStitch 自带的 2.0.141 找不到 26.4 的 LWJGL，`build-neoforge.gradle.kts` 单独指定，2026-12-22）。本机需装有 JDK 17 / 21 / 25（或允许 foojay 自动下载）。

## 2. 核心规则：版本差异只能写在 `platform` 包

`com.tonywww.foodindustrial.platform`（含其子包）是唯一的兼容层。

1. **所有 Stonecutter 条件注释（`//? if …`、`//?} else {`、`/*? … */` 等）只能出现在 `platform` 包内。** `platform` 之外的 Java 文件不得出现任何 `//?` / `/*?`。
2. **加载器相关的 import 和类型只能出现在 `platform` 包内**：`net.minecraftforge.*`、`net.neoforged.*`、`@Mod`、`IEventBus`、`DeferredRegister`、`RegistryObject` / `DeferredHolder`、FML 事件、`ModList`、`FMLEnvironment` 等。
3. **在不同节点上签名或名称不同的 Minecraft API 只能在 `platform` 内直接调用**，例如：`ResourceLocation` / `Identifier`、`Item.Properties#setId`、`BlockBehaviour.Properties#setId`、`Item#use` 的返回类型、`appendHoverText` 签名、BlockEntity 的 NBT 存取（`saveAdditional`/`loadAdditional`，26.1 起 `ValueInput`/`ValueOutput`）、`AttributeModifier`、`registryOrThrow`/`lookupOrThrow`、`getMinBuildHeight`/`getMinY`、跨维度 `teleportTo`、渲染（26.1 起 extract/submit）等。
4. **业务代码（`platform` 以外的一切）只调用 `platform` 暴露的稳定 API 或辅助函数。** 需要的封装还不存在时，先在 `platform` 里新增一个**语义化**方法（按“做什么”命名，而不是按某个版本的 API 命名），四个节点都实现后，再在业务代码里调用它。
5. 业务代码不要写出版本相关的类型名。ID 用 `var` 接住 `PlatformIdentifier.id(...)` 的结果，或者用 `PlatformIdentifier.key(...)` 得到与版本无关的 `ResourceKey`；注册得到的对象一律用 `Supplier<T>` 持有。
6. 需要覆写签名随版本变化的方法（物品 tooltip、`use`、BlockEntity 存取、GeoEntity 等）时，在 `platform` 中提供基类（如 `PlatformItem`），由它覆写版本相关签名并转发给一个稳定的 protected 业务方法；业务类继承这个基类。
7. **`platform` 的子包与它服务的包同名**（2026-12-02）：一个业务模块的版本适配放在 `platform` 下同名的子包（`core.machine` ↔ `platform.machine`，`core.recipe` ↔ `platform.recipe`，`content.world` ↔ `platform.world`，联动 `compat` ↔ `platform.compat`），两半算一个模块，层跟业务那一半走（第 12 节）。没有同名业务包的部分是各层都能用的地基：根目录（入口、注册、事件、配置、标识、命令）与 `item`、`fluid`、`player`、`data`、`network`、`datagen`、`client`、`mixin`。新的适配放进同名子包或地基的子包，不在根目录平铺。

### 2.1 例外与归属

| 内容 | 放在哪里 | 说明 |
|---|---|---|
| `@Mod` 入口 | `platform/ModEntrypoint` | 只做接线：绑定事件、调用 `FoodIndustrial.init()`、挂注册表 |
| Mixin 类 | `platform/mixin`（`foodindustrial.mixins.json` 的 `package`） | Mixin 直接面对原版内部实现，允许使用 `//?`；保持很薄，逻辑委托给业务代码。只客户端用的放 `platform/mixin/client` |
| 可选模组联动（JEI、Jade、Patchouli、机械动力、Apothic Attributes，他模组机器 `external`） | `platform/compat/<模组>`；与版本无关的另一半在业务包 `compat/`（他模组机器的配方 `compat/external`，手册内容 `compat/guide`） | 各版本 API 往往完全不同；某节点没有该依赖时，用整文件 `//? if` 守卫排除，调用前先 `Platform.isModLoaded(...)` |
| 加载器 / 版本专属的数据生成适配 | `platform/datagen` | 数据生成的业务内容（配方、战利品的“是什么”）放业务包，通过 platform 适配器输出 |
| 数据生成的业务内容 | 所在模块的 `data` 子包（如 `content/machine/workshop/data`） | 公用写法用 `core/datagen` 的 `Models`、`Loot`、`Crafting`、`Tags`、`Features`、`Json`。生成器经 `core/datagen/Generators` 登记在所在层目录的 `generators()` 表里（`core.Core`、`content.Content`、`compat.Compat`），表里的次序就是数据生成的次序，改动后数据生成必须零差异。运行代码不引用 `data` 包（架构测试 R5） |

## 3. 现有 platform API

类名前没有子包的在 `platform` 根目录，其余写出子包（第 2 节第 7 条）。

| 类 | 用途 |
|---|---|
| `ModEntrypoint` | `@Mod` 入口；Forge 用无参构造器，经 `FMLJavaModLoadingContext.get()`、`ModLoadingContext.get()` 取事件总线与配置（构造器注入要 Forge 47.3.10 起，最低支持的 47.2.0 没有，2026-12-18），NeoForge 注入 `IEventBus` 与 `ModContainer` |
| `Platform` | `loaderName()`、`minecraftVersion()`、`isModLoaded(id)`、`isPhysicalClient()`、`isDevelopment()` |
| `PlatformIdentifier` | `id(path)`、`id(ns, path)`、`vanilla(path)`、`parse(str)`、`key(registry, path)` |
| `PlatformRegistry` | `register(registryKey, name, supplier)`、`item(...)`、`block(...)`、`blockItem(...)`、`placingItem(...)`（自有名称、放置方块的物品，如作物）、`doubleHighBlockItem(...)`（门）；1.21.2+ 自动设置物品/方块 ID 和方块物品描述前缀 |
| `PlatformEvents` | `onCommonSetup(Runnable)`、`onClientSetup(Runnable)`（主线程执行）、`onAxeStrip(...)` 等游戏事件 |
| `PlatformConfig` | `commonBoolean(section, name, comment, default)`：在模组构造期间（各模块的 `bootstrap()`）声明 `config/foodindustrial-common.toml` 的选项；`commonChoice(...)` 取一个允许值，`commonStringList(section, name, comment, default, allowed)` 取允许值组成的列表、可为空（I46）；`clientBoolean(...)`、`clientInt(section, name, comment, default, min, max)` 声明只在客户端读取的 `config/foodindustrial-client.toml` 的选项（I37） |
| `platform.world.PlatformWorldgen` | 放置过滤器 `foodindustrial:enabled` 的开关（`setSwitches`）；开发用的放置与统计 |
| `platform.world` | `PlatformPlants`（作物、野生植株、果丛、海草类、树苗、树叶、可去皮原木）、`PlatformWood`（木制方块与可燃性） |

| `platform.machine` | `PlatformBlockEntity`（存取、同步、ticker、`onLoaded` / `onRemoved` / 邻居更新钩子；`renderReach()` 让渲染器能画到方块外多少格，I37）、`PlatformEntityBlock`、`PlatformMemberBlock`（无方块实体的成员方块的放置 / 移除钩子）、`PlatformMachineCapabilities`、`PlatformNeighborCache` |
| `platform.recipe` | `PlatformRecipes`（业务 `MapCodec` 注册配方类型，`loaded`、`jsonOps`） |
| `platform.purity` | `PlatformIngredients`（纯度原料、原料编解码） |
| `platform.item.PlatformFuel` | 原版熔炉燃烧时间、燃烧后剩下的容器；`register(item, ticks)` 给本模组物品定燃烧时间（焦炭，2026-12-17）；`registerTagged(item, ticks)` 给原木、木板、树苗等靠原版标签当燃料的物品（26.4 起熔炉不看标签，要逐个登记；燃烧时间用 `WOOD_BLOCK` 等常量，2026-12-22）；`generator()` 返回需要时的数据生成器（1.20.1 由燃烧时间事件给，1.21 起写数据映射 `neoforge:furnace_fuels`，26.4 起是物品组件加数值提供器；由 `content.Content` 的生成器表登记） |
| `PlatformCommands` | 命令的物品参数（`itemArgument`、`item`）、文字与数字参数（`word`、`text`、`integer`、`longNumber`、`number`）和补全（`suggest`；26.4 起命令只收原版的参数类型，不能直接用 Brigadier 的，2026-12-22）、2 级权限（`gameMasters`）；带 `CommandBuildContext` 的注册用 `PlatformEvents.onRegisterCommands(CommandRegistrar)`（I34） |
| `platform.player` 的 `PlatformPlayerData`、`PlatformPlayerEvents`、`PlatformAttributes` | 随玩家存档的数据；玩家生命周期、吃喝、睡眠、交互拦截等事件，受到的伤害按比例调整（`setDamageTakenScale`，I46）；按语义属性加减带 ID 的临时修正（I35） |
| `platform.client.PlatformHud` | 相机角度、全屏遮罩、生存背包右侧的面板与按钮、Apothic Attributes 面板中的修正图标（I35） |
| `platform.client.PlatformPanels` | 浮在方块旁、朝向相机的平面面板：业务代码每帧往 `Panel` 里填矩形、物品图标、流体方块和文字，各节点的绘制在这里；`register(type, texture, textureSize, viewDistance, provider)`，可见距离为 0 时不产生任何逐方块开销（I37） |
| `platform.item.PlatformFoodData` | 成品的品质码与半成品键（1.20.1 NBT，1.21 起数据组件）；`scaleSaturation` 按品质系数改写 1.21 起物品上的食物组件（I38、I39） |
| `platform.recipe.PlatformCrafting` | 业务写的无序合成（`Grid`：匹配、产物、留在格里的工具与副产）包成各节点的原版合成配方（I38 的 `food_crafting`） |
| `platform.item.PlatformItem#saturationFactor` | 1.20.1 按物品数据给出饱和度系数（成品的品质档，I39）；1.21 起不用 |
| `platform.item.PlatformItem#craftingRemainderItem`、`platform.recipe.PlatformRecipeConditions.whenTagNotEmpty` | 物品自定的合成剩余物（装罐装瓶成品还回容器，I40）；配方只在某物品标签非空时加载（I40 的马口铁罐、铝罐；I49 起加工配方与工作台配方也可用，业务写 `ContentRecipe.whenTag`） |
| `platform.fluid.PlatformFluids.bind` 的牛奶流体 | 打开加载器的牛奶流体（Forge、NeoForge 的 `enableMilkFluid`），牛奶桶成为装 1,000 mB 牛奶的流体容器（I49） |
| `platform.item.PlatformItems#setModelVariant` | 物品模型的变体：原版自定义模型数据（1.20.1、1.21.1 由物品模型的 `custom_model_data` 覆写读，26.1 由 `minecraft:custom_model_data` 区间分派读第一个浮点数）；香精按剂型换贴图（I48） |
| `platform.fluid.PlatformPackagedFluids` | 瓶装、罐装的液体成品作只出不进的物品流体容器：`register(item, fluid, amount, container)`，被抽走后变回容器，流体带物品的品质（I47）；本模组的桶装流体也带品质 |
| `platform.world` 的 `HarvestPlantBlock`、`FruitLeavesBlock`、`WallNestBlock`、`PlantHarvest` | 按年龄（0–3）右键或剪刀采摘的果丛与草本、会开花结果的树叶、贴墙的巢；采摘规则由业务的 `PlantHarvest` 给出（I44） |
| `platform.world.PlatformAnimals`、`platform.world.client.PlatformAnimalModels`、`platform.world.client.PlatformAnimalRenderers` | 模组新生物（灵猫、河狸、鸭）：行为与实体类型仍复用原版基类（`Ocelot`、`Fox`、`Chicken`），客户端采用独立定制的成体/幼体原版 `EntityModel` 与高版本 Jappa Box-UV 贴图（I44，2026-11-28 升级定制模型） |
| `platform.data` 的 `PlatformLoot`、`PlatformTrades`、`PlatformEnchantments` | 往原版战利品表加奖池（业务给原版 JSON；1.20.1 按 JSON 子集构建）；村民出售（1.21 起为 `villager_trade` 数据，`generate` 写出）；“肢解”附魔的注册（1.20.1 代码、1.21 起数据）与等级查询（I44） |
| `platform.item.PlatformCompost.generator()` | 堆肥概率的数据生成器：1.21、26.1 从数据映射 `neoforge:compostables` 读概率，返回它的生成器；1.20.1 为空（通用初始化时填原版表），26.4 起也为空（概率是物品组件）。由 `content.Content` 的生成器表登记 |
| `PlatformEvents.onLivingDrops`、`platform.world.PlatformPlants.sapling(feature, sand)`、`platform.datagen.PlatformDatagen.Kind.ENTITY_LOOT` | 生物死亡时的额外掉落；可种在沙上的树苗；生物战利品表的数据路径（I44） |
| `platform.machine.PlatformHazards`、`platform.item.PlatformItem(properties, drunk)` | 排放有毒气体的后果（I56）：数据包伤害类型的伤害、反胃、中毒、是否免疫（1.20.1 亡灵按生物类型，1.21 起按实体类型标签）；喝而不吃的物品（1.20.1、1.21.1 覆写使用动画与吃完的音效，26.1 换成原版“喝”的可食用组件） |
| `platform.item.PlatformBlocks` | 新方块的属性：`of(Sound)`、`copy(方块)`、`noCollision(...)`、`experienceDropping(...)`；`motionTags()` 是 26.4 起“挡住移动”“会被液体冲走”两个原版方块标签的数据生成器，按以前原版看形状的规则写，由 `content.Content` 的生成器表登记（2026-12-22） |
| `platform.gui.PlatformSlot`、`platform.player.PlatformPlayers` 的 `drop`、`give` | 机器界面的格子带分组（原料、燃料、产物等，26.4 起 Tab 键按组移动、旁白读组名）；服务端丢在脚边、放进背包（2026-12-22） |
| `platform.client.PlatformClient.onTooltipRows`、`platform.client.gui.PlatformScreen#onClick` | 物品提示框里的图标行（营养，I35）：26.4 起格子的提示框不经过加载器的事件，由 `platform.mixin.client` 补上；界面的点击，`button` 在各节点都是 0 左、1 右、2 中（26.4 原版改成 1、3、2，2026-12-22） |
| `platform.compat.patchouli.PatchouliBooks.onNode` | 本节点有没有 Patchouli 的版本；没有时不注册手册物品、不生成手册（26.4，2026-12-22） |
| `platform.dev` 的 `PlatformGameTests`、`GameTestContext` | GameTest（D9，2026-12-16）：开发内容在模组构造时登记测试（`register(name, maxTicks, body)`），1.21.1 以前经加载器事件交给原版的测试生成器，26.1 起为内置注册表的测试函数与测试实例；空测试场地的结构在服务端启动前由代码建；`GameTestContext` 包住各节点不同的辅助方法（失败、模拟玩家、不动的生物 `spawnStill`，经登录流程连上服务端的玩家 `connectedPlayer`：由测试每 tick 调 `doTick`，NeoForge 上经 `PlatformNetwork.prepareTestConnection` 协商全部网络通道，I35）；`placeCreativeMotor` 放机械动力的创造马达（没有机械动力的节点返回 false）；`platform.machine.PlatformKinetics.createOnNode` 表示本节点有没有机械动力的版本 |

其余各类（`platform.data.PlatformTags`、`platform.fluid.PlatformFluids`、`platform.datagen.PlatformDatagen` 等）见各实装计划的实现记录（I01–I09）。

业务注册的推荐写法：

```java
// 业务包（如 content.food.tool）里的注册类，不含 //? 与加载器 import
public final class ModItems {
    public static final Supplier<Item> CAN = PlatformRegistry.item("can", new Item.Properties());

    public static void bootstrap() {
        // 空方法：触发类初始化，使上面的注册在 mod 构造期间入队
    }
}

// 所在模块的入口，例如 content.material.Materials.bootstrap()；层的目录 content.Content 再调各模块的入口
ModItems.bootstrap();
PlatformEvents.onCommonSetup(() -> LOGGER.info("common setup"));
```

## 4. 在 platform 里写版本分支

- **分清两条轴**：加载器轴用常量 `forge` / `neoforge`；Minecraft 版本轴用版本谓词（`>=1.21`、`>=1.21.2`、`>=26.1`、`>=26.4` 等）。不要用 `neoforge` 去代表“1.21+ 的原版改动”——1.21.1 和 26.1.2 同为 NeoForge，但原版 API 差异很大。
- 优先按**整个方法**或**整段 import** 分支，避免在表达式中间插入行内条件。
- 激活节点（1.20.1-forge）的分支是真实代码，其余分支在 `/* … */` 注释里，由 Stonecutter 切换时自动开关注释。注释掉的分支里若还有块注释或 Javadoc，写成 `/^* … ^/`；条件并列写成一条链（`if` / `else if` / `else`），不嵌套。

```java
//? if forge {
import net.minecraftforge.fml.ModList;
//?} else {
/*import net.neoforged.fml.ModList;
*///?}

//? if >=26.1 {
/*public static Identifier id(String path) { … }
*///?} else {
public static ResourceLocation id(String path) { … }
//?}
```

新增 platform API 的检查清单：

1. 用语义化名字定义方法，签名中不出现版本相关类型（确实无法避免时才返回原生类型，并在 Javadoc 说明业务代码用 `var` 接）。
2. 为四个节点都写实现（在目标版本的反编译源码或 `javap` 里确认签名，不凭记忆）。
3. 四个节点都编译通过（见第 7 节）。

### 4.1 跨节点的数据格式（2026-11-04）

- 数据格式里的可选字段用 `core.data.StrictCodecs.optional`，不用 `optionalFieldOf`：1.20.1 的 DataFixerUpper 6 把写错的可选字段静默换成默认值，1.21 起才报错。
- 配方 JSON 不用顶层字段 `conditions`：1.20.1 Forge 把它当作加载条件数组。本模组配方的条件写在 `requirements`。
- 编码配方用带注册表的 JSON ops（运行时 `PlatformRecipes.jsonOps`，数据生成 `PlatformDatagen.Sink.ops`）；数据生成里的原料用 `Sink.ingredient` 构造。26.1 用普通 `JsonOps` 会把标签原料展开成物品列表，或因标签不属于当前注册表而无法编码。

### 4.2 26.4 起编译通过但行为会变的地方（2026-12-22，加 `26.4.1-neoforge` 节点时查明）

签名变了的编译时会报错，下面这些不会，写新代码和升级节点时要记得：

- **鼠标按键的编号**按 SDL：1 左、2 中、3 右（以前 0 左、1 右、2 中）。判断左键用 `InputConstants.MOUSE_BUTTON_LEFT` 或事件的 `isLeftMouse()`，不写数字；界面里用 `PlatformScreen#onClick`，编号已经统一。
- **格子是控件**，提示框由控件自己给出，不再经过 `RenderTooltipEvent.GatherComponents`。
- **默认物品组件算出来的时候标签还没绑定**：燃料、堆肥、食物等默认组件里不能查标签，要逐个物品登记（`PlatformFuel.registerTagged`）。
- **方块的行为看标签**：挡不挡移动、会不会被液体冲走、液体里能不能游、能不能浮，原版都改看标签（`PlatformBlocks.motionTags()`、`PlatformFluids.movementTags()` 按以前的规则写）。
- **标签文件里有一条找不到的普通条目，整个标签都作废**（各版本都这样，26.4 起本模组才往这么多原版标签里写）。由注册表推出来的标签用可选条目（`PlatformDatagen.optionalTagEntry`）：开发内容只在数据生成时存在。
- **命令的参数类型与补全**只能用原版登记过的，否则玩家进服时出错、连不上（`PlatformCommands` 的各方法）。
- **战利品与世界生成的 JSON 换了写法**（条件与函数的字段名、方块状态、`worldgen/feature`）。业务代码照旧按 26.1 及以前的写法给，`PlatformLoot`、`platform.datagen.WorldgenFormat` 在写出和读入时改成 26.4 的。
- 液体没有 `FluidType`，它的属性由方块、流体标签与 `PlatformFluids` 给出。

## 5. 资源与元数据

- `src/main/resources/META-INF/mods.toml` 只给 Forge 节点，`META-INF/neoforge.mods.toml` 只给 NeoForge 节点；构建脚本会排除另一个文件。两者和 `pack.mcmeta` 中的 `${...}` 由 `processResources` 按节点属性展开（`vers.loaderRange`、`vers.loaderDepRange`、`vers.minecraftRange`、`vers.packFormat`、`vers.optional.*`，根 `gradle.properties` 的 `mod.*`）。toml 中依赖表名必须写死 `[[dependencies.foodindustrial]]`。
  - 可选依赖（2026-12-18）：节点的 `vers.optional.<模组 ID>=<版本范围>`（空值表示任何版本）每个生成一张可选、先于本模组加载的依赖表，接在元数据文件末尾那行注释后（`${optionalDependencies}`），文件展开前仍是合法的 TOML。只声明本节点代码调用其 API 或 mixin 进它的类的模组（JEI、Patchouli、Jade、机械动力、农夫乐事、Apothic Attributes；ID 以各节点的模组 jar 为准，如 Apothic Attributes 在 1.20.1 是 `attributeslib`）；只给他模组机器写配方的联动不声明。
  - `vers.packFormat` 是节点的资源包格式；构建脚本在 64 及以下写 `pack_format`，以上（Minecraft 1.21.9 起）写 `min_format` 与 `max_format`。
  - 根 `gradle.properties` 由 Gradle 按 ISO-8859-1 读：键值里若有中文（`mod.*` 现在都是英文）要写成 `\u` 转义，换行写 `\n`；`processResources` 按 UTF-8 读写模板（`filteringCharset`）。
  - 根目录的 `LICENSE` 以 `LICENSE_foodindustrial` 的名字打进每个 jar。
- 手写的、各版本通用的资源放 `src/main/resources`（现在只有模组元数据与 mixin 配置）。Python 工具写的资源（数据表、贴图、方块状态与模型）在 `src/main/resources-tools`，不手改：改设计文档或脚本，再用 `python tools/fi.py` 重新生成（`tools/README.md`，2026-12-02）。两个目录都是主源码集的资源目录，同一路径不能同时出现在两个目录里（`processResources` 会报重复）。
- 数据生成输出按节点分开：`versions/<节点>/src/generated/resources`（该目录会自动加入对应节点的资源）。原因：1.21 起数据包目录改为单数（`recipe`、`loot_table`、`advancement`、`tags/item` 等），1.20.1 仍为复数；26.1 起物品还需要 `assets/<ns>/items/*.json`；26.4 起地物在 `worldgen/feature`。1.20.1-forge 的开发运行直接读这个目录，不复制（2026-11-20）：它是一个没有源码的源码集 `generated` 的资源输出，与主源码集一起登记为本模组；打 jar 时由 `jar` 任务从这里装入（不含 `.cache`）。NeoForge 节点同样原地读取（2026-11-26）。
- 资源文件里不写 Stonecutter 条件：Stonecutter 只预处理 Java 源码，所有节点直接读 `src/main/resources` 与 `src/main/resources-tools`，不再把它们复制进 `build\generated\stonecutter`（2026-11-26）。确有版本差异的资源放数据生成，或在 `platform` 里按节点选择。
- `forge:` / `neoforge:` 前缀的数据（biome modifier、conditions 等）必须按加载器分开维护。

## 6. 依赖与 Mixin

- 依赖在 `versions/<节点>/gradle.properties` 声明，构建脚本按键自动处理：
  - `deps.jei=<版本>`：编译 JEI API，开发运行完整 JEI；
  - `deps.patchouli=<版本>`：编译 Patchouli API，开发运行完整 Patchouli；
  - `deps.mod.<名字>=<maven 坐标>`：编译 + 开发运行（Forge 节点自动走 Loom 重映射）。
  - `deps.opt.<名字>=<maven 坐标>`：可选联动模组（2026-11-11）。总在编译类路径上；开发运行时只在 `-PfiWith=<名字>,…`（或 `all`）点名时加入，便于分别测试装与不装的情况。根 `gradle.properties` 的 `fi.devWith=<名字>,…` 列出每次开发运行都加入的可选模组（现为 Jade，2026-11-12 用户定，用于测试）；`-PfiWithout=<名字>,…` 临时去掉，测试不装的情况。
  - `deps.dev.<名字>=<maven 坐标>`：只进开发运行时、不参与编译（2026-11-11），用于填充物料标签的模组（如潘马斯作物），让开发环境的 JEI 能显示用到这些标签的配方；EMI 也走这一项（1.20.1、1.21.1，2026-11-20，用户要求），它经自带的 JEI 桥接（JEMI）显示本模组的 JEI 类别，本模组不写 EMI 插件；26.1 起没有 EMI。JEI 32（26.4）要的配置库 MezzConfig 也走这一项（`deps.dev.mezzconfig`）。`-PfiWithout=<名字>,…` 也能去掉 `deps.dev.*` 的模组（只用 JEI 测试：`-PfiWithout=emi`，2026-11-25）。
  - `deps.create05=<maven 坐标>`（只在 1.20.1-forge，2026-11-14）：机械动力 0.5.1（内嵌 Flywheel 0.6）。传动接口的应力与 Flywheel 渲染在 0.5.1 与 6 上写法不同：`platform.compat.create` 对着机械动力 6 编译；对着 0.5.1 的部分放在单独的源码集 `src/create05/java`（包 `platform.compat.create05`，只这一个节点，不写 Stonecutter 条件），编译类路径是主代码加去掉机械动力 6、Flywheel 1、Ponder 后的主类路径再加 0.5.1，类打进同一个 jar；运行时按 Flywheel 的版本（`0.` 开头）用反射调用它。`-PfiCreate05` 让开发运行改用机械动力 0.5.1（同时不加载机械动力 6）。
  - 某节点没有对应版本时删掉该键即可；源码中的联动代码必须用同样的条件排除。26.4 没有 Patchouli、机械动力、农夫乐事与 Apothic Attributes（2026-12-22），以后有了就补上键并放开条件。
  - 发布的 jar 在元数据里声明哪些可选依赖，另由 `vers.optional.*` 定（第 5 节，2026-12-18）：新加调用他模组 API 或 mixin 的联动时，同时加这一项。
  - 数据生成运行时，构建脚本把 `deps.mod.*`、`deps.opt.*` 及其内嵌模组的 jar 列表写到 `.gradle/foodindustrial/<节点>/external-jars.txt`，经系统属性 `foodindustrial.externalJars` 传给数据生成，用来从联动配方中去掉与他模组自带配方重叠的输入（I25）。
- 加依赖前先确认它对加载器版本的要求（例如 JEI 19.42+ 要求 NeoForge ≥ 21.1.238，所以 1.21.1 节点固定在 19.39.0.372）。
- Modrinth 上 Fabric / NeoForge 共用同一版本号时，用 **版本 ID** 固定（例如 26.1 的 Patchouli 用 `2CsnFLom`）。
- Forge 节点的依赖若用 Jar-in-Jar 内嵌其他模组（如 Thermal Foundation 内嵌 `thermal_core`），`build.gradle.kts` 会在配置阶段自动解出到 `.gradle/foodindustrial/1.20.1-forge/jij/`（NeoForge 节点同理，只加入编译类路径）并加入开发运行时；无需手动处理。这些配置阶段写出的文件不放在 `build/` 下，否则 `clean build` 会在检查过它们之后、编译之前把它们删掉（2026-11-13）。解出的模组以 `jij:<文件名>` 模块（flatDir 仓库）加入，与外层模组同批重映射——否则外层模组调用内嵌模组的方法（GTCEu 调 Registrate）会留着 SRG 名而报 `NoSuchMethodError`；内嵌的游戏库（清单 `FMLModType: GAMELIBRARY`，如 `mixinextras-forge`、Registrate）按模组加入，FML 才会加载其 `MixinConfigs`、让它看得到原版类（2026-11-11）。
- Loom 按坐标缓存重映射后的模组（项目根的 `.gradle/loom-cache/remapped_mods/`），类路径变了也不重做。开发运行时若出现带 SRG 名（`m_数字_`、`f_数字_`）的 `NoSuchMethodError` / `NoSuchFieldError`，删掉出错模组在该目录下的缓存后重新运行（2026-11-11，机械动力在内嵌模组改为同批重映射之前的缓存即如此）。
- Mixin：配置文件 `foodindustrial.mixins.json`，包为 `com.tonywww.foodindustrial.platform.mixin`。Forge 开发环境由 Loom 的 `forge.mixinConfig` 加载，生产环境由 jar 清单的 `MixinConfigs` 加载；NeoForge 由 `neoforge.mods.toml` 的 `[[mixins]]` 加载。**不要在 json 里手写 `refmap`**——Forge 节点由 Loom 自动生成并写入，NeoForge 节点不需要。json 里只列各节点都有的 mixin；目标类只在某个节点有的由 `MixinPlugin.getMixins()` 给出，只在客户端有的还要看运行在哪一端（26.4 的两个，2026-12-22）。

## 7. 构建与验证（Windows PowerShell）

```powershell
.\gradlew.bat projects
.\gradlew.bat :1.20.1-forge:compileJava
.\gradlew.bat :1.21.1-neoforge:compileJava
.\gradlew.bat :26.1.2-neoforge:compileJava
.\gradlew.bat :26.4.1-neoforge:compileJava
.\gradlew.bat :1.20.1-forge:build :1.21.1-neoforge:build :26.1.2-neoforge:build :26.4.1-neoforge:build
.\gradlew.bat :1.20.1-forge:runClient      # 也可 runServer / runData；运行目录为 run\<节点>\
```

- 改动 platform 的版本分支后，**四个节点都要编译**；`BUILD SUCCESSFUL` 不等于运行正常，涉及注册、事件、Mixin、渲染的改动还要 `runServer` / `runClient`。
- 新增 `.java` 文件后若出现类缺失，执行一次 `.\gradlew.bat :<节点>:compileJava --rerun-tasks`（Stonecutter 有时不会立即重新生成）。
- 切换 IDE 中的激活节点：使用 Gradle 任务组 `stonecutter` 里的 “Set active project to …”；提交前执行 “Reset active project”。产物位于 `versions\<节点>\build\libs\`，文件名带 Minecraft 版本（如 `foodindustrial-forge-0.1.0-alpha.1+1.20.1.jar`）。
- 同时开多个 Gradle 命令（2026-11-04）：`gradle.properties` 开启了按需配置（`org.gradle.configureondemand`），带节点路径的命令只配置该节点。1.20.1-forge 由 Architectury Loom 构建，Loom 在配置阶段持有每个项目的配置锁，另一个进程同时配置 1.20.1-forge 时会显示 “Waiting for lock to be released … held by pid …”，等对方配置完（通常几十秒；对方在重建 Loom 缓存时要几分钟）。NeoForge 节点的命令不配置 1.20.1-forge，不受这把锁影响；IDE 导入与不带节点路径的命令（如 `build`）仍配置全部节点。被强行结束的构建会留下锁文件，若锁上的 pid 已被其他非 Java 程序占用，`build.gradle.kts` 会把锁标为放弃，Loom 随后重建缓存（需要联网）；若持锁的是仍在运行的 Java 进程，在任务管理器里按 pid 找到并结束它。
- 构建耗时与内存（2026-11-13 实测，云端 2 核）：不带节点路径的 `build` 依次构建全部节点，当时三个节点 clean build 约 2 分钟，峰值内存约 3.4 GB（Gradle 进程最多 3 GB，另有每个 Java 版本一个编译进程）。只要某个节点的 jar 时用 `:<节点>:build`。不产出源码 jar（Forge 节点重映射它要约 50 秒、峰值多约 0.6 GB，用户定）。Windows 上生成资源有三万余个小文件，实时防护会逐个扫描复制、打包的文件，可把项目目录与 `%USERPROFILE%\.gradle` 加入 Microsoft Defender 的排除项。
- 资源处理（2026-11-18）：资源没有变化时，`processResources` 会被跳过（显示 `UP-TO-DATE`）。任何一个资源文件变了，Gradle 都会把该节点的全部资源（约 3.3 万个文件、140 MB）重新复制一遍，这是 Gradle 复制任务的做法。NeoForge 节点原先每次构建都重新复制：ModStitch 的 `appendModMetadata` 任务每次都把处理后的 `neoforge.mods.toml` 重写一遍，使 `processResources` 的输出发生变化；现在该任务只在通过 ModStitch 登记了 mixin 配置或 class tweaker 时才运行。所以 NeoForge 的 mixin 配置要直接写在 `neoforge.mods.toml` 的 `[[mixins]]` 里（第 6 节），不要用 `modstitch { mixin { … } }` 登记。
- 1.20.1-forge 开发运行的启动时间（2026-11-20，用户反映很慢）：用户机器上原先每次 `runClient` 编译约 1 分 50 秒、复制资源约 2 分 40 秒。现在 ① 命令里只有 `run…` 任务时（`runClient`、`runServer`、`runData`），`compileJava` 不跑 Mixin 注解处理器：它不支持增量编译，改一个类也要全部重编；开发环境用 Mojang 名运行，不需要 refmap。改一个类后重新启动，编译约 4 秒（云端实测）。之后跑 `build` 会带处理器全量编译一次，再跑 `runClient` 又全量编译一次。② 生成资源不再复制（第 5 节），`processResources` 只处理手写资源（约 4,900 个文件）。③ 控制台日志改为 info（完整日志仍在 `run\<节点>\logs\debug.log`）。仍慢时：把项目目录与 `%USERPROFILE%\.gradle` 加入 Defender 排除项，或在用户级 `%USERPROFILE%\.gradle\gradle.properties` 写 `org.gradle.daemon=true`（项目里的 `daemon=false` 是用户原有设置，不改）。
- 本地 `build` 很慢（2026-11-26，用户：一次约半小时）：两个 NeoForge 节点也改为像 1.20.1-forge 那样原地读取生成资源（一个没有源码、资源输出就是 `src\generated\resources` 的源码集 `generated`，登记进本模组；jar 直接从该目录取文件，不含 `.cache`），`processResources` 只复制手写资源（约 5,300 个文件），不再在任何资源变化时把约 3 万个生成文件复制进 `build\resources`。jar 内容不变（只少了 `.cache`）。
  同日在用户机器上实测三节点 `build`（改动后第一次，含一次性清理旧文件）共 16.5 分钟：`:1.20.1-forge:remapJar` 9 分 39 秒，三个 `jar` 各 2–3 分钟，三个 `stonecutterGenerate` 各约 1 分钟，三个 `processResources` 各 1–1.5 分钟，编译合计不到 1 分钟；构建期间 Defender（MsMpEng）占满一个核，Gradle 本身几乎空闲。同样的构建云端 2.5 分钟。慢在实时防护逐个扫描写出的小文件和大 jar，最有效的是加 Defender 排除项（或把项目放到 Dev Drive）。
  随后 `stonecutterGenerate` 不再复制资源（第 5 节），每个节点每次少写约 5,300 个文件；三个 jar 的条目与内容不变（云端逐项比对）。
- 同一节点的客户端与服务端共用 `run\<节点>\`：先等服务端启动完成再开客户端，同时启动会争写 `config\` 下的模组配置文件，可能把文件写坏。

提交前的自检：跑架构测试（2026-12-02 起取代原来的 `Select-String` 搜索）。

```powershell
.\gradlew.bat :1.20.1-forge:test --tests com.tonywww.foodindustrial.ArchitectureTest
```

- 它读仓库的 `src/main/java`，跑一个节点就够；失败时写明违反的规则、类与行。
- 规则 R4 就是原来的搜索：`platform` 以外不许出现 `//?`、`/*?`、`net.minecraftforge`、`net.neoforged`、`ResourceLocation`、`Identifier`、`DeferredRegister`、`RegistryObject`、`DeferredHolder`、`InteractionResultHolder`、`registryOrThrow`、`lookupOrThrow`、`getMinBuildHeight`、`getMaxBuildHeight`（`ArchitectureCheck.VERSION_PATTERNS`，含注释、不分大小写）。其余规则见第 12.4 节。
- GameTest（2026-12-16）：`.\gradlew.bat :<节点>:runGameTestServer` 启动只跑测试的服务端（1.20.1 用 Forge 的 `gameTestServer` 运行模板，NeoForge 节点用 MDG 的 `gameTestServer` 运行类型），跑完退出，退出码是失败的测试数；1.20.1、1.21.1 加 `-PfiWith=create` 另跑传动接口的测试。测试在 `dev.gametest`，见 [docs/final-acceptance.md](docs/final-acceptance.md) 的“自动测试”一节。
- 动了构建脚本、数据生成、资源，或大范围移动代码时，再跑关口脚本 `tools/restructure/gate.sh`（bash）：四节点编译、数据生成后 `versions/` 无变化、全部测试；`jars` 与 `compare` 比对各 jar 的条目（`tools/restructure/README.md`）。

## 8. 不确定的内容先求证，不臆测

适用于代码、数据、设计文档和实装计划的全部工作，人和 AI 代理同样遵守。

1. 遇到不确定的内容——API 签名或行为、原版机制、他模组接口、数值、设计意图、文档之间的矛盾——**不凭记忆或推测写入，也不自行决定**。
2. **先搜集证据**：目标版本的反编译源码或 `javap`（第 4 节）、官方文档、依赖模组源码、`docs/` 中的设计文档与实装计划。证据足以确定时再继续，并在提交说明或文档中写明依据。
3. **证据不足，或问题属于设计取舍**（玩法、数值、命名、范围、优先级）时，**向用户提问，收到明确回答后再继续**；回答写回对应的设计文档或实装计划。
4. 等待回答期间，只做不受该问题影响的部分；受影响的部分标为“待确认”，不得用假设的默认值顶替后合并。

### 8.1 配方内容的取证范围（2026-12-22 用户定）

本项目是游戏模组：配方只需要“用什么、经过哪台设备、出什么”，不需要现实世界的做法。路线、菌种与成分设定都已在设计文档里定稿，**设计文档就是本项目的权威证据来源**。

1. 先查本项目的设计文档与实装计划。提到某条路线时写编号（例如“S0212 见 [09](docs/additives/09-chemical-formulas.md) §C”），不复述步骤、配比与工艺条件。
2. 不再为这类内容检索或抓取外部的专业资料与原文。确需一个外部事实时，只取百科层面的结论。
3. 外部证据不足又影响设计时，按第 8 节第 3 条向用户提问，不猜、不自行决定。
4. 给子代理的指令、给用户的汇报、审定页与提交说明同样遵守：引用编号，不摘录细节。
5. 做构建、平台适配、版本节点、发布一类的工作时，不要打开 `docs/additives/`：那里的内容与这些工作无关。
6. 如果某次请求被 Claude 的安全分类器拦下，停下来如实告诉用户，不改写措辞重试。

依据：这些外部资料对实装没有帮助，反而会触发 Claude 的安全分类器，使会话被自动切换到能力较低的模型（[支持文档 16049681](https://support.claude.com/en/articles/16049681)），2026-12-22 实测发生过。

## 9. 面向玩家的内容保持简洁

1. **默认可见的内容只放必要信息**：物品与方块名称、默认 Tooltip、界面主窗口与状态行、聊天与动作栏提示、JEI 配方页、进度标题。不写解释、背景、操作教程，不重复其他位置已有的信息。
2. **精细描述只放在详情区域**：Shift Tooltip（仍限一句，见 `docs/text-standard.md` 第 3.1 节）、界面信息面板、JEI 信息页、Patchouli 手册条目。
3. **同一信息只在一处展开**，其他位置只给名称或图标。
4. 具体写法以 `docs/text-standard.md` 为准；新增玩家可见文本前对照其检查清单。


## 10. 与用户交流用中文

1. **与用户的一切交流都用中文**：回复、提问（含选项文字）、进度消息、完成汇报、等待确认时的说明（2026-11-05 用户要求）。人和 AI 代理同样遵守；对话中途不得改用其他语言。
2. 代码标识符、命令、文件路径、日志与报错原文保持原样，不翻译，在中文句子里引用。
3. 本条只管与用户的交流；代码注释、提交说明等其他文字的语言不在本条范围内。

## 11. 机器的方块贴图与立体模型

2026-11-26 用户确认 4 台试做机器（螺旋压榨机、浸提桶、萃取罐、培养台），定为以后所有机器的规范。

1. **16x 规范**：方块贴图 16×16，每个模型单位 1 像素；模型方块的坐标都是整数，最小的部件 1 单位；部件图集（`<id>_parts.png`，32×32）也是每单位 1 像素。
2. **贴图用脚本画**（`tools/art/draw/`，`python tools/fi.py art machine-faces`），不从参考图缩小取样。按光照层级画：每种材质九级色阶，左上受光，边缘用两个像素过渡，边框与条带投下一行短阴影，凹处在上沿和左沿下最暗。
3. **贴近参考图**：外形、布局、配色尽量与参考图一致；边框和包边的粗细也照参考图，多数只有一个像素（钢板的边、木箱的包铁、铜板的包边），不要画成两个像素的斜面（2026-11-26 用户：边框过粗，与参考图不符）。有原版对应物的材质照原版的配色与画法，例如木制机器照原版木桶：木板平涂、每块板一条亮线一条深缝、铁条两像素宽（向光一半是铁色，另一半近黑）、铁条下面一行木板在阴影里。图案自己画，不照抄原版贴图。
4. **凸出的部件用方块搭**：参考图画成凸出的部件（阀门、龙头、仪表、手轮、螺杆、出料槽等）用方块搭成立体的，形状要一眼认得出，例如龙头由伸出的管、向下的出水嘴和把手组成。部件各面由 `tools/art/draw/part_faces.py` 按面的实际大小单独画，与方块贴图用同一套色阶。搭出来的部件不再画在面上；参考图画成开口的部分向里凹。
5. **流程**：`tools/models/machines.py` 写形状 → `python tools/fi.py models preview` 本地预览，与参考图对照 → `fi.py models blockbench` 或 `combine` 生成脚本，在用户电脑的 Blockbench（MCP 插件）里建模、截图、导出 → `fi.py models install` 核对导出与形状一致，写成 `<id>_shape.json` → 核对 Blockbench 工程内嵌的贴图与仓库一致 → 进游戏看。

详细做法和各机器的记录见 `docs/texture-requirements.md` 的“脚本画的方块贴图”“立体模型（Blockbench）”两节。

## 12. 结构规范

本项目的跨平台架构正式命名为 **FI架构**（Food Industrial）。本节与第 2 节共同规定其分层、模块配对和版本隔离规则。

2026-12-02 架构重做（[docs/restructure-plan.md](docs/restructure-plan.md)）定下的结构。地图与“某样东西在哪”见 [ARCHITECTURE.md](ARCHITECTURE.md)，这里只写新代码要守的规则。规则由架构测试 `ArchitectureTest`（`src/test/java/com/tonywww/foodindustrial/`，随每个节点的 `test` 运行，第 7 节）检查，层次表是 `src/test/resources/architecture/layers.txt`。

### 12.1 四层，依赖只向下

| 层 | 包 | 管什么 | 不允许 |
|---|---|---|---|
| 外围 | `compat`、`platform.compat`、`dev`、入口 `FoodIndustrial` 与 `platform.ModEntrypoint` | 他模组联动、开发命令、把各层接起来 | 被下面三层引用 |
| 内容 | `content` | 具体的物料、机器、手工设备、食品、世界、配方 | 引用外围；内容模块之间互相引用 |
| 框架 | `core` 的模块（`purity`、`quality`、`material`、`registry`、`datagen`、`recipe`、`machine`、`gui`）与框架目录 `core.Core`；`api`（纯度的对外接口，与 `core.purity` 同一模块） | 机制与框架 | 出现具体的机器、物料或食物 |
| 地基 | `platform` 的地基（第 2 节第 7 条）；`core` 根目录（`ModInfo`、`Tier`）与 `core.data`、`core.storage`、`core.text` | 各节点的 API 差异、各层都用的基础类型 | 写业务规则 |

1. 每个类只能引用自己的模块和更低层的模块。层里更细的次序与每个包属于哪个模块以 `layers.txt` 为准：框架里纯度、品质、物料表、注册、数据生成写法在下，配方、机器、界面框架依次在上；内容里物料在下，各内容模块（`machine`、`handcraft`、`logistics`、`food`、`world`）同一层、互不引用，配方 `content.recipes` 与内容目录 `content.Content` 在上。
2. 内容模块之间确需的引用，在 `layers.txt` 写一行 `allow <类> -> <类> <理由>`，一条引用一行。
3. `platform` 的子包跟它服务的包走（第 2 节第 7 条）：`platform.machine` 属于框架，`platform.world` 属于内容，`platform.compat` 属于外围。
4. 新建包先在 `layers.txt` 给它指定模块，否则架构测试失败。

### 12.2 包与模块

- 顶层包：`api`、`platform`、`core`、`content`、`compat`（联动里与版本无关的部分：他模组机器 `external`、手册内容 `guide`）、`dev`（开发命令与测试内容），加入口类 `FoodIndustrial`。具体的东西放 `content`，机制放 `core`，版本差异放 `platform`，和别的模组怎么接放 `compat` 与 `platform.compat`。
- 模块内部同一种布局：根目录放声明与运行逻辑；`client/` 只在客户端运行（屏幕、渲染、HUD）；`data/` 只在数据生成时运行（模型、战利品、合成、手册页）；`package-info.java` 用一段话说明模块是什么、入口是哪个类。
- 每个内容模块一个入口类，名字就是模块名：`Materials`、`Handcraft`、`Logistics`、`Foods`、`World`、`Recipes`，机器每组一个 `<组>Machines`（如 `WorkshopMachines`）。入口只做注册与登记。
- 层的目录 `core.Core`、`content.Content`、`compat.Compat` 依次调各模块的入口，目录里的次序就是注册顺序；数据生成器登记在目录的 `generators()` 表（第 2.1 节）。改动后注册顺序清单 `versions/<节点>/src/generated/registry-order.txt` 与生成数据都要不变，有意改动除外。
- 模组 ID 与日志用 `core.ModInfo`，不写字面量 `"foodindustrial"`。

### 12.3 大类

一个类只管一件事。类超过约 600 行，或者要靠分段注释才读得下去时，按段拆成组件：组件持有原类，放在同一个包，只在包内可见；原类保留对外的方法与 Javadoc，方法体委托给组件（例如 `MachineBlockEntity` 与 `MachineSettings`、`MachineScheduler`）。600 行是参考线，不是硬性标准（2026-12-02 用户定）：方法多为一两行委托的门面（`MachineBlockEntity`，682 行）、只做布局与分发的屏幕（`MachineScreen`，701 行）可以超过。

### 12.4 架构测试的规则

| 规则 | 内容 | 基线 |
|---|---|---|
| R1 | 层的次序（第 12.1 节）：同一层里开放层的模块可以互相引用，封闭层（内容模块）不可以，`allow` 行除外 | `baseline.txt`，只许减少，现为空 |
| R2 | 入口 `FoodIndustrial` 与 `platform.ModEntrypoint` 只被外围层引用 | 无 |
| R3 | 包名里有 `client` 一段的类只被客户端代码引用，或在通用代码的 `if (Platform.isPhysicalClient())` 里调用（判断写在条件开头，或同一语句里 `isPhysicalClient() &&` 之后）；`layers.txt` 用 `client-only` 声明不带 `client` 一段的客户端包（`platform.compat.jei`） | `baseline.txt`，现为空 |
| R4 | `platform` 以外没有版本条件、加载器包名与版本相关的名字（第 2 节，第 7 节的列表） | 无 |
| R5 | 包名里有 `data` 一段的类（数据生成）只被数据生成与 `layers.txt` 的 `data-wiring` 类（`content.Content`）引用；`core.data`、`platform.data` 声明为 `not-data` | 无 |
| 布局 | 包名与目录一致，同名类只有一个，每个包在 `layers.txt` 有模块，每条 `allow` 与 `data-wiring` 都用得上 | 无 |

代码注释里的计划编号（如 `I37`）指向 `docs/implementations` 里对应的实装计划，保留不改（2026-12-02 用户定）。
