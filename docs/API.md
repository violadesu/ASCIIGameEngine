# ASCIIEngine API 参考

版本 0.1.0 · 包根 `dev.viola.engine`

---

## 1. 架构与依赖方向

```
Game ──► SceneStack ──► Scene
  │            └──────► Grid / Cell / Color
  ├──► EventBus ──► Event, KeyEvent, ResizeEvent, TickEvent
  └──► GameContext（屏幕尺寸 / 场景栈 / 退出）

backend.terminal : Terminal + InputParser + AnsiGridRenderer  ──► Game
backend.gdx      : GdxGridRenderer + GdxInput                 ──► Game
```

逻辑核心 `Game` **不依赖**终端或 OpenGL。后端负责驱动帧循环、把输入转成
`KeyEvent`、把 `Game.grid()` 呈现出来。新增后端只需要实现 `GridRenderer` 并按需
调用 `Game.keyDown` / `Game.tick`。

---

## 2. 核心类型（包 `dev.viola.engine.core`、`dev.viola.engine.core.grid`、`dev.viola.engine.core.camera`）

几何与颜色值类型在 `core`，网格缓冲在 `core.grid`，摄像机与插值在 `core.camera`。

### Grid

字符后台缓冲。场景每帧往这里绘制，后端负责呈现。

| 方法 | 说明 |
| --- | --- |
| `Grid(int width, int height)` | 创建网格，初始为空白 |
| `int width()` / `int height()` | 尺寸 |
| `Rect bounds()` | `(0,0,width,height)` |
| `void setClearColor(Color fg, Color bg)` | 设置 `clear()` 使用的默认前景/背景 |
| `void clear()` / `void clear(Color fg, Color bg)` | 填充整屏 |
| `Cell get(int x, int y)` | 越界返回空白格 |
| `void put(int x, int y, Cell c)` | 写入单格，越界忽略 |
| `void fillRect(Rect r, Cell c)` | 填充矩形，自动裁剪 |
| `void drawBox(Rect r, BoxStyle s, Color fg, Color bg)` | 画边框 |
| `void drawText(int x, int y, String text, Color fg, Color bg)` | 画文本，越界裁剪 |
| `void drawText(int x, int y, String text)` | 使用默认清屏色 |
| `void drawTextCentered(Rect r, int y, String text, Color fg, Color bg)` | 在矩形内水平居中 |

`drawText` 按 Unicode 码位迭代，双宽字符占两格，右边界处的宽字符会被替换为空格。

### Cell

不可变值对象，用相等性做帧差分。

| 成员 | 说明 |
| --- | --- |
| `Cell(int codepoint, Color fg, Color bg)` | 构造 |
| `int codepoint()` / `Color fg()` / `Color bg()` | 访问器 |
| `static Cell blank(Color fg, Color bg)` | 空格 |
| `static Cell wideTail(Color bg)` | 双宽字形第二格的哨兵（码位 0） |
| `boolean isWideTail()` | 是否为哨兵格 |

### Color

24-bit RGB 不可变记录。预置常量：`BLACK WHITE GRAY DARK_GRAY RED GREEN YELLOW
BLUE CYAN MAGENTA ORANGE`。

| 方法 | 说明 |
| --- | --- |
| `Color(int r, int g, int b)` | 分量自动钳制到 0–255 |
| `static Color rgb(int r, int g, int b)` | 同上 |
| `Color scale(double factor)` | 按比例调整亮度 |

### Rect

| 方法 | 说明 |
| --- | --- |
| `Rect(int x, int y, int w, int h)` | 构造 |
| `int right()` / `int bottom()` | 右/下边界（**开区间**） |
| `boolean contains(int px, int py)` | 命中测试 |
| `Rect inset(int d)` | 四周向内收缩 |
| `Rect intersect(Rect o)` | 交集 |
| `Rect centered(int w, int h)` | 中心对齐的子矩形 |

### TextWidth

| 方法 | 说明 |
| --- | --- |
| `static int of(int codepoint)` | 列宽：CJK/全角/emoji 为 2，控制符为 0，其余为 1 |
| `static int ofString(String s)` | 字符串总列宽 |

### BoxStyle

