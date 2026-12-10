package com.exxxee.backpack.container;

import com.exxxee.backpack.Datacomponent.BackpackDataComponents;
import com.exxxee.backpack.Datacomponent.ShelfModulesData;
import com.exxxee.backpack.Inventory.menu.AbstractBackpackMenu;
import com.exxxee.backpack.item.BackpackItems;
import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

import static com.exxxee.backpack.item.BackpackItems.MODULE;

public class ShelfContainer implements Container {

    private final Player player;
    private final NonNullList<ItemStack> items;
    private AbstractBackpackMenu menu;

    public ShelfContainer(Player player) {
        this.player = player;
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        ShelfModulesData modules = chest.is(BackpackItems.BACKPACK_SHELF)
                ? chest.getOrDefault(BackpackDataComponents.SHELF_MODULES, ShelfModulesData.EMPTY)
                : ShelfModulesData.EMPTY;
        List<ItemStack> list = modules.list();
        int size = list.size();
        this.items = NonNullList.withSize(size, ItemStack.EMPTY);
        for (int i = 0; i < size; i++) {
            this.items.set(i, list.get(i).copy());
        }
    }

    @Override
    public boolean canPlaceItem (int index, ItemStack stack) {
        return stack.is(MODULE);
    }

    @Override
    public int getContainerSize() {
        return this.items.size();
    }

    @Override
    public boolean isEmpty() {
        for (int i = 0; i < getContainerSize(); i++) {
            if (!getItem(i).isEmpty()) return false;
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return slot >= 0 && slot < this.items.size() ? this.items.get(slot) : ItemStack.EMPTY;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot < 0 || slot >= this.items.size()) return;
        this.items.set(slot, stack);
        this.flush();
        if (this.menu != null) {
            this.menu.slotsChanged(this);
        }
    }

    public void setMenu(AbstractBackpackMenu menu) {
        this.menu = menu;
    }

    public void flush() {
        ItemStack chest = this.player.getItemBySlot(EquipmentSlot.CHEST);
        if (!chest.is(BackpackItems.BACKPACK_SHELF)) return;
        List<ItemStack> snapshot = new ArrayList<>(this.items.size());
        for (ItemStack stack : this.items) {
            snapshot.add(stack.copy());
        }
        chest.set(BackpackDataComponents.SHELF_MODULES, new ShelfModulesData(snapshot));
        this.player.getInventory().setChanged();   
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        ItemStack current =  getItem(slot);
        if (current.isEmpty()) return ItemStack.EMPTY;
        ItemStack taken = current.split(count);
        setItem(slot, current.isEmpty() ? ItemStack.EMPTY : current);
        return taken;
    }
    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack current = getItem(slot);
        if (current.isEmpty()) return ItemStack.EMPTY;
        setItem(slot, ItemStack.EMPTY);
        return current;
    }

    @Override
    public void setChanged() {

    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public void clearContent() {

    }
}
