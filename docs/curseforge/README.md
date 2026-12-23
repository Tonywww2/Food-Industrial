# Food Industrial · 0.1.0-alpha.1

2026-12-19 已通过本地发布脚本提交三份 Alpha。[作者后台](https://authors.curseforge.com/#/projects/1887923/files)首次核对时共 3 条记录，均为 Processing。新项目需经审核后才公开。[项目页](https://www.curseforge.com/minecraft/mc-mods/food-industrial)在审核前可能无法访问。无需再次上传本版。

项目编号为 `1887923`，已允许第三方分发。后台已填写双语介绍、手绘图标和 GitHub 源码链接，图库已保存下方三张截图和图注。发布基线为 [914a4c1d](https://github.com/Tonywww2/Food-Industrial/commit/914a4c1dcb9489d83ea9bb790b30ba846858fb10)，另含本地发布改动，尚无与 JAR 完全对应的 Git 提交。

| 游戏与加载器 | 后台文件 | 原始 JAR 的 SHA-256 |
| --- | --- | --- |
| 1.20.1 Forge | [10455835](https://authors.curseforge.com/#/projects/1887923/files/10455835) | `c0a8569315f06446939353caf6e4720e04e6e35aee687370dca95bc81c435b9c` |
| 1.21.1 NeoForge | [10455838](https://authors.curseforge.com/#/projects/1887923/files/10455838) | `c747f325656088ac33a576d77511a7c25f1e079c5ef55a42e57d2ea2adf8c67a` |
| 26.1.2 NeoForge | [10455840](https://authors.curseforge.com/#/projects/1887923/files/10455840) | `a07ec12b3fc65133cd8933b8d04b35579a6e92499810f6a3be8e4da4c0df6fde` |

**下一版 `0.1.0-alpha.2` 已备好，还没有发布**（版本号用户 2026-12-22 定）。四个文件共用[更新记录](changelog-0.1.0-alpha.2.md)，验证见[验证记录](verification.md)第一节，按下面“后续版本发布”第 2–4 步发布，同时把[正文](description.md)更新到项目页。

首发的本地副本在 `build/curseforge/0.1.0-alpha.1/`。其中 `index.html` 可预览文案，`SHA256SUMS.txt` 记录上传前原包的校验值。CurseForge 将文件名中的 `+` 显示为 `-`。

## 项目页

| 字段 | 填写内容 |
| --- | --- |
| Name | Food Industrial |
| Summary | Grow crops, make 330 foods and drinks, and automate a factory from hand-cranked machines to multiblock production lines. |
| Author | Tonywww |
| License | All Rights Reserved |
| Source | [Tonywww2/Food-Industrial](https://github.com/Tonywww2/Food-Industrial) |
| Description | [英文在前的双语正文](description.md)（2026-12-22 为 `0.1.0-alpha.2` 加了 26.4.1 的几处说明，发布时再更新项目页） |
| Logo | [512 × 512 PNG](../../src/main/resources/foodindustrial_logo.png) |
| Changelog | [首发更新记录](changelog-0.1.0-alpha.1.md)，三个文件共用 |

图标的[六层 OpenRaster 源文件](foodindustrial_logo.ora)供后续编辑。背景、气泡、橙与汽水罐以及各自的描边投影均可单独调整。提交项目图标时使用上表中的 PNG。

三个文件均选择 **Alpha**。按 [CurseForge 文件类型说明](https://support.curseforge.com/support/solutions/articles/9000197242)，只有 Alpha 的新项目可以从网站下载，客户端同步要等首个 Beta 或 Release 获批。项目介绍和图片参照[项目提交指引](https://support.curseforge.com/support/solutions/articles/9000199552)与[审核政策](https://support.curseforge.com/support/solutions/articles/9000197279-moderation-policies)。

## 文件与依赖

在同一个项目中按行分别提交主 JAR。每个文件只标对应的一组游戏版本和加载器。不要上传整个文件夹、源码包或旧版 `0.0.0`。

| 文件 | Minecraft | 加载器及本次验证版本 | Java |
| --- | --- | --- | --- |
| `foodindustrial-forge-0.1.0-alpha.1+1.20.1.jar` | 1.20.1 | Forge 47.4.0 | 17 |
| `foodindustrial-neoforge-0.1.0-alpha.1+1.21.1.jar` | 1.21.1 | NeoForge 21.1.235 | 21 |
| `foodindustrial-neoforge-0.1.0-alpha.1+26.1.2.jar` | 26.1.2 | NeoForge 26.1.2.109 | 25 |

模组元数据仅要求对应游戏和加载器。JEI、Patchouli、Jade 和 Applied Energistics 2 均为可选联动。农夫乐事、机械动力与 EMI 只在前两个节点列为可选。不要把可选联动标为必需依赖。开发环境的联动范围与本次实测范围分别见项目配置和[验证记录](verification.md)。

`0.1.0-alpha.2` 起有第四个文件（2026-12-22 加的节点）：

| 文件 | Minecraft | 加载器 | Java |
| --- | --- | --- | --- |
| `foodindustrial-neoforge-0.1.0-alpha.2+26.4.1.jar` | 26.4.1 | NeoForge 26.4.1.2-beta 及以上，用 26.4.1.5-beta 构建 | 25 |

它的可选依赖只有 JEI、Jade 和 Applied Energistics 2（发布脚本按节点决定，没有 Patchouli）。四个文件的加载器下限写在元数据里：Forge 47.2.0，NeoForge 21.1.186、26.1.2.99、26.4.1.2-beta。

## 图片与英文图注

三张 1600 × 900 PNG 均为 Minecraft 1.20.1 Forge 创造模式实机截图。场景用新世界搭建，截图保留游戏原图。建议按下列顺序展示。

| 图片 | Caption |
| --- | --- |
| [作坊](screenshots/01-workshop.png) | A workshop with a stone mill, a mixing churn, a brick oven and a noodle press. |
| [农田](screenshots/02-harvest.png) | Tomatoes, pineapples and lavender growing beside the orchard. |
| [烘烤](screenshots/03-brick-oven.png) | Two loaves are ready and the next batch is baking. The item list on the right is provided by JEI. |

## 后续版本发布

1. 在根目录 `gradle.properties` 更新 `mod.version` 和 `curseforge.releaseType`（`alpha`、`beta` 或 `release`）。添加 `docs/curseforge/changelog-<版本>.md`，首行写 `## Food Industrial <版本>`，下方写双语更新说明。根目录 [CHANGELOG.md](../../CHANGELOG.md) 加同样内容的一节，发布后补上日期。
2. 在 PowerShell 执行 `.\scripts\dryrun.ps1`。缓存齐全时可加 `-Offline`。预演不上传，也不验证令牌。Gradle 先构建和测试所有节点，核对正式包名并打印 SHA-256。若有 `build/curseforge/<版本>/SHA256SUMS.txt`，清单中的每行用两个空格分隔小写哈希与 `jars/<文件名>`。缺项或哈希不符会中止。修改代码或资源后应重新验包。
3. 发布令牌来自环境变量 `CURSEFORGE_TOKEN`，或用户 Gradle 目录的 `gradle.properties` 中的 `curseforge.token`。不要把令牌写进仓库。执行 `.\scripts\publish.ps1`，核对目标、类型和文件后输入 `y`。自动化可用 `-Yes` 跳过确认。两种脚本均支持 `-JavaHome` 指定启动 JDK，Gradle 守护进程按项目配置使用 Java 25。
4. 脚本调用 `publishAllVersions`，按节点依次提交。若中途失败，先看作者后台，只对缺失的节点补发，例如 `.\scripts\publish.ps1 -Node 26.1.2-neoforge`。单节点也可预演。后台确认文件、审核结果和版本信息后更新[项目清单](../open-items.md)。
