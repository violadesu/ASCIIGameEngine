# ASCIIEngine

可复用的 ASCII 游戏引擎骨架。逻辑核心与呈现层彻底分离，同一套游戏代码可以跑在
字符终端上，也可以跑在 libGDX/OpenGL 窗口里。

形态参考 Dwarf Fortress / Cataclysm: DDA：固定字符网格、回合制逻辑、可堆叠的
UI 场景、数据驱动的实体组件系统。

## 文档

- [API 参考（Markdown）](docs/API.md)
- Javadoc HTML：`gradlew.bat javadoc` → `build/docs/javadoc/index.html`

## 架构

```
Game（逻辑核心，不知道终端/OpenGL 的存在）
 ├─ Grid / uiGrid           游戏网格（可变缩放）+ 透明 UI 层（固定缩放）
 ├─ Ticker                 时间模型：Variable / FixedStep / TurnBased
 ├─ Camera                  世界坐标 → 视口坐标，居中或死区跟随
 ├─ SceneStack / Scene      render() 游戏，renderUi() UI；UpdatePolicy + pause/resume
 ├─ EventBus                同步事件总线
 └─ GameContext             尺寸、UI 尺寸、场景栈、InputState、退出

core/           Color / Cell / Rect / TextWidth / BoxStyle
core/grid/      Grid / FloatGlyph
core/camera/    Camera / Interpolation
event/    Event / EventBus / KeyEvent / KeyType / ResizeEvent / NotifyEvent
input/    InputMap（动作绑定）、InputState（电平输入）
world/          Entity / Fov
world/tile/     TileType / TileSet / TileResolver / TileMap / TileMapRenderer
game/           Game / GameContext / Saveable
game/ticker/    Ticker / VariableTicker / FixedStepTicker / TurnTicker
ecs/      World / Component / EcsSystem / SystemScheduler（保留可选）
scene/    Scene / SceneStack
render/   GridRenderer / AnsiGridRenderer
terminal/ Terminal / AnsiTerminal / Win32 / InputParser

UI（ui/、ui.widget/、ui.widget.layout/）
 ├─ Theme                   统一配色
 ├─ Widget 树               Label / Button / ListView / Divider
 ├─ 布局容器                Column / Row / ScrollPanel（ui.widget.layout）
 ├─ FocusManager            Tab / 方向键切换焦点（ui.widget.layout）
 ├─ Hud                     右侧交互面板（控件树 + 焦点）
 ├─ Prompt / DialogueBox    UI 层模态，断页
 └─ DebugOverlay            左下角诊断

backend/
 ├─ terminal/               FFM 原始输入 + ANSI 差分渲染
 └─ gdx/                    Layout / Tileset / GridPainter / GdxGridRenderer /
                            GdxBackend / GdxInput / GdxLauncher

demo/                       DemoScene（回合制）、RealTimeDemoScene（实时）
demo/entity/                Player / Monster / Item / Wall
demo/ecs/                   ECS 示例组件
demo/rogue/                 RogueScene / DungeonGenerator
demo/rogue/entity/          RogueEntity / Player / Monster / Item

map-editor/                 独立 Swing 地图编辑器（纯 JDK，不依赖引擎）
```

`Game` 只提供 `keyDown` / `tick` / `grid` 入口，后端负责驱动和呈现。要加新后端
（SDL、Web、测试用的内存后端），实现 `GridRenderer` 并循环调用 `Game` 即可。时间
模型通过 `Game.setTicker` / `Game.setTicksPerSecond` 切换，同一套场景代码可以服务回合制
和实时游戏。渲染帧率由 vsync 跟随显示器刷新率（例如 280 Hz），逻辑按 Ticker 固定
步长推进，两者完全分离；场景用 `ctx.renderAlpha()` / `ctx.tickStep()` 在 tick 之间插值。
每个逻辑步还会广播 `TickEvent(delta, tick)`，实体继承 `Entity` 后用 `attachTicks(bus)`
订阅、实现 `onTick(TickEvent)` 即可获得独立于帧率的逻辑时钟。

## 运行

