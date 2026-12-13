---
name: backpack-full-reference
description: 埃克希的背包模组 — 完整参考：项目概况、架构、进度、对话历史、关键决策
metadata: 
  node_type: memory
  type: project
  originSessionId: b70b7920-f1ae-4cda-a4f4-210e116cb373
---

# 埃克希的背包 (Exsbackpack Fly Mod) — 完整参考

> ⚠️ 本文件是 **2026-08-05 的历史快照**。UI/Menu 架构已于 **2026-09-11 重定向**：现行架构见 [[backpack-architecture]]，现行进度见 [[backpack-progress]]。

> 生成日期: 2026-08-05
> 覆盖会话: `51c12946`, `67486160`, `356ff721`, `84c1e73e`, `a8a570ff`, `b70b7920`（当前）

---

## 一、项目概述

- **路径**: `D:\workspace\backpack`
- **MC 版本**: 26.1.2，Fabric Loader 0.19.2，Loom 1.16.1
- **Java 25，Gradle 9.4.0**
- **包名**: `com.exxxee.backpack`
- **modid**: `exxxeebackpack`（旧构建名已于 2026-12-13 统一改为 `exsbackpack`）
- **构建命令**: `./gradlew build`

### 模组功能

**核心理念**: 给玩家一个可装备在胸甲槽的"背架"（Backpack Shelf），背架上有 4 个模块槽位。玩家可以将"存储单元"（Backpack Module）放入模块槽，每个存储单元提供 27 格额外储存空间。

### 物品系统

**背架 (Backpack Shelf)**:
- 一个可装备物品，穿在胸甲槽（EquipmentSlot.CHEST）
- 物品本身不带储存空间——它是一个"框架"
- 通过 `SHELF_MODULES` DataComponent 持有一个 `List<ItemStack>`（最多 4 个元素），存储"插在背架上的模块物品"
- 在创造模式标签"埃克希的背包"中可获取

**存储单元 (Backpack Module)**:
- 一个独立物品，可堆叠数 1
- 通过 `MODULE_INVENTORY` DataComponent 持有一个 `ModuleInventoryData`（包装 `ItemContainerContents`），提供 27 格实际储存
- 存储单元可以被放入背架的模块槽，也可以随时取出更换
- 玩家可以持有多个存储单元，按需切换

### 交互流程

1. **装备**: 玩家将背架放入胸甲槽。背架本身不提供储存，它只是一个 4 槽的模块容器
2. **插入模块**: 玩家打开物品栏 → 左侧出现背架面板 → 将存储单元放入 4 个 Tab 槽之一。存放方式：手持存储单元，点击 Tab 按钮右侧区域（跟原版 Slot 的放入逻辑一致，支持左键放入、右键单格交换）
3. **查看/使用存储**: 点击 Tab 按钮左侧区域 → 切换选中模块 → 右侧 27 格存储区显示对应模块的内容。玩家像使用原版箱子一样在 27 格区域中存取物品
4. **切换模块**: 4 个 Tab 各自对应背架上的一个模块槽，点击即可在 4 个存储单元之间切换，无需卸下背架
5. **取出模块**: 在物品栏界面中，手持空手点击 Tab 按钮右侧区域 → 模块被取回到鼠标手持中
6. **更换模块**: 手持新模块点击已有模块的 Tab → 交换：旧模块到手，新模块入槽

### UI 布局设计（CLAUDE.md 已确定）

