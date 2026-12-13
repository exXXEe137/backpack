package com.exxxee.backpack.Network;

import com.exxxee.backpack.Inventory.menu.AbstractBackpackMenu;
import com.exxxee.backpack.Inventory.menu.WindowBuiltInRegistries;
import com.exxxee.backpack.Inventory.menu.WindowMenuType;
import com.exxxee.backpack.Inventory.menu.ServerBackpackSynchronizer;
import com.exxxee.backpack.Network.payload.CloseWindowPayload;
import com.exxxee.backpack.Network.payload.OpenWindowPayload;
import com.exxxee.backpack.api.IBackpackHost;
import com.exxxee.backpack.api.WindowIdIssuer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;

import java.util.Map;

public final class WindowSync {
    private WindowSync() {
    }

    public static void sync(ServerPlayer player, int windowId) {
        AbstractBackpackMenu menu = ((IBackpackHost) player).getBackpackMenu(windowId);
        if (menu == null) return;
        send(player, menu);
    }

    public static void sync(ServerPlayer player, WindowMenuType<?> menuType) {
        if (menuType == null) return;
        int windowId = ((WindowIdIssuer) player).nextWindowId();
        if (windowId == WindowIdIssuer.NO_WINDOW_ID) {
            notifyWindowLimit(player);
            return;
        }
        IBackpackHost host = (IBackpackHost) player;
        Container container = menuType.createContainer(player);
        host.setBackpackContainer(windowId, container);
        sync(player, menuType.create(windowId, player, container));
    }

    /** 窗口号段已满：拒绝开窗并提示玩家。 */
    public static void notifyWindowLimit(ServerPlayer player) {
        player.sendSystemMessage(Component.translatable("message.exxxeebackpack.window_limit", WindowIdIssuer.MAX_OPEN_WINDOWS));
    }

    public static void sync(ServerPlayer player, AbstractBackpackMenu menu) {
        if (menu == null) return;
        ((IBackpackHost) player).setBackpackMenu(menu.containerId, menu);
        send(player, menu);
    }

    public static void close(ServerPlayer player, int windowId) {
        IBackpackHost host = (IBackpackHost) player;
        if (host.getBackpackMenu(windowId) == null) return;
        host.setBackpackContainer(windowId, null);
        host.setBackpackMenu(windowId, null);
        ServerPlayNetworking.send(player, new CloseWindowPayload(windowId));
    }

    private static void send(ServerPlayer player, AbstractBackpackMenu menu) {
        String menuType = typeName(menu.menuType);
        if (menuType == null) return;
        ServerPlayNetworking.send(player, new OpenWindowPayload(menu.containerId, menuType));
        menu.setSynchronizer(new ServerBackpackSynchronizer(player));
    }

    private static String typeName(WindowMenuType<?> menuType) {
        if (menuType == null) return null;
        for (Map.Entry<String, WindowMenuType<?>> entry : WindowBuiltInRegistries.MENU.entrySet()) {
            if (entry.getValue() == menuType) return entry.getKey();
        }
        return null;
    }
}
