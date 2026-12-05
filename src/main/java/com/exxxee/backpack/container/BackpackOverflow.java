package com.exxxee.backpack.container;

import com.exxxee.backpack.Datacomponent.BackpackDataComponents;
import com.exxxee.backpack.Inventory.menu.AbstractBackpackMenu;
import com.exxxee.backpack.Inventory.menu.ModuleMenu;
import com.exxxee.backpack.Inventory.menu.ShelfMenu;
import com.exxxee.backpack.api.IBackpackHost;
import com.exxxee.backpack.item.BackpackItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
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

        List<ItemStack> modules = chest.getOrDefault(BackpackDataComponents.SHELF_MODULES, List.of());
        List<ItemStack> list = new ArrayList<>(modules);
        boolean moved = false;

        for (int i = 0; i < list.size() && !stack.isEmpty(); i++) {
            ItemStack module = list.get(i);
            if (module.isEmpty() || !module.is(BackpackItems.MODULE)) continue;

            ModuleContainer container = openMenuContainer(player, i);
            if (container == null) {
                container = new ModuleContainer(module.copy());
            }
            moved |= insertInto(container, stack);
            container.flush();
            list.set(i, container.stack());
        }

        if (!moved) return false;

        chest.set(BackpackDataComponents.SHELF_MODULES, list);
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

    private static boolean insertInto(final Container container, final ItemStack stack) {
        boolean moved = false;
        int size = container.getContainerSize();

        for (int pass = 0; pass < 2 && !stack.isEmpty(); pass++) {
            for (int slot = 0; slot < size && !stack.isEmpty(); slot++) {
                ItemStack target = container.getItem(slot);
                if (pass == 0) {
                    if (target.isEmpty() || !ItemStack.isSameItemSameComponents(target, stack)) continue;
                    int max = Math.min(target.getMaxStackSize(), stack.getMaxStackSize());
                    if (target.getCount() >= max) continue;
                    int add = Math.min(stack.getCount(), max - target.getCount());
                    ItemStack merged = target.copy();
                    merged.grow(add);
                    container.setItem(slot, merged);
                    stack.shrink(add);
                    moved = true;
                } else {
                    if (!target.isEmpty() || !container.canPlaceItem(slot, stack)) continue;
                    container.setItem(slot, stack.copy());
                    stack.setCount(0);
                    moved = true;
                }
            }
        }
        return moved;
    }
}