```
  ╭─ 埃克希的背包 ──────────────────────╮ ╭─ 玩家物品栏 ──────────────────────╮
  │                                 │ │                                   │
  │  ┌────┐  ┌──┐┌──┐┌──┐┌──┐┌──┐  │ │  ┌──┐┌──┐┌──┐┌──┐┌──┐┌──┐┌──┐┌──┐  │
  │  │模块│  │01││02││03││04││05│  │ │  │  ││  ││  ││  ││  ││  ││  ││  │  │
  │  │ 0  │  ├──┤├──┤├──┤├──┤├──┤  │ │  ├──┤├──┤├──┤├──┤├──┤├──┤├──┤├──┤  │
  │  ├────┤  │06││07││08││09││10│  │ │  │  ││  ││  ││  ││  ││  ││  ││  │  │
  │  │模块│  ├──┤├──┤├──┤├──┤├──┤  │ │  ├──┤├──┤├──┤├──┤├──┤├──┤├──┤├──┤  │
  │  │ 1  │  │11││12││13││14││15│  │ │  │  ││  ││  ││  ││  ││  ││  ││  │  │
  │  ├────┤  ├──┤├──┤├──┤├──┤├──┤  │ │  ├──┤├──┤├──┤├──┤├──┤├──┤├──┤├──┤  │
  │  │模块│  │16││17││18││19││20│  │ │  │  ││  ││  ││  ││  ││  ││  ││  │  │
  │  │ 2  │  ├──┤├──┤├──┤├──┤├──┤  │ │  ├──┤├──┤├──┤├──┤├──┤├──┤├──┤├──┤  │
  │  ├────┤  │21││22││23││24││25│  │ │  │  ││  ││  ││  ││  ││  ││  ││  │  │
  │  │模块│  ├──┤├──┤├──┤├──┤├──┤  │ │  ├──┤├──┤├──┤├──┤├──┤├──┤├──┤├──┤  │
  │  │ 3  │  │26││27│              │ │  │  ││  ││  ││  ││  ││  ││  ││  │  │
  │  └────┘  └──┘└──┘              │ │  └──┘└──┘└──┘└──┘└──┘└──┘└──┘└──┘  │
  │  (选中模块 0, 蓝色高亮)         │ │                                   │
  │                                 │ │  ┌──┐┌──┐┌──┐┌──┐┌──┐┌──┐┌──┐┌──┐  │
  │  ┌──┐┌──┐                      │ │  │H1││H2││H3││H4││H5││H6││H7││H8│  │
  │  │全 ││排 │  (功能按钮)         │ │  ├──┤├──┤├──┤├──┤├──┤├──┤├──┤├──┤  │
  │  │部 ││序 │                      │ │  │H9│  │  │  │  │  │  │  │  │  │
  │  │放 ││整 │                      │ │  └──┘└──┘└──┘└──┘└──┘└──┘└──┘└──┘  │
  │  │入 ││理 │                      │ │        快捷栏 (1-9)                │
  │  └──┘└──┘                      │ │                                   │
  ╰─────────────────────────────────╯ ╰───────────────────────────────────╯
```

**布局说明**:
- **最左侧竖排 Tab 列**: 4 个模块槽，竖排堆叠。当前选中模块蓝色高亮。每个 Tab 左侧 8px 区域点击 → 切换选中；右侧 16px 区域点击 → 放入/取出/交换模块物品
- **Tab 右侧 27 格存储区**: 当前选中模块的内容，3 行 × 9 列 = 27 格（ASCII 图中每行只画 5 格示意）。功能等同原版箱子界面
- **左下角按钮区**: 计划中——"全部放入"（一键转移背包物品到存储单元）、"整理排序"
- **右侧**: MC 原版物品栏 GUI，完全不变。背架面板挂在其左侧，共存不干扰

### 扩展性设计

Widget 架构天然支持多容器——因为位置通过 `init(leftPos, topPos)` 传入，任何继承 `AbstractContainerScreen` 的界面（箱子、熔炉、工作台、漏斗……）都可以挂上背架面板，只需在 Mixin 里注入对应的 `init/addWidget/render/event` 四步。背架面板一行代码都不用改。

---

## 二、当前文件清单

### 服务端（src/main）

| 文件 | 说明 |
|------|------|
| `ExsbackpackFlyMod.java` | 模组入口，注册物品、标签、DataComponent |
| `Datacomponent/BackpackDataComponents.java` | 注册两个 DataComponentType |
| `Datacomponent/ModuleInventoryData.java` | record 包装 ItemContainerContents，27 格存储数据 |
| `item/BackpackItem.java` | 物品类，`use()` 返回 SUCCESS（空壳） |
| `item/BackpackItems.java` | 注册 BACKPACK_SHELF（背架）+ BACKPACK_MODULE（存储单元） |
| `item/ModCreativeModeTabs.java` | 创造模式标签"埃克希的背包" |

