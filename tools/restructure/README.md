# P1 搬家脚本

按 `moves.tsv`（旧包名 → 新包名的对照表）移动 Java 文件并改写所有引用。依据是 `docs/restructure-plan.md` 第 3.2、4.3 节。

## 脚本做什么

- 用 `git mv` 移动 307 个 Java 文件，git 记得它们是移动，文件历史不断；另有 37 个文件只改引用。
- 改写 `package` 行、`import`、`import static`，以及代码、注释、字符串、Stonecutter 注释掉的分支里出现的完整类名。一个包被拆开后，原来同包、现在不同包的类之间补上 `import`；变成同包的 `import` 删掉。
- 把 `moves.tsv` 改名为 `moves-applied.tsv`：架构测试从此不再翻译类名，脚本也据此认出“已经搬过”。
- 不改逻辑，不改类名，不重新排版；每个文件的换行符（CRLF 或 LF）和编码原样保留。
- 用云端生成的清单 `manifest.tsv` 核对两次：搬家前你的文件是否与云端相同，搬家后的结果是否与云端演练相同。核对时 CRLF 按 LF 算，换行符不同不算差异。

只用 Python 3 标准库，Windows 和 Linux 都能运行。

## 搬家前

1. 把云端分支 `restructure/p1` 比 `master` 多出的文件同步过来并提交（一个或两个提交都行）：
   - 准备提交“Widen ten static methods that the P1 package move takes across packages”：10 个 Java 文件里 12 处 `static void` 改为 `public static void`（搬家后这些方法要跨包调用）。文件在 `src\main\java\com\tonywww\foodindustrial\` 下：`content\FoodTiers.java`、`content\SlotFit.java`、`platform\PlatformAttributes.java`、`platform\PlatformKinetics.java`、`platform\PlatformLoot.java`、`platform\PlatformPlayerData.java`、`platform\PlatformPlayerEvents.java`、`platform\PlatformTrades.java`、`platform\PlatformWorldgen.java`、`recipe\RecipeGen.java`。
   - `tools\restructure\` 下的 `move.py`、`README.md`、`manifest.tsv`。
2. 你自己在别处做的改动也全部提交：`git status` 要显示 `nothing to commit, working tree clean`。`git status` 列出、`git diff` 却看不出差别的文件只是换行符变了（例如同步工具写成了 LF），`git add` 这些文件后就干净了。
3. 关掉 IDE（至少搬家时不要编辑代码），不要同时运行 Gradle。

## 运行（PowerShell，仓库根目录）

```powershell
git status                                # 应显示 nothing to commit, working tree clean
git tag -f p1-before                      # 记下搬家前的提交，便于撤销
py tools\restructure\move.py --check      # 只检查，不改文件
py tools\restructure\move.py --apply      # 搬家
py tools\restructure\move.py --verify     # 核对结果
```

`py` 和 `python` 都可以。

## 结果与对策

`--check`（`--apply` 先做同样的检查，不通过时不动任何文件）：

| 最后一行 | 退出码 | 意思与对策 |
| --- | --- | --- |
| 检查通过，与云端一致 | 0 | 运行 `--apply` |
| 只有本机与云端不同的文件：… | 3 | 上面列出的文件：“内容不同”（同一路径内容不同）、“本机缺少”（云端有、你没有）、“仅在本机”（你有、云端没有）、“清单之外”（云端搬家不改它，你本机的版本里却有要改的类名）。都是你要保留的改动时运行 `py tools\restructure\move.py --apply --accept-differences`：这些文件照样搬、照样改引用，你的改动保留，并记下来供 `--verify` 使用。否则先从云端同步这些文件、提交，再 `--check` |
| 先同步并提交准备提交的文件，再运行 --check | 4 | “先应用准备提交”下列出的方法还不是 `public`：同步上面第 1 步的 10 个 Java 文件并提交 |
| 先处理上面的问题，再运行 --check | 4 | “无法搬家”下列出原因。“有未提交的改动”：提交或撤销那些文件。其余（对照表规则匹配不到类、目标位置已有文件、清单与对照表不配套、已经部分搬过）：把输出发给 Claude |
| 已经搬过家 | 0 | 运行 `--verify` |

`--apply` 不通过时最后一行以“没有搬家”开头，什么都没改；成功时是“已搬家（git mv）。下一步：…--verify”。

`--verify`：

| 最后一行 | 退出码 | 对策 |
| --- | --- | --- |
| 与云端演练结果一致。可以提交。 | 0 | 提交 |
| 与云端演练结果一致（只差上面这些你本机原有的改动）。可以提交。 | 3 | 列出的正是 `--check` 报过、`--accept-differences` 搬过的文件；提交 |
| 与云端演练结果不一致：不要提交。… | 4 | 撤销，把输出发给 Claude |

## 提交：整个搬家是一个提交

```powershell
git add -u
git status                                # 只应有 renamed 和 modified（ModContent.java 显示为 deleted 加 new file）
git commit -m "P1 package move: apply tools/restructure/moves.tsv"
```

`git status` 里不应有 untracked 的文件。不要把搬家拆成几个提交，也不要在同一个提交里带别的改动。提交后在 IntelliJ IDEA 里重新加载 Gradle 项目，旧的包目录会消失。

`git log --follow <新路径>` 能追到搬走的文件的历史。改动的行超过一半的文件（如 `content/recipes/ModContent.java`，它的 import 都换了包）git 默认显示为删除加新增，用 `git log --follow -M40% -- <新路径>`。

## 撤销

还没提交时：

```powershell
git reset --hard p1-before
```

已经提交后：`git reset --hard p1-before` 丢掉搬家提交，或者 `git revert HEAD` 保留历史。

搬家新建的目录可能留下空文件夹，不影响编译，可以手动删掉。

## 改对照表或代码之后（云端）

`moves.tsv` 每行两列，用 Tab 分隔，都相对于 `com.tonywww.foodindustrial`：

- 包规则 `machine.definition	core.machine.definition`：移动该包里直接的全部类（不含子包）；
- 类规则 `material.MaterialDef	core.material.MaterialDef`：只移动这一个类，优先于包规则；
- 没有规则匹配的类不动。`#` 开头的行是注释。

