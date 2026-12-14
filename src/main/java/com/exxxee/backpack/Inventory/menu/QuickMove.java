package com.exxxee.backpack.Inventory.menu;

import com.exxxee.backpack.api.IBackpackHost;
import com.exxxee.backpack.container.BackpackOverflow;
import com.exxxee.backpack.container.ModuleContainer;
import com.exxxee.backpack.container.QuickInsert;
import com.exxxee.backpack.mixin.AbstractContainerMenuAccessor;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.FurnaceResultSlot;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class QuickMove {
    /**
     * 委托模式：记录影子槽的 index（= 宿主玩家区起点）。仅在
     * {@link #delegateToHost} 调用 {@code quickMoveStack} 期间有值，
     * AbstractContainerMenuMixin 据此拦截任何「落入玩家区」的移动。
     */
    private static final ThreadLocal<Integer> CONTENT_GUARD = new ThreadLocal<>();

    private static final SimpleContainer EMPTY_CONTAINER = new SimpleContainer(0);

    private QuickMove() {
    }

    public static boolean guardActive() {
        return CONTENT_GUARD.get() != null;
    }

    public static int guardStart() {
        Integer value = CONTENT_GUARD.get();
        return value == null ? Integer.MAX_VALUE : value;
    }

    public static void moveOutOfBackpack(Player player, ItemStack stack) {
        AbstractContainerMenu host = player.containerMenu;
        if (stack.isEmpty()) return;
        if (host != player.inventoryMenu) {
            // 宿主容器存在：完全交给原版判定链，只允许落宿主加工槽；
            // 落不进就留在模块槽，绝不落 inventory（硬约束 2）。
            delegateToHost(player, host, stack);
            return;
        }
        moveRanges(host, player, stack, true, true);
    }

    /**
     * 把待移物品伪装成「宿主玩家区第一格里的物品」，调用宿主的
     * {@code quickMoveStack}，复用原版判定链与落点区间。
     * <p>
     * 影子槽不持有玩家真实物品：它只是 slots 列表里一个临时指向的 Slot，
     * 玩家 Inventory 内容一字节不动，调用结束立即还原。期间
     * AbstractContainerMenuMixin 会拒绝任何落入玩家区的移动，因此物品
     * 要么进宿主加工槽，要么原样留在影子槽里（由调用方收回）。
     */
    public static void delegateToHost(Player player, AbstractContainerMenu host, ItemStack stack) {
        int playerStart = -1;
        for (int i = 0; i < host.slots.size(); i++) {
            if (isPlayerInventory(host.slots.get(i), player)) {
                playerStart = i;
                break;
            }
        }
        if (playerStart < 0) return;

        Slot original = host.slots.get(playerStart);
        ShadowSlot shadow = new ShadowSlot(stack);
        shadow.index = original.index;
        host.slots.set(playerStart, shadow);

        Integer previous = CONTENT_GUARD.get();
        CONTENT_GUARD.set(playerStart);
        try {
            host.quickMoveStack(player, playerStart);
        } finally {
            if (previous == null) {
                CONTENT_GUARD.remove();
            } else {
                CONTENT_GUARD.set(previous);
            }
            host.slots.set(playerStart, original);
        }
    }

    /**
     * 结果槽溢出：合成/烧炼产物在背包塞不下（原版 {@code quickMoveStack} 返回
     * EMPTY 且槽位残留物品）时，整批塞进背架上的模块。
     * <p>
     * 原子性：{@link BackpackOverflow#insertAll} 先跨模块合计空间、确认整批塞得下
     * 才动手，塞不下一个不动（产物留结果槽、材料不消耗），绝不半塞入造成复制。
     * 塞入后从结果槽移除并调用 {@code onTake} 触发材料消耗/成就/剩余物处理；
     * 合成场景下循环直到 module 塞满或材料耗尽，一改原版「背包满则不动」的行为。
     */
    public static void offerResultToModule(AbstractContainerMenu host, Player player, int slotIndex) {
        if (player.level().isClientSide()) return;
        if (host instanceof AbstractBackpackMenu || player.containerMenu != host) return;
        if (slotIndex < 0 || slotIndex >= host.slots.size()) return;
        Slot slot = host.slots.get(slotIndex);
        if (!(slot instanceof ResultSlot) && !(slot instanceof FurnaceResultSlot)) return;
        if (!slot.hasItem() || !slot.mayPickup(player)) return;

        int guard = 0;
        while (guard++ < 64) {
            ItemStack produced = slot.getItem();
            if (produced.isEmpty()) return;
            if (!BackpackOverflow.insertAll(player, produced.copy())) return;

            ItemStack taken = slot.remove(produced.getCount());
            if (slot.getItem().isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
            slot.onTake(player, taken);
        }
        host.broadcastChanges();
    }

    public static void offerPlayerInventoryRemainder(AbstractContainerMenu host, Player player, int slotIndex) {
        if (host instanceof AbstractBackpackMenu || player.containerMenu != host) return;
        if (slotIndex < 0 || slotIndex >= host.slots.size()) return;
        Slot slot = host.slots.get(slotIndex);
        if (slot.container != player.getInventory() || !slot.hasItem() || !slot.mayPickup(player)) return;
        ModuleMenu module = invoked(player);
        if (module == null || module.slots.isEmpty()) return;
        ItemStack stack = slot.getItem();
        int before = stack.getCount();
        moveIntoMenu(module, stack);
        if (stack.getCount() == before) return;
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (module.slots.getFirst().container instanceof ModuleContainer modules) {
            modules.flush();
        }
        module.broadcastChanges();
    }

    private static ModuleMenu invoked(Player player) {
        if (!(player instanceof IBackpackHost host)) return null;
        for (AbstractBackpackMenu menu : host.getBackpackMenus()) {
            if (menu instanceof ModuleMenu moduleMenu && moduleMenu.invoked) {
                return moduleMenu;
            }
        }
        return null;
    }

    private static void moveIntoMenu(AbstractContainerMenu menu, ItemStack stack) {
        AbstractContainerMenuAccessor access = (AbstractContainerMenuAccessor) menu;
        int guard = menu.slots.size() + 1;
        while (!stack.isEmpty() && guard-- > 0) {
            int before = stack.getCount();
            access.invokeMoveItemStackTo(stack, 0, menu.slots.size(), false);
            if (stack.getCount() == before) return;
        }
    }

    private static boolean moveRanges(AbstractContainerMenu host, Player player, ItemStack stack, boolean inventorySlots, boolean reverse) {
        int before = stack.getCount();
        AbstractContainerMenuAccessor access = (AbstractContainerMenuAccessor) host;
        if (reverse) {
            int index = host.slots.size();
            while (index > 0 && !stack.isEmpty()) {
                if (isPlayerInventory(host.slots.get(index - 1), player) != inventorySlots) {
                    index--;
                    continue;
                }
                int end = index;
                while (index > 0 && isPlayerInventory(host.slots.get(index - 1), player) == inventorySlots) {
                    index--;
                }
                access.invokeMoveItemStackTo(stack, index, end, true);
            }
        } else {
            int index = 0;
            while (index < host.slots.size() && !stack.isEmpty()) {
                if (isPlayerInventory(host.slots.get(index), player) != inventorySlots) {
                    index++;
                    continue;
                }
                int start = index;
                while (index < host.slots.size() && isPlayerInventory(host.slots.get(index), player) == inventorySlots) {
                    index++;
                }
                access.invokeMoveItemStackTo(stack, start, index, false);
            }
        }
        return stack.getCount() != before;
    }

    private static boolean isPlayerInventory(Slot slot, Player player) {

        return slot.container == player.getInventory() && slot.getContainerSlot() < 36;
    }

    /**
     * 影子槽：读取恒指向外部待移物品，写入全部丢弃。放进 slots 列表后
     * 让原版 quickMoveStack 以为该 index 是玩家区槽位，从而走「玩家区 →
     * 加工槽」的判定链；原版对源槽的 setByPlayer/setChanged 在此被吞掉，
     * 剩余数量仍留在外部 stack 引用里，由调用方自行处理。
     */
    private static final class ShadowSlot extends Slot {
        private final ItemStack stack;

        ShadowSlot(ItemStack stack) {
            super(EMPTY_CONTAINER, 0, 0, 0);
            this.stack = stack;
        }

        @Override
        public boolean hasItem() {
            return !stack.isEmpty();
        }

        @Override
        public ItemStack getItem() {
            return stack;
        }

        @Override
        public void set(ItemStack ignored) {
        }

        @Override
        public void setByPlayer(ItemStack ignored) {
        }

        @Override
        public void setByPlayer(ItemStack ignored, ItemStack ignored2) {
        }

        @Override
        public void setChanged() {
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return true;
        }

        @Override
        public boolean mayPickup(Player player) {
            return true;
        }

        @Override
        public void onTake(Player player, ItemStack stack) {
        }
    }
}