记录六个边框字形。预置：`SINGLE`、`DOUBLE`、`ROUNDED`、`ascii()`。

### Camera

把更大的世界映射到视口。纯几何对象，不负责绘制；场景通过它换算坐标并跳过
不可见的实体。

| 方法 | 说明 |
| --- | --- |
| `Camera(int viewWidth, int viewHeight)` | 视口与世界同尺寸 |
| `Camera(int viewWidth, int viewHeight, int worldWidth, int worldHeight)` | 指定世界尺寸 |
| `void setViewport(int w, int h)` / `setWorldSize(int w, int h)` | 更新尺寸并重新钳制 |
| `void moveTo(int viewX, int viewY)` / `moveBy(int dx, int dy)` | 设置视口左上角（世界坐标，带钳制） |
| `void centerOn(int worldX, int worldY)` | 以某点居中，钳制到世界边界 |
| `int screenX(int worldX)` / `screenY(int worldY)` | 世界 → 屏幕 |
| `int worldX(int screenX)` / `worldY(int screenY)` | 屏幕 → 世界 |
| `boolean isVisible(int worldX, int worldY)` | 是否在视口内 |
| `Rect visibleWorldRect()` | 当前可见的世界矩形 |
| `void followSmooth(double x, double y, int mx, int my, double responsiveness, double dt)` | 浮点死区跟随，指数缓动逼近目标；实时游戏的平滑镜头 |
| `void glideToCenter(int x, int y, double duration, Interpolation easing)` | 定时缓动居中，配合 `update(dt)` |

世界比视口小时，视口居中显示（原点可能为负）。

---

## 3. 游戏核心（包 `dev.viola.engine.game`，时间模型在 `dev.viola.engine.game.ticker`）

### Game

后端无关的逻辑核心：持有逻辑网格、场景栈、事件总线。

| 方法 | 说明 |
| --- | --- |
| `Game(int cols, int rows)` | 单网格（无 UI 层） |
| `Game(int gameCols, int gameRows, int uiCols, int uiRows)` | 游戏网格 + 独立透明 UI 层 |
| `void start(Scene initial)` | 压入初始场景并启动；只能调用一次 |
| `void keyDown(KeyEvent event)` | 把按键分发给栈顶场景 |
| `void setTicker(Ticker ticker)` | 选择时间模型（默认 `VariableTicker`） |
| `void setTicksPerSecond(int tps)` | 快捷方式：切换到每秒 `tps` 次的固定步长 ticker |
| `void tick(double frameDelta)` | 每个逻辑步先广播 `TickEvent` 再 update，然后渲染游戏网格与 UI 层 |
| `void resize(int gameCols, int gameRows, int uiCols, int uiRows)` | 重建网格并广播 `ResizeEvent` |
| `Grid grid()` | 游戏网格 |
| `Grid uiGrid()` | UI 层（未配置时为 `null`） |
| `GameContext context()` | 场景共享上下文 |
| `EventBus bus()` | 事件总线 |
| `boolean isRunning()` | 是否仍在运行 |
| `void stop()` | 请求退出（场景内通常用 `ctx.quit()`） |
| `void shutdown()` | 清空场景栈（清理阶段调用） |

UI 层与游戏网格分离后，后端可以让两者使用不同的缩放：放大游戏画面不影响 UI 的字符
大小。UI 层默认全透明（`Cell.EMPTY`），只有绘制过的格子可见。

### Ticker（包 `dev.viola.engine.game.ticker`）

时间模型，决定 update 如何被帧时钟驱动。

| 实现 | 说明 |
| --- | --- |
| `VariableTicker` | 每帧一次，dt 可变 |
| `FixedStepTicker(stepSeconds)` | 固定步长累加；长帧钳制到 0.25s；`alpha()` 返回 0..1 供插值 |
| `TurnTicker` | 不自动更新，完全由事件驱动（回合制） |

`FixedStepTicker.alpha()` 返回当前步内进度，`step()` 返回步长。`Game` 每帧把它们
写入 `GameContext.renderAlpha()` / `tickStep()`，场景据此在两次 tick 之间插值渲染。
渲染帧率由 vsync 决定（例如 280 Hz），与逻辑 tick 率完全分离。

