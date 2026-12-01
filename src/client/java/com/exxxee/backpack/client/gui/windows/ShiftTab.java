package com.exxxee.backpack.client.gui.windows;

import com.exxxee.backpack.ExxxeeBackpack;
import com.exxxee.backpack.Inventory.menu.AbstractBackpackMenu;
import com.exxxee.backpack.Inventory.menu.ShelfMenu;
import com.exxxee.backpack.api.IBackpackHost;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

public class ShiftTab extends ImageButton {

    private static final Identifier COLLAPSE_SPRITE = Identifier.fromNamespaceAndPath(ExxxeeBackpack.MOD_ID, "shift_tab_1");
    private static final Identifier EXPAND_SPRITE = Identifier.fromNamespaceAndPath(ExxxeeBackpack.MOD_ID, "shift_tab_2");
    private static final WidgetSprites sprites = new WidgetSprites(COLLAPSE_SPRITE);
    static final int width = 10;
    static final int height = 6;

    public ShiftTab(int x, int y) {
        super(x, y, width, height, sprites, ShiftTab::press);
    }

    @Override
    public void extractContents(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
        ShelfWindow shelf = this.shelfWindow();
        Identifier sprite = shelf != null && shelf.isCollapsed() ? EXPAND_SPRITE : COLLAPSE_SPRITE;
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, this.getX(), this.getY(), width, height);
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
