# 工具

设计文档的表格 → 数据表，贴图，方块模型，报表；另有录片与截图。全部经一个入口运行，各脚本不再按路径单独运行（2026-12-02 用户定）：

```powershell
py tools\fi.py all                  # 导出、贴图、模型：仓库里就有输入的全部步骤
py tools\fi.py check                # 在临时副本上跑 all，列出会改动的文件；有改动或有步骤失败时退出码 1
py tools\fi.py export               # 一组的默认步骤，按顺序（组：export、art、models、reports；trailer 没有默认步骤）
py tools\fi.py export materials     # 单独一步；其后的参数交给这一步
py tools\fi.py list                 # 全部步骤与说明
```

Linux / macOS 用 `python3 tools/fi.py …`。每一步在自己的 Python 进程里运行。依赖：Python 3、Pillow、numpy；参考图提取另需 scipy，日本食品成分表需 openpyxl。

工具写的文件在 `src/main/resources-tools`（构建把它作为第二个资源目录加入；手写的资源仍在 `src/main/resources`）。这些文件不手改：改设计文档或脚本，再重新生成。

## 什么时候重跑

| 改了什么 | 运行 | 之后 |
| --- | --- | --- |
| `docs/additives`、`docs/foods`、`docs/tag-names.md` 的表格 | `fi.py export`（或其中一步） | 物料或成品增减时 `fi.py art items`；四个节点的 `runData` |
| `export/inputs/*.json`、`export/nutrition/batch*.json` | `fi.py export` | 同上 |
| 贴图脚本（`art/`） | `fi.py art` 或其中一步 | 进游戏看 |
| 机器形状（`models/machines.py`）、部件贴图 | `fi.py models parts`；Blockbench 流程见 CONVENTIONS 第 11 节 | `models install` |
| 不确定改动是否都已生成 | `fi.py check` | |

`all` 的次序：export（foods → materials → flavors → flavor-notes → additive-functions → tag-names → world-sources → nutrition），art（placeholders → templates → items → 四个手绘脚本 → metabolism → machine-faces → gui → figures → audit），models（world → sources → entities → parts）。`materials.json` 与 `flavors.json` 互相读取（香料物料的贴图种类），所以 export 整组跑。

## 各步读写