### InputState（包 `dev.viola.engine.input`）

电平触发输入，与 `KeyEvent`（边沿触发）互补。

| 方法 | 说明 |
| --- | --- |
| `boolean isDown(KeyType)` | 该键当前是否按住 |
| `boolean isCharDown(int)` | 字母/数字/空格是否按住 |
| `boolean ctrl()` / `shift()` / `alt()` | 修饰键状态 |
| `InputState.NONE` | 后端无法报告状态时使用 |

### Saveable（包 `dev.viola.engine.game`）

| 方法 | 说明 |
| --- | --- |
| `void save(DataOutput out)` | 写出状态 |
| `void load(DataInput in)` | 读入状态 |

格式由游戏决定，引擎只提供约定。Rogue Demo 实现了这一接口：保存种子、楼层、
玩家、怪物、物品与探索位图，地图由种子确定性重建；F5 保存、F9 读取。

### GameContext

注入到每个 `Scene` 的服务集合。

| 方法 | 说明 |
| --- | --- |
| `EventBus bus()` | 事件总线 |
| `SceneStack scenes()` | 场景栈，可调用 `push` / `pop` |
| `int screenWidth()` / `int screenHeight()` | 游戏网格尺寸 |
| `int uiWidth()` / `int uiHeight()` | UI 层尺寸 |
| `InputState inputState()` | 电平输入（后端注入） |
| `double renderAlpha()` | 当前 tick 内已流逝的比例（0..1），用于渲染插值 |
| `double tickStep()` | 上一逻辑步长（秒）；可变步长时为帧 delta |
| `void quit()` | 结束主循环 |

---

## 4. 场景（包 `dev.viola.engine.scene`）

### Scene

抽象基类。栈顶场景接收输入与更新，**所有**场景从底到顶渲染。

| 成员 | 说明 |
| --- | --- |
| `protected GameContext ctx` | 由场景栈注入 |
| `void onEnter()` | 入栈回调 |
| `void onExit()` | 出栈回调 |
| `UpdatePolicy updatePolicy()` | `ALWAYS` / `WHEN_ON_TOP`（默认）/ `NEVER` |
| `void pause()` / `void resume()` | 被压栈覆盖 / 恢复时回调 |
| `void update(double dt)` | 逻辑更新 |
| `void render(Grid grid, double dt)` | 绘制游戏网格 |
| `void renderUi(Grid ui, double dt)` | 绘制 UI 层（默认空） |
| `boolean handleKey(KeyEvent event)` | 返回 `true` 表示消费该按键 |

### SceneStack

| 方法 | 说明 |
| --- | --- |
| `void push(Scene scene)` | 入栈并调用 `onEnter` |
| `Scene pop()` | 出栈并调用 `onExit` |
| `Scene top()` | 栈顶 |
| `int depth()` | 栈深度 |
| `void clear()` | 清空（逐个触发 `onExit`） |
| `void update(double dt)` | 按策略分发：`ALWAYS` 场景总是更新，栈顶场景除非 `NEVER` 才更新 |
| `void renderUi(Grid ui, double dt)` | 从底到顶渲染 UI 层 |
| `void render(Grid grid, double dt)` | 从底到顶渲染全部 |
| `boolean handleKey(KeyEvent event)` | 仅派发给栈顶 |

`push` 会暂停当前栈顶，`pop` 会恢复新的栈顶。

模态对话框的本质：压入一个吞掉所有输入的 `Scene`。

---

## 5. 事件（包 `dev.viola.engine.event`）

### Event

空标记接口。

### EventBus

同步发布/订阅。按 `isInstance` 匹配，因此订阅父类型可以收到子类型。

| 方法 | 说明 |
| --- | --- |
| `<T extends Event> Subscription on(Class<T>, Consumer<T>)` | 订阅 |
| `void emit(Event event)` | 派发 |
| `void clear()` | 清除所有订阅 |
| `Subscription.close()` | 取消单个订阅 |

### KeyType

`CHAR, UP, DOWN, LEFT, RIGHT, ENTER, ESCAPE, TAB, BACKSPACE, DELETE, INSERT,
HOME, END, PAGE_UP, PAGE_DOWN, F1 … F12`

