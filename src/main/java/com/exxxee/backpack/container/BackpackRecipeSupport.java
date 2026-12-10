package com.exxxee.backpack.container;

import com.exxxee.backpack.Datacomponent.BackpackDataComponents;
import com.exxxee.backpack.Datacomponent.ModuleInventoryData;
import com.exxxee.backpack.Datacomponent.ShelfModulesData;
import com.exxxee.backpack.Inventory.menu.AbstractBackpackMenu;
import com.exxxee.backpack.Inventory.menu.ModuleMenu;
import com.exxxee.backpack.Inventory.menu.ShelfMenu;
import com.exxxee.backpack.api.IBackpackHost;
import com.exxxee.backpack.item.BackpackItems;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class BackpackRecipeSupport {

    private BackpackRecipeSupport() {
    }

    public static void account(final Player player, final StackedItemContents contents) {
        if (player == null) return;

        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!chest.is(BackpackItems.BACKPACK_SHELF)) return;

        List<ItemStack> modules = null;
        if (player instanceof IBackpackHost host) {
            for (AbstractBackpackMenu menu : host.getBackpackMenus()) {
                if (menu instanceof ShelfMenu shelfMenu
                        && !shelfMenu.slots.isEmpty()
                        && shelfMenu.slots.getFirst().container instanceof ShelfContainer shelf) {
                    modules = new ArrayList<>(shelf.getContainerSize());
                    for (int i = 0; i < shelf.getContainerSize(); i++) {
                        modules.add(shelf.getItem(i));
                    }
                    break;
                }
            }
        }
        if (modules == null) {
            modules = chest.getOrDefault(BackpackDataComponents.SHELF_MODULES, ShelfModulesData.EMPTY).list();
        }

        for (int i = 0; i < modules.size(); i++) {
            ItemStack module = modules.get(i);
            if (module.isEmpty() || !module.is(BackpackItems.MODULE)) continue;

            ModuleContainer live = openContainer(player, i);
            if (live != null) {
                for (int s = 0; s < live.getContainerSize(); s++) {
                    ItemStack stack = live.getItem(s);
                    if (!stack.isEmpty()) contents.accountSimpleStack(stack);
                }
            } else {
                ModuleInventoryData data = module.get(BackpackDataComponents.MODULE_INVENTORY);
                if (data == null) continue;
                for (ItemStack stack : data.toList()) {
                    if (!stack.isEmpty()) contents.accountSimpleStack(stack);
                }
            }
        }
    }

    public static boolean pull(final Inventory inventory, final Player player,
                               final Holder<Item> item, final ItemStack existing, final int max) {
        if (player == null || max <= 0) return false;

        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!chest.is(BackpackItems.BACKPACK_SHELF)) return false;

        List<ItemStack> modules = new ArrayList<>(chest.getOrDefault(BackpackDataComponents.SHELF_MODULES, ShelfModulesData.EMPTY).list());
        boolean pulled = false;

        for (int i = 0; i < modules.size() && !pulled; i++) {
            ItemStack module = modules.get(i);
            if (module.isEmpty() || !module.is(BackpackItems.MODULE)) continue;

            ModuleContainer container = openContainer(player, i);
            boolean live = container != null;
            if (!live) container = new ModuleContainer(module.copy());

            int slot = findSlot(container, item, existing);
            if (slot >= 0) {
                ItemStack candidate = container.getItem(slot);
                int room = roomInInventory(inventory, candidate);
                if (room > 0) {
                    int take = Math.min(Math.min(max, candidate.getCount()), room);
                    ItemStack taken = container.removeItem(slot, take);
                    if (!taken.isEmpty()) {
                        int before = taken.getCount();
                        inventory.add(taken);
                        pulled = taken.getCount() < before;
                    }
                }
            }

            container.flush();
            modules.set(i, container.stack());
        }

        if (!pulled) return false;

        chest.set(BackpackDataComponents.SHELF_MODULES, new ShelfModulesData(modules));
        refreshShelfMenu(player, modules);
        return true;
    }

    private static ModuleContainer openContainer(final Player player, final int shelfSlot) {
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

    private static int findSlot(final ModuleContainer container, final Holder<Item> item, final ItemStack existing) {
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (stack.isEmpty() || !stack.is(item)) continue;
            if (!Inventory.isUsableForCrafting(stack)) continue;
            if (!existing.isEmpty() && !ItemStack.isSameItemSameComponents(existing, stack)) continue;
            return i;
        }
        return -1;
    }

    private static int roomInInventory(final Inventory inventory, final ItemStack stack) {
        for (int i = 0; i < 36; i++) {
            ItemStack slot = inventory.getItem(i);
            if (slot.isEmpty() || !ItemStack.isSameItemSameComponents(slot, stack)) continue;
            int room = Math.min(slot.getMaxStackSize(), stack.getMaxStackSize()) - slot.getCount();
            if (room > 0) return room;
        }
        return inventory.getFreeSlot() != -1 ? stack.getMaxStackSize() : 0;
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
}