| 步骤 | 读 | 写 | 说明 |
| --- | --- | --- | --- |
| `export foods` | `docs/additives/12`；`export/inputs/forms.json` | `foodindustrial/foods.json` | |
| `export materials` | `docs/additives/08`、`09`、`10`；`export/inputs/intermediates.json`；`foods.json`、`flavors.json`；`art/overrides.json` | `materials.json`、`purity_categories.json`、`tag_imports.json` | 1.21 列写“同左”时取 1.20.1 列 |
| `export flavors` | `docs/additives/18`、`19`；`docs/implementations/I*.md` 的清单；`materials.json` | `flavors.json` | |
| `export flavor-notes` | `docs/foods/12`；`materials.json` | `flavor_notes.json` | |
| `export additive-functions` | `docs/additives/02`；`materials.json` | `additive_functions.json` | |
| `export tag-names` | `docs/tag-names.md` 第 2 节 | `tag_names.json` | |
| `export world-sources` | `docs/additives/08` 第 C 节；`materials.json` | `world_sources.json`；`docs/implementations/lists/I44-generation-list.md` | |
| `export nutrition` | `export/nutrition/batch*.json`、`sources.json`；`foods.json` | `food_nutrition.json`；`build/reports/foodindustrial/food_nutrition.md` | 有错误时不写、退出码 1 |
| `export nutrition-sources` | `export/nutrition/batch*.json`；网络 | `export/nutrition/sources.json`；缓存 `build/cache/nutrition` | 不在 `all` 里；`--refresh` 重读全部 |
| `export mod-nutrition` | `export/nutrition/micronutrients/recipes.json`；FDC 缓存 | `export/nutrition/mods/*.json` 的维生素 A、维生素 A 原、钙、铁、锌 | 不在 `all` 里；这两个文件其余内容手写 |
| `art placeholders` | | 机器、T0、储罐的占位贴图 | 只补缺少的文件；`--force` 会盖掉后来画的贴图 |
| `art templates` | `art/template_art.py` | `art/templates/` | fi.py 带 `--force`：全部重画 |
| `art items` | `materials.json`、`foods.json`、`flavors.json`；`art/templates/`、`overrides.json`、`generated.json` | `textures/item/` 的物料与成品，`textures/block/` 的流体；`art/generated.json` | 手画过的贴图保留（`--force` 也重画）；`--report out.html` 写审阅页 |
| `art item-art`、`food-tool-art`、`flavoring-art`、`ingredient-art` | 脚本里的像素图 | `textures/item/` | `--out <目录>` 写到别处 |
| `art plants` | `world_sources.json`、`art/plants/` | `textures/block/` 的植物各阶段、树苗、树叶与原木，海底的海藻与蚝礁 | `--batch 1 2` 只处理指定批次，`--out <目录>` 另存，`--check` 逐像素检查已有文件，`--gallery <文件.html>` 另写离线图鉴，可加 `--baseline <旧图目录>` 对照 |
| `art metabolism` | | `textures/gui/metabolism/` | |
| `art machine-faces` | | `textures/block/` 的机器面、多方块部件、储罐与橡胶木门 | `--sheet out.png` 另写对照图 |
| `art gui` | | `textures/gui/` 的窗口、面板、元素、配方页 | 只补缺少的文件；`--force` 重画 |
| `art figures` | `textures/gui/elements.png`、`immersive_panel.png` | `docs/texture-requirements/*.png` | 标号用 Pillow 自带的点阵字体，各系统画出的像素相同（2026-12-15） |
| `art audit` | `textures/item/`、`art/templates/`、流体贴图 | | 尺寸与透明度，有错误时退出码 1 |
| `art reference --pack <目录>` | 参考图包 | `textures/block/`、`textures/item/` 中已有的贴图 | 不在 `all` 里；之后自动重跑 `ingredient-art` |
| `models world [--jar <jar>]` | Minecraft 1.21.1 客户端 jar（默认取 Gradle 缓存） | I07 世界方块的方块状态、模型；缺少的占位贴图 | 找不到 jar 时跳过 |
| `models sources` | `world_sources.json`；`art/templates/` | I44 植物的方块状态、模型；缺少的贴图 | |
| `models entities` | | `textures/entity/`；`models/specs/entity/` | |
| `models parts` | | 机器形状的 `textures/block/<id>_parts.png` | |
| `models preview <out.png> <id>…` | 机器贴图 | 预览图 | 不在 `all` 里 |
| `models blockbench <id>`、`models combine <id>… [--files]` | 机器贴图、`models/bb_template.mjs` | `build/models/*.mjs`；`--files` 写 `models/specs/<id>.json` | 不在 `all` 里；在用户电脑的 Blockbench 里运行 |
| `models install <导出目录> <id>…` | Blockbench 导出 | `models/block/<id>_shape.json`；`models/bbmodel/<id>.bbmodel` | 不在 `all` 里 |
| `reports purity-stages [节点]` | 数据生成的 `purity_report.md`；`docs/additives/03`、`13`–`15`、`17` | 追加到同一报表 | `runData` 之后 |
| `reports no-source [节点]` | 数据表；节点的生成数据 | `build/reports/foodindustrial/no_source.md` | `runData` 之后；只供参考，名单不空也不算失败 |
| `trailer setup`、`build`、`run`、`stop`、`check`、`srg` | 1.20.1 节点构建出的 jar；网络 | Prism 实例 `FI-Trailer`、`build/trailer` | 不在 `all` 里；录片与截图，只能在 Windows 上用，说明在 [trailer/README.md](trailer/README.md) |

表中 `foodindustrial/*.json`、`textures/…`、`models/…`、方块状态都在工具写的资源目录 `src/main/resources-tools` 下。

## 仓库外的输入