### KeyEvent

| 成员 | 说明 |
| --- | --- |
| `KeyType type` | 键类型 |
| `int codepoint` | `CHAR` 时的 Unicode 码位 |
| `boolean ctrl/alt/shift` | 修饰键 |
| `static KeyEvent of(KeyType)` | 特殊键 |
| `static KeyEvent of(KeyType, ctrl, alt, shift)` | 带修饰键 |
| `static KeyEvent ch(int codepoint, ctrl, alt, shift)` | 字符键 |
| `boolean is(KeyType)` / `isChar(int)` / `isChar(int, boolean ctrl)` | 便捷判断 |

### ResizeEvent

`record ResizeEvent(int width, int height)`。

### TickEvent

`record TickEvent(double delta, long tick) implements Event`。

每个逻辑步广播一次（固定步长下每个 tick 一次，`VariableTicker` 下每帧一次）。
`delta` 为步长秒数，`tick` 为递增序号。实体用 `attachTicks(bus)` 订阅并实现
`onTick(TickEvent)`，即可获得与渲染帧率解耦的逻辑时钟；`close()` 订阅句柄即可停止。

---

## 6. ECS（包 `dev.viola.engine.ecs`，保留可选）

演示场景已改用面向对象实体（`dev.viola.engine.demo.Entity` 及其子类），但 ECS 完整保留，
可作为数据驱动方案使用。

### Component

空标记接口。组件类型身份即运行时类。

### World

实体是 `int`；组件按类型分桶存储。

| 方法 | 说明 |
| --- | --- |
| `int create()` | 创建实体 |
| `void destroy(int entity)` | 删除实体及其全部组件 |
| `boolean isAlive(int entity)` | 是否存活 |
| `<T extends Component> T add(int entity, T component)` | 添加/覆盖组件，返回原对象 |
| `<T extends Component> T get(int entity, Class<T> type)` | 取组件，不存在返回 `null` |
| `boolean has(int entity, Class<? extends Component> type)` | 是否存在 |
| `void remove(int entity, Class<? extends Component> type)` | 移除单个组件 |
| `int[] query(Class<? extends Component>... types)` | 同时拥有所有组件的实体快照 |
| `int entityCount()` | 存活实体数 |

`query` 以最小的桶作为驱动，返回数组快照，可在遍历中安全调用 `remove`。

### EcsSystem

| 方法 | 说明 |
| --- | --- |
| `void update(World world, double dt)` | 每 tick 调用 |

### SystemScheduler

| 方法 | 说明 |
| --- | --- |
| `SystemScheduler add(EcsSystem system)` | 按插入顺序注册 |
| `void tick(World world, double dt)` | 依次执行 |
| `void clear()` | 移除全部 |

### Collidable（示例组件，包 `dev.viola.engine.demo`）

空标记组件。带 `Collidable` 的实体阻挡移动，不带的可穿过。`MovementSystem`
在目标格上查询 `Position + Collidable` 决定是否放行。

### 面向对象实体（包 `dev.viola.engine.world`，demo 继承）

| 类 | 说明 |
| --- | --- |
| `Entity` | 抽象基类：`x()` / `y()` / `setPosition()`、`glyph()`、`color()`、`blocking()`、`onTick(TickEvent)`、`attachTicks(bus)` |
| `Player` | 玩家；`tryMove(dx, dy, entities, bounds)` 先边界钳制再检查阻挡，返回是否实际移动 |
| `Monster` | 阻挡实体 |
| `Item` | 可穿过 |
| `Wall` | 静态阻挡 |

---

## 7. UI（包 `dev.viola.engine.ui`）

### Box

可配置的框：任意 `Rect`、边框样式、颜色、可选居中标题。`Prompt` 与
`DialogueBox` 都基于它，也可以在自己的场景里直接使用。

| 方法 | 说明 |
| --- | --- |
| `Box(Rect rect)` | 构造 |
| `Box rect(Rect)` / `style(BoxStyle)` / `background(Color)` / `border(Color)` / `textColor(Color)` / `title(String)` / `titleColor(Color)` | 链式配置 |
| `void draw(Grid grid)` | 填充背景（默认纯黑）、画边框、居中绘制标题 |

