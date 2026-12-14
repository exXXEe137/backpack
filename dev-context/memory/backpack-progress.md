---
name: backpack-progress
description: 埃克希的背包模组 — 当前进度和待做清单
metadata: 
  node_type: memory
  type: project
  originSessionId: b75b81ee-b131-4333-b1e2-cb3dd0d21714
---

> **现行进度（2026-11-01，2026-11-02 对过源码）**：架子创建链已接上。有物品的槽能画。还没做空槽像素、槽坐标、点击、内容包 `windowId`、关包清屏幕 `shelfMenu`、模块。顺序不能倒，模块最后。细节见 Obsidian `03-工程/背包窗口进度-2026-11-01` 和 `backpack-dev` 「现行状态」。下面 9 月清单已过时。
>
> 更新于 **2026-09-11**（UI/Menu 架构重定向在这天定下）；**2026-09-12 修正** windows 口径（见下）。
> 2026-08-22 那节的"当前架构"已作废——旧渲染 `guirender/` 归档待推倒重建；香草接入 ①②③ 暂挂。

## 架构

见 [[backpack-architecture]] 的"UI / Menu 架构（2026-09-11 重定向）"。一句话版：**menu = 数据的家**（渲染从它读，座儿 `ShelfContainer`/`ModuleContainer` 是活视图）；**windows 走容器线**（`extends AbstractContainerEventHandler implements Renderable` = 原版 `Screen` 的形状：`children()` 持"件的列表" + 自己 `tick()`，由房东 screen 的混入钩子驱动；**不是**配方书组件那条，自建的 `BackpackEventHandler`/`AbstractBackpackEventHandler` 省掉）；**创建包驱动**（2026-09-27：开/关包建/拆对，居所 = MenuWindows、调用点 = 开包处理器；原"零个包"作废）；**写 = 客户端预测**（本地也跑一遍 `clicked`，服务端定音）。机制细节 → `coding-workflow/references/vanilla-gui-event-dispatch.md`

### 旧渲染（2026-08-22，已作废，留档备查）

```
AbstractContainerScreenMixin（注入 AbstractContainerScreen）
  └─ PanelWidget（容器，实现 Renderable+GuiEventListener）
       ├─ ModulesButton × 4（tab，继承 ImageButton，各自持有 ModulePage 字段）
       ├─ ModulePage（27 格，实现 Renderable+GuiEventListener）
       │    └─ WidgetSlot × 27（格子，继承 AbstractWidget，持 ItemStack slotInfo）
       └─ 网络：SwitchModulePayload（切模块）+ ModuleIventoryPayload（格子操作）
```

- **包**：`src/client/.../client/guirender/`。旧的 `gui/screens/backpack/` 已废弃。
- **核心解耦**：`ModulesButton` 持有自己的 `ModulePage`；`WidgetSlot` 只持 `ItemStack slotInfo` + tabIndex/slotIndex，发包责任上移到 page（遍历时知道索引）。
- **Mixin**：`AbstractContainerScreenMixin` 注入 `init`(建 panel) / `containerTick`(调 tick) / `extractContents`(渲染) / `mouseClicked`+`mouseReleased`(事件拦截)。

## 已完成 ✅

### 数据层
- `SHELF_MODULES`：`DataComponentType<List<ItemStack>>`，挂背架（胸甲槽），4 个模块物品。`persistent(Codec.list(ItemStack.OPTIONAL_CODEC))` + `networkSynchronized(ItemStack.OPTIONAL_LIST_STREAM_CODEC)`。初始值 `new ArrayList<>(Collections.nCopies(4, ItemStack.EMPTY))`
- `MODULE_INVENTORY`：`DataComponentType<ModuleInventoryData>`，挂存储单元，27 格。`persistent` + `networkSynchronized`
- `ModuleInventoryData`：record(ItemContainerContents items)

### 容器（座儿）改锚（2026-09-11）✅
- `ShelfContainer`：**攥 `player`，不攥 Stack**；每次现查 `BackpackDataHelper.getModules(player)`（null / 越界守卫齐）；写回走 `updateBackpack(player, list)`（副本替换 + 发包）；`compileJava` 过 ✅
- `ModuleContainer` / `ModuleMenu`：待照同法改（锚 = `player` + `moduleIndex`；读 `getModuleDataInList(player, i)`，写 `update(player, i, slot, stack)`；`canPlaceItem` 定成"不收模块"）

