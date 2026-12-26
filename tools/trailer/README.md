# 录片与截图

用脚本操控一个单独的 Prism 实例 `FI-Trailer`（1.20.1 Forge 47.4.0），搭机器、开界面、截图、录屏，或者录下回放再按机位渲染。不动鼠标和键盘，游戏窗口藏在后台。2026-12-23 拍宣传片时写的；那部片子自己的场景、字幕和配乐没有放进仓库。

只能在 Windows 上用。实例是临时的：用的时候建，用完在 Prism 里删掉。

## 用法

```powershell
py tools\fi.py trailer setup                                    # 建实例；已经有了就换上最新构建的模组
py tools\fi.py trailer run tools\trailer\examples\1-world.txt   # 交一份脚本，没开游戏就先打开，跟着日志到结束（默认等 150 秒）
py tools\fi.py trailer run <脚本> 600                           # 渲染一类的长脚本把等待时间写长
py tools\fi.py trailer build                                    # 改了驱动之后重新编译并装上，先退出游戏
py tools\fi.py trailer stop                                     # 结束录制实例的游戏
py tools\fi.py trailer check <成片.mp4> [每小节帧数]            # 逐帧检查：切点、突变、停住的画面
py tools\fi.py trailer srg Minecraft getWindow                  # 查 SRG 名，改驱动时用
```

`setup` 需要：

- `versions\1.20.1-forge\build\libs` 里有模组的 jar（`gradlew :1.20.1-forge:build`），也可以用 `-Jar <路径>` 指定。
- JDK 17，Prism 里登录过账号，并且开过一次任意的 1.20.1 Forge 47.4.0 实例（编译驱动要用它下载的库）。
- 网络：ReForgedPlay 0.3.1（17 MB）和 FFmpeg 9.1（114 MB），下载一次后留在 `build\trailer\downloads`。

位置不对时用环境变量指定：`FI_PRISM_EXE`、`FI_PRISM_INSTANCES`、`FI_JDK17`。

结果在实例的 `minecraft\driver`：`shots` 截图，`video` 录像，`driver.log` 日志。

## 文件

| 文件 | 内容 |
| --- | --- |
| `setup.ps1`、`build.ps1`、`run.ps1`、`stop.ps1` | 上面的命令；`common.ps1` 是公用部分，`powershell.py` 让它们从 `fi.py` 运行 |
| `check.py`、`srg.py` | 成片检查、查名 |
| `instance/` | 实例的初始设置，只在缺少时复制 |
| `driver/` | 驱动模组的源码。直接用 javac 按 SRG 名编译，不进 Gradle，也不随模组发布 |
| `examples/` | 例子，按编号依次运行：建世界、录界面、录回放再渲染 |

## 脚本

一行一条命令，`#` 开头是注释。脚本里的 `wait` 以 50 毫秒为单位，物品和机器写本模组的 ID 时省略命名空间。一条命令出错，这份脚本余下的部分就不再执行。

| 命令 | 作用 |
| --- | --- |
| `newworld <名> <种子>`、`world <名>`、`leave`、`quit` | 新建世界、打开世界、回到标题、退出游戏 |
| `cmd <命令>`、`exec <文件>` | 运行一条服务端命令，或一个文件里的全部命令。文件里 `@ x z <命令>` 的 `{y}` 换成那里地面以上一格的高度，也可以写 `{y+1}` |
| `ground x z <命令>` | 同上，只有一条 |
| `wait <n>`、`chunks [秒]`、`state` | 等待、等区块画完、把画面帧率和内存写进日志 |
| `build <机器> x y z <朝向>` | 放机器，多方块连同外壳和端口一起搭好 |
| `supply x y z <配方>`、`power x y z`、`unsupply` | 让机器按配方一直运转（原料、能量、催化剂自动补，产物自动取走）、只供能量、全部停止 |
| `slot x y z <INPUT\|OUTPUT\|CATALYST\|ADDITIVE> <序号> <物品> <数量>` | 往机器的槽里放物品 |
| `put x y z <格> <物品> <数量> [品质]`、`give <格> <物品> <数量> [品质]` | 往容器、背包里放物品。`@lab` 一类的后缀是纯度，`semi:<成品>\|<阶段>` 是半成品 |
| `status`、`inspect x y z` | 把机器的状态、槽里的物品写进日志 |
| `use x y z [面]`、`attack x y z [面]`、`swing`、`hotbar <n>`、`sneak on\|off`、`walk on\|off` | 右键、左键、挥手、换手持格、潜行、前进 |
| `pad`、`fell`、`scatter`、`trail`、`ripen`、`heights`、`dump`、`survey` | 平整地面、砍树、撒花草、铺小路、催熟、量地形；参数见 `Land.java`、`Survey.java` |
| `size w h`、`canvas w h`、`supersample <n>` | 窗口大小；画布大小，可以比屏幕大；放大几倍来画再缩小，抗锯齿用 |
| `view <区块>`、`fov <度>`、`guiscale <n>`、`hud on\|off`、`lang <语言>`、`immersive on\|off` | 画面设置 |
| `shot <名>` | 截图 |
| `fly`、`fk <毫秒> x y z 偏航 俯仰`、`hold`、`go`、`flown`、`land` | 实时机位：新路径、关键点、停在第一点、出发、等到终点、放开 |
| `rec <名> [帧率] [lossless]`、`stop` | 录屏，画面内容和界面都有。默认用显卡编码，要 NVIDIA 显卡 |
| `inventory`、`close`、`pointer <位置>\|off`、`glide <位置> <毫秒>`、`click [right]`、`slots`、`guileft <x>`、`shift on\|off` | 开背包、关窗口、画出来的指针、移动、点击、列出各格、窗口左移、按住 Shift。位置写 `slot:<格>` 或 `gui:<x>,<y>` |
| `backdrop <AARRGGBB>\|off` | 界面后面换成纯色，方便抠图 |
| `record on\|off`、`mark <名>`、`at <毫秒>`、`saved` | 进世界时是否录回放、打标记、等到标记之后多少毫秒、等回放存好 |
| `replay [文件]`、`pause`、`marks`、`duration`、`endreplay` | 打开回放（默认最新的）、停住、列标记、看长度、关闭 |
| `path [LINEAR\|CUBIC\|CATMULL_ROM]`、`tk <毫秒> <时刻>`、`pk <毫秒> x y z 偏航 俯仰`、`tod <从> [到]\|off` | 新路径、时间关键点、机位关键点、一天里的时刻。时刻写毫秒或 `@标记+500` |
| `render <名> <宽> <高> <帧率>` | 按路径渲染成视频 |

## 注意

- 开游戏前要有 4 GB 空闲内存，不够时 `run` 直接停下。正在玩带反作弊的游戏时不要开。
- 机位的 y 是脚的高度，眼睛高 1.62。
- 每个镜头都要先写 `path`，否则会报 “Keyframe already exists”。渲染脚本中途出错时回放还开着，要 `stop` 之后重来。
- 回放要用现在的模组录。换了版本以后，旧世界和旧回放里的方块编号可能对不上，重建世界再录。
- 录屏结束时看日志里的 `repeated`：大于 0 说明有几帧画慢了，补的是重复帧，重录一遍。录 120 帧先把实例 `options.txt` 的 `maxFps` 改成 260。
- `check` 要 numpy。`py` 会按 `fi.py` 的首行去用 PATH 里的 `python3`，那一份没有 numpy 时改用 `py -3 tools\fi.py trailer check …`。
- 画面里的玩家一律是史蒂夫的皮肤，站在土径和耕地上也有影子，快进昼夜时亮度逐帧变化。这些由驱动里的 mixin 完成。