### 控件系统（包 `dev.viola.engine.ui`）

| 类 | 说明 |
| --- | --- |
| `Widget` | 基类：`bounds`、`preferredHeight()`、`preferredWidth()`、`layout(Rect)`、`render(Grid, Theme)`、`focusable()`、`handleKey(KeyEvent)` |
| `Label` | 单行文本，接受 `Supplier<String>` 动态绑定 |
| `Button` | 可聚焦，Enter/Space 激活，固定宽度 = 标签长 + 2 |
| `ListView` | 可聚焦列表，上下导航、滚动窗口、Enter 选择 |
| `Divider` | 水平分隔线 |
| `Column` | 垂直堆叠，`add` / `removeAll` / `spacing` |
| `Row` | 水平排列，固定宽度优先、剩余等分给 flex 子项 |
| `ScrollPanel` | 裁剪 + 垂直滚动 + 右侧滚动条；`scrollBy(int)` 由场景驱动 |
| `FocusManager` | 收集可聚焦控件，Tab/上下切换，先把按键交给聚焦控件 |

嵌套容器会递归布局，`FocusManager` 能穿透 `Column` / `Row` / `ScrollPanel` 收集内部控件。

### Hud

右对齐的交互面板，承载控件树。负责背景、标题、布局和焦点。

| 方法 | 说明 |
| --- | --- |
| `Hud(int width, String title)` | 宽度（UI 列）与标题 |
| `Column content()` | 控件树，用 `add(...)` 添加控件 |
| `void draw(Grid)` | 填充背景、画标题、布局并渲染控件 |
| `boolean hasFocus()` / `void toggleFocus()` | 焦点状态；Tab 由场景调用 |
| `boolean handleKey(KeyEvent)` | 路由给聚焦控件 |
| `Hud theme(Theme)` | 替换主题 |

焦点可见：标题在聚焦时切换为高亮色。

### Pager

把行列表切成固定大小的页并记录当前页，`Prompt` 与 `DialogueBox` 共用。

| 方法 | 说明 |
| --- | --- |
| `Pager(List<String> lines, int linesPerPage)` | 切分；空列表视为一页 |
| `List<String> current()` | 当前页内容 |
| `int count()` / `index()` / `displayIndex()` | 页数 / 0 基索引 / 1 基页码 |
| `boolean next()` / `previous()` | 翻页，越界返回 `false` |
| `boolean isFirst()` / `isLast()` / `hasNext()` | 状态查询 |
| `void reset()` | 回到第一页 |

### Prompt

居中的模态提示框（原 `Dialog`，**无阴影**）。正文自动分页，默认自动尺寸并居中；
传入显式 `Rect` 可自定义大小与位置。

| 成员 | 说明 |
| --- | --- |
| `Prompt(String title, List<String> lines, List<String> options)` | 自动布局，在整个 Grid 居中 |
| `static Prompt in(Rect container, String title, List<String> lines, List<String> options)` | 自动尺寸，在容器内居中（如游戏区） |
| `Prompt(Rect rect, String title, List<String> lines, List<String> options)` | 固定矩形 |
| 输入 | ↑/↓ 切换选项；PageUp/PageDown 翻页；Enter/Esc 关闭（`ctx.scenes().pop()`）；其余按键全部吞掉 |
| 页码 | 多页时右下角显示 `当前/总数` |

### DialogueBox

Undertale 风格的对话条：底部（或顶部）宽条，含说话者名字与分页正文。

| 成员 | 说明 |
| --- | --- |
| `DialogueBox(String speaker, List<String> lines)` | 底部预设（8 行高，左右各留 1 格） |
| `DialogueBox(Anchor anchor, String speaker, List<String> lines)` | `TOP` 或 `BOTTOM` |
| `static DialogueBox in(Rect container, String speaker, List<String> lines)` | 贴在容器底部（如游戏区） |
| `static DialogueBox at(Rect rect, String speaker, List<String> lines)` | 固定矩形 |
| 输入 | Enter / Space / → / PageDown 下一页，最后一页关闭；← / PageUp 上一页；Esc 关闭 |
| 页码 | 多页时右下角显示 `当前/总数`；继续标记 `v`，最后一页变为 `x` |