```bat
run.bat                    :: 回合制主 Demo
run.bat --rogue            :: 实时 Rogue（60 tick/s，WASD/方向键，F4 平滑，F5 保存，F9 读取）
run.bat --rt               :: 实时 Demo（固定步长 + 按住连续移动）
run.bat --terminal         :: 字符终端
run.bat --screenshot       :: 渲染数帧后保存 screenshot.png 并退出
run.bat --rt --screenshot  :: 实时 Demo 截图
run.bat --rogue --screenshot :: Rogue 截图
```

或直接 Gradle：

```bash
gradlew.bat run
gradlew.bat runRt          # 实时 Demo
gradlew.bat run --args="--terminal"
```

地图编辑器是独立应用：

```bat
map-editor\run.bat
```

终端模式请从 Windows Terminal 或 cmd 运行（Git Bash 的 stdin 不是控制台句柄，
原始输入模式会降级）。libGDX 模式需要可用的 OpenGL。

## 构建

```bat
build.bat
```

手动构建要注意本机环境的一个坑：

```bash
gradlew.bat build -Dhttp.nonProxyHosts=* -Dhttps.nonProxyHosts=*
```

`~/.gradle/gradle.properties` 里配了本地代理 `127.0.0.1:7892`，但该服务当前不在线；
Gradle 9 不应用项目级 `systemProp.*`，所以绕过参数必须放在命令行。`build.bat` /
`run.bat` 已经带上。代理恢复后可以去掉这两个 `-D`，或删除那段全局配置。

Gradle 9.9.2 wrapper 的发行版来自腾讯云镜像并用 SHA-256 锁定，依赖从阿里云
Maven 镜像拉取。包名 `dev.viola.engine`，入口 `dev.viola.engine.Main`。

**LWJGL 被强制升级到 3.3.6**：libGDX 1.14.2 默认带的 3.3.3 在 JDK 25 上会因 JNI
版本不兼容在 `glfw.dll` 里崩溃（`EXCEPTION_ACCESS_VIOLATION`），3.3.6 API 兼容且
修复了该问题。见 `build.gradle` 的 `resolutionStrategy`。

## 操作

- 方向键：移动 `@`；怪物和 `#` 墙会阻挡，`$` 与 `~` 可以穿过
- Enter：打开提示框（`Prompt`）
- T：打开对话条（`DialogueBox`）
- PageUp/PageDown：提示框翻页
- Enter/Space/→：对话条翻页，最后一页关闭；← / PageUp 回退
- `+` / `-`：只缩放游戏画面（1×–3×），HUD 的字符大小和尺寸保持不变
- F11：切换全屏（libGDX 窗口模式）
- Esc：退出

游戏区与 HUD 是**两个独立的网格**：游戏区随缩放改变字符大小和可见格数，HUD 固定
20 列、字符大小固定。HUD 只负责背景和文字，边框（如果启用）由渲染器以固定像素绘制，
因此不存在字符画框的边角错位，高度也始终与游戏区一致。**默认边框厚度为 0，即无边框**；
需要时通过 `GdxLauncher.launch(scene, zoom, hudCols, borderPx, ...)` 的第四参数开启。
提示框和对话条限定在游戏区内，不会盖住 HUD。按 F11 切换全屏。

两个后端的行为完全一致，因为按键事件来自同一套 `KeyEvent`。

## 字体渲染

libGDX 后端使用 **Unscii-16** 生成的 8×16 CP437 图集
（`cp437-8x16.png`，16×16 网格共 256 字，位于 `src/main/resources/fonts/`）。

Unscii 由 viznut 发布，**Public Domain / CC-0**——唯一例外是 `unscii-16-full.*`
和 `unifont.hex` 等含 Unifont 内容的文件，本项目未使用它们。图集由
`tools/GenCp437.java` 从 `tools/unscii-16.hex` 生成：用 IBM437 字符集把 256 个
CP437 码位解码成 Unicode，再从 Unscii 位图中取出字形，拼成透明背景 + 白色字形的
标准图集。

清晰度由三条规则保证：

- 纹理过滤使用 Nearest。
- 只做整数倍缩放（`SCALE = 2`），字形按 8×16 原生尺寸绘制，不拉伸。
- `FitViewport` 等比缩放窗口并居中，多余区域用纯黑 letterbox 填充。

Unicode 框线字符（`─│┌┐╔═╗` 等）映射回 CP437 索引，画出来是真正的连续框线，
与终端后端一致，不是 ASCII 替代字符。

重新生成图集：

```bash
java tools/GenCp437.java tools/unscii-16.hex src/main/resources/fonts/cp437-8x16.png
```

