---
name: backpack-architecture
description: 埃克希的背包模组 — 源码结构、数据架构、UI/Menu 架构、Mixin 设计
metadata: 
  node_type: memory
  type: project
  originSessionId: b75b81ee-b131-4333-b1e2-cb3dd0d21714
---

> ⚠️ **现行状态（2026-11-01 笔记，2026-11-02 对过源码）**。路径 `D:/workspace/projects/backpack`，modid `exxxeebackpack`。长文：Obsidian `03-工程/背包窗口进度-2026-11-01`。skill：`backpack-dev`。
>
> 架子已接上：`WindowMenuType` + `WindowBuiltInRegistries.MENU`（HashMap，不进原版 MENU）；`windowId` 构造时 final，玩家 `windowCounter % 100 + 1`；穿脱在 `LivingEntityMixin`（只服务端）建/清，`ServerPlayerMixin` tick 发包；客户端 `MenuWindows.create` 不 `setScreen`；绘制在 `AbstractContainerScreenMixin.extractContents` TAIL。有物品的槽能画。
>
> 还没做：空槽无像素；槽 `x=16` 画出宽 24 的窗口；点击钩子源码里没有（笔记写空注入，对不上）；内容包不带 `windowId`；关包不清屏幕自己的 `shelfMenu`；模块未登记。`ShelfWindow.tick` 碰未创建的 `moduleTabs`，所以没接 tick。
>
> 下文 9 月结构与「mixin 退役 / openMenu RETURN 建菜单」冲突时，以本段为准。
>
> ⚠️ **2026-09-11：UI/Menu 架构已重定向**（见下"UI / Menu 架构"）。
> 旧渲染 `guirender/`（PanelWidget / ModulesButton / ModulePage / WidgetSlot）与 `I_slot/` 已作废归档，将照新架构推倒重建。
> **2026-09-12 修正**：windows 走**容器线**（`extends AbstractContainerEventHandler implements Renderable`），不是配方书组件那条；件用原版两张脸（`GuiEventListener` + `Renderable`）；自建的 `BackpackEventHandler` / `AbstractBackpackEventHandler` 省掉。机制细节 → `coding-workflow/references/vanilla-gui-event-dispatch.md`。

## 源码结构（42 个 Java 文件，2026-09-11 实况）

```
src/main/java/com/exxxee/backpack/
├── ExxxeeBackpack.java                     # 模组入口（common）
├── Datacomponent/
│   ├── BackpackDataComponents.java         # 注册 DataComponentType
│   └── ModuleInventoryData.java            # record(ItemContainerContents)
├── item/                                   # BackpackItems · BackpackItem · ModCreativeModeTabs
├── container/
│   ├── ShelfContainer.java                 # 4 格 Container，活视图读写背架物品的 SHELF_MODULES
│   └── ModuleContainer.java                # 27 格 Container，活视图读写存储单元的 MODULE_INVENTORY
├── Inventory/
│   ├── menu/
│   │   ├── AbstractBackpackMenu.java       # 我们的 menu 基类：slots / clicked / doClick / quickMoveStack / carried
│   │   ├── ShelfMenu.java                  # 背架 menu（ShelfContainer + BackpackSlot）
│   │   └── ModuleMenu.java                 # 存储单元 menu（ModuleContainer + BackpackSlot）
│   └── slot/BackpackSlot.java              # Slot 子类，isActive() = hasShelf
├── api/
│   ├── IBackpackHost.java                  # 宿主接口（持有线换代后要分家：客户端持 windows / 服务端持 menu）
│   ├── IExtendedInventory.java
│   ├── BackpackEvents.java                 # 内部事件位（clientChestEquip）
│   └── helper/data/BackpackDataHelper.java # 数据助手（读写背架+模块数据；退为 menu 背后的接线）
├── Network/
│   ├── ServerNetWorking.java               # 注册 + 收包薄转发
│   ├── paylo/  SwitchModulePayload · ModuleIventoryPayload · ModuleDragPayload
│   └── payloadHandler/  ModuleInventoryOperation · DragOperation
└── mixin/  ServerPlayerMixin（openMenu RETURN 建 menu）· PlayerMixin · LivingEntityMixin
             InventoryMixin（背包溢出）· AbstractContainerMenuAccessor · SlotAccessor

src/client/java/com/exxxee/backpack/client/
├── ExxxeeBackpackClient.java
├── gui/windows/  AbstractBackpackWindows.java（我们这半 pair）· Windows.java（旧壳，归档）
├── gui/components/event/  BackpackEventHandler · AbstractBackpackEventHandler
│                          ← 2026-09-12 定：**两个都省掉**（原版这条线上没有对应物，见「UI 架构」9）
├── mixin/AbstractContainerScreenMixin.java  # 当前 UI 创建点 + 房东→windows 的传话钩子
├── guirender/  PanelWidget · ModulesButton · ModulePage · WidgetSlot   ← 旧渲染，已归档、待推倒重建
└── I_slot/  ISlotWidget · BaseSlot · SlotFactory                      ← 旧件，归档
```