---

## 8. 渲染与后端

### GridRenderer（包 `dev.viola.engine.render`）

| 方法 | 说明 |
| --- | --- |
| `void present(Grid grid)` | 呈现一帧 |

实现：`AnsiGridRenderer`（终端差分）、`GdxGridRenderer`（OpenGL）。

### TerminalBackend（包 `dev.viola.engine.backend.terminal`）

| 成员 | 说明 |
| --- | --- |
| `TerminalBackend(Terminal terminal, Game game)` | 构造 |
| `void run(Scene initial)` | 进入备用屏幕、启动输入线程、以 60 Hz 驱动 `game`，退出时恢复终端 |

### GdxLauncher / GdxBackend（包 `dev.viola.engine.backend.gdx`）

| 成员 | 说明 |
| --- | --- |
| `static void launch(Scene initial, int cols, int rows)` | 打开窗口并运行 |
| `static void launch(Scene initial, int cols, int rows, boolean screenshot)` | 同上；`screenshot` 模式渲染若干帧后保存 `screenshot.png` 并退出 |

窗口用 `FitViewport` 等比缩放，字形按 8×16 原生尺寸 ×2 绘制，Nearest 过滤。

---

## 9. 终端层（包 `dev.viola.engine.terminal`）

### Terminal

| 方法 | 说明 |
| --- | --- |
| `int width()` / `int height()` | 当前尺寸 |
| `void refreshSize()` | 重新查询终端尺寸 |
| `void write(String s)` / `void flush()` | UTF-8 输出 |
| `void clear()` | 清屏 |
| `void enterAlternateScreen()` / `leaveAlternateScreen()` | 备用屏幕 |
| `void hideCursor()` / `showCursor()` | 光标 |
| `InputStream input()` | 原始输入流 |
| `void close()` | 恢复终端状态 |

### Terminals

| 方法 | 说明 |
| --- | --- |
| `static Terminal create()` | 启用 Win32 原始输入与 VT 输出，返回 `AnsiTerminal`；失败时降级 |

### InputParser

把终端字节流解析为 `KeyEvent`。内部有读取线程与解析线程。

| 方法 | 说明 |
| --- | --- |
| `InputParser(InputStream in)` | 构造（不启动） |
| `void start()` / `void stop()` | 启停线程 |
| `KeyEvent poll()` | 非阻塞取事件，空则返回 `null` |

支持：方向键 CSI/SS3、功能键、Home/End/PageUp/PageDown、可打印 UTF-8 字符、
Ctrl 组合（字节 1–26）、Alt 组合、单独 Esc。

### Win32

FFM 绑定，仅供终端后端内部使用。

| 方法 | 说明 |
| --- | --- |
| `static boolean isAvailable()` | FFM 是否可用 |
| `static boolean enableVtOutput()` | 启用 VT 处理 |
| `static boolean enableRawInput()` | 关闭行缓冲/回显，启用 VT 输入 |
| `static int[] getWindowSize()` | `{cols, rows}`，未知返回 `null` |
| `static void restoreAll()` | 恢复原始控制台模式 |

---

## 10. 示例

### 10.1 最小场景

```java
public final class HelloScene extends Scene {
    @Override
    public void render(Grid g, double dt) {
        g.clear(Color.GRAY, Color.BLACK);
        g.drawBox(g.bounds(), BoxStyle.SINGLE, Color.GRAY, Color.BLACK);
        g.drawTextCentered(g.bounds(), g.height() / 2, "HELLO", Color.WHITE, Color.BLACK);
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

启动（libGDX 窗口）：

```java
GdxLauncher.launch(new HelloScene(), 80, 30);
```

启动（字符终端）：

```java
Terminal terminal = Terminals.create();
try (terminal) {
    Game game = new Game(terminal.width(), terminal.height());
    new TerminalBackend(terminal, game).run(new HelloScene());
}
```

### 10.2 自定义 ECS 系统

```java
record Position(int x, int y) implements Component { }   // 实际使用时通常可变
record Velocity(float dx, float dy) implements Component { }