### 网络层（✅ 跑通）
- `SwitchModulePayload(int tabIndex)` —— 切模块 C2S
- `ModuleIventoryPayload(int tabIndex, int slotIndex, int button, int shift)` —— 格子操作 C2S
- `ServerNetWorking.init()` —— 注册 + registerGlobalReceiver，handler 薄转发
- `ModuleInventoryOperation.operation(player, tabIndex, slotIndex, button, shift)` —— 27 格操作：左键整叠/右键半叠/shift 转移，**副本替换触发同步**
- 同步：服务端写完 `chest.set(SHELF_MODULES, newModules)` + `player.connection.send(createInventoryUpdatePacket(...))` 发回客户端
- 单机物品交换/存取实测正常

### 客户端 Widget
- `PanelWidget`：tick 管理 tab 建/删 + 选中状态；extractRenderState 遍历按钮；mouseClicked/mouseReleased 转发按钮和 page
- `ModulesButton`：选中态高亮 + 模块图标；左区切 tab / 右区发包；`pageVisuals()` 选中时建 page；`getModuleInfo()` 从 MODULE_INVENTORY 拷 27 格
- `ModulePage`：构造收 pageInfo+tabIndex，slotVisuals 建 27 格，extractRenderState/mouseClicked/mouseReleased 遍历格子
- `WidgetSlot`：extractWidgetRenderState 画底图+物品+数量+悬停高亮；mouseClicked 发 ModuleIventoryPayload

## 踩过的坑（技术要点，别重犯）

1. **Mixin 注入点**：`AbstractRecipeBookScreen.extractRenderState` 调 `super.extractContents()` 不是 `extractRenderState`——渲染注入挂 `extractContents`
2. **贴图路径**：GUI sprite 在 `textures/gui/sprites/` 子目录，Identifier 只写 `moduletab`（MC 自动补前缀）
3. **`ItemStack.CODEC` 不能编码 EMPTY**（数量 0 校验失败）→ 用 `OPTIONAL_CODEC`；列表同步用 `OPTIONAL_LIST_STREAM_CODEC`
4. **组件同步必须 networkSynchronized**：SHELF_MODULES 没加时客户端拿不到模块列表 → 格子不渲染（加了才修好）
5. **服务端原地改不触发菜单同步**：`moduleStack.set(...)` 原地改，`ItemStack.matches` 用 identity equals 检测不到 → 必须副本替换（`moduleStack.copy()` + `modules.set` + `chest.set` 新列表）
6. **鼠标事件成对拦截**：mouseClicked + mouseReleased 都要拦，否则取出模块后 carried 非空被原版当界外点击丢地上
7. **渲染帧 vs tick 帧不同步**：`extractRenderState` 里判 `page != null`（对象），不能判 `selectedTab != null`（状态先变、tick 未建 page → NPE）
8. **选中状态分裂**：tick 里遍历所有按钮 `if(button.slotIsEmpty()) unselect` 会误伤——只检查 `selectedTab != null && selectedTab.slotIsEmpty()`
9. **发包线程**：接收器跑网络线程，改世界数据要 `context.server().execute(...)` 调度主线程
10. **高亮贴图**：24×24 的 highlight 画 18×18 槽用 `getX()-3, getY()-3, 24, 24`
11. **Inventory.add(ItemStack) 返回 boolean**（不是剩余物品），内部原地 shrink，放不下的留在原 stack

## 当前任务：背架物品接入香草系统（①配方检测 ②背包溢出 ③自动取料）

### ② 背包满溢出到 module（正在写，最深入）

**设计结论**（已推导完，勿重新推）：