### 客户端（src/client）

| 文件 | 说明 |
|------|------|
| `client/ExsbackpackFlyModClient.java` | 空 ClientModInitializer |
| `client/ExsbackpackFlyModDataGenerator.java` | 空数据生成器 |
| `client/gui/screens/backpack/ModulesButton.java` | ✅ 模块 Tab 按钮（4 个） |
| `client/gui/screens/backpack/panelWidget.java` | ⚠ 面板容器，管理按钮和数据 |
| `client/gui/screens/backpack/ModulePage.java` | ❌ 空类，27 格存储区 widget |

### 资源配置

| 文件 | 说明 |
|------|------|
| `fabric.mod.json` | 入口点、mixin 引用 |
| `exsbackpack-fly-mod.mixins.json` | 服务端 mixin（空数组） |
| `exsbackpack-fly-mod.client.mixins.json` | 客户端 mixin（空数组） |
| `lang/zh_cn.json` | 中文翻译（背架/存储单元/埃克希的背包） |
| `lang/en_us.json` | 英文翻译 |
| `textures/gui/moduleTab.png` | Tab 按钮普通态贴图 |
| `textures/gui/moduleTab_selected.png` | Tab 按钮选中态贴图 |
| `textures/item/backpacks/backpack_shelf.png` | 背架物品贴图 |

---

## 三、数据架构

### DataComponent

```
SHELF_MODULES : DataComponentType<List<ItemStack>>
  - 挂在背架物品上
  - 存 4 个模块物品的列表
  - 注册: Codec.list(ItemStack.CODEC)
  - 无 networkSynchronized（当前只客户端读写）

MODULE_INVENTORY : DataComponentType<ModuleInventoryData>
  - 挂在存储单元物品上
  - 27 格物品容器内容
  - ModuleInventoryData = record(ItemContainerContents items)
```

### 物品

| 物品 | 装备位置 | 组件 |
|------|---------|------|
| BACKPACK_SHELF | EquipmentSlot.CHEST | SHELF_MODULES = List.of() |
| BACKPACK_MODULE | — | MODULE_INVENTORY = ModuleInventoryData.EMPTY |

---

## 四、客户端 Widget 架构

### 4.1 继承关系

```
TabOrderedElement (interface)
 └─ GuiEventListener (interface) — 鼠标/键盘事件合同
      └─ ContainerEventHandler (interface) — getChildAt() 子组件事件路由
           └─ AbstractContainerEventHandler (abstract) — focused/dragging 状态
                └─ Screen — renderables[] / children[] / narratables[]
                     └─ AbstractContainerScreen — leftPos, topPos, imageWidth/Height, menu
                          └─ AbstractRecipeBookScreen — recipeBookComponent 集成模板
                               └─ InventoryScreen — 我们注入的目标

Renderable (interface) — extractRenderState()
 └─ TabOrderedElement (interface) — getTabOrderGroup()
 └─ GuiEventListener (interface)

AbstractWidget — x, y, w, h, isHovered, visible, active, alpha, tooltip
 └─ AbstractButton — onPress, createNarration
      └─ Button — OnPress 回调接口
           ├─ Button.Plain — extractDefaultSprite + extractDefaultLabel
           ├─ ImageButton — WidgetSprites → blitSprite
           │    ├─ ModulesButton ← 我们的
           │    └─ RecipeBookTabButton
           └─ SpriteIconButton — 图标+可选文字
```

### 4.2 Screen 的三种列表

| 列表 | 加入方式 | 用途 |
|------|---------|------|
| `renderables[]` | `addRenderableWidget()` / `addRenderableOnly()` | 自动渲染 |
| `children[]` | `addWidget()` / `addRenderableWidget()` | 事件路由 |
| `narratables[]` | `addWidget()` / `addRenderableWidget()` | 旁白朗读 |

