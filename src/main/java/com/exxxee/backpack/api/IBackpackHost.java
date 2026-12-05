package com.exxxee.backpack.api;

import com.exxxee.backpack.Inventory.menu.AbstractBackpackMenu;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import java.util.Collection;

public interface IBackpackHost {
    void setBackpackContainer(int windowId, Container container);
    Collection<AbstractBackpackMenu> getBackpackMenus();
    AbstractBackpackMenu getBackpackMenu(int windowId);
    void setBackpackMenu(int windowId, AbstractBackpackMenu menu);

    ItemStack backpack$getCarriedStash();
    void backpack$setCarriedStash(ItemStack stack);
}