## 数据架构

两个 DataComponent（都 `persistent` + `networkSynchronized`，随物品同步、不用包）：
1. **SHELF_MODULES** — `DataComponentType<List<ItemStack>>`，挂背架（胸甲槽），4 个模块物品；初始 `nCopies(4, EMPTY)`
2. **MODULE_INVENTORY** — `DataComponentType<ModuleInventoryData>`（包 `ItemContainerContents`），挂存储单元，27 格

**座儿（Container）两个数据面（2026-09-27 改）**：服务端 = 活视图（坐真 Container，现读组件）；客户端 = **镜子**（空壳容器，包喂）。原"客户端不造镜子"作废（组件整物替换带宽放大，镜子 diff 推一格）。

- **攥"人"，不攥"那只 Stack"**：Stack 实例会被同步**整个替换** ⇒ 攥着就是旧账。改成持 `player` + **每次现查**：读走 `BackpackDataHelper.getModules(player)` / `getModuleDataInList(player, i)`（守卫都在里面），写走 `updateBackpack(player, list)` / `update(player, i, slot, stack)`（副本替换 + 发包，同步白拿）。
- ✅ `ShelfContainer` **已改完**（2026-09-11，`compileJava` 过）；`ModuleContainer` 待照同法改。
- **carried 只有一份**：`AbstractBackpackMenu.getCarried/setCarried` 是**转发到 `player.containerMenu`**（会话那份）；原版画光标读的也正是同一份（`AbstractContainerScreen:132` → `this.menu.getCarried()`）⇒ 光标 / shelf menu / module menu 天然共用，不用另设共享对象。⚠️ 但 `quickcraftStatus / quickcraftSlots` 是 **menu 级**的 ⇒ 关 menu 时要 `resetQuickCraft()` 复位（实例复用场景），不是"拒绝关"（2026-09-24 修正：原写"删 menu 前要判拖拽中"作废）。

## UI / Menu 架构（2026-09-11 重定向）