- `addRenderableWidget(widget)` = 同时加入三个列表
- `addWidget(widget)` = 只加入 children + narratables，**不自动渲染**

### 4.3 RecipeBookComponent 的集成模式


AbstractRecipeBookScreen 的集成方式：

```java
// init() — 只加入事件路由，不加入自动渲染
this.addWidget(this.recipeBookComponent);

// extractRenderState() — 手动渲染
this.recipeBookComponent.extractRenderState(graphics, mouseX, mouseY, a);

// mouseClicked() — 事件优先
if (this.recipeBookComponent.mouseClicked(event, doubleClick)) {
    this.setFocused(this.recipeBookComponent);
    return true;
}
```

**关键：RecipeBookComponent 加入 children[]（事件路由）但不加入 renderables[]（不自动渲染）。渲染由 Screen 手动调用。**

---

## 五、panelWidget 当前实现

### 5.1 接口与字段

```java
public class panelWidget implements Renderable, GuiEventListener {
    private List<ModulesButton> modulesButtons = Lists.newArrayList();  // 4 个按钮
    private ModulesButton selectedTab;   // 当前选中
    private int leftPos;                 // 物品栏左边缘
    private int topPos;                  // 物品栏上边缘
    private int bottomPos;               // 未使用
    private int rightPos;                // 未使用
```

`Renderable` 要求实现 `extractRenderState(...)`——渲染入口。
`GuiEventListener` 要求 `setFocused(boolean)` 和 `isFocused()`，其余事件方法有默认空实现。

### 5.2 init(int leftPos, int topPos)

```java
public void init(int leftPos, int topPos) {
    this.leftPos = leftPos;
    this.topPos = topPos;
    this.initVisuals();
}
```

**职责**: 接收物品栏位置（将来由 Mixin 从 AbstractContainerScreen 传入），存字段后立即调 initVisuals 造按钮。

**为什么不是收 width/height 自己算**: leftPos/topPos 已经在 AbstractContainerScreen.init() 里算好了，panel 不需要重复算，直接收最终坐标更简洁。

### 5.3 initVisuals()

```java
public void initVisuals() {
    for (int tabIndex = 0; tabIndex < 4; tabIndex++) {
        this.modulesButtons.add(
            new ModulesButton(
                leftPos - 24,           // x: 贴物品栏左边
                topPos + tabIndex * 20,  // y: 竖排
                tabIndex,               // 第几个模块槽
                this::onTabButtonPress, // 点击回调
                this                    // panel 自己
            )
        );
    }
}
```

**5 个参数的意义**:

| 参数 | 值 | 含义 |
|------|---|------|
| x | `leftPos - 24` | 按钮 24px 宽，放在物品栏左侧 |
| y | `topPos + tabIndex * 20` | 4 个按钮竖排，间距 20px |
| tabIndex | 0-3 | 对应 SHELF_MODULES 列表的索引 |
| onPress | `this::onTabButtonPress` | 方法引用——按钮存下，点击时调 |
| panel | `this` | panel 自己，按钮通过它调数据方法 |

### 5.4 onTabButtonPress(Button button)

```java
private void onTabButtonPress(final Button button) {
    if (this.selectedTab != button && button instanceof ModulesButton modulesButton) {
        this.replaceSelected(modulesButton);
    }
}
```

**触发链**: 按钮被点左区 → `this.onPress.onPress(this)` → panel 的 `onTabButtonPress(button)` → 判断不是同一个 → `replaceSelected`

**参数来源**: 按钮的 `mouseClicked` 里 `this.onPress.onPress(this)`——`this` 是按钮自己，所以 `button` 就是被点的那个按钮。

**类型判断**: `onPress` 的类型是 `Button.OnPress`，参数固定为 `Button` 类型。传进来的 `ModulesButton` 是 `Button` 的子类，所以需要 `instanceof` 转换。

### 5.5 replaceSelected(ModulesButton tabButton)