- **接入点**：Mixin `Inventory.add(int, ItemStack)` 的 `@At("RETURN")`（**不是 TAIL**）。因为 add 有 6 个 return，损坏物品 `isDamaged` 分支提前 return，TAIL 只拦最后一个 → 工具/剑/盔甲溢出不了。
- **守卫**：`if (itemStack.isEmpty()) return;`（RETURN 注入 6 次，4 个出口 itemStack 是空的）
- **拿玩家**：`Inventory.player` 是 `public final Player`，直接 `this.player` 用，**不用 @Shadow**。但要 `if (!(this.player instanceof ServerPlayer serverPlayer)) return;`（只服务端执行 + 收窄类型到 ServerPlayer 才能 connection.send）
- **胸甲是背架验证**：`chest.is(BackpackItems.BACKPACK_SHELF)` 或 `chest.get(SHELF_MODULES) != null`（防 NPE + 防作弊；服务端不信任客户端）
- **返回值**：塞完 `itemStack.isEmpty()` → `cir.setReturnValue(true)`。**必须写在 add 方法里**（cir 是 add 参数，overflowToModule 拿不到）
- **两遍遍历**：① 找同类可堆叠合并（`hasRemainingSpaceForItem` 三条件：`isSameItemSameComponents` + `isStackable` + `count < maxStackSize`）② 找空格（`isEmpty`）
- **重入坑**：塞 module 不能调 `add`/`addResource`（在 add 的 RETURN 里再调 add = 递归 + add 塞的是主背包不是 module）
- **写回**：照搬 `ModuleInventoryOperation` 的副本替换 + `createInventoryUpdatePacket` 同步
- **线程**：add 在服务端**主线程**，**不需要** `server.execute`（坑 9 是网络线程，这里不是）
- **⚠️ 服务端溢出 = 直接改 DataComponent，不是发包**：`ClientPlayNetworking` 是**客户端** API，src/main 编译不过。发包是"客户端发起操作"的动作；溢出已在服务端 `add` 里，直接改 module 数据 → 发 S2C `createInventoryUpdatePacket` 即可，无 C2S。照搬 `ModuleInventoryOperation` 的"直接改"套路。

**代码进展**：
- `InventoryMixin`（src/main/.../mixin/）：@Inject `add(ILnet/minecraft/world/item/ItemStack;)Z` + RETURN + 守卫 + `overflowToModule(itemStack)` 空方法
- `getFreeModule()`（找空格，返回 `int[2]` = [moduleIndex, slotIndex]，找不到 -1）✅ 完成。注意：格子数 `withSize(27)` 不是 `getMaxStackSize()`（后者=1）；引用比较 `!=`/`==` EMPTY 要换 `.isEmpty()`；module 槽内物品要判 `data == null`（防槽里塞非存储单元/作弊）
- ⚠️ 用户尝试过一版 `overflowToModule` 用 `ClientPlayNetworking.send(ModuleIventoryPayload)` → **方向错，作废**（客户端 API + 服务端不该发包 + `getFreeModule()` 被调 3 次 + 参数 `1,0` 是右键放一非溢出）
- **待写**：`getMergeableModule(ItemStack stack)`（找同类，同骨架改判断条件为三条件）→ `overflowToModule` 主流程（两遍遍历 + 塞 + 副本替换写回 + 同步）→ `add` 里 `itemStack.isEmpty()` → `cir.setReturnValue(true)`

### ① 可合成检测 + ③ 自动取料（查证完，未写）

比旧记忆更精确的查证（已从源码 JAR 实读）：

- `Inventory.fillStackedContents` 只遍历 `this.items`（主背包 36 格），**不含 equipment（胸甲槽 38）** → 背架不被检测到，所以要 Mixin TAIL 追加。
- ① 接入：Mixin `fillStackedContents` TAIL，遍历背架 SHELF_MODULES → 每模块 MODULE_INVENTORY → 非空格 `contents.accountSimpleStack(itemStack)`。
- `StackedItemContents.accountSimpleStack` → `accountStack`（内部有 `isUsableForCrafting` 过滤）。
- `ServerPlaceRecipe` 完整链：`placeRecipe` 入口 `inventory.fillStackedContents(availableItems)` → `tryPlaceRecipe` 的 `availableItems.canCraft(...)` 是**闸门** → `placeRecipe` → `moveItemToGrid`（`findSlotMatchingCraftingIngredient` + `removeItem`）。
- **③ 硬依赖 ①**：`canCraft` 闸门不过（module 物品没喂进 availableItems），`moveItemToGrid` 根本不会被调 → ① 不先做，③ 是死代码。
- **③ 核心矛盾**：`findSlotMatchingCraftingIngredient` 返回 `int`（Inventory 槽位编号 0-40），module 格子无此编号 → 不能 Mixin 扫描层（扫到也返回不了）。要挂 `moveItemToGrid` 层：原方法返回 -1 时接手，从 module 取料。

