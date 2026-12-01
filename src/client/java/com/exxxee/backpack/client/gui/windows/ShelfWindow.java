package com.exxxee.backpack.client.gui.windows;

import com.exxxee.backpack.ExxxeeBackpack;
import com.exxxee.backpack.Inventory.menu.AbstractBackpackMenu;
import com.exxxee.backpack.Inventory.menu.ModuleMenu;
import com.exxxee.backpack.Inventory.menu.ShelfMenu;
import com.exxxee.backpack.api.IBackpackHost;
import com.exxxee.backpack.item.BackpackItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;

public class ShelfWindow extends AbstractBackpackWindows<ShelfMenu> {

    private static final Identifier SHELF_BACKGROUND_SPRITE = Identifier.fromNamespaceAndPath(ExxxeeBackpack.MOD_ID, "shelf_background");
    private static final int SHIFT_TAB_TOP = 1;
    private static final int SHIFT_TAB_BOTTOM = 79;
    private final ShelfMenu menu;
    private static final int width = 24;
    private static final int height = 86;
    private ModuleTab selectedTab;
    private final List<ModuleTab> moduleTabs = new ArrayList<>(4);
    private boolean collapsed;
    private ShiftTab topShiftTab;
    private ShiftTab bottomShiftTab;

    protected ShelfWindow(int x, int y, ShelfMenu menu) {
        super(x, y, menu, width, height);
        this.menu = menu;
        this.collapsed = menu.collapsed;
    }

    @Override
    protected void init() {
        int count = this.menu.slots.size();
        while (this.moduleTabs.size() < count) {
            this.moduleTabs.add(null);
        }
        for (Slot slot : this.menu.slots) {
            int index = slot.index;
            if (slot.getItem().is(BackpackItems.BACKPACK_MODULE) && this.moduleTabs.get(index) == null) {
                ModuleTab tab = new ModuleTab(this.windowLeft - 8, this.windowTop + 6 + index * 18, index, this::onTabPress);
                this.moduleTabs.set(index, tab);
                this.addRenderableWidget(tab);
                if (this.isInvoked(index)) {
                    tab.select();
                    this.selectedTab = tab;
                }
            }
        }
        if (this.topShiftTab == null) {
            this.topShiftTab = this.addRenderableWidget(new ShiftTab(0, 0));
            this.bottomShiftTab = this.addRenderableWidget(new ShiftTab(0, 0));
        }
    }

    @Override
    protected void repositionElements() {
        super.repositionElements();
        int columnLeft = this.tabColumnLeft();
        if (this.collapsed) {
            this.windowLeft = this.windowRight;
        }
        for (ModuleTab tab : this.moduleTabs) {
            if (tab == null) continue;
            tab.setX(columnLeft);
            tab.setY(this.windowTop + 6 + tab.index() * 18);
        }
        if (this.topShiftTab != null) {
            this.topShiftTab.setX(columnLeft);
            this.topShiftTab.setY(this.windowTop + SHIFT_TAB_TOP);
            this.bottomShiftTab.setX(columnLeft);
            this.bottomShiftTab.setY(this.windowTop + SHIFT_TAB_BOTTOM);
        }
    }

    private int tabColumnLeft() {
        return this.collapsed ? this.getHostLeftPos() - ShiftTab.width : this.getHostLeftPos() - width - 8;
    }

    int outerLeft() {
        return this.tabColumnLeft();
    }

    boolean isCollapsed() {
        return this.collapsed;
    }

    void toggleCollapsed() {
        this.collapsed = !this.collapsed;
        this.menu.collapsed = this.collapsed;
        this.repositionElements();
        this.repositionModuleWindows();
    }

    private void repositionModuleWindows() {
        if (!(Minecraft.getInstance().screen instanceof BackpackWindowHost host)) return;
        Player player = Minecraft.getInstance().player;
        if (player == null) return;
        for (AbstractBackpackMenu menu : ((IBackpackHost) player).getBackpackMenus()) {
            if (!(menu instanceof ModuleMenu moduleMenu)) continue;
            if (host.getBackpackWindow(moduleMenu.containerId) instanceof ModuleWindow moduleWindow) {
                moduleWindow.repositionElements();
            }
        }
    }