```java
private void replaceSelected(final ModulesButton tabButton) {
    if (this.selectedTab != null) {
        this.selectedTab.unselect();
    }
    tabButton.select();
    this.selectedTab = tabButton;
}
```

**流程**: 旧选中按钮调 `unselect()`（`selected = false`）→ 新按钮调 `select()`（`selected = true`）→ 更新 `selectedTab` 字段

**select/unselect** 在 `ModulesButton` 里只设置 `boolean selected` 字段，配合 `RecipeBookTabButton` 模式——选中态用于 `extractContents` 里的高亮 sprite 选择。当前 `ModulesButton` 的 `extractContents` 还没做选中态渲染（调用 `super.extractContents` 走的是 hover 高亮而不是 selected 高亮）。

### 5.6 extractRenderState(...)

```java
@Override
public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
    for (ModulesButton modulesButton : modulesButtons) {
        modulesButton.extractRenderState(graphics, mouseX, mouseY, a);
    }
}
```

**职责**: 每帧遍历 4 个按钮，调每个按钮的完整渲染入口 `extractRenderState`（来自 `AbstractWidget`，内部调 `extractWidgetRenderState` → `extractContents`，同时处理悬停判断和 tooltip）。

**为什么不是调 extractContents**: `extractRenderState` 会额外设置 `isHovered` 状态（悬停高亮）和刷新 tooltip。跳过它会导致悬停失效。

### 5.7 数据方法（从 ModulesButton 搬过来）

以下方法原在 ModulesButton，抽到 panelWidget 统一管理数据访问：

**模块槽相关**（依赖 tabIndex，收 int 参数）:
- `getModuleSlot(int tabIndex)` — public，按钮渲染用
- `slotIsEmpty(int tabIndex)` — public，按钮渲染判断用
- `slotIsModule(int tabIndex)` — public，按钮点击判断用
- `putModule(int tabIndex, ItemStack carried, ItemStack slot)` — public，写模块数据

**手持物品相关**（不依赖 tabIndex）:
- `carriedItemStack()` — public
- `carriedIsEmpty()` — public
- `carriedModule()` — public

**内部辅助**（private，只有 panel 自己用）:
- `getPlayer()` — `Minecraft.getInstance().player`
- `getChest()` — 胸甲槽物品
- `getSHELF_MODULES()` — 模块列表

### 5.8 其他事件方法

- `setFocused(boolean focused)` — 空壳，不需要焦点行为
- `isFocused()` — 返回 false

---

## 六、ModulesButton 当前实现

### 6.1 字段

```java
private static final WidgetSprites SPRITES = new WidgetSprites(
    "exsbackpack-fly-mod:gui/moduleTab",
    "exsbackpack-fly-mod:gui/moduleTab_selected"
);
// WidgetSprites(enabled, focused) → enabled=moduleTab, focused=moduleTab_selected

private final int tabIndex;       // 我是第几个模块 (0-3)
private final panelWidget panel;  // 我的上级面板
private boolean selected = false; // 是否选中
```

### 6.2 构造方法

```java
public ModulesButton(int x, int y, final int tabIndex, OnPress onPress, panelWidget panel) {
    super(x, y, 24, 20, SPRITES, onPress);  // 交给父类：位置、尺寸、贴图、回调
    this.tabIndex = tabIndex;
    this.panel = panel;
}
```

### 6.3 select() / unselect()

只设置 `selected` 标志位。配合贴图切换——但当前 `extractContents` 还没根据 selected 选不同 sprite。

### 6.4 extractContents(...)

```java
@Override
public void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
    super.extractContents(graphics, mouseX, mouseY, a);  // 父类画背景 sprite
    if (!panel.slotIsEmpty(tabIndex)) {
        graphics.item(panel.getModuleSlot(tabIndex), getX() + 8, getY() + 2, 0);
    }
}
```

**两件事**: 1) 父类 ImageButton 画背景（WidgetSprites 选 sprite）；2) 槽不为空时在右侧区域画模块物品图标。