| 输入 | 哪一步 | 在哪 |
| --- | --- | --- |
| 参考图包 Food_Industrial_Approved_Textures-v3 | `art reference` | 用户电脑上的文件夹 FI_Create_Texture_Pack，不提交到仓库 |
| Blockbench 导出（`<id>.json`、`<id>.bbmodel`） | `models install` | 用户电脑的 Blockbench（CONVENTIONS 第 11 节） |
| Minecraft 1.21.1 客户端 jar | `models world` | 构建过 1.21.1 节点后在 `%USERPROFILE%\.gradle\caches\neoformruntime\artifacts\` |
| 成分表下载与 FDC 批量文件 | `export nutrition-sources`、`mod-nutrition` | 网络；缓存 `build/cache/nutrition`（约 440 MB） |

## 要注意的地方

- PNG 只在像素变化时重写（2026-12-02 用户定）：不同版本的 Pillow 存出的字节不同，像素相同的文件保留原来的字节。`art/generated.json` 记的是磁盘上文件的哈希。
- 占位贴图（`art placeholders`、`art gui`、`models world`、`models sources` 的贴图）只在文件缺少时写；它们的大部分文件已被后来的脚本重画，所以 `all` 从不带 `--force`。
- `export/nutrition/mods/*.json` 是数据生成的输入（构建脚本经系统属性 `foodindustrial.nutritionInputs` 传给 `runData`），大部分手写，五项由 `export mod-nutrition` 写入。
- 各组是 Python 包：组内用相对导入，组间用 `from lib import paths`、`from art import groups` 这样的导入。仓库路径都取自 `lib/paths.py`。

## 旧路径 → 新路径（2026-12-02，P5）

| 原来 | 现在 | 运行 |
| --- | --- | --- |
| `tools/foods/export_foods.py` | `tools/export/foods.py` | `fi.py export foods` |
| `tools/materials/export_materials.py` | `tools/export/materials.py` | `fi.py export materials` |
| `tools/flavors/export_flavors.py` | `tools/export/flavors.py` | `fi.py export flavors` |
| `tools/foods/export_flavor_notes.py` | `tools/export/flavor_notes.py` | `fi.py export flavor-notes` |
| `tools/foods/additive_functions.py` | `tools/export/additive_functions.py` | `fi.py export additive-functions` |
| `tools/text/export_tag_names.py` | `tools/export/tag_names.py` | `fi.py export tag-names` |
| `tools/world/sources.py` | `tools/export/world_sources.py` | `fi.py export world-sources` |
| `tools/foods/nutrition.py` | `tools/export/food_nutrition.py` | `fi.py export nutrition` |
| `tools/foods/nutrition/`（batch、sources、README、`fetch_sources.py`） | `tools/export/nutrition/` | `fi.py export nutrition-sources` |
| `tools/foods/forms.json`、`intermediates.json` | `tools/export/inputs/` | |
| `tools/nutrition/*.json`、`README.md` | `tools/export/nutrition/mods/` | |
| `tools/nutrition/micronutrients/` | `tools/export/nutrition/micronutrients/` | `fi.py export mod-nutrition` |
| `tools/textures/`（其余脚本与 `templates/`、`draw/`、`reference/`、`generated.json`、`overrides.json`） | `tools/art/` | `fi.py art <步骤>`（见 `fi.py list`） |
| `tools/textures/art.py` | `tools/art/template_art.py` | |
| `tools/textures/redraw_items.py` | 并入 `fi.py art`；检查部分为 `tools/art/audit.py` | `fi.py art`、`fi.py art audit` |
| `tools/gui/*.py` | `tools/art/gui/` | `fi.py art gui`、`fi.py art figures` |
| `tools/machines/placeholder_textures.py`、`tools/manual/manual_textures.py`、`tools/logistics/logistics_textures.py` | `tools/art/placeholders/machines.py`、`manual.py`、`logistics.py` | `fi.py art placeholders` |
| `tools/world/world_assets.py`、`source_assets.py` | `tools/models/` | `fi.py models world`、`fi.py models sources` |
| `tools/models/*.py` | 不变 | `fi.py models <步骤>` |
| `tools/materials/purity_report_stages.py` | `tools/reports/purity_stages.py` | `fi.py reports purity-stages` |
| `tools/world/no_source_report.py` | `tools/reports/no_source.py` | `fi.py reports no-source` |

`tools/restructure/` 是重做计划的关口与搬家脚本，不经 `fi.py`。