1. **包驱动（2026-09-27 改，原"零个包"作废）**：照原版形状自建四包一族——开/关包（穿脱触发，建/拆对）、全量包（`initMenu`→`initializeContents`）、增量包（`broadcastChanges` diff）、操作包（点击上报）。menu 实例不跨端：两端各自 new，包只当信号与数据。
2. **创建跟原版同等级**：服务端在 `openMenu` RETURN 建（`ServerPlayerMixin`，已是出生级）；客户端在**收到开包**时建对（windows + 镜子 menu 喂入）。居所 = 我们自己那套 `MenuScreens`，即 **MenuWindows**（所有"创建"的归口），调用点 = 开包处理器（client 源集）。原"打开任意 UI 判定 + 房东构造钩子"作废。
3. **成对交付**：menu + windows（对位原版 `MenuScreens.fromPacket` 三步：造对 → 接上 → 上桌）。
4. **持有链（2026-09-27 改）**：房东 screen → `AbstractBackpackWindows`（持 menu，构造喂入）→ 件（从 windows 拿）→ 数据（服务端不到 windows 这节，`Player` 直接持 menu）。现状散着三份引用（`AbstractContainerScreenMixin.backpackMenu` / `PanelWidget.shelfMenu` / `PlayerMixin.backpackMenu`）待清理。
5. **windows 走容器线**（2026-09-12 改）：`extends AbstractContainerEventHandler implements Renderable`（= 原版 `Screen` 的形状）——白拿 `mouseClicked` 那套"`getChildAt` 挑命中的件再转发"（**硬前提：件必须真实现 `isMouseOver`**，default 恒 false 就永远挑不中）；自己只写 `children()`（返回件的列表）+ `extractRenderState` + `tick()`。**不能 `extends Screen`**（`mc.screen` 单个引用：`setScreen` 先 `removed()` 再换、驱动/输入只认它 ⇒ 谁 extends 谁把房东顶掉）；**也不是配方书组件那条**（`RecipeBookComponent` 子件写死、手写点名转发；我们件数可变、要通用分发）。由房东的混入钩子驱动（init / 渲染 / 输入 / tick 全由宿主传话）。**定稿形状（2026-09-24）**：双层入口 `public final init(...)`（判 `initialized`：首跑 `init()` 建件 / 重跑只挪位置）+ `protected init()` 钩子；字段只留 `children` + `renderables`（**无 narratables**）+ 面板矩形；加件口 `addRenderableWidget(<T extends GuiEventListener & Renderable>)`；`removeWidget`/`clearWidgets` 去掉叙述那半、摘焦点用 `setFocused(null)`；`repositionElements()` **不许**碰 `clearWidgets()`/`init()`/`rebuildWidgets()`；待补混入钩子 `mouseDragged` / `mouseScrolled` / `removed`。
6. **数据面：menu = 数据的家，渲染从 menu 读**（不再直接问 helper；helper 退到 menu 背后当接线）。
   原版对照：服务端 menu 坐真容器（活视图），客户端 menu 坐空壳（`SimpleContainer`）靠包喂（镜子）——我们照原版两个数据面：服务端坐真容器（活视图），客户端坐空壳容器（镜子）。原"两边都走活"作废。