**注意**: `super.extractContents` 用 `isHoveredOrFocused()` 决定高亮 sprite。原版 `RecipeBookTabButton` 用 `this.selected` 决定。如果要选中态高亮，需要跟 `RecipeBookTabButton` 一样覆盖掉——当前还没做。

### 6.5 mouseClicked(...)

```java
@Override
public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
    if (event.x() - getX() < 8) {
        // 左区 (8px): 切 tab —— 只有槽不为空才触发
        if (!panel.slotIsEmpty(tabIndex)) {
            this.onPress.onPress(this);
            return true;
        }
    } else if (event.x() - getX() >= 8
            && (panel.carriedModule() || (panel.slotIsModule(tabIndex) && panel.carriedIsEmpty()))) {
        // 右区 (16px): 放模块
        panel.putModule(tabIndex, panel.carriedItemStack(), panel.getModuleSlot(tabIndex));
        return true;
    }
    return false;
}
```

**没有 Y 轴边界检查**: 没有完整矩形判断（Y 轴和 X 右边界），依赖 panel 层用 `isMouseOver` 预过滤。

**没有调 super.mouseClicked()**: 调了 super 会走父类标准按钮逻辑（点哪都 onPress，不分左右），破坏分区。

---

## 七、关键设计决策

### 7.1 为什么废弃 Slot/Container 路线

旧路线使用 `ShelfModulesContainer`（实现 Container）+ `BackpackModuleSlot`（继承 Slot）+ Mixin 注入 `InventoryMenu`。通过 Mixin 往 `this.slots` 里强行插槽位。

**废弃原因**: `Container` 和 `Slot` 是 MC 的服务端-客户端同步体系，存在"客户端直改被服务端覆盖"的风险。且 Mixin 注入 slots 是逆着 MC 设计，代码耦合重。

### 7.2 为什么选 Widget 路线

参考 `RecipeBookComponent` 架构——组件不创建 Slot、不走 Container 体系，纯粹画画。通过 Screen 的 `addWidget()` 加入事件链，手动调 `extractRenderState()` 控制渲染。隔离干净、不碰同步层。

### 7.3 数据层为什么从按钮抽到 panel

**抽离前**: 每个按钮各自 `Minecraft.getInstance().player` → 读 DataComponent。4 个按钮重复相同代码。

**抽离后**: panel 统一管理所有数据读写。按钮只调 `panel.xxx()` 问结果。

**好处**: 1) 面板是数据唯一入口，将来加 C2S 同步只需改面板；2) ModulePage（27 格存储区）也走同一套数据方法；3) 按钮职责纯粹——UI + 点击判断。

### 7.4 为什么不用 static 方法

panel 有实例状态（`selectedTab`、`modulesButtons`、`leftPos`、`topPos`）。static 方法无法访问实例字段。保持实例方法，按钮持有 panel 引用调用。

### 7.5 为什么 init 收 leftPos/topPos 而不是 width/height

`AbstractContainerScreen.init()` 已经算出 `leftPos = (width - imageWidth) / 2`。panel 直接用最终坐标，不重复 176、166 的硬编码。且不同容器界面（箱子、熔炉）imageWidth 可能不同，直接传坐标更通用。

### 7.6 当前数据同步策略

**现状**: 客户端直改（`getChest().set(SHELF_MODULES, ...)`）。单机能跑（同 JVM 进程对象共享），多人有被服务端同步覆盖的风险。

**后续**: UI 跑通后加 C2S 发包（`BackpackUpdatePayload` → 服务端 handler 写 DataComponent → 广播回客户端）。

---

## 八、对话历史关键节点