public final class GravitySystem implements EcsSystem {
    @Override
    public void update(World world, double dt) {
        for (int id : world.query(Position.class, Velocity.class)) {
            Position p = world.get(id, Position.class);
            Velocity v = world.get(id, Velocity.class);
            p.y += (int) (v.dy() * dt);
        }
    }
}
```

在场景里：

```java
private final World world = new World();
private final SystemScheduler systems = new SystemScheduler().add(new GravitySystem());

@Override
public void update(double dt) {
    systems.tick(world, dt);
}
```

### 10.3 接入新后端

```java
public final class NullRenderer implements GridRenderer {
    @Override
    public void present(Grid grid) {
        // 例如：把 Grid 转成图像、网络包、测试快照……
    }
}

Game game = new Game(80, 30);
game.start(new HelloScene());

// 你的循环里：
//   game.keyDown(keyEventFromYourInput);
//   game.tick(deltaSeconds);
//   renderer.present(game.grid());
```

---

## 11. 世界与地图（包 `dev.viola.engine.world`、`dev.viola.engine.world.tile`）

`Entity` 与 `Fov` 在 `world`，地图类型与渲染器在 `world.tile`。

### TileType

`record TileType(int glyph, Color fg, Color bg, boolean blocking, boolean opaque)`

- 所有同种格子共享一个实例，地图只存引用
- `opaque` 为 FOV 预留
- `glyph` 是渲染字形，可与地图文件里的符号不同（例如地板在地图里是 `.`，渲染为空格）

### TileSet

| 方法 | 说明 |
| --- | --- |
| `register(char symbol, TileType type)` | 注册地图文件符号 |
| `resolve(char symbol)` | 符号 → 类型；未知回退 `fallback` |
| `fallback()` | 回退类型 |
| `symbolOf(TileType)` | 反向查符号，供 `toText` 使用 |

**注意**：空白格与越界格通过空格 `' '` 解析。注册表必须把空格映射到地板，否则空白区域会回退成墙。

### TileResolver

`@FunctionalInterface TileType resolve(char symbol, int x, int y)`

默认实现查 `TileSet`。同一字符对应多种 tile（按坐标/邻域选变体）时，换一个 resolver 即可，`TileMap` 不用改。

### TileMap

| 方法 | 说明 |
| --- | --- |
| `TileMap(int w, int h, TileType fill)` | 创建并以 `fill` 填充 |
| `int width()` / `height()` / `Rect bounds()` | 尺寸 |
| `TileType at(int x, int y)` | 越界返回 `fill` |
| `void set(int x, int y, TileType)` | 写入 |
| `boolean isBlocking(int x, int y)` | 越界返回 `true` |
| `boolean isOpaque(int x, int y)` | 挡视线（FOV 用） |
| `static fromText(String, TileSet)` / `fromText(String, TileResolver)` | 解析文本地图 |
| `String toText(TileSet)` | 序列化回文本 |
| `int contentHash()` | 内容签名，供渲染缓存 |

文本格式：

```
; 注释行以分号开头（'#' 留给墙）
size 80 30
................
```

`size` 行可选，默认从数据推断。

### TileMapRenderer

`static void render(Grid grid, TileMap map, Camera camera)`

只遍历相机可见矩形，不可见格子完全跳过。

---

## 12. 地图编辑器（`map-editor/`）

独立的 Swing 应用，纯 JDK，不依赖引擎。

- 地形预设：Floor / Road / Grass / Wall / Water
- 画笔 / 填充工具，Ctrl+Z / Ctrl+Y 撤销重做
- `Options…` 调整地图尺寸并保留内容
- 保存的文本格式与 `TileMap.fromText` 完全兼容
- 运行：`map-editor/run.bat`

---

## 13. 约定与注意事项

- `Rect.right()` / `bottom()` 是**开区间**，与 `width()` / `height()` 配合使用。
- 组件按**精确运行时类**存储；`get(id, Base.class)` 找不到子类实例。
- `SceneStack` 只更新栈顶，因此模态对话框会自然冻结下层逻辑。
- 终端后端的坐标是字符格；libGDX 后端的逻辑世界也是字符格，缩放由视口负责。
- libGDX 后端字形集为 CP437 的 256 个字符，不支持的 Unicode 显示为 `?`。
