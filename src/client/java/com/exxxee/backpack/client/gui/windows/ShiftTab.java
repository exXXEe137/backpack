package com.exxxee.backpack.client.gui.windows;

import com.exxxee.backpack.ExxxeeBackpack;
import com.exxxee.backpack.Inventory.menu.AbstractBackpackMenu;
import com.exxxee.backpack.Inventory.menu.ShelfMenu;
import com.exxxee.backpack.api.IBackpackHost;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.resources.Identifier;

public class ShiftTab extends ImageButton {

    private static final WidgetSprites sprites = new WidgetSprites(Identifier.fromNamespaceAndPath(ExxxeeBackpack.MOD_ID,"shift_tab_1"), Identifier.fromNamespaceAndPath(ExxxeeBackpack.MOD_ID,"shift_tab_2"));
    static final int width = 10;
    static final int height = 5;

    public ShiftTab(int x, int y) {
        super(x, y, width, height, sprites, ShiftTab::press);
    }

    private static void press(Button button) {
        ShiftTab tab = (ShiftTab) button;
        ShelfWindow window = tab.shelfWindow();
        if (window == null) return;
        window.toggleCollapsed();
    }

    private ShelfWindow shelfWindow() {
        if (!(Minecraft.getInstance().screen instanceof BackpackWindowHost host)) return null;
        for (AbstractBackpackMenu menu : ((IBackpackHost) Minecraft.getInstance().player).getBackpackMenus()) {
            if (!(menu instanceof ShelfMenu shelfMenu)) continue;
            if (host.getBackpackWindow(shelfMenu.containerId) instanceof ShelfWindow shelfWindow) return shelfWindow;
        }
        return null;
    }

}