7. **写 = 客户端预测**：客户端本地也跑一遍 `clicked`（照原版 `MultiPlayerGameMode.handleContainerInput`：快照 → 本地 `clicked` → diff 报哈希 + stateId），服务端跑同一遍定音；分歧靠**增量包**归位（原"组件同步归位"作废）。
8. **渲染推倒重建**：照原版那棵树（根 = windows → 件挂根下），**带着账重开**（四笔账：一个类一锅端 / 父伸手进孙 / 件在 tick 里现造 / 三条数据路）。
9. **件（UI 件）= 一摊视图**：原版两张脸 `GuiEventListener` + `Renderable`（`setFocused` / `isFocused` 是 `GuiEventListener` 里仅有的两个抽象方法，其余全 default；`isMouseOver` 要实现——`getChildAt` 挑人靠它），**从 windows 拿 menu**（2026-09-27 改）、知道自己的位置（父级给的）。加一摊视图 = 加一个件，别处零改动。⇒ 自建的 `BackpackEventHandler` / `AbstractBackpackEventHandler` **省掉**：原版这条线上没有对应物（`ContainerEventHandler` + `AbstractContainerEventHandler` 就是"容器 + 事件"那两层，直接继承；原版组件和件都直接 `implements` 两张脸）。
10. **windows 持"件的列表"，不列表 menu**：件那层用列表（原版 `Screen.renderables / children` 就是这个形），menu 那层按角色挂在件上（不写 `Map<角色, Menu>`，也不写成一排 menu 再猜谁是谁）。
11. **menu 的生死（2026-09-27 分两级）**：`ShelfMenu` 跟穿脱（开包建、关包拆）；`ModuleMenu` 跟 page 件（件生建、件关拆，同一时刻最多一个 `moduleMenu`）。这就是"模块视图开关 = 建/删"的落法。⚠️ 收尾 = **直接关**，不设"拖拽中拒绝关"的闸：复位本地状态机（`resetQuickCraft()`）+ 丢实例。理由：carried 转发到 `player.containerMenu`（会话那份）⇒ 关/重建都不丢它，丢的只是那一次拖拽手势（本就该作废）；原版同样直接关——`ServerPlayer.tick` 每 tick 查 `stillValid` → `closeContainer()` → `menu.removed(player)`（`ServerPlayer.java:602-605 / 1402-1412`），箱体被破坏时正在用的界面直接关、不等。**整体关件的执行者 = windows**（遍历 `children`，`List.copyOf` 拷贝防遍历中改列表），收尾内容写在件自己的关闭口上。
12. **"槽在、但不画/不能点"不用自己写**：原版内置——`AbstractContainerScreen.extractSlots` 里 `if (slot.isActive()) { extractSlot(...) }`，悬停那条也判 ⇒ 开关只要让对应槽的 `isActive()` 返 false。
13. **两个 menu 的槽内容不重叠**（背架槽只收 MODULE；模块格 `canPlaceItem` 定成"不收模块"）⇒ 没有"跨 menu 搬东西"的需求，`quickMoveStack` 各管自己那摊；跨到原版背包/容器走宿主那个原版 menu。
14. **事件入口两条路线二选一，不能并用**（并用 = 同一个件被处理两次）：A. `addWidget` 进房东 children（原版配方书那样，白拿分发但要吃房东拦截）；**B. 混入钩子当入口**（`@Inject(HEAD) + cancellable` → 转发给根）——抢在房东前面 ⇒ 躲开拦截，根那边照旧用 `ContainerEventHandler` 的 default 做"根 → 件"那一级分发。⚠️ 房东四处拦截（`AbstractContainerScreen`）：`mouseDragged`(:411) 只有 `slot == null && carried 空` 才 super（**手上拿东西拖时收不到**）；`mouseReleased`(:447) 先处理槽（`slotId = -999` ⇒ **把 carried 丢地上**）才 super；`mouseScrolled`(:175) **不调 super**（滚轮到不了 widgets）；`mouseClicked`(:315) 反过来是 widgets 优先。⇒ 走 B 要按需补钩子：**`mouseDragged`（收拖拽）、`mouseScrolled` 现在都还没有**。
15. **抄原版前必问三件（2026-09-24，举证在裁剪侧）**：① 谁调它（调用者在原版是不是 Screen/引擎专属）② 依赖什么前提（协议包 / `mc.screen` / 叙述 / 引擎生命周期）③ 照抄后果能不能承受。三问都过 ⇒ 照原版；任一条不过 ⇒ 抄形状、改内容、写得出依据。已判不抄的四处：`extends Screen`（`mc.screen` 单引用）、`narratables`+`NarratableEntry` 约束（叙述出口在 Screen）、`init(int,int)` 的屏幕尺寸语义、`repositionElements` 默认整体重建（砸件 ⇒ 连带 menu）。
16. **服务端 menu 生命期 = 穿脱，不是"界面会话"**：零个包、无 containerId ⇒ 服务端收不到"界面关了"（原版靠 `ServerboundContainerClosePacket` → `handleContainerClose`；按 E 开背包是客户端本地 `Minecraft:2066`）；建/删只有 `openMenu` RETURN 与 `onEquipItem` 两个感知点。menu 需要的边界与"槽能不能点"重合（`BackpackSlot.isActive()` = `hasShelf`）⇒ 跟穿脱正好够。**客户端那份也跟穿脱**（2026-09-27 改：开/关包驱动，两端对称）。✅ 实例复用缺陷已根治：穿一次建一次、脱一次拆一次。⚠️ 补检点：重连/出生时已穿着 `onEquipItem` 不一定触发。
17. **拆除只剩一条（2026-09-27 改）**：脱下背架 = 服务端收尾 + **关包** → 客户端拆对（windows 收尾 + 镜像 menu `resetQuickCraft` + 丢实例），两端对称。关屏/换屏只**下桌**（房东 `removed` → windows.removed 收输入状态），**不拆实例**，下次开 UI 再上桌。原"两条拆除路径"作废。
18. **槽（格子）= 数据对象，不是件（2026-09-25 核证）**：原版每格一个 `Slot` 对象（`ChestMenu:64` 循环 `new Slot(container, i, left + x*18, top + y*18)`），但**不进件/事件树**——渲染、命中（`AbstractContainerScreen.isHovering(slot):543-544`，鼠标减 `leftPos/topPos` 再比 `slot.x/y` :547-554）、点击（`slotClicked:565`）**全归屏幕**（`extractSlot:228`）。坐标 = **框内相对坐标**（`Slot.x/y` final，建槽时定），屏幕渲染时 `pose().pushMatrix(); translate(leftPos, topPos);`（:116-128）⇒ 窗口/缩放变化时**槽坐标一个不动**，只更新框的位置 ⇒ 原版没有"逐个喂位置"这回事（我们的 `repositionElements` 不需要遍历喂件；对应物是整框平移）。对照：`AbstractButton extends AbstractWidget`（`AbstractButton:16`）点击走 `onClick→onPress`（:57-58）⇒ **按钮管自己、格子归屏幕**；`WidgetSlot`（每槽一个渲染+交互对象）是自创形状、原版无此物。
19. **menu 挂点 + page 双前提（2026-09-25，未决）**：原版**屏幕持 menu**（`AbstractContainerScreen.menu` 单一字段 / `MenuAccess`）——"件持 menu"是自创（历史理由=分层生命周期对齐）。原版先例：`Player` 同时挂 `inventoryMenu`（常驻）+ `containerMenu`（动态，关后归位）⇒ "一主多 menu"不违原版。我们两层：`ShelfMenu:14`（竖排槽）/ `ModuleMenu:15`（网格槽）正是两块。**page 的存在前提 = shelf ∧ module（双前提，不是树）；建/拆 page 的决策者必须同时看得到两个条件 ⇒ 交汇点天然在 windows**。未决三选一：menu 挂件 / 挂 windows / 挂实体；倾向 windows（照原版），代价=改"件持 menu"。
20. **件基类不用自建（2026-09-25 核证）**：直接用原版 `AbstractWidget`。白拿：`x/y/width/height` + `getX/setX/...`（:251-299）、`isMouseOver`（:158）、`getRectangle`（:289）、`focused` + `isFocused/setFocused`（:200/218）、渲染入口 `extractRenderState`（**final**，:56-60，管 hover/tooltip/光标，回调抽象 `extractWidgetRenderState`:86）。要写的只有三件：构造传 `Component`（:42）、实现 `extractWidgetRenderState`、实现 `updateWidgetNarration`（空实现即可，:237）。⇒ `AbstractBackpackWidget` 不写；具体件直接 `extends AbstractWidget`。