    @Override
    public void extractBackground (final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
        if (this.collapsed) return;
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SHELF_BACKGROUND_SPRITE, windowLeft, windowTop,  width, height);
    }

    @Override
    public void extractContents (final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
        if (!this.collapsed) super.extractContents(graphics, mouseX, mouseY, a);
        for  (ModuleTab moduleTab : moduleTabs) {
            if(moduleTab == null) continue;
            moduleTab.extractContents(graphics, mouseX, mouseY, a);
        }
        if (this.topShiftTab != null) {
            this.topShiftTab.extractContents(graphics, mouseX, mouseY, a);
            this.bottomShiftTab.extractContents(graphics, mouseX, mouseY, a);
        }
    }

    @Override
    public boolean isMouseOver (final double mouseX, final double mouseY) {
        if (this.collapsed) {
            int left = this.tabColumnLeft();
            int top = this.windowTop + SHIFT_TAB_TOP;
            int bottom = this.windowTop + SHIFT_TAB_BOTTOM + ShiftTab.height;
            return mouseX >= left && mouseX < left + ShiftTab.width && mouseY >= top && mouseY < bottom;
        }
        return mouseX >= this.windowLeft - 8 && mouseX < this.windowRight && mouseY >= this.windowTop && mouseY < this.windowBottom;
    }

    private boolean isInvoked(int shelfSlot) {
        Player player = Minecraft.getInstance().player;
        if (player == null) return false;
        for (AbstractBackpackMenu menu : ((IBackpackHost) player).getBackpackMenus()) {
            if (menu instanceof ModuleMenu moduleMenu && moduleMenu.shelfSlot == shelfSlot) {
                return moduleMenu.invoked;
            }
        }
        return false;
    }

    private void onTabPress (Button button) {
        ModuleTab tab = (ModuleTab) button;
        if (tab.isSelected()) {
            tab.unselect();
            this.selectedTab = null;
        } else {
            if (this.selectedTab != null) {
                this.selectedTab.unselect();
                this.selectedTab = null;
            }
            tab.select();
            this.selectedTab = tab;
        }
    }

    @Override
    public void tick() {
        int count = this.menu.slots.size();
        while (this.moduleTabs.size() < count) {
            this.moduleTabs.add(null);
        }

        for  (Slot slot : menu.slots) {
            int index = slot.index;
            if (slot.getItem().is(BackpackItems.BACKPACK_MODULE)) {
                ModuleTab tab = this.moduleTabs.get(index);
                if (tab == null) {
                    tab = new ModuleTab(this.tabColumnLeft(), this.windowTop + 6 + index * 18, index, this::onTabPress);
                    this.moduleTabs.set(index, tab);
                    this.addRenderableWidget(tab);
                    if (this.isInvoked(index)) {
                        tab.select();
                        this.selectedTab = tab;
                    }
                } else if (tab.isSelected()) {
                    tab.select();
                }
            } else {
                ModuleTab tab = this.moduleTabs.get(index);
                if (tab == null) continue;
                if (tab == this.selectedTab) {
                    tab.unselect();
                    this.selectedTab = null;
                }
                this.removeWidget(tab);
                this.moduleTabs.set(index, null);
            }
        }
    }

    @Override
    public boolean mouseScrolled (final double x, final double y, final double scrollX, final double scrollY) {
        if (this.overTabColumn(x, y)) return this.scrollTab(scrollY);
        return super.mouseScrolled(x, y, scrollX, scrollY);
    }

    private boolean overTabColumn(final double x, final double y) {
        int count = this.moduleTabs.size();
        if (count == 0) return false;
        int left = this.windowLeft - 9;
        int top = this.windowTop + 6;
        int right = left + ModuleTab.width;
        int bottom = top + (count - 1) * 18 + ModuleTab.height;
        return x >= left && x < right && y >= top && y < bottom;
    }

    boolean scrollTab(final double scrollY) {
        if (this.selectedTab == null || scrollY == 0) return false;
        int size = this.moduleTabs.size();
        if (size == 0) return false;
        int direction = scrollY < 0 ? 1 : -1;
        int start = this.selectedTab.index();
        int next = start;
        do {
            next = Math.floorMod(next + direction, size);
            if (next == start) return false;
        } while (this.moduleTabs.get(next) == null);
        ModuleTab tab = this.moduleTabs.get(next);
        this.selectedTab.unselect();
        tab.select();
        this.selectedTab = tab;
        return true;
    }

}