| 会话 | 日期 | 标题 | 关键内容 |
|------|------|------|---------|
| 51c12946 | 7/11 | 模组进度查询 | 首次项目探索，记忆文件不存在 |
| a8a570ff | 7/11 | 完成 BackpackModuleSlot | 旧 Slot/Container 路线：`ShelfModulesContainer` + `BackpackModuleSlot` + `BackpackSlotUtil`（全部已删） |
| 67486160 | 7/12 | 要求教授写代码 | 第一次说"不要帮我写，我要你教我写" |
| 356ff721 | 7/12 | super 参数讨论 | `ShelfModuleContainer` 完成→`BackpackModuleSlot` 补 y 参数→用户指出我漏了 y→编译通过 |
| 84c1e73e | 7/13 | 只教学不代写 | `ModuleContainer.rebind()` + 客户端 Mixin 方案讨论→重申"只教我，不代写" |
| b70b7920 | 8/2-当前 | 继续编写模组 | Widget 架构：`ModulesButton`(完成)→数据层抽到 panel→`panelWidget.init/initVisuals/extractRenderState`→正在写 `mouseClicked` |

### 用户风格约束（从对话中形成的规则）

- **不代写代码** — 只引导、不直接给出答案
- **一次一步** — 不跳步骤，不并发讨论多个话题
- **先讲清楚"为什么"** — 再让动手写
- **不迎合** — 保持客观，用户错了直接指出来

---

## 九、待做清单

### 当前步骤——panelWidget

- [ ] 写 `panelWidget.mouseClicked(MouseButtonEvent, boolean)` — 遍历按钮 → isMouseOver 判断 → 转发
- [ ] 其他事件方法：`mouseDragged`, `keyPressed`, `keyReleased`, `charTyped`

### 要让按钮显示——需要 Mixin 注入

- [ ] 写 `AbstractContainerScreenMixin`（client 端）：
  - `@Inject init()` 尾部 → `new panelWidget()` → `panel.init(this.leftPos, this.topPos)` → `this.addWidget(panel)`
  - `@Inject extractRenderState()` 尾部 → `panel.extractRenderState(graphics, mouseX, mouseY, a)`
  - `@Inject mouseClicked()` HEAD → `if (panel.mouseClicked(...)) return;`
- [ ] 在 `exsbackpack-fly-mod.client.mixins.json` 注册 Mixin

### ModulePage（27 格存储区）

- [ ] 实现 `ModulePage` — 27 格 widget，读写 `MODULE_INVENTORY`
- [ ] `panelWidget` 创建 `ModulePage` 实例
- [ ] tab 切换时刷新 `ModulePage` 显示内容

### 后续功能

- [ ] `BackpackUpdatePayload` — C2S 网络包
- [ ] 服务端 handler — 接收包、写 DataComponent、广播同步
- [ ] 选中态高亮 — `extractContents` 根据 `selected` 选不同 sprite
- [ ] JEI/REI 排除区域
- [ ] "全部放入""整理排序"按钮

---

## 十、参考源码路径

```
MC common JAR: .gradle/loom-cache/minecraftMaven/net/minecraft/
  minecraft-common-52430b475d/26.1.2/minecraft-common-52430b475d-26.1.2-sources.jar

MC client JAR: .gradle/loom-cache/minecraftMaven/net/minecraft/
  minecraft-clientOnly-52430b475d/26.1.2/minecraft-clientOnly-52430b475d-26.1.2-sources.jar

本地提取的参考源码: D:\workspace\backpack\mc_sources\
```

### 已读的关键 MC 类

**GUI 层**: `Screen`, `AbstractContainerScreen`, `AbstractRecipeBookScreen`, `InventoryScreen`
**Widget 层**: `AbstractWidget`, `AbstractButton`, `Button`, `ImageButton`, `WidgetSprites`, `WidgetTooltipHolder`
**事件层**: `GuiEventListener`, `ContainerEventHandler`, `AbstractContainerEventHandler`, `Renderable`, `TabOrderedElement`
**配方书（完整参考架构）**: `RecipeBookComponent`, `RecipeBookTabButton`, `RecipeBookPage`, `RecipeButton`, `RecipeCollection`, `OverlayRecipeComponent`, `GhostSlots`, `CraftingRecipeBookComponent`, `RecipeUpdateListener`, `SlotSelectTime`, `SearchRecipeBookCategory`, `ClientRecipeBook`
**容器层**: `Container`, `SimpleContainer`, `AbstractContainerMenu`, `InventoryMenu`, `Slot`

---