对照表或任何 Java 文件变了，都要在提交之后重新生成清单，并把清单作为最后一个提交：

```bash
python3 tools/restructure/move.py --write-manifest
```

它在临时副本上搬家（不动工作区），对照表的每条规则都要匹配到类、目标不能已有文件、搬家后每个引用都要能解析，否则不写清单。同一棵树总是写出同样的字节。

# P4 配方 ID 按领域改名

`recipe-ids.tsv` 是 P4 改名的记录（2026-12-02 用户定的分类）：每行一个改了名的配方 ID，旧 ID、新 ID、种类（`own` 本模组配方，`mirror` 他模组机器的镜像，`vanilla` 原版设备的桥接配方）和有这个配方的节点。共 4,174 行：1.20.1-forge 4,174 个，1.21.1-neoforge 3,061 个，26.1.2-neoforge 2,532 个。只有批次一段（`batch1`–`batch5`、`food1`–`food3`）换成 `chemical`、`additive/<类别>` 或 `food/<类别>`，其后的部分不变。

`verify_recipe_ids.py` 核对两个提交之间的数据变化只是按表改名（仓库根目录运行）：

```powershell
py tools\restructure\verify_recipe_ids.py tools\restructure\recipe-ids.tsv <改名前的提交> <改名后的提交>
```

每个节点一行 PASS 或 FAIL：表里的每个配方文件都移到了新 ID、内容（git blob）相同；其余生成文件（含 `registry-order.txt`）不变，没有多出或少掉的文件；数据生成缓存里只有加工配方那一份变了，条目就是改名后的旧条目。

# P7 旧名 → 新名，表头的代码位置

`renames.tsv` 记下重做 P1–P6 的全部移动与改名（2026-12-02 从 git 历史逐个提交整理，前后相接）：P1 之前的包 → 它的类现在所在的包，每个移动或改名的类（P4 拆开的批次配方类写成去处的包），`tools` 下的每个文件，工具写的两个资源目录，以及实装计划表头写过、从未建立的包（`planned`）。实装计划与设计文档的正文保留当时的包名，读的时候用它找现在的位置。P6 只拆出组件，没有移动类。

`code_locations.py` 用这张表改写实装计划表头的“代码位置”一行（P7 运行过一次 `--apply`，改了 57 份计划中的 49 份；改过的行以“2026-12-02 重做后的包名”结尾，不会再被改）。以后新建或修改计划时检查表头里的名字都存在：

```powershell
py tools\restructure\code_locations.py --check    # 列出找不到的包、类或路径，有则退出码 1
py tools\restructure\code_locations.py            # 只列出 --apply 会改的行
```

`gate.sh` 是每一步的关口（四节点编译，2026-12-22 起含 26.4.1、数据生成零差异、测试；`jars` 与 `compare` 比对 jar 条目），用法见文件开头的注释。它是 bash 脚本，云端用它验收了每一步。