**外部参考**：Fabric API 无现成钩子；真实背包 mod 都不把背包内容接入香草配方书，唯一途径 Mixin。

## 待做清单

### 当前主线：UI / Menu 架构（2026-09-11 重定向，见 [[backpack-architecture]]）
- [x] 座儿改锚：`ShelfContainer` ✅（攥 `player` + helper 现查 + 写回 `updateBackpack`）；`ModuleContainer` 待照同法改
- [ ] **第一个里程碑：让 shelf UI 先渲染出来**——① `AbstractBackpackWindows` 立起来：`extends AbstractContainerEventHandler implements Renderable` + `children()`（返回件的列表；**现在文件里那个 `backpackMenus` 字段要换成件的列表**）/`extractRenderState`/`tick()`；② 第一件 `ShelfBarPiece`（持 `ShelfMenu` + x/y + 两张脸，要真实现 `isMouseOver` —— `getChildAt` 挑人靠它）；③ 房东改持 windows、钩子改转发（入口 = `HEAD + cancellable`；`mouseDragged`（收拖拽）/`mouseScrolled` 钩子**待补**）。现状：旧 panel 引用已从 `AbstractContainerScreenMixin` 清空、五个钩子留成空方法体
- [ ] 模块那摊：`ModuleMenu` / `ModuleContainer` 改锚 → "模块格"件（开关 = 建/删 `moduleMenu`；删前判 `quickcraftStatus`）
- [ ] 点击走我们的 `menu.clicked`（客户端预测 + 服务端定音），`ModuleIventoryPayload` 之类改成"把点击交给 menu"
- [ ] 清理散引用（三份 `*backpackMenu` / `shelfMenu`）+ 归档 `Windows`；`IBackpackHost` 分家（客户端持 windows / 服务端持 menu）

### 另一条线：背架接入香草系统（①配方检测 ②背包溢出 ③自动取料）—— 挂起
- [ ] ② `getMergeableModule(ItemStack)`（找同类可堆叠合并）
- [ ] ② `overflowToModule` 主流程（两遍遍历 + 塞 + 副本替换写回 + 同步）
- [ ] ② add 里返回值逻辑（塞完 isEmpty → `setReturnValue(true)`）
- [ ] ② 注册 InventoryMixin 到服务端 mixins.json
- [ ] ① `fillStackedContents` Mixin
- [ ] ③ `moveItemToGrid` Mixin（-1 时从 module 取料）

### 通用
- [ ] 服务端验证（胸甲是背架、tabIndex 范围、放模块是存储单元）——防崩 + 防作弊
- [ ] "全部放入""整理排序"按钮
- [ ] JEI/REI 排除区域

**Why:** 跟踪开发进度，知道哪些已完成、哪些是下一步。

**How to apply:** 每次开发前检查此清单。项目概况见 [[backpack-project-overview]]，架构见 [[backpack-architecture]]，完整参考见 [[backpack-full-reference]]。

---

## 2026-12-13 模块槽快速移动 → 宿主加工槽（委托机制）

**已落地（commit 5ba1a14）**
- `QuickMove.delegateToHost(player, host, stack)`：把待移物品伪装成「宿主玩家区第一格的物品」——临时把一个 `ShadowSlot` 塞进 `host.slots[playerStart]`，调 `host.quickMoveStack(player, playerStart)`，让原版判定链原样跑，调用完立刻还原原槽。
- `ShadowSlot`：`getItem()` 恒返回外部待移 stack；`set` / `setByPlayer` / `setChanged` / `onTake` 全吞掉；`mayPlace` / `mayPickup` 放行。玩家真实 Inventory 一字节不动。
- 玩家区落点闸门 `AbstractContainerMenuMixin.backpack$blockPlayerRegion`：`moveItemStackTo` HEAD 处，`QuickMove.guardActive() && startIndex >= QuickMove.guardStart()` → 直接 `setReturnValue(false)`。物品要么进宿主加工槽，要么原样留在影子槽里（由调用方收回），**绝不落 inventory**（硬约束 2）。