网格默认为 80×30（8×16 字形 ×2 缩放 = 1280×960，适配 1080p 屏）。

## 写一个场景

```java
public final class MyScene extends Scene {
    @Override
    public void render(Grid g, double dt) {
        g.drawBox(new Rect(2, 2, 20, 8), BoxStyle.DOUBLE, Color.CYAN, Color.BLACK);
        g.drawText(4, 4, "Hello 世界", Color.WHITE, Color.BLACK);
    }

    @Override
    public boolean handleKey(KeyEvent e) {
        if (e.is(KeyType.ESCAPE)) {
            ctx.quit();
            return true;
        }
        return false;
    }
}
```

`ctx` 由场景栈注入：`ctx.bus()`、`ctx.scenes()`、`ctx.screenWidth()/screenHeight()`。

## 实体模型

演示场景改用面向对象模型：

```java
public abstract class Entity {
    public abstract int glyph();
    public abstract Color color();
    public boolean blocking() { return false; }
}

public final class Monster extends Entity {
    @Override public boolean blocking() { return true; }
}
```

移动与碰撞在 `Player.tryMove(dx, dy, entities, bounds)` 里：先钳制到世界边界，
再检查目标格是否有 `blocking()` 的实体。

`dev.viola.engine.ecs` 包（`World` / `Component` / `EcsSystem` / `SystemScheduler`）完整
保留，连同 `CollisionTest` 的 ECS 版本一起，作为数据驱动方案的可选实现：

```java
int id = world.create();
world.add(id, new Position(5, 5));
for (int e : world.query(Position.class, Glyph.class)) { ... }
```

## 测试

```bash
gradlew.bat test
```

测试不依赖图形或终端，直接驱动逻辑核心：

- `PlayerMovementTest` —— 用真实的 `Game` + `DemoScene` 发方向键，扫描渲染后的 `Grid` 找到 `@`，验证每次按键精确移动一格、非法按键不移动、四个边界都钳制住。
- `PromptModalTest` —— Enter 打开提示框后方向键被吞、世界冻结，Esc 关闭后恢复；无提示框时 Esc 退出游戏。
- `DialogueBoxTest` —— T 打开对话条，Enter/Space 翻页并在最后一页关闭，← 回退，打开期间移动被抑制，且只在自己的矩形内绘制。
- `CameraTest` —— 居中、边界钳制、坐标互换、可见性、小世界居中、视口变化后重新钳制。
- `PagerTest` —— 分页切分、空列表、翻页边界。
- `HudTest` —— Grid 左右切分、面板内容区内缩、绘制不越界到游戏区。
- `PromptPaginationTest` —— 长文本分页，PageDown/PageUp 换页并伴随页码变化。
- `CollisionTest` —— ECS 版本：带 `Collidable` 的实体阻挡移动，不带的可穿过，四个方向都拦得住。
- `OopCollisionTest` —— 面向对象版本：怪物/墙阻挡、道具可穿过、四方向阻挡、边界钳制、玩家不挡自己。
- `GridTest` —— 文本/矩形/框线绘制、越界裁剪、宽字符占两格与右边界截断。
- `WorldTest` —— ECS 实体增删、组件读写、多组件查询、销毁清理。
- `EventBusTest` —— 精确类型派发、父类型接收子类型、取消订阅。
- `InputParserTest` —— 原始字节流（方向键 CSI 序列、可打印字符、Ctrl 组合、单独 Esc）解析为 `KeyEvent`。

## 已知限制

- libGDX 后端在 JDK 25 + LWJGL 3.3.3 下会打印 Unsafe / JNI 版本警告，实测不影响运行。
- 终端后端的 Alt+方向键等组合键只做基础处理。
- libGDX 后端的字形集是 CP437 的 256 个字符；不支持的 Unicode 显示为 `?`。
- 无存档、无地图/FOV、无消息日志——这些应作为独立系统加在 ECS 之上。

## 关于「重写 Dwarf Fortress」

DF 是闭源二进制，不存在把二进制"移植"到某引擎的路径。现实做法是 clean-room
重实现：先把引擎这一层做稳，再用它做一个 DFS 风格的小游戏（世界生成 → 单位
模拟 → 建造），逐个替换系统。现在这套双后端骨架就是那层地基。
