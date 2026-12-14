package com.exxxee.backpack.container;

import com.exxxee.backpack.Datacomponent.BackpackDataComponents;
import com.exxxee.backpack.Datacomponent.ShelfModulesData;
import com.exxxee.backpack.Inventory.menu.AbstractBackpackMenu;
import com.exxxee.backpack.Inventory.menu.ModuleMenu;
import com.exxxee.backpack.Inventory.menu.ShelfMenu;
import com.exxxee.backpack.api.IBackpackHost;
import com.exxxee.backpack.item.BackpackItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class BackpackOverflow {

    private BackpackOverflow() {
    }

    public static boolean insert(final Player player, final ItemStack stack) {
        if (stack.isEmpty() || player.level().isClientSide()) return false;

        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!chest.is(BackpackItems.BACKPACK_SHELF)) return false;

        List<ItemStack> list = new ArrayList<>(chest.getOrDefault(BackpackDataComponents.SHELF_MODULES, ShelfModulesData.EMPTY).list());

        List<ModuleContainer> targets = new ArrayList<>();
        List<Integer> targetSlots = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            ItemStack module = list.get(i);
            if (module.isEmpty() || !module.is(BackpackItems.MODULE)) continue;
            ModuleContainer container = openMenuContainer(player, i);
            if (container == null) {
                container = new ModuleContainer(module.copy());
            }
            targets.add(container);
            targetSlots.add(i);
        }

        if (!QuickInsert.into(targets, stack)) return false;

        for (int k = 0; k < targets.size(); k++) {
            ModuleContainer container = targets.get(k);
            container.flush();
            list.set(targetSlots.get(k), container.stack());
        }

        chest.set(BackpackDataComponents.SHELF_MODULES, new ShelfModulesData(list));
        refreshShelfMenu(player, list);
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.containerMenu.broadcastChanges();
        }
        return true;
    }

    /**
     * 整批原子溢出：只有「背架上所有模块合计空间 >= 整批数量」时才塞入，否则
     * 一个不动返回 false。用于合成/烧炼产物——产物必须整批落位才能安全地从结果
     * 槽取走并触发 {@code onTake}，半塞入会造成复制或残留。
     */
    public static boolean insertAll(final Player player, final ItemStack stack) {
        if (stack.isEmpty() || player.level().isClientSide()) return false;

        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!chest.is(BackpackItems.BACKPACK_SHELF)) return false;

        List<ItemStack> list = new ArrayList<>(chest.getOrDefault(BackpackDataComponents.SHELF_MODULES, ShelfModulesData.EMPTY).list());

        List<ModuleContainer> targets = new ArrayList<>();
        List<Integer> targetSlots = new ArrayList<>();
        int total = 0;
        for (int i = 0; i < list.size(); i++) {
            ItemStack module = list.get(i);
            if (module.isEmpty() || !module.is(BackpackItems.MODULE)) continue;
            ModuleContainer container = openMenuContainer(player, i);
            if (container == null) {
                container = new ModuleContainer(module.copy());
            }
            targets.add(container);
            targetSlots.add(i);
            total += QuickInsert.capacity(container, stack);
        }

        if (total < stack.getCount()) return false;
        if (!QuickInsert.into(targets, stack)) return false;

        for (int k = 0; k < targets.size(); k++) {
            ModuleContainer container = targets.get(k);
            container.flush();
            list.set(targetSlots.get(k), container.stack());
        }

        chest.set(BackpackDataComponents.SHELF_MODULES, new ShelfModulesData(list));
        refreshShelfMenu(player, list);
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.containerMenu.broadcastChanges();
        }
        return true;
    }

    private static void refreshShelfMenu(final Player player, final List<ItemStack> list) {
        if (!(player instanceof IBackpackHost host)) return;
        for (AbstractBackpackMenu menu : host.getBackpackMenus()) {
            if (menu instanceof ShelfMenu shelfMenu
                    && !shelfMenu.slots.isEmpty()
                    && shelfMenu.slots.getFirst().container instanceof ShelfContainer shelf) {
                for (int i = 0; i < list.size(); i++) {
                    if (!ItemStack.matches(shelf.getItem(i), list.get(i))) {
                        shelf.setItem(i, list.get(i).copy());
                    }
                }
            }
        }
    }

    private static ModuleContainer openMenuContainer(final Player player, final int shelfSlot) {
        if (!(player instanceof IBackpackHost host)) return null;
        for (AbstractBackpackMenu menu : host.getBackpackMenus()) {
            if (menu instanceof ModuleMenu moduleMenu
                    && moduleMenu.shelfSlot == shelfSlot
                    && !moduleMenu.slots.isEmpty()
                    && moduleMenu.slots.getFirst().container instanceof ModuleContainer container) {
                return container;
            }
        }
        return null;
    }

}