**本轮核证结论**（逐行比对原版 `AbstractContainerMenu.moveItemStackTo` 源码）
- 原版语义：`destSlot` 从 `startSlot` 起扫到 `endSlot`（`backwards=true` 时从 `endSlot-1` 往下扫），区间是**左闭右开** `[startSlot, endSlot)`；分两段——先在已有同类物品上合并，再往空槽放。
- 关键：`moveItemStackTo` 只认 `startSlot` / `endSlot` 两个数字，**不区分「加工槽」和「玩家槽」**；原版各菜单区分二者靠的是自己在 `quickMoveStack` 里传的区间。所以闸门必须拦「落点区间落在玩家区」，而不是靠槽的类型判断。
- 落点区间 = 玩家区起点 P 之后的那个区间，即 `startIndex >= P`。

**待办 / 风险（下次接着做）**
- [ ] **闸门判据对「跨界区间」疑似仍有缺口（待实测确认）**：现判据是 `startIndex >= P`，只能拦「区间起点就在玩家区」。若某菜单的 `quickMoveStack` 传了一个**跨越** P 的区间（如 `[0, P+1)`），闸门会放行 → 物品可能落进玩家区第一格。稳妥判据应改成「区间与玩家区求交」：`endIndex > P && startIndex < 玩家区末槽+1` 才拦。先用原版各菜单（Furnace / Chest / ShulkerBox / Hopper / Crafter / Beacon / Enchantment / Grindstone / Merchant / Anvil / Smithing）的 `quickMoveStack` 实测区间清单确认到底有没有跨界调用，再决定改法——**没实测证据前别动判据**。
- [ ] 端到端实测：箱子 / 熔炉界面 shift 移出模块物品 → 落宿主加工槽；加工槽满 → 留在模块槽不消失、不复制。
- [ ] `AbstractContainerMenuMixin.backpack$afterQuickMove`（`doClick` TAIL）里的 `offerPlayerInventoryRemainder` 余量回收路径与委托模式并存，需实测确认不双收。

**源码查证位置**：`mc_sources/net/minecraft/world/inventory/`（本地，gitignore 掉未上云；全量原版源码在 loom-cache 的 sources.jar，路径见 `dev-context/README.md`）。

## 2026-12-14 结果槽溢出进模块（commit 967516b）

**已落地**
- `QuickMove.offerResultToModule(host, player, slotIndex)`：`backpack$afterQuickMove` 里 `moved` 为空、且源槽是 `ResultSlot` / `FurnaceResultSlot` 时接管。
- `BackpackOverflow.insertAll(player, stack)`：先跨模块用 `QuickInsert.capacity` 合计空间，`total < stack.getCount()` 直接返回 false、一个不动。
- `QuickInsert.capacity(container, stack)`：纯探测、不改容器。口径与 `mergePass` / `emptyPass` 一致（空槽按 `min(stack.getMaxStackSize(), container.getMaxStackSize())`，同类栈按差值）。
- 塞入成功后 `slot.remove(count)` 再 `slot.onTake(player, taken)`，触发材料消耗 / 成就 / 剩余物；合成场景循环到模块塞满或材料耗尽（guard 64）。

**行为改变**：原版「背包满则产物留结果槽不动」改成「先试着整批进模块」。

**为什么必须原子**：产物要整批落位才能安全地从结果槽取走并触发 `onTake`；半塞入会造成复制或残留。

**已知缺口**
- 只认 `ResultSlot` / `FurnaceResultSlot`，切石机 / 砂轮等匿名 `Slot` 结果槽不在覆盖内。
- 宿主普通容器槽（箱子物品、熔炉输入槽）shift + 物品栏满仍不落模块——`offerPlayerInventoryRemainder` 只认 `slot.container == player.getInventory()`。

**实测**：2026-12-14 用户实机确认通过（合成 + 烧炼）。