## Mixin / 关键要点

- `@Invoker` 必须写在方法声明的原始类上，不能跨多层继承查找（`AbstractContainerMenuAccessor`）
- 渲染注入点：`AbstractRecipeBookScreen.extractRenderState` 调的是 `super.extractContents()` → 注入 `extractContents`
- 组件同步必须 `networkSynchronized`；`ItemStack.CODEC` 不能编 EMPTY → 用 `OPTIONAL_CODEC`
- 服务端原地改组件不触发同步（`matches` 测不到）→ 必须**副本替换** + 发包
- 鼠标事件成对拦截（mouseClicked + mouseReleased）
- 事件分发/两条线的机制细节 → `coding-workflow/references/vanilla-gui-event-dispatch.md`
- **钩子挂载走 Fabric ScreenEvent（2026-09-27 核证）**：上桌=`AFTER_INIT`、渲染=`afterExtract`、输入=`ScreenMouseEvents.beforeMouse*`、下桌=`remove(screen)`、tick=`afterTick`；房东拦截坑被 Fabric 自家 mixin 抹平；我们的 `AbstractContainerScreenMixin` 退役。NeoForge 对照（21.1.249）：`ScreenEvent.Init/Render/Closing/Mouse*.Pre-Post`，**无 tick 事件**（`ClientTickEvent` 兜）

**Why:** 后续开发时快速理解代码结构和数据流。

**How to apply:** 改代码前先看这里。概况见 [[backpack-project-overview]]，进度见 [[backpack-progress]]，完整历史见 [[backpack-full-reference]]。
