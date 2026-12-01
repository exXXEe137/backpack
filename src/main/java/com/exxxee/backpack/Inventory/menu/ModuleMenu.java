package com.exxxee.backpack.Inventory.menu;

import com.exxxee.backpack.Inventory.slot.ModuleSlot;
import com.exxxee.backpack.api.IBackpackHost;
import com.exxxee.backpack.container.ModuleContainer;
import com.exxxee.backpack.container.ShelfContainer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
public class ModuleMenu extends AbstractBackpackMenu {

    public int shelfSlot = -1;
    public boolean invoked;

    public ModuleMenu(int windowId, Player player, ModuleContainer container) {
        super(windowId, player);
        this.menuType = WindowMenuType.MODULE;
        container.setMenu(this);
        for (int i = 0; i < container.getContainerSize(); i++) {
            int col = i % 3;
            int row = i / 3;
            this.addSlot(new ModuleSlot(container, i, col * 18 + 6, row * 18 + 8));
        }
    }

    @Override
    public void slotsChanged(Container container) {
        super.slotsChanged(container);
        this.flushShelf();
    }

    private void flushShelf() {
        if (!(this.player instanceof IBackpackHost host)) return;
        for (AbstractBackpackMenu menu : host.getBackpackMenus()) {
            if (menu instanceof ShelfMenu shelfMenu
                    && !shelfMenu.slots.isEmpty()
                    && shelfMenu.slots.getFirst().container instanceof ShelfContainer shelf) {
                shelf.flush();
            }
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        return this.quickMoveToHost(player, slotIndex);
    }

}
